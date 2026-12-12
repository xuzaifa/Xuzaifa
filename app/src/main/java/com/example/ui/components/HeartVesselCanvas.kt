package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.ui.theme.BlackWaterBottom
import com.example.ui.theme.BlackWaterMid
import com.example.ui.theme.BlackWaterTop
import com.example.ui.theme.Emerald400
import com.example.ui.theme.LocalLiquidPalette
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.WhiteWaterBottom
import com.example.ui.theme.WhiteWaterMid
import com.example.ui.theme.WhiteWaterTop
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class WaterRipple(
    val id: Long,
    val createdAtMs: Long,
    val centerX: Float,
    val centerY: Float,
    val dropOffsetX: Float,
)

private const val VIEWBOX_W = 240f
private const val VIEWBOX_H = 280f

private const val HEART_OUTLINE_PATH =
    "M 92 64 L 84 22 C 84 14 102 12 106 20 L 111 40 L 122 25 C 128 19 142 25 137 35 " +
        "L 124 56 C 138 48 158 46 172 52 L 182 32 C 185 28 190 31 187 36 L 178 55 " +
        "L 195 45 C 199 43 203 48 198 51 L 184 61 C 192 69 194 79 189 87 L 201 92 " +
        "C 209 96 207 115 196 116 L 179 113 C 192 135 193 166 181 198 " +
        "C 169 230 144 256 125 266 C 115 271 103 267 93 257 " +
        "C 66 230 48 194 49 156 C 41 153 38 143 45 128 " +
        "C 53 109 68 92 84 82 C 87 74 90 68 92 64 Z"

private val ARTERY_PATH_DATA = listOf(
    "M 118 96 C 112 126 112 162 118 202 C 122 225 122 246 116 264" to 3.4f,
    "M 114 134 C 96 144 82 158 70 176 M 113 166 C 95 178 82 194 74 214 M 116 196 C 102 208 92 222 86 240" to 2.4f,
    "M 115 148 C 134 156 150 170 162 192 M 117 182 C 136 192 150 206 158 228 M 119 214 C 134 222 144 234 148 250" to 2.4f,
    "M 88 86 C 74 102 62 122 54 146 M 94 102 C 80 116 70 134 62 154" to 2.2f,
    "M 118 94 C 136 86 158 84 186 92" to 3.0f,
    "M 112 88 C 120 66 142 54 176 58" to 2.4f,
)

private const val SPECULAR_ARC_PATH = "M 65 130 C 60 155 68 188 85 215"

@Composable
fun HeartVesselCanvas(
    waterProgress: Float,
    isRoundComplete: Boolean,
    tapBurstId: Long,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLiquidPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val tapDescription = stringResource(R.string.cd_tap_heart)

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "heart_press_scale",
    )

    val animatedWaterProgress by animateFloatAsState(
        targetValue = waterProgress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 220f,
        ),
        label = "water_fill_progress",
    )

    val glowColor by animateColorAsState(
        targetValue = if (isRoundComplete) palette.heartGlowFull else palette.heartGlowDefault,
        animationSpec = tween(durationMillis = 500),
        label = "heart_glow_color",
    )

    val waveTransition = rememberInfiniteTransition(label = "water_waves")
    val wavePhaseFront by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_front",
    )
    val wavePhaseBack by waveTransition.animateFloat(
        initialValue = (2.0 * PI).toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_back",
    )

    val ripples = remember { mutableStateListOf<WaterRipple>() }
    var frameClockMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(tapBurstId) {
        if (tapBurstId > 0L) {
            val now = System.currentTimeMillis()
            val waterTopY = 266f - (254f * animatedWaterProgress)
            ripples.add(
                WaterRipple(
                    id = tapBurstId,
                    createdAtMs = now,
                    centerX = 118f + (Random.nextFloat() - 0.5f) * 34f,
                    centerY = waterTopY.coerceIn(60f, 240f),
                    dropOffsetX = (Random.nextFloat() - 0.5f) * 28f,
                )
            )
            if (ripples.size > 6) {
                ripples.removeAt(0)
            }
        }
    }

    LaunchedEffect(ripples.size) {
        while (ripples.isNotEmpty()) {
            withFrameNanos {
                val now = System.currentTimeMillis()
                frameClockMs = now
                ripples.removeAll { now - it.createdAtMs > 720L }
            }
        }
    }

    val heartPath = remember {
        PathParser().parsePathString(HEART_OUTLINE_PATH).toPath()
    }
    val arteryPaths = remember {
        ARTERY_PATH_DATA.map { (data, width) ->
            PathParser().parsePathString(data).toPath() to width
        }
    }
    val specularArc = remember {
        PathParser().parsePathString(SPECULAR_ARC_PATH).toPath()
    }

    Box(
        modifier = modifier
            .aspectRatio(VIEWBOX_W / VIEWBOX_H)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("tap_heart_button")
            .semantics { contentDescription = tapDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onTap,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = minOf(size.width / VIEWBOX_W, size.height / VIEWBOX_H)
            val dx = (size.width - VIEWBOX_W * scale) / 2f
            val dy = (size.height - VIEWBOX_H * scale) / 2f

            // Ambient radial halo behind the anatomical heart
            val haloCenter = Offset(size.width * 0.5f, size.height * 0.55f)
            val haloRadius = maxOf(size.width, size.height) * 0.52f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor,
                        if (isRoundComplete) Emerald400.copy(alpha = 0.25f) else Color.Transparent,
                        Color.Transparent,
                    ),
                    center = haloCenter,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = haloCenter,
            )

            // Soft drop shadow beneath vessel
            withTransform({
                translate(left = dx, top = dy + 8f * scale)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                drawPath(
                    path = heartPath,
                    color = Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.16f),
                )
            }

            // Transform into 240x280 anatomical heart coordinate space
            withTransform({
                translate(left = dx, top = dy)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                clipPath(path = heartPath) {
                    // 1. Base black water gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(BlackWaterTop, BlackWaterMid, BlackWaterBottom),
                            startY = 0f,
                            endY = VIEWBOX_H,
                        ),
                        size = Size(VIEWBOX_W, VIEWBOX_H),
                    )

                    // 2. Rising white water with dual animated waves
                    val waterBaseY = 270f - (260f * animatedWaterProgress)
                    if (animatedWaterProgress > 0.002f) {
                        val backWave = buildWavePath(
                            baseY = waterBaseY - 2f,
                            phase = wavePhaseBack,
                            amplitude = if (animatedWaterProgress >= 0.99f) 1.5f else 5.5f,
                            frequency = 2.2f,
                        )
                        drawPath(
                            path = backWave,
                            color = Color.White.copy(alpha = 0.42f),
                        )

                        val frontWave = buildWavePath(
                            baseY = waterBaseY,
                            phase = wavePhaseFront,
                            amplitude = if (animatedWaterProgress >= 0.99f) 1.5f else 6.5f,
                            frequency = 1.8f,
                        )
                        drawPath(
                            path = frontWave,
                            brush = Brush.verticalGradient(
                                colors = listOf(WhiteWaterTop, WhiteWaterMid, WhiteWaterBottom),
                                startY = waterBaseY - 8f,
                                endY = VIEWBOX_H,
                            ),
                        )
                    }

                    // 3. Woodcut engraving hatching lines
                    drawWoodcutHatching()

                    // 4. Engraved coronary arteries & chamber grooves
                    arteryPaths.forEach { (path, strokeW) ->
                        // Subtle dark etching depth so lines remain legible on pure white water
                        drawPath(
                            path = path,
                            color = Slate700.copy(alpha = 0.28f),
                            style = Stroke(
                                width = strokeW + 0.9f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                        drawPath(
                            path = path,
                            color = Slate300.copy(alpha = 0.72f),
                            style = Stroke(
                                width = strokeW,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }

                    // 5. Cut vessel open lumen rings
                    drawVesselLumen(cx = 95f, cy = 19f, rx = 9f, ry = 4f, angleDeg = -12f)
                    drawVesselLumen(cx = 129f, cy = 29f, rx = 8f, ry = 4f, angleDeg = 28f)
                    drawVesselLumen(cx = 198f, cy = 104f, rx = 4.5f, ry = 10f, angleDeg = 16f)

                    // 6. Dynamic tap droplets & ripples
                    val now = frameClockMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                    ripples.forEach { ripple ->
                        val age = ((now - ripple.createdAtMs).coerceAtLeast(0L) / 720f).coerceIn(0f, 1f)
                        val alpha = (1f - age) * 0.72f
                        val ringRadius = 6f + 30f * age
                        drawOval(
                            color = Emerald400.copy(alpha = alpha * 0.85f),
                            topLeft = Offset(ripple.centerX - ringRadius, ripple.centerY - ringRadius * 0.38f),
                            size = Size(ringRadius * 2f, ringRadius * 0.76f),
                            style = Stroke(width = 2.0f * (1f - age * 0.5f)),
                        )
                        // Ascending luminous droplet bead
                        val dropY = ripple.centerY - 40f * age
                        val dropX = ripple.centerX + ripple.dropOffsetX * age
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = 3.2f * (1f - age * 0.4f),
                            center = Offset(dropX, dropY),
                        )
                    }

                    // 7. Liquid glass specular sheen overlay & curved highlight arc
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.36f),
                                Color.White.copy(alpha = 0.06f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.24f),
                            ),
                            start = Offset.Zero,
                            end = Offset(VIEWBOX_W, VIEWBOX_H),
                        ),
                        size = Size(VIEWBOX_W, VIEWBOX_H),
                    )
                    drawPath(
                        path = specularArc,
                        color = Color.White.copy(alpha = 0.42f),
                        style = Stroke(width = 3.4f, cap = StrokeCap.Round),
                    )
                }

                // 8. Outer glass thickness bevel rim
                drawPath(
                    path = heartPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.88f),
                            Slate400.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.65f),
                        ),
                        start = Offset.Zero,
                        end = Offset(VIEWBOX_W, VIEWBOX_H),
                    ),
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

private fun buildWavePath(
    baseY: Float,
    phase: Float,
    amplitude: Float,
    frequency: Float,
): Path {
    val path = Path()
    val step = 8f
    path.moveTo(0f, VIEWBOX_H + 10f)
    path.lineTo(0f, baseY)
    var x = 0f
    while (x <= VIEWBOX_W) {
        val norm = (x / VIEWBOX_W) * (2.0 * PI * frequency).toFloat()
        val y = baseY + sin(norm + phase) * amplitude
        path.lineTo(x, y)
        x += step
    }
    path.lineTo(VIEWBOX_W, baseY + sin((2.0 * PI * frequency).toFloat() + phase) * amplitude)
    path.lineTo(VIEWBOX_W, VIEWBOX_H + 10f)
    path.close()
    return path
}

private fun DrawScope.drawWoodcutHatching() {
    rotate(degrees = 28f, pivot = Offset(VIEWBOX_W / 2f, VIEWBOX_H / 2f)) {
        var x = -80f
        while (x <= VIEWBOX_W + 80f) {
            drawLine(
                color = Slate400.copy(alpha = 0.22f),
                start = Offset(x, -60f),
                end = Offset(x, VIEWBOX_H + 60f),
                strokeWidth = 1.0f,
            )
            x += 6.5f
        }
    }
}

private fun DrawScope.drawVesselLumen(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    angleDeg: Float,
) {
    rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
        val rect = Rect(
            left = cx - rx,
            top = cy - ry,
            right = cx + rx,
            bottom = cy + ry,
        )
        drawOval(
            color = WhiteWaterMid.copy(alpha = 0.88f),
            topLeft = rect.topLeft,
            size = rect.size,
        )
        drawOval(
            color = Slate700.copy(alpha = 0.85f),
            topLeft = rect.topLeft,
            size = rect.size,
            style = Stroke(width = 1.4f),
        )
    }
}
