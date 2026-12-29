package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.ControlCamera
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.GradientDirection
import com.example.data.StarsSettings
import com.example.data.WallpaperMode
import com.example.ui.components.DynamicWallpaperBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsSliderRow
import com.example.ui.components.StarsToggleRow
import com.example.ui.theme.LocalStarsPalette

private data class PaletteChoice(val name: String, val primary: Long, val secondary: Long, val bg: Long)

private val wallpaperPalettes = listOf(
    PaletteChoice("Blue-Purple", 0xFF3B82F6, 0xFF8B5CF6, 0xFF070A14),
    PaletteChoice("Cyber Cyan", 0xFF00E5FF, 0xFF00BBF9, 0xFF040D12),
    PaletteChoice("Violet", 0xFFA855F7, 0xFF6366F1, 0xFF0C0618),
    PaletteChoice("Neon Pink", 0xFFEC4899, 0xFF8B5CF6, 0xFF140716),
    PaletteChoice("Sunset Orange", 0xFFFF6B4A, 0xFFF59E0B, 0xFF140908),
    PaletteChoice("Emerald", 0xFF10B981, 0xFF2DD4BF, 0xFF04110D),
    PaletteChoice("Dark Neon", 0xFF00F5D4, 0xFFFF007F, 0xFF05050B)
)

@Composable
fun WallpaperStudioScreen(
    settings: StarsSettings,
    batteryPercent: Int,
    tiltX: Float,
    tiltY: Float,
    onUpdate: ((StarsSettings) -> StarsSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current

    // Zero-permission Android Photo Picker (Play Policy compliant!)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdate {
                it.copy(
                    wallpaperMode = WallpaperMode.CUSTOM_PHOTO,
                    wallpaperCustomPhotoUri = uri.toString()
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "Wallpaper Studio",
            subtitle = "Live animated preview & custom palettes",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.5.dp, palette.primary.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                DynamicWallpaperBackground(
                    settings = settings,
                    batteryPercent = batteryPercent,
                    tiltX = tiltX,
                    tiltY = tiltY
                )
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = settings.wallpaperMode.label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = if (settings.lowPowerMode) "Low-Power paused" else "Live Preview • Auto-saved",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            // Mode Picker
            SectionLabel("Wallpaper Mode")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.wallpaperMode == mode,
                        onClick = { onUpdate { it.copy(wallpaperMode = mode) } },
                        label = { Text(mode.label) }
                    )
                }
            }

            Button(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Choose Custom Photo (Zero-Permission Picker)")
            }

            // Color Combinations
            SectionLabel("Color Palettes")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                wallpaperPalettes.forEach { p ->
                    val active = settings.wallpaperPrimaryHex == p.primary && settings.wallpaperSecondaryHex == p.secondary
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) palette.primary.copy(alpha = 0.18f) else palette.glassSurface)
                            .border(1.5.dp, if (active) palette.primary else palette.glassBorder, RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdate {
                                    it.copy(
                                        wallpaperPrimaryHex = p.primary,
                                        wallpaperSecondaryHex = p.secondary,
                                        wallpaperBgHex = p.bg
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(p.primary), Color(p.secondary))))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(p.name, style = MaterialTheme.typography.labelSmall, color = palette.onBackground)
                    }
                }
            }

            // Gradient direction
            SectionLabel("Gradient Direction")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GradientDirection.entries.forEach { dir ->
                    FilterChip(
                        selected = settings.wallpaperDirection == dir,
                        onClick = { onUpdate { it.copy(wallpaperDirection = dir) } },
                        label = { Text(dir.label) }
                    )
                }
            }

            // Fine Sliders
            SectionLabel("Intensity & Physics")
            GlassCard(cornerRadius = 24.dp) {
                StarsSliderRow("Glow Intensity", "${(settings.wallpaperGlowIntensity * 100).toInt()}%", settings.wallpaperGlowIntensity, 0.15f..1.2f, { v -> onUpdate { it.copy(wallpaperGlowIntensity = v) } })
                StarsSliderRow("Animation Speed", "${String.format("%.1f", settings.wallpaperSpeed)}x", settings.wallpaperSpeed, 0.2f..1.8f, { v -> onUpdate { it.copy(wallpaperSpeed = v) } })
                StarsSliderRow("Particle Density", "${(settings.wallpaperParticleDensity * 100).toInt()}%", settings.wallpaperParticleDensity, 0f..1f, { v -> onUpdate { it.copy(wallpaperParticleDensity = v) } })
                StarsSliderRow("Backdrop Scrim / Blur", "${(settings.wallpaperBlurIntensity * 100).toInt()}%", settings.wallpaperBlurIntensity, 0f..1f, { v -> onUpdate { it.copy(wallpaperBlurIntensity = v) } })
            }

            // Separate ON/OFF Switches for every effect
            SectionLabel("Individual Effect Switches")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.Rounded.Grain, "Dynamic Particles", "Stardust field floating across canvas", settings.wallpaperParticlesEnabled, { v -> onUpdate { it.copy(wallpaperParticlesEnabled = v) } })
                StarsToggleRow(Icons.Rounded.AutoMode, "Animated Motion", "Continuously animate gradient/waves", settings.wallpaperGradientMotionEnabled, { v -> onUpdate { it.copy(wallpaperGradientMotionEnabled = v) } })
                StarsToggleRow(Icons.Rounded.LightMode, "Light & Glow Layers", "Nebula orbs, waves & neon sweeps", settings.wallpaperLightEffectsEnabled, { v -> onUpdate { it.copy(wallpaperLightEffectsEnabled = v) } })
                StarsToggleRow(Icons.Rounded.ControlCamera, "Tilt Parallax Depth", "Moves layers with accelerometer tilt", settings.wallpaperParallaxEnabled, { v -> onUpdate { it.copy(wallpaperParallaxEnabled = v) } })
                StarsToggleRow(Icons.Rounded.BlurOn, "Time-Based Palette", "Shifts colors from dawn to midnight", settings.wallpaperTimeBasedTheme, { v -> onUpdate { it.copy(wallpaperTimeBasedTheme = v) } })
                StarsToggleRow(Icons.Rounded.BatterySaver, "Battery-Aware Throttle", "Pauses heavy effects at ≤20% battery", settings.wallpaperBatteryAware, { v -> onUpdate { it.copy(wallpaperBatteryAware = v) } })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
