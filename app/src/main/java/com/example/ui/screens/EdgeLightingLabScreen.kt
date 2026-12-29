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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.EdgePattern
import com.example.data.EdgeStyle
import com.example.data.StarsSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.components.SectionLabel
import com.example.ui.components.StarsSliderRow
import com.example.ui.components.StarsToggleRow
import com.example.ui.theme.LocalStarsPalette

@Composable
fun EdgeLightingLabScreen(
    settings: StarsSettings,
    onUpdate: ((StarsSettings) -> StarsSettings) -> Unit,
    onPulseEdge: () -> Unit,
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
            title = "Edge Lighting & Panel",
            subtitle = "Live perimeter glow renders around this screen",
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
                StarsToggleRow(
                    Icons.Rounded.Waves,
                    "Enable Edge Lighting",
                    "Animated glowing perimeter inside STARS OS",
                    settings.edgeLightingEnabled,
                    { v -> onUpdate { it.copy(edgeLightingEnabled = v) } }
                )
                StarsToggleRow(
                    Icons.Rounded.NotificationsActive,
                    "Flash on Notifications",
                    "Pulses brightly when a real notification arrives",
                    settings.edgeOnNotification,
                    { v -> onUpdate { it.copy(edgeOnNotification = v) } }
                )
                Spacer(Modifier.height(6.dp))
                Button(onClick = onPulseEdge, modifier = Modifier.fillMaxWidth()) {
                    Text("Trigger Edge Flash Preview")
                }
            }

            SectionLabel("Lighting Style")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EdgeStyle.entries.forEach { style ->
                    FilterChip(
                        selected = settings.edgeStyle == style,
                        onClick = { onUpdate { it.copy(edgeStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }

            SectionLabel("Animation Pattern")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EdgePattern.entries.forEach { pat ->
                    FilterChip(
                        selected = settings.edgePattern == pat,
                        onClick = { onUpdate { it.copy(edgePattern = pat) } },
                        label = { Text(pat.label) }
                    )
                }
            }

            SectionLabel("Geometry & Glow")
            GlassCard(cornerRadius = 24.dp) {
                StarsSliderRow("Speed", "${String.format("%.1f", settings.edgeSpeed)}x", settings.edgeSpeed, 0.25f..1.8f, { v -> onUpdate { it.copy(edgeSpeed = v) } })
                StarsSliderRow("Brightness", "${(settings.edgeBrightness * 100).toInt()}%", settings.edgeBrightness, 0.2f..1f, { v -> onUpdate { it.copy(edgeBrightness = v) } })
                StarsSliderRow("Thickness", "${String.format("%.1f", settings.edgeThicknessDp)} dp", settings.edgeThicknessDp, 2f..10f, { v -> onUpdate { it.copy(edgeThicknessDp = v) } })
                StarsSliderRow("Corner Radius", "${settings.edgeCornerDp.toInt()} dp", settings.edgeCornerDp, 4f..46f, { v -> onUpdate { it.copy(edgeCornerDp = v) } })
            }

            SectionLabel("Smart Side Panel")
            GlassCard(cornerRadius = 24.dp) {
                StarsToggleRow(Icons.AutoMirrored.Rounded.ViewSidebar, "Enable Side Panel", "Glowing edge handle on screen border", settings.sidePanelEnabled, { v -> onUpdate { it.copy(sidePanelEnabled = v) } })
                StarsToggleRow(Icons.Rounded.SwapHoriz, "Anchor on Right Edge", "Off = Left edge handle", settings.sidePanelRight, { v -> onUpdate { it.copy(sidePanelRight = v) } })
                StarsToggleRow(Icons.Rounded.Apps, "Quick Tools", "Torch, Volume, Control, Lock, Charge", settings.sidePanelShowTools, { v -> onUpdate { it.copy(sidePanelShowTools = v) } })
                StarsToggleRow(Icons.Rounded.MusicNote, "Music Controls", "Prev, Play/Pause & Next media keys", settings.sidePanelShowMusic, { v -> onUpdate { it.copy(sidePanelShowMusic = v) } })
                StarsToggleRow(Icons.Rounded.Apps, "Recent Apps", "Shows last 3 launched apps", settings.sidePanelShowRecents, { v -> onUpdate { it.copy(sidePanelShowRecents = v) } })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
