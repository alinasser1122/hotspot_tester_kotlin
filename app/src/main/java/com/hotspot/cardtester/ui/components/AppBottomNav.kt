package com.hotspot.cardtester.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hotspot.cardtester.ui.theme.AppText
import com.hotspot.cardtester.ui.theme.LocalLang
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Motion
import com.hotspot.cardtester.ui.theme.Sp

/** Ordered by priority: الاتصال → السجل → إدارة MAC → المتصفح. */
enum class AppScreen(val label: String, val labelEn: String, val icon: ImageVector) {
    Settings("الاتصال", "Connect", Icons.Filled.Tune),
    EventLog("السجل", "Log", Icons.Filled.ReceiptLong),
    MacManagement("إدارة MAC", "MAC", Icons.Filled.Lan),
    MiniBrowser("المتصفح", "Browser", Icons.Filled.Public),
}

/** Shared 3-screen bottom navigation with the animated `nav-switch` pill + scale. */
@Composable
fun AppBottomNav(
    current: AppScreen,
    onSelect: (AppScreen) -> Unit,
) {
    val p = LocalPalette.current
    Surface(color = p.surface) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = p.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Sp.xs, vertical = Sp.xs),
                horizontalArrangement = Arrangement.spacedBy(Sp.xs),
            ) {
                AppScreen.entries.forEach { screen ->
                    BottomNavItem(
                        screen = screen,
                        selected = screen == current,
                        onClick = { onSelect(screen) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    screen: AppScreen,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalPalette.current
    val lang = LocalLang.current
    val bg by animateColorAsState(
        targetValue = if (selected) p.primaryContainer else Color.Transparent,
        animationSpec = tween(Motion.navSwitchMs, easing = Motion.navSwitch),
        label = "navBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) p.primary else p.onSurfaceVariant,
        animationSpec = tween(Motion.navSwitchMs, easing = Motion.navSwitch),
        label = "navFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = tween(Motion.navSwitchMs, easing = Motion.navSwitch),
        label = "navScale",
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = Sp.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .background(bg, CircleShape)
                .padding(horizontal = Sp.md, vertical = Sp.xs),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = screen.icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(Sp.xs))
        Text(if (lang.en) screen.labelEn else screen.label, style = AppText.labelSm.copy(color = fg))
    }
}
