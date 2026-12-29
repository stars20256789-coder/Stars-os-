package com.example

import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engines.StarsSound
import com.example.ui.components.BootSplashScreen
import com.example.ui.components.DynamicWallpaperBackground
import com.example.ui.components.EdgeLightingOverlay
import com.example.ui.components.SidePanelOverlay
import com.example.ui.components.VolumePanelSheet
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.ChargingScreen
import com.example.ui.screens.CompatibilityScreen
import com.example.ui.screens.ControlCenterScreen
import com.example.ui.screens.CustomizationCenterScreen
import com.example.ui.screens.EdgeLightingLabScreen
import com.example.ui.screens.HomeLauncherScreen
import com.example.ui.screens.LockScreenPreview
import com.example.ui.screens.MotionGesturesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SoundEngineScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.WallpaperStudioScreen
import com.example.ui.theme.StarsOSTheme
import com.example.ui.theme.StarsThemePresets

class MainActivity : ComponentActivity() {

    private val vm: StarsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val battery by vm.battery.collectAsStateWithLifecycle()
            val motionState by vm.motionState.collectAsStateWithLifecycle()
            val installedApps by vm.installedApps.collectAsStateWithLifecycle()
            val snapshot by vm.controlSnapshot.collectAsStateWithLifecycle()
            val route by vm.currentRoute.collectAsStateWithLifecycle()
            val showBoot by vm.showBoot.collectAsStateWithLifecycle()
            val showVolume by vm.showVolumePanel.collectAsStateWithLifecycle()
            val sideOpen by vm.sidePanelOpen.collectAsStateWithLifecycle()
            val torchOn by vm.torchOn.collectAsStateWithLifecycle()
            val edgeFlashTarget by vm.edgeFlash.collectAsStateWithLifecycle()
            val pulseTarget by vm.wallpaperPulse.collectAsStateWithLifecycle()
            val activeNotifs by vm.activeNotifications.collectAsStateWithLifecycle()
            val historyNotifs by vm.historyNotifications.collectAsStateWithLifecycle()
            val notifConnected by vm.notifListenerConnected.collectAsStateWithLifecycle()
            val weatherLoading by vm.weatherLoading.collectAsStateWithLifecycle()
            val banner by vm.statusBanner.collectAsStateWithLifecycle()

            val edgeFlash by animateFloatAsState(edgeFlashTarget, tween(360), label = "edge_flash")
            val pulseBoost by animateFloatAsState(pulseTarget, tween(420), label = "wp_pulse")

            // Apply optional in-app window brightness override
            LaunchedEffect(settings.inAppBrightness) {
                val lp = window.attributes
                lp.screenBrightness = if (settings.inAppBrightness >= 0f) settings.inAppBrightness.coerceIn(0.05f, 1f)
                else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = lp
            }

            val palette = StarsThemePresets.resolve(
                themeId = settings.themeId,
                forceDarkMode = settings.darkModeOverride,
                customPrimaryHex = settings.customPrimaryHex,
                customSecondaryHex = settings.customSecondaryHex,
                customBgHex = settings.customBgHex
            )

            StarsOSTheme(palette = palette) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Persistent animated wallpaper canvas underneath all screens
                    DynamicWallpaperBackground(
                        settings = settings,
                        batteryPercent = battery.percent,
                        tiltX = motionState.tiltX,
                        tiltY = motionState.tiltY,
                        pulseBoost = pulseBoost
                    )

                    // Active route screen with configurable transitions
                    val animDur = (260f / settings.globalAnimationSpeed.coerceIn(0.5f, 1.8f)).toInt().coerceIn(120, 420)
                    AnimatedContent(
                        targetState = route,
                        transitionSpec = {
                            val enter = if (settings.scaleTransitionsEnabled) {
                                fadeIn(tween(animDur)) + scaleIn(tween(animDur), initialScale = 0.96f)
                            } else {
                                fadeIn(tween(if (settings.fadeTransitionsEnabled) animDur else 0))
                            }
                            val exit = if (settings.scaleTransitionsEnabled) {
                                fadeOut(tween(animDur)) + scaleOut(tween(animDur), targetScale = 1.03f)
                            } else {
                                fadeOut(tween(if (settings.fadeTransitionsEnabled) animDur else 0))
                            }
                            enter togetherWith exit
                        },
                        label = "stars_router"
                    ) { target ->
                        when (target) {
                            StarsRoute.Home -> HomeLauncherScreen(
                                settings = settings,
                                battery = battery,
                                installedApps = installedApps,
                                notificationCount = activeNotifs.size,
                                weatherLoading = weatherLoading,
                                onRefreshWeather = vm::refreshWeather,
                                onLaunchApp = vm::launchApp,
                                onDoubleTap = { vm.executeGestureAction(settings.doubleTapAction) },
                                onOpenDrawer = { vm.navigateTo(StarsRoute.Drawer) },
                                onOpenControlCenter = {
                                    vm.refreshControlSnapshot()
                                    vm.navigateTo(StarsRoute.ControlCenter)
                                },
                                onOpenNotifications = {
                                    vm.refreshControlSnapshot()
                                    vm.navigateTo(StarsRoute.Notifications)
                                },
                                onOpenLockPreview = { vm.navigateTo(StarsRoute.LockPreview) },
                                onOpenCharging = { vm.navigateTo(StarsRoute.Charging) },
                                onOpenCustomization = { vm.navigateTo(StarsRoute.Customization) },
                                onOpenWallpaper = { vm.navigateTo(StarsRoute.Wallpaper) },
                                onOpenThemes = { vm.navigateTo(StarsRoute.Themes) },
                                onOpenEdgeLab = { vm.navigateTo(StarsRoute.EdgeLab) },
                                onOpenMotion = { vm.navigateTo(StarsRoute.Motion) },
                                onOpenSound = { vm.navigateTo(StarsRoute.Sound) },
                                onOpenVolume = { vm.setVolumePanelVisible(true) },
                                onOpenSettings = {
                                    vm.refreshControlSnapshot()
                                    vm.navigateTo(StarsRoute.Settings)
                                },
                                onCreateFolder = vm::createFolder,
                                onDeleteFolder = vm::deleteFolder,
                                onQuickGridChange = { cols -> vm.updateSettings { it.copy(gridColumns = cols) } }
                            )
                            StarsRoute.Drawer -> AppDrawerScreen(
                                settings = settings,
                                installedApps = installedApps,
                                onBack = vm::navigateBack,
                                onLaunchApp = vm::launchApp,
                                onTogglePin = vm::togglePin,
                                onToggleHide = vm::toggleHide
                            )
                            StarsRoute.ControlCenter -> ControlCenterScreen(
                                settings = settings,
                                battery = battery,
                                snapshot = snapshot,
                                torchOn = torchOn,
                                onRefreshSnapshot = vm::refreshControlSnapshot,
                                onToggleTorch = vm::toggleTorch,
                                onToggleDarkMode = vm::toggleDarkMode,
                                onBrightnessChange = vm::setBrightness,
                                onOpenVolume = { vm.setVolumePanelVisible(true) },
                                onOpenLockPreview = { vm.navigateTo(StarsRoute.LockPreview) },
                                onOpenSettings = { vm.navigateTo(StarsRoute.Settings) },
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Notifications -> NotificationsScreen(
                                settings = settings,
                                listenerGranted = snapshot.notificationListenerGranted || notifConnected,
                                activeNotifications = activeNotifs,
                                historyNotifications = historyNotifs,
                                onPulseEdge = vm::triggerEdgeFlash,
                                onBack = vm::navigateBack
                            )
                            StarsRoute.LockPreview -> LockScreenPreview(
                                settings = settings,
                                battery = battery,
                                notifications = activeNotifs,
                                onUnlock = vm::navigateBack
                            )
                            StarsRoute.Charging -> ChargingScreen(
                                settings = settings,
                                battery = battery,
                                onSelectTheme = { t -> vm.updateSettings { it.copy(chargingTheme = t) } },
                                onDismiss = vm::navigateBack
                            )
                            StarsRoute.Customization -> CustomizationCenterScreen(
                                settings = settings,
                                onUpdate = vm::updateSettings,
                                onOpenWallpaper = { vm.navigateTo(StarsRoute.Wallpaper) },
                                onOpenThemes = { vm.navigateTo(StarsRoute.Themes) },
                                onOpenEdgeLab = { vm.navigateTo(StarsRoute.EdgeLab) },
                                onOpenCharging = { vm.navigateTo(StarsRoute.Charging) },
                                onOpenMotion = { vm.navigateTo(StarsRoute.Motion) },
                                onOpenSound = { vm.navigateTo(StarsRoute.Sound) },
                                onOpenLockPreview = { vm.navigateTo(StarsRoute.LockPreview) },
                                onOpenSettings = { vm.navigateTo(StarsRoute.Settings) },
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Wallpaper -> WallpaperStudioScreen(
                                settings = settings,
                                batteryPercent = battery.percent,
                                tiltX = motionState.tiltX,
                                tiltY = motionState.tiltY,
                                onUpdate = vm::updateSettings,
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Themes -> ThemeStudioScreen(
                                settings = settings,
                                onUpdate = vm::updateSettings,
                                onBack = vm::navigateBack
                            )
                            StarsRoute.EdgeLab -> EdgeLightingLabScreen(
                                settings = settings,
                                onUpdate = vm::updateSettings,
                                onPulseEdge = vm::triggerEdgeFlash,
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Motion -> MotionGesturesScreen(
                                settings = settings,
                                motionState = motionState,
                                onUpdate = vm::updateSettings,
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Sound -> SoundEngineScreen(
                                settings = settings,
                                onUpdate = vm::updateSettings,
                                onPreviewSound = { s -> vm.soundEngine.play(s, settings, forcePreview = true) },
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Settings -> SettingsScreen(
                                settings = settings,
                                snapshot = snapshot,
                                onUpdate = vm::updateSettings,
                                onResetAll = vm::resetSettings,
                                onReplayBoot = vm::replayBoot,
                                onOpenWallpaper = { vm.navigateTo(StarsRoute.Wallpaper) },
                                onOpenThemes = { vm.navigateTo(StarsRoute.Themes) },
                                onOpenEdgeLab = { vm.navigateTo(StarsRoute.EdgeLab) },
                                onOpenMotion = { vm.navigateTo(StarsRoute.Motion) },
                                onOpenSound = { vm.navigateTo(StarsRoute.Sound) },
                                onOpenCharging = { vm.navigateTo(StarsRoute.Charging) },
                                onOpenControlCenter = { vm.navigateTo(StarsRoute.ControlCenter) },
                                onOpenLockPreview = { vm.navigateTo(StarsRoute.LockPreview) },
                                onOpenNotifications = { vm.navigateTo(StarsRoute.Notifications) },
                                onOpenCompatibility = { vm.navigateTo(StarsRoute.Compatibility) },
                                onBack = vm::navigateBack
                            )
                            StarsRoute.Compatibility -> CompatibilityScreen(
                                motionState = motionState,
                                onBack = vm::navigateBack
                            )
                        }
                    }

                    // Optional Smart Side Panel (hidden during boot & charging screens)
                    if (!showBoot && route != StarsRoute.Charging) {
                        SidePanelOverlay(
                            settings = settings,
                            isOpen = sideOpen,
                            torchOn = torchOn,
                            installedApps = installedApps,
                            onToggleOpen = vm::setSidePanelOpen,
                            onToggleTorch = vm::toggleTorch,
                            onOpenVolume = { vm.setVolumePanelVisible(true) },
                            onOpenControlCenter = { vm.navigateTo(StarsRoute.ControlCenter) },
                            onOpenLockPreview = { vm.navigateTo(StarsRoute.LockPreview) },
                            onOpenChargingPreview = { vm.navigateTo(StarsRoute.Charging) },
                            onOpenSettings = { vm.navigateTo(StarsRoute.Settings) },
                            onLaunchApp = vm::launchApp
                        )
                    }

                    // Animated Perimeter Edge Lighting
                    if (!showBoot) {
                        EdgeLightingOverlay(settings = settings, flashStrength = edgeFlash)
                    }

                    // Custom Volume Panel
                    VolumePanelSheet(
                        visible = showVolume,
                        settings = settings,
                        snapshot = snapshot,
                        onSnapshotChanged = vm::updateSnapshot,
                        onDismiss = { vm.setVolumePanelVisible(false) },
                        onInteractionSound = { vm.soundEngine.play(StarsSound.TOUCH, settings) }
                    )

                    // Proximity pocket dim overlay (optional sensor feature)
                    AnimatedVisibility(
                        visible = settings.proximityEnabled && motionState.isNearProximity,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.88f)))
                    }

                    // Subtle toast/status pill
                    AnimatedVisibility(
                        visible = banner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 56.dp)
                    ) {
                        banner?.let { msg ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(palette.surface.copy(alpha = 0.94f))
                                    .padding(horizontal = 18.dp, vertical = 8.dp)
                            ) {
                                Text(msg, style = MaterialTheme.typography.labelMedium, color = palette.primary)
                            }
                        }
                    }

                    // Original STARS OS In-App Startup Reveal
                    AnimatedVisibility(
                        visible = showBoot,
                        enter = fadeIn(),
                        exit = fadeOut(tween(420))
                    ) {
                        BootSplashScreen(
                            onFinished = vm::finishBoot,
                            onStartSound = { vm.soundEngine.play(StarsSound.BOOT, settings) }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.motionEngine.start()
        vm.refreshControlSnapshot()
    }

    override fun onPause() {
        super.onPause()
        vm.motionEngine.stop()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        vm.onConfigurationChanged(newConfig)
    }
}
