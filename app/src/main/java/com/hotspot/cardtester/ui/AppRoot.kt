package com.hotspot.cardtester.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hotspot.cardtester.state.LabController
import com.hotspot.cardtester.ui.components.AppBottomNav
import com.hotspot.cardtester.ui.components.AppScreen
import com.hotspot.cardtester.ui.screens.ConnectionSettingsScreen
import com.hotspot.cardtester.ui.screens.MacManagementScreen
import com.hotspot.cardtester.ui.screens.MiniBrowserScreen
import com.hotspot.cardtester.ui.screens.OperationsLogScreen
import com.hotspot.cardtester.ui.theme.HotspotCardTesterTheme
import com.hotspot.cardtester.ui.theme.Lang
import com.hotspot.cardtester.ui.theme.LocalLang
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Motion

/**
 * App root — RTL Arabic, light/dark following system, 3-screen navigation with a shared
 * animated bottom bar and fade + 4% horizontal slide screen transitions.
 */
@Composable
fun HotspotCardTesterApp(lab: LabController = viewModel()) {
    val darkTheme = when (lab.themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    HotspotCardTesterTheme(darkTheme = darkTheme) {
        val lang = Lang(lab.language == "en")
        CompositionLocalProvider(
            LocalLayoutDirection provides if (lang.en) LayoutDirection.Ltr else LayoutDirection.Rtl,
            LocalLang provides lang,
        ) {
            val p = LocalPalette.current
            var screen by rememberSaveable { mutableStateOf(AppScreen.Settings) }

            Scaffold(
                containerColor = p.background,
                bottomBar = { AppBottomNav(current = screen, onSelect = { screen = it }) },
            ) { innerPadding ->
                Surface(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    color = p.background,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val enter = fadeIn(
                            animationSpec = tween(Motion.surfaceEnterMs, easing = Motion.surfaceEnter),
                        ) + slideInHorizontally(
                            animationSpec = tween(Motion.surfaceEnterMs, easing = Motion.surfaceEnter),
                            initialOffsetX = { (it * 0.04f).toInt() },
                        )
                        val exit = fadeOut(
                            animationSpec = tween(Motion.surfaceExitMs, easing = Motion.surfaceExit),
                        ) + slideOutHorizontally(
                            animationSpec = tween(Motion.surfaceExitMs, easing = Motion.surfaceExit),
                            targetOffsetX = { (it * 0.04f).toInt() },
                        )

                        AnimatedVisibility(visible = screen == AppScreen.Settings, enter = enter, exit = exit) {
                            ConnectionSettingsScreen(lab = lab, onOpenLog = { screen = AppScreen.EventLog })
                        }
                        AnimatedVisibility(visible = screen == AppScreen.EventLog, enter = enter, exit = exit) {
                            OperationsLogScreen(lab = lab, onBack = { screen = AppScreen.Settings })
                        }
                        AnimatedVisibility(visible = screen == AppScreen.MacManagement, enter = enter, exit = exit) {
                            MacManagementScreen()
                        }
                        AnimatedVisibility(visible = screen == AppScreen.MiniBrowser, enter = enter, exit = exit) {
                            MiniBrowserScreen(lab = lab, onBack = { screen = AppScreen.Settings })
                        }
                    }
                }
            }

            // MiniBrowser handles its own WebView back stack; other screens return to Settings.
            BackHandler(enabled = screen != AppScreen.Settings && screen != AppScreen.MiniBrowser) {
                screen = AppScreen.Settings
            }
        }
    }
}
