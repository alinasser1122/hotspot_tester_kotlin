package com.hotspot.cardtester.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.hotspot.cardtester.state.LabController
import com.hotspot.cardtester.ui.components.AppTextField
import com.hotspot.cardtester.ui.components.LtrText
import com.hotspot.cardtester.ui.theme.AppColors
import com.hotspot.cardtester.ui.theme.AppText
import com.hotspot.cardtester.ui.theme.LocalLang
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Sp

/** Screen 4 — «متصفح ويب مصغّر» (port of the provided MiniBrowser HTML with a real WebView). */
@Composable
fun MiniBrowserScreen(
    lab: LabController,
    onBack: () -> Unit,
) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var urlText by rememberSaveable { mutableStateOf(lab.lastBrowserUrl.ifBlank { lab.loginUrl }) }
    var currentUrl by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // (text, isError)
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    val webView = remember(context) { WebView(context.applicationContext) }

    fun normalizeInput(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val explicitScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(trimmed)
        val looksLikeUrl = when {
            trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true) -> true
            explicitScheme -> false // non-http scheme (e.g. javascript:, file:) is not a valid URL here
            trimmed.startsWith("www.", ignoreCase = true) -> true
            trimmed.contains(" ") -> false
            Regex("^[\\w-]+(\\.[\\w-]+)+(:\\d+)?(/.*)?$").matches(trimmed) -> true
            trimmed.startsWith("localhost", ignoreCase = true) -> true
            Regex("^\\d{1,3}(\\.\\d{1,3}){3}(:\\d+)?(/.*)?$").matches(trimmed) -> true
            else -> false
        }
        val candidate = if (looksLikeUrl) {
            if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) trimmed
            else "http://$trimmed"
        } else {
            "https://www.google.com/search?q=" + android.net.Uri.encode(trimmed)
        }
        return try {
            val uri = android.net.Uri.parse(candidate)
            if (uri.scheme?.lowercase() in listOf("http", "https") && !uri.host.isNullOrBlank()) candidate else null
        } catch (_: Exception) {
            null
        }
    }

    fun navigateTo(raw: String) {
        val target = normalizeInput(raw)
        if (target == null) {
            notice = "يرجى إدخال رابط صحيح أو كلمة بحث." to true
            return
        }
        notice = null
        urlText = target
        lab.setLastBrowserUrl(target)
        loading = true
        progress = 10
        webView.loadUrl(target)
    }

    LaunchedEffect(Unit) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                loading = true
                currentUrl = url ?: ""
                canGoBack = view?.canGoBack() == true
                canGoForward = view?.canGoForward() == true
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                loading = false
                progress = 100
                currentUrl = url ?: ""
                canGoBack = view?.canGoBack() == true
                canGoForward = view?.canGoForward() == true
            }
            override fun onReceivedError(view: WebView?, request: android.webkit.WebResourceRequest?, error: android.webkit.WebResourceError?) {
                notice = "تعذر تحميل الصفحة: ${error?.description ?: "خطأ شبكة"}" to true
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress = newProgress
            }
        }
        if (urlText.isNotBlank()) navigateTo(urlText)
    }

    DisposableEffect(Unit) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    BackHandler(enabled = true) {
        if (canGoBack) webView.goBack() else onBack()
    }

    Scaffold(
        containerColor = p.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(p.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .padding(horizontal = Sp.pageMargin, vertical = Sp.sm),
            ) {
                // Browser Toolbar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.surface, RoundedCornerShape(12.dp))
                    .border(1.dp, p.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(Sp.xs),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ToolbarIconButton(Icons.AutoMirrored.Filled.ArrowForward, enabled = true) {
                        onBack()
                    }
                    Spacer(Modifier.width(4.dp))
                    ToolbarIconButton(Icons.AutoMirrored.Filled.ArrowForward, enabled = canGoBack) {
                        webView.goBack()
                    }
                    Spacer(Modifier.width(4.dp))
                    ToolbarIconButton(Icons.AutoMirrored.Filled.ArrowBack, enabled = canGoForward) {
                        webView.goForward()
                    }
                    Spacer(Modifier.width(4.dp))
                    ToolbarIconButton(Icons.Filled.Refresh, enabled = true) {
                        navigateTo(currentUrl.ifEmpty { urlText })
                    }
                    Spacer(Modifier.width(4.dp))
                    AppTextField(
                        value = urlText,
                        onValueChange = { urlText = it },
                        modifier = Modifier.weight(1f),
                        hint = lang.t("ابحث في Google أو أدخل رابطًا...", "Search Google or enter a URL..."),
                        textStyle = AppText.monoSm,
                        hintStyle = AppText.monoSm,
                        ltr = true,
                        keyboardType = KeyboardType.Text,
                        verticalPadding = 6.dp,
                        onImeAction = { navigateTo(urlText) },
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { navigateTo(urlText) }
                            .background(p.primary, RoundedCornerShape(8.dp))
                            .padding(horizontal = Sp.sm, vertical = 8.dp),
                    ) {
                        Text(if (urlText.trim().let { it.startsWith("http://", true) || it.startsWith("https://", true) || it.startsWith("www.", true) || it.contains(".") && !it.contains(" ") }) lang.t("انتقال", "Go") else lang.t("بحث", "Search"),
                            style = AppText.labelSm.copy(color = p.onPrimary))
                    }
                    Spacer(Modifier.width(4.dp))
                    ToolbarIconButton(Icons.Filled.ContentCopy, enabled = true) {
                        val target = currentUrl.ifEmpty { urlText }
                        clipboard.setText(AnnotatedString(target))
                        notice = (if (lang.en) "Current URL copied." else "تم نسخ الرابط الحالي.") to false
                    }
                    Spacer(Modifier.width(4.dp))
                    ToolbarIconButton(Icons.Filled.OpenInBrowser, enabled = true) {
                        val target = currentUrl.ifEmpty { normalizeInput(urlText).orEmpty() }
                        if (target.isNotBlank()) {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                            } catch (_: Exception) {
                                notice = (if (lang.en) "No external browser found." else "لا يوجد متصفح خارجي.") to true
                            }
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    ToolbarIconButton(Icons.Filled.DeleteSweep, enabled = true, tint = AppColors.onErrorContainer) {
                        webView.stopLoading()
                        webView.clearHistory()
                        webView.loadUrl("about:blank")
                        urlText = ""
                        currentUrl = ""
                        progress = 0
                        loading = false
                        canGoBack = false
                        canGoForward = false
                        notice = (if (lang.en) "Session cleared." else "تم مسح جلسة التصفح وتحرير الصفحة.") to false
                    }
                }
                Spacer(Modifier.height(Sp.xs))
                LinearProgressIndicator(
                    progress = { if (loading) (progress.coerceIn(0, 100) / 100f) else 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = p.primary,
                    trackColor = p.surfaceContainer,
                )
                notice?.let { (msg, isError) ->
                    Spacer(Modifier.height(Sp.xs))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isError) AppColors.errorContainer else AppColors.successContainer,
                                RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = Sp.sm, vertical = Sp.xs),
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

            Spacer(Modifier.height(Sp.sm))

            // Real WebView Frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(p.surface, RoundedCornerShape(16.dp))
                    .border(1.dp, p.outlineVariant, RoundedCornerShape(16.dp)),
            ) {
                AndroidView(factory = { webView }, modifier = Modifier.fillMaxSize())
                if (loading) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(Sp.sm)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.surface, RoundedCornerShape(999.dp))
                            .border(1.dp, p.outlineVariant, RoundedCornerShape(999.dp))
                            .padding(horizontal = Sp.sm, vertical = Sp.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = p.primary,
                        )
                        Spacer(Modifier.width(Sp.xs))
                        Text(
                            lang.t("جارٍ التحميل", "Loading") + "... $progress%",
                            style = AppText.labelSm.copy(color = p.onSurface),
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .background(p.surfaceContainerLow, RoundedCornerShape(8.dp))
            .border(1.dp, p.outlineVariant, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint ?: if (enabled) p.onSurface else p.outlineVariant, modifier = Modifier.size(16.dp))
    }
}
