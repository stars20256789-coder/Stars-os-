package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalStarsPalette

/**
 * Original geometric STARS OS emblem rendered procedurally with Canvas.
 */
@Composable
fun StarsLogo(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    animated: Boolean = true,
    primaryColor: Color = LocalStarsPalette.current.primary,
    secondaryColor: Color = LocalStarsPalette.current.secondary
) {
    val transition = rememberInfiniteTransition(label = "stars_logo")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing)),
        label = "orbit"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pulse"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val radius = minOf(w, h) * 0.44f
        val activeGlow = if (animated) glowPulse else 0.85f
        val angle = if (animated) orbitAngle else 28f

        // Soft nebula glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.36f * activeGlow), Color.Transparent),
                center = Offset(cx, cy),
                radius = radius * 1.25f
            ),
            radius = radius * 1.25f,
            center = Offset(cx, cy)
        )

        // Outer halo ring
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(primaryColor.copy(alpha = 0.9f), secondaryColor.copy(alpha = 0.65f), primaryColor.copy(alpha = 0.9f)),
                center = Offset(cx, cy)
            ),
            radius = radius * 0.86f,
            center = Offset(cx, cy),
            style = Stroke(width = radius * 0.065f)
        )

        // Rotating angled orbital ellipse
        rotate(degrees = angle * 0.35f - 28f, pivot = Offset(cx, cy)) {
            drawOval(
                brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
                topLeft = Offset(cx - radius * 0.98f, cy - radius * 0.34f),
                size = androidx.compose.ui.geometry.Size(radius * 1.96f, radius * 0.68f),
                style = Stroke(width = radius * 0.055f, cap = StrokeCap.Round),
                alpha = 0.85f
            )
            // Tiny orbiting star node
            drawCircle(
                color = Color.White,
                radius = radius * 0.075f,
                center = Offset(cx + radius * 0.98f, cy)
            )
        }

        // Core four-point star
        val outer = radius * 0.72f
        val inner = radius * 0.19f
        val starPath = Path().apply {
            moveTo(cx, cy - outer)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + outer, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + outer)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - outer, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, primaryColor, secondaryColor),
                start = Offset(cx - outer, cy - outer),
                end = Offset(cx + outer, cy + outer)
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.92f),
            radius = radius * 0.10f,
            center = Offset(cx, cy)
        )
    }
}
