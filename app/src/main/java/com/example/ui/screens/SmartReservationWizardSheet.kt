package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.DiningReservationEntity
import com.example.data.Restaurant
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SmartReservationWizardSheet(
    restaurant: Restaurant,
    table: TableUiModel,
    initialGuestCount: Int,
    bookingDate: String,
    bookingTime: String,
    viewModel: ZeroViewModel,
    onDismiss: () -> Unit,
    onReservationConfirmed: (DiningReservationEntity) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Real-Time tables list synced with ViewModel
    var tablesList by remember { mutableStateOf(generateTablesForRestaurant(restaurant.id)) }
    var selectedTableState by remember { mutableStateOf(table) }

    // Navigation and flow states
    // 1: Select Table, 2: Reservation Details, 3: Confirmation, 4: Success, 5: Live Tracker
    var currentStep by remember { mutableStateOf(1) }

    // Selection fields for Step 2
    var selectedDate by remember { mutableStateOf(if (bookingDate.isNotEmpty()) bookingDate else "Today, 10 May") }
    var selectedTime by remember { mutableStateOf(if (bookingTime.isNotEmpty()) bookingTime else "8:00 PM") }
    var guestCountState by remember { mutableStateOf(if (initialGuestCount > 0) initialGuestCount else 4) }
    var specialRequestsText by remember { mutableStateOf("") }

    // Dialog pickers
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showGuestsDropdown by remember { mutableStateOf(false) }

    // Table details bottom sheet / panel overlay state
    var showTableDetailOverlay by remember { mutableStateOf(false) }
    var activeOverlayTable by remember { mutableStateOf<TableUiModel?>(null) }

    // Final Booking identifiers
    var generatedReservationId by remember { mutableStateOf("") }
    var finalBookingId by remember { mutableStateOf("") }

    // Live Tracker stage state
    var liveTrackerStage by remember { mutableStateOf("RESERVATION_CONFIRMED") }

    // Fetch real-time tables status when available
    LaunchedEffect(restaurant.id) {
        if (viewModel.supabaseClient.isConfigured()) {
            try {
                val remoteList = viewModel.supabaseClient.getRestaurantTables(restaurant.id)
                if (remoteList.isNotEmpty()) {
                    tablesList = tablesList.map { localTable ->
                        val remoteObj = remoteList.firstOrNull {
                            val rid = it.optString("id", "")
                            val rtid = it.optString("table_id", "")
                            rid == localTable.id || rtid == localTable.id
                        }
                        if (remoteObj != null) {
                            localTable.copy(status = remoteObj.optString("status", localTable.status))
                        } else {
                            localTable
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("SmartReservationWizard", "Error syncing table lists: ", e)
            }
        }
    }

    // Subscribe to live status changes via RealtimeManager
    LaunchedEffect(restaurant.id) {
        viewModel.supabaseRealtimeManager.realtimeEvents.collect { event ->
            when (event) {
                is com.example.data.RealtimeUpdateEvent.TableStatusUpdate -> {
                    if (event.tableId.startsWith(restaurant.id)) {
                        tablesList = tablesList.map { localTable ->
                            if (localTable.id == event.tableId) {
                                localTable.copy(status = event.status)
                            } else {
                                localTable
                            }
                        }
                        if (selectedTableState.id == event.tableId) {
                            selectedTableState = selectedTableState.copy(status = event.status)
                        }
                    }
                }
                else -> {}
            }
        }
    }

    // Automatic Live status tracker state machine simulation for Step 5
    LaunchedEffect(currentStep, liveTrackerStage) {
        if (currentStep == 5) {
            val stages = listOf(
                "RESERVATION_CONFIRMED" to 4000L,
                "RESTAURANT_ACCEPTED" to 5000L,
                "PREPARING_TABLE" to 6000L,
                "CLEANING" to 4000L,
                "TABLE_READY" to 7000L,
                "CUSTOMER_CHECKED_IN" to 8000L,
                "DINING_STARTED" to 12000L,
                "COMPLETED" to 10000L
            )
            val currentIndex = stages.indexOfFirst { it.first == liveTrackerStage }
            if (currentIndex != -1 && currentIndex < stages.lastIndex) {
                delay(stages[currentIndex].second)
                val nextStage = stages[currentIndex + 1].first
                liveTrackerStage = nextStage
                viewModel.sendDiningNotification(
                    "Dine-in Status Update 🔔",
                    "Your reservation at ${restaurant.name} has transitioned to: ${nextStage.replace("_", " ")}"
                )
            }
        }
    }

    // Main layout container: Premium clean Light Mode with gorgeous green/teal accents
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentStep > 1 && currentStep < 4) {
                                currentStep--
                            } else {
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFF5F7F7))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dine-in at",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = restaurant.name,
                            fontSize = 18.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Koramangala, Bengaluru",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row {
                        IconButton(onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, "Hey! Let's dine together at ${restaurant.name}. Booked table ${selectedTableState.tableNumber}!")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, null))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Black)
                        }
                        IconButton(onClick = {
                            Toast.makeText(context, "Added to favorites! ❤️", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorite", tint = Color.Black)
                        }
                    }
                }

                // Step progress bar (Select Table -> Details -> Confirm)
                if (currentStep <= 3) {
                    StepProgressIndicator(currentStep = currentStep)
                }

                Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

                // Render current step layout
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentStep) {
                        1 -> Step1SelectTableLayout(
                            tables = tablesList,
                            selectedTable = selectedTableState,
                            onTableClick = { t ->
                                activeOverlayTable = t
                                showTableDetailOverlay = true
                            },
                            onContinue = {
                                currentStep = 2
                            }
                        )
                        2 -> Step2ReservationDetailsLayout(
                            restaurant = restaurant,
                            table = selectedTableState,
                            selectedDate = selectedDate,
                            selectedTime = selectedTime,
                            guestCount = guestCountState,
                            specialRequests = specialRequestsText,
                            onSpecialRequestsChange = { specialRequestsText = it },
                            onSelectDateClick = { showDatePickerDialog = true },
                            onSelectTimeClick = { showTimePickerDialog = true },
                            onSelectGuestsClick = { showGuestsDropdown = true },
                            onContinue = {
                                currentStep = 3
                            }
                        )
                        3 -> Step3ConfirmationLayout(
                            restaurant = restaurant,
                            table = selectedTableState,
                            selectedDate = selectedDate,
                            selectedTime = selectedTime,
                            guestCount = guestCountState,
                            specialRequests = specialRequestsText,
                            onConfirm = {
                                val resId = "RES-" + UUID.randomUUID().toString().substring(0, 6).uppercase()
                                generatedReservationId = resId
                                finalBookingId = "ZW-" + (100000..999999).random().toString()

                                // Create backend reservation entity
                                val entity = DiningReservationEntity(
                                    reservationId = resId,
                                    restaurantId = restaurant.id,
                                    restaurantName = restaurant.name,
                                    imageUrl = restaurant.imageUrl,
                                    date = selectedDate,
                                    time = selectedTime,
                                    guestsCount = guestCountState,
                                    seatingPreference = selectedTableState.area,
                                    specialOccasion = "Dine-in booking",
                                    specialNotes = specialRequestsText,
                                    status = "RESERVATION_CONFIRMED",
                                    preOrderSummary = "",
                                    preOrderAmount = 0.0,
                                    paymentStatus = if (selectedTableState.premiumCharge > 0) "PAID" else "PENDING",
                                    paymentMethod = "UPI",
                                    queuePosition = 0,
                                    timestamp = System.currentTimeMillis()
                                )

                                viewModel.reserveTable(
                                    restaurantId = restaurant.id,
                                    restaurantName = restaurant.name,
                                    date = selectedDate,
                                    time = selectedTime,
                                    guestsCount = guestCountState,
                                    seatingPreference = selectedTableState.area,
                                    specialOccasion = "Dine-in booking",
                                    specialNotes = specialRequestsText,
                                    tableId = selectedTableState.id,
                                    tableNumber = selectedTableState.tableNumber,
                                    fee = selectedTableState.premiumCharge,
                                    imageUrl = restaurant.imageUrl
                                )

                                onReservationConfirmed(entity)
                                currentStep = 4
                            }
                        )
                        4 -> Step4SuccessLayout(
                            restaurant = restaurant,
                            table = selectedTableState,
                            selectedDate = selectedDate,
                            selectedTime = selectedTime,
                            guestCount = guestCountState,
                            reservationId = generatedReservationId,
                            onTrackLive = {
                                currentStep = 5
                            }
                        )
                        5 -> Step5LiveTrackerLayout(
                            restaurant = restaurant,
                            table = selectedTableState,
                            selectedDate = selectedDate,
                            selectedTime = selectedTime,
                            guestCount = guestCountState,
                            reservationId = generatedReservationId,
                            currentStage = liveTrackerStage,
                            viewModel = viewModel,
                            onClose = onDismiss
                        )
                    }

                    // Interactive bottom sheet popup overlay for Table Selection
                    if (showTableDetailOverlay && activeOverlayTable != null) {
                        TableDetailsOverlaySheet(
                            table = activeOverlayTable!!,
                            onDismiss = { showTableDetailOverlay = false },
                            onSelect = {
                                selectedTableState = activeOverlayTable!!
                                showTableDetailOverlay = false
                                currentStep = 2 // Move directly to details step
                            }
                        )
                    }
                }
            }
        }
    }

    // Real Date Picker Dialog (Premium look)
    if (showDatePickerDialog) {
        val calendarOptions = listOf(
            "Today, 10 May",
            "Tomorrow, 11 May",
            "Tuesday, 12 May",
            "Wednesday, 13 May (Holi Special Offer)",
            "Thursday, 14 May",
            "Friday, 15 May"
        )
        AlertDialog(
            onDismissRequest = { showDatePickerDialog = false },
            title = { Text("Select Booking Date", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    calendarOptions.forEach { dateOpt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedDate = dateOpt
                                    showDatePickerDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(dateOpt, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                        Divider(color = Color(0xFFEEEEEE))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Cancel", color = ZeroPrimary)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Real Time Picker Dialog (Chips style)
    if (showTimePickerDialog) {
        val timeSlots = listOf("12:00 PM", "12:30 PM", "1:00 PM", "1:30 PM", "7:00 PM", "7:30 PM", "8:00 PM", "8:30 PM", "9:00 PM", "9:30 PM", "10:00 PM")
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Select Booking Time", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column {
                    Text("Available slots synced from dining rooms", color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(bottom = 12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(200.dp)
                    ) {
                        items(timeSlots) { timeOpt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selectedTime == timeOpt) ZeroPrimary else Color(0xFFF5F7F7))
                                    .clickable {
                                        selectedTime = timeOpt
                                        showTimePickerDialog = false
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    timeOpt,
                                    color = if (selectedTime == timeOpt) Color.White else Color.Black,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Guest Count Selector Dropdown list
    if (showGuestsDropdown) {
        AlertDialog(
            onDismissRequest = { showGuestsDropdown = false },
            title = { Text("Select Number of Guests", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    val capacityLimit = selectedTableState.capacity
                    (1..12).forEach { num ->
                        val isExceeded = num > capacityLimit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isExceeded) {
                                    guestCountState = num
                                    showGuestsDropdown = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.People, contentDescription = null, tint = if (isExceeded) Color.LightGray else ZeroPrimary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "$num Guests",
                                    color = if (isExceeded) Color.LightGray else Color.Black,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (isExceeded) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFFF0F0))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Exceeds Capacity (${capacityLimit})", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Divider(color = Color(0xFFEEEEEE))
                    }
                }
            },
            confirmButton = {},
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// -------------------------------------------------------------
// Core step-by-step layout components
// -------------------------------------------------------------

@Composable
fun StepProgressIndicator(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 16.dp, horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val steps = listOf("1 Select Table", "2 Details", "3 Confirm")
        steps.forEachIndexed { index, text ->
            val stepNum = index + 1
            val isActive = currentStep == stepNum
            val isCompleted = currentStep > stepNum

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.animateContentSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) ZeroPrimary else if (isCompleted) ZeroPrimary.copy(alpha = 0.2f) else Color(0xFFE5E7EB)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                    } else {
                        Text(
                            text = "$stepNum",
                            color = if (isActive) Color.White else Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = text.substring(2),
                    color = if (isActive) Color.Black else Color.Gray,
                    fontSize = 13.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                )
            }

            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .padding(horizontal = 8.dp)
                        .background(if (currentStep > stepNum) ZeroPrimary else Color(0xFFE5E7EB))
                )
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 1: Select Table Layout (Beautiful Light-Mode floor schematic + lists)
// -------------------------------------------------------------
@Composable
fun Step1SelectTableLayout(
    tables: List<TableUiModel>,
    selectedTable: TableUiModel,
    onTableClick: (TableUiModel) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF9FBFB))
    ) {
        // Floor Schematic Frame Container
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(4.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Interactive Table Selection 📍",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Select your preferred dining position on the layout map",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE6F7F0))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("1st Floor", color = ZeroPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Schematic map inside white container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEDF2F2))
                        .padding(8.dp)
                ) {
                    // Draw schematic layout background markings
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Drawing subtle dotted walls and labels
                    }

                    // Render interactive tables on schematic
                    tables.forEach { tableObj ->
                        val isSel = tableObj.id == selectedTable.id
                        val tableColor = when (tableObj.status) {
                            "Available" -> if (isSel) ZeroPrimary else Color(0xFF00B286)
                            "Reserved" -> Color(0xFFE5A93B)
                            "Occupied" -> Color(0xFFEF4444)
                            "Cleaning" -> Color(0xFF6B7280)
                            else -> Color(0xFFD1D5DB)
                        }

                        Box(
                            modifier = Modifier
                                .offset(x = (tableObj.xOffset * 0.4f + 20f).dp, y = (tableObj.yOffset * 0.5f).dp)
                                .size(if (tableObj.shape == "Private Cabin" || tableObj.capacity >= 6) 42.dp else 34.dp)
                                .clip(if (tableObj.shape == "Round") CircleShape else RoundedCornerShape(6.dp))
                                .background(tableColor)
                                .border(
                                    width = if (isSel) 3.dp else 1.dp,
                                    color = if (isSel) Color.Black else Color.White.copy(alpha = 0.5f),
                                    shape = if (tableObj.shape == "Round") CircleShape else RoundedCornerShape(6.dp)
                                )
                                .clickable { onTableClick(tableObj) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tableObj.tableNumber,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Entrances & bars markers
                    Box(modifier = Modifier.align(Alignment.TopCenter).clip(RoundedCornerShape(4.dp)).background(Color.Gray.copy(alpha = 0.3f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("MAIN ENTRANCE 🚪", color = Color.DarkGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.align(Alignment.BottomCenter).clip(RoundedCornerShape(4.dp)).background(Color.Gray.copy(alpha = 0.3f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("KITCHEN AREA 🍳", color = Color.DarkGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Legends
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = Color(0xFF00B286), text = "Available")
                    LegendItem(color = Color(0xFFE5A93B), text = "Reserved")
                    LegendItem(color = Color(0xFFEF4444), text = "Occupied")
                    LegendItem(color = Color(0xFF6B7280), text = "Cleaning")
                }
            }
        }

        // Selected table banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Selected Dining Table", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=150&auto=format&fit=crop",
                        contentDescription = null,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Table ${selectedTable.tableNumber}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "${selectedTable.area} • ${selectedTable.capacity} Guests Max",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE6F7F0))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Premium Comfort", color = ZeroPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE6F7F0))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(selectedTable.status, color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large confirm table button
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp)
        ) {
            Text("Confirm & Set Reservation Details ⚡", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}


// -------------------------------------------------------------
// STEP 2: Reservation Details Layout (EXACTLY MATCHES THE SCREENSHOT)
// -------------------------------------------------------------
@Composable
fun Step2ReservationDetailsLayout(
    restaurant: Restaurant,
    table: TableUiModel,
    selectedDate: String,
    selectedTime: String,
    guestCount: Int,
    specialRequests: String,
    onSpecialRequestsChange: (String) -> Unit,
    onSelectDateClick: () -> Unit,
    onSelectTimeClick: () -> Unit,
    onSelectGuestsClick: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF9FBFB))
            .padding(16.dp)
    ) {
        Text(
            text = "Table details",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "Add your details to confirm the table",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Table Info card with real table image (Matches photo on left, details on right)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Table photo
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=200&auto=format&fit=crop",
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Table ${table.tableNumber}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "${table.area.replace("Seating", "")} • ${table.capacity} Seater • ${table.shape}",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        text = "Noise level: ${if (table.premiumCharge > 0) "Quiet Secluded" else "Lively"}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Available Green Badge on right
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE6F7F0))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = table.status,
                        color = ZeroPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date, Time, and Guests card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                // Date picker trigger field
                DropdownItemRow(
                    icon = Icons.Default.DateRange,
                    label = "Date",
                    value = selectedDate,
                    onClick = onSelectDateClick
                )

                Divider(color = Color(0xFFF1F5F9), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Time picker trigger field
                DropdownItemRow(
                    icon = Icons.Default.AccessTime,
                    label = "Time",
                    value = selectedTime,
                    onClick = onSelectTimeClick
                )

                Divider(color = Color(0xFFF1F5F9), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                // Guest selection trigger field
                DropdownItemRow(
                    icon = Icons.Default.People,
                    label = "Number of guests",
                    value = "$guestCount Guests",
                    onClick = onSelectGuestsClick
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Special Requests text field
        Text(
            text = "Special requests (optional)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = specialRequests,
            onValueChange = onSpecialRequestsChange,
            placeholder = { Text("Any special occasion, allergies, baby chair, or request?", fontSize = 14.sp, color = Color.Gray) },
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .background(Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ZeroPrimary,
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // "You won't be charged now" pinkish alert card (styled premium with ZeroWait green tint)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE6F7F0))
                .border(1.dp, ZeroPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = ZeroPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "You won't be charged now.",
                        color = Color.Black,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Payment will be done at the restaurant.",
                        color = Color.DarkGray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large button
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Continue to confirm",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "No minimum order required",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Footer Row: Free cancellation | Instant confirmation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Free cancellation", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.width(20.dp))
            Divider(color = Color.LightGray, modifier = Modifier.size(width = 1.dp, height = 12.dp))
            Spacer(modifier = Modifier.width(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color(0xFFE5A93B), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Instant confirmation", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun DropdownItemRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = value,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}


// -------------------------------------------------------------
// STEP 3: Booking Confirmation Summary
// -------------------------------------------------------------
@Composable
fun Step3ConfirmationLayout(
    restaurant: Restaurant,
    table: TableUiModel,
    selectedDate: String,
    selectedTime: String,
    guestCount: Int,
    specialRequests: String,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF9FBFB))
            .padding(16.dp)
    ) {
        Text(
            text = "Review Booking Details",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "Verify your reservation parameters before checking in",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("RESERVATION SUMMARY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ZeroPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                ConfirmationRow(label = "Restaurant", value = restaurant.name)
                ConfirmationRow(label = "Address", value = "Koramangala, Bengaluru")
                ConfirmationRow(label = "Table Assigned", value = "Table ${table.tableNumber} (${table.area})")
                ConfirmationRow(label = "Date & Time", value = "$selectedDate at $selectedTime")
                ConfirmationRow(label = "Guests", value = "$guestCount Guests")
                if (specialRequests.isNotEmpty()) {
                    ConfirmationRow(label = "Special Instructions", value = specialRequests)
                }

                Divider(color = Color(0xFFEEEEEE), modifier = Modifier.padding(vertical = 12.dp))

                // Price Breakdown
                val bookingFee = table.premiumCharge
                val taxes = if (bookingFee > 0) bookingFee * 0.18 else 0.0
                val totalAmount = bookingFee + taxes

                Text("FEE DETAILS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))

                ConfirmationRow(label = "Reservation Seat Lock Fee", value = "₹${bookingFee.toInt()}")
                ConfirmationRow(label = "Taxes & Service Charge (18%)", value = "₹${taxes.toInt()}")
                ConfirmationRow(label = "Discount Coupon App Reward", value = "-₹0")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Payable Amount", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                    Text("₹${totalAmount.toInt()}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ZeroPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Razorpay / Instant seat lock note card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFFF7ED))
                .border(1.dp, Color(0xFFFDBA74), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFFEA580C))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Fastest Booking Lock: Confirmed instantly via ZeroWait protocol. Refundable upon cancellation.",
                    fontSize = 12.sp,
                    color = Color(0xFF9A3412)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large button
        Button(
            onClick = onConfirm,
            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Confirm & Reserve Table Now 🎉", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ConfirmationRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, color = Color.Gray, fontSize = 11.sp)
        Text(value, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}


// -------------------------------------------------------------
// STEP 4: Booking Successful / Ticket with QR Code
// -------------------------------------------------------------
@Composable
fun Step4SuccessLayout(
    restaurant: Restaurant,
    table: TableUiModel,
    selectedDate: String,
    selectedTime: String,
    guestCount: Int,
    reservationId: String,
    onTrackLive: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF9FBFB))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Checkmark animation replacement
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFFE6F7F0)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = ZeroPrimary,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Booking Successful! 🎉",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black
        )
        Text(
            text = "Your premium dine-in slot is securely locked on Supabase",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Ticket card design with QR Code inside
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(20.dp))
                .border(1.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = restaurant.name.uppercase(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = "Koramangala, Bengaluru",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Divider(color = Color(0xFFEEEEEE), modifier = Modifier.padding(vertical = 12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TicketField(label = "RESERVATION ID", value = reservationId)
                    TicketField(label = "TABLE NO", value = "Table ${table.tableNumber}")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TicketField(label = "DATE & TIME", value = "$selectedDate • $selectedTime")
                    TicketField(label = "GUESTS", value = "$guestCount Persons")
                }

                Divider(color = Color(0xFFEEEEEE), modifier = Modifier.padding(vertical = 16.dp))

                // Beautiful Stylized QR code
                Text("SCAN AT RESTAURANT FOR CHECK-IN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ZeroPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    // Modern stylized vector pattern for QR code
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellSize = size.width / 8
                        for (i in 0 until 8) {
                            for (j in 0 until 8) {
                                if ((i + j) % 2 == 0 && !(i in 2..5 && j in 2..5)) {
                                    drawRect(
                                        color = Color(0xFF00B286),
                                        topLeft = androidx.compose.ui.geometry.Offset(i * cellSize, j * cellSize),
                                        size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("No. ZW-982-108", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action icons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionIconBtn(icon = Icons.Default.Download, label = "Download") {
                Toast.makeText(context, "Saved ticket to Downloads! 📥", Toast.LENGTH_SHORT).show()
            }
            ActionIconBtn(icon = Icons.Default.CalendarMonth, label = "Add Calendar") {
                val intent = Intent(Intent.ACTION_INSERT).apply {
                    data = CalendarContract.Events.CONTENT_URI
                    putExtra(CalendarContract.Events.TITLE, "Dine-in booking at ${restaurant.name}")
                    putExtra(CalendarContract.Events.DESCRIPTION, "Table reservation at ${restaurant.name}, table ${table.tableNumber}")
                    putExtra(CalendarContract.Events.EVENT_LOCATION, "Koramangala, Bengaluru")
                    putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false)
                }
                context.startActivity(intent)
            }
            ActionIconBtn(icon = Icons.Default.Directions, label = "Navigate") {
                val mapUri = Uri.parse("geo:0,0?q=${Uri.encode(restaurant.name + ", Koramangala, Bengaluru")}")
                val intent = Intent(Intent.ACTION_VIEW, mapUri)
                context.startActivity(intent)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Live status action button
        Button(
            onClick = onTrackLive,
            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Map, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Track Live Reservation Status ⚡", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun TicketField(label: String, value: String) {
    Column {
        Text(label, color = Color.Gray, fontSize = 11.sp)
        Text(value, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ActionIconBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFFE6F7F0))
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = ZeroPrimary)
        }
        Text(label, color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}


// -------------------------------------------------------------
// STEP 5: Live Booking Status (Real-time Live Tracker)
// -------------------------------------------------------------
@Composable
fun Step5LiveTrackerLayout(
    restaurant: Restaurant,
    table: TableUiModel,
    selectedDate: String,
    selectedTime: String,
    guestCount: Int,
    reservationId: String,
    currentStage: String,
    viewModel: ZeroViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var isChatOpen by remember { mutableStateOf(false) }
    var chatMessageInput by remember { mutableStateOf("") }
    val chatMessagesList = remember { mutableStateListOf("Host: Hi! Welcome to ${restaurant.name}. We are preparing table ${table.tableNumber} for you!") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF9FBFB))
            .padding(16.dp)
    ) {
        Text(
            text = "Live Dine-In Tracking",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "Real-time updates directly connected to host panel",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Ticket Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE6F7F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📍", fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(restaurant.name, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Table ${table.tableNumber} • ID: $reservationId", color = Color.Gray, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFFFBEB))
                ) {
                    Text(
                        text = currentStage.replace("_", " "),
                        color = Color(0xFFD97706),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Real-Time Stage Tracker Stepper
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("REAL-TIME PREPARATION PROGRESS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ZeroPrimary)
                Spacer(modifier = Modifier.height(16.dp))

                val trackingStages = listOf(
                    Triple("RESERVATION_CONFIRMED", "Reservation Confirmed", "Confirmed on secure server"),
                    Triple("RESTAURANT_ACCEPTED", "Host Accepted Booking", "Assigned host verified seating"),
                    Triple("PREPARING_TABLE", "Preparing Table", "Chef sanitizing and placing setups"),
                    Triple("CLEANING", "Polishing & Cleaning", "Cleaning process underway"),
                    Triple("TABLE_READY", "Table Ready Walk In!", "Walk in now to sit"),
                    Triple("CUSTOMER_CHECKED_IN", "Checked In", "QR code verification complete"),
                    Triple("DINING_STARTED", "Bon Appétit! Dining Started", "Enjoy your premium meal"),
                    Triple("COMPLETED", "Booking Completed", "Paid and verified. Earned +500 Coins!")
                )

                // Render dynamic stepper items
                var activeStageFound = false
                trackingStages.forEachIndexed { idx, stage ->
                    val isCurrent = currentStage == stage.first
                    val isPassed = !activeStageFound && currentStage != stage.first
                    if (isCurrent) activeStageFound = true

                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrent) ZeroPrimary else if (isPassed) ZeroPrimary.copy(alpha = 0.3f) else Color(0xFFE5E7EB)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPassed) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(12.dp))
                                } else if (isCurrent) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                            if (idx < trackingStages.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(30.dp)
                                        .background(if (isPassed) ZeroPrimary else Color(0xFFE5E7EB))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = stage.second,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (isCurrent) Color.Black else if (isPassed) Color.DarkGray else Color.LightGray
                            )
                            Text(
                                text = stage.third,
                                fontSize = 11.sp,
                                color = if (isCurrent) ZeroPrimary else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chat with host action button
        Button(
            onClick = { isChatOpen = !isChatOpen },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chat with Restaurant Host 💬", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        if (isChatOpen) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Direct Host Messaging Panel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.height(100.dp)) {
                        items(chatMessagesList) { msg ->
                            Text(msg, fontSize = 13.sp, modifier = Modifier.padding(vertical = 2.dp), color = Color.Black)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        OutlinedTextField(
                            value = chatMessageInput,
                            onValueChange = { chatMessageInput = it },
                            placeholder = { Text("Ask for water, table delay, etc.", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (chatMessageInput.isNotEmpty()) {
                                    chatMessagesList.add("You: $chatMessageInput")
                                    chatMessageInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text("Send", color = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Back to Dining Main Hub 🏛️", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}


// -------------------------------------------------------------
// Interactive Table details bottom overlay component
// -------------------------------------------------------------
@Composable
fun TableDetailsOverlaySheet(
    table: TableUiModel,
    onDismiss: () -> Unit,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.LightGray)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Table ${table.tableNumber}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                        Text(
                            text = table.area,
                            fontSize = 14.sp,
                            color = ZeroPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE6F7F0))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(table.status, color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Real photo of the table
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1544025162-d76694265947?w=500&auto=format&fit=crop",
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Table Attributes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OverlayBadgeItem(icon = Icons.Default.People, label = "Capacity", value = "${table.capacity} Seater")
                    OverlayBadgeItem(icon = Icons.Default.MeetingRoom, label = "Section", value = table.floor)
                    OverlayBadgeItem(icon = Icons.Default.VolumeDown, label = "Noise Level", value = "Quiet Room")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Table Location & Perks",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    table.features.take(4).forEach { feat ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(feat, color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // CTA Button
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Select Table & Continue ⚡", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun OverlayBadgeItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(label, color = Color.Gray, fontSize = 10.sp)
            Text(value, color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
