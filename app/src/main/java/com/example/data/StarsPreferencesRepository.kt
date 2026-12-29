package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.starsDataStore: DataStore<Preferences> by preferencesDataStore(name = "stars_os_settings")

class StarsPreferencesRepository(private val context: Context) {

    private val settingsJsonKey = stringPreferencesKey("settings_json_v1")

    val settingsFlow: Flow<StarsSettings> = context.starsDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            val raw = prefs[settingsJsonKey]
            if (raw.isNullOrBlank()) StarsSettings() else decode(raw)
        }

    suspend fun update(transform: (StarsSettings) -> StarsSettings) {
        context.starsDataStore.edit { prefs ->
            val current = prefs[settingsJsonKey]?.let { decode(it) } ?: StarsSettings()
            val updated = transform(current)
            prefs[settingsJsonKey] = encode(updated)
        }
    }

    suspend fun resetAll() {
        context.starsDataStore.edit { prefs ->
            prefs[settingsJsonKey] = encode(StarsSettings())
        }
    }

    private fun encode(s: StarsSettings): String {
        val o = JSONObject()
        o.put("themeId", s.themeId)
        s.darkModeOverride?.let { o.put("darkModeOverride", it) }
        o.put("customPrimaryHex", s.customPrimaryHex)
        o.put("customSecondaryHex", s.customSecondaryHex)
        o.put("customBgHex", s.customBgHex)

        o.put("gridColumns", s.gridColumns)
        o.put("iconScale", s.iconScale.toDouble())
        o.put("showIconLabels", s.showIconLabels)
        o.put("showClockWidget", s.showClockWidget)
        o.put("showWeatherWidget", s.showWeatherWidget)
        o.put("showBatteryWidget", s.showBatteryWidget)
        o.put("showSearchBar", s.showSearchBar)
        o.put("hiddenPackages", JSONArray(s.hiddenPackages.toList()))
        o.put("pinnedPackages", JSONArray(s.pinnedPackages))
        val foldersArr = JSONArray()
        s.folders.forEach { f ->
            foldersArr.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("packages", JSONArray(f.packages))
            })
        }
        o.put("folders", foldersArr)

        o.put("weatherCity", s.weatherCity)
        o.put("weatherEnabled", s.weatherEnabled)
        o.put("lastWeatherTemp", s.lastWeatherTemp)
        o.put("lastWeatherCond", s.lastWeatherCond)
        o.put("lastWeatherHumidity", s.lastWeatherHumidity)
        o.put("lastWeatherWind", s.lastWeatherWind)
        o.put("lastWeatherUpdated", s.lastWeatherUpdated)

        o.put("wallpaperMode", s.wallpaperMode.name)
        o.put("wallpaperPrimaryHex", s.wallpaperPrimaryHex)
        o.put("wallpaperSecondaryHex", s.wallpaperSecondaryHex)
        o.put("wallpaperBgHex", s.wallpaperBgHex)
        o.put("wallpaperCustomPhotoUri", s.wallpaperCustomPhotoUri)
        o.put("wallpaperGlowIntensity", s.wallpaperGlowIntensity.toDouble())
        o.put("wallpaperSpeed", s.wallpaperSpeed.toDouble())
        o.put("wallpaperParticleDensity", s.wallpaperParticleDensity.toDouble())
        o.put("wallpaperBlurIntensity", s.wallpaperBlurIntensity.toDouble())
        o.put("wallpaperDirection", s.wallpaperDirection.name)
        o.put("wallpaperParticlesEnabled", s.wallpaperParticlesEnabled)
        o.put("wallpaperGradientMotionEnabled", s.wallpaperGradientMotionEnabled)
        o.put("wallpaperLightEffectsEnabled", s.wallpaperLightEffectsEnabled)
        o.put("wallpaperParallaxEnabled", s.wallpaperParallaxEnabled)
        o.put("wallpaperTimeBasedTheme", s.wallpaperTimeBasedTheme)
        o.put("wallpaperBatteryAware", s.wallpaperBatteryAware)

        o.put("globalAnimationSpeed", s.globalAnimationSpeed.toDouble())
        o.put("fadeTransitionsEnabled", s.fadeTransitionsEnabled)
        o.put("scaleTransitionsEnabled", s.scaleTransitionsEnabled)
        o.put("rippleEffectsEnabled", s.rippleEffectsEnabled)
        o.put("floatingParticlesEnabled", s.floatingParticlesEnabled)
        o.put("cardAnimationsEnabled", s.cardAnimationsEnabled)
        o.put("bootAnimationEnabled", s.bootAnimationEnabled)

        o.put("lockClockStyle", s.lockClockStyle.name)
        o.put("lockClockFont", s.lockClockFont)
        o.put("lockShowNotifications", s.lockShowNotifications)
        o.put("lockShowBattery", s.lockShowBattery)
        o.put("lockShowFingerprintArt", s.lockShowFingerprintArt)

        o.put("chargingAutoShow", s.chargingAutoShow)
        o.put("chargingEnabled", s.chargingEnabled)
        o.put("chargingTheme", s.chargingTheme.name)
        o.put("chargingParticlesEnabled", s.chargingParticlesEnabled)
        o.put("chargingLiquidEnabled", s.chargingLiquidEnabled)
        o.put("chargingElectricEnabled", s.chargingElectricEnabled)
        o.put("chargingGlowRingEnabled", s.chargingGlowRingEnabled)
        o.put("chargingFullAlertEnabled", s.chargingFullAlertEnabled)

        o.put("edgeLightingEnabled", s.edgeLightingEnabled)
        o.put("edgeStyle", s.edgeStyle.name)
        o.put("edgePattern", s.edgePattern.name)
        o.put("edgeSpeed", s.edgeSpeed.toDouble())
        o.put("edgeBrightness", s.edgeBrightness.toDouble())
        o.put("edgeThicknessDp", s.edgeThicknessDp.toDouble())
        o.put("edgeCornerDp", s.edgeCornerDp.toDouble())
        o.put("edgeOnNotification", s.edgeOnNotification)
        o.put("sidePanelEnabled", s.sidePanelEnabled)
        o.put("sidePanelRight", s.sidePanelRight)
        o.put("sidePanelShowTools", s.sidePanelShowTools)
        o.put("sidePanelShowMusic", s.sidePanelShowMusic)
        o.put("sidePanelShowRecents", s.sidePanelShowRecents)

        o.put("shakeGestureEnabled", s.shakeGestureEnabled)
        o.put("shakeSensitivity", s.shakeSensitivity.toDouble())
        o.put("shakeAction", s.shakeAction.name)
        o.put("tiltGestureEnabled", s.tiltGestureEnabled)
        o.put("tiltSensitivity", s.tiltSensitivity.toDouble())
        o.put("doubleTapEnabled", s.doubleTapEnabled)
        o.put("doubleTapAction", s.doubleTapAction.name)
        o.put("pickupGestureEnabled", s.pickupGestureEnabled)
        o.put("pickupAction", s.pickupAction.name)
        o.put("rotationGestureEnabled", s.rotationGestureEnabled)
        o.put("proximityEnabled", s.proximityEnabled)

        o.put("soundMasterEnabled", s.soundMasterEnabled)
        o.put("soundVolume", s.soundVolume.toDouble())
        o.put("soundAppOpen", s.soundAppOpen)
        o.put("soundAppClose", s.soundAppClose)
        o.put("soundTouch", s.soundTouch)
        o.put("soundToggle", s.soundToggle)
        o.put("soundCharging", s.soundCharging)
        o.put("soundNotification", s.soundNotification)
        o.put("soundBoot", s.soundBoot)
        o.put("hapticsEnabled", s.hapticsEnabled)

        o.put("lowPowerMode", s.lowPowerMode)
        o.put("inAppBrightness", s.inAppBrightness.toDouble())
        o.put("volumeAnimationsEnabled", s.volumeAnimationsEnabled)
        o.put("notificationEffectsEnabled", s.notificationEffectsEnabled)
        o.put("notificationHistoryEnabled", s.notificationHistoryEnabled)
        o.put("recentPackages", JSONArray(s.recentPackages))
        return o.toString()
    }

    private fun decode(raw: String): StarsSettings = runCatching {
        val o = JSONObject(raw)
        val d = StarsSettings()
        val folders = mutableListOf<StarsFolder>()
        o.optJSONArray("folders")?.let { arr ->
            for (i in 0 until arr.length()) {
                val f = arr.optJSONObject(i) ?: continue
                folders.add(
                    StarsFolder(
                        id = f.optString("id"),
                        name = f.optString("name", "Folder"),
                        packages = f.optJSONArray("packages").toStringList()
                    )
                )
            }
        }
        StarsSettings(
            themeId = o.optString("themeId", d.themeId),
            darkModeOverride = if (o.has("darkModeOverride")) o.optBoolean("darkModeOverride") else null,
            customPrimaryHex = o.optLong("customPrimaryHex", d.customPrimaryHex),
            customSecondaryHex = o.optLong("customSecondaryHex", d.customSecondaryHex),
            customBgHex = o.optLong("customBgHex", d.customBgHex),

            gridColumns = o.optInt("gridColumns", d.gridColumns).coerceIn(3, 5),
            iconScale = o.optDouble("iconScale", d.iconScale.toDouble()).toFloat().coerceIn(0.8f, 1.3f),
            showIconLabels = o.optBoolean("showIconLabels", d.showIconLabels),
            showClockWidget = o.optBoolean("showClockWidget", d.showClockWidget),
            showWeatherWidget = o.optBoolean("showWeatherWidget", d.showWeatherWidget),
            showBatteryWidget = o.optBoolean("showBatteryWidget", d.showBatteryWidget),
            showSearchBar = o.optBoolean("showSearchBar", d.showSearchBar),
            hiddenPackages = o.optJSONArray("hiddenPackages").toStringList().toSet(),
            pinnedPackages = o.optJSONArray("pinnedPackages").toStringList(),
            folders = folders,

            weatherCity = o.optString("weatherCity", d.weatherCity),
            weatherEnabled = o.optBoolean("weatherEnabled", d.weatherEnabled),
            lastWeatherTemp = o.optString("lastWeatherTemp", d.lastWeatherTemp),
            lastWeatherCond = o.optString("lastWeatherCond", d.lastWeatherCond),
            lastWeatherHumidity = o.optString("lastWeatherHumidity", d.lastWeatherHumidity),
            lastWeatherWind = o.optString("lastWeatherWind", d.lastWeatherWind),
            lastWeatherUpdated = o.optLong("lastWeatherUpdated", d.lastWeatherUpdated),

            wallpaperMode = enumOr(o.optString("wallpaperMode"), d.wallpaperMode),
            wallpaperPrimaryHex = o.optLong("wallpaperPrimaryHex", d.wallpaperPrimaryHex),
            wallpaperSecondaryHex = o.optLong("wallpaperSecondaryHex", d.wallpaperSecondaryHex),
            wallpaperBgHex = o.optLong("wallpaperBgHex", d.wallpaperBgHex),
            wallpaperCustomPhotoUri = o.optString("wallpaperCustomPhotoUri", d.wallpaperCustomPhotoUri),
            wallpaperGlowIntensity = o.optDouble("wallpaperGlowIntensity", d.wallpaperGlowIntensity.toDouble()).toFloat(),
            wallpaperSpeed = o.optDouble("wallpaperSpeed", d.wallpaperSpeed.toDouble()).toFloat(),
            wallpaperParticleDensity = o.optDouble("wallpaperParticleDensity", d.wallpaperParticleDensity.toDouble()).toFloat(),
            wallpaperBlurIntensity = o.optDouble("wallpaperBlurIntensity", d.wallpaperBlurIntensity.toDouble()).toFloat(),
            wallpaperDirection = enumOr(o.optString("wallpaperDirection"), d.wallpaperDirection),
            wallpaperParticlesEnabled = o.optBoolean("wallpaperParticlesEnabled", d.wallpaperParticlesEnabled),
            wallpaperGradientMotionEnabled = o.optBoolean("wallpaperGradientMotionEnabled", d.wallpaperGradientMotionEnabled),
            wallpaperLightEffectsEnabled = o.optBoolean("wallpaperLightEffectsEnabled", d.wallpaperLightEffectsEnabled),
            wallpaperParallaxEnabled = o.optBoolean("wallpaperParallaxEnabled", d.wallpaperParallaxEnabled),
            wallpaperTimeBasedTheme = o.optBoolean("wallpaperTimeBasedTheme", d.wallpaperTimeBasedTheme),
            wallpaperBatteryAware = o.optBoolean("wallpaperBatteryAware", d.wallpaperBatteryAware),

            globalAnimationSpeed = o.optDouble("globalAnimationSpeed", d.globalAnimationSpeed.toDouble()).toFloat().coerceIn(0.4f, 2f),
            fadeTransitionsEnabled = o.optBoolean("fadeTransitionsEnabled", d.fadeTransitionsEnabled),
            scaleTransitionsEnabled = o.optBoolean("scaleTransitionsEnabled", d.scaleTransitionsEnabled),
            rippleEffectsEnabled = o.optBoolean("rippleEffectsEnabled", d.rippleEffectsEnabled),
            floatingParticlesEnabled = o.optBoolean("floatingParticlesEnabled", d.floatingParticlesEnabled),
            cardAnimationsEnabled = o.optBoolean("cardAnimationsEnabled", d.cardAnimationsEnabled),
            bootAnimationEnabled = o.optBoolean("bootAnimationEnabled", d.bootAnimationEnabled),

            lockClockStyle = enumOr(o.optString("lockClockStyle"), d.lockClockStyle),
            lockClockFont = o.optString("lockClockFont", d.lockClockFont),
            lockShowNotifications = o.optBoolean("lockShowNotifications", d.lockShowNotifications),
            lockShowBattery = o.optBoolean("lockShowBattery", d.lockShowBattery),
            lockShowFingerprintArt = o.optBoolean("lockShowFingerprintArt", d.lockShowFingerprintArt),

            chargingAutoShow = o.optBoolean("chargingAutoShow", d.chargingAutoShow),
            chargingEnabled = o.optBoolean("chargingEnabled", d.chargingEnabled),
            chargingTheme = enumOr(o.optString("chargingTheme"), d.chargingTheme),
            chargingParticlesEnabled = o.optBoolean("chargingParticlesEnabled", d.chargingParticlesEnabled),
            chargingLiquidEnabled = o.optBoolean("chargingLiquidEnabled", d.chargingLiquidEnabled),
            chargingElectricEnabled = o.optBoolean("chargingElectricEnabled", d.chargingElectricEnabled),
            chargingGlowRingEnabled = o.optBoolean("chargingGlowRingEnabled", d.chargingGlowRingEnabled),
            chargingFullAlertEnabled = o.optBoolean("chargingFullAlertEnabled", d.chargingFullAlertEnabled),

            edgeLightingEnabled = o.optBoolean("edgeLightingEnabled", d.edgeLightingEnabled),
            edgeStyle = enumOr(o.optString("edgeStyle"), d.edgeStyle),
            edgePattern = enumOr(o.optString("edgePattern"), d.edgePattern),
            edgeSpeed = o.optDouble("edgeSpeed", d.edgeSpeed.toDouble()).toFloat(),
            edgeBrightness = o.optDouble("edgeBrightness", d.edgeBrightness.toDouble()).toFloat(),
            edgeThicknessDp = o.optDouble("edgeThicknessDp", d.edgeThicknessDp.toDouble()).toFloat(),
            edgeCornerDp = o.optDouble("edgeCornerDp", d.edgeCornerDp.toDouble()).toFloat(),
            edgeOnNotification = o.optBoolean("edgeOnNotification", d.edgeOnNotification),
            sidePanelEnabled = o.optBoolean("sidePanelEnabled", d.sidePanelEnabled),
            sidePanelRight = o.optBoolean("sidePanelRight", d.sidePanelRight),
            sidePanelShowTools = o.optBoolean("sidePanelShowTools", d.sidePanelShowTools),
            sidePanelShowMusic = o.optBoolean("sidePanelShowMusic", d.sidePanelShowMusic),
            sidePanelShowRecents = o.optBoolean("sidePanelShowRecents", d.sidePanelShowRecents),

            shakeGestureEnabled = o.optBoolean("shakeGestureEnabled", d.shakeGestureEnabled),
            shakeSensitivity = o.optDouble("shakeSensitivity", d.shakeSensitivity.toDouble()).toFloat(),
            shakeAction = enumOr(o.optString("shakeAction"), d.shakeAction),
            tiltGestureEnabled = o.optBoolean("tiltGestureEnabled", d.tiltGestureEnabled),
            tiltSensitivity = o.optDouble("tiltSensitivity", d.tiltSensitivity.toDouble()).toFloat(),
            doubleTapEnabled = o.optBoolean("doubleTapEnabled", d.doubleTapEnabled),
            doubleTapAction = enumOr(o.optString("doubleTapAction"), d.doubleTapAction),
            pickupGestureEnabled = o.optBoolean("pickupGestureEnabled", d.pickupGestureEnabled),
            pickupAction = enumOr(o.optString("pickupAction"), d.pickupAction),
            rotationGestureEnabled = o.optBoolean("rotationGestureEnabled", d.rotationGestureEnabled),
            proximityEnabled = o.optBoolean("proximityEnabled", d.proximityEnabled),

            soundMasterEnabled = o.optBoolean("soundMasterEnabled", d.soundMasterEnabled),
            soundVolume = o.optDouble("soundVolume", d.soundVolume.toDouble()).toFloat(),
            soundAppOpen = o.optBoolean("soundAppOpen", d.soundAppOpen),
            soundAppClose = o.optBoolean("soundAppClose", d.soundAppClose),
            soundTouch = o.optBoolean("soundTouch", d.soundTouch),
            soundToggle = o.optBoolean("soundToggle", d.soundToggle),
            soundCharging = o.optBoolean("soundCharging", d.soundCharging),
            soundNotification = o.optBoolean("soundNotification", d.soundNotification),
            soundBoot = o.optBoolean("soundBoot", d.soundBoot),
            hapticsEnabled = o.optBoolean("hapticsEnabled", d.hapticsEnabled),

            lowPowerMode = o.optBoolean("lowPowerMode", d.lowPowerMode),
            inAppBrightness = o.optDouble("inAppBrightness", d.inAppBrightness.toDouble()).toFloat(),
            volumeAnimationsEnabled = o.optBoolean("volumeAnimationsEnabled", d.volumeAnimationsEnabled),
            notificationEffectsEnabled = o.optBoolean("notificationEffectsEnabled", d.notificationEffectsEnabled),
            notificationHistoryEnabled = o.optBoolean("notificationHistoryEnabled", d.notificationHistoryEnabled),
            recentPackages = o.optJSONArray("recentPackages").toStringList()
        )
    }.getOrDefault(StarsSettings())

    private inline fun <reified T : Enum<T>> enumOr(name: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until length()) {
            val s = optString(i)
            if (s.isNotBlank()) list.add(s)
        }
        return list
    }
}
