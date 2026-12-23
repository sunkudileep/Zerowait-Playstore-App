package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.Coupon
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersScreen(
    viewModel: ZeroViewModel,
    modifier: Modifier = Modifier
) {
    val selectedCoupon by viewModel.selectedCoupon.collectAsState()
    var showAppliedToast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(showAppliedToast) {
        if (showAppliedToast != null) {
            kotlinx.coroutines.delay(2000)
            showAppliedToast = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exclusive Offers", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground),
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = 90.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Referral promotional banner card
                item {
                    GlassmorphicCard(
                        modifier = Modifier.fillMaxWidth(),
                        glowEffect = true
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1.3f)) {
                                Text("REFER A FRIEND", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("GET ₹500 IN WALLET", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Earn bonus credits when they make their first order of ₹300+", color = ZeroTextSecondary, fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                            IconButton(
                                onClick = {},
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ZeroCardSecondary)
                                    .size(44.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = ZeroPrimary)
                            }
                        }
                    }
                }

                // Active Coupon Codes list
                item {
                    Text("Promo Coupon Discounts", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                items(Coupon.ALL) { coupon ->
                    val isApplied = selectedCoupon?.code == coupon.code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ZeroCard)
                            .border(1.dp, if (isApplied) ZeroPrimary else ZeroBorder, RoundedCornerShape(20.dp))
                            .clickable {
                                viewModel.applyCoupon(coupon)
                                showAppliedToast = "Applied ${coupon.code}!"
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocalOffer, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = coupon.code,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                if (isApplied) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                text = coupon.desc,
                                color = ZeroTextSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        // Code pill badge action button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isApplied) ZeroPrimary else ZeroCardSecondary)
                                .clickable {
                                    viewModel.applyCoupon(coupon)
                                    showAppliedToast = "Applied ${coupon.code}!"
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isApplied) "Applied" else "Apply",
                                color = if (isApplied) Color.Black else ZeroPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Festival cashback information cards
                item {
                    Text("Cashback & Wallet Deals", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CashbackDealItem(title = "Get 10% cash bonus on Razorpay", desc = "Add money to wallet via Netbanking, GPay or Cards and secure 10% instant cashback up to ₹150.")
                        CashbackDealItem(title = "Free Delivery on orders above ₹500", desc = "Order any high-prep gourmet dish above ₹500 to auto-apply complimentary ZeroWait priority transit.")
                    }
                }
            }

            // Quick floating feedback toast
            AnimatedVisibility(
                visible = showAppliedToast != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 40 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { 40 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZeroPrimary)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(text = showAppliedToast ?: "", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun CashbackDealItem(
    title: String,
    desc: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZeroCard)
            .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(ZeroPrimary.copy(alpha = 0.15f))
                .size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("⚡", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(desc, color = ZeroTextSecondary, fontSize = 15.sp, lineHeight = 15.sp)
        }
    }
}
