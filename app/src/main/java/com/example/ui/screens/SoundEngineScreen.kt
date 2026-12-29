package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.StarsSettings
import com.example.engines.StarsSound
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsSliderRow
import com.example.ui.components.StarsToggleRow
import com.example.ui.theme.LocalStarsPalette

@Composable
fun SoundEngineScreen(
    settings: StarsSettings,
    onUpdate: ((StarsSettings) -> StarsSettings) -> Unit,
    onPreviewSound: (StarsSound) -> Unit,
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
            title = "Sound & Haptics",
            subtitle = "Original synthesized STARS OS sound effects",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.AutoMirrored.Rounded.VolumeUp, "Master Sound Engine", "Zero proprietary sounds — synthesized live", settings.soundMasterEnabled, { v -> onUpdate { it.copy(soundMasterEnabled = v) } })
                StarsSliderRow("In-App Effects Volume", "${(settings.soundVolume * 100).toInt()}%", settings.soundVolume, 0.05f..1f, { v -> onUpdate { it.copy(soundVolume = v) } })
                StarsToggleRow(Icons.Rounded.Vibration, "Haptic Feedback", "Crisp tactile pulses via Vibrator API", settings.hapticsEnabled, { v -> onUpdate { it.copy(hapticsEnabled = v) } })
            }

            SectionLabel("Sound Categories & Audition")
            GlassCard(cornerRadius = 24.dp) {
                SoundCategoryRow(Icons.AutoMirrored.Rounded.OpenInNew, StarsSound.APP_OPEN, settings.soundAppOpen, { v -> onUpdate { it.copy(soundAppOpen = v) } }, { onPreviewSound(StarsSound.APP_OPEN) })
                SoundCategoryRow(Icons.Rounded.CloseFullscreen, StarsSound.APP_CLOSE, settings.soundAppClose, { v -> onUpdate { it.copy(soundAppClose = v) } }, { onPreviewSound(StarsSound.APP_CLOSE) })
                SoundCategoryRow(Icons.Rounded.TouchApp, StarsSound.TOUCH, settings.soundTouch, { v -> onUpdate { it.copy(soundTouch = v) } }, { onPreviewSound(StarsSound.TOUCH) })
                SoundCategoryRow(Icons.Rounded.ToggleOn, StarsSound.TOGGLE, settings.soundToggle, { v -> onUpdate { it.copy(soundToggle = v) } }, { onPreviewSound(StarsSound.TOGGLE) })
                SoundCategoryRow(Icons.Rounded.BatteryChargingFull, StarsSound.CHARGING, settings.soundCharging, { v -> onUpdate { it.copy(soundCharging = v) } }, { onPreviewSound(StarsSound.CHARGING) })
                SoundCategoryRow(Icons.Rounded.Notifications, StarsSound.NOTIFICATION, settings.soundNotification, { v -> onUpdate { it.copy(soundNotification = v) } }, { onPreviewSound(StarsSound.NOTIFICATION) })
                SoundCategoryRow(Icons.Rounded.PowerSettingsNew, StarsSound.BOOT, settings.soundBoot, { v -> onUpdate { it.copy(soundBoot = v) } }, { onPreviewSound(StarsSound.BOOT) })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SoundCategoryRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    sound: StarsSound,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPreview: () -> Unit
) {
    val palette = LocalStarsPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onPreview) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Preview ${sound.label}", tint = palette.primary)
        }
        Column(modifier = Modifier.weight(1f)) {
            StarsToggleRow(icon, sound.label, sound.desc, enabled, onToggle)
        }
    }
}
