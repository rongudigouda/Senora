package com.example.carecircle.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carecircle.ui.theme.CareBg
import com.example.carecircle.ui.theme.CareGreen
import com.example.carecircle.ui.theme.CareLavender
import com.example.carecircle.ui.theme.CareMuted
import com.example.carecircle.ui.theme.CarePurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val title = "CareCircle"
    val heartScale = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.6f) }
    val ringAlpha = remember { Animatable(0.6f) }
    val letterAlpha = remember { title.map { Animatable(0f) } }
    val letterShift = remember { title.map { Animatable(40f) } }
    val tagAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Heart pops in with a bounce, ring ripples outward
        launch {
            heartScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch { ringScale.animateTo(2f, tween(1300)) }
        launch { ringAlpha.animateTo(0f, tween(1300)) }

        // Letters appear one after another
        delay(500)
        title.indices.forEach { i ->
            launch { letterAlpha[i].animateTo(1f, tween(350)) }
            launch { letterShift[i].animateTo(0f, tween(350)) }
            delay(70)
        }

        // Tagline, a short pause, then move on
        delay(200)
        tagAlpha.animateTo(1f, tween(500))
        delay(700)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(CareBg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                Box(
                    Modifier
                        .size(90.dp)
                        .graphicsLayer {
                            scaleX = ringScale.value
                            scaleY = ringScale.value
                            alpha = ringAlpha.value
                        }
                        .clip(CircleShape)
                        .background(CareLavender)
                )
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = CarePurple,
                    modifier = Modifier
                        .size(80.dp)
                        .graphicsLayer {
                            scaleX = heartScale.value
                            scaleY = heartScale.value
                        }
                )
            }

            Spacer(Modifier.height(20.dp))

            Row {
                title.forEachIndexed { i, ch ->
                    Text(
                        text = ch.toString(),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (i < 4) CarePurple else CareGreen,
                        modifier = Modifier.graphicsLayer {
                            alpha = letterAlpha[i].value
                            translationY = letterShift[i].value
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Care Today. Comfort Tomorrow.",
                color = CareMuted,
                fontSize = 16.sp,
                modifier = Modifier.graphicsLayer { alpha = tagAlpha.value }
            )
        }
    }
}