package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.motion.*
import com.example.ui.theme.*

// ==========================================
// 1. REUSABLE UI STATE ENUM & CONTAINER
// ==========================================
enum class UiState {
    Loading, Success, Empty, Error, Offline
}

@Composable
fun <T> LoadingContainer(
    state: UiState,
    data: T?,
    onRetry: (() -> Unit)? = null,
    loadingContent: @Composable () -> Unit = { SkeletonList() },
    emptyContent: @Composable () -> Unit = { EmptyState(title = "No Data Available", description = "Check back later for updates.") },
    errorContent: @Composable () -> Unit = { ErrorState(onRetry = onRetry) },
    offlineContent: @Composable () -> Unit = { ErrorState(title = "You're Offline", description = "Please check your internet connection and try again.", onRetry = onRetry) },
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            fadeIn(animationSpec = tween(MotionDuration.Medium, easing = MotionCurve.EmphasizedDecelerate)) togetherWith
                    fadeOut(animationSpec = tween(MotionDuration.Fast, easing = MotionCurve.EmphasizedAccelerate))
        },
        label = "ui_state_transition"
    ) { targetState ->
        when (targetState) {
            UiState.Loading -> loadingContent()
            UiState.Success -> {
                if (data != null) {
                    content(data)
                } else {
                    emptyContent()
                }
            }
            UiState.Empty -> emptyContent()
            UiState.Error -> errorContent()
            UiState.Offline -> offlineContent()
        }
    }
}

// ==========================================
// 2. SKELETON LOADING SYSTEM
// ==========================================
@Composable
fun AnimatedSkeleton(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    width: Dp = Dp.Unspecified,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    Box(
        modifier = modifier
            .then(if (width != Dp.Unspecified) Modifier.width(width) else Modifier)
            .height(height)
            .clip(shape)
            .shimmer()
    )
}

@Composable
fun SkeletonCard(
    modifier: Modifier = Modifier,
    imageHeight: Dp = 160.dp
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ZeroCard,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnimatedSkeleton(height = imageHeight, shape = RoundedCornerShape(16.dp))
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedSkeleton(height = 20.dp, width = 180.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedSkeleton(height = 14.dp, width = 100.dp)
                AnimatedSkeleton(height = 14.dp, width = 60.dp)
            }
        }
    }
}

@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    itemCount: Int = 4
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(itemCount) { index ->
            StaggeredListItem(index = index) {
                SkeletonCard()
            }
        }
    }
}

// ==========================================
// 3. EMPTY STATE COMPONENT
// ==========================================
@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Inbox,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .breathingPulse(minScale = 0.95f, maxScale = 1.05f)
                .clip(CircleShape)
                .background(ZeroPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = ZeroPrimary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = ZeroTextPrimary
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = ZeroTextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            textAlign = TextAlign.Center
        )

        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            AnimatedButton(
                text = actionText,
                onClick = onActionClick,
                variant = ButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(0.7f)
            )
        }
    }
}

// ==========================================
// 4. ERROR STATE & RETRY CARD
// ==========================================
@Composable
fun ErrorState(
    title: String = "Something Went Wrong",
    description: String = "We encountered an unexpected issue while loading data. Please try again.",
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.ErrorOutline,
    onRetry: (() -> Unit)? = null
) {
    val haptics = rememberMotionHaptic()

    LaunchedEffect(Unit) {
        haptics.error()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(Color(0xFFEF4444).copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = Color(0xFFEF4444)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = ZeroTextPrimary
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = ZeroTextSecondary,
                fontSize = 14.sp
            ),
            textAlign = TextAlign.Center
        )

        if (onRetry != null) {
            Spacer(modifier = Modifier.height(24.dp))
            AnimatedButton(
                text = "Retry",
                onClick = onRetry,
                variant = ButtonVariant.Primary,
                icon = Icons.Default.Refresh,
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
    }
}

@Composable
fun RetryCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ZeroCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, ZeroBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = message,
                    fontSize = 13.sp,
                    color = ZeroTextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AnimatedButton(
                text = "Retry",
                onClick = onRetry,
                variant = ButtonVariant.Secondary,
                modifier = Modifier.height(38.dp)
            )
        }
    }
}

// ==========================================
// 5. OFFLINE BANNER & NETWORK STATUS BAR
// ==========================================
@Composable
fun OfflineBanner(
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    NetworkStatusBanner(
        isOffline = isOffline,
        isSyncing = false,
        modifier = modifier
    )
}

@Composable
fun NetworkStatusBanner(
    isOffline: Boolean,
    isSyncing: Boolean = false,
    networkType: String = "Wi-Fi",
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isVisible = isOffline || isSyncing

    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val backgroundColor = when {
            isOffline -> Color(0xFFEF4444)
            isSyncing -> Color(0xFF3B82F6)
            else -> Color(0xFF10B981)
        }

        Surface(
            color = backgroundColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isOffline) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = "Offline Mode",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (isSyncing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Online",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val statusText = when {
                        isOffline -> "Offline Mode — Viewing cached menus & orders"
                        isSyncing -> "Back online — Synchronizing fresh data..."
                        else -> "Connected via $networkType"
                    }

                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isOffline && onRetry != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { onRetry() }
                    ) {
                        Text(
                            text = "Sync Now",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. SUCCESS ANIMATION OVERLAY
// ==========================================
@Composable
fun SuccessAnimation(
    message: String,
    modifier: Modifier = Modifier,
    onFinished: (() -> Unit)? = null
) {
    var showConfetti by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        showConfetti = false
        onFinished?.invoke()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        if (showConfetti) {
            AnimatedConfettiOverlay()
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ZeroCard,
            shadowElevation = 16.dp,
            modifier = Modifier.padding(32.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedSuccessCheckmark()
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = ZeroTextPrimary
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
