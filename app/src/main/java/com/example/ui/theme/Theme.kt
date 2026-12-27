package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LiquidGlassTokens(
    val isDark: Boolean,
    val reduceBlur: Boolean,
    val canvasTop: Color,
    val canvasMid: Color,
    val canvasBottom: Color,
    val orbBlue: Color,
    val orbTeal: Color,
    val orbViolet: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassStrongTop: Color,
    val glassStrongBottom: Color,
    val glassBorderStart: Color,
    val glassBorderMid: Color,
    val glassBorderEnd: Color,
    val specularSheen: Color,
    val pillHighlightTop: Color,
    val pillHighlightBottom: Color,
    val pillBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val dividerColor: Color,
    val scrimColor: Color,
    val accentBlue: Color,
    val accentTeal: Color,
    val accentViolet: Color,
    val shadowColor: Color,
)

private val LightGlassTokens = LiquidGlassTokens(
    isDark = false,
    reduceBlur = false,
    canvasTop = LightCanvasTop,
    canvasMid = LightCanvasMid,
    canvasBottom = LightCanvasBottom,
    orbBlue = LightOrbBlue,
    orbTeal = LightOrbTeal,
    orbViolet = LightOrbViolet,
    glassFillTop = LightGlassFillTop,
    glassFillBottom = LightGlassFillBottom,
    glassStrongTop = LightGlassStrongTop,
    glassStrongBottom = LightGlassStrongBottom,
    glassBorderStart = Color(0xCCFFFFFF),
    glassBorderMid = Color(0x18FFFFFF),
    glassBorderEnd = Color(0x6600C2D1),
    specularSheen = Color(0x66FFFFFF),
    pillHighlightTop = Color(0xEEFFFFFF),
    pillHighlightBottom = Color(0xB3DCEEFF),
    pillBorder = Color(0xCCFFFFFF),
    inkPrimary = LightInkPrimary,
    inkSecondary = LightInkSecondary,
    inkTertiary = LightInkTertiary,
    dividerColor = Color(0x1E0B1629),
    scrimColor = Color(0x6609162B),
    accentBlue = SapphireDeep,
    accentTeal = AquaTeal,
    accentViolet = VioletSoft,
    shadowColor = Color(0x1A0A2A66),
)

private val DarkGlassTokens = LiquidGlassTokens(
    isDark = true,
    reduceBlur = false,
    canvasTop = DarkCanvasTop,
    canvasMid = DarkCanvasMid,
    canvasBottom = DarkCanvasBottom,
    orbBlue = DarkOrbBlue,
    orbTeal = DarkOrbTeal,
    orbViolet = DarkOrbViolet,
    glassFillTop = DarkGlassFillTop,
    glassFillBottom = DarkGlassFillBottom,
    glassStrongTop = DarkGlassStrongTop,
    glassStrongBottom = DarkGlassStrongBottom,
    glassBorderStart = Color(0x99FFFFFF),
    glassBorderMid = Color(0x12FFFFFF),
    glassBorderEnd = Color(0x5514E0EE),
    specularSheen = Color(0x28FFFFFF),
    pillHighlightTop = Color(0x4D3D7BFF),
    pillHighlightBottom = Color(0x3314E0EE),
    pillBorder = Color(0x668CD6FF),
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    inkTertiary = DarkInkTertiary,
    dividerColor = Color(0x24FFFFFF),
    scrimColor = Color(0x9902060D),
    accentBlue = SapphireBright,
    accentTeal = CyanGlow,
    accentViolet = VioletBright,
    shadowColor = Color(0x52000000),
)

val LocalLiquidGlassTokens = staticCompositionLocalOf { LightGlassTokens }

private val LdpLightColorScheme = lightColorScheme(
    primary = SapphireDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF001B4D),
    secondary = AquaTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCF5FA),
    onSecondaryContainer = Color(0xFF00363E),
    tertiary = VioletSoft,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE7E2FF),
    onTertiaryContainer = Color(0xFF1F1166),
    background = LightCanvasMid,
    onBackground = LightInkPrimary,
    surface = LightCanvasMid,
    onSurface = LightInkPrimary,
    surfaceVariant = Color(0xFFE2ECF8),
    onSurfaceVariant = LightInkSecondary,
    outline = Color(0x330B1629),
    error = CoralDanger,
    onError = Color.White
)

private val LdpDarkColorScheme = darkColorScheme(
    primary = SapphireBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF123675),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = CyanGlow,
    onSecondary = Color(0xFF002D33),
    secondaryContainer = Color(0xFF064852),
    onSecondaryContainer = Color(0xFFCCF5FA),
    tertiary = VioletBright,
    onTertiary = Color(0xFF1C104F),
    tertiaryContainer = Color(0xFF392B7A),
    onTertiaryContainer = Color(0xFFE7E2FF),
    background = DarkCanvasMid,
    onBackground = DarkInkPrimary,
    surface = DarkCanvasMid,
    onSurface = DarkInkPrimary,
    surfaceVariant = Color(0xFF11223E),
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0x38FFFFFF),
    error = CoralDanger,
    onError = Color.White
)

private val LdpShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LdpStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceBlur: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseTokens = if (darkTheme) DarkGlassTokens else LightGlassTokens
    val tokens = baseTokens.copy(
        reduceBlur = reduceBlur,
        glassFillTop = if (reduceBlur) {
            if (darkTheme) Color(0xD90E1C36) else Color(0xF0FFFFFF)
        } else baseTokens.glassFillTop,
        glassFillBottom = if (reduceBlur) {
            if (darkTheme) Color(0xCC0A1529) else Color(0xE6EFF6FF)
        } else baseTokens.glassFillBottom,
    )
    val colorScheme = if (darkTheme) LdpDarkColorScheme else LdpLightColorScheme

    CompositionLocalProvider(LocalLiquidGlassTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LdpTypography,
            shapes = LdpShapes,
            content = content
        )
    }
}
