package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.motion.*
import com.example.ui.theme.*

// ==========================================
// 1. ANIMATED QUANTITY SELECTOR
// ==========================================
@Composable
fun AnimatedQuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minQuantity: Int = 0,
    maxQuantity: Int = 99
) {
    val haptics = rememberMotionHaptic()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ZeroPrimary,
        shadowElevation = 2.dp,
        modifier = modifier.height(34.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = {
                    if (quantity > minQuantity) {
                        haptics.light()
                        onQuantityChange(quantity - 1)
                    }
                },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (quantity == 1 && minQuantity == 0) Icons.Default.DeleteOutline else Icons.Default.Remove,
                    contentDescription = "Decrease",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            AnimatedContent(
                targetState = quantity,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
                    } else {
                        slideInVertically { -it } + fadeIn() togetherWith slideOutVertically { it } + fadeOut()
                    }
                },
                label = "qty_num"
            ) { num ->
                Text(
                    text = "$num",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            IconButton(
                onClick = {
                    if (quantity < maxQuantity) {
                        haptics.light()
                        onQuantityChange(quantity + 1)
                    }
                },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// 2. COUPON CARD & SELECTOR
// ==========================================
@Composable
fun CouponCard(
    code: String,
    discountText: String,
    description: String,
    isApplied: Boolean,
    onApplyToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberMotionHaptic()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isApplied) ZeroPrimary.copy(alpha = 0.08f) else ZeroCard,
        border = BorderStroke(1.dp, if (isApplied) ZeroPrimary else ZeroBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isApplied) ZeroPrimary else Color(0xFFF59E0B).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = "Coupon",
                        tint = if (isApplied) Color.White else Color(0xFFD97706),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = ZeroTextPrimary
                        )
                    )
                    Text(
                        text = "$discountText • $description",
                        fontSize = 12.sp,
                        color = ZeroTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            AnimatedButton(
                text = if (isApplied) "Applied ✓" else "Apply",
                onClick = {
                    haptics.success()
                    onApplyToggle()
                },
                variant = if (isApplied) ButtonVariant.Secondary else ButtonVariant.Primary,
                modifier = Modifier.height(34.dp)
            )
        }
    }
}

// ==========================================
// 3. WALLET & REWARDS CARD
// ==========================================
@Composable
fun WalletCard(
    balance: Double,
    isUsed: Boolean,
    onToggleUse: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberMotionHaptic()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ZeroCard,
        border = BorderStroke(1.dp, if (isUsed) ZeroPrimary else ZeroBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ZeroPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = ZeroPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "ZeroWait Pay Balance",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ZeroTextPrimary
                        )
                    )
                    Text(
                        text = "Available: ₹${balance.toInt()}",
                        fontSize = 12.sp,
                        color = ZeroTextSecondary
                    )
                }
            }

            Switch(
                checked = isUsed,
                onCheckedChange = {
                    haptics.toggle()
                    onToggleUse(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ZeroPrimary
                )
            )
        }
    }
}

// ==========================================
// 4. ANIMATED PRICE BREAKDOWN
// ==========================================
@Composable
fun AnimatedPriceBreakdown(
    itemTotal: Double,
    deliveryFee: Double,
    taxes: Double,
    discount: Double,
    grandTotal: Double,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ZeroCard,
        border = BorderStroke(1.dp, ZeroBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Bill Details",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ZeroTextPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            PriceRow(label = "Item Total", amount = "₹${itemTotal.toInt()}")
            PriceRow(label = "Delivery Partner Fee", amount = if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}", isHighlight = deliveryFee == 0.0)
            PriceRow(label = "Taxes & Packaging Charges", amount = "₹${taxes.toInt()}")

            if (discount > 0) {
                PriceRow(label = "Discount Savings", amount = "-₹${discount.toInt()}", isDiscount = true)
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = ZeroBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "To Pay",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = ZeroTextPrimary
                    )
                )

                AnimatedContent(
                    targetState = grandTotal,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "total_anim"
                ) { total ->
                    Text(
                        text = "₹${total.toInt()}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = ZeroPrimary
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceRow(
    label: String,
    amount: String,
    isDiscount: Boolean = false,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = ZeroTextSecondary
        )
        Text(
            text = amount,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                isDiscount -> Color(0xFF10B981)
                isHighlight -> Color(0xFF10B981)
                else -> ZeroTextPrimary
            }
        )
    }
}

// ==========================================
// 5. PAYMENT SELECTOR & CARD
// ==========================================
data class PaymentMethodItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isRecommended: Boolean = false
)

@Composable
fun PaymentSelector(
    methods: List<PaymentMethodItem>,
    selectedId: String,
    onSelect: (PaymentMethodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberMotionHaptic()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        methods.forEach { method ->
            val isSelected = method.id == selectedId

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) ZeroPrimary.copy(alpha = 0.08f) else ZeroCard,
                border = BorderStroke(1.dp, if (isSelected) ZeroPrimary else ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .pressAnimation {
                        haptics.selection()
                        onSelect(method)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = {
                            haptics.selection()
                            onSelect(method)
                        },
                        colors = RadioButtonDefaults.colors(selectedColor = ZeroPrimary)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = method.icon,
                        contentDescription = method.title,
                        tint = if (isSelected) ZeroPrimary else ZeroTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = method.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ZeroTextPrimary
                            )

                            if (method.isRecommended) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF10B981).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "FASTEST",
                                        color = Color(0xFF059669),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = method.subtitle,
                            fontSize = 12.sp,
                            color = ZeroTextSecondary
                        )
                    }
                }
            }
        }
    }
}
