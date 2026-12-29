package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ControlCamera
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.StarsSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsNavRow
import com.example.ui.components.StarsToggleRow
import com.example.ui.theme.LocalStarsPalette

@Composable
fun CustomizationCenterScreen(
    settings: StarsSettings,
    onUpdate: ((StarsSettings) -> StarsSettings) -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenEdgeLab: () -> Unit,
    onOpenCharging: () -> Unit,
    onOpenMotion: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenSettings: () -> Unit,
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
            title = "Customization Hub",
            subtitle = "Toggle every STARS OS engine independently",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionLabel("Studios")
            GlassCard(cornerRadius = 24.dp) {
                StarsNavRow(Icons.Rounded.Wallpaper, "Wallpaper Studio", "10 modes, custom photo & parallax", "In-App", palette.primary, onOpenWallpaper)
                StarsNavRow(Icons.Rounded.Palette, "Theme Engine", "7 presets & custom RGB picker", "In-App", palette.secondary, onOpenThemes)
                StarsNavRow(Icons.Rounded.Waves, "Edge Lighting Lab", "RGB borders, patterns & side panel", "In-App", Color(0xFF00F5D4), onOpenEdgeLab)
                StarsNavRow(Icons.Rounded.ControlCamera, "Motion & Gestures", "Shake, tilt parallax & proximity", "In-App", Color(0xFFF59E0B), onOpenMotion)
                StarsNavRow(Icons.AutoMirrored.Rounded.VolumeUp, "Sound & Haptics", "Original synthesized chimes", "In-App", Color(0xFF38BDF8), onOpenSound)
                StarsNavRow(Icons.Rounded.Bolt, "Charging Preview", "4 energy ring themes & effects", "In-App", Color(0xFF22C55E), onOpenCharging)
                StarsNavRow(Icons.Rounded.Lock, "Lock Screen Preview", "4 animated clocks & BiometricPrompt", "In-App", Color(0xFF818CF8), onOpenLockPreview)
            }

            SectionLabel("Quick Master Switches")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "Charging Animation",
                    subtitle = "Show animated core when plugged in",
                    checked = settings.chargingEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(chargingEnabled = v) } },
                    accent = Color(0xFF22C55E)
                )
                StarsToggleRow(
                    icon = Icons.Rounded.Waves,
                    title = "Edge Lighting Border",
                    subtitle = "Glowing perimeter animation",
                    checked = settings.edgeLightingEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(edgeLightingEnabled = v) } },
                    accent = Color(0xFF00F5D4)
                )
                StarsToggleRow(
                    icon = Icons.AutoMirrored.Rounded.ViewSidebar,
                    title = "Smart Side Panel",
                    subtitle = "Quick edge handle for tools & media",
                    checked = settings.sidePanelEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(sidePanelEnabled = v) } },
                    accent = palette.primary
                )
                StarsToggleRow(
                    icon = Icons.Rounded.Grain,
                    title = "Wallpaper Particles",
                    subtitle = "Floating dynamic stardust dots",
                    checked = settings.wallpaperParticlesEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(wallpaperParticlesEnabled = v) } },
                    accent = palette.secondary
                )
                StarsToggleRow(
                    icon = Icons.Rounded.ControlCamera,
                    title = "Wallpaper Tilt Parallax",
                    subtitle = "3D depth shifting via accelerometer",
                    checked = settings.wallpaperParallaxEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(wallpaperParallaxEnabled = v) } },
                    accent = Color(0xFFF59E0B)
                )
                StarsToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Floating Global Particles",
                    subtitle = "Master switch for ambient particles",
                    checked = settings.floatingParticlesEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(floatingParticlesEnabled = v) } },
                    accent = palette.primary
                )
                StarsToggleRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "Custom Sound Engine",
                    subtitle = "Original synthesized UI sounds",
                    checked = settings.soundMasterEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(soundMasterEnabled = v) } },
                    accent = Color(0xFF38BDF8)
                )
                StarsToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Haptic Feedback",
                    subtitle = "Crisp tactile clicks on interactions",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(hapticsEnabled = v) } },
                    accent = Color(0xFFEC4899)
                )
                StarsToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Notification Effects",
                    subtitle = "Pulse edge glow on incoming alerts",
                    checked = settings.notificationEffectsEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(notificationEffectsEnabled = v) } },
                    accent = palette.tertiary
                )
                StarsToggleRow(
                    icon = Icons.Rounded.Speed,
                    title = "Volume Panel Animations",
                    subtitle = "Smooth slide & glow transitions",
                    checked = settings.volumeAnimationsEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(volumeAnimationsEnabled = v) } },
                    accent = palette.primary
                )
                StarsToggleRow(
                    icon = Icons.Rounded.Bolt,
                    title = "Low-Power Mode (RMX3201)",
                    subtitle = "Pauses particles & parallax to save RAM/battery",
                    checked = settings.lowPowerMode,
                    onCheckedChange = { v -> onUpdate { it.copy(lowPowerMode = v) } },
                    accent = Color(0xFF22C55E)
                )
            }

            Spacer(Modifier.height(6.dp))
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(Icons.Rounded.AutoAwesome, "Full 15-Category Settings", "Permissions, widgets, lock screen & RMX3201 report", null, palette.primary, onOpenSettings)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
