package com.example.ui.motion

import androidx.compose.animation.*
import androidx.compose.animation.core.*

object MotionTransitions {
    val EnterFromRight = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedDecelerate)
    ) + fadeIn(tween(MotionDuration.ScreenTransition))

    val ExitToLeft = slideOutHorizontally(
        targetOffsetX = { -it / 3 },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedAccelerate)
    ) + fadeOut(tween(MotionDuration.ScreenTransition))

    val PopEnterFromLeft = slideInHorizontally(
        initialOffsetX = { -it / 3 },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedDecelerate)
    ) + fadeIn(tween(MotionDuration.ScreenTransition))

    val PopExitToRight = slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedAccelerate)
    ) + fadeOut(tween(MotionDuration.ScreenTransition))

    val FadeThroughEnter = fadeIn(
        animationSpec = tween(MotionDuration.Medium, easing = MotionCurve.Emphasized)
    ) + scaleIn(
        initialScale = 0.92f,
        animationSpec = tween(MotionDuration.Medium, easing = MotionCurve.Emphasized)
    )

    val FadeThroughExit = fadeOut(
        animationSpec = tween(MotionDuration.Fast, easing = LinearEasing)
    )

    val SlideUpEnter = slideInVertically(
        initialOffsetY = { it },
        animationSpec = tween(MotionDuration.BottomSheet, easing = MotionCurve.EmphasizedDecelerate)
    ) + fadeIn(tween(MotionDuration.BottomSheet))

    val SlideDownExit = slideOutVertically(
        targetOffsetY = { it },
        animationSpec = tween(MotionDuration.BottomSheet, easing = MotionCurve.EmphasizedAccelerate)
    ) + fadeOut(tween(MotionDuration.BottomSheet))
}
