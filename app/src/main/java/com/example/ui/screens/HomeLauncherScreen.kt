package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ControlCamera
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatteryTelemetry
import com.example.data.InstalledApp
import com.example.data.StarsFolder
import com.example.data.StarsSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.StarsLogo
import com.example.ui.theme.LocalStarsPalette
import com.example.ui.theme.clockFontFamilyFor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class QuickModuleTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeLauncherScreen(
    settings: StarsSettings,
    battery: BatteryTelemetry,
    installedApps: List<InstalledApp>,
    notificationCount: Int,
    weatherLoading: Boolean,
    onRefreshWeather: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onDoubleTap: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenCharging: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenEdgeLab: () -> Unit,
    onOpenMotion: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenVolume: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateFolder: (String, List<String>) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onQuickGridChange: (Int) -> Unit
) {
    val palette = LocalStarsPalette.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    var now by remember { mutableStateOf(Date()) }
    var showWeatherDialog by remember { mutableStateOf(false) }
    var showQuickCustomize by remember { mutableStateOf(false) }
    var openFolder by remember { mutableStateOf<StarsFolder?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }

    val timeStr = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
    val dateStr = remember(now) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now) }

    val visiblePinned = remember(settings.pinnedPackages, installedApps, settings.hiddenPackages) {
        val chosen = settings.pinnedPackages
            .filterNot { it in settings.hiddenPackages }
            .mapNotNull { pkg -> installedApps.find { it.packageName == pkg } }
        if (chosen.isNotEmpty()) chosen
        else installedApps.filterNot { it.packageName in settings.hiddenPackages }.take(settings.gridColumns * 2)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(settings.doubleTapEnabled) {
                detectTapGestures(
                    onDoubleTap = { if (settings.doubleTapEnabled) onDoubleTap() },
                    onLongPress = { showQuickCustomize = true }
                )
            }
            .pointerInput(Unit) {
                var accum = 0f
                detectVerticalDragGestures(
                    onDragStart = { accum = 0f },
                    onVerticalDrag = { _, dragAmount -> accum += dragAmount },
                    onDragEnd = {
                        when {
                            accum < -120f -> onOpenDrawer()
                            accum > 120f -> onOpenControlCenter()
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Status / Brand Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenSettings() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    StarsLogo(size = 24.dp, animated = !settings.lowPowerMode)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "STARS OS",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                        color = palette.onBackground
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Notification pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.glassSurface)
                            .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                            .clickable(onClick = onOpenNotifications)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("home_notifications_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = palette.primary, modifier = Modifier.size(16.dp))
                            if (notificationCount > 0) {
                                Spacer(Modifier.width(4.dp))
                                Text("$notificationCount", style = MaterialTheme.typography.labelSmall, color = palette.onBackground)
                            }
                        }
                    }
                    // Control center pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.glassSurface)
                            .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                            .clickable(onClick = onOpenControlCenter)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("home_control_center_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Control Center", tint = palette.onBackground, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Multi-page Home Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    // Page 1: Hero Widgets + Docked Modules + Pinned Apps
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (settings.showClockWidget) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 2.dp)
                                    .clickable { onOpenLockPreview() }
                            ) {
                                Text(
                                    text = timeStr,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = clockFontFamilyFor(settings.lockClockFont),
                                        fontSize = 62.sp
                                    ),
                                    color = palette.onBackground
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = dateStr.uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                                        color = palette.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "•  Tap for Lock Preview",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.onSurfaceMuted
                                    )
                                }
                            }
                        }

                        // Weather + Battery Widget Row
                        if (settings.showWeatherWidget || settings.showBatteryWidget) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (settings.showWeatherWidget) {
                                    GlassCard(
                                        modifier = Modifier.weight(1f),
                                        cornerRadius = 22.dp,
                                        onClick = { showWeatherDialog = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Cloud, contentDescription = "Weather", tint = palette.primary, modifier = Modifier.size(20.dp))
                                            if (weatherLoading) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = palette.primary)
                                            } else {
                                                Icon(Icons.Rounded.Refresh, contentDescription = "Configure weather", tint = palette.onSurfaceMuted, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = settings.lastWeatherTemp,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = palette.onBackground
                                        )
                                        Text(
                                            text = if (settings.weatherCity.isNotBlank()) settings.weatherCity else "Set City",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = settings.lastWeatherCond,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.onSurfaceMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (settings.showBatteryWidget) {
                                    GlassCard(
                                        modifier = Modifier.weight(1f),
                                        cornerRadius = 22.dp,
                                        onClick = onOpenCharging
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                                contentDescription = "Battery",
                                                tint = if (battery.isCharging) Color(0xFF22C55E) else palette.secondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = if (battery.isCharging) battery.pluggedSource else battery.healthLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (battery.isCharging) Color(0xFF22C55E) else palette.onSurfaceMuted
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "${battery.percent}%",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = palette.onBackground
                                        )
                                        Text(
                                            text = "${String.format(Locale.US, "%.1f", battery.temperatureC)}°C • ${battery.voltageMv}mV",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.onSurfaceMuted,
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = if (battery.isCharging) "Charging Live" else "Charging Studio →",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.secondary
                                        )
                                    }
                                }
                            }
                        }

                        // Search Pill
                        if (settings.showSearchBar) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth().testTag("home_search_bar"),
                                cornerRadius = 50.dp,
                                onClick = onOpenDrawer
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search apps", tint = palette.primary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Search ${installedApps.size} installed apps...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.onSurfaceMuted,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(palette.primary)
                                    )
                                }
                            }
                        }

                        // Folders + Pinned App Grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(settings.gridColumns),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(settings.folders, key = { "folder_${it.id}" }) { folder ->
                                FolderTile(
                                    folder = folder,
                                    scale = settings.iconScale,
                                    showLabel = settings.showIconLabels,
                                    onClick = { openFolder = folder }
                                )
                            }
                            items(visiblePinned, key = { it.packageName }) { app ->
                                AppIconTile(
                                    app = app,
                                    scale = settings.iconScale,
                                    showLabel = settings.showIconLabels,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { showQuickCustomize = true }
                                )
                            }
                        }
                    }
                } else {
                    // Page 2: STARS OS Experience Hub
                    val modules = remember(palette) {
                        listOf(
                            QuickModuleTile("Customization", "Central Hub", Icons.Rounded.AutoAwesome, palette.primary, onOpenCustomization),
                            QuickModuleTile("Wallpapers", "10 Dynamic Modes", Icons.Rounded.Wallpaper, palette.secondary, onOpenWallpaper),
                            QuickModuleTile("Themes", "RGB & Presets", Icons.Rounded.Palette, Color(0xFFEC4899), onOpenThemes),
                            QuickModuleTile("Edge Lighting", "Borders & Panel", Icons.Rounded.Waves, Color(0xFF00F5D4), onOpenEdgeLab),
                            QuickModuleTile("Charging FX", "4 Energy Themes", Icons.Rounded.Bolt, Color(0xFF22C55E), onOpenCharging),
                            QuickModuleTile("Motion Lab", "Sensors & Gestures", Icons.Rounded.ControlCamera, Color(0xFFF59E0B), onOpenMotion),
                            QuickModuleTile("Lock Preview", "Clocks & Biometrics", Icons.Rounded.Lock, Color(0xFF818CF8), onOpenLockPreview),
                            QuickModuleTile("Sound Studio", "Synthesized Chimes", Icons.Rounded.Tune, Color(0xFF38BDF8), onOpenSound)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "STARS Experience Deck",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.onBackground
                        )
                        Text(
                            text = "Customize every visual, sensor, and sound engine",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceMuted
                        )
                        Spacer(Modifier.height(14.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(modules) { m ->
                                GlassCard(
                                    cornerRadius = 22.dp,
                                    borderColor = m.accent.copy(alpha = 0.35f),
                                    onClick = m.onClick
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(m.accent.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(m.icon, contentDescription = m.title, tint = m.accent, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(m.title, style = MaterialTheme.typography.titleMedium, color = palette.onBackground, maxLines = 1)
                                    Text(m.subtitle, style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Page Indicator Dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { i ->
                    val selected = pagerState.currentPage == i
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(5.dp)
                            .width(if (selected) 22.dp else 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) palette.primary else palette.onBackground.copy(alpha = 0.25f))
                    )
                }
            }

            // Floating Glass Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.glassSurface.copy(alpha = 0.88f))
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(28.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockAction(Icons.Rounded.AutoAwesome, "Customize", palette.primary, onOpenCustomization, "dock_customize")
                DockAction(Icons.Rounded.Wallpaper, "Walls", palette.secondary, onOpenWallpaper, "dock_wallpaper")
                DockAction(Icons.Rounded.Apps, "Drawer", palette.onBackground, onOpenDrawer, "dock_drawer", prominent = true)
                DockAction(Icons.Rounded.Bolt, "Charge", Color(0xFF22C55E), onOpenCharging, "dock_charging")
                DockAction(Icons.Rounded.Settings, "Settings", palette.tertiary, onOpenSettings, "dock_settings")
            }
        }

        // Expanded Folder Overlay
        AnimatedVisibility(
            visible = openFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut() + scaleOut(targetScale = 0.88f)
        ) {
            val folder = openFolder
            if (folder != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { openFolder = null },
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(0.86f).clickable { },
                        cornerRadius = 28.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(folder.name, style = MaterialTheme.typography.headlineMedium, color = palette.onBackground)
                            Row {
                                TextButton(onClick = {
                                    onDeleteFolder(folder.id)
                                    openFolder = null
                                }) {
                                    Text("Remove", color = Color(0xFFEF4444))
                                }
                                IconButton(onClick = { openFolder = null }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close folder", tint = palette.onBackground)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        val fApps = folder.packages.mapNotNull { pkg -> installedApps.find { it.packageName == pkg } }
                        if (fApps.isEmpty()) {
                            Text("No apps inside this folder.", style = MaterialTheme.typography.bodyMedium, color = palette.onSurfaceMuted)
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.height(220.dp)
                            ) {
                                items(fApps) { app ->
                                    AppIconTile(
                                        app = app,
                                        scale = 1.0f,
                                        showLabel = true,
                                        onClick = {
                                            openFolder = null
                                            onLaunchApp(app)
                                        },
                                        onLongClick = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeatherDialog) {
        WeatherConfigDialog(
            currentCity = settings.weatherCity,
            onDismiss = { showWeatherDialog = false },
            onSave = { city ->
                onRefreshWeather(city)
                showWeatherDialog = false
            }
        )
    }

    if (showQuickCustomize) {
        AlertDialog(
            onDismissRequest = { showQuickCustomize = false },
            title = { Text("Home Screen Quick Edit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Grid Columns", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 4, 5).forEach { cols ->
                            val selected = settings.gridColumns == cols
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) palette.primary else palette.onBackground.copy(alpha = 0.08f))
                                    .clickable {
                                        onQuickGridChange(cols)
                                        showQuickCustomize = false
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${cols}x",
                                    color = if (selected) Color(0xFF06101D) else palette.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    TextButton(onClick = {
                        showQuickCustomize = false
                        onOpenWallpaper()
                    }) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Wallpaper Studio")
                    }
                    TextButton(onClick = {
                        showQuickCustomize = false
                        val starter = installedApps.take(4).map { it.packageName }
                        onCreateFolder("Essentials", starter)
                    }) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Create 'Essentials' Folder")
                    }
                    TextButton(onClick = {
                        showQuickCustomize = false
                        onOpenVolume()
                    }) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Volume Panel")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuickCustomize = false }) { Text("Done") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: InstalledApp,
    scale: Float,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalStarsPalette.current
    val iconSize = (52f * scale.coerceIn(0.8f, 1.25f)).dp
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape((iconSize.value * 0.30f).dp))
                .background(palette.glassSurface)
                .border(1.dp, palette.glassBorder.copy(alpha = 0.4f), RoundedCornerShape((iconSize.value * 0.30f).dp)),
            contentAlignment = Alignment.Center
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon.asImageBitmap(),
                    contentDescription = app.label,
                    modifier = Modifier.fillMaxSize().padding(2.dp).clip(RoundedCornerShape((iconSize.value * 0.28f).dp))
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.primary
                )
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FolderTile(
    folder: StarsFolder,
    scale: Float,
    showLabel: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalStarsPalette.current
    val iconSize = (52f * scale.coerceIn(0.8f, 1.25f)).dp
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape((iconSize.value * 0.30f).dp))
                .background(
                    Brush.linearGradient(listOf(palette.primary.copy(alpha = 0.32f), palette.secondary.copy(alpha = 0.28f)))
                )
                .border(1.dp, palette.primary.copy(alpha = 0.45f), RoundedCornerShape((iconSize.value * 0.30f).dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Folder, contentDescription = folder.name, tint = palette.onBackground, modifier = Modifier.size(iconSize * 0.52f))
        }
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelSmall,
                color = palette.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DockAction(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String,
    prominent: Boolean = false
) {
    val palette = LocalStarsPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(if (prominent) 48.dp else 42.dp)
                .clip(RoundedCornerShape(if (prominent) 18.dp else 14.dp))
                .background(
                    if (prominent) Brush.linearGradient(listOf(palette.primary, palette.secondary))
                    else Brush.linearGradient(listOf(accent.copy(alpha = 0.2f), accent.copy(alpha = 0.08f)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (prominent) Color(0xFF06101D) else accent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun WeatherConfigDialog(
    currentCity: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var city by remember { mutableStateOf(currentCity) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Optional Live Weather") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Powered by Open-Meteo (no API key or location permission needed). Enter any city name to fetch live conditions.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City Name") },
                    placeholder = { Text("e.g. Jakarta, Manila, Tokyo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (city.isNotBlank()) onSave(city.trim()) }) { Text("Fetch Weather") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
