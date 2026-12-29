package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.data.StarsSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsSliderRow
import com.example.ui.theme.LocalStarsPalette
import com.example.ui.theme.StarsThemePresets

@Composable
fun ThemeStudioScreen(
    settings: StarsSettings,
    onUpdate: ((StarsSettings) -> StarsSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "Theme Engine",
            subtitle = "Global palettes, Dark/Light & custom RGB",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live Preview Card
            GlassCard(
                cornerRadius = 24.dp,
                borderColor = palette.primary.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(palette.name, style = MaterialTheme.typography.headlineMedium, color = palette.onBackground)
                        Text("Live Surface Preview • ${if (palette.isDark) "Dark" else "Light"} Mode", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ColorDot(palette.primary)
                        ColorDot(palette.secondary)
                        ColorDot(palette.tertiary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = { }) { Text("Primary Accent Button") }
            }

            SectionLabel("Appearance Mode")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.darkModeOverride == null,
                    onClick = { onUpdate { it.copy(darkModeOverride = null) } },
                    label = { Text("Preset Default") }
                )
                FilterChip(
                    selected = settings.darkModeOverride == true,
                    onClick = { onUpdate { it.copy(darkModeOverride = true) } },
                    label = { Text("Force Dark") }
                )
                FilterChip(
                    selected = settings.darkModeOverride == false,
                    onClick = { onUpdate { it.copy(darkModeOverride = false) } },
                    label = { Text("Force Light") }
                )
            }

            SectionLabel("Curated Presets")
            StarsThemePresets.all.forEach { preset ->
                val active = settings.themeId == preset.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) preset.primary.copy(alpha = 0.16f) else palette.glassSurface)
                        .border(1.5.dp, if (active) preset.primary else palette.glassBorder, RoundedCornerShape(20.dp))
                        .clickable {
                            onUpdate {
                                it.copy(
                                    themeId = preset.id,
                                    darkModeOverride = null,
                                    wallpaperPrimaryHex = preset.primary.toArgb().toLong() and 0xFFFFFFFFL,
                                    wallpaperSecondaryHex = preset.secondary.toArgb().toLong() and 0xFFFFFFFFL,
                                    wallpaperBgHex = preset.background.toArgb().toLong() and 0xFFFFFFFFL
                                )
                            }
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(preset.primary, preset.secondary)))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.name, style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                        Text(if (preset.isDark) "Dark Atmosphere" else "Light Atmosphere", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                    }
                    if (active) {
                        Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = preset.primary)
                    }
                }
            }

            SectionLabel("Custom RGB Theme")
            val primaryColor = Color(settings.customPrimaryHex)
            val secondaryColor = Color(settings.customSecondaryHex)
            GlassCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Custom RGB Mixer", style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                    FilterChip(
                        selected = settings.themeId == "custom_rgb",
                        onClick = { onUpdate { it.copy(themeId = "custom_rgb") } },
                        label = { Text(if (settings.themeId == "custom_rgb") "Active" else "Apply") }
                    )
                }
                Spacer(Modifier.height(6.dp))
                RgbControl("Primary Red", primaryColor.red, Color(0xFFEF4444)) { r ->
                    val next = Color(r, primaryColor.green, primaryColor.blue, 1f).toArgb().toLong() and 0xFFFFFFFFL
                    onUpdate { it.copy(themeId = "custom_rgb", customPrimaryHex = next, wallpaperPrimaryHex = next) }
                }
                RgbControl("Primary Green", primaryColor.green, Color(0xFF22C55E)) { g ->
                    val next = Color(primaryColor.red, g, primaryColor.blue, 1f).toArgb().toLong() and 0xFFFFFFFFL
                    onUpdate { it.copy(themeId = "custom_rgb", customPrimaryHex = next, wallpaperPrimaryHex = next) }
                }
                RgbControl("Primary Blue", primaryColor.blue, Color(0xFF3B82F6)) { b ->
                    val next = Color(primaryColor.red, primaryColor.green, b, 1f).toArgb().toLong() and 0xFFFFFFFFL
                    onUpdate { it.copy(themeId = "custom_rgb", customPrimaryHex = next, wallpaperPrimaryHex = next) }
                }
                Spacer(Modifier.height(6.dp))
                RgbControl("Secondary Red", secondaryColor.red, Color(0xFFEF4444)) { r ->
                    val next = Color(r, secondaryColor.green, secondaryColor.blue, 1f).toArgb().toLong() and 0xFFFFFFFFL
                    onUpdate { it.copy(themeId = "custom_rgb", customSecondaryHex = next, wallpaperSecondaryHex = next) }
                }
                RgbControl("Secondary Blue", secondaryColor.blue, Color(0xFF3B82F6)) { b ->
                    val next = Color(secondaryColor.red, secondaryColor.green, b, 1f).toArgb().toLong() and 0xFFFFFFFFL
                    onUpdate { it.copy(themeId = "custom_rgb", customSecondaryHex = next, wallpaperSecondaryHex = next) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ColorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
    )
}

@Composable
private fun RgbControl(label: String, value: Float, tint: Color, onChange: (Float) -> Unit) {
    StarsSliderRow(
        title = label,
        valueLabel = "${(value * 255).toInt()}",
        value = value,
        valueRange = 0f..1f,
        onValueChange = onChange,
        accent = tint
    )
}
