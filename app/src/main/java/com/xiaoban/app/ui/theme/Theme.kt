package com.xiaoban.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = WarmOrange,
    onPrimary = CardWhite,
    primaryContainer = WarmOrangeLight,
    onPrimaryContainer = DarkBrown,
    secondary = GentleGreen,
    onSecondary = CardWhite,
    secondaryContainer = GentleGreenLight,
    onSecondaryContainer = DarkBrown,
    tertiary = SoftPink,
    onTertiary = CardWhite,
    tertiaryContainer = SoftPinkLight,
    onTertiaryContainer = DarkBrown,
    background = CreamWhite,
    onBackground = DarkBrown,
    surface = CardWhite,
    onSurface = DarkBrown,
    surfaceVariant = WarmBeige,
    onSurfaceVariant = MediumBrown,
    outline = DividerColor,
    outlineVariant = HintBrown,
    error = ErrorRed,
    onError = CardWhite,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB84D),
    onPrimary = Color(0xFF3D2C00),
    primaryContainer = WarmOrangeDark,
    onPrimaryContainer = Color(0xFFFFDDB3),
    secondary = Color(0xFF8FD692),
    onSecondary = Color(0xFF00390E),
    secondaryContainer = Color(0xFF005318),
    onSecondaryContainer = GentleGreenLight,
    tertiary = Color(0xFFF5B5BF),
    onTertiary = Color(0xFF3D1520),
    tertiaryContainer = Color(0xFF562B35),
    onTertiaryContainer = SoftPinkLight,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInput,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkDivider,
    outlineVariant = Color(0xFF4D3D38),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun XiaoBanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = XiaoBanTypography,
        shapes = XiaoBanShapes,
        content = content
    )
}
