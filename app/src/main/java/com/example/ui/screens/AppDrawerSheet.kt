package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.InstalledApp
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.ui.components.GlassHeader
import com.example.ui.theme.LocalStarsPalette

@Composable
fun AppDrawerScreen(
    settings: StarsSettings,
    installedApps: List<InstalledApp>,
    onBack: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleHide: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var showHidden by remember { mutableStateOf(false) }
    var selectedApp by remember { mutableStateOf<InstalledApp?>(null) }

    val filtered = remember(installedApps, query, showHidden, settings.hiddenPackages) {
        installedApps.filter { app ->
            val matchesQuery = query.isBlank() || app.label.contains(query, ignoreCase = true)
            val isHidden = app.packageName in settings.hiddenPackages
            matchesQuery && (if (showHidden) isHidden else !isHidden)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.90f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        GlassHeader(
            title = "App Drawer",
            subtitle = "${filtered.size} apps • Long-press to pin or hide",
            onBack = onBack
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search installed applications...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.primary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("drawer_search_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showHidden,
                onClick = { showHidden = false },
                label = { Text("Visible (${installedApps.size - settings.hiddenPackages.size})") }
            )
            FilterChip(
                selected = showHidden,
                onClick = { showHidden = true },
                label = { Text("Hidden (${settings.hiddenPackages.size})") },
                leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (showHidden) Icons.Rounded.Visibility else Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.onSurfaceMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (showHidden) "No hidden apps yet" else "No matching applications found",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onSurfaceMuted
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(settings.gridColumns),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppIconTile(
                        app = app,
                        scale = settings.iconScale,
                        showLabel = true,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { selectedApp = app }
                    )
                }
            }
        }
    }

    selectedApp?.let { app ->
        val isPinned = app.packageName in settings.pinnedPackages
        val isHidden = app.packageName in settings.hiddenPackages
        AlertDialog(
            onDismissRequest = { selectedApp = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon.asImageBitmap(),
                            contentDescription = app.label,
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                    Spacer(Modifier.height(6.dp))
                    DrawerActionRow(Icons.Rounded.PushPin, if (isPinned) "Unpin from Home" else "Pin to Home") {
                        onTogglePin(app.packageName)
                        selectedApp = null
                    }
                    DrawerActionRow(
                        if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        if (isHidden) "Show in Drawer" else "Hide from STARS OS"
                    ) {
                        onToggleHide(app.packageName)
                        selectedApp = null
                    }
                    DrawerActionRow(Icons.Rounded.Info, "Android App Info") {
                        SystemBridge.openAppInfo(context, app.packageName)
                        selectedApp = null
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedApp = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun DrawerActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    val palette = LocalStarsPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = palette.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = palette.onBackground)
    }
}
