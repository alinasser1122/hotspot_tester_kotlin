package com.hotspot.cardtester.ui.theme

import androidx.compose.animation.core.CubicBezierEasing

/** Durations and curves from the original transition tokens (mirrors Flutter `Motion`). */
object Motion {
    const val stateChangeMs = 100
    const val navSwitchMs = 200
    const val surfaceEnterMs = 250
    const val surfaceExitMs = 150

    /** Flutter `Curves.easeOut` = Cubic(0.0, 0.0, 0.58, 1.0). */
    val stateChange = CubicBezierEasing(0.0f, 0.0f, 0.58f, 1.0f)

    /** Flutter `Cubic(0.2, 0.0, 0.0, 1.0)`. */
    val navSwitch = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val surfaceEnter = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    /** Flutter `Cubic(0.3, 0.0, 1.0, 1.0)`. */
    val surfaceExit = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)
}
