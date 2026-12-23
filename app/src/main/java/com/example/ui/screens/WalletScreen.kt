package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroButton
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: ZeroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val balance by viewModel.walletBalance.collectAsState()
    val transactions by viewModel.walletTransactions.collectAsState()

    var addAmountInput by remember { mutableStateOf("") }
    var showSuccessToast by remember { mutableStateOf(false) }

    LaunchedEffect(showSuccessToast) {
        if (showSuccessToast) {
            kotlinx.coroutines.delay(2000)
            showSuccessToast = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZeroWallet Portal", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ZeroTextPrimary)
                    }
                },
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
                    bottom = 40.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Large balance card
                item {
                    GlassmorphicCard(
                        modifier = Modifier.fillMaxWidth(),
                        glowEffect = true
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Wallet, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("CURRENT DIGITAL BALANCE", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = balance.toInr(),
                                color = ZeroTextPrimary,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                // Premium Wallet Benefits (Module 3)
                item {
                    Text("Digital Wallet Perks", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            val coins by viewModel.diningCoins.collectAsState()
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCard)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Dining Coins", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("$coins🪙", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item {
                            val cashback by viewModel.cashbackEarned.collectAsState()
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCard)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Icon(Icons.Default.Savings, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Cashback", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("₹$cashback", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item {
                            val referral by viewModel.referralEarnings.collectAsState()
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCard)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Icon(Icons.Default.GroupAdd, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Referrals", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("₹$referral", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item {
                            val promo by viewModel.promotionalCredits.collectAsState()
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCard)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Icon(Icons.Default.LocalActivity, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Promo Credits", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("₹$promo", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item {
                            val refunds by viewModel.refunds.collectAsState()
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCard)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Icon(Icons.Default.RotateLeft, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Refunds", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("₹$refunds", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Add balance panel
                item {
                    Text("Recharge Wallet via UPI", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                        ZeroTextField(
                            value = addAmountInput,
                            onValueChange = { addAmountInput = it },
                            placeholder = "Enter Amount (e.g., 50.00)",
                            tag = "wallet_recharge_input"
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Select Amounts Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("10", "25", "50", "100").forEach { num ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ZeroCardSecondary)
                                        .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                        .clickable { addAmountInput = num }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+$num", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        ZeroButton(
                            text = "Add Funds Instantly",
                            onClick = {
                                val amt = addAmountInput.toDoubleOrNull()
                                if (amt != null && amt > 0.0) {
                                    viewModel.addWalletFunds(amt)
                                    addAmountInput = ""
                                    showSuccessToast = true
                                }
                            },
                            icon = Icons.Default.Add,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "wallet_add_funds_btn"
                        )
                    }
                }

                // Recent Transactions List
                item {
                    Text("Transaction History", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                items(transactions) { tx ->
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
                        Column {
                            Text(tx.title, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(tx.date, color = ZeroTextSecondary, fontSize = 15.sp)
                        }

                        Text(
                            text = (if (tx.isCredit) "+" else "-") + tx.amount.toInr(),
                            color = if (tx.isCredit) ZeroPrimary else Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Success feedback toast
            AnimatedVisibility(
                visible = showSuccessToast,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZeroPrimary)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Recharge Successful!", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
