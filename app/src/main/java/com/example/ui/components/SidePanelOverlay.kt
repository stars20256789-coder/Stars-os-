package com.example.ui.components

import android.media.AudioManager
import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.InstalledApp
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.ui.theme.LocalStarsPalette

/**
 * Optional floating edge handle + slide-out Smart Side Panel for quick tools,
 * media controls, volume/brightness shortcuts, and recent apps.
 */
@Composable
fun SidePanelOverlay(
    settings: StarsSettings,
    isOpen: Boolean,
    torchOn: Boolean,
    installedApps: List<InstalledApp>,
    onToggleOpen: (Boolean) -> Unit,
    onToggleTorch: () -> Unit,
    onOpenVolume: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenChargingPreview: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!settings.sidePanelEnabled) return
    val palette = LocalStarsPalette.current
    val context = LocalContext.current
    val alignEnd = settings.sidePanelRight

    Box(modifier = modifier.fillMaxSize()) {
        // Slim glowing edge handle
        if (!isOpen) {
            Box(
                modifier = Modifier
                    .align(if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 2.dp)
                    .size(width = 48.dp, height = 104.dp)
                    .clickable { onToggleOpen(true) },
                contentAlignment = if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(72.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(listOf(palette.primary.copy(alpha = 0.25f), palette.primary, palette.secondary.copy(alpha = 0.45f)))
                        )
                )
            }
        }

        // Scrim when open
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable { onToggleOpen(false) }
            )
        }

        // Panel drawer
        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(initialOffsetX = { if (alignEnd) it else -it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { if (alignEnd) it else -it }) + fadeOut(),
            modifier = Modifier.align(if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .width(92.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.glassSurface.copy(alpha = 0.92f))
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(28.dp))
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = { onToggleOpen(false) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Side Panel", tint = palette.onSurfaceMuted)
                }

                if (settings.sidePanelShowTools) {
                    SideToolButton(
                        icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = "Torch",
                        active = torchOn,
                        onClick = onToggleTorch
                    )
                    SideToolButton(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = "Volume",
                        onClick = {
                            onToggleOpen(false)
                            onOpenVolume()
                        }
                    )
                    SideToolButton(
                        icon = Icons.Rounded.Brightness6,
                        label = "Control",
                        onClick = {
                            onToggleOpen(false)
                            onOpenControlCenter()
                        }
                    )
                    SideToolButton(
                        icon = Icons.Rounded.Lock,
                        label = "Lock",
                        onClick = {
                            onToggleOpen(false)
                            onOpenLockPreview()
                        }
                    )
                    SideToolButton(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = "Charge",
                        onClick = {
                            onToggleOpen(false)
                            onOpenChargingPreview()
                        }
                    )
                    SideToolButton(
                        icon = Icons.Rounded.Settings,
                        label = "Settings",
                        onClick = {
                            onToggleOpen(false)
                            onOpenSettings()
                        }
                    )
                }

                if (settings.sidePanelShowMusic) {
                    HorizontalDivider(color = palette.glassBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Row(horizontalArrangement = Arrangement.Center) {
                        IconButton(onClick = { SystemBridge.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = palette.onBackground, modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = { SystemBridge.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.primary.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = palette.primary, modifier = Modifier.size(22.dp))
                        }
                    }
                    IconButton(onClick = { SystemBridge.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = palette.onBackground, modifier = Modifier.size(20.dp))
                    }
                }

                if (settings.sidePanelShowRecents && settings.recentPackages.isNotEmpty()) {
                    val recents = settings.recentPackages.mapNotNull { pkg -> installedApps.find { it.packageName == pkg } }.take(3)
                    if (recents.isNotEmpty()) {
                        HorizontalDivider(color = palette.glassBorder, modifier = Modifier.padding(vertical = 4.dp))
                        recents.forEach { app ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onToggleOpen(false)
                                        onLaunchApp(app)
                                    }
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon.asImageBitmap(),
                                        contentDescription = app.label,
                                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(palette.primary.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Tune, contentDescription = app.label, tint = palette.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalStarsPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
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
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted, maxLines = 1)
    }
}
