package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.motion.*
import com.example.ui.theme.*

@Composable
fun ZeroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tag: String = "",
    icon: ImageVector? = null,
    isSecondary: Boolean = false
) {
    val containerColor = if (isSecondary) {
        if (isLightThemeActive) Color.White else ZeroCardSecondary
    } else {
        ZeroPrimary
    }
    val contentColor = if (isSecondary) ZeroTextPrimary else Color.White
    val borderStroke = if (isSecondary) BorderStroke(1.dp, ZeroBorder) else null

    val haptics = rememberAppHaptics()

    Button(
        onClick = {
            haptics.click()
            onClick()
        },
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = ZeroCard.copy(alpha = 0.5f),
            disabledContentColor = ZeroTextSecondary
        ),
        shape = RoundedCornerShape(24.dp), // Premium rounded design
        border = borderStroke,
        modifier = modifier
            .height(50.dp) // Premium height close to 48dp-52dp
            .bounceClick(pressedScale = 0.95f, enabled = enabled)
            .shadow(
                elevation = if (isSecondary || !enabled) 0.dp else 4.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false,
                ambientColor = ZeroPrimary.copy(alpha = 0.3f),
                spotColor = ZeroPrimary
            )
            .testTag(tag),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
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
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    borderColor: Color = ZeroBorder,
    glowEffect: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val finalBorderColor = if (glowEffect) {
        ZeroPrimary.copy(alpha = glowAlpha)
    } else {
        borderColor
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(ZeroCard)
            .border(borderWidth, finalBorderColor, shape)
            .padding(16.dp)
    ) {
        content()
    }
}

/**
 * A highly reusable, premium glassmorphism card component (GlassCard)
 * that uses multi-layered translucent gradient brushes and custom borders
 * to deliver a sleek visual glass reflection aesthetic.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    // Custom glassmorphic decoration gradients
    val glassBackground = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.02f)
        )
    )
    
    val glassBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.15f),
            Color.White.copy(alpha = 0.02f)
        )
    )

    val baseModifier = if (onClick != null) {
        modifier
            .bounceClick(pressedScale = 0.97f, onClick = onClick)
            .clip(shape)
    } else {
        modifier
            .clip(shape)
    }

    Column(
        modifier = baseModifier
            .background(glassBackground)
            .border(borderWidth, glassBorder, shape)
            .padding(padding)
    ) {
        content()
    }
}

@Composable
fun VegNonVegBadge(
    isVeg: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (isVeg) Color(0xFF16A34A) else Color(0xFFEF4444)
    Box(
        modifier = modifier
            .size(18.dp)
            .border(1.5.dp, color, RoundedCornerShape(4.dp))
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(if (isVeg) RoundedCornerShape(50) else RoundedCornerShape(1.dp))
                .background(color)
        )
    }
}

@Composable
fun ZeroTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    tag: String = "",
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = ZeroTextSecondary) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(28.dp), // pill design
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ZeroTextPrimary,
            unfocusedTextColor = ZeroTextPrimary,
            focusedContainerColor = ZeroCardSecondary,
            unfocusedContainerColor = ZeroCardSecondary,
            focusedBorderColor = ZeroPrimary,
            unfocusedBorderColor = ZeroBorder.copy(alpha = 0.5f),
            cursorColor = ZeroPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

@Composable
fun SkeletonLoader(
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified,
    height: Dp,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    Box(
        modifier = modifier
            .then(if (width != Dp.Unspecified) Modifier.width(width) else Modifier)
            .height(height)
            .clip(shape)
            .shimmerEffect()
    )
}

