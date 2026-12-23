package com.example.ui.motion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

// ==========================================
// UNIFIED FACADE & BACKWARD COMPATIBILITY
// ==========================================

typealias AppHaptics = MotionHapticManager

@Composable
fun rememberAppHaptics(): AppHaptics = rememberMotionHaptic()

fun Modifier.bounceClick(
    pressedScale: Float = 0.96f,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier = pressAnimation(pressedScale = pressedScale, enabled = enabled, onClick = onClick)

fun Modifier.shimmerEffect(): Modifier = shimmer()

fun Modifier.breathingPulse(
    minScale: Float = 0.97f,
    maxScale: Float = 1.03f,
    durationMs: Int = 1800
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "breathing")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.animatedGlow(
    color: androidx.compose.ui.graphics.Color = com.example.ui.theme.ZeroPrimary,
    durationMs: Int = 2000
): Modifier = glow(color = color, durationMs = durationMs)

object MotionDurations {
    const val Instant = MotionDuration.Instant
    const val Fast = MotionDuration.Fast
    const val Medium = MotionDuration.Medium
    const val Slow = MotionDuration.Slow
    const val Extended = MotionDuration.ExtraSlow
    const val Long = 800
}

object MotionEasings {
    val Emphasized = MotionCurve.Emphasized
    val EmphasizedDecelerate = MotionCurve.EmphasizedDecelerate
    val EmphasizedAccelerate = MotionCurve.EmphasizedAccelerate
    val Standard = MotionCurve.FastOutSlowIn
    val Bounce = MotionCurve.Bounce
}

object MotionSprings {
    val Bouncy = MotionSpring.Bouncy
    val ExtraBouncy = MotionSpring.Soft
    val Gentle = MotionSpring.VerySoft
    val Snappy = MotionSpring.Firm
    val Stiff = MotionSpring.Stiff
}
