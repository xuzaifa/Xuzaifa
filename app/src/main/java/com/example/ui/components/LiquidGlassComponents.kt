package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLiquidPalette

/**
 * Renders the multi-stop gradient backdrop and gently floating radial-glow orbs
 * that give liquid-glass surfaces natural refraction across all API levels.
 */
@Composable
fun LiquidAmbientBackground(
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidPalette.current
    val transition = rememberInfiniteTransition(label = "ambient_orbs")

    val orb1Shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orb1",
    )
    val orb2Shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orb2",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val orb1Center = Offset(
                x = w * (0.12f + 0.08f * orb1Shift),
                y = h * (0.08f - 0.04f * orb1Shift),
            )
            val orb1Radius = maxOf(w, h) * 0.42f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbPrimary, Color.Transparent),
                    center = orb1Center,
                    radius = orb1Radius,
                ),
                radius = orb1Radius,
                center = orb1Center,
            )

            val orb2Center = Offset(
                x = w * (0.92f - 0.07f * orb2Shift),
                y = h * (0.38f + 0.06f * orb2Shift),
            )
            val orb2Radius = maxOf(w, h) * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbSecondary, Color.Transparent),
                    center = orb2Center,
                    radius = orb2Radius,
                ),
                radius = orb2Radius,
                center = orb2Center,
            )

            val orb3Center = Offset(
                x = w * (0.32f + 0.09f * orb1Shift),
                y = h * (0.92f - 0.05f * orb2Shift),
            )
            val orb3Radius = maxOf(w, h) * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbTertiary, Color.Transparent),
                    center = orb3Center,
                    radius = orb3Radius,
                ),
                radius = orb3Radius,
                center = orb3Center,
            )
        }
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidPalette.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.verticalGradient(
        colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.35f),
            Color.Transparent,
        ),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.glassSurface, shape)
            .background(sheenBrush, shape)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content,
    )
}

@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidPalette.current
    val borderBrush = Brush.verticalGradient(
        colors = listOf(palette.pillBorder, palette.glassBorderBottom),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.pillSurface, shape)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content,
    )
}

@Composable
fun LiquidIconButton(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLiquidPalette.current
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClick = onClick,
            ),
        shape = shape,
        color = palette.pillSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(palette.pillBorder, palette.glassBorderBottom),
            ),
        ),
    ) {
        Box(
            modifier = Modifier.padding(10.dp),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
