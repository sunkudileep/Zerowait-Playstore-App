package com.example.ui.motion

import androidx.compose.animation.core.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ==========================================
// CENTRALIZED DURATIONS
// ==========================================
object MotionDuration {
    const val Instant = 0
    const val UltraFast = 75
    const val Fast = 150
    const val Medium = 300
    const val Normal = 350
    const val Slow = 450
    const val ExtraSlow = 600
    const val SharedElement = 400
    const val ScreenTransition = 350
    const val HeroBanner = 5000
    const val Loading = 1200
    const val Skeleton = 1000
    const val Ripple = 200
    const val Success = 1000
    const val Error = 600
    const val Dialog = 250
    const val BottomSheet = 350
    const val Navigation = 300
    const val FAB = 250
}

// ==========================================
// CENTRALIZED EASING CURVES
// ==========================================
object MotionCurve {
    val Linear = LinearEasing
    val FastOutSlowIn = FastOutSlowInEasing
    val FastOutLinearIn = FastOutLinearInEasing
    val LinearOutSlowIn = LinearOutSlowInEasing
    val Emphasized = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val Bounce = CubicBezierEasing(0.68f, -0.55f, 0.265f, 1.55f)
    val Overshoot = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1.0f)
    val Decelerate = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)
    val Accelerate = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)
}

// ==========================================
// SPRING PHYSICS SYSTEM
// ==========================================
object MotionSpring {
    val VerySoft = spring<Float>(
        dampingRatio = Spring.DampingRatioHighBouncy,
        stiffness = Spring.StiffnessVeryLow
    )
    val Soft = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
    val Medium = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    val Firm = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium
    )
    val Stiff = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh
    )
    val Bouncy = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    val Heavy = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )
    val Natural = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}

// ==========================================
// ELEVATION SYSTEM SPECS
// ==========================================
object MotionElevation {
    val Idle: Dp = 2.dp
    val Hovered: Dp = 6.dp
    val Pressed: Dp = 1.dp
    val Focused: Dp = 4.dp
    val Dragged: Dp = 12.dp
    val Selected: Dp = 8.dp
    val Disabled: Dp = 0.dp
}
