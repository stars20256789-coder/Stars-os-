package com.example.ui.screens

import android.view.KeyEvent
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
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.data.BatteryTelemetry
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.data.SystemControlSnapshot
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.theme.LocalStarsPalette

@Composable
fun ControlCenterScreen(
    settings: StarsSettings,
    battery: BatteryTelemetry,
    snapshot: SystemControlSnapshot,
    torchOn: Boolean,
    onRefreshSnapshot: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenVolume: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) onRefreshSnapshot()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val effectiveBrightness = if (settings.inAppBrightness >= 0f) settings.inAppBrightness else snapshot.systemBrightness

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "Control Center",
            subtitle = "Real device states • System panels where Android requires",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Primary connectivity grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Wifi,
                    label = "Wi-Fi",
                    status = if (snapshot.wifiConnected) "Connected" else "Open Panel",
                    active = snapshot.wifiConnected,
                    onClick = { SystemBridge.openWifiPanel(context) }
                )
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Bluetooth,
                    label = "Bluetooth",
                    status = if (!snapshot.bluetoothSupported) "Unavailable" else if (snapshot.bluetoothEnabled) "On" else "Off",
                    active = snapshot.bluetoothEnabled,
                    onClick = { SystemBridge.openBluetoothSettings(context) }
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.AirplanemodeActive,
                    label = "Airplane",
                    status = if (snapshot.airplaneModeOn) "On" else "Settings",
                    active = snapshot.airplaneModeOn,
                    onClick = { SystemBridge.openAirplaneSettings(context) }
                )
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = "Flashlight",
                    status = if (!snapshot.hasFlashlight) "No Flash" else if (torchOn) "On" else "Off",
                    active = torchOn,
                    onClick = onToggleTorch
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.DarkMode,
                    label = "Dark Mode",
                    status = if (palette.isDark) "Active" else "Light",
                    active = palette.isDark,
                    onClick = onToggleDarkMode
                )
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.DoNotDisturbOn,
                    label = "DND",
                    status = if (!snapshot.dndPermissionGranted) "Grant Access" else if (snapshot.dndOn) "On" else "Off",
                    active = snapshot.dndOn,
                    onClick = {
                        SystemBridge.toggleDnd(context)
                        onRefreshSnapshot()
                    }
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.ScreenRotation,
                    label = "Auto-Rotate",
                    status = if (!snapshot.writeSettingsGranted) "Settings" else if (snapshot.autoRotateOn) "On" else "Locked",
                    active = snapshot.autoRotateOn,
                    onClick = {
                        SystemBridge.toggleAutoRotate(context)
                        onRefreshSnapshot()
                    }
                )
                ControlTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Volume Panel",
                    status = "Media ${(snapshot.mediaVolume * 100 / snapshot.mediaMax)}%",
                    active = true,
                    onClick = onOpenVolume
                )
            }

            // Brightness Card
            GlassCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Brightness", style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                    }
                    Text(
                        text = if (snapshot.writeSettingsGranted) "System • ${(effectiveBrightness * 100).toInt()}%" else "Window • ${(effectiveBrightness * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary
                    )
                }
                Slider(
                    value = effectiveBrightness.coerceIn(0.05f, 1f),
                    onValueChange = onBrightnessChange,
                    valueRange = 0.05f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = palette.primary,
                        inactiveTrackColor = palette.onBackground.copy(alpha = 0.14f)
                    )
                )
                if (!snapshot.writeSettingsGranted) {
                    Text(
                        text = "Controls in-app window brightness now. Tap here to grant Write Settings for global brightness.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceMuted,
                        modifier = Modifier.clickable { SystemBridge.openWriteSettingsPermission(context) }
                    )
                }
            }

            // Media Transport Card
            GlassCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Media Playback", style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                        Text("Dispatches standard Android media keys", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { SystemBridge.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = palette.onBackground)
                        }
                        IconButton(onClick = { SystemBridge.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(palette.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = Color(0xFF06101D))
                            }
                        }
                        IconButton(onClick = { SystemBridge.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = palette.onBackground)
                        }
                    }
                }
            }

            // Battery & Quick Footer Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(modifier = Modifier.weight(1.4f), cornerRadius = 22.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (battery.isCharging) Color(0xFF22C55E) else palette.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("${battery.percent}% • ${battery.pluggedSource}", style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                            Text("${battery.temperatureC}°C • ${battery.healthLabel}", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                        }
                    }
                }
                GlassCard(modifier = Modifier.weight(0.6f), cornerRadius = 22.dp, onClick = onOpenLockPreview) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Lock Preview", tint = palette.secondary)
                            Text("Lock", style = MaterialTheme.typography.labelSmall, color = palette.onBackground)
                        }
                    }
                }
                GlassCard(modifier = Modifier.weight(0.6f), cornerRadius = 22.dp, onClick = onOpenSettings) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = palette.primary)
                            Text("Setup", style = MaterialTheme.typography.labelSmall, color = palette.onBackground)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ControlTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    status: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalStarsPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (active) palette.primary.copy(alpha = 0.22f) else palette.glassSurface)
            .border(1.dp, if (active) palette.primary.copy(alpha = 0.55f) else palette.glassBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (active) palette.primary else palette.onBackground.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) Color(0xFF06101D) else palette.onBackground,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.titleSmall, color = palette.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(status, style = MaterialTheme.typography.labelSmall, color = if (active) palette.primary else palette.onSurfaceMuted, maxLines = 1)
        }
    }
}
