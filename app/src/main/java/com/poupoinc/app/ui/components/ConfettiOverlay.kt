package com.poupoinc.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val originXFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val gravity: Float,
    val widthDp: Float,
    val heightDp: Float,
    val isCircle: Boolean,
    val color: Color,
    val startRotation: Float,
    val rotationSpeed: Float,
    val wobblePhase: Float,
    val wobbleAmplitude: Float,
)

private val ConfettiPalette = listOf(
    Color(0xFFD81B60), // PoupOinc Pink
    Color(0xFFFF80AB), // Soft Pink
    Color(0xFFF4511E), // Warm Coral
    Color(0xFFFB8C00), // Amber
    Color(0xFFFFB703), // Gold
    Color(0xFF059669), // Emerald
    Color(0xFF34D399), // Mint
    Color(0xFF38BDF8), // Sky
)

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val progress = remember { Animatable(0f) }
    val particles = remember(visible) {
        val rng = Random(System.nanoTime())
        List(64) {
            val angle = rng.nextFloat() * PI.toFloat() - (PI.toFloat() / 2f)
            val speed = 0.28f + rng.nextFloat() * 0.65f
            ConfettiParticle(
                originXFraction = 0.25f + rng.nextFloat() * 0.50f,
                velocityX = sin(angle) * speed * 0.85f,
                velocityY = -(0.35f + rng.nextFloat() * 0.55f),
                gravity = 1.35f + rng.nextFloat() * 0.65f,
                widthDp = 6f + rng.nextFloat() * 6f,
                heightDp = 4f + rng.nextFloat() * 8f,
                isCircle = rng.nextFloat() < 0.28f,
                color = ConfettiPalette[rng.nextInt(ConfettiPalette.size)],
                startRotation = rng.nextFloat() * 360f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 900f,
                wobblePhase = rng.nextFloat() * (2f * PI.toFloat()),
                wobbleAmplitude = 10f + rng.nextFloat() * 18f,
            )
        }
    }

    LaunchedEffect(visible) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2500, easing = LinearEasing),
        )
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = if (t < 0.72f) 1f else ((1f - t) / 0.28f).coerceIn(0f, 1f)
        if (alpha <= 0.01f) return@Canvas

        val originY = size.height * 0.22f
        val timeScale = t * 1.45f

        particles.forEach { p ->
            val wobbleX = sin(t * 10f + p.wobblePhase) * p.wobbleAmplitude.dp.toPx()
            val x = p.originXFraction * size.width + p.velocityX * size.width * timeScale + wobbleX
            val y = originY +
                p.velocityY * size.height * timeScale +
                0.5f * p.gravity * size.height * timeScale * timeScale

            if (y < -40f || y > size.height + 40f) return@forEach

            val angle = p.startRotation + p.rotationSpeed * t
            val flipScale = (0.35f + 0.65f * kotlin.math.abs(cos(t * 9f + p.wobblePhase)))
            val particleColor = p.color.copy(alpha = alpha)

            rotate(degrees = angle, pivot = Offset(x, y)) {
                if (p.isCircle) {
                    drawCircle(
                        color = particleColor,
                        radius = (p.widthDp * 0.5f).dp.toPx(),
                        center = Offset(x, y),
                    )
                } else {
                    val wPx = p.widthDp.dp.toPx()
                    val hPx = (p.heightDp * flipScale).dp.toPx()
                    drawRoundRect(
                        color = particleColor,
                        topLeft = Offset(x - wPx / 2f, y - hPx / 2f),
                        size = Size(wPx, hPx),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                }
            }
        }
    }
}
