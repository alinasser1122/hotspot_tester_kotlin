package com.hotspot.cardtester.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private fun paletteScheme(p: AppPalette, dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        background = p.background,
        onBackground = p.onBackground,
        surface = p.surface,
        onSurface = p.onSurface,
        surfaceVariant = p.surfaceContainerLow,
        onSurfaceVariant = p.onSurfaceVariant,
        surfaceContainerLow = p.surfaceContainerLow,
        surfaceContainer = p.surfaceContainer,
        surfaceContainerHigh = p.surfaceContainerHigh,
        surfaceContainerHighest = p.surfaceContainerHigh,
        outline = p.outline,
        outlineVariant = p.outlineVariant,
        error = AppColors.error,
        onError = AppColors.onError,
    )
} else {
    lightColorScheme(
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        background = p.background,
        onBackground = p.onBackground,
        surface = p.surface,
        onSurface = p.onSurface,
        surfaceVariant = p.surfaceContainerLow,
        onSurfaceVariant = p.onSurfaceVariant,
        surfaceContainerLow = p.surfaceContainerLow,
        surfaceContainer = p.surfaceContainer,
        surfaceContainerHigh = p.surfaceContainerHigh,
        surfaceContainerHighest = p.surfaceContainerHigh,
        outline = p.outline,
        outlineVariant = p.outlineVariant,
        error = AppColors.error,
        onError = AppColors.onError,
    )
}

private val AppTypography = Typography(
    titleLarge = AppText.titleLg,
    titleMedium = AppText.titleMd,
    titleSmall = AppText.titleSm,
    bodyLarge = AppText.bodyLg,
    bodyMedium = AppText.bodyMd,
    bodySmall = AppText.bodySm,
    labelLarge = AppText.labelLg,
    labelMedium = AppText.labelMd,
    labelSmall = AppText.labelSm,
)

/** Mirrors Flutter's `AppTheme.light` / `AppTheme.dark` + `ThemeMode.system`. */
@Composable
fun HotspotCardTesterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) AppPalette.Dark else AppPalette.Light
    val colorScheme = paletteScheme(palette, darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
