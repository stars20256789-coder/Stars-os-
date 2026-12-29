package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatteryTelemetry
import com.example.data.ChargingTheme
import com.example.data.StarsSettings
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalStarsPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChargingScreen(
    settings: StarsSettings,
    battery: BatteryTelemetry,
    onSelectTheme: (ChargingTheme) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val palette = LocalStarsPalette.current
    val inf = rememberInfiniteTransition(label = "charge_fx")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(3400, easing = LinearEasing)), label = "spin")
    val wave by inf.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "wave")
    val pulse by inf.animateFloat(0.75f, 1.05f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "pulse")

    val accentA = when (settings.chargingTheme) {
        ChargingTheme.PLASMA_RING -> Color(0xFF00E5FF)
        ChargingTheme.LIQUID_CORE -> Color(0xFF10B981)
        ChargingTheme.ELECTRIC_SURGE -> Color(0xFFFFC107)
        ChargingTheme.MINIMAL_HALO -> palette.primary
    }
    val accentB = when (settings.chargingTheme) {
        ChargingTheme.PLASMA_RING -> Color(0xFF8B5CF6)
        ChargingTheme.LIQUID_CORE -> Color(0xFF06B6D4)
        ChargingTheme.ELECTRIC_SURGE -> Color(0xFF00F5D4)
        ChargingTheme.MINIMAL_HALO -> palette.secondary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF040711), Color(0xFF080E20), Color(0xFF03050B)))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close charging screen", tint = Color.White)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                Icon(
                    imageVector = if (battery.isFull) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = if (battery.isFull) Color(0xFF22C55E) else accentA,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = if (battery.isFull && settings.chargingFullAlertEnabled) "FULLY CHARGED"
                    else if (battery.isCharging) "CHARGING • ${battery.pluggedSource.uppercase()}"
                    else "CHARGING ANIMATION PREVIEW",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp),
                    color = if (battery.isFull) Color(0xFF22C55E) else accentA
                )
            }

            Spacer(Modifier.weight(1f))

            // Main Glowing Ring / Liquid / Particle Energy Core
            Box(
                modifier = Modifier.size(270.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.41f

                    // Glow aura
                    if (settings.chargingGlowRingEnabled) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accentA.copy(alpha = 0.28f * pulse), accentB.copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = r * 1.45f
                            ),
                            radius = r * 1.45f,
                            center = Offset(cx, cy)
                        )
                    }

                    // Liquid fill wave
                    if (settings.chargingLiquidEnabled) {
                        val fillRatio = (battery.percent / 100f).coerceIn(0.08f, 1f)
                        val fillTop = cy + r - (2f * r * fillRatio)
                        val clipPath = Path().apply {
                            addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.86f, cy - r * 0.86f, cx + r * 0.86f, cy + r * 0.86f))
                        }
                        drawContext.canvas.save()
                        drawContext.canvas.clipPath(clipPath)
                        val wavePath = Path().apply {
                            moveTo(cx - r, cy + r)
                            for (i in 0..24) {
                                val fx = i / 24f
                                val x = cx - r + fx * 2f * r
                                val y = fillTop + sin(fx * 6f + wave) * 14f
                                lineTo(x, y)
                            }
                            lineTo(cx + r, cy + r)
                            close()
                        }
                        drawPath(
                            wavePath,
                            brush = Brush.verticalGradient(listOf(accentA.copy(alpha = 0.42f), accentB.copy(alpha = 0.22f)))
                        )
                        drawContext.canvas.restore()
                    }

                    // Track ring
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 20f)
                    )

                    // Charge progress arc
                    val sweepPct = (battery.percent / 100f) * 360f
                    drawArc(
                        brush = Brush.sweepGradient(listOf(accentA, accentB, accentA), center = Offset(cx, cy)),
                        startAngle = -90f,
                        sweepAngle = sweepPct.coerceAtLeast(8f),
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = 20f, cap = StrokeCap.Round)
                    )

                    // Electric energy surge arc
                    if (settings.chargingElectricEnabled) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.72f),
                            startAngle = spin,
                            sweepAngle = 55f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 1.1f, cy - r * 1.1f),
                            size = Size(r * 2.2f, r * 2.2f),
                            style = Stroke(width = 5f, cap = StrokeCap.Round)
                        )
                    }

                    // Orbiting charging particles
                    if (settings.chargingParticlesEnabled) {
                        for (i in 0 until 12) {
                            val a = wave + i * (2f * PI.toFloat() / 12f)
                            val pr = r * (1.12f + 0.16f * sin(wave * 1.5f + i))
                            val px = cx + cos(a) * pr
                            val py = cy + sin(a) * pr
                            drawCircle(
                                color = (if (i % 2 == 0) accentA else accentB).copy(alpha = 0.85f),
                                radius = if (i % 3 == 0) 6f else 3.5f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${battery.percent}%",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${battery.voltageMv} mV • ${battery.temperatureC}°C",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Theme selector pills
            GlassCard(
                cornerRadius = 24.dp,
                backgroundColor = Color(0xCC11192E),
                borderColor = Color.White.copy(alpha = 0.16f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Charging Theme", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChargingTheme.entries.forEach { t ->
                        val sel = settings.chargingTheme == t
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) accentA else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (sel) accentA else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                .clickable { onSelectTheme(t) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t.label.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) Color(0xFF06101D) else Color.White
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
