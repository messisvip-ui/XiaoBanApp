package com.xiaoban.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

data class XiaoBanColorPreset(
    val id: String,
    val name: String,
    val description: String,
    val light: ColorScheme,
    val dark: ColorScheme,
)

object XiaoBanThemePresets {

    // ═══════════════════════════════════════
    //  1. Warm Orange (current default)
    // ═══════════════════════════════════════
    val WARM_ORANGE = "warm_orange"

    // ═══════════════════════════════════════
    //  2. Mint
    // ═══════════════════════════════════════
    val MINT = "mint"

    // ═══════════════════════════════════════
    //  3. Lavender
    // ═══════════════════════════════════════
    val LAVENDER = "lavender"

    // ═══════════════════════════════════════
    //  4. Ocean Breeze
    // ═══════════════════════════════════════
    val OCEAN = "ocean"

    // ═══════════════════════════════════════
    //  5. Sakura
    // ═══════════════════════════════════════
    val SAKURA = "sakura"

    // ═══════════════════════════════════════
    //  6. Forest
    // ═══════════════════════════════════════
    val FOREST = "forest"

    private fun buildLight(
        primary: Color, onPrimary: Color = Color.White,
        primaryContainer: Color = primary.copy(alpha = 0.3f),
        onPrimaryContainer: Color = Color(0xFF2C1A00),
        secondary: Color = primary,
        onSecondary: Color = Color.White,
        secondaryContainer: Color = primary.copy(alpha = 0.2f),
        onSecondaryContainer: Color = Color(0xFF2C1A00),
        tertiary: Color = primary,
        onTertiary: Color = Color.White,
        tertiaryContainer: Color = primary.copy(alpha = 0.15f),
        onTertiaryContainer: Color = Color(0xFF2C1A00),
        background: Color = Color(0xFFFFF8F4),
        onBackground: Color = Color(0xFF3D2C2C),
        surface: Color = Color.White,
        onSurface: Color = Color(0xFF3D2C2C),
        surfaceVariant: Color = background,
        onSurfaceVariant: Color = Color(0xFF6B5454),
        outline: Color = Color(0xFFE8DDD0),
        outlineVariant: Color = Color(0xFFC4B8B0),
    ): ColorScheme = lightColorScheme(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
        secondary = secondary, onSecondary = onSecondary,
        secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary, onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer, onTertiaryContainer = onTertiaryContainer,
        background = background, onBackground = onBackground,
        surface = surface, onSurface = onSurface,
        surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
        outline = outline, outlineVariant = outlineVariant,
        error = Color(0xFFBA1A1A), onError = Color.White,
        errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    )

    private fun buildDark(
        primary: Color, onPrimary: Color = Color(0xFF3D2C00),
        primaryContainer: Color = primary.copy(alpha = 0.4f),
        onPrimaryContainer: Color = Color(0xFFFFDDB3),
        secondary: Color = primary.copy(red = (primary.red + 0.1f).coerceAtMost(1f)),
        onSecondary: Color = Color(0xFF00390E),
        secondaryContainer: Color = Color(0xFF005318),
        onSecondaryContainer: Color = primary.copy(alpha = 0.5f),
        tertiary: Color = primary.copy(red = (primary.red + 0.15f).coerceAtMost(1f)),
        onTertiary: Color = Color(0xFF3D1520),
        tertiaryContainer: Color = Color(0xFF562B35),
        onTertiaryContainer: Color = primary.copy(alpha = 0.3f),
        background: Color = Color(0xFF1E1714),
        onBackground: Color = Color(0xFFF0E4D8),
        surface: Color = Color(0xFF2C2220),
        onSurface: Color = Color(0xFFF0E4D8),
        surfaceVariant: Color = Color(0xFF382C28),
        onSurfaceVariant: Color = Color(0xFFB0A098),
        outline: Color = Color(0xFF3D302C),
        outlineVariant: Color = Color(0xFF4D3D38),
    ): ColorScheme = darkColorScheme(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
        secondary = secondary, onSecondary = onSecondary,
        secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary, onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer, onTertiaryContainer = onTertiaryContainer,
        background = background, onBackground = onBackground,
        surface = surface, onSurface = onSurface,
        surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
        outline = outline, outlineVariant = outlineVariant,
        error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    )

    val all: List<XiaoBanColorPreset> = listOf(
        XiaoBanColorPreset(
            id = WARM_ORANGE, name = "暖橘", description = "温暖治愈的橘色调，像傍晚的阳光",
            light = buildLight(
                primary = Color(0xFFF5A623), primaryContainer = Color(0xFFFFD08A),
                secondary = Color(0xFF7BC67E), secondaryContainer = Color(0xFFB8E6BA),
                tertiary = Color(0xFFF2A7B3), tertiaryContainer = Color(0xFFFFD5DC),
                background = Color(0xFFFFF8F0), surfaceVariant = Color(0xFFFFF1E0),
                outline = Color(0xFFF0E4D8),
            ),
            dark = buildDark(
                primary = Color(0xFFFFB84D),
                background = Color(0xFF1E1714), surface = Color(0xFF2C2220),
                surfaceVariant = Color(0xFF382C28),
            ),
        ),
        XiaoBanColorPreset(
            id = MINT, name = "薄荷", description = "清新的薄荷绿，如林间微风拂面",
            light = buildLight(
                primary = Color(0xFF5BAA8C), primaryContainer = Color(0xFFC8E8D5),
                secondary = Color(0xFF8FC9A5), secondaryContainer = Color(0xFFD8F2E0),
                tertiary = Color(0xFF7EC8C0), tertiaryContainer = Color(0xFFC8F0EB),
                background = Color(0xFFF6FBF7), surfaceVariant = Color(0xFFEBF5EE),
                outline = Color(0xFFD8E8DD),
                onPrimaryContainer = Color(0xFF0A2A1A),
            ),
            dark = buildDark(
                primary = Color(0xFF7DD4A8),
                background = Color(0xFF141D18), surface = Color(0xFF1E2A24),
                surfaceVariant = Color(0xFF2A3830),
            ),
        ),
        XiaoBanColorPreset(
            id = LAVENDER, name = "薰衣草", description = "柔和的紫色，如梦境般的安宁",
            light = buildLight(
                primary = Color(0xFF8B7DBA), primaryContainer = Color(0xFFE0DAF5),
                secondary = Color(0xFFA89EC9), secondaryContainer = Color(0xFFE8E4F7),
                tertiary = Color(0xFFC4A4CC), tertiaryContainer = Color(0xFFF2E4F8),
                background = Color(0xFFFAF8FF), surfaceVariant = Color(0xFFF2EDFA),
                outline = Color(0xFFE5DDF2),
                onPrimaryContainer = Color(0xFF1A1030),
            ),
            dark = buildDark(
                primary = Color(0xFFC4B8F0),
                background = Color(0xFF191620), surface = Color(0xFF24212E),
                surfaceVariant = Color(0xFF322D3C),
            ),
        ),
        XiaoBanColorPreset(
            id = OCEAN, name = "海风", description = "宁静的海蓝色，让心像海面一样平静",
            light = buildLight(
                primary = Color(0xFF5B8DB8), primaryContainer = Color(0xFFCCE3F5),
                secondary = Color(0xFF89BDE0), secondaryContainer = Color(0xFFD8EEFA),
                tertiary = Color(0xFF7BA8C8), tertiaryContainer = Color(0xFFCCE4F2),
                background = Color(0xFFF5F9FC), surfaceVariant = Color(0xFFEDF3F8),
                outline = Color(0xFFD8E6F0),
                onPrimaryContainer = Color(0xFF0A2035),
            ),
            dark = buildDark(
                primary = Color(0xFF8DC4F0),
                background = Color(0xFF151B22), surface = Color(0xFF1F2832),
                surfaceVariant = Color(0xFF2B3642),
            ),
        ),
        XiaoBanColorPreset(
            id = SAKURA, name = "樱花", description = "温柔的粉色，春日樱花般的柔软",
            light = buildLight(
                primary = Color(0xFFE895A8), primaryContainer = Color(0xFFFFD5DE),
                secondary = Color(0xFFF0B8C2), secondaryContainer = Color(0xFFFFE0E6),
                tertiary = Color(0xFFD4A0AA), tertiaryContainer = Color(0xFFFFE5EA),
                background = Color(0xFFFFF8F9), surfaceVariant = Color(0xFFFFF0F3),
                outline = Color(0xFFF5E0E5),
                onPrimaryContainer = Color(0xFF2C1018),
            ),
            dark = buildDark(
                primary = Color(0xFFFFB2C2),
                background = Color(0xFF1F1618), surface = Color(0xFF2C2022),
                surfaceVariant = Color(0xFF3C2C2E),
            ),
        ),
        XiaoBanColorPreset(
            id = FOREST, name = "森林", description = "沉稳的森林绿，大地般的安定感",
            light = buildLight(
                primary = Color(0xFF5E8B60), primaryContainer = Color(0xFFC8E0C9),
                secondary = Color(0xFF8BAE6E), secondaryContainer = Color(0xFFD8E8CC),
                tertiary = Color(0xFF7BA378), tertiaryContainer = Color(0xFFCCE0C8),
                background = Color(0xFFF6F8F3), surfaceVariant = Color(0xFFEEF2EA),
                outline = Color(0xFFDCE4D6),
                onPrimaryContainer = Color(0xFF0A200A),
            ),
            dark = buildDark(
                primary = Color(0xFF90C890),
                background = Color(0xFF151B14), surface = Color(0xFF1F2620),
                surfaceVariant = Color(0xFF2C332C),
            ),
        ),
    )

    fun get(id: String): XiaoBanColorPreset = all.find { it.id == id } ?: all.first()
    fun default(): XiaoBanColorPreset = get(WARM_ORANGE)
}

val ThemePresets = XiaoBanThemePresets
