package com.hotspot.cardtester.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/** Tiny in-app localization helper: Arabic is the default, English is optional. */
data class Lang(val en: Boolean) {
    fun t(ar: String, enText: String): String = if (en) enText else ar
}

val LocalLang = staticCompositionLocalOf { Lang(false) }
