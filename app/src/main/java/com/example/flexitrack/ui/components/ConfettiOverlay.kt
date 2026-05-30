package com.example.flexitrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.flexitrack.core.theme.Brand500
import com.example.flexitrack.core.theme.GoalBinaryColor
import com.example.flexitrack.core.theme.GoalNumericColor
import com.example.flexitrack.core.theme.GoalTimerColor
import com.example.flexitrack.core.theme.StreakGold
import com.example.flexitrack.core.theme.StreakOrange
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val ANIMATION_DURATION_MS = 2_000L
private const val FRAME_DELAY_MS = 16L

private data class ConfettiParticle(
    val originXRatio: Float,
    val originYRatio: Float,
    val velocityX: Float,
    val velocityY: Float,
    val color: Color,
    val sizePx: Float,
    val rotationStart: Float,
    val rotationSpeed: Float,
)

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val particles = remember {
        val palette = listOf(
            Brand500,
            GoalBinaryColor,
            GoalNumericColor,
            GoalTimerColor,
            StreakOrange,
            StreakGold,
        )
        List(72) {
            ConfettiParticle(
                originXRatio = Random.nextFloat(),
                originYRatio = Random.nextFloat() * 0.25f,
                velocityX = Random.nextFloat() * 500f - 250f,
                velocityY = Random.nextFloat() * 700f + 350f,
                color = palette.random(),
                sizePx = Random.nextFloat() * 8f + 5f,
                rotationStart = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 720f - 360f,
            )
        }
    }

    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(visible) {
        progress = 0f
        val startedAt = System.currentTimeMillis()
        while (progress < 1f) {
            val elapsed = System.currentTimeMillis() - startedAt
            progress = (elapsed.toFloat() / ANIMATION_DURATION_MS).coerceIn(0f, 1f)
            delay(FRAME_DELAY_MS)
        }
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val gravity = size.height * 0.85f
        particles.forEach { particle ->
            val x = particle.originXRatio * size.width + particle.velocityX * progress
            val y = particle.originYRatio * size.height +
                particle.velocityY * progress +
                gravity * progress * progress
            val rotation = particle.rotationStart + particle.rotationSpeed * progress

            rotate(rotation, pivot = Offset(x, y)) {
                drawCircle(
                    color = particle.color,
                    radius = particle.sizePx,
                    center = Offset(x, y),
                )
            }
        }
    }
}
