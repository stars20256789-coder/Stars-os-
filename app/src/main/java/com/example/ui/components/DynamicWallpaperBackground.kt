package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GradientDirection
import com.example.data.StarsSettings
import com.example.data.WallpaperMode
import com.example.ui.theme.LocalStarsPalette
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarParticle(
    val x: Float,
    val y: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float
)

/**
 * High-efficiency dynamic wallpaper renderer optimized for budget GPUs (Realme C21 Helio G35).
 * Supports 10 modes: procedural shaders, bundled flagship artwork, and zero-permission custom photos.
 */
@Composable
fun DynamicWallpaperBackground(
    settings: StarsSettings,
    batteryPercent: Int,
    tiltX: Float = 0f,
    tiltY: Float = 0f,
    pulseBoost: Float = 0f,
    modifier: Modifier = Modifier
) {
    val palette = LocalStarsPalette.current
    val lowPowerThrottle = settings.lowPowerMode || (settings.wallpaperBatteryAware && batteryPercent <= 20)
    val shouldAnimate = !lowPowerThrottle && settings.wallpaperGradientMotionEnabled

    val basePrimary = if (settings.wallpaperTimeBasedTheme) timePrimaryColor() else Color(settings.wallpaperPrimaryHex)
    val baseSecondary = if (settings.wallpaperTimeBasedTheme) timeSecondaryColor() else Color(settings.wallpaperSecondaryHex)
    val baseBg = if (palette.isDark) Color(settings.wallpaperBgHex) else palette.background

    val transition = rememberInfiniteTransition(label = "stars_wp")
    val durationMs = ((11000f / (settings.wallpaperSpeed.coerceIn(0.15f, 2f) * settings.globalAnimationSpeed.coerceIn(0.4f, 2f)))).toInt().coerceIn(3000, 26000)
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing)),
        label = "phase"
    )
    val t = if (shouldAnimate) phase else 0.9f
    val px = if (settings.wallpaperParallaxEnabled && !lowPowerThrottle) tiltX * 42f else 0f
    val py = if (settings.wallpaperParallaxEnabled && !lowPowerThrottle) tiltY * 32f else 0f
    val glow = (settings.wallpaperGlowIntensity + pulseBoost * 0.45f).coerceIn(0.1f, 1.3f)

    val particles = remember {
        val rng = Random(2026)
        List(46) {
            StarParticle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speed = 0.08f + rng.nextFloat() * 0.35f,
                radius = 1.4f + rng.nextFloat() * 3.8f,
                alpha = 0.2f + rng.nextFloat() * 0.65f,
                phase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    Box(modifier = modifier.fillMaxSize().background(baseBg)) {
        // Optional photographic backdrop layers
        when (settings.wallpaperMode) {
            WallpaperMode.NEBULA_ART -> {
                val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_wallpaper_nebula) else null
                AsyncImage(
                    model = R.drawable.img_wallpaper_nebula,
                    contentDescription = "Nebula wallpaper backdrop",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperMode.SILK_ART -> {
                val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_wallpaper_silk) else null
                AsyncImage(
                    model = R.drawable.img_wallpaper_silk,
                    contentDescription = "Silk wallpaper backdrop",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperMode.CUSTOM_PHOTO -> {
                if (settings.wallpaperCustomPhotoUri.isNotBlank()) {
                    AsyncImage(
                        model = Uri.parse(settings.wallpaperCustomPhotoUri),
                        contentDescription = "Custom photo wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            else -> Unit
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val photoBackdrop = settings.wallpaperMode == WallpaperMode.NEBULA_ART ||
                settings.wallpaperMode == WallpaperMode.SILK_ART ||
                (settings.wallpaperMode == WallpaperMode.CUSTOM_PHOTO && settings.wallpaperCustomPhotoUri.isNotBlank())

            if (!photoBackdrop) {
                // Base directional gradient
                val gradBrush = when (settings.wallpaperDirection) {
                    GradientDirection.VERTICAL -> Brush.verticalGradient(
                        listOf(baseBg, basePrimary.copy(alpha = 0.22f * glow), baseSecondary.copy(alpha = 0.16f * glow), baseBg)
                    )
                    GradientDirection.HORIZONTAL -> Brush.horizontalGradient(
                        listOf(baseBg, basePrimary.copy(alpha = 0.25f * glow), baseSecondary.copy(alpha = 0.22f * glow), baseBg)
                    )
                    GradientDirection.DIAGONAL -> Brush.linearGradient(
                        colors = listOf(baseBg, basePrimary.copy(alpha = 0.24f * glow), baseSecondary.copy(alpha = 0.20f * glow), baseBg),
                        start = Offset(px, py),
                        end = Offset(w - px, h - py)
                    )
                    GradientDirection.RADIAL -> Brush.radialGradient(
                        colors = listOf(basePrimary.copy(alpha = 0.34f * glow), baseSecondary.copy(alpha = 0.18f * glow), baseBg),
                        center = Offset(w * 0.5f + px, h * 0.42f + py),
                        radius = maxOf(w, h) * 0.85f
                    )
                }
                drawRect(brush = gradBrush)

                if (settings.wallpaperLightEffectsEnabled) {
                    when (settings.wallpaperMode) {
                        WallpaperMode.AURORA, WallpaperMode.GRADIENT, WallpaperMode.CUSTOM_PHOTO -> {
                            drawOrb(Offset(w * (0.28f + 0.18f * sin(t)) + px, h * (0.26f + 0.08f * cos(t)) + py), w * 0.72f, basePrimary, 0.40f * glow)
                            drawOrb(Offset(w * (0.76f + 0.16f * cos(t * 0.9f)) - px, h * (0.62f + 0.12f * sin(t)) - py), w * 0.78f, baseSecondary, 0.34f * glow)
                            drawOrb(Offset(w * 0.52f + px * 0.6f, h * (0.85f + 0.06f * sin(t * 1.2f))), w * 0.55f, basePrimary.copy(alpha = 0.8f), 0.22f * glow)
                        }
                        WallpaperMode.WAVES -> {
                            for (i in 0..3) {
                                val waveY = h * (0.36f + i * 0.14f) + py * (i + 1) * 0.2f
                                val path = Path().apply {
                                    moveTo(0f, h)
                                    val steps = 20
                                    for (s in 0..steps) {
                                        val frac = s.toFloat() / steps
                                        val y = waveY + sin(frac * 5.2f + t + i * 1.3f) * (36f + i * 12f) + px * 0.3f * frac
                                        lineTo(w * frac, y)
                                    }
                                    lineTo(w, h)
                                    close()
                                }
                                val c = if (i % 2 == 0) basePrimary else baseSecondary
                                drawPath(path, c.copy(alpha = (0.14f + i * 0.04f) * glow.coerceAtMost(1f)))
                            }
                        }
                        WallpaperMode.LIQUID -> {
                            for (i in 0..4) {
                                val cx = w * (0.5f + 0.35f * sin(t * (0.6f + i * 0.15f) + i * 1.7f)) + px
                                val cy = h * (0.25f + i * 0.16f + 0.08f * cos(t + i)) + py
                                val r = w * (0.28f + 0.08f * sin(t + i * 2f))
                                drawOrb(Offset(cx, cy), r * 1.6f, if (i % 2 == 0) basePrimary else baseSecondary, 0.36f * glow)
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f * glow.coerceAtMost(1f)),
                                    radius = r * 0.65f,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.5f)
                                )
                            }
                        }
                        WallpaperMode.NEON -> {
                            drawOrb(Offset(w * 0.15f + px, h * 0.3f + py), w * 0.6f, basePrimary, 0.45f * glow)
                            drawOrb(Offset(w * 0.85f - px, h * 0.7f - py), w * 0.65f, baseSecondary, 0.42f * glow)
                            val yLine = h * (0.25f + 0.5f * ((sin(t) + 1f) / 2f))
                            drawLine(
                                brush = Brush.horizontalGradient(listOf(Color.Transparent, basePrimary, baseSecondary, Color.Transparent)),
                                start = Offset(0f, yLine),
                                end = Offset(w, yLine),
                                strokeWidth = 5f,
                                alpha = 0.55f * glow.coerceAtMost(1f)
                            )
                        }
                        WallpaperMode.GEOMETRIC -> {
                            drawOrb(Offset(w * 0.5f + px, h * 0.35f + py), w * 0.8f, basePrimary, 0.25f * glow)
                            val gridStep = (w / 7f).coerceAtLeast(64f)
                            val offsetShift = (t / (2 * PI).toFloat()) * gridStep
                            val lineColor = basePrimary.copy(alpha = 0.16f * glow.coerceAtMost(1f))
                            var x = -gridStep + (px % gridStep)
                            while (x < w + gridStep) {
                                drawLine(lineColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.4f)
                                x += gridStep
                            }
                            var y = -gridStep + offsetShift
                            while (y < h + gridStep) {
                                drawLine(baseSecondary.copy(alpha = 0.14f * glow.coerceAtMost(1f)), Offset(0f, y), Offset(w, y), strokeWidth = 1.4f)
                                y += gridStep
                            }
                        }
                        WallpaperMode.ABSTRACT -> {
                            val r1 = w * 0.42f
                            drawCircle(
                                brush = Brush.linearGradient(listOf(basePrimary.copy(alpha = 0.32f * glow), Color.Transparent)),
                                radius = r1,
                                center = Offset(w * 0.2f + px, h * 0.28f + 30f * sin(t) + py)
                            )
                            drawCircle(
                                brush = Brush.linearGradient(listOf(baseSecondary.copy(alpha = 0.34f * glow), Color.Transparent)),
                                radius = w * 0.52f,
                                center = Offset(w * 0.84f - px, h * 0.72f + 40f * cos(t) - py)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.12f * glow.coerceAtMost(1f)),
                                radius = w * 0.34f,
                                center = Offset(w * 0.55f + px * 0.5f, h * 0.48f + py * 0.5f),
                                style = Stroke(width = 3f)
                            )
                        }
                        WallpaperMode.NEBULA_ART, WallpaperMode.SILK_ART -> Unit
                    }
                }
            } else {
                // Scrim + subtle tint over photographic/bundled wallpaper
                val scrimAlpha = (0.28f + settings.wallpaperBlurIntensity * 0.42f).coerceIn(0.18f, 0.72f)
                drawRect(color = baseBg.copy(alpha = scrimAlpha))
                if (settings.wallpaperLightEffectsEnabled && pulseBoost > 0.01f) {
                    drawOrb(Offset(w * 0.5f + px, h * 0.4f + py), w * 0.9f, basePrimary, pulseBoost * 0.4f)
                }
            }

            // Floating dynamic particles (respects both wallpaper & global toggles + battery saver)
            if (settings.wallpaperParticlesEnabled && settings.floatingParticlesEnabled && !lowPowerThrottle) {
                val count = (particles.size * settings.wallpaperParticleDensity.coerceIn(0f, 1f)).toInt()
                for (i in 0 until count) {
                    val p = particles[i]
                    val drift = (t * p.speed + p.phase)
                    val cx = ((p.x + 0.04f * sin(drift)) * w + px * (0.2f + p.speed)).mod(w)
                    val cy = ((p.y - (t / (2 * PI).toFloat()) * p.speed) * h + py * (0.2f + p.speed)).mod(h)
                    val color = if (i % 3 == 0) baseSecondary else if (i % 5 == 0) Color.White else basePrimary
                    drawCircle(
                        color = color.copy(alpha = (p.alpha * glow).coerceIn(0.08f, 0.85f)),
                        radius = p.radius * (1f + pulseBoost * 0.5f),
                        center = Offset(cx, cy)
                    )
                }
            }

            // Soft vignette for crisp foreground legibility
            if (palette.isDark) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        0.5f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.42f)
                    )
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOrb(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha.coerceIn(0f, 0.85f)), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun timePrimaryColor(): Color {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..10 -> Color(0xFFFFB74D) // Dawn gold
        in 11..16 -> Color(0xFF00D4FF) // Day sky cyan
        in 17..20 -> Color(0xFFFF6E6E) // Dusk coral
        else -> Color(0xFF6366F1) // Night indigo
    }
}

private fun timeSecondaryColor(): Color {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..10 -> Color(0xFF38BDF8)
        in 11..16 -> Color(0xFF3B82F6)
        in 17..20 -> Color(0xFF9333EA)
        else -> Color(0xFF00E5FF)
    }
}

private fun Float.mod(m: Float): Float {
    val r = this % m
    return if (r < 0f) r + m else r
}
