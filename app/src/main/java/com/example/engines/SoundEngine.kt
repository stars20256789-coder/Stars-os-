package com.example.engines

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.StarsSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class StarsSound(val label: String, val desc: String) {
    APP_OPEN("App Open", "Crisp rising glass chime"),
    APP_CLOSE("App Close", "Soft descending echo"),
    TOUCH("Touch Feedback", "Subtle micro-tick"),
    TOGGLE("Toggle Switch", "Dual harmonic snap"),
    CHARGING("Charging Connect", "Ascending energy chord"),
    NOTIFICATION("Notification", "Crystalline bell chime"),
    BOOT("Startup Boot", "Deep cosmic swell & chime")
}

/**
 * Original synthesized STARS OS audio engine.
 * Generates clean harmonic tones in memory with zero copyrighted files.
 */
class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 24000
    private val cache = HashMap<StarsSound, ShortArray>()

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun play(sound: StarsSound, settings: StarsSettings, forcePreview: Boolean = false) {
        if (!forcePreview) {
            if (!settings.soundMasterEnabled) return
            val enabled = when (sound) {
                StarsSound.APP_OPEN -> settings.soundAppOpen
                StarsSound.APP_CLOSE -> settings.soundAppClose
                StarsSound.TOUCH -> settings.soundTouch
                StarsSound.TOGGLE -> settings.soundToggle
                StarsSound.CHARGING -> settings.soundCharging
                StarsSound.NOTIFICATION -> settings.soundNotification
                StarsSound.BOOT -> settings.soundBoot
            }
            if (!enabled) return
        }

        val volume = settings.soundVolume.coerceIn(0.05f, 1f)
        scope.launch {
            runCatching {
                val pcm = synchronized(cache) {
                    cache.getOrPut(sound) { synthesize(sound) }
                }
                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(volume)
                track.play()
                val durationMs = (pcm.size * 1000L / sampleRate) + 120L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    fun haptic(settings: StarsSettings, strong: Boolean = false) {
        if (!settings.hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = if (strong) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_TICK
                v.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(if (strong) 22L else 10L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(if (strong) 20L else 10L)
            }
        }
    }

    private fun synthesize(sound: StarsSound): ShortArray {
        val durationSec = when (sound) {
            StarsSound.TOUCH -> 0.045
            StarsSound.TOGGLE -> 0.11
            StarsSound.APP_OPEN -> 0.24
            StarsSound.APP_CLOSE -> 0.22
            StarsSound.NOTIFICATION -> 0.42
            StarsSound.CHARGING -> 0.65
            StarsSound.BOOT -> 1.15
        }
        val n = (durationSec * sampleRate).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val s = when (sound) {
                StarsSound.TOUCH -> {
                    val env = exp(-t * 95.0)
                    0.35 * sin(2 * PI * 980.0 * t) * env
                }
                StarsSound.TOGGLE -> {
                    val f = if (t < 0.045) 540.0 else 810.0
                    val env = exp(-t * 36.0)
                    0.40 * (sin(2 * PI * f * t) + 0.3 * sin(2 * PI * f * 2 * t)) * env
                }
                StarsSound.APP_OPEN -> {
                    val freq = 380.0 + (t / durationSec) * 440.0
                    val env = (1.0 - exp(-t * 60.0)) * exp(-t * 14.0)
                    0.42 * (sin(2 * PI * freq * t) + 0.25 * sin(2 * PI * (freq * 1.5) * t)) * env
                }
                StarsSound.APP_CLOSE -> {
                    val freq = 700.0 - (t / durationSec) * 320.0
                    val env = exp(-t * 16.0)
                    0.38 * sin(2 * PI * freq * t) * env
                }
                StarsSound.NOTIFICATION -> {
                    val n1 = sin(2 * PI * 880.0 * t) * exp(-t * 9.0)
                    val t2 = (t - 0.11).coerceAtLeast(0.0)
                    val n2 = if (t > 0.11) sin(2 * PI * 1318.5 * t2) * exp(-t2 * 8.0) else 0.0
                    0.38 * (n1 + 0.85 * n2)
                }
                StarsSound.CHARGING -> {
                    val c1 = sin(2 * PI * 329.6 * t) * exp(-t * 4.5)
                    val t2 = (t - 0.12).coerceAtLeast(0.0)
                    val c2 = if (t > 0.12) sin(2 * PI * 493.9 * t2) * exp(-t2 * 4.0) else 0.0
                    val t3 = (t - 0.24).coerceAtLeast(0.0)
                    val c3 = if (t > 0.24) sin(2 * PI * 659.3 * t3) * exp(-t3 * 3.8) else 0.0
                    0.35 * (c1 + c2 + c3)
                }
                StarsSound.BOOT -> {
                    val swell = (1.0 - exp(-t * 4.0)) * exp(-t * 2.1)
                    val pad = 0.28 * sin(2 * PI * 130.8 * t) + 0.20 * sin(2 * PI * 196.0 * t)
                    val tc = (t - 0.28).coerceAtLeast(0.0)
                    val chime = if (t > 0.28) {
                        (0.32 * sin(2 * PI * 523.25 * tc) + 0.22 * sin(2 * PI * 783.99 * tc)) * exp(-tc * 4.2)
                    } else 0.0
                    (pad * swell + chime).coerceIn(-0.95, 0.95)
                }
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
