package com.xiaoban.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun XiaoBanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    preset: XiaoBanColorPreset = ThemePresets.default(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) preset.dark else preset.light

    MaterialTheme(
        colorScheme = colorScheme,
        typography = XiaoBanTypography,
        shapes = XiaoBanShapes,
        content = content
    )
}
