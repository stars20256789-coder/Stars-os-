package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.data.EdgePattern
import com.example.data.EdgeStyle
import com.example.data.StarsSettings
import com.example.ui.theme.LocalStarsPalette

/**
 * Animated RGB/gradient edge lighting border overlay.
 * Pass `flashStrength` > 0 for notification/shake pulses even when continuous mode is subtle.
 */
@Composable
fun EdgeLightingOverlay(
    settings: StarsSettings,
    flashStrength: Float = 0f,
    modifier: Modifier = Modifier
) {
    if (!settings.edgeLightingEnabled && flashStrength <= 0.02f) return
    val palette = LocalStarsPalette.current
    val transition = rememberInfiniteTransition(label = "edge_light")
    val duration = (4200f / (settings.edgeSpeed.coerceIn(0.2f, 2f) * settings.globalAnimationSpeed.coerceIn(0.5f, 2f))).toInt().coerceIn(1400, 10000)

    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(duration, easing = LinearEasing)),
        label = "edge_angle"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.42f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(duration / 2), RepeatMode.Reverse),
        label = "edge_breathe"
    )

    val colors = when (settings.edgeStyle) {
        EdgeStyle.RGB -> listOf(
            Color(0xFFFF3B6B), Color(0xFFFFC107), Color(0xFF00E676),
            Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFF3B6B)
        )
        EdgeStyle.RAINBOW -> listOf(
            Color(0xFFFF0055), Color(0xFFFF9100), Color(0xFFFFEA00),
            Color(0xFF00E676), Color(0xFF00B0FF), Color(0xFF651FFF), Color(0xFFFF0055)
        )
        EdgeStyle.NEON_BLUE -> listOf(
            Color(0xFF00E5FF), Color(0xFF2979FF), Color(0xFF00B0FF), Color.Transparent, Color(0xFF00E5FF)
        )
        EdgeStyle.PURPLE -> listOf(
            Color(0xFFC084FC), Color(0xFFEC4899), Color(0xFF6366F1), Color.Transparent, Color(0xFFC084FC)
        )
        EdgeStyle.GRADIENT -> listOf(
            palette.primary, palette.secondary, palette.tertiary, palette.primary
        )
    }

    val effectiveAlpha = when (settings.edgePattern) {
        EdgePattern.FLOW -> settings.edgeBrightness
        EdgePattern.PULSE -> settings.edgeBrightness * (0.35f + 0.65f * breathe * breathe)
        EdgePattern.BREATHE -> settings.edgeBrightness * breathe
        EdgePattern.DUAL_WAVE -> settings.edgeBrightness * (0.55f + 0.45f * breathe)
    }.let { (it + flashStrength * 0.55f).coerceIn(0f, 1f) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val strokePx = settings.edgeThicknessDp.dp.toPx() * (1f + flashStrength * 0.8f)
        val cornerPx = settings.edgeCornerDp.dp.toPx()
        val inset = strokePx / 2f
        val rectSize = Size(size.width - strokePx, size.height - strokePx)
        val cr = CornerRadius(cornerPx, cornerPx)

        val rotDeg = when (settings.edgePattern) {
            EdgePattern.FLOW -> angle
            EdgePattern.DUAL_WAVE -> angle * 1.4f
            EdgePattern.PULSE -> 0f
            EdgePattern.BREATHE -> angle * 0.25f
        }

        // Outer soft bloom
        rotate(degrees = rotDeg, pivot = center) {
            // Note: rotating the brush around canvas center via sweep gradient inside clip is subtle;
            // to keep border aligned with screen rectangle, compute rotated linear gradient stops!
        }

        val rad = Math.toRadians(rotDeg.toDouble())
        val dx = kotlin.math.cos(rad).toFloat() * size.width * 0.65f
        val dy = kotlin.math.sin(rad).toFloat() * size.height * 0.65f
        val brush = Brush.linearGradient(
            colors = colors,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy)
        )

        drawRoundRect(
            brush = brush,
            topLeft = Offset(inset, inset),
            size = rectSize,
            cornerRadius = cr,
            alpha = effectiveAlpha * 0.32f,
            style = Stroke(width = strokePx * 3.1f)
        )
        drawRoundRect(
            brush = brush,
            topLeft = Offset(inset, inset),
            size = rectSize,
            cornerRadius = cr,
            alpha = effectiveAlpha,
            style = Stroke(width = strokePx)
        )
    }
}
