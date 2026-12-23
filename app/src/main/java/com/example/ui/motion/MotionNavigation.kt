package com.example.ui.motion

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedIconButton
import com.example.ui.theme.ZeroBackground
import com.example.ui.theme.ZeroCard
import com.example.ui.theme.ZeroTextPrimary
import com.example.ui.theme.ZeroTextSecondary

// ==========================================
// 1. REUSABLE ANIMATED SCREEN CONTAINER
// ==========================================
@Composable
fun AnimatedScreen(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ZeroBackground,
    content: @Composable BoxScope.() -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedDecelerate),
        label = "screen_alpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "screen_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .graphicsLayer {
                this.alpha = alpha
                this.scaleX = scale
                this.scaleY = scale
            },
        content = content
    )
}

// ==========================================
// 2. STAGGERED LIST ITEM ANIMATION
// ==========================================
@Composable
fun StaggeredListItem(
    index: Int,
    modifier: Modifier = Modifier,
    staggerDelayMs: Int = 40,
    content: @Composable () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay((index * staggerDelayMs).toLong().coerceAtMost(300L))
        isVisible = true
    }

    val translateY by animateFloatAsState(
        targetValue = if (isVisible) 0f else 40f,
        animationSpec = tween(MotionDuration.Medium, easing = MotionCurve.EmphasizedDecelerate),
        label = "stagger_y"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(MotionDuration.Fast, easing = LinearEasing),
        label = "stagger_alpha"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                this.translationY = translateY
                this.alpha = alpha
            }
    ) {
        content()
    }
}

// ==========================================
// 3. COLLAPSIBLE & ANIMATED TOOLBAR
// ==========================================
@Composable
fun AnimatedToolbar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    scrollOffset: Float = 0f,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val haptics = rememberMotionHaptic()
    val elevationProgress = (scrollOffset / 100f).coerceIn(0f, 1f)
    val shadowElevation = (elevationProgress * 8).dp

    Surface(
        color = ZeroCard,
        shadowElevation = shadowElevation,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                AnimatedIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = {
                        haptics.light()
                        onBackClick()
                    }
                )
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ZeroTextPrimary
                ),
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}

// ==========================================
// 4. ANIMATED DIALOG CONTAINER
// ==========================================
@Composable
fun AnimatedDialogContainer(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.8f,
        animationSpec = MotionSpring.Bouncy,
        label = "dialog_scale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(MotionDuration.Dialog, easing = MotionCurve.EmphasizedDecelerate),
        label = "dialog_alpha"
    )

    if (isVisible) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            modifier = modifier
                .padding(24.dp)
                .graphicsLayer {
                    this.scaleX = scale
                    this.scaleY = scale
                    this.alpha = alpha
                },
            confirmButton = {},
            text = content,
            containerColor = ZeroCard,
            shape = RoundedCornerShape(28.dp)
        )
    }
}

// ==========================================
// 5. MATERIAL SHARED AXIS TRANSITION SPECS
// ==========================================
object MaterialMotionTransitions {
    val SharedAxisXForwardEnter = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedDecelerate)
    ) + fadeIn(tween(MotionDuration.ScreenTransition))

    val SharedAxisXForwardExit = slideOutHorizontally(
        targetOffsetX = { -it / 3 },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedAccelerate)
    ) + fadeOut(tween(MotionDuration.ScreenTransition))

    val SharedAxisXBackwardEnter = slideInHorizontally(
        initialOffsetX = { -it / 3 },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedDecelerate)
    ) + fadeIn(tween(MotionDuration.ScreenTransition))

    val SharedAxisXBackwardExit = slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedAccelerate)
    ) + fadeOut(tween(MotionDuration.ScreenTransition))

    val ContainerTransformEnter = scaleIn(
        initialScale = 0.88f,
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedDecelerate)
    ) + fadeIn(tween(MotionDuration.ScreenTransition))

    val ContainerTransformExit = scaleOut(
        targetScale = 1.08f,
        animationSpec = tween(MotionDuration.ScreenTransition, easing = MotionCurve.EmphasizedAccelerate)
    ) + fadeOut(tween(MotionDuration.ScreenTransition))
}
