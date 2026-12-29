package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

@Immutable
data class StarsThemePalette(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val onBackground: Color,
    val onSurfaceMuted: Color
)

object StarsThemePresets {
    val FuturisticDark = StarsThemePalette(
        id = "futuristic_dark",
        name = "Futuristic Dark",
        isDark = true,
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFF8B5CF6),
        tertiary = Color(0xFF38BDF8),
        background = Color(0xFF070A14),
        surface = Color(0xFF0F1629),
        glassSurface = Color(0xB8111A30),
        glassBorder = Color(0x3894E2FF),
        onBackground = Color(0xFFF1F5F9),
        onSurfaceMuted = Color(0xFF94A3B8)
    )

    val PremiumLight = StarsThemePalette(
        id = "premium_light",
        name = "Premium Light",
        isDark = false,
        primary = Color(0xFF2563EB),
        secondary = Color(0xFF7C3AED),
        tertiary = Color(0xFF0891B2),
        background = Color(0xFFF2F6FC),
        surface = Color(0xFFFFFFFF),
        glassSurface = Color(0xCCFFFFFF),
        glassBorder = Color(0x331E293B),
        onBackground = Color(0xFF0F172A),
        onSurfaceMuted = Color(0xFF475569)
    )

    val MidnightBlue = StarsThemePalette(
        id = "midnight_blue",
        name = "Midnight Blue",
        isDark = true,
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFF3B82F6),
        tertiary = Color(0xFF818CF8),
        background = Color(0xFF050B18),
        surface = Color(0xFF0C1730),
        glassSurface = Color(0xBD0D1B38),
        glassBorder = Color(0x3838BDF8),
        onBackground = Color(0xFFF0F9FF),
        onSurfaceMuted = Color(0xFF93C5FD)
    )

    val NeonPurple = StarsThemePalette(
        id = "neon_purple",
        name = "Neon Purple",
        isDark = true,
        primary = Color(0xFFC084FC),
        secondary = Color(0xFFEC4899),
        tertiary = Color(0xFF818CF8),
        background = Color(0xFF0B0617),
        surface = Color(0xFF170D2C),
        glassSurface = Color(0xBD1B1033),
        glassBorder = Color(0x40C084FC),
        onBackground = Color(0xFFFAF5FF),
        onSurfaceMuted = Color(0xFFC4B5FD)
    )

    val CyberCyan = StarsThemePalette(
        id = "cyber_cyan",
        name = "Cyber Cyan",
        isDark = true,
        primary = Color(0xFF00F5D4),
        secondary = Color(0xFF00BBF9),
        tertiary = Color(0xFF9B5DE5),
        background = Color(0xFF040D12),
        surface = Color(0xFF0A1D26),
        glassSurface = Color(0xBD0B222D),
        glassBorder = Color(0x4000F5D4),
        onBackground = Color(0xFFECFEFF),
        onSurfaceMuted = Color(0xFF67E8F9)
    )

    val EmeraldGreen = StarsThemePalette(
        id = "emerald_green",
        name = "Emerald Green",
        isDark = true,
        primary = Color(0xFF10B981),
        secondary = Color(0xFF2DD4BF),
        tertiary = Color(0xFF34D399),
        background = Color(0xFF04100C),
        surface = Color(0xFF0A2019),
        glassSurface = Color(0xBD0D261D),
        glassBorder = Color(0x4010B981),
        onBackground = Color(0xFFECFDF5),
        onSurfaceMuted = Color(0xFF6EE7B7)
    )

    val SunsetGradient = StarsThemePalette(
        id = "sunset_gradient",
        name = "Sunset Gradient",
        isDark = true,
        primary = Color(0xFFFF7A59),
        secondary = Color(0xFFEC4899),
        tertiary = Color(0xFFFBBF24),
        background = Color(0xFF120810),
        surface = Color(0xFF23111E),
        glassSurface = Color(0xBD261221),
        glassBorder = Color(0x40FF7A59),
        onBackground = Color(0xFFFFF7ED),
        onSurfaceMuted = Color(0xFFFDBA74)
    )

    val all: List<StarsThemePalette> = listOf(
        FuturisticDark,
        PremiumLight,
        MidnightBlue,
        NeonPurple,
        CyberCyan,
        EmeraldGreen,
        SunsetGradient
    )

    fun resolve(
        themeId: String,
        forceDarkMode: Boolean?,
        customPrimaryHex: Long,
        customSecondaryHex: Long,
        customBgHex: Long
    ): StarsThemePalette {
        val base = if (themeId == "custom_rgb") {
            val bg = Color(customBgHex)
            val isDark = forceDarkMode ?: (bg.luminance() < 0.45f)
            val primary = Color(customPrimaryHex)
            val secondary = Color(customSecondaryHex)
            StarsThemePalette(
                id = "custom_rgb",
                name = "Custom RGB",
                isDark = isDark,
                primary = primary,
                secondary = secondary,
                tertiary = primary.copy(alpha = 0.85f),
                background = bg,
                surface = if (isDark) bg.copy(alpha = 1f).blendWith(Color.White, 0.08f)
                else bg.blendWith(Color.Black, 0.03f),
                glassSurface = if (isDark) bg.blendWith(Color.White, 0.11f).copy(alpha = 0.78f)
                else Color.White.copy(alpha = 0.82f),
                glassBorder = primary.copy(alpha = if (isDark) 0.30f else 0.28f),
                onBackground = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
                onSurfaceMuted = if (isDark) Color(0xFFB0BCD0) else Color(0xFF475569)
            )
        } else {
            val preset = all.find { it.id == themeId } ?: FuturisticDark
            if (forceDarkMode == null || forceDarkMode == preset.isDark) {
                preset
            } else if (forceDarkMode) {
                preset.copy(
                    isDark = true,
                    background = Color(0xFF070A14),
                    surface = Color(0xFF10182C),
                    glassSurface = Color(0xBD121B32),
                    glassBorder = preset.primary.copy(alpha = 0.28f),
                    onBackground = Color(0xFFF1F5F9),
                    onSurfaceMuted = Color(0xFF94A3B8)
                )
            } else {
                preset.copy(
                    isDark = false,
                    background = Color(0xFFF3F6FC),
                    surface = Color(0xFFFFFFFF),
                    glassSurface = Color(0xD6FFFFFF),
                    glassBorder = Color(0x280F172A),
                    onBackground = Color(0xFF0F172A),
                    onSurfaceMuted = Color(0xFF475569)
                )
            }
        }
        return base
    }
}

private fun Color.blendWith(other: Color, ratio: Float): Color {
    val r = ratio.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - r) + other.red * r,
        green = green * (1f - r) + other.green * r,
        blue = blue * (1f - r) + other.blue * r,
        alpha = alpha
    )
}

val LocalStarsPalette = staticCompositionLocalOf { StarsThemePresets.FuturisticDark }

val StarsShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun StarsOSTheme(
    palette: StarsThemePalette = StarsThemePresets.FuturisticDark,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = if (palette.primary.luminance() > 0.45f) Color(0xFF050A14) else Color.White,
            primaryContainer = palette.primary.copy(alpha = 0.18f),
            onPrimaryContainer = palette.primary,
            secondary = palette.secondary,
            onSecondary = if (palette.secondary.luminance() > 0.5f) Color(0xFF090514) else Color.White,
            secondaryContainer = palette.secondary.copy(alpha = 0.18f),
            onSecondaryContainer = palette.secondary,
            tertiary = palette.tertiary,
            background = palette.background,
            onBackground = palette.onBackground,
            surface = palette.surface,
            onSurface = palette.onBackground,
            surfaceVariant = palette.glassSurface,
            onSurfaceVariant = palette.onSurfaceMuted,
            outline = palette.glassBorder,
            outlineVariant = palette.glassBorder.copy(alpha = 0.15f),
            error = StarsError
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.primary.copy(alpha = 0.14f),
            onPrimaryContainer = palette.primary,
            secondary = palette.secondary,
            onSecondary = Color.White,
            secondaryContainer = palette.secondary.copy(alpha = 0.14f),
            onSecondaryContainer = palette.secondary,
            tertiary = palette.tertiary,
            background = palette.background,
            onBackground = palette.onBackground,
            surface = palette.surface,
            onSurface = palette.onBackground,
            surfaceVariant = palette.glassSurface,
            onSurfaceVariant = palette.onSurfaceMuted,
            outline = palette.glassBorder,
            outlineVariant = palette.glassBorder.copy(alpha = 0.25f),
            error = StarsError
        )
    }

    CompositionLocalProvider(LocalStarsPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = StarsShapes,
            content = content
        )
    }
}
