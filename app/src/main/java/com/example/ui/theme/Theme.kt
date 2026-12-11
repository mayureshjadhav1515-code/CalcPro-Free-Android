package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppThemeMode

private val LightCalcProColors = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = PureWhite,
    primaryContainer = IceBlueContainer,
    onPrimaryContainer = NavyDeep,
    secondary = NavyAccent,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFDCE6F2),
    onSecondaryContainer = NavyDeep,
    tertiary = SkyAccent,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFFD0F0FF),
    onTertiaryContainer = Color(0xFF00344D),
    background = CrispWhiteBackground,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = IceSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = SoftBorderLight,
    outlineVariant = Color(0xFFE2E9F2),
    error = ErrorCrimson,
    onError = PureWhite
)

private val DarkCalcProColors = darkColorScheme(
    primary = BrightSkyBlue,
    onPrimary = Color(0xFF062347),
    primaryContainer = Color(0xFF1A437A),
    onPrimaryContainer = Color(0xFFD9EBFF),
    secondary = Color(0xFF93C5FD),
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF1B3A63),
    onSecondaryContainer = Color(0xFFE0EEFF),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF04263B),
    tertiaryContainer = Color(0xFF0F4060),
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = MidnightBackground,
    onBackground = Color(0xFFF1F5FB),
    surface = NavyCardDark,
    onSurface = Color(0xFFF1F5FB),
    surfaceVariant = NavySurfaceVariantDark,
    onSurfaceVariant = Color(0xFFAEC2DE),
    outline = SoftBorderDark,
    outlineVariant = Color(0xFF1A355B),
    error = ErrorCrimsonDark,
    onError = Color(0xFF3D0000)
)

val CalcProShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CalcProTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkCalcProColors else LightCalcProColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CalcProTypography,
        shapes = CalcProShapes,
        content = content
    )
}
