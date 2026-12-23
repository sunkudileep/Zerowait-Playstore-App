package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.motion.*
import com.example.ui.theme.*

enum class ButtonVariant {
    Primary, Secondary, Outlined, Text, Gradient, Glass, AI, Danger
}

@Composable
fun AnimatedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isSuccess: Boolean = false,
    icon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    tag: String = ""
) {
    val haptics = rememberMotionHaptic()

    val containerColor = when (variant) {
        ButtonVariant.Primary -> ZeroPrimary
        ButtonVariant.Secondary -> if (isLightThemeActive) Color.White else ZeroCardSecondary
        ButtonVariant.Outlined, ButtonVariant.Text -> Color.Transparent
        ButtonVariant.Glass -> Color.White.copy(alpha = 0.1f)
        ButtonVariant.AI -> ZeroPrimary
        ButtonVariant.Danger -> Color(0xFFEF4444)
        ButtonVariant.Gradient -> ZeroPrimary
    }

    val contentColor = when (variant) {
        ButtonVariant.Primary, ButtonVariant.Danger, ButtonVariant.AI -> Color.White
        ButtonVariant.Secondary -> ZeroTextPrimary
        ButtonVariant.Outlined, ButtonVariant.Text -> ZeroPrimary
        ButtonVariant.Glass -> ZeroTextPrimary
        ButtonVariant.Gradient -> Color.White
    }

    val borderStroke = when (variant) {
        ButtonVariant.Outlined -> BorderStroke(1.5.dp, ZeroPrimary)
        ButtonVariant.Secondary -> BorderStroke(1.dp, ZeroBorder)
        ButtonVariant.Glass -> BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
        else -> null
    }

    Button(
        onClick = {
            if (!isLoading && !isSuccess && enabled) {
                haptics.click()
                onClick()
            }
        },
        enabled = enabled && !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = ZeroCard.copy(alpha = 0.5f),
            disabledContentColor = ZeroTextSecondary
        ),
        shape = shape,
        border = borderStroke,
        modifier = modifier
            .height(50.dp)
            .pressAnimation(pressedScale = 0.95f, enabled = enabled && !isLoading) {
                if (!isLoading && !isSuccess && enabled) {
                    haptics.click()
                    onClick()
                }
            }
            .then(
                if (variant == ButtonVariant.AI) Modifier.animatedGlow(ZeroPrimary) else Modifier
            )
            .testTag(tag),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    ) {
        AnimatedContent(
            targetState = Pair(isLoading, isSuccess),
            transitionSpec = {
                fadeIn(animationSpec = tween(MotionDuration.Fast)) togetherWith
                        fadeOut(animationSpec = tween(MotionDuration.Fast))
            },
            label = "button_state"
        ) { (loading, success) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = contentColor,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Loading...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                } else if (success) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        modifier = Modifier.size(22.dp),
                        tint = contentColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Done!", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                } else {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = contentColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else if (variant == ButtonVariant.AI) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = contentColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 0.3.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    elevation: Dp = 4.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color = ZeroBorder,
    glowEffect: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptics = rememberMotionHaptic()

    val cardModifier = modifier
        .then(
            if (onClick != null) {
                Modifier.pressAnimation(pressedScale = 0.97f) {
                    haptics.light()
                    onClick()
                }
            } else Modifier
        )
        .then(
            if (glowEffect) Modifier.glow(ZeroPrimary) else Modifier
        )
        .shadow(elevation = elevation, shape = shape, ambientColor = ZeroPrimary.copy(alpha = 0.1f))
        .clip(shape)
        .background(ZeroCard)
        .border(borderWidth, borderColor, shape)
        .padding(16.dp)

    Column(modifier = cardModifier) {
        content()
    }
}

@Composable
fun AnimatedChip(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badgeCount: Int = 0
) {
    val haptics = rememberMotionHaptic()

    val containerColor by animateColorAsState(
        targetValue = if (selected) ZeroPrimary else ZeroCardSecondary,
        animationSpec = tween(MotionDuration.Fast),
        label = "chip_bg"
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else ZeroTextPrimary,
        animationSpec = tween(MotionDuration.Fast),
        label = "chip_fg"
    )

    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1.0f,
        animationSpec = MotionSpring.Bouncy,
        label = "chip_scale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .pressAnimation(pressedScale = 0.94f) {
                haptics.toggle()
                onSelectedChange(!selected)
            },
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = if (!selected) BorderStroke(1.dp, ZeroBorder) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = text,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )

            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedBadge(count = badgeCount)
            }
        }
    }
}

@Composable
fun AnimatedIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = ZeroTextPrimary,
    containerColor: Color = Color.Transparent,
    size: Dp = 40.dp
) {
    val haptics = rememberMotionHaptic()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .pressAnimation(pressedScale = 0.88f) {
                haptics.light()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
fun AnimatedBadge(
    count: Int,
    modifier: Modifier = Modifier,
    badgeColor: Color = Color(0xFFEF4444),
    textColor: Color = Color.White
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = MotionSpring.Bouncy,
        label = "badge_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(badgeColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AnimatedFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.AutoAwesome,
    label: String? = null,
    containerColor: Color = ZeroPrimary,
    contentColor: Color = Color.White,
    isGlow: Boolean = true
) {
    val haptics = rememberMotionHaptic()

    Surface(
        modifier = modifier
            .then(if (isGlow) Modifier.glow(containerColor).breathingPulse() else Modifier)
            .pressAnimation(pressedScale = 0.92f) {
                haptics.click()
                onClick()
            },
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (label != null) 18.dp else 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label ?: "FAB",
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            if (label != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
