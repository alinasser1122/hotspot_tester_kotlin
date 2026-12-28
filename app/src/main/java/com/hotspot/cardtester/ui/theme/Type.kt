package com.hotspot.cardtester.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.hotspot.cardtester.R

/**
 * Bundled fonts (downloaded from Google Fonts, same families as the Flutter google_fonts setup):
 *  - Alexandria (variable)          → headings
 *  - IBM Plex Sans Arabic (static)  → body / labels
 *  - Source Code Pro (variable)     → numeric / monospace values
 */
@OptIn(ExperimentalTextApi::class)
private val Alexandria = FontFamily(
    Font(
        resId = R.font.alexandria_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.alexandria_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.alexandria_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)

private val IbmPlexSansArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, weight = FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, weight = FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, weight = FontWeight.SemiBold),
)

@OptIn(ExperimentalTextApi::class)
private val SourceCodePro = FontFamily(
    Font(
        resId = R.font.source_code_pro_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.source_code_pro_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.source_code_pro_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)

/** Text styles mirroring Flutter `AppText` (size / line-height / weight, letterSpacing = 0). */
object AppText {
    private val lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )

    private fun headline(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
        fontFamily = Alexandria,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        letterSpacing = 0.sp,
        lineHeightStyle = lineHeightStyle,
    )

    private fun body(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
        fontFamily = IbmPlexSansArabic,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        letterSpacing = 0.sp,
        lineHeightStyle = lineHeightStyle,
    )

    private fun mono(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
        fontFamily = SourceCodePro,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        lineHeightStyle = lineHeightStyle,
    )

    val titleLg = headline(22, 28, FontWeight.SemiBold)
    val titleMd = headline(20, 26, FontWeight.SemiBold)
    val titleSm = headline(18, 24, FontWeight.SemiBold)

    val bodyLg = body(20, 28, FontWeight.Normal)
    val bodyMd = body(18, 24, FontWeight.Normal)
    val bodySm = body(16, 22, FontWeight.Normal)

    val labelLg = body(18, 24, FontWeight.SemiBold)
    val labelMd = body(16, 20, FontWeight.SemiBold)
    val labelSm = body(16, 18, FontWeight.Medium)

    val monoMd = mono(17, 22, FontWeight.Medium)
    val monoSm = mono(16, 20, FontWeight.Medium)
}
