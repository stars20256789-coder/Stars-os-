package com.example.data

import androidx.compose.runtime.Immutable

enum class WallpaperMode(val label: String) {
    AURORA("Aurora"),
    GRADIENT("Animated Gradient"),
    WAVES("Flowing Waves"),
    LIQUID("Liquid Glass"),
    NEON("Glowing Neon"),
    GEOMETRIC("Geometric Grid"),
    ABSTRACT("Abstract Shapes"),
    NEBULA_ART("Nebula Artwork"),
    SILK_ART("Silk Artwork"),
    CUSTOM_PHOTO("Custom Photo")
}

enum class GradientDirection(val label: String) {
    VERTICAL("Top to Bottom"),
    HORIZONTAL("Left to Right"),
    DIAGONAL("Diagonal"),
    RADIAL("Radial Pulse")
}

enum class EdgeStyle(val label: String) {
    RGB("RGB Spectrum"),
    RAINBOW("Rainbow Flow"),
    NEON_BLUE("Neon Blue"),
    PURPLE("Cosmic Purple"),
    GRADIENT("Theme Gradient")
}

enum class EdgePattern(val label: String) {
    FLOW("Continuous Flow"),
    PULSE("Energy Pulse"),
    BREATHE("Soft Breathe"),
    DUAL_WAVE("Dual Wave")
}

enum class ChargingTheme(val label: String) {
    PLASMA_RING("Plasma Ring"),
    LIQUID_CORE("Liquid Core"),
    ELECTRIC_SURGE("Electric Surge"),
    MINIMAL_HALO("Minimal Halo")
}

enum class ClockStyle(val label: String) {
    STACKED("Stacked Hero"),
    MINIMAL("Minimal Line"),
    ORBIT("Orbit Halo"),
    TERMINAL("Mono Terminal")
}

enum class GestureAction(val label: String) {
    NONE("No Action"),
    FLASHLIGHT("Toggle Flashlight"),
    WALLPAPER_PULSE("Wallpaper Pulse"),
    EDGE_FLASH("Edge Lighting Flash"),
    CONTROL_CENTER("Open Control Center"),
    LOCK_PREVIEW("Lock Screen Preview"),
    CHARGING_PREVIEW("Charging Preview"),
    APP_DRAWER("Open App Drawer")
}

@Immutable
data class StarsFolder(
    val id: String,
    val name: String,
    val packages: List<String>
)

@Immutable
data class StarsSettings(
    // Theme Engine
    val themeId: String = "futuristic_dark",
    val darkModeOverride: Boolean? = null, // null = follow preset
    val customPrimaryHex: Long = 0xFF00E5FF,
    val customSecondaryHex: Long = 0xFF8B5CF6,
    val customBgHex: Long = 0xFF070A14,

    // Home Screen & Launcher
    val gridColumns: Int = 4, // 3, 4, 5
    val iconScale: Float = 1.0f, // 0.8..1.3
    val showIconLabels: Boolean = true,
    val showClockWidget: Boolean = true,
    val showWeatherWidget: Boolean = true,
    val showBatteryWidget: Boolean = true,
    val showSearchBar: Boolean = true,
    val hiddenPackages: Set<String> = emptySet(),
    val pinnedPackages: List<String> = emptyList(),
    val folders: List<StarsFolder> = emptyList(),

    // Weather
    val weatherCity: String = "",
    val weatherEnabled: Boolean = false,
    val lastWeatherTemp: String = "--°",
    val lastWeatherCond: String = "Tap to configure city",
    val lastWeatherHumidity: String = "--%",
    val lastWeatherWind: String = "-- km/h",
    val lastWeatherUpdated: Long = 0L,

    // Wallpaper System
    val wallpaperMode: WallpaperMode = WallpaperMode.AURORA,
    val wallpaperPrimaryHex: Long = 0xFF00E5FF,
    val wallpaperSecondaryHex: Long = 0xFF8B5CF6,
    val wallpaperBgHex: Long = 0xFF070A14,
    val wallpaperCustomPhotoUri: String = "",
    val wallpaperGlowIntensity: Float = 0.72f,
    val wallpaperSpeed: Float = 0.65f,
    val wallpaperParticleDensity: Float = 0.55f,
    val wallpaperBlurIntensity: Float = 0.25f,
    val wallpaperDirection: GradientDirection = GradientDirection.DIAGONAL,
    val wallpaperParticlesEnabled: Boolean = true,
    val wallpaperGradientMotionEnabled: Boolean = true,
    val wallpaperLightEffectsEnabled: Boolean = true,
    val wallpaperParallaxEnabled: Boolean = true,
    val wallpaperTimeBasedTheme: Boolean = false,
    val wallpaperBatteryAware: Boolean = true,

    // Animation Engine
    val globalAnimationSpeed: Float = 1.0f, // 0.5..1.8
    val fadeTransitionsEnabled: Boolean = true,
    val scaleTransitionsEnabled: Boolean = true,
    val rippleEffectsEnabled: Boolean = true,
    val floatingParticlesEnabled: Boolean = true,
    val cardAnimationsEnabled: Boolean = true,
    val bootAnimationEnabled: Boolean = true,

    // Lock Screen Preview
    val lockClockStyle: ClockStyle = ClockStyle.STACKED,
    val lockClockFont: String = "display", // display, mono, sans
    val lockShowNotifications: Boolean = true,
    val lockShowBattery: Boolean = true,
    val lockShowFingerprintArt: Boolean = true,

    // Charging Animation
    val chargingAutoShow: Boolean = true,
    val chargingEnabled: Boolean = true,
    val chargingTheme: ChargingTheme = ChargingTheme.PLASMA_RING,
    val chargingParticlesEnabled: Boolean = true,
    val chargingLiquidEnabled: Boolean = true,
    val chargingElectricEnabled: Boolean = true,
    val chargingGlowRingEnabled: Boolean = true,
    val chargingFullAlertEnabled: Boolean = true,

    // Edge Lighting & Side Panel
    val edgeLightingEnabled: Boolean = true,
    val edgeStyle: EdgeStyle = EdgeStyle.GRADIENT,
    val edgePattern: EdgePattern = EdgePattern.FLOW,
    val edgeSpeed: Float = 0.6f,
    val edgeBrightness: Float = 0.8f,
    val edgeThicknessDp: Float = 4.5f,
    val edgeCornerDp: Float = 28f,
    val edgeOnNotification: Boolean = true,
    val sidePanelEnabled: Boolean = true,
    val sidePanelRight: Boolean = true,
    val sidePanelShowTools: Boolean = true,
    val sidePanelShowMusic: Boolean = true,
    val sidePanelShowRecents: Boolean = true,

    // Gestures & Motion
    val shakeGestureEnabled: Boolean = true,
    val shakeSensitivity: Float = 0.55f,
    val shakeAction: GestureAction = GestureAction.WALLPAPER_PULSE,
    val tiltGestureEnabled: Boolean = true,
    val tiltSensitivity: Float = 0.65f,
    val doubleTapEnabled: Boolean = true,
    val doubleTapAction: GestureAction = GestureAction.LOCK_PREVIEW,
    val pickupGestureEnabled: Boolean = false,
    val pickupAction: GestureAction = GestureAction.LOCK_PREVIEW,
    val rotationGestureEnabled: Boolean = true,
    val proximityEnabled: Boolean = false,

    // Sound Engine & Haptics
    val soundMasterEnabled: Boolean = true,
    val soundVolume: Float = 0.5f,
    val soundAppOpen: Boolean = true,
    val soundAppClose: Boolean = true,
    val soundTouch: Boolean = true,
    val soundToggle: Boolean = true,
    val soundCharging: Boolean = true,
    val soundNotification: Boolean = true,
    val soundBoot: Boolean = true,
    val hapticsEnabled: Boolean = true,

    // Performance (Realme C21 optimization)
    val lowPowerMode: Boolean = false,
    val inAppBrightness: Float = -1f, // -1 = system default

    // Volume Panel
    val volumeAnimationsEnabled: Boolean = true,

    // Notifications
    val notificationEffectsEnabled: Boolean = true,
    val notificationHistoryEnabled: Boolean = true,

    // Recent Apps inside STARS OS
    val recentPackages: List<String> = emptyList()
)
