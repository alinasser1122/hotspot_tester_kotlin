package com.hotspot.cardtester.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colors copied literally from the Flutter `AppColors` (which came from the Stitch tailwind-config).
 * Property names mirror the Dart constants (lightPrimary, darkPrimary, successContainer, ...).
 */
object AppColors {
    // Status
    val success = Color(0xFF16A34A)
    val onSuccess = Color(0xFF052E16)
    val successContainer = Color(0xFFDCFCE7)
    val onSuccessContainer = Color(0xFF14532D)

    val error = Color(0xFFDC2626)
    val onError = Color(0xFFFFFFFF)
    val errorContainer = Color(0xFFFEE2E2)
    val onErrorContainer = Color(0xFF7F1D1D)

    val warning = Color(0xFFE59B25)
    val onWarning = Color(0xFF1B1C19)
    val warningContainer = Color(0xFFFEF3C7)
    val onWarningContainer = Color(0xFF78350F)

    // Light
    val lightPrimary = Color(0xFFA91F30)
    val lightOnPrimary = Color(0xFFFFFFFF)
    val lightPrimaryContainer = Color(0xFFFFEDEC)
    val lightOnPrimaryContainer = Color(0xFF680014)
    val lightBackground = Color(0xFFF7F5F0)
    val lightOnBackground = Color(0xFF1B1C19)
    val lightSurface = Color(0xFFFFFFFF)
    val lightOnSurface = Color(0xFF1B1C19)
    val lightSurfaceContainerLow = Color(0xFFF7F5F0)
    val lightSurfaceContainer = Color(0xFFF0EEE9)
    val lightSurfaceContainerHigh = Color(0xFFEAE8E3)
    val lightOnSurfaceVariant = Color(0xFF595753)
    val lightOutline = Color(0xFF8C8984)
    val lightOutlineVariant = Color(0xFFE6E3DF)

    // Dark
    val darkPrimary = Color(0xFFFFB3B2)
    val darkOnPrimary = Color(0xFF680014)
    val darkPrimaryContainer = Color(0xFF86001C)
    val darkOnPrimaryContainer = Color(0xFFFFDAD9)
    val darkBackground = Color(0xFF131411)
    val darkOnBackground = Color(0xFFE4E2DD)
    val darkSurface = Color(0xFF1B1C19)
    val darkOnSurface = Color(0xFFE4E2DD)
    val darkSurfaceContainerLow = Color(0xFF1B1C19)
    val darkSurfaceContainer = Color(0xFF1F201D)
    val darkSurfaceContainerHigh = Color(0xFF2A2A27)
    val darkOnSurfaceVariant = Color(0xFFC8C6C2)
    val darkOutline = Color(0xFF91918D)
    val darkOutlineVariant = Color(0xFF3A3A36)
}

/** Theme-aware color set — mirrors Flutter's `AppPalette` ThemeExtension. */
@Immutable
data class AppPalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
) {
    companion object {
        val Light = AppPalette(
            primary = AppColors.lightPrimary,
            onPrimary = AppColors.lightOnPrimary,
            primaryContainer = AppColors.lightPrimaryContainer,
            onPrimaryContainer = AppColors.lightOnPrimaryContainer,
            background = AppColors.lightBackground,
            onBackground = AppColors.lightOnBackground,
            surface = AppColors.lightSurface,
            onSurface = AppColors.lightOnSurface,
            surfaceContainerLow = AppColors.lightSurfaceContainerLow,
            surfaceContainer = AppColors.lightSurfaceContainer,
            surfaceContainerHigh = AppColors.lightSurfaceContainerHigh,
            onSurfaceVariant = AppColors.lightOnSurfaceVariant,
            outline = AppColors.lightOutline,
            outlineVariant = AppColors.lightOutlineVariant,
        )

        val Dark = AppPalette(
            primary = AppColors.darkPrimary,
            onPrimary = AppColors.darkOnPrimary,
            primaryContainer = AppColors.darkPrimaryContainer,
            onPrimaryContainer = AppColors.darkOnPrimaryContainer,
            background = AppColors.darkBackground,
            onBackground = AppColors.darkOnBackground,
            surface = AppColors.darkSurface,
            onSurface = AppColors.darkOnSurface,
            surfaceContainerLow = AppColors.darkSurfaceContainerLow,
            surfaceContainer = AppColors.darkSurfaceContainer,
            surfaceContainerHigh = AppColors.darkSurfaceContainerHigh,
            onSurfaceVariant = AppColors.darkOnSurfaceVariant,
            outline = AppColors.darkOutline,
            outlineVariant = AppColors.darkOutlineVariant,
        )
    }
}

val LocalPalette = staticCompositionLocalOf { AppPalette.Light }
