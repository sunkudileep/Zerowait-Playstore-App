package com.example.ui.screens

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroButton
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    viewModel: ZeroViewModel,
    onNavigateToTracking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pastOrders by viewModel.pastOrders.collectAsState()
    val activeOrder by viewModel.activeOrder.collectAsState()

    var showRatingDialog by remember { mutableStateOf(false) }
    var ratingStars by remember { mutableStateOf(5) }
    var ratedOrderName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Orders", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground),
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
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
            // Ongoing Active Deliveries
            activeOrder?.let { active ->
                item {
                    Text("Ongoing Active Delivery", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = ZeroCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ZeroPrimary, RoundedCornerShape(24.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(active.restaurantName, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ZeroPrimary.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(active.status, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(active.itemsSummary, color = ZeroTextSecondary, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(16.dp))

                            val statusIndex = when (active.status) {
                                "CONFIRMED" -> 0
                                "PREPARING" -> 1
                                "PICKED_UP", "ON_THE_WAY" -> 2
                                "DELIVERED" -> 3
                                else -> 0
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Delivery Progress Timeline",
                                    color = ZeroTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val statuses = listOf("Confirmed", "Preparing", "On the Way", "Delivered")
                                    statuses.forEachIndexed { index, title ->
                                        val isActive = index <= statusIndex
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(if (isActive) ZeroPrimary else ZeroBorder)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = title,
                                                color = if (isActive) ZeroPrimary else ZeroTextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                ZeroButton(
                                    text = "Track on Live Map",
                                    onClick = onNavigateToTracking,
                                    icon = Icons.Default.Map,
                                    modifier = Modifier.fillMaxWidth(),
                                    tag = "order_active_track_btn"
                                )
                            }
                        }
                    }
                }
            }

            // Past Orders History Header
            item {
                Text("Past Orders History", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            if (pastOrders.isEmpty() && activeOrder == null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = ZeroBorder, modifier = Modifier.size(72.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No orders placed yet.", color = ZeroTextSecondary, fontSize = 14.sp)
                    }
                }
            } else {
                items(pastOrders, key = { it.orderId }) { order ->
                    PastOrderRow(
                        order = order,
                        onReorder = {
                            // Find matching restaurant and add its first item to cart as reorder helper
                            val matchedRest = viewModel.catalogRestaurants.find { it.name.contains(order.restaurantName, ignoreCase = true) }
                            if (matchedRest != null && matchedRest.menuItems.isNotEmpty()) {
                                viewModel.addToCart(matchedRest.menuItems.first(), matchedRest)
                            }
                        },
                        onRate = {
                            ratedOrderName = order.restaurantName
                            showRatingDialog = true
                        }
                    )
                }
            }
        }

        // Star Rating Dialog Modal
        if (showRatingDialog) {
            AlertDialog(
                onDismissRequest = { showRatingDialog = false },
                title = { Text("Rate $ratedOrderName", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("How was your gourmet experience? Let us know with zero wait feedback.", color = ZeroTextSecondary, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..5).forEach { star ->
                                val isSelected = star <= ratingStars
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFFE5A93B) else ZeroBorder,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { ratingStars = star }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showRatingDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                    ) {
                        Text("Submit Rating", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRatingDialog = false }) {
                        Text("Dismiss", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}

@Composable
fun PastOrderRow(
    order: OrderEntity,
    onReorder: () -> Unit,
    onRate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ZeroCard),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.restaurantName, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Total: " + order.totalAmount.toInr(), color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ZeroCardSecondary)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("DELIVERED", color = ZeroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(order.itemsSummary, color = ZeroTextSecondary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onRate,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ZeroTextPrimary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZeroBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Rate Experience", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onReorder,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reorder", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
