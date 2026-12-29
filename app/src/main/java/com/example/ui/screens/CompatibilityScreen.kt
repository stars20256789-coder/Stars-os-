package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.os.Build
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.engines.MotionState
import com.example.ui.components.CapabilityBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.theme.LocalStarsPalette
import java.util.Locale

@Composable
fun CompatibilityScreen(
    motionState: MotionState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current

    val totalRamGb = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        String.format(Locale.US, "%.1f GB", info.totalMem / (1024.0 * 1024.0 * 1024.0))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "RMX3201 Compatibility",
            subtitle = "Real device specs & honest Android boundaries",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionLabel("Live Device Info")
            GlassCard(cornerRadius = 22.dp) {
                SpecRow("Device Model", "${Build.MANUFACTURER} ${Build.MODEL}")
                SpecRow("Android Version", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                SpecRow("Total RAM", totalRamGb)
                SpecRow("Target Profile", "Realme C21 (RMX3201) • Helio G35 / 720p IPS")
                SpecRow("Accelerometer", if (motionState.hasAccelerometer) "Available" else "Missing")
                SpecRow("Proximity Sensor", if (motionState.hasProximity) "Available" else "Missing")
            }

            SectionLabel("Feature Capability Matrix")
            GlassCard(cornerRadius = 22.dp) {
                MatrixItem("Dynamic Wallpapers & Particles", "In-App", "Smooth Canvas rendering with auto low-power throttle for Helio G35.")
                MatrixItem("Theme Engine & Custom RGB", "In-App", "Applies instantly across every STARS OS screen and widget.")
                MatrixItem("Synthesized Sound & Haptics", "In-App", "Generated locally with AudioTrack — zero copyrighted files.")
                MatrixItem("Edge Lighting & Side Panel", "In-App", "Renders inside STARS OS without requiring invasive overlays.")
                MatrixItem("Home Screen Launcher", "System Role", "Standard Android HOME role lets you set STARS OS as default.")
                MatrixItem("Live Notification Cards", "Permission", "Requires explicit user grant for NotificationListenerService.")
                MatrixItem("Global Brightness & Rotation", "Permission", "Requires WRITE_SETTINGS; otherwise adjusts window brightness.")
                MatrixItem("Flashlight & Volume Streams", "In-App", "Uses real CameraManager torch & AudioManager APIs.")
                MatrixItem("Biometric Verification", "In-App", "Uses real Android BiometricPrompt — never faked.")
                MatrixItem("Replace System Lock Screen", "Custom ROM", "Android blocks third-party apps from replacing secure lock screen.")
                MatrixItem("Hardware Boot Animation", "Custom ROM", "Requires flashing bootanimation.zip via root or AOSP ROM build.")
                MatrixItem("System Fingerprint Animation", "Custom ROM", "Owned by SystemUI / vendor overlay on RMX3201.")
            }

            SectionLabel("Custom ROM Roadmap (Separate Project)")
            GlassCard(cornerRadius = 22.dp) {
                Text(
                    "This Android APK is NOT a full operating system and does not claim to replace Realme UI on RMX3201. " +
                        "See /custom-rom/README.md in the GitHub repository for the separate AOSP/LineageOS device-tree, kernel, " +
                        "and vendor blob research plan required before any flashable ROM can be built or verified.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceMuted
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    val palette = LocalStarsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = palette.onBackground)
    }
}

@Composable
private fun MatrixItem(title: String, badge: String, desc: String) {
    val palette = LocalStarsPalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.onBackground, modifier = Modifier.weight(1f))
            CapabilityBadge(badge)
        }
        Text(desc, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceMuted)
    }
}
