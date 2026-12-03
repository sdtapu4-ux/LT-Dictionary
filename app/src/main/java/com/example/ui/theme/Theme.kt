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
import com.example.domain.model.AppThemeMode

@Immutable
data class LiquidGlassPalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val accentCyan: Color,
    val accentSapphire: Color,
    val accentEmerald: Color,
    val accentAmber: Color,
    val isDarkSurface: Boolean
)

val LocalLiquidGlassPalette = staticCompositionLocalOf {
    LiquidGlassPalette(
        bgTop = DarkGlassBgTop,
        bgMid = DarkGlassBgMid,
        bgBottom = DarkGlassBgBottom,
        glassSurface = DarkGlassSurface,
        glassSurfaceElevated = DarkGlassSurfaceElevated,
        glassBorder = DarkGlassBorder,
        glassHighlight = DarkGlassHighlight,
        accentCyan = CyanGlow,
        accentSapphire = ElectricSapphire,
        accentEmerald = EmeraldMint,
        accentAmber = AmberGold,
        isDarkSurface = true
    )
}

val LocalReducedMotion = staticCompositionLocalOf { false }

private val DarkLiquidColorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = Color(0xFF041322),
    primaryContainer = Color(0xFF0F294A),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = ElectricSapphire,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF172554),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = EmeraldMint,
    onTertiary = Color(0xFF022C22),
    background = DarkGlassBgTop,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkGlassBgMid,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF16223B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = DarkGlassBorder,
    error = RoseCoral,
    onError = Color.White
)

private val AmoledColorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = Color(0xFF00101E),
    primaryContainer = Color(0xFF0B1C33),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = ElectricSapphire,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF101935),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = EmeraldMint,
    onTertiary = Color(0xFF022C22),
    background = AmoledBg,
    onBackground = Color(0xFFF8FAFC),
    surface = AmoledSurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = AmoledBorder,
    error = RoseCoral,
    onError = Color.White
)

private val LightLiquidColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = LightGlassBgTop,
    onBackground = LightPrimaryText,
    surface = LightGlassBgMid,
    onSurface = LightPrimaryText,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = LightSecondaryText,
    outline = LightGlassBorder,
    error = Color(0xFFE11D48),
    onError = Color.White
)

val LTDictionaryShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LTDictionaryTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK_GLASS,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = when (themeMode) {
        AppThemeMode.SYSTEM_DEFAULT -> if (systemDark) AppThemeMode.DARK_GLASS else AppThemeMode.LIGHT_GLASS
        else -> themeMode
    }

    val colorScheme = when (effectiveMode) {
        AppThemeMode.DARK_GLASS -> DarkLiquidColorScheme
        AppThemeMode.AMOLED_BLACK -> AmoledColorScheme
        AppThemeMode.LIGHT_GLASS -> LightLiquidColorScheme
        AppThemeMode.SYSTEM_DEFAULT -> DarkLiquidColorScheme
    }

    val palette = when (effectiveMode) {
        AppThemeMode.DARK_GLASS -> LiquidGlassPalette(
            bgTop = DarkGlassBgTop,
            bgMid = DarkGlassBgMid,
            bgBottom = DarkGlassBgBottom,
            glassSurface = DarkGlassSurface,
            glassSurfaceElevated = DarkGlassSurfaceElevated,
            glassBorder = DarkGlassBorder,
            glassHighlight = DarkGlassHighlight,
            accentCyan = CyanGlow,
            accentSapphire = ElectricSapphire,
            accentEmerald = EmeraldMint,
            accentAmber = AmberGold,
            isDarkSurface = true
        )
        AppThemeMode.AMOLED_BLACK -> LiquidGlassPalette(
            bgTop = AmoledBg,
            bgMid = AmoledBg,
            bgBottom = Color(0xFF050914),
            glassSurface = AmoledSurface,
            glassSurfaceElevated = AmoledSurfaceElevated,
            glassBorder = AmoledBorder,
            glassHighlight = Color(0x18FFFFFF),
            accentCyan = CyanGlow,
            accentSapphire = ElectricSapphire,
            accentEmerald = EmeraldMint,
            accentAmber = AmberGold,
            isDarkSurface = true
        )
        AppThemeMode.LIGHT_GLASS, AppThemeMode.SYSTEM_DEFAULT -> LiquidGlassPalette(
            bgTop = LightGlassBgTop,
            bgMid = LightGlassBgMid,
            bgBottom = LightGlassBgBottom,
            glassSurface = LightGlassSurface,
            glassSurfaceElevated = LightGlassSurfaceElevated,
            glassBorder = LightGlassBorder,
            glassHighlight = LightGlassHighlight,
            accentCyan = Color(0xFF0284C7),
            accentSapphire = Color(0xFF2563EB),
            accentEmerald = Color(0xFF059669),
            accentAmber = Color(0xFFD97706),
            isDarkSurface = false
        )
    }

    CompositionLocalProvider(
        LocalLiquidGlassPalette provides palette,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LTDictionaryTypography,
            shapes = LTDictionaryShapes,
            content = content
        )
    }
}
