package com.example.ui.screens

import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.ControlCamera
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.GestureAction
import com.example.data.StarsSettings
import com.example.engines.MotionState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsSliderRow
import com.example.ui.components.StarsToggleRow
import com.example.ui.theme.LocalStarsPalette
import java.util.Locale

@Composable
fun MotionGesturesScreen(
    settings: StarsSettings,
    motionState: MotionState,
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
            title = "Motion & Gestures",
            subtitle = "Real Android accelerometer, proximity & DisplayManager",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live Sensor Visualizer Card
            GlassCard(cornerRadius = 24.dp, borderColor = palette.primary.copy(alpha = 0.45f)) {
                Text("Live Sensor Telemetry", style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                Text(
                    text = "Accel: ${if (motionState.hasAccelerometer) "Detected" else "Unavailable"} • Prox: ${if (motionState.hasProximity) "Detected" else "Unavailable"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.primary
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Canvas(modifier = Modifier.sizeBox(96.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.45f
                        drawCircle(palette.primary.copy(alpha = 0.25f), r, c, style = Stroke(2.5f))
                        drawLine(palette.onBackground.copy(alpha = 0.14f), Offset(0f, c.y), Offset(size.width, c.y), 1f)
                        drawLine(palette.onBackground.copy(alpha = 0.14f), Offset(c.x, 0f), Offset(c.x, size.height), 1f)
                        val dot = Offset(
                            (c.x - motionState.tiltX * r).coerceIn(8f, size.width - 8f),
                            (c.y + motionState.tiltY * r).coerceIn(8f, size.height - 8f)
                        )
                        drawCircle(palette.primary, 10f, dot)
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Tilt X: ${String.format(Locale.US, "%+.2f", motionState.tiltX)}", style = MaterialTheme.typography.labelMedium, color = palette.onBackground)
                        Text("Tilt Y: ${String.format(Locale.US, "%+.2f", motionState.tiltY)}", style = MaterialTheme.typography.labelMedium, color = palette.onBackground)
                        Text("G-Force: ${String.format(Locale.US, "%.2f", motionState.accelMagnitude / 9.81f)} g", style = MaterialTheme.typography.labelMedium, color = palette.secondary)
                        Text(
                            "Proximity: ${if (motionState.isNearProximity) "NEAR" else "FAR"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (motionState.isNearProximity) Color(0xFFF59E0B) else palette.onSurfaceMuted
                        )
                        val rotLabel = when (motionState.displayRotation) {
                            Surface.ROTATION_90 -> "90°"
                            Surface.ROTATION_180 -> "180°"
                            Surface.ROTATION_270 -> "270°"
                            else -> "0°"
                        }
                        Text("Rotation: $rotLabel", style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceMuted)
                    }
                }
            }

            SectionLabel("A. Shake Gesture")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.Rounded.Vibration, "Shake to Trigger", "Battery-safe debounced accelerometer trigger", settings.shakeGestureEnabled, { v -> onUpdate { it.copy(shakeGestureEnabled = v) } })
                StarsSliderRow("Sensitivity", "${(settings.shakeSensitivity * 100).toInt()}%", settings.shakeSensitivity, 0.1f..1f, { v -> onUpdate { it.copy(shakeSensitivity = v) } })
                ActionSelectorRow("Shake Action", settings.shakeAction) { act -> onUpdate { it.copy(shakeAction = act) } }
            }

            SectionLabel("B. Tilt Parallax")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.Rounded.ControlCamera, "Tilt Depth Parallax", "Moves wallpaper layers with device tilt", settings.tiltGestureEnabled, { v -> onUpdate { it.copy(tiltGestureEnabled = v) } })
                StarsSliderRow("Parallax Sensitivity", "${(settings.tiltSensitivity * 100).toInt()}%", settings.tiltSensitivity, 0.1f..1f, { v -> onUpdate { it.copy(tiltSensitivity = v) } })
            }

            SectionLabel("C. Double Tap Launcher")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.Rounded.TouchApp, "Double Tap Home", "Triggers configurable shortcut on home canvas", settings.doubleTapEnabled, { v -> onUpdate { it.copy(doubleTapEnabled = v) } })
                ActionSelectorRow("Double Tap Action", settings.doubleTapAction) { act -> onUpdate { it.copy(doubleTapAction = act) } }
            }

            SectionLabel("D–F. Pickup, Rotation & Proximity")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.Rounded.Sensors, "Pick-Up Detection", "Optional tilt-up clock preview trigger", settings.pickupGestureEnabled, { v -> onUpdate { it.copy(pickupGestureEnabled = v) } })
                if (settings.pickupGestureEnabled) {
                    ActionSelectorRow("Pick-Up Action", settings.pickupAction) { act -> onUpdate { it.copy(pickupAction = act) } }
                }
                StarsToggleRow(Icons.Rounded.ScreenRotation, "Rotation Transition FX", "Edge flash on orientation change via DisplayManager", settings.rotationGestureEnabled, { v -> onUpdate { it.copy(rotationGestureEnabled = v) } })
                StarsToggleRow(Icons.Rounded.Sensors, "Proximity Pocket Dim", "Softly dims in-app screen when sensor is covered", settings.proximityEnabled, { v -> onUpdate { it.copy(proximityEnabled = v) } })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun Modifier.sizeBox(dp: androidx.compose.ui.unit.Dp) = this.height(dp).padding(end = 4.dp).fillMaxWidth(0.35f)

@Composable
private fun ActionSelectorRow(
    title: String,
    selected: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    val palette = LocalStarsPalette.current
    Column(modifier = Modifier.padding(top = 6.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = palette.onSurfaceMuted)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GestureAction.entries.forEach { act ->
                FilterChip(
                    selected = selected == act,
                    onClick = { onSelect(act) },
                    label = { Text(act.label) }
                )
            }
        }
    }
}
