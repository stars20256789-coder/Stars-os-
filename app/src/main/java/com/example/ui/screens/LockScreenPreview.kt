package com.example.ui.screens

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatteryTelemetry
import com.example.data.ClockStyle
import com.example.data.StarsSettings
import com.example.services.StarsNotificationItem
import com.example.ui.components.CapabilityBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalStarsPalette
import com.example.ui.theme.clockFontFamilyFor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenPreview(
    settings: StarsSettings,
    battery: BatteryTelemetry,
    notifications: List<StarsNotificationItem>,
    onUnlock: () -> Unit
) {
    BackHandler(onBack = onUnlock)
    val palette = LocalStarsPalette.current
    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    var authStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(10_000L)
        }
    }

    val hourStr = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(now) }
    val minStr = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(now) }
    val dateStr = remember(now) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now) }
    val fontFamily = clockFontFamilyFor(settings.lockClockFont)

    val inf = rememberInfiniteTransition(label = "fp_ring")
    val ringPulse by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "pulse"
    )
    val sweep by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing)),
        label = "sweep"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .pointerInput(Unit) {
                var dy = 0f
                detectVerticalDragGestures(
                    onDragStart = { dy = 0f },
                    onVerticalDrag = { _, dragAmount -> dy += dragAmount },
                    onDragEnd = { if (dy < -130f) onUnlock() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Honest In-App Lock Screen Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapabilityBadge("In-App Preview")
                IconButton(onClick = onUnlock) {
                    Icon(Icons.Rounded.Close, contentDescription = "Exit lock preview", tint = palette.onBackground)
                }
            }

            Spacer(Modifier.height(18.dp))

            // Clock layout variants
            when (settings.lockClockStyle) {
                ClockStyle.STACKED -> {
                    Text(
                        text = hourStr,
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = fontFamily, fontSize = 96.sp, lineHeight = 88.sp),
                        color = palette.onBackground
                    )
                    Text(
                        text = minStr,
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = fontFamily, fontSize = 96.sp, lineHeight = 88.sp),
                        color = palette.primary
                    )
                }
                ClockStyle.MINIMAL -> {
                    Text(
                        text = "$hourStr:$minStr",
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = fontFamily, fontSize = 72.sp),
                        color = palette.onBackground
                    )
                }
                ClockStyle.ORBIT -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(190.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = palette.primary.copy(alpha = 0.25f),
                                radius = size.minDimension * 0.46f,
                                style = Stroke(width = 4f)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(palette.primary, palette.secondary, palette.primary)),
                                startAngle = sweep,
                                sweepAngle = 140f,
                                useCenter = false,
                                style = Stroke(width = 8f)
                            )
                        }
                        Text(
                            text = "$hourStr:$minStr",
                            style = MaterialTheme.typography.displayMedium.copy(fontFamily = fontFamily, fontSize = 44.sp),
                            color = palette.onBackground
                        )
                    }
                }
                ClockStyle.TERMINAL -> {
                    Text(
                        text = "> $hourStr:$minStr",
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = clockFontFamilyFor("mono"), fontSize = 54.sp),
                        color = palette.primary
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(dateStr, style = MaterialTheme.typography.titleMedium, color = palette.onSurfaceMuted)

            if (settings.lockShowBattery) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassSurface)
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Battery",
                        tint = if (battery.isCharging) Color(0xFF22C55E) else palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${battery.percent}% • ${if (battery.isCharging) battery.pluggedSource else "On Battery"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onBackground
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Real Notifications Preview (only if Notification Access granted and items exist)
            if (settings.lockShowNotifications && notifications.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    notifications.take(2).forEach { n ->
                        GlassCard(cornerRadius = 18.dp) {
                            Text(n.appLabel, style = MaterialTheme.typography.labelSmall, color = palette.primary)
                            Text(n.title, style = MaterialTheme.typography.titleSmall, color = palette.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (n.text.isNotBlank()) {
                                Text(n.text, style = MaterialTheme.typography.bodySmall, color = palette.onSurfaceMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Decorative Fingerprint Halo + REAL BiometricPrompt trigger
            if (settings.lockShowFingerprintArt) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .clickable {
                                triggerRealBiometric(
                                    context = context,
                                    onSuccess = {
                                        authStatus = "Verified via Android BiometricPrompt"
                                        onUnlock()
                                    },
                                    onError = { msg -> authStatus = msg }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension * 0.45f
                            drawCircle(
                                brush = Brush.radialGradient(listOf(palette.primary.copy(alpha = 0.28f * ringPulse), Color.Transparent)),
                                radius = r * 1.15f,
                                center = Offset(size.width / 2f, size.height / 2f)
                            )
                            drawCircle(
                                color = palette.primary.copy(alpha = 0.5f * ringPulse),
                                radius = r,
                                style = Stroke(width = 3f)
                            )
                            drawArc(
                                color = palette.secondary,
                                startAngle = sweep,
                                sweepAngle = 95f,
                                useCenter = false,
                                style = Stroke(width = 5f)
                            )
                        }
                        Icon(
                            Icons.Rounded.Fingerprint,
                            contentDescription = "Authenticate with Android BiometricPrompt",
                            tint = palette.primary,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = authStatus ?: "Tap for real BiometricPrompt check",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSurfaceMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onUnlock)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Unlock", tint = palette.onBackground, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("Swipe up to return to STARS OS", style = MaterialTheme.typography.labelMedium, color = palette.onBackground)
            }
            Text(
                text = "Note: Preview only — Android security prevents third-party apps from replacing the secure system lock screen.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurfaceMuted.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

private fun triggerRealBiometric(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        onError("BiometricPrompt requires Android 9 (API 28) or higher.")
        return
    }
    runCatching {
        val prompt = BiometricPrompt.Builder(context)
            .setTitle("STARS OS Biometric Check")
            .setSubtitle("Uses real Android biometric authentication")
            .setNegativeButton("Cancel", context.mainExecutor) { _, _ ->
                onError("Biometric check cancelled")
            }
            .build()
        val signal = CancellationSignal()
        prompt.authenticate(signal, context.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                onError(errString?.toString() ?: "Biometric unavailable")
            }

            override fun onAuthenticationFailed() {
                onError("Fingerprint not recognized — try again")
            }
        })
    }.onFailure {
        onError("No biometric hardware/enrollment available on this device.")
    }
}
