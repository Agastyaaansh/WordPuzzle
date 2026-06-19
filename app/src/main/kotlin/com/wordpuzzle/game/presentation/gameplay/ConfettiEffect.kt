package com.wordpuzzle.game.presentation.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlin.random.Random

data class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val color: Color,
    val size: Float,
    val speedX: Float,
    val speedY: Float,
    val rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val confettiColors = listOf(
        Color(0xFF4CAF50), Color(0xFFFFA000), Color(0xFF2196F3),
        Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFFFF5722),
        Color(0xFF00BCD4), Color(0xFFFFEB3B)
    )

    val particles = remember {
        (0..80).map {
            ConfettiParticle(
                startX = Random.nextFloat(),
                startY = -0.1f - Random.nextFloat() * 0.3f,
                color = confettiColors.random(),
                size = 8f + Random.nextFloat() * 12f,
                speedX = (Random.nextFloat() - 0.5f) * 0.3f,
                speedY = 0.4f + Random.nextFloat() * 0.6f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 360f
            )
        }
    }

    LaunchedEffect(isActive) {
        if (isActive) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 3000, easing = LinearEasing)
            )
        }
    }

    if (isActive || progress.value > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val p = progress.value
            particles.forEach { particle ->
                val x = (particle.startX + particle.speedX * p) * size.width
                val y = (particle.startY + particle.speedY * p) * size.height
                val alpha = if (p > 0.7f) (1f - (p - 0.7f) / 0.3f) else 1f

                rotate(
                    degrees = particle.rotation + particle.rotationSpeed * p,
                    pivot = Offset(x, y)
                ) {
                    drawRect(
                        color = particle.color.copy(alpha = alpha),
                        topLeft = Offset(x - particle.size / 2, y - particle.size / 4),
                        size = androidx.compose.ui.geometry.Size(particle.size, particle.size / 2)
                    )
                }
            }
        }
    }
}
