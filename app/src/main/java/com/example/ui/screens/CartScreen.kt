package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CartItemEntity
import com.example.viewmodel.Coupon
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroButton
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: ZeroViewModel,
    onNavigateToCheckout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val walletBalance by viewModel.walletBalance.collectAsState()
    val selectedCoupon by viewModel.selectedCoupon.collectAsState()
    val riderTip by viewModel.riderTip.collectAsState()

    var useWalletFunds by remember { mutableStateOf(false) }
    var showCouponSelector by remember { mutableStateOf(false) }

    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryFee = if (selectedCoupon?.code == "SUPERFREE") 0.0 else 2.00
    val platformFee = 1.00
    val packagingFee = 0.50
    val taxRate = 0.08 // 8%
    val taxAmount = subtotal * taxRate

    val couponDiscount = selectedCoupon?.let { coupon ->
        if (coupon.isPercentage) (subtotal * (coupon.amount / 100.0)) else coupon.amount
    } ?: 0.0

    val originalTotal = subtotal + deliveryFee + platformFee + packagingFee + taxAmount + riderTip - couponDiscount
    val finalTotal = if (useWalletFunds) {
        (originalTotal - walletBalance).coerceAtLeast(0.0)
    } else {
        originalTotal.coerceAtLeast(0.0)
    }
    val walletSavings = if (useWalletFunds) {
        originalTotal.coerceAtMost(walletBalance)
    } else {
        0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZeroWait Cart", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ZeroTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground),
                modifier = Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    color = ZeroCard,
                    border = BorderStroke(1.dp, ZeroBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("GRAND TOTAL", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = finalTotal.toInr(),
                                        color = ZeroPrimary,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (useWalletFunds && walletSavings > 0.0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "(Saved ${walletSavings.toInr()} via Wallet)",
                                            color = ZeroTextSecondary,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }

                            ZeroButton(
                                text = "Proceed to Pay",
                                onClick = onNavigateToCheckout,
                                icon = Icons.Default.Payment,
                                tag = "cart_checkout_btn"
                            )
                        }
                    }
                }
            }
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = ZeroBorder,
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Your Cart is Starving",
                        color = ZeroTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Fill it with the fastest culinary delights around and experience zero waiting.",
                        color = ZeroTextSecondary,
                        fontSize = 14.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    ZeroButton(
                        text = "Explore Restaurants",
                        onClick = onBack,
                        tag = "empty_cart_explore_btn"
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Restaurant Title
                item {
                    val restaurantName = cartItems.firstOrNull()?.restaurantName ?: "Gourmet Kitchen"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = restaurantName,
                            color = ZeroTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Food Items List
                items(cartItems, key = { it.itemId }) { item ->
                    CartItemRow(
                        item = item,
                        onIncrease = { viewModel.increaseCartItemQuantity(item) },
                        onDecrease = { viewModel.decreaseCartItemQuantity(item) },
                        onRemove = { viewModel.removeCartItem(item) }
                    )
                }

                // Promo Coupon Code Application Bar
                item {
                    Text("Deals & Benefits", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ZeroCard)
                            .border(1.dp, if (selectedCoupon != null) ZeroPrimary else ZeroBorder, RoundedCornerShape(16.dp))
                            .clickable { showCouponSelector = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = selectedCoupon?.let { "Code Applied: ${it.code}" } ?: "Apply Promo Coupon Code",
                                    color = ZeroTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedCoupon?.desc ?: "Unlock massive savings & free deliveries",
                                    color = ZeroTextSecondary,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = if (selectedCoupon != null) Icons.Default.CheckCircle else Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (selectedCoupon != null) ZeroPrimary else ZeroTextSecondary
                        )
                    }
                }

                // Rider Tip Bar
                item {
                    Text("Support Your Rider", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                        Text("ZeroWait delivery speed requires premium athletic riding. Tip them well!", color = ZeroTextSecondary, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val tips = listOf(0.0 to "None", 20.0 to "+₹20", 30.0 to "+₹30", 50.0 to "+₹50")
                            tips.forEach { (amt, label) ->
                                val isSelected = riderTip == amt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) ZeroPrimary else ZeroCardSecondary)
                                        .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(12.dp))
                                        .clickable { viewModel.setRiderTip(amt) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.Black else ZeroTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Digital Wallet Deduction Switch
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ZeroCard)
                            .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Deduct from Wallet", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Balance: ${walletBalance.toInr()}", color = ZeroTextSecondary, fontSize = 14.sp)
                            }
                        }

                        Switch(
                            checked = useWalletFunds,
                            onCheckedChange = { useWalletFunds = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = ZeroPrimary,
                                uncheckedThumbColor = ZeroTextSecondary,
                                uncheckedTrackColor = ZeroCardSecondary
                            )
                        )
                    }
                }

                // Bill Glassmorphic Card
                item {
                    Text("Order Summary", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text(subtotal.toInr(), color = ZeroTextPrimary, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery Charges", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text(
                                text = if (deliveryFee == 0.0) "FREE" else deliveryFee.toInr(),
                                color = if (deliveryFee == 0.0) ZeroPrimary else ZeroTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = if (deliveryFee == 0.0) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Taxes (8%)", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text(taxAmount.toInr(), color = ZeroTextPrimary, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Platform & Packaging Fee", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text((platformFee + packagingFee).toInr(), color = ZeroTextPrimary, fontSize = 15.sp)
                        }

                        if (selectedCoupon != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coupon Discount", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("-${couponDiscount.toInr()}", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (riderTip > 0.0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Rider Tip", color = ZeroPrimary, fontSize = 15.sp)
                                Text("+${riderTip.toInr()}", color = ZeroTextPrimary, fontSize = 15.sp)
                            }
                        }

                        if (useWalletFunds && walletSavings > 0.0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Wallet Deduction", color = ZeroTextSecondary, fontSize = 15.sp)
                                Text("-${walletSavings.toInr()}", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = ZeroBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Total Out-of-pocket", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(finalTotal.toInr(), color = ZeroPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Coupon Code Selector Dialog Modal
        if (showCouponSelector) {
            AlertDialog(
                onDismissRequest = { showCouponSelector = false },
                title = { Text("Available Coupons", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        for (coupon in Coupon.ALL) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ZeroCardSecondary)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.applyCoupon(coupon)
                                        showCouponSelector = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(coupon.code, color = ZeroPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(coupon.desc, color = ZeroTextSecondary, fontSize = 15.sp)
                                }
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = ZeroPrimary)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.applyCoupon(null)
                        showCouponSelector = false
                    }) {
                        Text("Remove Active Coupon", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItemEntity,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ZeroCard)
            .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.2f)) {
            Text(
                text = item.name,
                color = ZeroTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            if (item.customization.isNotBlank()) {
                Text(
                    text = item.customization,
                    color = ZeroPrimary,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = (item.price * item.quantity).toInr(),
                color = ZeroPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(0.8f)
        ) {
            // Quantity buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZeroCardSecondary)
                    .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                    .height(32.dp)
                    .padding(horizontal = 4.dp)
            ) {
                IconButton(onClick = onDecrease, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                }
                Text(
                    text = item.quantity.toString(),
                    color = ZeroTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                IconButton(onClick = onIncrease, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Delete bin button
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ZeroCardSecondary)
                    .size(32.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
            }
        }
    }
}
