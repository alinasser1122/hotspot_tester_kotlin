package com.hotspot.cardtester.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hotspot.cardtester.state.MacNetwork
import com.hotspot.cardtester.state.NetworkDevice
import androidx.compose.material.icons.filled.Memory
import com.hotspot.cardtester.ui.components.LabeledField
import com.hotspot.cardtester.ui.components.LtrText
import com.hotspot.cardtester.ui.components.bottomBorder
import com.hotspot.cardtester.ui.components.dashedBorder
import com.hotspot.cardtester.ui.components.topBorder
import com.hotspot.cardtester.ui.components.SectionCard
import com.hotspot.cardtester.ui.components.SolidButton
import com.hotspot.cardtester.ui.components.StatusPill
import com.hotspot.cardtester.ui.theme.AppColors
import com.hotspot.cardtester.ui.theme.AppText
import com.hotspot.cardtester.ui.theme.LocalLang
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Sp
import kotlinx.coroutines.launch

private val MAC_REGEX = Regex("^([0-9A-F]{2}:){5}[0-9A-F]{2}$")

/** Screen 3 — «إدارة عناوين MAC»: real OS network data only, no fabricated rows. */
@Composable
fun MacManagementScreen() {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val net = remember(context) { MacNetwork(context) }

    var devices by remember { mutableStateOf(emptyList<NetworkDevice>()) }
    var selectedIp by remember { mutableStateOf<String?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var localIp by remember { mutableStateOf<String?>(null) }
    var originalMac by remember { mutableStateOf<String?>(null) }
    var newMac by rememberSaveable { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // (text, isError)

    fun refresh() {
        localIp = net.connectedLocalIp()
        originalMac = net.localMac()
        devices = net.readArp()
        if (selectedIp == null || devices.none { it.ip == selectedIp }) {
            selectedIp = devices.firstOrNull { it.isLocal }?.ip ?: devices.firstOrNull()?.ip
        }
    }

    LaunchedEffect(Unit) { refresh() }

    fun startScan() {
        if (scanning) return
        scanning = true
        scope.launch {
            localIp = net.connectedLocalIp()
            originalMac = net.localMac()
            devices = net.scanActive()
            if (selectedIp == null || devices.none { it.ip == selectedIp }) {
                selectedIp = devices.firstOrNull { it.isLocal }?.ip ?: devices.firstOrNull()?.ip
            }
            scanning = false
        }
    }

    val selected = devices.firstOrNull { it.ip == selectedIp }

    Scaffold(
        containerColor = p.background,
        topBar = { MacTopBar(deviceCount = devices.size) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Sp.sm, vertical = Sp.sm),
                verticalArrangement = Arrangement.spacedBy(Sp.sm),
            ) {
                // 1. Network Scan Action — only the real IP assigned on connection
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Text(lang.t("فحص الشبكة المحلية", "Local network scan"), style = AppText.titleMd.copy(color = p.onSurface))
                            Spacer(Modifier.height(Sp.xs))
                            LtrText(localIp ?: "—", AppText.monoSm.copy(color = p.onSurfaceVariant))
                        }
                        StatusPill(
                            text = if (localIp != null) lang.t("متصل", "Connected") else lang.t("غير متصل", "Offline"),
                            bg = if (localIp != null) AppColors.successContainer else AppColors.errorContainer,
                            fg = if (localIp != null) AppColors.onSuccessContainer else AppColors.onErrorContainer,
                        )
                    }
                    Spacer(Modifier.height(Sp.sm))
                    SolidButton(
                        text = if (scanning) lang.t("فحص", "Scan") + " (${net.doneHosts}/${net.totalHosts})" else lang.t("فحص الشبكة", "Scan network"),
                        icon = Icons.Filled.Radar,
                        bg = p.primary,
                        fg = p.onPrimary,
                        onClick = { startScan() },
                    )
                    if (scanning && net.totalHosts > 0) {
                        Spacer(Modifier.height(Sp.sm))
                        LinearProgressIndicator(
                            progress = { net.doneHosts.toFloat() / net.totalHosts },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = p.primary,
                            trackColor = p.outlineVariant,
                        )
                    }
                }

                // 2. Connected Devices Table — exact HTML design (1dp borders, outline/40 dividers)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.surface, RoundedCornerShape(16.dp))
                        .dashedBorder(p.outlineVariant, width = 1.5.dp, cornerRadius = 16.dp),
                ) {
                    // section header: bg-surface-container-low + border-b outline/50
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.surfaceContainerLow)
                            .bottomBorder(p.outlineVariant.copy(alpha = 0.5f))
                            .padding(horizontal = Sp.lg, vertical = Sp.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(lang.t("الأجهزة المتصلة", "Connected devices"), style = AppText.titleMd.copy(color = p.onSurface), modifier = Modifier.weight(1f))
                        Text(lang.t("التعديل للمحول المحلي فقط", "Editable: local adapter only"), style = AppText.labelSm.copy(color = p.onSurfaceVariant))
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        // thead: bg-surface-container + border-b outline/50 + divide-x outline/40
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(p.surfaceContainer)
                                .bottomBorder(p.outlineVariant.copy(alpha = 0.5f)),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "IP Address",
                                style = AppText.labelSm.copy(color = p.onSurface),
                                modifier = Modifier.weight(1f).padding(horizontal = Sp.md, vertical = Sp.sm),
                            )
                            Text(
                                "MAC Address",
                                style = AppText.labelSm.copy(color = p.onSurface),
                                modifier = Modifier
                                    .weight(1f)
                                    .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                    .padding(horizontal = Sp.md, vertical = Sp.sm),
                            )
                        }
                        // tbody: divide-y outline/40, divide-x outline/40
                        if (devices.isEmpty()) {
                            Text(
                                lang.t("لا توجد أجهزة حقيقية مكتشفة — تأكد من الاتصال بالشبكة ثم اضغط «فحص الشبكة».", "No devices found. Connect to the network and press Scan network."),
                                style = AppText.bodySm.copy(color = p.onSurfaceVariant),
                                modifier = Modifier.padding(Sp.lg),
                            )
                        } else {
                            devices.forEachIndexed { index, d ->
                                val isSel = d.ip == selectedIp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (index > 0) Modifier.topBorder(p.outlineVariant.copy(alpha = 0.4f)) else Modifier)
                                        .background(if (isSel) p.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                                        .clickable {
                                            selectedIp = d.ip
                                            // Copy the selected device's MAC into the "New MAC" field.
                                            newMac = d.mac.takeIf { MAC_REGEX.matches(it) } ?: newMac
                                            feedback = null
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = Sp.md, vertical = Sp.md),
                                        horizontalAlignment = Alignment.Start,
                                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Sp.xs),
                        ) {
                            LtrText(d.ip, AppText.monoSm.copy(color = p.onSurface))
                            if (d.isLocal) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(p.primaryContainer)
                                        .padding(horizontal = Sp.xs, vertical = 2.dp),
                                ) {
                                    Text(lang.t("محلي · قابل للتعديل", "Local · editable"), style = AppText.labelSm.copy(color = p.onPrimaryContainer))
                                }
                            }
                        }
                                        if (d.iface.isNotBlank()) {
                                            Text(d.iface, style = AppText.bodySm.copy(color = p.onSurfaceVariant))
                                        }
                                    }
                                    LtrText(
                                        d.mac,
                                        AppText.monoSm.copy(color = p.onSurface),
                                        modifier = Modifier
                                            .weight(1f)
                                            .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                            .padding(horizontal = Sp.md, vertical = Sp.md),
                                    )
                                }
                            }
                        }
                    }
                }

                // 3, 4, 5. Selected Device Details & MAC Management
                SectionCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Text(
                                if (selected?.isLocal == true) lang.t("الجهاز المحلي", "Local device") else lang.t("جهاز متصل", "Connected device"),
                                style = AppText.titleMd.copy(color = p.onSurface),
                            )
                            Text(lang.t("تفاصيل الجهاز وخيارات إدارة MAC", "Device details and MAC options"), style = AppText.bodySm.copy(color = p.onSurfaceVariant))
                        }
                        Spacer(Modifier.width(Sp.sm))
                        val isLocal = selected?.isLocal == true
                        StatusPill(
                            text = if (isLocal) lang.t("قابل للتعديل", "Editable") else lang.t("غير قابل للتعديل", "Not editable"),
                            bg = if (isLocal) AppColors.successContainer else p.surfaceContainer,
                            fg = if (isLocal) AppColors.onSuccessContainer else p.onSurface,
                        )
                    }
                    Spacer(Modifier.height(Sp.md))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.surfaceContainerLow, RoundedCornerShape(8.dp))
                            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(Sp.md),
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Text("IP Address", style = AppText.labelSm.copy(color = p.onSurfaceVariant))
                            Spacer(Modifier.height(Sp.xs))
                            LtrText(selected?.ip ?: "—", AppText.monoMd.copy(color = p.onSurface))
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Text(lang.t("MAC الحالي", "Current MAC"), style = AppText.labelSm.copy(color = p.onSurfaceVariant))
                            Spacer(Modifier.height(Sp.xs))
                            LtrText(selected?.mac ?: "—", AppText.monoSm.copy(color = p.onSurface))
                        }
                    }

                    Spacer(Modifier.height(Sp.md))
                    LabeledField(
                        label = lang.t("عنوان MAC الجديد", "New MAC address"),
                        value = newMac,
                        onValueChange = { newMac = it.uppercase().take(17) },
                        trailingHint = "XX:XX:XX:XX:XX:XX",
                        trailingLtr = true,
                        icon = Icons.Filled.Memory,
                        mono = true,
                        ltr = true,
                        keyboardType = KeyboardType.Text,
                        hint = "XX:XX:XX:XX:XX:XX",
                    )

                    if (selected != null && !selected.isLocal) {
                        Spacer(Modifier.height(Sp.md))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.warningContainer, RoundedCornerShape(8.dp))
                                .padding(Sp.md),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(Icons.Filled.Info, null, tint = AppColors.onWarningContainer, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(Sp.sm))
                            Text(
                                lang.t("لا يمكن تغيير MAC لجهاز آخر عن بُعد من خلال فحص الشبكة. التغيير متاح لمحول الشبكة المحلي فقط.", "You cannot change the MAC of another device remotely. Change is available for the local network adapter only."),
                                style = AppText.bodySm.copy(color = AppColors.onWarningContainer),
                            )
                        }
                    }

                    if (selected != null && selected.isLocal) {
                        Spacer(Modifier.height(Sp.md))
                        SolidButton(
                            text = lang.t("تطبيق MAC الجديد", "Apply new MAC"),
                            icon = Icons.Filled.Edit,
                            bg = p.primary,
                            fg = p.onPrimary,
                            onClick = {
                                val val2 = newMac.trim().uppercase()
                                feedback = if (!MAC_REGEX.matches(val2)) {
                                    "يرجى إدخال عنوان MAC صالح بصيغة XX:XX:XX:XX:XX:XX." to true
                                } else {
                                    "لا يسمح نظام أندرويد بتغيير عنوان MAC الفعلي بدون صلاحيات الجذر. MAC الحالي: ${originalMac ?: "غير متاح"}" to true
                                }
                            },
                        )
                        Spacer(Modifier.height(Sp.sm))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    newMac = ""
                                    feedback = "تمت استعادة عنوان MAC الأصلي: ${originalMac ?: "غير متاح"}" to false
                                }
                                .background(p.surfaceContainer, RoundedCornerShape(8.dp))
                                .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = Sp.lg, vertical = Sp.md),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.RestartAlt, null, tint = p.onSurface, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(Sp.sm))
                                Text(
                                    lang.t("استعادة MAC الأصلي", "Restore original MAC") + " (${originalMac ?: "—"})",
                                    style = AppText.labelMd.copy(color = p.onSurface),
                                )
                            }
                        }
                    }

                    feedback?.let { (msg, isError) ->
                        Spacer(Modifier.height(Sp.md))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isError) AppColors.errorContainer else AppColors.successContainer,
                                    RoundedCornerShape(8.dp),
                                )
                                .padding(horizontal = Sp.md, vertical = Sp.sm),
                        ) {
                            Text(
                                msg,
                                style = AppText.bodySm.copy(
                                    color = if (isError) AppColors.onErrorContainer else AppColors.onSuccessContainer,
                                ),
                            )
                        }
                    }
                }
            }
        }
        }
    }

/** 1dp vertical divider along the left edge of a table cell (mirrors `divide-x`). */
private fun Modifier.leftDivider(color: Color, width: Dp = 1.dp): Modifier = drawBehind {
    val w = width.toPx()
    drawLine(color, Offset(0f, 0f), Offset(0f, size.height), w)
}

@Composable
private fun MacTopBar(deviceCount: Int) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Surface(color = p.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(72.dp)
                .bottomBorder(p.outlineVariant)
                .padding(horizontal = Sp.pageMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(p.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Lan, null, tint = p.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(Sp.sm))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(lang.t("إدارة عناوين MAC", "MAC address manager"), style = AppText.titleLg.copy(color = p.onSurface))
                Text(lang.t("فحص الشبكة المحلية ومحول الجهاز", "Local network scan and device adapter"), style = AppText.bodySm.copy(color = p.onSurfaceVariant))
            }
            Spacer(Modifier.width(Sp.sm))
            StatusPill(
                text = if (lang.en) "$deviceCount devices" else if (deviceCount == 1) "جهاز واحد" else "$deviceCount أجهزة",
                bg = p.surfaceContainer,
                fg = p.onSurface,
            )
        }
    }
}
