package com.hotspot.cardtester.net

import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

/** Result of one HTTP attempt. Cookies are carried in memory only and never logged. */
data class HttpResult(
    /** HTTP status code, or null when no response was received. */
    val code: Int?,
    val ms: Int,
    /** Null when a response was received; a short safe message otherwise. */
    val error: String?,
    val timeout: Boolean,
    /** "name=value" pairs from Set-Cookie headers (used only for the logout request). */
    val cookies: List<String>,
    /** Response body bytes drained (capped at MAX_DRAIN_BYTES). */
    val length: Int = 0,
)

/**
 * Minimal GET client on top of HttpURLConnection:
 *  - explicit connect/read timeouts,
 *  - no automatic redirect following (prevents being bounced to unlisted hosts),
 *  - no cookie persistence ("Connection: close", cookies returned per response only).
 */
class HttpEngine(
    private val connectTimeoutMs: Int = 5000,
    private val readTimeoutMs: Int = 5000,
) {
    @Volatile
    private var current: HttpURLConnection? = null

    /** Aborts the in-flight request (used by the manual Stop button). */
    fun cancelCurrent() {
        try {
            current?.disconnect()
        } catch (_: Exception) {
        }
    }

    fun execute(url: String, cookieHeader: String? = null, userAgent: String? = null): HttpResult {
        val startNs = System.nanoTime()
        var conn: HttpURLConnection? = null
        try {
            val u = URL(url)
            val scheme = u.protocol.lowercase()
            if (scheme != "http" && scheme != "https") {
                return HttpResult(null, 0, "مخطط غير مدعوم: $scheme", false, emptyList(), 0)
            }
            conn = (u.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("Accept", "*/*")
                setRequestProperty("Connection", "close")
                if (!userAgent.isNullOrEmpty()) setRequestProperty("User-Agent", userAgent)
                if (!cookieHeader.isNullOrEmpty()) setRequestProperty("Cookie", cookieHeader)
            }
            current = conn
            val code = conn.responseCode
            val ms = ((System.nanoTime() - startNs) / 1_000_000L).toInt()
            // Drain (bounded) so the connection closes cleanly; body content is not stored/logged.
            var total = 0
            try {
                val stream = if (code in 200..399) conn.inputStream else conn.errorStream
                stream?.use { input ->
                    val buf = ByteArray(4096)
                    while (total < MAX_DRAIN_BYTES) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        total += n
                    }
                }
            } catch (_: Exception) {
            }
            return HttpResult(code, ms, null, false, parseCookies(conn), total)
        } catch (e: SocketTimeoutException) {
            val ms = ((System.nanoTime() - startNs) / 1_000_000L).toInt()
            return HttpResult(null, ms, "انتهت المهلة (${e.message ?: "timeout"})", true, emptyList(), 0)
        } catch (e: IOException) {
            val ms = ((System.nanoTime() - startNs) / 1_000_000L).toInt()
            val msg = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            return HttpResult(null, ms, "خطأ اتصال: $msg", false, emptyList(), 0)
        } catch (e: Exception) {
            val ms = ((System.nanoTime() - startNs) / 1_000_000L).toInt()
            val msg = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            return HttpResult(null, ms, "خطأ: $msg", false, emptyList(), 0)
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {
            }
            if (current === conn) current = null
        }
    }

    private fun parseCookies(conn: HttpURLConnection): List<String> {
        val fields = conn.headerFields ?: return emptyList()
        val out = ArrayList<String>()
        for ((k, v) in fields) {
            if (k != null && k.equals("Set-Cookie", ignoreCase = true)) {
                for (raw in v) {
                    val pair = raw.substringBefore(';').trim()
                    if (pair.contains('=')) out.add(pair)
                }
            }
        }
        return out
    }

    companion object {
        private const val MAX_DRAIN_BYTES = 64 * 1024
    }
}
