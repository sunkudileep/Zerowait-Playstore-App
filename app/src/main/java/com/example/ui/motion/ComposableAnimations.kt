package com.example.ui.motion

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ZeroCard
import com.example.ui.theme.ZeroPrimary
import com.example.ui.theme.ZeroTextSecondary
import kotlin.random.Random

@Composable
fun AnimatedSuccessCheckmark(
    modifier: Modifier = Modifier,
    color: Color = ZeroPrimary,
    onFinished: (() -> Unit)? = null
) {
    val transitionState = remember { MutableTransitionState(false) }.apply {
        targetState = true
    }

    val scale by animateFloatAsState(
        targetValue = if (transitionState.targetState) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "checkmark_scale"
    )

    val strokeProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        strokeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(400, easing = FastOutSlowInEasing)
        )
        onFinished?.invoke()
    }

    Box(
        modifier = modifier
            .scale(scale)
            .size(64.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path().apply {
                val w = size.width
                val h = size.height
                moveTo(w * 0.28f, h * 0.52f)
                lineTo(w * 0.44f, h * 0.68f)
                lineTo(w * 0.72f, h * 0.36f)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = 4.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Dp,
    val vx: Float,
    val vy: Float
)

@Composable
fun AnimatedConfettiOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 30
) {
    val colors = listOf(
        ZeroPrimary, Color(0xFFF59E0B), Color(0xFFEC4899),
        Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFF10B981)
    )

    val particles = remember {
        List(particleCount) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * 0.3f,
                color = colors.random(),
                size = Random.nextInt(6, 12).dp,
                vx = (Random.nextFloat() - 0.5f) * 0.02f,
                vy = Random.nextFloat() * 0.03f + 0.01f
            )
        }
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(1500, easing = LinearEasing)
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            val curY = p.y + p.vy * progress.value * 20f
            val curX = p.x + p.vx * progress.value * 20f
            val alpha = (1f - progress.value).coerceIn(0f, 1f)

            if (curY <= 1f) {
                Box(
                    modifier = Modifier
                        .offset(
                            x = (curX * 360).toInt().dp,
                            y = (curY * 600).toInt().dp
                        )
                        .size(p.size)
                        .graphicsLayer { this.alpha = alpha }
                        .clip(RoundedCornerShape(2.dp))
                        .background(p.color)
                )
            }
        }
    }
}

data class AnimatedBottomNavItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val badgeCount: Int = 0
)

@Composable
fun AnimatedBottomNavBar(
    items: List<AnimatedBottomNavItem>,
    selectedId: String,
    onItemSelected: (AnimatedBottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberMotionHaptic()

    Surface(
        color = ZeroCard,
        tonalElevation = 12.dp,
        shadowElevation = 16.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = item.id == selectedId

                val flexWeight by animateFloatAsState(
                    targetValue = if (isSelected) 1.2f else 1.0f,
                    animationSpec = MotionSpring.Bouncy,
                    label = "tab_flex"
                )

                val pillScale by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.85f,
                    animationSpec = MotionSpring.Bouncy,
                    label = "pill_scale"
                )

                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.18f else 1.0f,
                    animationSpec = MotionSpring.Bouncy,
                    label = "icon_scale"
                )

                val textColor = if (isSelected) ZeroPrimary else ZeroTextSecondary
                val iconTint = if (isSelected) ZeroPrimary else ZeroTextSecondary

                Box(
                    modifier = Modifier
                        .weight(flexWeight)
                        .fillMaxHeight()
                        .semantics {
                            role = androidx.compose.ui.semantics.Role.Tab
                            selected = isSelected
                            contentDescription = "${item.title} tab, ${if (isSelected) "selected" else "unselected"}"
                        }
                        .pressAnimation {
                            haptics.light()
                            onItemSelected(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(pillScale)
                                .clip(RoundedCornerShape(20.dp))
                                .background(ZeroPrimary.copy(alpha = 0.12f))
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.icon,
                                contentDescription = item.title,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(24.dp)
                                    .scale(iconScale)
                            )

                            if (item.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 6.dp, y = (-4).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (item.badgeCount > 9) "9+" else item.badgeCount.toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Text(
                                text = item.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = textColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
