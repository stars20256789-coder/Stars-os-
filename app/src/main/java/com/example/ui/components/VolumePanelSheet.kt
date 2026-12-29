package com.example.ui.components

import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.data.SystemControlSnapshot
import com.example.ui.theme.LocalStarsPalette

@Composable
fun VolumePanelSheet(
    visible: Boolean,
    settings: StarsSettings,
    snapshot: SystemControlSnapshot,
    onSnapshotChanged: (SystemControlSnapshot) -> Unit,
    onDismiss: () -> Unit,
    onInteractionSound: () -> Unit
) {
    val palette = LocalStarsPalette.current
    val context = LocalContext.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismiss
                )
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = if (settings.volumeAnimationsEnabled) slideInVertically { it / 2 } + fadeIn() else fadeIn(),
                exit = if (settings.volumeAnimationsEnabled) slideOutVertically { it / 2 } + fadeOut() else fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = {}
                        ),
                    cornerRadius = 28.dp,
                    backgroundColor = palette.glassSurface.copy(alpha = 0.94f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("STARS Volume Panel", style = MaterialTheme.typography.titleLarge, color = palette.onBackground)
                            Text("Real Android audio streams", style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceMuted)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close volume panel", tint = palette.onBackground)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    VolumeSliderItem(
                        icon = Icons.Rounded.MusicNote,
                        label = "Media",
                        value = snapshot.mediaVolume,
                        max = snapshot.mediaMax,
                        accent = palette.primary,
                        onChange = { v ->
                            SystemBridge.setStreamVolume(context, AudioManager.STREAM_MUSIC, v)
                            onSnapshotChanged(snapshot.copy(mediaVolume = v))
                            onInteractionSound()
                        }
                    )
                    VolumeSliderItem(
                        icon = Icons.Rounded.Notifications,
                        label = "Notification",
                        value = snapshot.notifVolume,
                        max = snapshot.notifMax,
                        accent = palette.secondary,
                        onChange = { v ->
                            SystemBridge.setStreamVolume(context, AudioManager.STREAM_NOTIFICATION, v)
                            onSnapshotChanged(snapshot.copy(notifVolume = v))
                        }
                    )
                    VolumeSliderItem(
                        icon = Icons.Rounded.RingVolume,
                        label = "Ringtone",
                        value = snapshot.ringVolume,
                        max = snapshot.ringMax,
                        accent = palette.tertiary,
                        onChange = { v ->
                            SystemBridge.setStreamVolume(context, AudioManager.STREAM_RING, v)
                            onSnapshotChanged(snapshot.copy(ringVolume = v))
                        }
                    )
                    VolumeSliderItem(
                        icon = Icons.Rounded.Alarm,
                        label = "Alarm",
                        value = snapshot.alarmVolume,
                        max = snapshot.alarmMax,
                        accent = Color(0xFFF59E0B),
                        onChange = { v ->
                            SystemBridge.setStreamVolume(context, AudioManager.STREAM_ALARM, v)
                            onSnapshotChanged(snapshot.copy(alarmVolume = v))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderItem(
    icon: ImageVector,
    label: String,
    value: Int,
    max: Int,
    accent: Color,
    onChange: (Int) -> Unit
) {
    val palette = LocalStarsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.2f))
                .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = palette.onBackground)
                Text("${(value * 100 / max.coerceAtLeast(1))}%", style = MaterialTheme.typography.labelSmall, color = accent)
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(it.toInt()) },
                valueRange = 0f..max.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = accent,
                    inactiveTrackColor = palette.onBackground.copy(alpha = 0.14f)
                )
            )
        }
    }
}
