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
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class IDroidPalette(
    val isDark: Boolean,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val subtleTrack: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val islandSurface: Color,
    val islandContent: Color,
    val navBarSurface: Color,
    val screenBackdropTop: Color,
    val screenBackdropBottom: Color,
)

private val DarkPalette = IDroidPalette(
    isDark = true,
    glassFill = GlassDarkFill,
    glassFillStrong = GlassDarkFillStrong,
    glassBorder = GlassDarkBorder,
    subtleTrack = Color(0xFF1F2E54),
    success = Mint400,
    warning = Amber400,
    danger = Coral400,
    info = Sapphire400,
    islandSurface = Color(0xFF04070E),
    islandContent = Color(0xFFF8FAFC),
    navBarSurface = Color(0xE60B1328),
    screenBackdropTop = Obsidian950,
    screenBackdropBottom = Obsidian900,
)

private val LightPalette = IDroidPalette(
    isDark = false,
    glassFill = GlassLightFill,
    glassFillStrong = GlassLightFillStrong,
    glassBorder = GlassLightBorder,
    subtleTrack = Frost200,
    success = Mint600,
    warning = Amber500,
    danger = Coral500,
    info = Sapphire600,
    islandSurface = Color(0xFF090E1A),
    islandContent = Color(0xFFF8FAFC),
    navBarSurface = Color(0xEBFFFFFF),
    screenBackdropTop = Frost50,
    screenBackdropBottom = Frost100,
)

val LocalIDroidPalette = staticCompositionLocalOf { DarkPalette }

val IDroidShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

private val DarkColorScheme = darkColorScheme(
    primary = Sapphire500,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A356D),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Mint400,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF0A3D34),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Indigo400,
    onTertiary = Color.White,
    background = Obsidian950,
    onBackground = Color(0xFFF1F5F9),
    surface = Obsidian900,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Obsidian850,
    onSurfaceVariant = Color(0xFFA7B7D6),
    outline = Color(0xFF334978),
    error = Coral400,
    onError = Color(0xFF2B0606),
)

private val LightColorScheme = lightColorScheme(
    primary = Sapphire600,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF0E2A64),
    secondary = Mint600,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Indigo500,
    onTertiary = Color.White,
    background = Frost50,
    onBackground = FrostInk,
    surface = Color.White,
    onSurface = FrostInk,
    surfaceVariant = Frost100,
    onSurfaceVariant = FrostInkMuted,
    outline = Color(0xFFBACAE6),
    error = Coral500,
    onError = Color.White,
)

object IDroidTheme {
    val palette: IDroidPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalIDroidPalette.current
}

enum class AppThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): AppThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

@Composable
fun IDroidAppTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val palette = if (darkTheme) DarkPalette else LightPalette

    CompositionLocalProvider(
        LocalIDroidPalette provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = IDroidShapes,
            content = content,
        )
    }
}
