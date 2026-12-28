package com.hotspot.cardtester.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hotspot.cardtester.model.LiveLogEntry
import com.hotspot.cardtester.model.ResultKind
import com.hotspot.cardtester.state.LabController
import com.hotspot.cardtester.ui.components.LabeledField
import com.hotspot.cardtester.ui.components.LtrText
import com.hotspot.cardtester.ui.components.SectionCard
import com.hotspot.cardtester.ui.components.SolidButton
import com.hotspot.cardtester.ui.components.StatusPillSuccess
import com.hotspot.cardtester.ui.components.bottomBorder
import com.hotspot.cardtester.ui.components.topBorder
import com.hotspot.cardtester.ui.theme.AppColors
import com.hotspot.cardtester.ui.theme.AppPalette
import com.hotspot.cardtester.ui.theme.AppText
import com.hotspot.cardtester.ui.theme.LocalLang
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Motion
import com.hotspot.cardtester.ui.theme.Sp
import com.hotspot.cardtester.util.Placeholder

/**
 * Screen 1 — «إعدادات الاتصال»: a direct port of Flutter's `ConnectionSettingsScreen`.
 */
@Composable
fun ConnectionSettingsScreen(
    lab: LabController,
    onOpenLog: () -> Unit,
) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(lab.message) {
        val msg = lab.message
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            lab.clearMessage()
        }
    }

    // Text-field contents mirror the Flutter TextEditingControllers created in initState().
    // Every field starts empty — the user enters real values (no demo data).
    var loginUrl by rememberSaveable { mutableStateOf(lab.loginUrl) }
    var logoutUrl by rememberSaveable { mutableStateOf(lab.logoutUrl) }
    var cardLengthText by rememberSaveable { mutableStateOf(if (lab.cardLength > 0) lab.cardLength.toString() else "") }
    var cardPrefixText by rememberSaveable { mutableStateOf(lab.cardPrefix) }
    var originalCardText by rememberSaveable { mutableStateOf(lab.originalCard) }
    var requiredCardsText by rememberSaveable { mutableStateOf(if (lab.requiredCards > 0) lab.requiredCards.toString() else "") }
    var speedText by rememberSaveable { mutableStateOf(if (lab.requestsPerSecond > 0) lab.requestsPerSecond.toString() else "") }

    Scaffold(
        containerColor = p.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                AppearanceBar(lab)
                SectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.surfaceContainerHigh, RoundedCornerShape(8.dp))
                            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(Sp.md),
                        verticalArrangement = Arrangement.spacedBy(Sp.sm),
                    ) {
                        Text(lang.t("الروابط", "Links"), style = AppText.labelMd.copy(color = p.onSurface))
                        LabeledField(
                            label = "Login URL",
                            value = loginUrl,
                            onValueChange = {
                                loginUrl = it
                                lab.setLoginUrl(it)
                            },
                            icon = Icons.Filled.Login,
                            mono = true,
                            ltr = true,
                            hint = "http://.../login?username=@CARD@",
                            verticalPadding = Sp.sm,
                            trailingIcon = if (loginUrl.isBlank()) null else if (Placeholder.isValidHttpUrl(loginUrl) && Placeholder.contains(loginUrl)) Icons.Filled.Check else Icons.Filled.Close,
                        )
                        LabeledField(
                            label = "Logout URL",
                            value = logoutUrl,
                            onValueChange = {
                                logoutUrl = it
                                lab.setLogoutUrl(it)
                            },
                            icon = Icons.Filled.Logout,
                            mono = true,
                            ltr = true,
                            hint = "http://.../logout?username=@CARD@",
                            verticalPadding = Sp.sm,
                            trailingIcon = if (logoutUrl.isBlank()) null else if (Placeholder.isValidHttpUrl(logoutUrl) && Placeholder.contains(logoutUrl)) Icons.Filled.Check else Icons.Filled.Close,
                        )
                        Text(
                            text = lang.t("في بداية ونهاية رقم الكرت ضع علامة @", "Put @ at the start and end of the card number"),
                            style = AppText.bodySm.copy(color = p.primary),
                        )
                    }
                    Spacer(Modifier.height(Sp.md))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.surfaceContainerHigh, RoundedCornerShape(8.dp))
                            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(Sp.md),
                        verticalArrangement = Arrangement.spacedBy(Sp.sm),
                    ) {
                        Text(lang.t("إعدادات الكروت", "Card settings"), style = AppText.labelMd.copy(color = p.onSurface))
                        Row(verticalAlignment = Alignment.Top) {
                            LabeledField(
                                label = lang.t("طول الكرت", "Card length"),
                                value = cardLengthText,
                                onValueChange = { raw ->
                                    val v = raw.filter { it.isDigit() }.take(2)
                                    cardLengthText = v
                                    lab.setCardLength(v.toIntOrNull() ?: 0)
                                },
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Number,
                                mono = true,
                                verticalPadding = Sp.sm,
                            )
                            Spacer(Modifier.width(Sp.sm))
                            LabeledField(
                                label = lang.t("بداية الكرت", "Card prefix"),
                                value = cardPrefixText,
                                onValueChange = { raw ->
                                    val v = raw.filter { it.isDigit() }.take(5)
                                    cardPrefixText = v
                                    lab.setCardPrefix(v)
                                },
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Number,
                                mono = true,
                                ltr = true,
                                maxLength = 5,
                                hint = lang.t("أرقام", "Digits"),
                                verticalPadding = Sp.sm,
                                trailingIcon = if (cardPrefixText.isBlank()) null else if (cardPrefixText.length in 1..5) Icons.Filled.Check else Icons.Filled.Close,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Sp.sm),
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                LabeledField(
                                    label = lang.t("عدد الكروت", "Cards"),
                                    value = requiredCardsText,
                                    onValueChange = { raw ->
                                        val v = raw.filter { it.isDigit() }.take(5)
                                        requiredCardsText = v
                                        lab.setRequiredCards(v.toIntOrNull() ?: 0)
                                    },
                                    icon = Icons.Filled.ConfirmationNumber,
                                    keyboardType = KeyboardType.Number,
                                    mono = true,
                                    ltr = true,
                                    verticalPadding = Sp.sm,
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                LabeledField(
                                    label = lang.t("سرعة", "Speed"),
                                    value = speedText,
                                    onValueChange = { raw ->
                                        val v = raw.filter { it.isDigit() }.take(2)
                                        speedText = v
                                        lab.setSpeed(v.toIntOrNull() ?: 0)
                                    },
                                    trailingHint = lang.t("طلب/ث", "req/s"),
                                    icon = Icons.Filled.Speed,
                                    keyboardType = KeyboardType.Number,
                                    mono = true,
                                    ltr = true,
                                    verticalPadding = Sp.sm,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(Sp.md))
                    LabeledField(
                        label = lang.t("الكرت الأصلي (للتحقق)", "Original card (verify)"),
                        value = originalCardText,
                        onValueChange = { raw ->
                            originalCardText = raw
                            lab.setOriginalCard(raw)
                        },
                        icon = Icons.Filled.ConfirmationNumber,
                        mono = true,
                        ltr = true,
                        hint = lang.t("كرت صالح", "Valid card"),
                    )
                    Spacer(Modifier.height(Sp.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Sp.sm),
                    ) {
                        Box(modifier = Modifier.weight(1f)) { PreventDuplicatesRow(lab) }
                        Box(modifier = Modifier.weight(1f)) { UserAgentRow(lab) }
                    }
                    Spacer(Modifier.height(Sp.md))
                    if (lab.running || lab.processedCards > 0) {
                        RunProgress(lab)
                        Spacer(Modifier.height(Sp.md))
                    }
                    Spacer(Modifier.height(Sp.xs))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .topBorder(p.outlineVariant)
                            .padding(top = Sp.xs + Sp.sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Sp.sm),
                        ) {
                            SolidButton(
                                text = when {
                                    lab.verifying -> lang.t("جارٍ التحقق...", "Verifying...")
                                    lab.connectionStatus == "connected" -> lang.t("متصل", "Connected")
                                    lab.connectionStatus == "failed" -> lang.t("فشل الاتصال", "Failed")
                                    else -> lang.t("تحقق", "Verify")
                                },
                                icon = when {
                                    lab.connectionStatus == "connected" -> Icons.Filled.Check
                                    lab.connectionStatus == "failed" -> Icons.Filled.Close
                                    else -> Icons.Filled.PlayArrow
                                },
                                bg = when {
                                    lab.verifying -> p.surfaceContainerHigh
                                    lab.connectionStatus == "connected" -> AppColors.successContainer
                                    lab.connectionStatus == "failed" -> AppColors.errorContainer
                                    else -> p.surfaceContainerHigh
                                },
                                fg = when {
                                    lab.verifying -> p.primary
                                    lab.connectionStatus == "connected" -> AppColors.onSuccessContainer
                                    lab.connectionStatus == "failed" -> AppColors.onErrorContainer
                                    else -> p.primary
                                },
                                minHeight = 52.dp,
                                fillWidth = false,
                                modifier = Modifier.weight(1f),
                                onClick = { lab.verifyConnection() },
                            )
                            SolidButton(
                                text = if (lab.running) lang.t("إيقاف الاختبار", "Stop") else lang.t("ابدأ", "Start"),
                                icon = if (lab.running) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                bg = if (lab.running) AppColors.error else p.primary,
                                fg = if (lab.running) AppColors.onError else p.onPrimary,
                                minHeight = 52.dp,
                                fillWidth = false,
                                modifier = Modifier.weight(1f),
                                onClick = { lab.toggleRun() },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(Sp.lg))
                LiveLogCard(lab = lab, onOpenLog = onOpenLog)
            }
        }
        }
    }

@Composable
private fun AppearanceBar(lab: LabController) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(p.surface, RoundedCornerShape(12.dp))
            .border(1.dp, p.outlineVariant, RoundedCornerShape(12.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Sp.sm, vertical = Sp.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Sp.xs),
    ) {
        Text(lang.t("المظهر", "Theme"), style = AppText.labelSm.copy(color = p.onSurfaceVariant))
        ChoiceChip(lang.t("نظام", "System"), lab.themeMode == "system") { lab.setThemeMode("system") }
        ChoiceChip(lang.t("فاتح", "Light"), lab.themeMode == "light") { lab.setThemeMode("light") }
        ChoiceChip(lang.t("داكن", "Dark"), lab.themeMode == "dark") { lab.setThemeMode("dark") }
        Spacer(Modifier.width(Sp.xs))
        Text(lang.t("اللغة", "Language"), style = AppText.labelSm.copy(color = p.onSurfaceVariant))
        ChoiceChip("ع", lab.language == "ar") { lab.setLanguage("ar") }
        ChoiceChip("EN", lab.language == "en") { lab.setLanguage("en") }
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val p = LocalPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(if (selected) p.primaryContainer else p.surfaceContainer, RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) p.primary else p.outlineVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = Sp.sm, vertical = Sp.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = AppText.labelSm.copy(color = if (selected) p.onPrimaryContainer else p.onSurface),
            maxLines = 1,
        )
    }
}

@Composable
private fun RunProgress(lab: LabController) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(p.surfaceContainerHigh, RoundedCornerShape(8.dp))
            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
            .padding(Sp.md),
        horizontalAlignment = Alignment.Start,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = lang.t("تقدم الاختبار", "Run progress"),
                style = AppText.labelMd.copy(color = p.onSurface),
                modifier = Modifier.weight(1f),
            )
            LtrText(
                text = "${lab.processedCards} / ${lab.totalCards}  (${lab.progressPercent}%)",
                style = AppText.monoSm.copy(color = p.primary),
            )
        }
        Spacer(Modifier.height(Sp.sm))
        if (lab.waitingForUnblock) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = AppColors.warningContainer,
                trackColor = p.outlineVariant,
            )
            Spacer(Modifier.height(Sp.xs))
            Text(
                text = lang.t("تم حظر IP — بانتظار رفع الحظر", "IP blocked — waiting for unblock") + " (${lab.waitAttempt}, ${lab.waitSeconds}s)",
                style = AppText.bodySm.copy(color = p.onSurfaceVariant),
            )
        } else {
            LinearProgressIndicator(
                progress = { lab.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = p.primary,
                trackColor = p.outlineVariant,
            )
        }
    }
}

@Composable
private fun PreventDuplicatesRow(lab: LabController) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { lab.setPreventDuplicates(!lab.preventDuplicates) }
            .background(p.surfaceContainerHigh, RoundedCornerShape(8.dp))
            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = Sp.md, vertical = Sp.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(lang.t("منع التكرار", "Prevent duplicates"), style = AppText.titleSm.copy(color = p.onSurface))
            Text(
                if (lab.preventDuplicates) lang.t("مفعّل", "On") else lang.t("معطّل", "Off"),
                style = AppText.bodySm.copy(color = p.onSurfaceVariant),
            )
        }
        Switch(
            checked = lab.preventDuplicates,
            onCheckedChange = { lab.setPreventDuplicates(it) },
                            colors = SwitchDefaults.colors(
                    checkedThumbColor = p.onPrimary,
                    checkedTrackColor = p.primary,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = p.outline,
                uncheckedTrackColor = p.surfaceContainerHigh,
                uncheckedBorderColor = p.outline,
            ),
        )
    }
}

@Composable
private fun UserAgentRow(lab: LabController) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { lab.setUserAgentEnabled(!lab.userAgentEnabled) }
            .background(p.surfaceContainerHigh, RoundedCornerShape(8.dp))
            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = Sp.md, vertical = Sp.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
        ) {
            Text("User Agent", style = AppText.titleSm.copy(color = p.onSurface))
            Text(
                if (lab.userAgentEnabled) lang.t("مفعّل", "On") else lang.t("معطّل", "Off"),
                style = AppText.bodySm.copy(color = p.onSurfaceVariant),
            )
        }
        Switch(
            checked = lab.userAgentEnabled,
            onCheckedChange = { lab.setUserAgentEnabled(it) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = p.onPrimary,
                checkedTrackColor = p.primary,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = p.outline,
                uncheckedTrackColor = p.surfaceContainerHigh,
                uncheckedBorderColor = p.outline,
            ),
        )
    }
}

@Composable
private fun LiveLogCard(lab: LabController, onOpenLog: () -> Unit) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(p.surfaceContainer, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = p.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(Sp.sm))
            Text(
                text = lang.t("سجل الأحداث المباشر", "Live event log"),
                style = AppText.titleMd.copy(color = p.onSurface),
                modifier = Modifier.weight(1f),
            )
            // Equivalent of Flutter's TextButton.icon(icon: chevron_left 16, label: 'السجل الكامل').
            Row(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenLog)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Flutter's Icons.chevron_left has matchTextDirection: true → mirrored in RTL.
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = null,
                    tint = p.primary,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            if (rtl) scaleX = -1f
                        },
                )
                Spacer(Modifier.width(Sp.sm))
                Text(lang.t("السجل الكامل", "Full log"), style = AppText.labelSm.copy(color = p.primary))
            }
        }
        Spacer(Modifier.height(Sp.md))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.surfaceContainerHigh, RoundedCornerShape(8.dp))
                .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                .padding(Sp.md),
        ) {
            if (lab.liveLog.isEmpty()) {
                Text(
                    lang.t("لا توجد أحداث بعد — اضغط «ابدأ» لتشغيل الاختبار.", "No events yet. Press Start to run the test."),
                    style = AppText.bodySm.copy(color = p.onSurfaceVariant),
                )
            } else {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        lab.liveLog.forEachIndexed { i, entry ->
                            LiveLogRow(entry = entry)
                            if (i != lab.liveLog.lastIndex) {
                                Spacer(Modifier.height(Sp.xs))
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = p.outlineVariant.copy(alpha = 0.6f),
                                )
                                Spacer(Modifier.height(Sp.xs))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveLogRow(entry: LiveLogEntry) {
    val (bg, fg) = when (entry.kind) {
        ResultKind.Success -> AppColors.successContainer to AppColors.onSuccessContainer
        ResultKind.Error -> AppColors.errorContainer to AppColors.onErrorContainer
        ResultKind.Warning -> AppColors.warningContainer to AppColors.onWarningContainer
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "[${entry.time}] ${entry.opType} • ${entry.cardCode} -> HTTP ${entry.httpLabel}",
            style = AppText.monoSm.copy(color = fg),
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .background(bg, RoundedCornerShape(4.dp))
                .padding(horizontal = Sp.xs, vertical = 2.dp),
        ) {
            Text("${entry.ms}ms", style = AppText.monoSm.copy(color = fg))
        }
    }
}
