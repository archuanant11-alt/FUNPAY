package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FunPayLogoMark
import com.example.ui.components.SimulationChip
import com.example.ui.theme.AlmostBlack
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isReady: Boolean,
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.55f) }
    val alpha = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_alpha"
    )
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(550))
    }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.62f, stiffness = 220f))
    }
    LaunchedEffect(isReady) {
        if (isReady) {
            delay(2000L)
            onFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AlmostBlack, Color(0xFF14062B), AlmostBlack)
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Expanding neon purple halo rings
        Canvas(modifier = Modifier.size(260.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricPurple.copy(alpha = 0.35f * glowPulse), Color.Transparent),
                    radius = size.minDimension * 0.6f
                )
            )
            drawCircle(
                color = NeonViolet.copy(alpha = ringAlpha),
                radius = (size.minDimension / 2.2f) * ringScale,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = DeepPurple.copy(alpha = 0.5f),
                radius = size.minDimension / 2.6f,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FunPayLogoMark(
                size = 128.dp,
                glowIntensity = glowPulse,
                modifier = Modifier.scale(scale.value)
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "FUNPAY",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                ),
                color = PureWhite
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Pay  •  Send  •  Enjoy",
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 1.2.sp
                ),
                color = NeonViolet
            )

            Spacer(modifier = Modifier.height(22.dp))

            SimulationChip(
                label = "DEMO APP — NO REAL MONEY",
                tint = CrownGold,
                bgColor = DemoAmberBg
            )

            Spacer(modifier = Modifier.height(40.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = NeonViolet,
                trackColor = DeepPurple.copy(alpha = 0.5f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "100% Free • Offline Demo Vault",
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.6f)
            )
        }
    }
}
