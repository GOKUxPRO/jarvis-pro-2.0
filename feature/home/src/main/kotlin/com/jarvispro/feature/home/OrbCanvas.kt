package com.jarvispro.feature.home

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jarvispro.core.designsystem.JarvisColors
import com.jarvispro.core.designsystem.rememberReduceMotion

/** Colour for each orb state. Colour is paired with the status label, so it is never the only signal. */
fun OrbState.tint(): Color = when (this) {
    OrbState.IDLE -> JarvisColors.Primary
    OrbState.LISTENING -> JarvisColors.Primary
    OrbState.THINKING -> JarvisColors.Secondary
    OrbState.SPEAKING -> JarvisColors.Accent
    OrbState.ERROR -> JarvisColors.Error
    OrbState.OFFLINE -> JarvisColors.Offline
}

/**
 * Animated holographic orb. Colour changes ease between states; the idle motion (rotation and
 * breathing) stops when the system asks for reduced motion.
 */
@Composable
fun AiOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val transition = updateTransition(targetState = state, label = "orbState")
    val tint by transition.animateColor(
        transitionSpec = { tween(durationMillis = 500) },
        label = "orbTint",
    ) { it.tint() }

    val loop = rememberInfiniteTransition(label = "orbLoop")
    val rotation by loop.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 14_000, easing = LinearEasing)),
        label = "orbRotation",
    )
    val breath by loop.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbBreath",
    )

    val description = "Jarvis status: ${state.statusLabel()}"
    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        // Angles and scale are read here, in the draw phase, so animation frames do not recompose the screen.
        val spin = if (reduceMotion) 0f else rotation
        val pulse = if (reduceMotion) 1f else breath
        val color = tint

        val center = Offset(size.width / 2f, size.height / 2f)
        val base = minOf(size.width, size.height) / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.35f), Color.Transparent),
                center = center,
                radius = base,
            ),
            radius = base,
            center = center,
        )

        for (ring in 0 until 3) {
            drawCircle(
                color = color.copy(alpha = 0.30f - ring * 0.08f),
                radius = base * (0.55f + ring * 0.14f) * pulse,
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        val arcRadius = base * 0.86f
        for (segment in 0 until 3) {
            drawArc(
                color = color,
                startAngle = spin + segment * 120f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = Size(arcRadius * 2f, arcRadius * 2f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        val coreRadius = base * 0.42f * pulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0.25f)),
                center = center,
                radius = coreRadius,
            ),
            radius = coreRadius,
            center = center,
        )
    }
}
