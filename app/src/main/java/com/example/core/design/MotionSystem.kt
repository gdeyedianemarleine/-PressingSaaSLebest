package com.example.core.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object MotionTokens {
    val ExpressiveSpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow
    )
    val SnappySpring = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )
    const val SCREEN_ENTER_MS = 280
    const val SCREEN_EXIT_MS = 220
    const val STAGGER_STEP_MS = 55
}

/**
 * Tactile spring press micro-interaction inspired by super-app interfaces (Yango-style).
 * Scales subtly on finger down and rebounds elastically on release.
 * Automatically becomes a no-op when reduced motion is enabled.
 */
fun Modifier.pressBounce(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val reduced = LocalReducedMotion.current
    if (!enabled || reduced) return@composed this

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = MotionTokens.SnappySpring,
        label = "press_bounce_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

/**
 * Staggered entrance animation (fade + upward slide) for dashboard tiles, lists, and hero cards.
 */
@Composable
fun StaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    baseDelayMs: Int = 40,
    content: @Composable () -> Unit
) {
    val reduced = LocalReducedMotion.current
    var visible by remember { mutableStateOf(reduced) }
    LaunchedEffect(reduced, index) {
        if (reduced) {
            visible = true
        } else {
            delay((baseDelayMs + index.coerceAtMost(8) * MotionTokens.STAGGER_STEP_MS).toLong())
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduced) {
            EnterTransition.None
        } else {
            fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    initialOffsetY = { (it * 0.14f).toInt().coerceIn(12, 48) }
                )
        },
        exit = ExitTransition.None
    ) {
        content()
    }
}

/**
 * Yango-style kinetic ribbon progress bar.
 * When [progress] is null, runs a fluid elastic sweeping indicator across the track.
 * When [progress] is in 0f..1f, animates smoothly to that fraction with a luminous leading head.
 */
@Composable
fun YangoKineticProgressBar(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    trackColor: Color = Color.White.copy(alpha = 0.18f),
    accentStart: Color = Color(0xFF38BDF8),
    accentEnd: Color = Color(0xFF2DD4BF),
    height: Dp = 6.dp
) {
    val reduced = LocalReducedMotion.current
    val infinite = rememberInfiniteTransition(label = "yango_kinetic_bar")
    val sweep by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kinetic_sweep"
    )
    val animatedDeterminate by animateFloatAsState(
        targetValue = (progress ?: 0f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reduced) 0 else 260, easing = FastOutSlowInEasing),
        label = "determinate_bar"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
    ) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = corner)

        val brush = Brush.horizontalGradient(listOf(accentStart, accentEnd))
        if (progress != null) {
            val fillWidth = (size.width * animatedDeterminate).coerceAtLeast(if (animatedDeterminate > 0f) size.height else 0f)
            if (fillWidth > 0f) {
                drawRoundRect(
                    brush = brush,
                    size = Size(fillWidth, size.height),
                    cornerRadius = corner
                )
            }
        } else {
            val phase = if (reduced) 0.35f else sweep
            val segWidth = size.width * 0.36f
            val startX = (phase * size.width) - segWidth / 2f
            val clampedStart = startX.coerceIn(0f, size.width)
            val clampedEnd = (startX + segWidth).coerceIn(0f, size.width)
            if (clampedEnd > clampedStart) {
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(clampedStart, 0f),
                    size = Size(clampedEnd - clampedStart, size.height),
                    cornerRadius = corner
                )
            }
        }
    }
}

/**
 * Yango-inspired concentric pulsing radar waves + subtle rotating orbital beacon.
 */
@Composable
fun YangoPulseRadarCanvas(
    modifier: Modifier = Modifier,
    ringColor: Color = Color(0xFF38BDF8),
    orbitAccent: Color = Color(0xFF2DD4BF),
    showOrbitDot: Boolean = true
) {
    val reduced = LocalReducedMotion.current
    val infinite = rememberInfiniteTransition(label = "yango_radar")
    val wave1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave_1"
    )
    val wave2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, delayMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave_2"
    )
    val wave3 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, delayMillis = 1440, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave_3"
    )
    val orbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_orbit"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f
        val minRadius = maxRadius * 0.32f

        val waves = if (reduced) listOf(0.35f, 0.7f) else listOf(wave1, wave2, wave3)
        waves.forEach { t ->
            val r = minRadius + (maxRadius - minRadius) * t
            val alpha = ((1f - t) * 0.42f).coerceIn(0f, 0.45f)
            drawCircle(
                color = ringColor.copy(alpha = alpha),
                radius = r,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Static subtle guide track
        val orbitRadius = maxRadius * 0.56f
        drawCircle(
            color = ringColor.copy(alpha = 0.16f),
            radius = orbitRadius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        if (showOrbitDot) {
            val angleRad = ((if (reduced) 45f else orbitDeg) * PI / 180.0)
            // Sweeping arc trail
            drawArc(
                color = orbitAccent.copy(alpha = 0.72f),
                startAngle = (if (reduced) 0f else orbitDeg) - 55f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(center.x - orbitRadius, center.y - orbitRadius),
                size = Size(orbitRadius * 2f, orbitRadius * 2f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            val dotX = center.x + (orbitRadius * cos(angleRad)).toFloat()
            val dotY = center.y + (orbitRadius * sin(angleRad)).toFloat()
            drawCircle(
                color = orbitAccent.copy(alpha = 0.28f),
                radius = 9.dp.toPx(),
                center = Offset(dotX, dotY)
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }
    }
}

/**
 * Luminous shimmer skeleton placeholder bar for Yango-style loading screens.
 */
@Composable
fun YangoShimmerBar(
    modifier: Modifier = Modifier,
    baseColor: Color = Color.White.copy(alpha = 0.08f),
    highlightColor: Color = Color.White.copy(alpha = 0.22f),
    cornerRadius: Dp = 10.dp
) {
    val reduced = LocalReducedMotion.current
    val infinite = rememberInfiniteTransition(label = "yango_shimmer")
    val offset by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val brush = if (reduced) {
        Brush.horizontalGradient(listOf(baseColor, baseColor))
    } else {
        Brush.linearGradient(
            colors = listOf(baseColor, highlightColor, baseColor),
            start = Offset(offset * 400f, 0f),
            end = Offset((offset + 0.8f) * 400f, 80f)
        )
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

fun yangoForwardEnter(durationMs: Int): EnterTransition {
    if (durationMs <= 0) return EnterTransition.None
    return fadeIn(tween(durationMs, easing = FastOutSlowInEasing)) +
        slideInHorizontally(
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
            initialOffsetX = { (it * 0.12f).toInt() }
        ) +
        scaleIn(
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
            initialScale = 0.985f
        )
}

fun yangoForwardExit(durationMs: Int): ExitTransition {
    if (durationMs <= 0) return ExitTransition.None
    return fadeOut(tween((durationMs * 0.85f).toInt(), easing = FastOutSlowInEasing)) +
        slideOutHorizontally(
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
            targetOffsetX = { -(it * 0.08f).toInt() }
        )
}

fun yangoPopEnter(durationMs: Int): EnterTransition {
    if (durationMs <= 0) return EnterTransition.None
    return fadeIn(tween(durationMs, easing = FastOutSlowInEasing)) +
        slideInHorizontally(
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
            initialOffsetX = { -(it * 0.10f).toInt() }
        )
}

fun yangoPopExit(durationMs: Int): ExitTransition {
    if (durationMs <= 0) return ExitTransition.None
    return fadeOut(tween((durationMs * 0.85f).toInt(), easing = FastOutSlowInEasing)) +
        slideOutHorizontally(
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
            targetOffsetX = { (it * 0.12f).toInt() }
        ) +
        scaleOut(
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
            targetScale = 0.985f
        )
}

fun yangoContentTransform(forward: Boolean, durationMs: Int): ContentTransform {
    return if (forward) {
        yangoForwardEnter(durationMs) togetherWith yangoForwardExit(durationMs)
    } else {
        yangoPopEnter(durationMs) togetherWith yangoPopExit(durationMs)
    }
}
