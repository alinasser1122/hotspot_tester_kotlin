package com.hotspot.cardtester.state

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.net.LinkProperties
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.io.File
import java.net.NetworkInterface
import java.util.concurrent.TimeUnit

/** A real entry reported by the OS (LinkProperties / NetworkInterface / kernel ARP table). */
data class NetworkDevice(
    val ip: String,
    val mac: String,
    val isLocal: Boolean,
    /** Real kernel interface name, e.g. wlan0 — empty when unknown. */
    val iface: String,
)

/**
 * Real active LAN scan:
 *  1. reads the real local IP / MAC / subnet prefix from Android's network stack,
 *  2. pings every host in the subnet in parallel (to trigger real ARP resolution),
 *  3. reads the real kernel ARP table (`/proc/net/arp`) and merges the local device.
 *
 * No fabricated IPs, MACs, device names, or placeholder rows.
 */
class MacNetwork(private val context: Context) {

    private val macRegex = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")

    /** Progress of the active sweep: (done hosts, total hosts). */
    var doneHosts by mutableStateOf(0)
        private set
    var totalHosts by mutableStateOf(0)
        private set

    /** Local IPv4 assigned by the network when connected, or null when disconnected. */
    fun connectedLocalIp(): String? {
        try {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val lp: LinkProperties? = cm?.activeNetwork?.let { cm.getLinkProperties(it) }
            lp?.linkAddresses?.forEach { addr ->
                val a = addr.address
                val h = a.hostAddress
                if (a is java.net.Inet4Address && h != null && !a.isLoopbackAddress && !a.isLinkLocalAddress) {
                    return h
                }
            }
        } catch (_: Exception) {
        }
        try {
            for (nic in NetworkInterface.getNetworkInterfaces()) {
                if (nic.isLoopback || !nic.isUp) continue
                for (addr in nic.inetAddresses) {
                    if (addr is java.net.Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                        return addr.hostAddress
                    }
                }
            }
        } catch (_: Exception) {
        }
        return null
    }

    /** Real hardware MAC reported by the OS, or null when unavailable. */
    fun localMac(): String? {
        try {
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val mac = wifi?.connectionInfo?.macAddress
            if (!mac.isNullOrBlank() && macRegex.matches(mac) && mac != "00:00:00:00:00:00") {
                return mac.uppercase()
            }
        } catch (_: Exception) {
        }
        try {
            for (nic in NetworkInterface.getNetworkInterfaces()) {
                if (nic.isLoopback || !nic.isUp) continue
                val hw = nic.hardwareAddress ?: continue
                if (hw.size != 6) continue
                val mac = hw.joinToString(":") { "%02X".format(it) }
                if (mac != "00:00:00:00:00:00") return mac
            }
        } catch (_: Exception) {
        }
        return null
    }

    /** Real subnet prefix length from LinkProperties (clamped to 23..30), default 24. */
    private fun prefixLength(): Int {
        try {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val lp: LinkProperties? = cm?.activeNetwork?.let { cm.getLinkProperties(it) }
            val localIp = connectedLocalIp()
            lp?.linkAddresses?.forEach { addr ->
                if (addr.address.hostAddress == localIp) {
                    return addr.prefixLength.coerceIn(23, 30)
                }
            }
        } catch (_: Exception) {
        }
        return 24
    }

    private fun interfaceForIp(ip: String?): String {
        if (ip == null) return ""
        try {
            for (nic in NetworkInterface.getNetworkInterfaces()) {
                for (addr in nic.inetAddresses) {
                    if (addr.hostAddress == ip) return nic.name
                }
            }
        } catch (_: Exception) {
        }
        return ""
    }

    /** Quick read of the current real ARP table (no ping). */
    fun readArp(): List<NetworkDevice> {
        val localIp = connectedLocalIp() ?: return emptyList()
        val localMac = localMac()
        val prefixLen = prefixLength()
        val mask = (-1 shl (32 - prefixLen))
        val subnet = (ipToInt(localIp) ?: 0) and mask
        return buildList(localIp, localMac, subnet, mask)
    }

    /** Active sweep: pings every host in the subnet, then reads the resulting ARP table. */
    suspend fun scanActive(): List<NetworkDevice> = withContext(Dispatchers.IO) {
        val localIp = connectedLocalIp() ?: run {
            doneHosts = 0
            totalHosts = 0
            return@withContext emptyList()
        }
        val localMac = localMac()
        val prefixLen = prefixLength()
        val mask = (-1 shl (32 - prefixLen))
        val net = (ipToInt(localIp) ?: 0) and mask
        val broadcast = net or mask.inv()
        val hosts = (net + 1 until broadcast).map { intToIp(it) }.filter { it != localIp }

        doneHosts = 0
        totalHosts = hosts.size
        val concurrency = 16
        hosts.chunked(concurrency).forEach { chunk ->
            chunk.map { ip -> async { pingOnce(ip) } }.forEach { it.await() }
            doneHosts += chunk.size
        }
        buildList(localIp, localMac, net, mask)
    }

    /** Sends one real ICMP echo request to populate the kernel ARP cache for that host. */
    private fun pingOnce(ip: String) {
        try {
            val proc = ProcessBuilder("ping", "-c", "1", "-W", "1", ip)
                .redirectOutput(File("/dev/null"))
                .redirectError(File("/dev/null"))
                .start()
            if (!proc.waitFor(1500, TimeUnit.MILLISECONDS)) {
                proc.destroyForcibly()
            }
        } catch (_: Exception) {
        }
    }

    /** Merges real /proc/net/arp entries with the real local device, sorted by IP. */
    private fun buildList(localIp: String, localMac: String?, subnet: Int, mask: Int): List<NetworkDevice> {
        val out = LinkedHashMap<String, NetworkDevice>()
        val arpFile = File("/proc/net/arp")
        if (arpFile.exists()) {
            try {
                arpFile.readLines().drop(1).forEach { line ->
                    val parts = line.trim().split(Regex("\\s+"))
                    if (parts.size < 6) return@forEach
                    val ip = parts[0]
                    val mac = parts[3].uppercase()
                    val iface = parts[5]
                    val ipInt = ipToInt(ip) ?: return@forEach
                    if ((ipInt and mask) != subnet) return@forEach
                    if (!macRegex.matches(mac) || mac == "00:00:00:00:00:00") return@forEach
                    out[ip] = NetworkDevice(
                        ip = ip,
                        mac = mac,
                        isLocal = (ip == localIp && mac == localMac),
                        iface = iface,
                    )
                }
            } catch (_: Exception) {
            }
        }
        if (!localMac.isNullOrBlank() && macRegex.matches(localMac)) {
            out[localIp] = NetworkDevice(
                ip = localIp,
                mac = localMac,
                isLocal = true,
                iface = interfaceForIp(localIp),
            )
        }
        return out.values.sortedWith(
            compareByDescending<NetworkDevice> { it.isLocal }
                .thenBy { ipToInt(it.ip) ?: 0 },
        )
    }

    private fun ipToInt(ip: String): Int? {
        val parts = ip.split(".")
        if (parts.size != 4) return null
        return try {
            var v = 0
            for (p in parts) v = (v shl 8) or (p.toInt() and 0xFF)
            v
        } catch (_: Exception) {
            null
        }
    }

    private fun intToIp(value: Int): String =
        "${(value shr 24) and 0xFF}.${(value shr 16) and 0xFF}.${(value shr 8) and 0xFF}.${value and 0xFF}"
}
