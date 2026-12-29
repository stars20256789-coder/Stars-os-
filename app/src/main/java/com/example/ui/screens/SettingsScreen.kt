package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.ControlCamera
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.ClockStyle
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.data.SystemControlSnapshot
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsNavRow
import com.example.ui.components.StarsSliderRow
import com.example.ui.components.StarsToggleRow
import com.example.ui.theme.LocalStarsPalette

/**
 * Complete 15-category STARS OS Settings screen.
 * All changes persist automatically to DataStore Preferences.
 */
@Composable
fun SettingsScreen(
    settings: StarsSettings,
    snapshot: SystemControlSnapshot,
    onUpdate: ((StarsSettings) -> StarsSettings) -> Unit,
    onResetAll: () -> Unit,
    onReplayBoot: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenEdgeLab: () -> Unit,
    onOpenMotion: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenCharging: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCompatibility: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "STARS OS Settings",
            subtitle = "15 categories • Auto-saved locally",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionLabel("1. Display & Brightness")
            GlassCard(cornerRadius = 22.dp) {
                StarsSliderRow(
                    "In-App Brightness",
                    if (settings.inAppBrightness < 0f) "System" else "${(settings.inAppBrightness * 100).toInt()}%",
                    if (settings.inAppBrightness < 0f) snapshot.systemBrightness else settings.inAppBrightness,
                    0.05f..1f,
                    { v -> onUpdate { it.copy(inAppBrightness = v) } }
                )
                if (!snapshot.writeSettingsGranted) {
                    TextButton(onClick = { SystemBridge.openWriteSettingsPermission(context) }) {
                        Text("Grant Write Settings for global brightness →")
                    }
                }
            }

            SectionLabel("2. Wallpaper & Themes")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(Icons.Rounded.Wallpaper, "Wallpaper Studio", settings.wallpaperMode.label, "In-App", palette.primary, onOpenWallpaper)
                StarsNavRow(Icons.Rounded.Palette, "Theme Engine", palette.name, "In-App", palette.secondary, onOpenThemes)
            }

            SectionLabel("3. Animations")
            GlassCard(cornerRadius = 22.dp) {
                StarsSliderRow("Global Speed", "${String.format("%.1f", settings.globalAnimationSpeed)}x", settings.globalAnimationSpeed, 0.5f..1.8f, { v -> onUpdate { it.copy(globalAnimationSpeed = v) } })
                StarsToggleRow(Icons.Rounded.AutoAwesome, "Fade Transitions", "Smooth opacity screen transitions", settings.fadeTransitionsEnabled, { v -> onUpdate { it.copy(fadeTransitionsEnabled = v) } })
                StarsToggleRow(Icons.Rounded.Speed, "Scale Transitions", "Zoom spring animations on panels", settings.scaleTransitionsEnabled, { v -> onUpdate { it.copy(scaleTransitionsEnabled = v) } })
                StarsToggleRow(Icons.Rounded.PowerSettingsNew, "Startup Boot Animation", "Show STARS OS logo reveal on launch", settings.bootAnimationEnabled, { v -> onUpdate { it.copy(bootAnimationEnabled = v) } })
                TextButton(onClick = onReplayBoot) { Text("Replay In-App Boot Animation") }
            }

            SectionLabel("4. Edge Lighting")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(Icons.Rounded.Waves, "Edge Lighting Lab", "${settings.edgeStyle.label} • ${settings.edgePattern.label}", "In-App", Color(0xFF00F5D4), onOpenEdgeLab)
            }

            SectionLabel("5. Charging Effects")
            GlassCard(cornerRadius = 22.dp) {
                StarsToggleRow(Icons.Rounded.BatteryChargingFull, "Enable Charging FX", settings.chargingTheme.label, settings.chargingEnabled, { v -> onUpdate { it.copy(chargingEnabled = v) } }, accent = Color(0xFF22C55E))
                StarsToggleRow(Icons.Rounded.Bolt, "Auto-Launch on Plug", "Opens while STARS OS is in foreground", settings.chargingAutoShow, { v -> onUpdate { it.copy(chargingAutoShow = v) } })
                StarsToggleRow(Icons.Rounded.AutoAwesome, "Charging Particles", "Orbiting energy sparks", settings.chargingParticlesEnabled, { v -> onUpdate { it.copy(chargingParticlesEnabled = v) } })
                StarsToggleRow(Icons.Rounded.Waves, "Liquid Fill Core", "Dynamic animated battery level wave", settings.chargingLiquidEnabled, { v -> onUpdate { it.copy(chargingLiquidEnabled = v) } })
                StarsToggleRow(Icons.Rounded.Bolt, "Electric Surge Arc", "High-energy spinning arc", settings.chargingElectricEnabled, { v -> onUpdate { it.copy(chargingElectricEnabled = v) } })
                StarsToggleRow(Icons.Rounded.Info, "Full-Charge Alert", "Highlights 100% status banner", settings.chargingFullAlertEnabled, { v -> onUpdate { it.copy(chargingFullAlertEnabled = v) } })
                TextButton(onClick = onOpenCharging) { Text("Open Charging Animation Preview") }
            }

            SectionLabel("6. Sound & Vibration")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(Icons.AutoMirrored.Rounded.VolumeUp, "Sound & Haptics Studio", if (settings.soundMasterEnabled) "Active • ${(settings.soundVolume * 100).toInt()}%" else "Muted", "In-App", Color(0xFF38BDF8), onOpenSound)
            }

            SectionLabel("7. Control Center")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(Icons.Rounded.Tune, "Open Control Center", "Real toggles & system panels", "Permission", palette.primary, onOpenControlCenter)
            }

            SectionLabel("8. Lock Screen")
            GlassCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClockStyle.entries.forEach { cs ->
                        FilterChip(
                            selected = settings.lockClockStyle == cs,
                            onClick = { onUpdate { it.copy(lockClockStyle = cs) } },
                            label = { Text(cs.label) }
                        )
                    }
                }
                StarsToggleRow(Icons.Rounded.Lock, "Show Fingerprint Ring", "Decorative halo + real BiometricPrompt", settings.lockShowFingerprintArt, { v -> onUpdate { it.copy(lockShowFingerprintArt = v) } })
                StarsToggleRow(Icons.Rounded.Notifications, "Show Notification Cards", "Requires Notification Access", settings.lockShowNotifications, { v -> onUpdate { it.copy(lockShowNotifications = v) } })
                StarsNavRow(Icons.Rounded.Lock, "Launch Lock Screen Preview", "Preview-only (cannot replace system lock)", "In-App", Color(0xFF818CF8), onOpenLockPreview)
            }

            SectionLabel("9. Notifications")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(
                    Icons.Rounded.Notifications,
                    "Notification Center",
                    if (snapshot.notificationListenerGranted) "Access Granted" else "Permission Needed",
                    "Permission",
                    palette.tertiary,
                    onOpenNotifications
                )
            }

            SectionLabel("10. Widgets")
            GlassCard(cornerRadius = 22.dp) {
                StarsToggleRow(Icons.Rounded.Widgets, "Clock & Date Widget", "Hero clock at top of home screen", settings.showClockWidget, { v -> onUpdate { it.copy(showClockWidget = v) } })
                StarsToggleRow(Icons.Rounded.Widgets, "Weather Widget", "Optional Open-Meteo live weather", settings.showWeatherWidget, { v -> onUpdate { it.copy(showWeatherWidget = v) } })
                StarsToggleRow(Icons.Rounded.BatteryChargingFull, "Battery Widget", "Live % temperature & voltage", settings.showBatteryWidget, { v -> onUpdate { it.copy(showBatteryWidget = v) } })
                StarsToggleRow(Icons.Rounded.Widgets, "Search Bar Pill", "Quick search for installed apps", settings.showSearchBar, { v -> onUpdate { it.copy(showSearchBar = v) } })
            }

            SectionLabel("11. Gestures & Motion")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(Icons.Rounded.ControlCamera, "Motion & Gesture Lab", "Shake, tilt, double-tap, proximity", "In-App", Color(0xFFF59E0B), onOpenMotion)
            }

            SectionLabel("12. Icons & Fonts")
            GlassCard(cornerRadius = 22.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 4, 5).forEach { cols ->
                        FilterChip(
                            selected = settings.gridColumns == cols,
                            onClick = { onUpdate { it.copy(gridColumns = cols) } },
                            label = { Text("$cols Cols") }
                        )
                    }
                }
                StarsSliderRow("Icon Size", "${(settings.iconScale * 100).toInt()}%", settings.iconScale, 0.8f..1.25f, { v -> onUpdate { it.copy(iconScale = v) } })
                StarsToggleRow(Icons.Rounded.GridView, "Show Icon Labels", "Display app names under icons", settings.showIconLabels, { v -> onUpdate { it.copy(showIconLabels = v) } })
                Spacer(Modifier.height(4.dp))
                Text("Clock Font Family", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("display" to "Space Grotesk", "mono" to "JetBrains Mono", "sans" to "Jakarta Sans").forEach { (id, label) ->
                        FilterChip(
                            selected = settings.lockClockFont == id,
                            onClick = { onUpdate { it.copy(lockClockFont = id) } },
                            label = { Text(label) }
                        )
                    }
                }
            }

            SectionLabel("13. Battery Optimization (RMX3201)")
            GlassCard(cornerRadius = 22.dp) {
                StarsToggleRow(Icons.Rounded.BatterySaver, "Low-Power Mode", "Halts particles & parallax for Helio G35 / 3GB RAM", settings.lowPowerMode, { v -> onUpdate { it.copy(lowPowerMode = v) } }, accent = Color(0xFF22C55E))
                StarsToggleRow(Icons.Rounded.BatteryChargingFull, "Auto-Throttle at ≤20%", "Reduces wallpaper animation automatically", settings.wallpaperBatteryAware, { v -> onUpdate { it.copy(wallpaperBatteryAware = v) } })
            }

            SectionLabel("14. Privacy & Permissions")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(
                    Icons.Rounded.Home,
                    "Default Home Launcher",
                    if (snapshot.isDefaultHome) "STARS OS is your Home app" else "Tap to choose default Home app",
                    "Role",
                    palette.primary
                ) { SystemBridge.openHomeRoleChooser(context) }
                StarsNavRow(
                    Icons.Rounded.Brightness6,
                    "Write System Settings",
                    if (snapshot.writeSettingsGranted) "Granted" else "Needed for global brightness & rotation",
                    "Permission",
                    Color(0xFFF59E0B)
                ) { SystemBridge.openWriteSettingsPermission(context) }
                StarsNavRow(
                    Icons.Rounded.PrivacyTip,
                    "Notification Access",
                    if (snapshot.notificationListenerGranted) "Granted (local-only)" else "Optional for notification cards",
                    "Permission",
                    palette.secondary
                ) { SystemBridge.openNotificationListenerSettings(context) }
            }

            SectionLabel("15. About STARS OS & RMX3201")
            GlassCard(cornerRadius = 22.dp) {
                StarsNavRow(
                    Icons.Rounded.Info,
                    "Compatibility Report",
                    "Realme C21 (RMX3201), Android limits & Custom ROM scope",
                    "ROM Info",
                    palette.secondary,
                    onOpenCompatibility
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "STARS OS v1.0.0 • Native Kotlin & Jetpack Compose\nThis APK is a launcher & customization suite, not a replacement Android OS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceMuted
                )
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Text("  Reset All Settings to Default")
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset STARS OS?") },
            text = { Text("Restores default theme, wallpaper, grid, gestures, and sound preferences. Your installed apps will not be affected.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    onClick = {
                        onResetAll()
                        showResetDialog = false
                    }
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}
