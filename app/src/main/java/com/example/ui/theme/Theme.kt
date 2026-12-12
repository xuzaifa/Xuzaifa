package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class LiquidGlassPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val glassSurface: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val pillSurface: Color,
    val pillBorder: Color,
    val innerGlassSurface: Color,
    val innerGlassBorder: Color,
    val arabicText: Color,
    val mutedText: Color,
    val accentEmerald: Color,
    val heartGlowDefault: Color,
    val heartGlowFull: Color,
)

private val LightLiquidPalette = LiquidGlassPalette(
    isDark = false,
    bgTop = Slate100,
    bgMid = Emerald50,
    bgBottom = Sky100,
    orbPrimary = Emerald300.copy(alpha = 0.36f),
    orbSecondary = Sky300.copy(alpha = 0.36f),
    orbTertiary = Teal200.copy(alpha = 0.42f),
    glassSurface = Color.White.copy(alpha = 0.56f),
    glassBorderTop = Color.White.copy(alpha = 0.88f),
    glassBorderBottom = Slate900.copy(alpha = 0.08f),
    pillSurface = Color.White.copy(alpha = 0.64f),
    pillBorder = Color.White.copy(alpha = 0.84f),
    innerGlassSurface = Color.White.copy(alpha = 0.52f),
    innerGlassBorder = Color.White.copy(alpha = 0.78f),
    arabicText = Emerald800,
    mutedText = Slate600,
    accentEmerald = Emerald600,
    heartGlowDefault = Slate900.copy(alpha = 0.14f),
    heartGlowFull = Color.White.copy(alpha = 0.85f),
)

private val DarkLiquidPalette = LiquidGlassPalette(
    isDark = true,
    bgTop = Slate950,
    bgMid = Emerald950,
    bgBottom = Slate900,
    orbPrimary = Emerald500.copy(alpha = 0.18f),
    orbSecondary = Cyan500.copy(alpha = 0.16f),
    orbTertiary = Emerald400.copy(alpha = 0.12f),
    glassSurface = Slate900.copy(alpha = 0.54f),
    glassBorderTop = Color.White.copy(alpha = 0.22f),
    glassBorderBottom = Color.Black.copy(alpha = 0.45f),
    pillSurface = Slate800.copy(alpha = 0.56f),
    pillBorder = Color.White.copy(alpha = 0.18f),
    innerGlassSurface = Color.White.copy(alpha = 0.06f),
    innerGlassBorder = Color.White.copy(alpha = 0.14f),
    arabicText = Emerald300,
    mutedText = Slate400,
    accentEmerald = Emerald400,
    heartGlowDefault = Color.White.copy(alpha = 0.07f),
    heartGlowFull = Color.White.copy(alpha = 0.65f),
)

val LocalLiquidPalette = staticCompositionLocalOf { LightLiquidPalette }

private val DarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = Emerald950,
    primaryContainer = Emerald850,
    onPrimaryContainer = Emerald300,
    secondary = Cyan500,
    onSecondary = Slate950,
    tertiary = Amber400,
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate300,
    outline = Slate700,
)

private val LightColorScheme = lightColorScheme(
    primary = Emerald600,
    onPrimary = Color.White,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald800,
    secondary = Sky300,
    onSecondary = Slate900,
    tertiary = Amber400,
    background = Slate100,
    onBackground = Slate800,
    surface = Color.White,
    onSurface = Slate800,
    surfaceVariant = Slate200,
    onSurfaceVariant = Slate600,
    outline = Slate300,
)

@Composable
fun HeartTasbihTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val liquidPalette = if (darkTheme) DarkLiquidPalette else LightLiquidPalette

    CompositionLocalProvider(LocalLiquidPalette provides liquidPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HeartTasbihTypography,
            content = content,
        )
    }
}
