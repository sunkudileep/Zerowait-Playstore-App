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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AddressEntity
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroButton
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: ZeroViewModel,
    onNavigateToTracking: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val addresses by viewModel.addresses.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val selectedCoupon by viewModel.selectedCoupon.collectAsState()
    val riderTip by viewModel.riderTip.collectAsState()
    val savedCards by viewModel.savedCards.collectAsState()

    var selectedAddressId by remember { mutableStateOf<Int?>(null) }
    var selectedPaymentMethod by remember { mutableStateOf("Google Pay") }
    var contactlessDelivery by remember { mutableStateOf(true) }
    var deliveryInstructions by remember { mutableStateOf("Leave at front door.") }

    var showAddAddressDialog by remember { mutableStateOf(false) }
    var newAddressType by remember { mutableStateOf("Home") }
    var newAddressLine by remember { mutableStateOf("") }

    // Derive totals
    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryFee = if (selectedCoupon?.code == "SUPERFREE") 0.0 else 2.00
    val totalAmount = subtotal + deliveryFee + 1.50 + riderTip - (selectedCoupon?.amount ?: 0.0)

    LaunchedEffect(addresses, savedCards) {
        if (selectedAddressId == null) {
            selectedAddressId = addresses.find { it.isDefault }?.id ?: addresses.firstOrNull()?.id
        }
        if (selectedPaymentMethod == "Google Pay" && savedCards.isNotEmpty()) {
            selectedPaymentMethod = savedCards.first()
        }
    }

    val chosenAddress = addresses.find { it.id == selectedAddressId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complete Order", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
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
            Surface(
                color = ZeroCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL AMOUNT", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = totalAmount.coerceAtLeast(0.0).toInr(),
                            color = ZeroPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    ZeroButton(
                        text = "Place Order",
                        onClick = {
                            val addrText = chosenAddress?.addressLine ?: "Guest Address Line"
                            viewModel.placeOrder(addrText)
                            onNavigateToTracking()
                        },
                        icon = Icons.Default.CheckCircle,
                        tag = "checkout_place_order_btn",
                        enabled = selectedAddressId != null
                    )
                }
            }
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // "Instant Zero-Wait Fast Pass Checkout" banner/button
            val defaultAddress = addresses.find { it.isDefault } ?: addresses.firstOrNull()
            val defaultCard = savedCards.firstOrNull()
            if (defaultAddress != null && defaultCard != null) {
                item {
                    GlassmorphicCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedAddressId = defaultAddress.id
                                selectedPaymentMethod = defaultCard
                                val addrText = defaultAddress.addressLine
                                viewModel.placeOrder(addrText)
                                onNavigateToTracking()
                            }
                            .testTag("fast_pass_checkout_card"),
                        glowEffect = true
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Zero Wait Fast Pass",
                                tint = ZeroPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Zero-Wait 1-Click Fast Pass", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("Autofill with default Address & Card", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("${defaultAddress.type}: ${defaultAddress.addressLine.take(30)}... | $defaultCard", color = ZeroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    selectedAddressId = defaultAddress.id
                                    selectedPaymentMethod = defaultCard
                                    val addrText = defaultAddress.addressLine
                                    viewModel.placeOrder(addrText)
                                    onNavigateToTracking()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("fast_pass_instant_btn")
                            ) {
                                Text("Instant", color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Address Selector block
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Delivery Address", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showAddAddressDialog = true }) {
                        Text("+ Add New", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                addresses.forEach { addr ->
                    val isSelected = addr.id == selectedAddressId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) ZeroPrimary.copy(alpha = 0.08f) else ZeroCard)
                            .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(16.dp))
                            .clickable { selectedAddressId = addr.id }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedAddressId = addr.id },
                            colors = RadioButtonDefaults.colors(selectedColor = ZeroPrimary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(addr.type, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(addr.addressLine, color = ZeroTextSecondary, fontSize = 14.sp, maxLines = 1)
                        }
                        Icon(
                            imageVector = when (addr.type) {
                                "Home" -> Icons.Default.Home
                                "Work" -> Icons.Default.Work
                                else -> Icons.Default.LocationOn
                            },
                            contentDescription = null,
                            tint = if (isSelected) ZeroPrimary else ZeroTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Contactless & Instruction Option Card
            item {
                Text("Delivery Instructions", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.5f)) {
                            Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Contactless Delivery", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Rider will drop off and ring bell", color = ZeroTextSecondary, fontSize = 15.sp)
                            }
                        }
                        Checkbox(
                            checked = contactlessDelivery,
                            onCheckedChange = { contactlessDelivery = it },
                            colors = CheckboxDefaults.colors(checkedColor = ZeroPrimary, checkmarkColor = Color.Black)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Drop-off instructions", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ZeroTextField(
                        value = deliveryInstructions,
                        onValueChange = { deliveryInstructions = it },
                        placeholder = "e.g., Ring bell, leave near gate..."
                    )
                }
            }

            // Payment Options list
            item {
                Text("Select Payment Method", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                val paymentMethods = mutableListOf(
                    "Google Pay" to Icons.Default.Payment,
                    "PhonePe / UPI" to Icons.Default.QrCode
                )
                
                // Fetch saved payment cards from Supabase remote storage
                savedCards.forEach { card ->
                    paymentMethods.add(card to Icons.Default.CreditCard)
                }
                
                paymentMethods.add("Cash on Delivery" to Icons.Default.Payments)

                paymentMethods.forEach { (methodName, icon) ->
                    val isSelected = selectedPaymentMethod == methodName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ZeroCard)
                            .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(16.dp))
                            .clickable { selectedPaymentMethod = methodName }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedPaymentMethod = methodName },
                            colors = RadioButtonDefaults.colors(selectedColor = ZeroPrimary)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(imageVector = icon, contentDescription = null, tint = if (isSelected) ZeroPrimary else ZeroTextSecondary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(methodName, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            // ETA Summary Card
            item {
                GlassmorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowEffect = true
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Estimated Delivery Time", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Fast Lane: 15-22 Mins Guaranteed", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Add Address Dialog Modal
        if (showAddAddressDialog) {
            AlertDialog(
                onDismissRequest = { showAddAddressDialog = false },
                title = { Text("Add Delivery Location", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Address Tag", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Home", "Work", "Other").forEach { tag ->
                                val isSelected = newAddressType == tag
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) ZeroPrimary else ZeroCardSecondary)
                                        .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(10.dp))
                                        .clickable { newAddressType = tag }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tag, color = if (isSelected) Color.Black else ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Full Address Line", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        ZeroTextField(
                            value = newAddressLine,
                            onValueChange = { newAddressLine = it },
                            placeholder = "Flat No, Building Name, Street..."
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newAddressLine.isNotBlank()) {
                                viewModel.addAddress(newAddressType, newAddressLine)
                            }
                            showAddAddressDialog = false
                            newAddressLine = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                    ) {
                        Text("Save Location")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddAddressDialog = false }) {
                        Text("Cancel", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}
