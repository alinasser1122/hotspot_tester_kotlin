package com.hotspot.cardtester.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hotspot.cardtester.model.OperationEntry
import com.hotspot.cardtester.model.OperationType
import com.hotspot.cardtester.model.ResultKind
import com.hotspot.cardtester.state.LabController
import com.hotspot.cardtester.ui.components.LtrText
import com.hotspot.cardtester.ui.components.LabeledField
import com.hotspot.cardtester.ui.components.SectionCard
import com.hotspot.cardtester.ui.components.StatusPill
import com.hotspot.cardtester.ui.components.bottomBorder
import com.hotspot.cardtester.ui.components.dashedBorder
import com.hotspot.cardtester.ui.components.topBorder
import com.hotspot.cardtester.ui.theme.AppColors
import com.hotspot.cardtester.ui.theme.AppText
import com.hotspot.cardtester.ui.theme.LocalLang
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Sp

/** Screen 2 — «مراقبة التنفيذ» (port of the provided Live Execution Monitor HTML). */
@Composable
fun OperationsLogScreen(
    lab: LabController,
    onBack: () -> Unit,
) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val clipboard = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    var selectedEntry by remember { mutableStateOf<OperationEntry?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf<String?>(null) }
    var cardFilterMode by remember { mutableStateOf(0) } // 0 none, 1 successful cards, 2 all cards
    var tableFilter by remember { mutableStateOf(0) } // 0 all, 1 success, 2 fail, 3 login, 4 logout
    var httpFilter by remember { mutableStateOf(0) } // 0 all, 1 2xx, 2 3xx, 3 4xx, 4 5xx, 5 error
    var searchInput by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(searchInput) {
        kotlinx.coroutines.delay(300)
        searchQuery = searchInput
    }
    var autoCopiedCard by remember { mutableStateOf<String?>(null) }
    var lastAutoCopiedOpId by remember { mutableStateOf(0) }

    val successfulCards = lab.operations
        .filter { it.opType == OperationType.Login && it.kind == ResultKind.Success }
        .map { it.card }
    val cardList: List<String> = when (cardFilterMode) {
        1 -> successfulCards
        2 -> lab.operations.map { it.card }
        else -> emptyList()
    }.let { LinkedHashSet(it).toList() }
        .filter { searchQuery.isBlank() || it.contains(searchQuery, ignoreCase = true) }

    // Automatically copy each newly successful card to the clipboard.
    val latestSuccess = lab.operations.firstOrNull {
        it.opType == OperationType.Login && it.kind == ResultKind.Success
    }
    LaunchedEffect(latestSuccess?.id) {
        val ev = latestSuccess
        if (ev != null && ev.id != lastAutoCopiedOpId) {
            clipboard.setText(AnnotatedString(ev.card))
            lastAutoCopiedOpId = ev.id
            autoCopiedCard = ev.card
        }
    }

    fun copy(text: String) {
        clipboard.setText(AnnotatedString(text))
    }

    // Reveal the detail / export panels when they open (they sit below the long event table).
    LaunchedEffect(selectedEntry?.id, exportFormat) {
        if (selectedEntry != null || exportFormat != null) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Scaffold(
        containerColor = p.background,
        topBar = {
            MonitorTopBar(
                onBack = onBack,
                onExport = { exportFormat = it },
            )
        },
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
                    .verticalScroll(scrollState)
                    .padding(horizontal = Sp.sm, vertical = Sp.sm),
                verticalArrangement = Arrangement.spacedBy(Sp.xs),
            ) {
                // 1. Execution Status & Controls
                SectionCard(padding = androidx.compose.foundation.layout.PaddingValues(Sp.sm)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val statusBg = when (lab.runStatus) {
                            "متوقف مؤقتاً" -> AppColors.warningContainer to AppColors.onWarningContainer
                            "متوقف" -> p.surfaceContainer to p.onSurface
                            "خطأ" -> AppColors.errorContainer to AppColors.onErrorContainer
                            else -> AppColors.successContainer to AppColors.onSuccessContainer
                        }
                        val statusText = when (lab.runStatus) {
                            "متوقف مؤقتاً" -> lang.t("متوقف مؤقتاً", "Paused")
                            "متوقف" -> lang.t("متوقف", "Stopped")
                            "مكتمل" -> lang.t("مكتمل", "Completed")
                            "خطأ" -> lang.t("خطأ", "Error")
                            "يعمل" -> lang.t("يعمل", "Running")
                            else -> lab.runStatus
                        }
                        StatusPill(text = statusText, bg = statusBg.first, fg = statusBg.second)
                        Spacer(Modifier.width(Sp.xs))
                        LtrText(lab.elapsedText, AppText.monoSm.copy(color = p.onSurface))
                        Spacer(Modifier.weight(1f))
                        Text(lang.t("الكرت الجاري:", "Current card:"), style = AppText.labelSm.copy(color = p.onSurfaceVariant))
                        Spacer(Modifier.width(Sp.xs))
                        LtrText(lab.currentCard, AppText.monoSm.copy(color = p.onSurface))
                    }
                    Spacer(Modifier.height(Sp.sm))
                    LinearProgressIndicator(
                        progress = { lab.progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        color = p.primary,
                        trackColor = p.surfaceContainer,
                    )
                    Spacer(Modifier.height(Sp.xs))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${lab.progressPercent}%", style = AppText.labelSm.copy(color = p.onSurfaceVariant))
                        Spacer(Modifier.weight(1f))
                        Text(
                            lang.t("منجز", "Done") + ": ${lab.processedCards} • " + lang.t("متبقي", "Left") + ": ${(lab.totalCards - lab.processedCards).coerceAtLeast(0)}",
                            style = AppText.labelSm.copy(color = p.onSurfaceVariant),
                        )
                    }
                    Spacer(Modifier.height(Sp.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth().topBorder(p.outlineVariant).padding(top = Sp.sm),
                        horizontalArrangement = Arrangement.spacedBy(Sp.xs),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (lab.running) {
                                        if (lab.paused) lab.resume() else lab.pause()
                                    } else {
                                        lab.start()
                                    }
                                }
                                .background(p.primary, RoundedCornerShape(8.dp))
                                .padding(horizontal = Sp.sm, vertical = Sp.sm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (lab.running && !lab.paused) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    null,
                                    tint = p.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(Sp.xs))
                                Text(
                                    if (lab.paused) lang.t("استئناف", "Resume") else if (lab.running) lang.t("إيقاف مؤقت", "Pause") else lang.t("بدء", "Start"),
                                    style = AppText.labelSm.copy(color = p.onPrimary),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { lab.stop() }
                                .background(AppColors.errorContainer, RoundedCornerShape(8.dp))
                                .padding(horizontal = Sp.sm, vertical = Sp.sm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Stop, null, tint = AppColors.onErrorContainer, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(Sp.xs))
                                Text(lang.t("إيقاف نهائي", "Stop"), style = AppText.labelSm.copy(color = AppColors.onErrorContainer))
                            }
                        }
                    }
                }

                // 2. Statistics Cards
                Row(horizontalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    StatCard(lang.t("إجمالي الكروت", "Total cards"), lab.totalCards.toString(), p.onSurface, Modifier.weight(1f))
                    StatCard(lang.t("الكروت المعالجة", "Processed"), lab.processedCards.toString(), p.onSurface, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    StatCard(lang.t("عمليات ناجحة", "Success"), lab.successOps.toString(), AppColors.onSuccessContainer, Modifier.weight(1f))
                    StatCard(lang.t("عمليات فاشلة", "Failed"), lab.failedOps.toString(), AppColors.onErrorContainer, Modifier.weight(1f))
                }

                // Auto-copy notice for the latest successful card
                if (autoCopiedCard != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.successContainer, RoundedCornerShape(8.dp))
                            .padding(horizontal = Sp.sm, vertical = Sp.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            lang.t("تم نسخ الكرت الناجح تلقائيًا:", "Latest successful card copied:"),
                            style = AppText.labelSm.copy(color = AppColors.onSuccessContainer),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(Sp.xs))
                        LtrText(autoCopiedCard!!, AppText.monoSm.copy(color = AppColors.onSuccessContainer))
                        Spacer(Modifier.width(Sp.xs))
                        Icon(
                            Icons.Filled.ContentCopy,
                            null,
                            tint = AppColors.onSuccessContainer,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Search through all used cards
                LabeledField(
                    label = lang.t("بحث في الكروت المستخدمة", "Search used cards"),
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    icon = Icons.Filled.Search,
                    hint = lang.t("أدخل رقم كرت للبحث", "Enter a card number"),
                    mono = true,
                    ltr = true,
                )
                Spacer(Modifier.height(Sp.xs))
                // 3. Card filters & copy (compact chips; expands on demand)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    MonitorChip(lang.t("الكروت الناجحة", "Successful cards"), cardFilterMode == 1) {
                        cardFilterMode = if (cardFilterMode == 1) 0 else 1
                    }
                    MonitorChip(lang.t("الكروت", "Cards"), cardFilterMode == 2) {
                        cardFilterMode = if (cardFilterMode == 2) 0 else 2
                    }
                    if (cardFilterMode != 0 && cardList.isNotEmpty()) {
                        Spacer(Modifier.weight(1f))
                        MonitorChip(lang.t("نسخ الكل", "Copy all") + " (${cardList.size})", false) { copy(cardList.joinToString("\n")) }
                    }
                }
                if (cardFilterMode != 0 && cardList.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.surfaceContainerLow, RoundedCornerShape(8.dp))
                            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(Sp.sm),
                    ) {
                        cardList.forEach { card ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { copy(card) }
                                    .padding(vertical = Sp.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LtrText(card, AppText.monoSm.copy(color = p.onSurface), modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ContentCopy, "نسخ الكرت", tint = p.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // 4. Live Event Log Table + Clear Confirmation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.surface, RoundedCornerShape(16.dp))
                        .dashedBorder(p.outlineVariant.copy(alpha = 0.85f), width = 1.5.dp, cornerRadius = 16.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.surfaceContainerLow)
                            .bottomBorder(p.outlineVariant.copy(alpha = 0.5f))
                            .padding(horizontal = Sp.lg, vertical = Sp.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(lang.t("سجل الأحداث المباشر", "Live event log"), style = AppText.titleMd.copy(color = p.onSurface), modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { confirmClear = true }
                                .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = Sp.sm, vertical = Sp.xs),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DeleteSweep, null, tint = AppColors.onErrorContainer, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(Sp.xs))
                                Text(lang.t("مسح السجل", "Clear log"), style = AppText.labelSm.copy(color = AppColors.onErrorContainer))
                            }
                        }
                    }
                    if (confirmClear) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.errorContainer)
                                .bottomBorder(p.outlineVariant.copy(alpha = 0.4f))
                                .padding(horizontal = Sp.lg, vertical = Sp.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(lang.t("تأكيد مسح جميع أحداث الجلسة؟", "Clear all session events?"), style = AppText.bodySm.copy(color = AppColors.onErrorContainer), modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(Sp.xs))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        lab.clearSessionLog()
                                        selectedEntry = null
                                        autoCopiedCard = null
                                        lastAutoCopiedOpId = 0
                                        confirmClear = false
                                    }
                                    .background(AppColors.error, RoundedCornerShape(8.dp))
                                    .padding(horizontal = Sp.sm, vertical = Sp.xs),
                            ) {
                                Text(lang.t("تأكيد", "Confirm"), style = AppText.labelSm.copy(color = AppColors.onError))
                            }
                            Spacer(Modifier.width(Sp.xs))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { confirmClear = false }
                                    .background(p.surface, RoundedCornerShape(8.dp))
                                    .padding(horizontal = Sp.sm, vertical = Sp.xs),
                            ) {
                                Text(lang.t("إلغاء", "Cancel"), style = AppText.labelSm.copy(color = p.onSurface))
                            }
                        }
                    }
                    val filteredRows = lab.operations.filter { o ->
                        val matchFilter = when (tableFilter) {
                            1 -> o.kind == ResultKind.Success
                            2 -> o.kind != ResultKind.Success
                            3 -> o.opType == OperationType.Login
                            4 -> o.opType == OperationType.Logout
                            else -> true
                        }
                        val code = o.httpCode.toIntOrNull()
                        val matchHttp = when (httpFilter) {
                            1 -> code != null && code in 200..299
                            2 -> code != null && code in 300..399
                            3 -> code != null && code in 400..499
                            4 -> code != null && code in 500..599
                            5 -> code == null
                            else -> true
                        }
                        val matchSearch = searchQuery.isBlank() || o.card.contains(searchQuery, ignoreCase = true)
                        matchFilter && matchHttp && matchSearch
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = Sp.sm, vertical = Sp.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Sp.xs),
                    ) {
                        MonitorChip(lang.t("الكل", "All"), tableFilter == 0) { tableFilter = 0 }
                        MonitorChip(lang.t("ناجحة", "Success"), tableFilter == 1) { tableFilter = 1 }
                        MonitorChip(lang.t("فاشلة", "Failed"), tableFilter == 2) { tableFilter = 2 }
                        MonitorChip("Login", tableFilter == 3) { tableFilter = 3 }
                        MonitorChip("Logout", tableFilter == 4) { tableFilter = 4 }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = Sp.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Sp.xs),
                    ) {
                        Text("HTTP:", style = AppText.labelSm.copy(color = p.onSurfaceVariant))
                        MonitorChip(lang.t("الكل", "All"), httpFilter == 0) { httpFilter = 0 }
                        MonitorChip("2xx", httpFilter == 1) { httpFilter = 1 }
                        MonitorChip("3xx", httpFilter == 2) { httpFilter = 2 }
                        MonitorChip("4xx", httpFilter == 3) { httpFilter = 3 }
                        MonitorChip("5xx", httpFilter == 4) { httpFilter = 4 }
                        MonitorChip(lang.t("خطأ", "Error"), httpFilter == 5) { httpFilter = 5 }
                        Spacer(Modifier.width(Sp.xs))
                        Text(
                            lang.t("النتائج", "Results") + ": ${filteredRows.size}",
                            style = AppText.labelSm.copy(color = p.onSurfaceVariant),
                        )
                    }
                    // Table header (RTL, divide-x-reverse outline/40)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.surfaceContainer)
                            .bottomBorder(p.outlineVariant.copy(alpha = 0.5f)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val headers = listOf("#" to 0.7f, lang.t("الكرت", "Card") to 2.0f, lang.t("العملية", "Op") to 0.9f, "HTTP" to 1.0f, "Length" to 0.9f, "ms" to 0.8f)
                    headers.forEachIndexed { i, (label, w) ->
                        Text(
                            label,
                            style = AppText.labelSm.copy(color = p.onSurface),
                            modifier = Modifier
                                .weight(w)
                                .then(if (i > 0) Modifier.leftDivider(p.outlineVariant.copy(alpha = 0.4f)) else Modifier)
                                .padding(horizontal = Sp.sm, vertical = Sp.sm),
                        )
                    }
                    }
                    val rows = filteredRows.take(100)
                    if (rows.isEmpty()) {
                        Text(
                            lang.t("بانتظار بدء التنفيذ من شاشة إعدادات الاتصال...", "Waiting for a run from the connection screen..."),
                            style = AppText.bodySm.copy(color = p.onSurfaceVariant),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Sp.md, vertical = Sp.lg),
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        rows.forEachIndexed { index, o ->
                            val code = o.httpCode.toIntOrNull()
                            val pillBg = when {
                                code != null && code in 200..299 -> AppColors.successContainer to AppColors.onSuccessContainer
                                code != null && code in 300..399 -> AppColors.warningContainer to AppColors.onWarningContainer
                                else -> AppColors.errorContainer to AppColors.onErrorContainer
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (index > 0) Modifier.topBorder(p.outlineVariant.copy(alpha = 0.4f)) else Modifier)
                                    .then(if (selectedEntry?.id == o.id) Modifier.leftDivider(p.primary, 3.dp) else Modifier)
                                    .clickable { selectedEntry = o }
                                    .background(if (selectedEntry?.id == o.id) p.primaryContainer else Color.Transparent),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LtrText(
                                    o.id.toString(),
                                    AppText.monoSm.copy(color = p.onSurfaceVariant),
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .padding(horizontal = Sp.sm, vertical = Sp.sm),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    modifier = Modifier
                                        .weight(2.0f)
                                        .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = Sp.sm, vertical = Sp.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    LtrText(
                                        o.card,
                                        AppText.monoSm.copy(color = p.onSurface),
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        "نسخ الكرت",
                                        tint = p.primary,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { copy(o.card) },
                                    )
                                }
                                LtrText(
                                    o.opType.name,
                                    AppText.monoSm.copy(color = p.onSurface),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = Sp.sm, vertical = Sp.sm),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = Sp.sm, vertical = Sp.sm),
                                ) {
                                    StatusPill(o.httpCode, pillBg.first, pillBg.second)
                                }
                                LtrText(
                                    "${o.length}B",
                                    AppText.monoSm.copy(color = p.onSurfaceVariant),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = Sp.sm, vertical = Sp.sm),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                LtrText(
                                    "${o.ms}ms",
                                    AppText.monoSm.copy(color = p.onSurface),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .leftDivider(p.outlineVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = Sp.sm, vertical = Sp.sm),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // 5. Selected Event Detail Panel (Credentials Masked)
                selectedEntry?.let { ev ->
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(lang.t("تفاصيل الحدث المحدد", "Selected event details"), style = AppText.titleMd.copy(color = p.onSurface), modifier = Modifier.weight(1f))
                            Text(
                                lang.t("إغلاق", "Close"),
                                style = AppText.labelSm.copy(color = p.primary),
                                modifier = Modifier.clickable { selectedEntry = null },
                            )
                        }
                        Spacer(Modifier.height(Sp.sm))
                        val endpoint = ev.detail.substringBefore(" • ")
                        val detailText = buildString {
                            append("Seq: #${ev.id}\n")
                            append("Card: ${ev.card}\n")
                            append("Operation: ${ev.opType}\n")
                            append("Endpoint: $endpoint\n")
                            append("Credentials: [MASKED ••••••••]\n")
                            append("HTTP: ${ev.httpCode}\n")
                            append("Latency: ${ev.ms}ms | Status: ${ev.resultLabel}\n")
                            append(ev.detail.substringAfter(" • "))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(p.surfaceContainerLow, RoundedCornerShape(8.dp))
                                .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(Sp.md),
                        ) {
                            LtrText(detailText, AppText.monoSm.copy(color = p.onSurface))
                        }
                    }
                }

                // Export Preview Panel
                exportFormat?.let { fmt ->
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(lang.t("تصدير السجل", "Export log") + " ($fmt)", style = AppText.titleMd.copy(color = p.onSurface), modifier = Modifier.weight(1f))
                            Text(
                                lang.t("إغلاق", "Close"),
                                style = AppText.labelSm.copy(color = p.primary),
                                modifier = Modifier.clickable { exportFormat = null },
                            )
                        }
                        Spacer(Modifier.height(Sp.sm))
                        val preview = if (fmt == "CSV") {
                            buildString {
                                append("seq,card,operation,http,ms,result,time\n")
                                lab.operations.forEach { o ->
                                    append("${o.id},${o.card},${o.opType},${o.httpCode},${o.ms},${o.resultLabel},${o.time}\n")
                                }
                            }
                        } else {
                            lab.operations.joinToString("\n") { o ->
                                "#${o.id} [${o.time}] ${o.opType} ${o.card} -> HTTP ${o.httpCode} (${o.ms}ms)"
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(p.surfaceContainerLow, RoundedCornerShape(8.dp))
                                .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(Sp.sm)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            LtrText(preview, AppText.monoSm.copy(color = p.onSurface))
                        }
                    }
                }
            }
        }
        }
    }

@Composable
private fun MonitorTopBar(onBack: () -> Unit, onExport: (String) -> Unit) {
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
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
                    .background(p.surfaceContainerLow, CircleShape)
                    .border(1.dp, p.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = p.onSurface, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(Sp.sm))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(lang.t("مراقبة التنفيذ", "Execution monitor"), style = AppText.titleLg.copy(color = p.onSurface))
                Text(lang.t("متابعة العمليات لحظياً", "Live operation tracking"), style = AppText.bodySm.copy(color = p.onSurfaceVariant))
            }
            listOf("CSV", "TXT").forEach { label ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onExport(label) }
                        .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = Sp.sm, vertical = Sp.xs),
                ) {
                    Text(label, style = AppText.labelSm.copy(color = p.onSurface))
                }
                Spacer(Modifier.width(Sp.xs))
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(p.surface, RoundedCornerShape(16.dp))
            .border(1.dp, p.outlineVariant, RoundedCornerShape(16.dp))
            .padding(Sp.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = AppText.labelSm.copy(color = p.onSurfaceVariant), modifier = Modifier.weight(1f))
        Spacer(Modifier.width(Sp.xs))
        LtrText(value, AppText.titleMd.copy(color = valueColor))
    }
}

@Composable
private fun MonitorChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(if (selected) p.primaryContainer else p.surface, RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) p.primary else p.outlineVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = Sp.sm, vertical = Sp.xs),
    ) {
        Text(label, style = AppText.labelSm.copy(color = if (selected) p.onPrimaryContainer else p.onSurfaceVariant))
    }
}

/** 1dp vertical divider along the left edge of a cell (mirrors `divide-x-reverse`). */
private fun Modifier.leftDivider(color: Color, width: Dp = 1.dp): Modifier = drawBehind {
    val w = width.toPx()
    drawLine(color, Offset(0f, 0f), Offset(0f, size.height), w)
}
