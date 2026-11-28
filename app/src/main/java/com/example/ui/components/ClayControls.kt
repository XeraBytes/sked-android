package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ScheduleTheme

/**
 * Crisp Swiss flat primary CTA button with zero shadows/bevels and >= 48 dp touch target.
 */
@Composable
fun ClayPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = ScheduleTheme.colors.sagePrimary,
    contentColor: Color = ScheduleTheme.colors.sageOnPrimary,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    shape: Shape = RoundedCornerShape(10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val planner = ScheduleTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.985f else 1f,
        animationSpec = tween(80),
        label = "flatButtonScale"
    )

    val effectiveBg = if (enabled) containerColor else planner.clayInsetTrack
    val effectiveFg = if (enabled) contentColor else planner.inkSecondary
    val borderColor = when {
        isFocused -> planner.inkPrimary
        !enabled -> planner.ruleStrong
        else -> containerColor
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = effectiveBg,
        contentColor = effectiveFg,
        shadowElevation = 0.dp,
        border = BorderStroke(if (isFocused) 2.dp else 1.dp, borderColor)
    ) {
        Box(propagateMinConstraints = true) {
            CompositionLocalProvider(LocalContentColor provides effectiveFg) {
                Row(
                    modifier = Modifier.padding(contentPadding),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Clean 1dp hairline-bordered secondary button with >= 48 dp touch target.
 */
@Composable
fun PaperOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isActive: Boolean = false,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    shape: Shape = RoundedCornerShape(10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val planner = ScheduleTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bg = when {
        isActive -> planner.sageContainer
        else -> planner.paperSheet
    }
    val fg = when {
        !enabled -> planner.inkSecondary.copy(alpha = 0.6f)
        isActive -> planner.sageOnContainer
        else -> contentColor
    }
    val stroke = when {
        isFocused -> planner.inkPrimary
        borderColor != null -> borderColor
        isActive -> planner.sagePrimary
        else -> planner.ruleStrong
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = bg,
        contentColor = fg,
        shadowElevation = 0.dp,
        border = BorderStroke(if (isFocused || isActive) 1.5.dp else 1.dp, stroke)
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Row(
                modifier = Modifier.padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

/**
 * Flat architectural selectable chip: sharp hairline border when idle, high-contrast ink fill when selected.
 */
@Composable
fun ClaySelectableSurface(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    shape: Shape = RoundedCornerShape(10.dp),
    role: Role = Role.Tab,
    content: @Composable () -> Unit
) {
    val planner = ScheduleTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor = when {
        selected -> planner.inkPrimary
        isHighlighted -> planner.paperSheet
        else -> planner.paperSheet
    }
    val borderColor = when {
        isFocused -> planner.sagePrimary
        selected -> planner.inkPrimary
        isHighlighted -> planner.inkPrimary.copy(alpha = 0.45f)
        else -> planner.ruleFine
    }
    val contentColor = if (selected) planner.paperSheet else planner.inkPrimary

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
            .semantics { this.selected = selected }
            .clip(shape)
            .background(bgColor, shape)
            .border(
                width = if (isFocused || selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = role,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}
