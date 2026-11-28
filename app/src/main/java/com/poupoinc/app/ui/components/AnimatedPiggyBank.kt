package com.poupoinc.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.poupoinc.app.ui.theme.CoinGold
import com.poupoinc.app.ui.theme.CoinGoldBorder
import com.poupoinc.app.ui.theme.CoinGoldLight
import com.poupoinc.app.ui.theme.PiggyBlush
import com.poupoinc.app.ui.theme.PiggyBodyLight
import com.poupoinc.app.ui.theme.PiggyBodyPink
import com.poupoinc.app.ui.theme.PiggyBodyShadow
import com.poupoinc.app.ui.theme.PiggyDarkFeature
import com.poupoinc.app.ui.theme.PiggySnoutPink
import com.poupoinc.app.ui.theme.PoupOincTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimatedPiggyBank(
    modifier: Modifier = Modifier,
    bounceTrigger: Int = 0,
    isDepositPulse: Boolean = true,
    onTap: () -> Unit = {},
) {
    var localTapCount by remember { mutableIntStateOf(0) }

    val scaleXAnim = remember { Animatable(1f) }
    val scaleYAnim = remember { Animatable(1f) }
    val rotationAnim = remember { Animatable(0f) }
    val coinDropAnim = remember { Animatable(0f) }
    val sparkleAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "piggyIdle")
    val idleFloat by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idleFloat",
    )
    val backdropRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "backdropRotation",
    )

    // External trigger (deposit / withdraw / oinc from ViewModel)
    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
            launch {
                scaleXAnim.snapTo(1.16f)
                scaleXAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            launch {
                scaleYAnim.snapTo(0.84f)
                scaleYAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            launch {
                rotationAnim.snapTo(if (isDepositPulse) -6f else 7f)
                rotationAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            if (isDepositPulse) {
                launch {
                    coinDropAnim.snapTo(0f)
                    coinDropAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
                    )
                    coinDropAnim.snapTo(0f)
                }
                launch {
                    sparkleAnim.snapTo(0f)
                    sparkleAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                    )
                    sparkleAnim.snapTo(0f)
                }
            }
        }
    }

    // Immediate tactile bounce when tapped directly
    LaunchedEffect(localTapCount) {
        if (localTapCount > 0) {
            launch {
                scaleXAnim.snapTo(1.14f)
                scaleXAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            launch {
                scaleYAnim.snapTo(0.86f)
                scaleYAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            launch {
                rotationAnim.snapTo(5f)
                rotationAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    val cookieShape = MaterialShapes.Cookie9Sided.toShape()
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val primaryColor = MaterialTheme.colorScheme.primary
    val shadowColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)

    Box(
        modifier = modifier
            .size(144.dp)
            .semantics {
                contentDescription = "Cofrinho PoupOinc, toque para brincar"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = {
                    localTapCount += 1
                    onTap()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Expressive Cookie9Sided organic backdrop with subtle rotation
        Box(
            modifier = Modifier
                .size(124.dp)
                .graphicsLayer {
                    rotationZ = backdropRotation
                    scaleX = 0.96f + (scaleXAnim.value - 1f) * 0.45f
                    scaleY = 0.96f + (scaleYAnim.value - 1f) * 0.45f
                }
                .clip(cookieShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryContainer.copy(alpha = 0.95f),
                            primaryContainer.copy(alpha = 0.45f),
                        ),
                    ),
                ),
        )

        // Piggy Bank + Coin Drop Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = idleFloat
                },
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val cy = h * 0.56f

            // Ground shadow
            drawOval(
                color = shadowColor,
                topLeft = Offset(cx - w * 0.28f, h * 0.80f),
                size = Size(w * 0.54f, h * 0.08f),
            )

            // Animated sparkles on deposit
            val sp = sparkleAnim.value
            if (sp > 0.01f && sp < 0.99f) {
                val alpha = (1f - sp).coerceIn(0f, 1f)
                val radius = w * (0.28f + sp * 0.16f)
                for (i in 0 until 6) {
                    val angle = (i * 60.0 - 30.0) * PI / 180.0
                    val sx = cx + (cos(angle) * radius).toFloat()
                    val sy = cy - h * 0.10f + (sin(angle) * radius * 0.75f).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) CoinGold.copy(alpha = alpha) else primaryColor.copy(alpha = alpha * 0.8f),
                        radius = w * 0.022f * (1f - sp * 0.4f),
                        center = Offset(sx, sy),
                    )
                }
            }

            // Animated piggy group with squash & stretch + slight tilt
            rotate(degrees = rotationAnim.value, pivot = Offset(cx, cy)) {
                scale(
                    scaleX = scaleXAnim.value,
                    scaleY = scaleYAnim.value,
                    pivot = Offset(cx, cy + h * 0.10f),
                ) {
                    // Curly tail on the left
                    val tailPath = Path().apply {
                        moveTo(cx - w * 0.27f, cy - h * 0.02f)
                        cubicTo(
                            cx - w * 0.37f, cy - h * 0.08f,
                            cx - w * 0.39f, cy - h * 0.17f,
                            cx - w * 0.31f, cy - h * 0.16f,
                        )
                        cubicTo(
                            cx - w * 0.25f, cy - h * 0.15f,
                            cx - w * 0.29f, cy - h * 0.06f,
                            cx - w * 0.37f, cy - h * 0.07f,
                        )
                    }
                    drawPath(
                        path = tailPath,
                        color = PiggyBodyShadow,
                        style = Stroke(
                            width = w * 0.032f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    // Back legs (darker pink)
                    drawRoundRect(
                        color = PiggyBodyShadow,
                        topLeft = Offset(cx - w * 0.16f, cy + h * 0.12f),
                        size = Size(w * 0.095f, h * 0.145f),
                        cornerRadius = CornerRadius(w * 0.045f, w * 0.045f),
                    )
                    drawRoundRect(
                        color = PiggyBodyShadow,
                        topLeft = Offset(cx + w * 0.08f, cy + h * 0.12f),
                        size = Size(w * 0.095f, h * 0.145f),
                        cornerRadius = CornerRadius(w * 0.045f, w * 0.045f),
                    )

                    // Back ear
                    val backEar = Path().apply {
                        moveTo(cx + w * 0.06f, cy - h * 0.18f)
                        quadraticTo(
                            cx + w * 0.15f, cy - h * 0.34f,
                            cx + w * 0.21f, cy - h * 0.19f,
                        )
                        close()
                    }
                    drawPath(path = backEar, color = PiggyBodyShadow)

                    // Plump main body
                    val bodyLeft = cx - w * 0.30f
                    val bodyTop = cy - h * 0.22f
                    val bodyW = w * 0.59f
                    val bodyH = h * 0.44f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(PiggyBodyLight, PiggyBodyPink, PiggyBodyShadow),
                            center = Offset(cx - w * 0.06f, cy - h * 0.08f),
                            radius = bodyW * 0.72f,
                        ),
                        topLeft = Offset(bodyLeft, bodyTop),
                        size = Size(bodyW, bodyH),
                    )

                    // Glossy highlight arc on upper-left of body
                    val highlightPath = Path().apply {
                        moveTo(cx - w * 0.18f, cy - h * 0.10f)
                        quadraticTo(
                            cx - w * 0.12f, cy - h * 0.16f,
                            cx - w * 0.03f, cy - h * 0.15f,
                        )
                    }
                    drawPath(
                        path = highlightPath,
                        color = Color.White.copy(alpha = 0.45f),
                        style = Stroke(width = w * 0.026f, cap = StrokeCap.Round),
                    )

                    // Front legs (brighter pink + subtle hoof accent)
                    val leftLegX = cx - w * 0.21f
                    val rightLegX = cx + w * 0.03f
                    val legTop = cy + h * 0.13f
                    val legW = w * 0.105f
                    val legH = h * 0.15f

                    drawRoundRect(
                        color = PiggyBodyPink,
                        topLeft = Offset(leftLegX, legTop),
                        size = Size(legW, legH),
                        cornerRadius = CornerRadius(w * 0.048f, w * 0.048f),
                    )
                    drawRoundRect(
                        color = PiggyBodyPink,
                        topLeft = Offset(rightLegX, legTop),
                        size = Size(legW, legH),
                        cornerRadius = CornerRadius(w * 0.048f, w * 0.048f),
                    )
                    // Tiny hoof tips
                    drawRoundRect(
                        color = PiggyBodyShadow.copy(alpha = 0.65f),
                        topLeft = Offset(leftLegX + w * 0.01f, legTop + legH - h * 0.038f),
                        size = Size(legW - w * 0.02f, h * 0.036f),
                        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
                    )
                    drawRoundRect(
                        color = PiggyBodyShadow.copy(alpha = 0.65f),
                        topLeft = Offset(rightLegX + w * 0.01f, legTop + legH - h * 0.038f),
                        size = Size(legW - w * 0.02f, h * 0.036f),
                        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
                    )

                    // Front ear (rounded triangular ear with inner pink)
                    val frontEar = Path().apply {
                        moveTo(cx + w * 0.01f, cy - h * 0.16f)
                        quadraticTo(
                            cx + w * 0.05f, cy - h * 0.34f,
                            cx + w * 0.15f, cy - h * 0.20f,
                        )
                        close()
                    }
                    drawPath(path = frontEar, color = PiggyBodyPink)
                    val innerEar = Path().apply {
                        moveTo(cx + w * 0.045f, cy - h * 0.18f)
                        quadraticTo(
                            cx + w * 0.068f, cy - h * 0.27f,
                            cx + w * 0.12f, cy - h * 0.20f,
                        )
                        close()
                    }
                    drawPath(path = innerEar, color = PiggyBodyLight.copy(alpha = 0.75f))

                    // Coin slot on top of back
                    val slotW = w * 0.16f
                    val slotH = h * 0.032f
                    val slotX = cx - w * 0.11f
                    val slotY = cy - h * 0.195f
                    drawRoundRect(
                        color = PiggyDarkFeature,
                        topLeft = Offset(slotX, slotY),
                        size = Size(slotW, slotH),
                        cornerRadius = CornerRadius(slotH / 2f, slotH / 2f),
                    )

                    // Snout on the right
                    val snoutLeft = cx + w * 0.22f
                    val snoutTop = cy - h * 0.06f
                    val snoutW = w * 0.135f
                    val snoutH = h * 0.165f
                    drawOval(
                        color = PiggyBodyShadow.copy(alpha = 0.35f),
                        topLeft = Offset(snoutLeft - w * 0.01f, snoutTop + h * 0.012f),
                        size = Size(snoutW, snoutH),
                    )
                    drawOval(
                        color = PiggySnoutPink,
                        topLeft = Offset(snoutLeft, snoutTop),
                        size = Size(snoutW, snoutH),
                    )
                    // Two crisp dark nostrils
                    drawOval(
                        color = PiggyDarkFeature,
                        topLeft = Offset(snoutLeft + snoutW * 0.25f, snoutTop + snoutH * 0.30f),
                        size = Size(snoutW * 0.19f, snoutH * 0.34f),
                    )
                    drawOval(
                        color = PiggyDarkFeature,
                        topLeft = Offset(snoutLeft + snoutW * 0.58f, snoutTop + snoutH * 0.30f),
                        size = Size(snoutW * 0.19f, snoutH * 0.34f),
                    )

                    // Cute eye + specular highlight
                    val eyeCenter = Offset(cx + w * 0.145f, cy - h * 0.065f)
                    drawCircle(
                        color = PiggyDarkFeature,
                        radius = w * 0.033f,
                        center = eyeCenter,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.012f,
                        center = Offset(eyeCenter.x + w * 0.010f, eyeCenter.y - h * 0.010f),
                    )

                    // Rosy blush cheek
                    drawOval(
                        color = PiggyBlush.copy(alpha = 0.42f),
                        topLeft = Offset(cx + w * 0.085f, cy + h * 0.005f),
                        size = Size(w * 0.095f, h * 0.055f),
                    )

                    // Sweet little smile curve
                    val smilePath = Path().apply {
                        moveTo(cx + w * 0.155f, cy + h * 0.065f)
                        quadraticTo(
                            cx + w * 0.195f, cy + h * 0.095f,
                            cx + w * 0.225f, cy + h * 0.060f,
                        )
                    }
                    drawPath(
                        path = smilePath,
                        color = PiggyDarkFeature.copy(alpha = 0.8f),
                        style = Stroke(width = w * 0.018f, cap = StrokeCap.Round),
                    )
                }
            }

            // Dropping golden coin animation into the slot
            val coinProgress = coinDropAnim.value
            if (coinProgress > 0.001f && coinProgress < 0.99f) {
                val coinStartY = h * 0.08f
                val coinEndY = cy - h * 0.18f
                val coinY = coinStartY + (coinEndY - coinStartY) * coinProgress
                val coinX = cx - w * 0.03f
                val coinAlpha = when {
                    coinProgress < 0.72f -> 1f
                    else -> ((1f - coinProgress) / 0.28f).coerceIn(0f, 1f)
                }
                val coinRadius = w * 0.075f
                val spinScaleX = (0.55f + 0.45f * cos(coinProgress * 2.0 * PI).toFloat()).coerceAtLeast(0.25f)

                scale(scaleX = spinScaleX, scaleY = 1f, pivot = Offset(coinX, coinY)) {
                    drawCircle(
                        color = CoinGoldBorder.copy(alpha = coinAlpha),
                        radius = coinRadius,
                        center = Offset(coinX, coinY),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CoinGoldLight.copy(alpha = coinAlpha),
                                CoinGold.copy(alpha = coinAlpha),
                            ),
                            center = Offset(coinX - coinRadius * 0.25f, coinY - coinRadius * 0.25f),
                            radius = coinRadius * 1.1f,
                        ),
                        radius = coinRadius * 0.84f,
                        center = Offset(coinX, coinY),
                    )
                    drawCircle(
                        color = CoinGoldBorder.copy(alpha = coinAlpha * 0.6f),
                        radius = coinRadius * 0.56f,
                        center = Offset(coinX, coinY),
                        style = Stroke(width = w * 0.012f),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnimatedPiggyBankPreview() {
    PoupOincTheme {
        Surface {
            Box(modifier = Modifier.padding(24.dp)) {
                AnimatedPiggyBank()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnimatedPiggyBankDarkPreview() {
    PoupOincTheme(darkTheme = true) {
        Surface {
            Box(modifier = Modifier.padding(24.dp)) {
                AnimatedPiggyBank()
            }
        }
    }
}
