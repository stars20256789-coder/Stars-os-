package com.example.engines

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.sqrt

@Immutable
data class MotionState(
    val tiltX: Float = 0f, // -1..1 smoothed
    val tiltY: Float = 0f, // -1..1 smoothed
    val accelMagnitude: Float = 9.8f,
    val isNearProximity: Boolean = false,
    val hasAccelerometer: Boolean = false,
    val hasProximity: Boolean = false,
    val displayRotation: Int = Surface.ROTATION_0,
    val lastShakeTimestamp: Long = 0L
)

sealed interface MotionEvent {
    data object Shake : MotionEvent
    data object Pickup : MotionEvent
    data class RotationChanged(val rotation: Int) : MotionEvent
}

/**
 * Battery-conscious sensor engine tailored for Realme C21 (RMX3201).
 * Uses SENSOR_DELAY_UI while active in foreground and unregisters cleanly on pause.
 */
class MotionGestureEngine(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val displayManager = context.getSystemService(DisplayManager::class.java)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val proximity: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    private val _state = MutableStateFlow(
        MotionState(
            hasAccelerometer = accelerometer != null,
            hasProximity = proximity != null,
            displayRotation = readRotation()
        )
    )
    val state: StateFlow<MotionState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<MotionEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<MotionEvent> = _events.asSharedFlow()

    private var lastShakeMs = 0L
    private var lastPickupMs = 0L
    private var prevZ = 9.8f
    private var smoothedX = 0f
    private var smoothedY = 0f
    private var lastRotation = readRotation()
    private var registered = false

    // Configurable thresholds updated live from StarsSettings
    @Volatile var shakeEnabled: Boolean = true
    @Volatile var shakeSensitivity: Float = 0.55f
    @Volatile var tiltEnabled: Boolean = true
    @Volatile var tiltSensitivity: Float = 0.65f
    @Volatile var pickupEnabled: Boolean = false
    @Volatile var proximityEnabled: Boolean = false
    @Volatile var rotationEnabled: Boolean = true
    @Volatile var lowPowerMode: Boolean = false

    fun start() {
        if (registered) return
        if (lowPowerMode && !shakeEnabled && !pickupEnabled) return
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        proximity?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        registered = true
    }

    fun stop() {
        if (!registered) return
        sensorManager.unregisterListener(this)
        registered = false
    }

    fun updateRotationSnapshot() {
        val rot = readRotation()
        if (rot != lastRotation) {
            lastRotation = rot
            _state.value = _state.value.copy(displayRotation = rot)
            if (rotationEnabled) {
                _events.tryEmit(MotionEvent.RotationChanged(rot))
            }
        }
    }

    private fun readRotation(): Int {
        return displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> handleAccel(event.values[0], event.values[1], event.values[2])
            Sensor.TYPE_PROXIMITY -> handleProximity(event.values[0], event.sensor.maximumRange)
        }
    }

    private fun handleAccel(x: Float, y: Float, z: Float) {
        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val mag = sqrt(x * x + y * y + z * z)
        val now = System.currentTimeMillis()

        // Smooth tilt parallax
        if (tiltEnabled && !lowPowerMode) {
            val alpha = 0.14f
            smoothedX = smoothedX * (1f - alpha) + (gX * tiltSensitivity).coerceIn(-1f, 1f) * alpha
            smoothedY = smoothedY * (1f - alpha) + ((gY - 0.35f) * tiltSensitivity).coerceIn(-1f, 1f) * alpha
        } else {
            smoothedX *= 0.85f
            smoothedY *= 0.85f
        }

        // Shake detection (sensitivity 0..1 maps to threshold 2.5g..1.45g)
        val gForce = mag / SensorManager.GRAVITY_EARTH
        val threshold = 2.55f - (shakeSensitivity.coerceIn(0f, 1f) * 1.1f)
        if (shakeEnabled && gForce > threshold && now - lastShakeMs > 1100L) {
            lastShakeMs = now
            _events.tryEmit(MotionEvent.Shake)
        }

        // Pick-up detection (device transitions from flat to angled upward)
        if (pickupEnabled && prevZ > 8.6f && z < 6.8f && abs(y) > 4.2f && now - lastPickupMs > 3000L) {
            lastPickupMs = now
            _events.tryEmit(MotionEvent.Pickup)
        }
        prevZ = z

        _state.value = _state.value.copy(
            tiltX = smoothedX,
            tiltY = smoothedY,
            accelMagnitude = mag,
            lastShakeTimestamp = lastShakeMs
        )
    }

    private fun handleProximity(distance: Float, maxRange: Float) {
        if (!proximityEnabled) {
            if (_state.value.isNearProximity) {
                _state.value = _state.value.copy(isNearProximity = false)
            }
            return
        }
        val near = distance < maxRange && distance < 3.0f
        if (near != _state.value.isNearProximity) {
            _state.value = _state.value.copy(isNearProximity = near)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
