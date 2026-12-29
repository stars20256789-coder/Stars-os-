package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalStarsPalette
import kotlinx.coroutines.delay

/**
 * Original in-app STARS OS startup reveal.
 * Note: System-level boot animation requires a separate Custom ROM build.
 */
@Composable
fun BootSplashScreen(
    onFinished: () -> Unit,
    onStartSound: () -> Unit
) {
    val palette = LocalStarsPalette.current
    val logoScale = remember { Animatable(0.62f) }
    val alphaAnim = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        onStartSound()
        alphaAnim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
        progress.animateTo(1f, tween(980, easing = FastOutSlowInEasing))
        delay(180)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF101936), Color(0xFF070A14), Color(0xFF04060D)),
                    radius = 1200f
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(alphaAnim.value)
        ) {
            StarsLogo(
                size = 128.dp,
                animated = true,
                primaryColor = palette.primary,
                secondaryColor = palette.secondary,
                modifier = Modifier.scale(logoScale.value)
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = "STARS OS",
                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 6.sp),
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "EDITION FOR RMX3201  •  v1.0",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = palette.primary.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(36.dp))
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50)),
                color = palette.primary,
                trackColor = Color.White.copy(alpha = 0.14f)
            )
        }

        Text(
            text = "Tap to skip • In-app startup experience",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}
