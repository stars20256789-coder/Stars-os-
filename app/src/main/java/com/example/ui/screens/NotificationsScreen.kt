package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.services.NotificationCenterBus
import com.example.services.StarsNotificationItem
import com.example.ui.components.CapabilityBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeader
import com.example.ui.theme.LocalStarsPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    settings: StarsSettings,
    listenerGranted: Boolean,
    activeNotifications: List<StarsNotificationItem>,
    historyNotifications: List<StarsNotificationItem>,
    onPulseEdge: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }

    val list = if (showHistory) historyNotifications else activeNotifications
    val grouped = remember(list) { list.groupBy { it.appLabel } }
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "Notifications",
            subtitle = if (listenerGranted) "NotificationListenerService active" else "Requires explicit permission",
            onBack = onBack,
            trailing = {
                if (showHistory && historyNotifications.isNotEmpty()) {
                    IconButton(onClick = { NotificationCenterBus.clearHistory() }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear history", tint = palette.onBackground)
                    }
                }
            }
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (!listenerGranted) {
                GlassCard(cornerRadius = 22.dp, borderColor = palette.primary.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = palette.primary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Enable Notification Access", style = MaterialTheme.typography.titleMedium, color = palette.onBackground)
                                Spacer(Modifier.width(6.dp))
                                CapabilityBadge("Permission")
                            }
                            Text(
                                "Grants STARS OS read-only access to render stylized notification cards and trigger edge lighting locally on device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { SystemBridge.openNotificationListenerSettings(context) }) {
                            Text("Grant Access")
                        }
                        OutlinedButton(onClick = onPulseEdge) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Test Edge Pulse")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showHistory,
                    onClick = { showHistory = false },
                    label = { Text("Active (${activeNotifications.size})") }
                )
                FilterChip(
                    selected = showHistory,
                    onClick = { showHistory = true },
                    label = { Text("History (${historyNotifications.size})") }
                )
                if (listenerGranted) {
                    FilterChip(
                        selected = false,
                        onClick = onPulseEdge,
                        label = { Text("Pulse Edge") },
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = palette.onSurfaceMuted, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (listenerGranted) "All quiet — no notifications yet" else "Grant permission to view live cards",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onSurfaceMuted
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                grouped.forEach { (appName, items) ->
                    item(key = "header_$appName") {
                        Text(
                            text = "$appName (${items.size})".uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.primary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                    items(items, key = { "${it.key}_${it.postTime}" }) { n ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { 20 }
                        ) {
                            GlassCard(cornerRadius = 20.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = palette.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Spacer(Modifier.width(8.dp))
                                    Text(timeFmt.format(Date(n.postTime)), style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                                }
                                if (n.text.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(n.text, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceMuted, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
