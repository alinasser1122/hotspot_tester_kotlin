package com.hotspot.cardtester.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hotspot.cardtester.model.ResultKind
import com.hotspot.cardtester.ui.theme.AppColors
import com.hotspot.cardtester.ui.theme.AppText
import com.hotspot.cardtester.ui.theme.LocalPalette
import com.hotspot.cardtester.ui.theme.Motion
import com.hotspot.cardtester.ui.theme.Sp

/** 1dp line along the bottom edge, matching Flutter's `Border(bottom: BorderSide(...))`. */
fun Modifier.bottomBorder(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawLine(
        color = color,
        start = Offset(0f, size.height - stroke / 2f),
        end = Offset(size.width, size.height - stroke / 2f),
        strokeWidth = stroke,
    )
}

/** 1dp line along the top edge, matching Flutter's `Border(top: BorderSide(...))`. */
fun Modifier.topBorder(color: Color): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    drawLine(
        color = color,
        start = Offset(0f, stroke / 2f),
        end = Offset(size.width, stroke / 2f),
        strokeWidth = stroke,
    )
}

/** Dashed rounded outer border — matches the dashed table outline in the reference designs. */
fun Modifier.dashedBorder(
    color: Color,
    width: Dp = 1.5.dp,
    cornerRadius: Dp = 12.dp,
    dashLength: Dp = 7.dp,
    gapLength: Dp = 5.dp,
): Modifier = drawBehind {
    val stroke = Stroke(
        width = width.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength.toPx(), gapLength.toPx()), 0f),
        cap = StrokeCap.Butt,
    )
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = stroke,
    )
}

/** Text forced to LTR paragraph direction — mirrors Flutter's `textDirection: TextDirection.ltr`. */
@Composable
fun LtrText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(text = text, modifier = modifier, style = style, color = color, maxLines = maxLines, overflow = overflow)
    }
}

/**
 * Unified surface card (Section Card) — matches `bg-light-surface + rounded-md + border`
 * from Flutter's `SectionCard`.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(Sp.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 1.dp,
                shape = shape,
                ambientColor = Color(0x0D000000),
                spotColor = Color(0x0D000000),
            )
            .background(p.surface, shape)
            .border(1.dp, p.outlineVariant, shape)
            .padding(padding),
        content = content,
    )
}

/**
 * Text input replicating Flutter's `InputDecoration`:
 * filled surfaceContainerLow, 1dp outlineVariant border (1.5dp primary when focused), 8dp radius,
 * optional 20dp leading icon, optional LTR direction, hidden counter when maxLength is set.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    hint: String? = null,
    textStyle: TextStyle = AppText.bodyMd,
    hintStyle: TextStyle = AppText.bodyMd,
    containerColor: Color = LocalPalette.current.surfaceContainer,
    ltr: Boolean = false,
    maxLength: Int? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    verticalPadding: Dp = Sp.md,
    onImeAction: (() -> Unit)? = null,
) {
    val p = LocalPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) p.primary else p.outlineVariant,
        animationSpec = tween(Motion.stateChangeMs, easing = Motion.stateChange),
        label = "fieldBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (focused) 1.5.dp else 1.dp,
        animationSpec = tween(Motion.stateChangeMs, easing = Motion.stateChange),
        label = "fieldBorderWidth",
    )
    val shape = RoundedCornerShape(8.dp)
    val direction = if (ltr) LayoutDirection.Ltr else LocalLayoutDirection.current

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        BasicTextField(
            value = value,
            onValueChange = { newValue ->
                onValueChange(if (maxLength != null) newValue.take(maxLength) else newValue)
            },
            modifier = modifier,
            singleLine = true,
            textStyle = textStyle.copy(color = p.onSurface, textAlign = TextAlign.Start),
            cursorBrush = SolidColor(p.primary),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (onImeAction != null) ImeAction.Search else ImeAction.Default,
            ),
            keyboardActions = KeyboardActions(onSearch = { onImeAction?.invoke() }),
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(containerColor, shape)
                        .border(borderWidth, borderColor, shape)
                        .padding(horizontal = Sp.lg, vertical = verticalPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = p.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(Sp.sm))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && hint != null) {
                            Text(
                                text = hint,
                                style = hintStyle.copy(color = p.onSurfaceVariant),
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                    if (trailingIcon != null) {
                        Spacer(Modifier.width(Sp.sm))
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            tint = p.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
        )
    }
}

/**
 * Unified text field with a label above it, optional trailing hint, optional mono style and LTR mode.
 * Mirrors Flutter's `LabeledField`.
 */
@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailingHint: String? = null,
    trailingLtr: Boolean = false,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    mono: Boolean = false,
    ltr: Boolean = false,
    maxLength: Int? = null,
    verticalPadding: Dp = Sp.md,
    hint: String? = null,
) {
    val p = LocalPalette.current
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = AppText.labelMd.copy(color = p.onSurface))
            if (trailingHint != null) {
                if (trailingLtr) {
                    LtrText(
                        text = trailingHint,
                        style = AppText.monoSm.copy(color = p.onSurfaceVariant),
                    )
                } else {
                    Text(
                        text = trailingHint,
                        style = AppText.labelSm.copy(color = p.onSurfaceVariant),
                    )
                }
            }
        }
        Spacer(Modifier.height(Sp.xs))
        AppTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            icon = icon,
            trailingIcon = trailingIcon,
            textStyle = if (mono) AppText.monoMd else AppText.bodyMd,
            ltr = ltr,
            maxLength = maxLength,
            keyboardType = keyboardType,
            verticalPadding = verticalPadding,
            hint = hint,
        )
    }
}

/** Colored result badge — mirrors Flutter's `StatusPill`. */
@Composable
fun StatusPill(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(bg, CircleShape)
            .padding(horizontal = Sp.sm, vertical = Sp.xs),
    ) {
        Text(text = text, style = AppText.labelSm.copy(color = fg), maxLines = 1)
    }
}

/** StatusPill colored from a [ResultKind] (success / error / warning containers). */
@Composable
fun StatusPill(
    kind: ResultKind,
    text: String,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (kind) {
        ResultKind.Success -> AppColors.successContainer to AppColors.onSuccessContainer
        ResultKind.Error -> AppColors.errorContainer to AppColors.onErrorContainer
        ResultKind.Warning -> AppColors.warningContainer to AppColors.onWarningContainer
    }
    StatusPill(text = text, bg = bg, fg = fg, modifier = modifier)
}

@Composable
fun StatusPillSuccess(text: String, modifier: Modifier = Modifier) {
    StatusPill(text = text, bg = AppColors.successContainer, fg = AppColors.onSuccessContainer, modifier = modifier)
}

/** Solid primary button — mirrors Flutter's `SolidButton`. */
@Composable
fun SolidButton(
    text: String,
    onClick: () -> Unit,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    minHeight: Dp = 48.dp,
    fillWidth: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .height(minHeight),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        contentPadding = PaddingValues(0.dp),
        elevation = null,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(Sp.sm))
        }
        Text(text = text, style = AppText.labelLg.copy(color = fg))
    }
}
