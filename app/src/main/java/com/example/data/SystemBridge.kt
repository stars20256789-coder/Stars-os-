package com.example.data

import android.app.NotificationManager
import android.app.role.RoleManager
import android.bluetooth.BluetoothManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

@Immutable
data class BatteryTelemetry(
    val percent: Int = 82,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val pluggedSource: String = "Battery",
    val temperatureC: Float = 29.0f,
    val voltageMv: Int = 4100,
    val healthLabel: String = "Good"
)

@Immutable
data class InstalledApp(
    val label: String,
    val packageName: String,
    val icon: Bitmap?
)

@Immutable
data class SystemControlSnapshot(
    val wifiConnected: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val bluetoothSupported: Boolean = true,
    val airplaneModeOn: Boolean = false,
    val dndOn: Boolean = false,
    val dndPermissionGranted: Boolean = false,
    val autoRotateOn: Boolean = false,
    val writeSettingsGranted: Boolean = false,
    val notificationListenerGranted: Boolean = false,
    val isDefaultHome: Boolean = false,
    val hasFlashlight: Boolean = false,
    val systemBrightness: Float = 0.5f,
    val mediaVolume: Int = 0,
    val mediaMax: Int = 15,
    val notifVolume: Int = 0,
    val notifMax: Int = 7,
    val alarmVolume: Int = 0,
    val alarmMax: Int = 7,
    val ringVolume: Int = 0,
    val ringMax: Int = 7
)

@Immutable
data class WeatherResult(
    val city: String,
    val tempLabel: String,
    val condition: String,
    val humidity: String,
    val wind: String
)

object SystemBridge {

    fun observeBattery(context: Context): Flow<BatteryTelemetry> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                trySend(parseBatteryIntent(intent))
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initial = context.registerReceiver(receiver, filter)
        if (initial != null) trySend(parseBatteryIntent(initial))
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    private fun parseBatteryIntent(intent: Intent): BatteryTelemetry {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL && plugged != 0
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> if (isCharging) "Charging" else "Battery"
        }
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
        val volt = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val health = when (intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over-Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Normal"
        }
        return BatteryTelemetry(pct, isCharging, isFull, source, temp, volt, health)
    }

    suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveList = pm.queryIntentActivities(intent, 0)
        val seen = HashSet<String>()
        val result = mutableListOf<InstalledApp>()
        for (info in resolveList) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
            val bitmap = runCatching {
                val drawable = info.loadIcon(pm)
                drawableToBitmap(drawable, 96)
            }.getOrNull()
            result.add(InstalledApp(label = label, packageName = pkg, icon = bitmap))
        }
        result.sortedBy { it.label.lowercase() }
    }

    private fun drawableToBitmap(drawable: Drawable, targetPx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, targetPx, targetPx, true)
        }
        val bitmap = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStart(context, intent)
    }

    fun readControlSnapshot(context: Context): SystemControlSnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val wifi = runCatching {
            val net = cm.activeNetwork
            val caps = net?.let { cm.getNetworkCapabilities(it) }
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }.getOrDefault(false)

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btAdapter = btManager?.adapter
        val btSupported = btAdapter != null
        val btOn = runCatching { btAdapter?.isEnabled == true }.getOrDefault(false)

        val airplaneOn = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val dndGranted = nm.isNotificationPolicyAccessGranted
        val dndOn = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL

        val autoRotate = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) != 0
        }.getOrDefault(false)

        val brightnessInt = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        }.getOrDefault(128)

        val writeGranted = Settings.System.canWrite(context)
        val notifGranted = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

        val isHome = runCatching {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            resolved?.activityInfo?.packageName == context.packageName
        }.getOrDefault(false)

        val hasFlash = findTorchCameraId(context) != null

        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return SystemControlSnapshot(
            wifiConnected = wifi,
            bluetoothEnabled = btOn,
            bluetoothSupported = btSupported,
            airplaneModeOn = airplaneOn,
            dndOn = dndOn,
            dndPermissionGranted = dndGranted,
            autoRotateOn = autoRotate,
            writeSettingsGranted = writeGranted,
            notificationListenerGranted = notifGranted,
            isDefaultHome = isHome,
            hasFlashlight = hasFlash,
            systemBrightness = (brightnessInt / 255f).coerceIn(0.05f, 1f),
            mediaVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC),
            mediaMax = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1),
            notifVolume = am.getStreamVolume(AudioManager.STREAM_NOTIFICATION),
            notifMax = am.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION).coerceAtLeast(1),
            alarmVolume = am.getStreamVolume(AudioManager.STREAM_ALARM),
            alarmMax = am.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1),
            ringVolume = am.getStreamVolume(AudioManager.STREAM_RING),
            ringMax = am.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
        )
    }

    private fun findTorchCameraId(context: Context): String? = runCatching {
        val cam = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cam.cameraIdList.firstOrNull { id ->
            val chars = cam.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        }
    }.getOrNull()

    fun setTorch(context: Context, enable: Boolean): Boolean {
        val id = findTorchCameraId(context) ?: return false
        return runCatching {
            val cam = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            cam.setTorchMode(id, enable)
            true
        }.getOrDefault(false)
    }

    fun setStreamVolume(context: Context, stream: Int, value: Int) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(stream)
            am.setStreamVolume(stream, value.coerceIn(0, max), 0)
        }
    }

    fun setSystemBrightness(context: Context, fraction: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                (fraction.coerceIn(0.02f, 1f) * 255).toInt()
            )
            true
        }.getOrDefault(false)
    }

    fun toggleAutoRotate(context: Context): Boolean {
        if (!Settings.System.canWrite(context)) {
            openSettingsAction(context, Settings.ACTION_DISPLAY_SETTINGS)
            return false
        }
        return runCatching {
            val cur = Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
            Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (cur == 0) 1 else 0)
            true
        }.getOrDefault(false)
    }

    fun toggleDnd(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!nm.isNotificationPolicyAccessGranted) {
            openSettingsAction(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            return false
        }
        return runCatching {
            val next = if (nm.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL)
                NotificationManager.INTERRUPTION_FILTER_PRIORITY
            else NotificationManager.INTERRUPTION_FILTER_ALL
            nm.setInterruptionFilter(next)
            true
        }.getOrDefault(false)
    }

    fun dispatchMediaKey(context: Context, keyCode: Int) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val now = SystemClock.uptimeMillis()
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    fun openWifiPanel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            safeStart(context, Intent(Settings.Panel.ACTION_WIFI))
        } else {
            openSettingsAction(context, Settings.ACTION_WIFI_SETTINGS)
        }
    }

    fun openBluetoothSettings(context: Context) = openSettingsAction(context, Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openAirplaneSettings(context: Context) = openSettingsAction(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    fun openSystemSettings(context: Context) = openSettingsAction(context, Settings.ACTION_SETTINGS)
    fun openNotificationListenerSettings(context: Context) = openSettingsAction(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)

    fun openWriteSettingsPermission(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStart(context, intent)
    }

    fun openHomeRoleChooser(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                openSettingsAction(context, Settings.ACTION_HOME_SETTINGS)
                return
            }
        }
        openSettingsAction(context, Settings.ACTION_HOME_SETTINGS)
    }

    fun openSettingsAction(context: Context, action: String) {
        safeStart(context, Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun safeStart(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    suspend fun fetchLiveWeather(cityQuery: String): Result<WeatherResult> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(cityQuery.trim(), "UTF-8")
            val geoReq = Request.Builder()
                .url("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&format=json")
                .build()
            val geoBody = httpClient.newCall(geoReq).execute().use { resp ->
                if (!resp.isSuccessful) error("Geocoding failed (${resp.code})")
                resp.body?.string() ?: error("Empty response")
            }
            val first = JSONObject(geoBody).optJSONArray("results")?.optJSONObject(0)
                ?: error("City not found")
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val cityName = first.optString("name", cityQuery.trim())

            val wxReq = Request.Builder()
                .url("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m")
                .build()
            val wxBody = httpClient.newCall(wxReq).execute().use { resp ->
                if (!resp.isSuccessful) error("Weather request failed (${resp.code})")
                resp.body?.string() ?: error("Empty weather data")
            }
            val current = JSONObject(wxBody).getJSONObject("current")
            val temp = current.getDouble("temperature_2m").toInt()
            val humidity = current.getInt("relative_humidity_2m")
            val wind = current.getDouble("wind_speed_10m").toInt()
            val code = current.getInt("weather_code")
            WeatherResult(
                city = cityName,
                tempLabel = "$temp°",
                condition = wmoCodeLabel(code),
                humidity = "$humidity%",
                wind = "$wind km/h"
            )
        }
    }

    private fun wmoCodeLabel(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Light Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Ambient"
    }
}
