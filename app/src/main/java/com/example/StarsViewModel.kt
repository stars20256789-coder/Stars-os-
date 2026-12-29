package com.example

import android.app.Application
import android.content.res.Configuration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatteryTelemetry
import com.example.data.InstalledApp
import com.example.data.StarsFolder
import com.example.data.StarsPreferencesRepository
import com.example.data.StarsSettings
import com.example.data.SystemBridge
import com.example.data.SystemControlSnapshot
import com.example.engines.MotionEvent
import com.example.engines.MotionGestureEngine
import com.example.engines.MotionState
import com.example.engines.SoundEngine
import com.example.engines.StarsSound
import com.example.services.NotificationCenterBus
import com.example.services.StarsNotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface StarsRoute {
    data object Home : StarsRoute
    data object Drawer : StarsRoute
    data object ControlCenter : StarsRoute
    data object Notifications : StarsRoute
    data object LockPreview : StarsRoute
    data object Charging : StarsRoute
    data object Customization : StarsRoute
    data object Wallpaper : StarsRoute
    data object Themes : StarsRoute
    data object EdgeLab : StarsRoute
    data object Motion : StarsRoute
    data object Sound : StarsRoute
    data object Settings : StarsRoute
    data object Compatibility : StarsRoute
}

class StarsViewModel(application: Application) : AndroidViewModel(application) {

    private val ctx = application.applicationContext
    private val prefsRepo = StarsPreferencesRepository(ctx)
    val soundEngine = SoundEngine(ctx)
    val motionEngine = MotionGestureEngine(ctx)

    val settings: StateFlow<StarsSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, StarsSettings())

    val battery: StateFlow<BatteryTelemetry> = SystemBridge.observeBattery(ctx)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BatteryTelemetry())

    val motionState: StateFlow<MotionState> = motionEngine.state
    val activeNotifications: StateFlow<List<StarsNotificationItem>> = NotificationCenterBus.active
    val historyNotifications: StateFlow<List<StarsNotificationItem>> = NotificationCenterBus.history
    val notifListenerConnected: StateFlow<Boolean> = NotificationCenterBus.connected

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _controlSnapshot = MutableStateFlow(SystemBridge.readControlSnapshot(ctx))
    val controlSnapshot: StateFlow<SystemControlSnapshot> = _controlSnapshot.asStateFlow()

    private val _routeStack = MutableStateFlow<List<StarsRoute>>(listOf(StarsRoute.Home))
    val currentRoute: StateFlow<StarsRoute> = MutableStateFlow<StarsRoute>(StarsRoute.Home).apply {
        viewModelScope.launch {
            _routeStack.collect { value = it.lastOrNull() ?: StarsRoute.Home }
        }
    }

    private val _showBoot = MutableStateFlow(true)
    val showBoot: StateFlow<Boolean> = _showBoot.asStateFlow()

    private val _showVolumePanel = MutableStateFlow(false)
    val showVolumePanel: StateFlow<Boolean> = _showVolumePanel.asStateFlow()

    private val _sidePanelOpen = MutableStateFlow(false)
    val sidePanelOpen: StateFlow<Boolean> = _sidePanelOpen.asStateFlow()

    private val _torchOn = MutableStateFlow(false)
    val torchOn: StateFlow<Boolean> = _torchOn.asStateFlow()

    private val _edgeFlash = MutableStateFlow(0f)
    val edgeFlash: StateFlow<Float> = _edgeFlash.asStateFlow()

    private val _wallpaperPulse = MutableStateFlow(0f)
    val wallpaperPulse: StateFlow<Float> = _wallpaperPulse.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var prevCharging = false
    private var bootChecked = false

    init {
        viewModelScope.launch {
            _installedApps.value = SystemBridge.loadInstalledApps(ctx)
        }
        viewModelScope.launch {
            settings.collect { s ->
                motionEngine.shakeEnabled = s.shakeGestureEnabled
                motionEngine.shakeSensitivity = s.shakeSensitivity
                motionEngine.tiltEnabled = s.tiltGestureEnabled
                motionEngine.tiltSensitivity = s.tiltSensitivity
                motionEngine.pickupEnabled = s.pickupGestureEnabled
                motionEngine.proximityEnabled = s.proximityEnabled
                motionEngine.rotationEnabled = s.rotationGestureEnabled
                motionEngine.lowPowerMode = s.lowPowerMode
                if (!bootChecked) {
                    bootChecked = true
                    _showBoot.value = s.bootAnimationEnabled
                }
            }
        }
        viewModelScope.launch {
            battery.collect { b ->
                if (b.isCharging && !prevCharging) {
                    val s = settings.value
                    soundEngine.play(StarsSound.CHARGING, s)
                    if (s.chargingEnabled && s.chargingAutoShow) {
                        navigateTo(StarsRoute.Charging)
                    }
                }
                prevCharging = b.isCharging
            }
        }
        viewModelScope.launch {
            motionEngine.events.collect { ev ->
                val s = settings.value
                when (ev) {
                    MotionEvent.Shake -> executeGestureAction(s.shakeAction)
                    MotionEvent.Pickup -> executeGestureAction(s.pickupAction)
                    is MotionEvent.RotationChanged -> {
                        if (s.rotationGestureEnabled) triggerEdgeFlash()
                    }
                }
            }
        }
        viewModelScope.launch {
            NotificationCenterBus.pulseEvent.collect {
                val s = settings.value
                if (s.notificationEffectsEnabled && s.edgeOnNotification) {
                    triggerEdgeFlash()
                }
                soundEngine.play(StarsSound.NOTIFICATION, s)
            }
        }
    }

    fun finishBoot() {
        _showBoot.value = false
    }

    fun replayBoot() {
        _showBoot.value = true
    }

    fun navigateTo(route: StarsRoute) {
        val s = settings.value
        soundEngine.play(StarsSound.APP_OPEN, s)
        soundEngine.haptic(s, strong = false)
        _sidePanelOpen.value = false
        _routeStack.value = if (route == StarsRoute.Home) listOf(StarsRoute.Home)
        else _routeStack.value.filterNot { it == route } + route
    }

    fun navigateBack() {
        val stack = _routeStack.value
        if (stack.size > 1) {
            soundEngine.play(StarsSound.APP_CLOSE, settings.value)
            _routeStack.value = stack.dropLast(1)
        }
    }

    fun updateSettings(transform: (StarsSettings) -> StarsSettings) {
        soundEngine.play(StarsSound.TOGGLE, settings.value)
        soundEngine.haptic(settings.value, strong = false)
        viewModelScope.launch {
            prefsRepo.update(transform)
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            prefsRepo.resetAll()
            showBanner("Settings reset to STARS OS defaults")
        }
    }

    fun refreshControlSnapshot() {
        _controlSnapshot.value = SystemBridge.readControlSnapshot(ctx)
    }

    fun updateSnapshot(next: SystemControlSnapshot) {
        _controlSnapshot.value = next
    }

    fun toggleTorch() {
        val target = !_torchOn.value
        val ok = SystemBridge.setTorch(ctx, target)
        if (ok) {
            _torchOn.value = target
            soundEngine.play(StarsSound.TOGGLE, settings.value)
            soundEngine.haptic(settings.value, strong = true)
        } else {
            showBanner("Flashlight unavailable on this device")
        }
    }

    fun setBrightness(fraction: Float) {
        updateSettings { it.copy(inAppBrightness = fraction.coerceIn(0.05f, 1f)) }
        if (_controlSnapshot.value.writeSettingsGranted) {
            SystemBridge.setSystemBrightness(ctx, fraction)
        }
    }

    fun toggleDarkMode() {
        updateSettings { cur ->
            val currentDark = cur.darkModeOverride ?: (cur.themeId != "premium_light")
            cur.copy(darkModeOverride = !currentDark)
        }
    }

    fun launchApp(app: InstalledApp) {
        soundEngine.play(StarsSound.APP_OPEN, settings.value)
        soundEngine.haptic(settings.value, strong = true)
        val ok = SystemBridge.launchApp(ctx, app.packageName)
        if (ok) {
            viewModelScope.launch {
                prefsRepo.update { cur ->
                    val nextRecents = (listOf(app.packageName) + cur.recentPackages.filterNot { it == app.packageName }).take(8)
                    cur.copy(recentPackages = nextRecents)
                }
            }
        } else {
            showBanner("Unable to launch ${app.label}")
        }
    }

    fun togglePin(pkg: String) {
        updateSettings { cur ->
            val next = if (pkg in cur.pinnedPackages) cur.pinnedPackages - pkg else cur.pinnedPackages + pkg
            cur.copy(pinnedPackages = next)
        }
    }

    fun toggleHide(pkg: String) {
        updateSettings { cur ->
            val next = if (pkg in cur.hiddenPackages) cur.hiddenPackages - pkg else cur.hiddenPackages + pkg
            cur.copy(hiddenPackages = next)
        }
    }

    fun createFolder(name: String, packages: List<String>) {
        if (packages.isEmpty()) return
        updateSettings { cur ->
            val folder = StarsFolder(UUID.randomUUID().toString(), name, packages)
            cur.copy(folders = cur.folders + folder)
        }
        showBanner("Created '$name' folder")
    }

    fun deleteFolder(id: String) {
        updateSettings { cur ->
            cur.copy(folders = cur.folders.filterNot { it.id == id })
        }
    }

    fun refreshWeather(city: String) {
        viewModelScope.launch {
            _weatherLoading.value = true
            prefsRepo.update { it.copy(weatherCity = city, weatherEnabled = true) }
            val result = SystemBridge.fetchLiveWeather(city)
            result.onSuccess { w ->
                prefsRepo.update {
                    it.copy(
                        weatherCity = w.city,
                        lastWeatherTemp = w.tempLabel,
                        lastWeatherCond = w.condition,
                        lastWeatherHumidity = w.humidity,
                        lastWeatherWind = w.wind,
                        lastWeatherUpdated = System.currentTimeMillis()
                    )
                }
                showBanner("Weather updated for ${w.city}")
            }.onFailure { err ->
                showBanner(err.message ?: "Offline — unable to fetch weather")
            }
            _weatherLoading.value = false
        }
    }

    fun executeGestureAction(action: com.example.data.GestureAction) {
        when (action) {
            com.example.data.GestureAction.NONE -> Unit
            com.example.data.GestureAction.FLASHLIGHT -> toggleTorch()
            com.example.data.GestureAction.WALLPAPER_PULSE -> triggerWallpaperPulse()
            com.example.data.GestureAction.EDGE_FLASH -> triggerEdgeFlash()
            com.example.data.GestureAction.CONTROL_CENTER -> navigateTo(StarsRoute.ControlCenter)
            com.example.data.GestureAction.LOCK_PREVIEW -> navigateTo(StarsRoute.LockPreview)
            com.example.data.GestureAction.CHARGING_PREVIEW -> navigateTo(StarsRoute.Charging)
            com.example.data.GestureAction.APP_DRAWER -> navigateTo(StarsRoute.Drawer)
        }
    }

    fun triggerEdgeFlash() {
        viewModelScope.launch {
            _edgeFlash.value = 1f
            kotlinx.coroutines.delay(950)
            _edgeFlash.value = 0f
        }
    }

    fun triggerWallpaperPulse() {
        viewModelScope.launch {
            _wallpaperPulse.value = 1f
            soundEngine.haptic(settings.value, strong = false)
            kotlinx.coroutines.delay(900)
            _wallpaperPulse.value = 0f
        }
    }

    fun setVolumePanelVisible(visible: Boolean) {
        if (visible) refreshControlSnapshot()
        _showVolumePanel.value = visible
    }

    fun setSidePanelOpen(open: Boolean) {
        if (open) soundEngine.play(StarsSound.TOUCH, settings.value)
        _sidePanelOpen.value = open
    }

    fun showBanner(msg: String) {
        viewModelScope.launch {
            _statusBanner.value = msg
            kotlinx.coroutines.delay(2400)
            if (_statusBanner.value == msg) _statusBanner.value = null
        }
    }

    fun onConfigurationChanged(newConfig: Configuration) {
        motionEngine.updateRotationSnapshot()
    }
}
