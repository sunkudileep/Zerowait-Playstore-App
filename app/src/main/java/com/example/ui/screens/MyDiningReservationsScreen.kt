package com.example.ui.screens

import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DiningReservationEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MyDiningReservationsView(
    viewModel: ZeroViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val reservations by viewModel.diningReservations.collectAsStateWithLifecycle(initialValue = emptyList())
    
    var selectedTab by remember { mutableStateOf("Upcoming") } // "Upcoming", "Completed", "Cancelled", "Past"
    
    // Popup states
    var activeDetailsReservation by remember { mutableStateOf<DiningReservationEntity?>(null) }
    var trackingReservation by remember { mutableStateOf<DiningReservationEntity?>(null) }
    var modifyingReservation by remember { mutableStateOf<DiningReservationEntity?>(null) }
    var cancelPromptReservation by remember { mutableStateOf<DiningReservationEntity?>(null) }
    
    // Filter logic
    val filteredList = remember(reservations, selectedTab) {
        reservations.filter { res ->
            when (selectedTab) {
                "Upcoming" -> res.status == "BOOKING_CONFIRMED" || res.status == "TABLE_READY" || res.status == "TABLE_PREPARED" || res.status == "FOOD_BEING_PREPARED" || res.status == "FOOD_SERVED"
                "Completed" -> res.status == "DINING_COMPLETED"
                "Cancelled" -> res.status == "CANCELLED"
                else -> res.status == "CUSTOMER_CHECKED_IN" || res.status == "SEATED"
            }
        }.sortedByDescending { it.timestamp }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZeroBackground)
    ) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ZeroCard)
                    .border(1.dp, ZeroBorder, CircleShape)
                    .testTag("my_reservations_back")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ZeroTextPrimary
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "My Dining Bookings ⚡",
                color = ZeroTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )

            // Seed button as a fallback
            IconButton(
                onClick = {
                    viewModel.seedDemoReservations()
                    Toast.makeText(context, "Demo reservations seeded successfully!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ZeroCard)
                    .border(1.dp, ZeroBorder, CircleShape)
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = "Seed data", tint = ZeroPrimary)
            }
        }

        // Tabs switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .background(ZeroCard, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val tabs = listOf("Upcoming", "Waitlist", "Past", "Completed", "Cancelled")
            tabs.forEach { tab ->
                val active = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) ZeroPrimary else Color.Transparent)
                        .clickable { selectedTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (active) Color.Black else Color.Gray,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // List
        if (selectedTab == "Waitlist") {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                item {
                    var waitlistPosition by remember { mutableStateOf(3) }
                    var hasCheckedIn by remember { mutableStateOf(false) }
                    var preOrderedFood by remember { mutableStateOf(false) }
                    var hasCancelled by remember { mutableStateOf(false) }

                    if (!hasCancelled) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Burger Lab Gourmet", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text("Waitlist Spot #$waitlistPosition Active", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ZeroPrimary.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Est. Wait: ${waitlistPosition * 4}m", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider(color = ZeroBorder, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { hasCheckedIn = !hasCheckedIn },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (hasCheckedIn) Color(0xFF10B981) else ZeroPrimary,
                                            contentColor = Color.Black
                                        ),
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        Icon(if (hasCheckedIn) Icons.Default.CheckCircle else Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (hasCheckedIn) "Arrived" else "Check In", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { preOrderedFood = !preOrderedFood },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (preOrderedFood) ZeroPrimary.copy(alpha = 0.2f) else ZeroCardSecondary,
                                            contentColor = if (preOrderedFood) ZeroPrimary else ZeroTextPrimary
                                        ),
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Icon(Icons.Default.Fastfood, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (preOrderedFood) "Food Pre-ordered 🍔" else "Pre-order Menu", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }

                                    IconButton(
                                        onClick = { hasCancelled = true },
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Red.copy(alpha = 0.15f))
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Cancel Waitlist", tint = Color.Red)
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Waitlist reservation cancelled.", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                    }
                }

                item {
                    Text("Hourly Wait Time predictions 📊", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Live traffic analytics & peak queue durations", color = ZeroTextSecondary, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(14.dp))

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Queue Durations by Hour", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))

                            val peakHours = listOf(
                                "5 PM" to 10,
                                "6 PM" to 22,
                                "7 PM" to 45,
                                "8 PM" to 58,
                                "9 PM" to 32,
                                "10 PM" to 15
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                peakHours.forEach { (hour, duration) ->
                                    val barHeight = (duration.toFloat() / 60f * 100).dp
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("${duration}m", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height(barHeight)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(if (duration > 40) Color.Red else ZeroPrimary)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(hour, color = ZeroTextSecondary, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (filteredList.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = ZeroBorder,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No $selectedTab reservations found!",
                    color = ZeroTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Book a zero-waiting table at nearby premium restaurants or seed demo reservations above.",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredList, key = { it.reservationId }) { res ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            // Row with Title & Status
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = res.restaurantName,
                                    color = ZeroTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                // Status badge
                                val (statusColor, statusText) = when (res.status) {
                                    "BOOKING_CONFIRMED" -> Color(0xFF66D13D) to "CONFIRMED"
                                    "TABLE_PREPARED" -> Color(0xFFE5A93B) to "PREPARING"
                                    "TABLE_READY" -> Color(0xFF00C853) to "TABLE READY"
                                    "CUSTOMER_CHECKED_IN" -> Color(0xFF00ADB5) to "OCCUPIED"
                                    "DINING_COMPLETED" -> Color.Gray to "COMPLETED"
                                    "CANCELLED" -> Color(0xFFFF4D4D) to "CANCELLED"
                                    else -> ZeroPrimary to res.status
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(statusColor.copy(alpha = 0.15f))
                                        .border(1.dp, statusColor, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = statusText,
                                        color = statusColor,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = ZeroBorder)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Details Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Schedule", color = ZeroTextSecondary, fontSize = 15.sp)
                                    Text("${res.date}, ${res.time}", color = Color.LightGray, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Seating", color = ZeroTextSecondary, fontSize = 15.sp)
                                    Text(res.seatingPreference, color = Color.LightGray, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Guests", color = ZeroTextSecondary, fontSize = 15.sp)
                                    Text("${res.guestsCount} Pax", color = Color.LightGray, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Payment", color = ZeroTextSecondary, fontSize = 15.sp)
                                    Text(
                                        text = if (res.preOrderAmount > 0) "₹${(res.preOrderAmount + 50).toInt()} • ${res.paymentStatus}" else "₹50 Fee Paid",
                                        color = if (res.paymentStatus == "PAID") ZeroPrimary else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (res.preOrderSummary.isNotEmpty() && res.preOrderSummary != "Table Seating Only") {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Pre-order Meals", color = ZeroTextSecondary, fontSize = 15.sp)
                                        Text(res.preOrderSummary, color = ZeroTextSecondary, fontSize = 15.sp, maxLines = 1, modifier = Modifier.widthIn(max = 140.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(color = ZeroBorder)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Interactive Buttons Row based on tab
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedTab == "Upcoming") {
                                    // Live tracker/status
                                    Button(
                                        onClick = { trackingReservation = res },
                                        colors = ButtonDefaults.buttonColors(containerColor = ZeroCardSecondary, contentColor = ZeroPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Icon(Icons.Default.QueryStats, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Track", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // View QR Pass
                                    Button(
                                        onClick = { activeDetailsReservation = res },
                                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1.2f).height(38.dp)
                                    ) {
                                        Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("QR Ticket", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Actions Menu popup trigger
                                    IconButton(
                                        onClick = { modifyingReservation = res },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ZeroCardSecondary)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(10.dp))
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit booking", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                    }

                                    IconButton(
                                        onClick = { cancelPromptReservation = res },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ZeroCardSecondary)
                                            .border(1.dp, Color(0xFFFF4D4D).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Cancel booking", tint = Color(0xFFFF4D4D), modifier = Modifier.size(16.dp))
                                    }
                                } else {
                                    // Rebook button
                                    Button(
                                        onClick = {
                                            // Rebook triggers direct notification and adds new booking instantly
                                            Toast.makeText(context, "Rebooking table at ${res.restaurantName}...", Toast.LENGTH_SHORT).show()
                                            viewModel.reserveTable(
                                                restaurantId = res.restaurantId,
                                                restaurantName = res.restaurantName,
                                                imageUrl = res.imageUrl,
                                                date = "Today",
                                                time = "08:30 PM",
                                                guestsCount = res.guestsCount,
                                                seatingPreference = res.seatingPreference,
                                                specialOccasion = "Casual Seating",
                                                specialNotes = "Rebooked previous order."
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Rebook Table Instantly", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Details Pass modal Dialog
    activeDetailsReservation?.let { res ->
        Dialog(onDismissRequest = { activeDetailsReservation = null }) {
            Surface(
                color = ZeroCardSecondary,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = res.restaurantName,
                        color = ZeroTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Reservation Pass ID: ${res.reservationId}",
                        color = ZeroPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )

                    Divider(color = ZeroBorder)

                    Spacer(modifier = Modifier.height(16.dp))

                    // QR representation
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(35f, 35f))
                            drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(w - 35f, 0f), size = androidx.compose.ui.geometry.Size(35f, 35f))
                            drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(0f, h - 35f), size = androidx.compose.ui.geometry.Size(35f, 35f))
                            
                            for (i in 0..10) {
                                for (j in 0..10) {
                                    if ((i + j) % 2 == 1 && (i > 2 || j > 2) && (i < 8 || j < 8)) {
                                        drawRect(
                                            Color.Black,
                                            topLeft = androidx.compose.ui.geometry.Offset(i * (w / 10), j * (h / 10)),
                                            size = androidx.compose.ui.geometry.Size(12f, 12f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Table QR Pass",
                        color = ZeroTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Walk in, scan at host counter, go to table ${res.reservationId.takeLast(3).uppercase()} instantly.",
                        color = ZeroTextSecondary,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = ZeroBorder)
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Guests", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text("${res.guestsCount} Pax", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Schedule", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text("${res.date}, ${res.time}", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Payment", color = ZeroTextSecondary, fontSize = 15.sp)
                            Text("${res.paymentStatus} (${res.paymentMethod})", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        if (res.specialNotes.isNotEmpty()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Requests", color = ZeroTextSecondary, fontSize = 15.sp)
                                Text(res.specialNotes, color = ZeroTextPrimary, fontSize = 15.sp, maxLines = 1)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { activeDetailsReservation = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Dismiss Pass", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Tracking progress timeline status Dialog
    trackingReservation?.let { res ->
        Dialog(onDismissRequest = { trackingReservation = null }) {
            Surface(
                color = ZeroCardSecondary,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Live Booking Timeline",
                        color = ZeroPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tracking Table & Kitchen updates in real-time.",
                        color = ZeroTextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    val trackingSteps = listOf(
                        "Booking Confirmed" to "Seating secured & priority queue locked.",
                        "Table Preparation" to "Table layout, sanitization & setup in progress.",
                        "Table Ready" to "Freshly prepared. Awaiting guest arrival.",
                        "Food Prep in Progress" to "Chef is cooking your pre-ordered appetizers.",
                        "Food Plated" to "Appetizers plated hot. Service ready."
                    )

                    // Current simulation index mapping
                    val activeIndex = when (res.status) {
                        "BOOKING_CONFIRMED" -> 0
                        "TABLE_PREPARED" -> 1
                        "TABLE_READY" -> 2
                        "FOOD_BEING_PREPARED" -> 3
                        "FOOD_SERVED" -> 4
                        else -> 2
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        trackingSteps.forEachIndexed { idx, step ->
                            val done = idx <= activeIndex
                            Row(verticalAlignment = Alignment.Top) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (done) ZeroPrimary else ZeroCard)
                                            .border(1.dp, if (done) ZeroPrimary else ZeroBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (done) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                                        }
                                    }
                                    if (idx < trackingSteps.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .width(1.5.dp)
                                                .height(30.dp)
                                                .background(if (idx < activeIndex) ZeroPrimary else ZeroBorder)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = step.first,
                                        color = if (done) Color.White else Color.Gray,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = step.second,
                                        color = ZeroTextSecondary,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { trackingReservation = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("Close Tracker", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Modifying guest count Dialog
    modifyingReservation?.let { res ->
        var newCount by remember { mutableStateOf(res.guestsCount) }
        Dialog(onDismissRequest = { modifyingReservation = null }) {
            Surface(
                color = ZeroCardSecondary,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth()
                ) {
                    Text("Modify Reservation Seating", color = ZeroPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Update guest requirements for ${res.restaurantName}.", color = ZeroTextSecondary, fontSize = 15.sp, modifier = Modifier.padding(bottom = 16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Guests (Pax)", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (newCount > 1) newCount-- }, modifier = Modifier.background(ZeroCard, CircleShape).size(36.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = null, tint = ZeroTextPrimary)
                            }
                            Text("$newCount", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp))
                            IconButton(onClick = { newCount++ }, modifier = Modifier.background(ZeroCard, CircleShape).size(36.dp)) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = ZeroTextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { modifyingReservation = null },
                            border = BorderStroke(1.dp, ZeroBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = ZeroTextPrimary)
                        }
                        Button(
                            onClick = {
                                viewModel.updateDiningReservationGuests(res.reservationId, newCount)
                                modifyingReservation = null
                                Toast.makeText(context, "✓ Seating guests modified successfully!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Cancellation Prompts dialog
    cancelPromptReservation?.let { res ->
        Dialog(onDismissRequest = { cancelPromptReservation = null }) {
            Surface(
                color = ZeroCardSecondary,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth()
                ) {
                    Text("Cancel Priority Table?", color = Color(0xFFFF4D4D), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Are you sure you want to cancel this reservation at ${res.restaurantName}? This will unlock the table immediately for other diners.", color = ZeroTextSecondary, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { cancelPromptReservation = null },
                            border = BorderStroke(1.dp, ZeroBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("No, Keep", color = ZeroTextPrimary)
                        }
                        Button(
                            onClick = {
                                viewModel.cancelDiningReservation(res.reservationId)
                                cancelPromptReservation = null
                                Toast.makeText(context, "❌ Reservation cancelled", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D4D), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel Table", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
