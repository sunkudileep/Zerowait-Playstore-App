package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.DineInUpdate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DiningReservationEntity
import com.example.data.Restaurant
import com.example.data.RealtimeUpdateEvent
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay
import java.util.UUID

enum class DiningUiState {
    LIST_OR_MAP,
    RESERVATION_FLOW,
    CONFIRMATION,
    QR_SCANNER,
    MY_RESERVATIONS
}

data class TableUiModel(
    val id: String,
    val tableNumber: String,
    val capacity: Int,
    val shape: String, // "Round", "Square", "Rectangle", "Booth", "Sofa", "Bar Counter", "Private Cabin"
    val area: String, // "Window Seating", "VIP Area", "Family Area", "Private Dining Rooms", "Outdoor Seating", "Garden Seating"
    val features: List<String>,
    val premiumCharge: Double,
    val xOffset: Float, // x coordinate on our stylized blueprint canvas
    val yOffset: Float, // y coordinate on our stylized blueprint canvas
    val status: String, // "Available", "Reserved", "Occupied", "Unavailable" (Cleaning)
    val reservedUntil: String = "",
    val occupiedUntil: String = "",
    val cleaningMinsLeft: Int = 0,
    val expectedAvailableTime: String = "Now",
    val restaurantId: String = "",
    val floor: String = "1st Floor",
    val section: String = "Indoor Dining",
    val tableType: String = "Premium Standard",
    val isOutdoor: Boolean = false,
    val isNearWindow: Boolean = false,
    val hasAC: Boolean = true,
    val hasWheelchairAccess: Boolean = true,
    val hasCharging: Boolean = true,
    val popularity: String = "Very High 🔥",
    val noiseLevel: String = "Low (Quiet Area) 🤫"
)

fun generateTablesForRestaurant(restaurantId: String): List<TableUiModel> {
    return listOf(
        TableUiModel(
            id = "${restaurantId}_t1",
            tableNumber = "T01",
            capacity = 2,
            shape = "Round",
            area = "Window Seating",
            features = listOf("Near Window 🪟", "Couple Table 🕯️", "AC ❄️", "Non-Smoking 🚭", "Distance: 8m 🚶"),
            premiumCharge = 150.0,
            xOffset = 100f,
            yOffset = 110f,
            status = "Available",
            expectedAvailableTime = "Now"
        ),
        TableUiModel(
            id = "${restaurantId}_t2",
            tableNumber = "T02",
            capacity = 4,
            shape = "Sofa",
            area = "VIP Area",
            features = listOf("⭐ VIP Table", "Near Live Music 🎵", "Luxurious Sofa 🛋️", "AC ❄️", "Distance: 12m 🚶"),
            premiumCharge = 350.0,
            xOffset = 250f,
            yOffset = 110f,
            status = "Reserved",
            reservedUntil = "09:30 PM",
            expectedAvailableTime = "9:30 PM"
        ),
        TableUiModel(
            id = "${restaurantId}_t3",
            tableNumber = "T03",
            capacity = 4,
            shape = "Square",
            area = "Indoor Seating",
            features = listOf("AC ❄️", "Wheelchair Accessible ♿", "Non-Smoking 🚭", "Distance: 5m 🚶"),
            premiumCharge = 0.0,
            xOffset = 100f,
            yOffset = 220f,
            status = "Available",
            expectedAvailableTime = "Now"
        ),
        TableUiModel(
            id = "${restaurantId}_t4",
            tableNumber = "T04",
            capacity = 4,
            shape = "Booth",
            area = "Family Area",
            features = listOf("👨‍👩‍👧 Family Table", "Near Kids Zone 👶", "AC ❄️", "Spacious Booth 🛋️"),
            premiumCharge = 100.0,
            xOffset = 250f,
            yOffset = 220f,
            status = "Occupied",
            occupiedUntil = "10:15 PM",
            expectedAvailableTime = "10:15 PM"
        ),
        TableUiModel(
            id = "${restaurantId}_t5",
            tableNumber = "T05",
            capacity = 6,
            shape = "Rectangle",
            area = "Family Area",
            features = listOf("👨‍👩‍👧 Family Table", "Large Table 🍽️", "AC ❄️", "Distance: 14m 🚶"),
            premiumCharge = 0.0,
            xOffset = 400f,
            yOffset = 220f,
            status = "Unavailable",
            cleaningMinsLeft = 12,
            expectedAvailableTime = "12 Mins"
        ),
        TableUiModel(
            id = "${restaurantId}_t6",
            tableNumber = "T06",
            capacity = 4,
            shape = "Square",
            area = "Garden Seating",
            features = listOf("🌿 Garden Table", "Outdoor Seating 🍃", "Smoking Zone 🚬", "Near Live Music 🎵"),
            premiumCharge = 200.0,
            xOffset = 100f,
            yOffset = 330f,
            status = "Available",
            expectedAvailableTime = "Now"
        ),
        TableUiModel(
            id = "${restaurantId}_t7",
            tableNumber = "T07",
            capacity = 2,
            shape = "Bar Counter",
            area = "Indoor Seating",
            features = listOf("High Chair 🪑", "Near Bar Counter 🍸", "AC ❄️", "Distance: 3m 🚶"),
            premiumCharge = 0.0,
            xOffset = 400f,
            yOffset = 110f,
            status = "Occupied",
            occupiedUntil = "08:45 PM",
            expectedAvailableTime = "8:45 PM"
        ),
        TableUiModel(
            id = "${restaurantId}_t8",
            tableNumber = "T08",
            capacity = 4,
            shape = "Private Cabin",
            area = "Private Dining Rooms",
            features = listOf("⭐ Private Cabin", "Soundproofed 🔇", "AC ❄️", "Extreme Privacy 🔐"),
            premiumCharge = 500.0,
            xOffset = 550f,
            yOffset = 110f,
            status = "Available",
            expectedAvailableTime = "Now"
        ),
        TableUiModel(
            id = "${restaurantId}_t9",
            tableNumber = "T09",
            capacity = 2,
            shape = "Round",
            area = "Window Seating",
            features = listOf("Near Window 🪟", "Best View 🌄", "AC ❄️", "Non-Smoking 🚭"),
            premiumCharge = 150.0,
            xOffset = 550f,
            yOffset = 220f,
            status = "Available",
            expectedAvailableTime = "Now"
        ),
        TableUiModel(
            id = "${restaurantId}_t10",
            tableNumber = "T10",
            capacity = 8,
            shape = "Rectangle",
            area = "VIP Area",
            features = listOf("⭐ VIP Table", "Private Chandelier 💡", "AC ❄️", "Luxury Sofa Seating 🛋️"),
            premiumCharge = 450.0,
            xOffset = 550f,
            yOffset = 330f,
            status = "Available",
            expectedAvailableTime = "Now"
        ),
        TableUiModel(
            id = "${restaurantId}_t11",
            tableNumber = "T11",
            capacity = 4,
            shape = "Booth",
            area = "Indoor Seating",
            features = listOf("AC ❄️", "Near Live Music 🎵", "Wheelchair Accessible ♿"),
            premiumCharge = 0.0,
            xOffset = 250f,
            yOffset = 330f,
            status = "Reserved",
            reservedUntil = "09:00 PM",
            expectedAvailableTime = "9:00 PM"
        ),
        TableUiModel(
            id = "${restaurantId}_t12",
            tableNumber = "T12",
            capacity = 2,
            shape = "Sofa",
            area = "Outdoor Seating",
            features = listOf("⭐ Rooftop Table", "Great Breeze 💨", "Smoking Zone 🚬", "Distance: 18m 🚶"),
            premiumCharge = 200.0,
            xOffset = 400f,
            yOffset = 330f,
            status = "Available",
            expectedAvailableTime = "Now"
        )
    )
}

@Composable
fun FastestDiningScreen(
    viewModel: ZeroViewModel,
    onNavigateToRestaurant: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var uiState by remember { mutableStateOf(DiningUiState.LIST_OR_MAP) }
    var selectedRestaurant by remember { mutableStateOf<Restaurant?>(null) }
    var tablesList by remember { mutableStateOf<List<TableUiModel>>(emptyList()) }
    var selectedTable by remember { mutableStateOf<TableUiModel?>(null) }
    var activeReservation by remember { mutableStateOf<DiningReservationEntity?>(null) }

    // Redesigned premium multi-step reservation flow states
    var reservationStep by remember { mutableStateOf(1) } // 1: Select Table, 2: Reservation Details, 3: Confirmation, 4: Success, 5: Live Tracker
    var currentReservationId by remember { mutableStateOf("") }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showGuestsPickerDialog by remember { mutableStateOf(false) }
    var liveReservationStage by remember { mutableStateOf(1) } // 1: Confirmed, 2: Accepted, 3: Preparing, 4: Cleaning, 5: Table Ready, 6: Checked In, 7: Dining Started, 8: Completed

    // New premium customer feature states
    val activeDiningTab by viewModel.activeDiningTab.collectAsStateWithLifecycle()
    var selectedBudgetLimit by remember { mutableStateOf(1000) }
    var compareRest1Id by remember { mutableStateOf<String?>("rest_blr_1") }
    var compareRest2Id by remember { mutableStateOf<String?>("rest_blr_2") }

    // Chat and social dining states
    var chatLog by remember { mutableStateOf(listOf(
        "ZeroWait Agent: Welcome to the restaurant chat! How can we assist you with your table?",
        "User: Need a corner table if possible."
    )) }
    var chatMessageInput by remember { mutableStateOf("") }
    var invitedFriendsList by remember { mutableStateOf(listOf("Rahul (Confirmed) ✅", "Neha (Pending) ⏳", "Amit (Declined) ❌")) }
    var friendNameInput by remember { mutableStateOf("") }
    var splitBillTotal by remember { mutableStateOf("1500") }
    var splitGuestsCount by remember { mutableStateOf("3") }

    // Smart Calendar State
    var isAddedToCalendar by remember { mutableStateOf(false) }

    // Journey Simulation state
    var journeyState by remember { mutableStateOf("Not Started") } // "Not Started", "Journey Started", "15 Mins Away", "10 Mins Away", "5 Mins Away", "Arrived"
    var journeyDistanceKm by remember { mutableStateOf(4.5f) }
    var journeyEtaMins by remember { mutableStateOf(15) }
    var journeyTrafficCondition by remember { mutableStateOf("Light Traffic 🟢") }

    // Waitlist alert state
    var showWaitlistNotification by remember { mutableStateOf(false) }
    var tableAvailableRestaurantName by remember { mutableStateOf("") }
    var hasJoinedWaitlist by remember { mutableStateOf(false) }

    // Navigation and alerts
    var showUnavailableAlert by remember { mutableStateOf(false) }
    var alertMessage by remember { mutableStateOf("") }

    // Booking parameters
    var bookingDate by remember { mutableStateOf("Today") }
    var bookingTime by remember { mutableStateOf("08:00 PM") }
    var guestCount by remember { mutableStateOf(2) }
    var durationHrs by remember { mutableStateOf(2) }
    var specialOccasion by remember { mutableStateOf("None") }
    var specialRequestsText by remember { mutableStateOf("") }
    var selectedAddons by remember { mutableStateOf(setOf<String>()) }

    // Simulated Checkout payment sheet state
    var showPaymentSheet by remember { mutableStateOf(false) }

    // Dashboards lists
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("🍽️ Dine-In Near You") }
    var showMapView by remember { mutableStateOf(false) }

    // Dashboard filters
    var filterAvailableNow by remember { mutableStateOf(false) }
    var filterNoWaiting by remember { mutableStateOf(false) }
    var filterQuickWait by remember { mutableStateOf(false) }
    var filterTopRated by remember { mutableStateOf(false) }
    var filterParking by remember { mutableStateOf(false) }
    var filterOutdoor by remember { mutableStateOf(false) }
    var filterVegOnly by remember { mutableStateOf(false) }

    val categories = listOf(
        "🍽️ Dine-In Near You",
        "⚡ Zero Wait Dining",
        "⭐ Top Rated Restaurants",
        "🔥 Trending Dining Places",
        "👨‍👩‍👧 Family Restaurants",
        "❤️ Romantic Dining",
        "☕ Cafés",
        "🍸 Rooftop Restaurants",
        "🥗 Healthy Dining",
        "🥘 Fine Dining",
        "🍕 Casual Dining",
        "🍔 Quick Service Restaurants"
    )

    val dineInUpdates by viewModel.restaurantDineInUpdates.collectAsStateWithLifecycle()
    val supabaseStatus by viewModel.supabaseStatus.collectAsStateWithLifecycle()

    LaunchedEffect(selectedRestaurant?.id) {
        val restId = selectedRestaurant?.id ?: return@LaunchedEffect
        if (viewModel.supabaseClient.isConfigured()) {
            try {
                val remoteList = viewModel.supabaseClient.getRestaurantTables(restId)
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
                android.util.Log.e("FastestDiningScreen", "Error loading remote table statuses: ", e)
            }
        }

        viewModel.supabaseRealtimeManager.realtimeEvents.collect { event ->
            if (event is RealtimeUpdateEvent.TableStatusUpdate) {
                if (event.tableId.startsWith(restId)) {
                    tablesList = tablesList.map { localTable ->
                        if (localTable.id == event.tableId) {
                            localTable.copy(status = event.status)
                        } else {
                            localTable
                        }
                    }
                }
            }
        }
    }

    // Base Restaurants List with mock dine-in specifications combined with live Supabase updates
    val restaurants = remember(viewModel.catalogRestaurants, dineInUpdates) {
        viewModel.catalogRestaurants.map { rest ->
            val update = dineInUpdates[rest.id]
            val availableTables = update?.availableTables ?: when (rest.id) {
                "rest_blr_1" -> 5
                "rest_blr_2" -> 2
                "rest_blr_3" -> 8
                "rest_hyd_1" -> 6
                "rest_hyd_2" -> 3
                else -> (3..7).random()
            }
            val waitTimeMins = update?.waitTimeMins ?: when (availableTables) {
                0 -> (15..35).random()
                1, 2 -> 5
                else -> 0
            }
            val priceForTwo = (400..1500).random()
            val diningOffers = listOf("Flat 20% Off", "Buy 1 Get 1 Free", "Flat ₹100 Off", "Happy Hours").random()
            val facilities = mutableListOf("AC", "WiFi")
            if (rest.id.hashCode() % 2 == 0) facilities.add("Parking")
            if (rest.id.hashCode() % 3 == 0) facilities.add("Wheelchair Accessible")
            if (rest.id.hashCode() % 4 == 0) facilities.add("Outdoor Seating")

            DineInRestaurantWrapper(
                restaurant = rest,
                availableTables = availableTables,
                waitTimeMins = waitTimeMins,
                priceForTwo = priceForTwo,
                diningOffers = diningOffers,
                facilities = facilities,
                isVegOnly = rest.restaurantType == "Veg Only"
            )
        }
    }

    // Filter logic
    val filteredDiningRestaurants = remember(
        searchQuery,
        selectedCategory,
        filterAvailableNow,
        filterNoWaiting,
        filterQuickWait,
        filterTopRated,
        filterParking,
        filterOutdoor,
        filterVegOnly,
        restaurants
    ) {
        restaurants.filter { item ->
            val rest = item.restaurant
            val matchesSearch = searchQuery.isEmpty() ||
                    rest.name.contains(searchQuery, ignoreCase = true) ||
                    rest.cuisine.contains(searchQuery, ignoreCase = true) ||
                    item.facilities.any { it.contains(searchQuery, ignoreCase = true) } ||
                    (searchQuery.contains("no wait", ignoreCase = true) && item.waitTimeMins == 0) ||
                    (searchQuery.contains("parking", ignoreCase = true) && item.facilities.contains("Parking")) ||
                    (searchQuery.contains("outdoor", ignoreCase = true) && item.facilities.contains("Outdoor Seating")) ||
                    (searchQuery.contains("veg", ignoreCase = true) && item.isVegOnly)

            val matchesCategory = when (selectedCategory) {
                "⚡ Zero Wait Dining" -> item.waitTimeMins == 0
                "⭐ Top Rated Restaurants" -> rest.rating >= 4.7
                "🔥 Trending Dining Places" -> rest.reviewsCount > 800
                "👨‍👩‍👧 Family Restaurants" -> item.facilities.contains("Parking")
                "❤️ Romantic Dining" -> item.facilities.contains("Outdoor Seating") || rest.isPremium
                "☕ Cafés" -> rest.cuisine.contains("Café", ignoreCase = true) || rest.cuisine.contains("Coffee", ignoreCase = true)
                "🥗 Healthy Dining" -> rest.cuisine.contains("Healthy", ignoreCase = true) || rest.cuisine.contains("Salad", ignoreCase = true)
                "🥘 Fine Dining" -> rest.isPremium
                else -> true
            }

            val matchesAvailableNow = !filterAvailableNow || item.availableTables > 0
            val matchesNoWaiting = !filterNoWaiting || item.waitTimeMins == 0
            val matchesQuickWait = !filterQuickWait || item.waitTimeMins <= 10
            val matchesTopRated = !filterTopRated || rest.rating >= 4.7
            val matchesParking = !filterParking || item.facilities.contains("Parking")
            val matchesOutdoor = !filterOutdoor || item.facilities.contains("Outdoor Seating")
            val matchesVeg = !filterVegOnly || item.isVegOnly

            matchesSearch && matchesCategory && matchesAvailableNow && matchesNoWaiting &&
                    matchesQuickWait && matchesTopRated && matchesParking && matchesOutdoor && matchesVeg
        }
    }

    // Live occupancy simulation loop for real-time table availability
    LaunchedEffect(uiState, selectedRestaurant) {
        if (uiState == DiningUiState.RESERVATION_FLOW && selectedRestaurant != null) {
            while (true) {
                delay(12000) // update randomly every 12 seconds
                val updated = tablesList.map { table ->
                    val isUserSelected = selectedTable?.id == table.id
                    // 15% probability that any table's occupancy status changes (simulating real network bookings)
                    if ((1..100).random() <= 15) {
                        val nextStatus = when (table.status) {
                            "Available" -> listOf("Reserved", "Occupied").random()
                            "Reserved" -> "Occupied"
                            "Occupied" -> "Unavailable" // goes to cleaning
                            else -> "Available"
                        }

                        val nextTime = when (nextStatus) {
                            "Reserved" -> "${(8..11).random()}:${listOf("00", "15", "30", "45").random()} PM"
                            "Occupied" -> "${(8..11).random()}:${listOf("00", "15", "30", "45").random()} PM"
                            "Unavailable" -> "${(5..15).random()} Mins"
                            else -> "Now"
                        }

                        val cleaningMins = if (nextStatus == "Unavailable") (5..15).random() else 0

                        val newTable = table.copy(
                            status = nextStatus,
                            expectedAvailableTime = nextTime,
                            cleaningMinsLeft = cleaningMins,
                            reservedUntil = if (nextStatus == "Reserved") nextTime else "",
                            occupiedUntil = if (nextStatus == "Occupied") nextTime else ""
                        )

                        // If user currently selected this table, and it is suddenly booked
                        if (isUserSelected && nextStatus != "Available") {
                            showUnavailableAlert = true
                            alertMessage = "⚠️ Table ${table.tableNumber} has just been reserved by another customer via real-time sync! Please select another table."
                            selectedTable = null // clear selection
                        }
                        newTable
                    } else {
                        table
                    }
                }
                tablesList = updated
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(ZeroBackground)) {
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "dining_ui_state_transition"
        ) { targetState ->
            when (targetState) {
                DiningUiState.LIST_OR_MAP -> {
                    val currentActiveBooking = activeReservation ?: viewModel.diningReservations.collectAsStateWithLifecycle(initialValue = emptyList()).value.firstOrNull { it.status != "CANCELLED" && it.status != "DINING_COMPLETED" }

                    val handleSendMessage = {
                        if (chatMessageInput.isNotEmpty()) {
                            val updated = chatLog.toMutableList()
                            updated.add("User: $chatMessageInput")
                            updated.add("${currentActiveBooking?.restaurantName ?: "Host"}: Thank you! We have logged your request.")
                            chatLog = updated
                            chatMessageInput = ""
                        }
                    }

                    val handleAddFriend = {
                        if (friendNameInput.isNotEmpty()) {
                            val updated = invitedFriendsList.toMutableList()
                            updated.add("$friendNameInput (Pending) ⏳")
                            invitedFriendsList = updated
                            friendNameInput = ""
                        }
                    }

                    if (showMapView) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            DiningHeaderRow(
                                supabaseStatus = supabaseStatus,
                                showMapView = showMapView,
                                onQrScanClick = { uiState = DiningUiState.QR_SCANNER },
                                onMapViewClick = { showMapView = !showMapView },
                                onMyBookingsClick = { uiState = DiningUiState.MY_RESERVATIONS }
                            )

                            when (activeDiningTab) {
                                "smart_hub" -> {
                                    Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                                        SmartHubDashboard(
                                            viewModel = viewModel,
                                            restaurants = restaurants,
                                            onSelectRestaurant = { id ->
                                                val restObj = restaurants.firstOrNull { it.restaurant.id == id }?.restaurant
                                                if (restObj != null) {
                                                    selectedRestaurant = restObj
                                                    tablesList = generateTablesForRestaurant(restObj.id)
                                                    selectedTable = null
                                                    uiState = DiningUiState.RESERVATION_FLOW
                                                }
                                            },
                                            selectedBudgetLimit = selectedBudgetLimit,
                                            onBudgetSelected = { selectedBudgetLimit = it },
                                            compareRest1Id = compareRest1Id,
                                            onCompareRest1Selected = { compareRest1Id = it },
                                            compareRest2Id = compareRest2Id,
                                            onCompareRest2Selected = { compareRest2Id = it }
                                        )
                                    }
                                }
                                "journey" -> {
                                    Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                                        LiveJourneyDashboard(
                                            viewModel = viewModel,
                                            restaurants = restaurants,
                                            onSelectRestaurant = { id ->
                                                val restObj = restaurants.firstOrNull { it.restaurant.id == id }?.restaurant
                                                if (restObj != null) {
                                                    selectedRestaurant = restObj
                                                    tablesList = generateTablesForRestaurant(restObj.id)
                                                    selectedTable = null
                                                    uiState = DiningUiState.RESERVATION_FLOW
                                                }
                                            },
                                            onNavigateToExplore = { viewModel.setActiveDiningTab("explore") },
                                            chatLog = chatLog,
                                            onChatInputChanged = { chatMessageInput = it },
                                            chatMessageInput = chatMessageInput,
                                            onSendMessage = handleSendMessage,
                                            invitedFriendsList = invitedFriendsList,
                                            onFriendNameInputChanged = { friendNameInput = it },
                                            friendNameInput = friendNameInput,
                                            onAddFriend = handleAddFriend,
                                            splitBillTotal = splitBillTotal,
                                            onSplitBillTotalChanged = { splitBillTotal = it },
                                            splitGuestsCount = splitGuestsCount,
                                            onSplitGuestsCountChanged = { splitGuestsCount = it },
                                            isAddedToCalendar = isAddedToCalendar,
                                            onAddToCalendar = { isAddedToCalendar = true },
                                            journeyState = journeyState,
                                            onJourneyStateChanged = { journeyState = it },
                                            journeyDistanceKm = journeyDistanceKm,
                                            onJourneyDistanceKmChanged = { journeyDistanceKm = it },
                                            journeyEtaMins = journeyEtaMins,
                                            onJourneyEtaMinsChanged = { journeyEtaMins = it },
                                            journeyTrafficCondition = journeyTrafficCondition,
                                            onJourneyTrafficConditionChanged = { journeyTrafficCondition = it }
                                        )
                                    }
                                }
                                else -> {
                                    LiveDiningMapView(
                                        restaurants = restaurants,
                                        onSelectRestaurant = { id ->
                                            val restObj = restaurants.firstOrNull { it.restaurant.id == id }?.restaurant
                                            if (restObj != null) {
                                                selectedRestaurant = restObj
                                                tablesList = generateTablesForRestaurant(restObj.id)
                                                selectedTable = null
                                                uiState = DiningUiState.RESERVATION_FLOW
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("fastest_dining_list"),
                                contentPadding = PaddingValues(bottom = 120.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (activeDiningTab == "explore") {
                                    item {
                                        DiningLocationHeader(
                                            onNotificationsClick = { uiState = DiningUiState.MY_RESERVATIONS },
                                            onProfileClick = { /* Profile action */ },
                                            onToggleDayMode = { /* toggle day mode */ }
                                        )
                                    }

                                    item {
                                        RedesignedDiningHero(
                                            searchQuery = searchQuery,
                                            onSearchChanged = { searchQuery = it },
                                            selectedCategory = selectedCategory,
                                            onCategorySelected = { selectedCategory = it }
                                        )
                                    }

                                    item {
                                        BenefitsCardsSection()
                                    }

                                    item {
                                        QuickAccessSection(
                                            onExploreClick = { viewModel.setActiveDiningTab("explore"); selectedCategory = "Nearby Restaurants" },
                                            onBookTableClick = { viewModel.setActiveDiningTab("explore"); selectedCategory = "Top Rated" },
                                            onSmartHubClick = { viewModel.setActiveDiningTab("smart_hub") },
                                            onLiveJourneyClick = { viewModel.setActiveDiningTab("journey") },
                                            onQrScanClick = { uiState = DiningUiState.QR_SCANNER }
                                        )
                                    }

                                    item {
                                        RedesignedCategorySelector(
                                            selectedCategory = selectedCategory,
                                            onCategorySelected = { selectedCategory = it }
                                        )
                                    }
                                } else {
                                    item {
                                        DiningHeaderRow(
                                            supabaseStatus = supabaseStatus,
                                            showMapView = showMapView,
                                            onQrScanClick = { uiState = DiningUiState.QR_SCANNER },
                                            onMapViewClick = { showMapView = !showMapView },
                                            onMyBookingsClick = { uiState = DiningUiState.MY_RESERVATIONS }
                                        )
                                    }
                                }

                            when (activeDiningTab) {
                                "smart_hub" -> {
                                    item {
                                        SmartHubDashboard(
                                            viewModel = viewModel,
                                            restaurants = restaurants,
                                            onSelectRestaurant = { id ->
                                                val restObj = restaurants.firstOrNull { it.restaurant.id == id }?.restaurant
                                                if (restObj != null) {
                                                    selectedRestaurant = restObj
                                                    tablesList = generateTablesForRestaurant(restObj.id)
                                                    selectedTable = null
                                                    uiState = DiningUiState.RESERVATION_FLOW
                                                }
                                            },
                                            selectedBudgetLimit = selectedBudgetLimit,
                                            onBudgetSelected = { selectedBudgetLimit = it },
                                            compareRest1Id = compareRest1Id,
                                            onCompareRest1Selected = { compareRest1Id = it },
                                            compareRest2Id = compareRest2Id,
                                            onCompareRest2Selected = { compareRest2Id = it }
                                        )
                                    }
                                }
                                "journey" -> {
                                    item {
                                        LiveJourneyDashboard(
                                            viewModel = viewModel,
                                            restaurants = restaurants,
                                            onSelectRestaurant = { id ->
                                                val restObj = restaurants.firstOrNull { it.restaurant.id == id }?.restaurant
                                                if (restObj != null) {
                                                    selectedRestaurant = restObj
                                                    tablesList = generateTablesForRestaurant(restObj.id)
                                                    selectedTable = null
                                                    uiState = DiningUiState.RESERVATION_FLOW
                                                }
                                            },
                                            onNavigateToExplore = { viewModel.setActiveDiningTab("explore") },
                                            chatLog = chatLog,
                                            onChatInputChanged = { chatMessageInput = it },
                                            chatMessageInput = chatMessageInput,
                                            onSendMessage = handleSendMessage,
                                            invitedFriendsList = invitedFriendsList,
                                            onFriendNameInputChanged = { friendNameInput = it },
                                            friendNameInput = friendNameInput,
                                            onAddFriend = handleAddFriend,
                                            splitBillTotal = splitBillTotal,
                                            onSplitBillTotalChanged = { splitBillTotal = it },
                                            splitGuestsCount = splitGuestsCount,
                                            onSplitGuestsCountChanged = { splitGuestsCount = it },
                                            isAddedToCalendar = isAddedToCalendar,
                                            onAddToCalendar = { isAddedToCalendar = true },
                                            journeyState = journeyState,
                                            onJourneyStateChanged = { journeyState = it },
                                            journeyDistanceKm = journeyDistanceKm,
                                            onJourneyDistanceKmChanged = { journeyDistanceKm = it },
                                            journeyEtaMins = journeyEtaMins,
                                            onJourneyEtaMinsChanged = { journeyEtaMins = it },
                                            journeyTrafficCondition = journeyTrafficCondition,
                                            onJourneyTrafficConditionChanged = { journeyTrafficCondition = it }
                                        )
                                    }
                                }
                                else -> {
                                    item {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                                    ZeroSectionHeader("GRAB THE OFFER")
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 16.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .background(Color.White)
                                                            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                                                            .clickable {
                                                                searchQuery = "Social"
                                                            }
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .width(130.dp)
                                                                .height(130.dp)
                                                                .background(Color(0xFFFF5722))
                                                        ) {
                                                            AsyncImage(
                                                                model = "https://images.unsplash.com/photo-1544025162-d76694265947?w=500&auto=format&fit=crop",
                                                                contentDescription = "Social Platter",
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        }
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .padding(16.dp)
                                                                .height(100.dp),
                                                            verticalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Column {
                                                                Text(
                                                                    text = "S(#)CIAL",
                                                                    color = Color.Black,
                                                                    fontSize = 18.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    letterSpacing = 1.sp
                                                                )
                                                                Spacer(modifier = Modifier.height(2.dp))
                                                                Text(
                                                                    text = "Flat ₹500 OFF",
                                                                    color = Color(0xFFE64A19),
                                                                    fontSize = 18.sp,
                                                                    fontWeight = FontWeight.ExtraBold
                                                                )
                                                                Text(
                                                                    text = "Above a bill value of ₹1500",
                                                                    color = ZeroTextSecondary,
                                                                    fontSize = 15.sp,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(12.dp))
                                                                    .background(Color(0xFFF5F5F5))
                                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Explore now",
                                                                    color = Color.Black,
                                                                    fontSize = 15.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // 3. IN THE MOOD FOR
                                            item {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    ZeroSectionHeader("IN THE MOOD FOR")
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    
                                                    val moodItems = listOf(
                                                        listOf(
                                                            "North Indian" to "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=300",
                                                            "Party vibes" to "https://images.unsplash.com/photo-1481162854517-d9e353af153d?w=300"
                                                        ),
                                                        listOf(
                                                            "Romantic dining" to "https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=300",
                                                            "Asian flavours" to "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=300"
                                                        ),
                                                        listOf(
                                                            "Premium dining" to "https://images.unsplash.com/photo-1544025162-d76694265947?w=300",
                                                            "South Indian" to "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=300"
                                                        ),
                                                        listOf(
                                                            "Drink & dine" to "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=300",
                                                            "Outdoor dining" to "https://images.unsplash.com/photo-1533777857889-4be7c70b33f7?w=300"
                                                        )
                                                    )
                                                    
                                                    LazyRow(
                                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        items(moodItems) { col ->
                                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                                col.forEach { (title, url) ->
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .width(115.dp)
                                                                            .height(160.dp)
                                                                            .clip(RoundedCornerShape(16.dp))
                                                                            .background(Color.White)
                                                                            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
                                                                            .clickable {
                                                                                searchQuery = title
                                                                            }
                                                                    ) {
                                                                        Text(
                                                                            text = title,
                                                                            color = Color.Black,
                                                                            fontSize = 14.sp,
                                                                            fontWeight = FontWeight.ExtraBold,
                                                                            modifier = Modifier
                                                                                .align(Alignment.TopStart)
                                                                                .padding(10.dp)
                                                                        )
                                                                        AsyncImage(
                                                                            model = url,
                                                                            contentDescription = title,
                                                                            contentScale = ContentScale.Crop,
                                                                            modifier = Modifier
                                                                                .fillMaxWidth(0.9f)
                                                                                .height(90.dp)
                                                                                .align(Alignment.BottomEnd)
                                                                                .clip(RoundedCornerShape(topStart = 16.dp, bottomEnd = 16.dp))
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // 4. IN THE LIMELIGHT
                                            item {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    ZeroSectionHeader("IN THE LIMELIGHT")
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Card(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(180.dp)
                                                            .padding(horizontal = 16.dp)
                                                            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
                                                            .clickable {
                                                                searchQuery = "Burma Burma"
                                                            },
                                                        shape = RoundedCornerShape(16.dp)
                                                    ) {
                                                        Box(modifier = Modifier.fillMaxSize()) {
                                                            AsyncImage(
                                                                model = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800",
                                                                contentDescription = "Burma Burma",
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                            Row(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopStart)
                                                                    .padding(12.dp)
                                                                    .clip(RoundedCornerShape(6.dp))
                                                                    .background(Color(0xFF00ADB5))
                                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(11.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("Flat 40% OFF", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                            Column(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomStart)
                                                                    .padding(12.dp)
                                                                    .clip(RoundedCornerShape(10.dp))
                                                                    .background(Color.Black.copy(alpha = 0.7f))
                                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Burma Burma - Hitech City",
                                                                    color = Color.White,
                                                                    fontSize = 15.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                                Text(
                                                                    text = "Celebrating Burmese New Year",
                                                                    color = Color.LightGray,
                                                                    fontSize = 15.sp
                                                                )
                                                            }
                                                            Row(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomCenter)
                                                                    .padding(bottom = 8.dp),
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                repeat(5) { i ->
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(if (i == 1) 6.dp else 4.dp)
                                                                            .clip(CircleShape)
                                                                            .background(if (i == 1) Color.White else Color.White.copy(alpha = 0.5f))
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // 5. FEATURED AROUND YOU
                                            item {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    ZeroSectionHeader("FEATURED AROUND YOU")
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    
                                                    val featured = listOf(
                                                        mapOf(
                                                            "name" to "Krishnapatnam",
                                                            "subtitle" to "Relish authentic Telugu flavours",
                                                            "offer" to "Up to 15% OFF",
                                                            "url" to "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=400",
                                                            "color1" to "FFBF360C",
                                                            "color2" to "FFE64A19"
                                                        ),
                                                        mapOf(
                                                            "name" to "KOKO",
                                                            "subtitle" to "Discover Luxury Asian dining at its finest",
                                                            "offer" to "Flat 20% OFF",
                                                            "url" to "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=400",
                                                            "color1" to "FF3E2723",
                                                            "color2" to "FF5D4037"
                                                        )
                                                    )
                                                    
                                                    LazyRow(
                                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        items(featured) { item ->
                                                            val name = item["name"] ?: ""
                                                            val subtitle = item["subtitle"] ?: ""
                                                            val offer = item["offer"] ?: ""
                                                            val url = item["url"] ?: ""
                                                            val c1 = Color(item["color1"]!!.toLong(16))
                                                            val c2 = Color(item["color2"]!!.toLong(16))
                                                            
                                                            Box(
                                                                modifier = Modifier
                                                                    .width(260.dp)
                                                                    .height(130.dp)
                                                                    .clip(RoundedCornerShape(16.dp))
                                                                    .background(Brush.horizontalGradient(colors = listOf(c1, c2)))
                                                                    .clickable {
                                                                        searchQuery = name
                                                                    }
                                                            ) {
                                                                Row(modifier = Modifier.fillMaxSize()) {
                                                                    Column(
                                                                        modifier = Modifier
                                                                            .weight(1.2f)
                                                                            .padding(12.dp)
                                                                            .fillMaxHeight(),
                                                                        verticalArrangement = Arrangement.SpaceBetween
                                                                    ) {
                                                                        Column {
                                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                                Icon(
                                                                                    imageVector = Icons.Default.LocationOn,
                                                                                    contentDescription = null,
                                                                                    tint = Color.White,
                                                                                    modifier = Modifier.size(12.dp)
                                                                                )
                                                                                Spacer(modifier = Modifier.width(2.dp))
                                                                                Text(name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                                            }
                                                                            Spacer(modifier = Modifier.height(4.dp))
                                                                            Text(offer, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                                                            Spacer(modifier = Modifier.height(2.dp))
                                                                            Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp, lineHeight = 12.sp, maxLines = 2)
                                                                        }
                                                                        
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .clip(RoundedCornerShape(10.dp))
                                                                                .background(Color.White.copy(alpha = 0.2f))
                                                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                                                        ) {
                                                                            Text("Explore now", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                                        }
                                                                    }
                                                                    
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .weight(1f)
                                                                            .fillMaxHeight()
                                                                            .clip(RoundedCornerShape(topStart = 40.dp, bottomStart = 40.dp))
                                                                    ) {
                                                                        AsyncImage(
                                                                            model = url,
                                                                            contentDescription = name,
                                                                            contentScale = ContentScale.Crop,
                                                                            modifier = Modifier.fillMaxSize()
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // 6. MUST-TRIES IN HYDERABAD
                                            item {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    ZeroSectionHeader("MUST-TRIES IN HYDERABAD")
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    
                                                    val arches = listOf(
                                                        "Best pubs\n& bars" to "https://images.unsplash.com/photo-1514933651103-005eec06c04b?w=400",
                                                        "Iconic\nrestaurants" to "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400",
                                                        "Fine\nmicrobreweries" to "https://images.unsplash.com/photo-1531050171651-7eb99216c415?w=400"
                                                    )
                                                    val archClip = RoundedCornerShape(topStart = 65.dp, topEnd = 65.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                                                    
                                                    LazyRow(
                                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        items(arches) { (title, url) ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .width(130.dp)
                                                                    .height(190.dp)
                                                                    .clip(archClip)
                                                                    .background(Color.DarkGray)
                                                                    .clickable { searchQuery = title.replace("\n", " ") }
                                                            ) {
                                                                AsyncImage(
                                                                    model = url,
                                                                    contentDescription = title,
                                                                    contentScale = ContentScale.Crop,
                                                                    modifier = Modifier.fillMaxSize()
                                                                )
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .background(
                                                                            Brush.verticalGradient(
                                                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                                                                startY = 100f
                                                                            )
                                                                        )
                                                                )
                                                                Text(
                                                                    text = title,
                                                                    color = Color.White,
                                                                    fontSize = 15.sp,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    textAlign = TextAlign.Center,
                                                                    modifier = Modifier
                                                                        .align(Alignment.BottomCenter)
                                                                        .padding(bottom = 16.dp, start = 8.dp, end = 8.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.height(12.dp))
                                                    
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.CenterHorizontally)
                                                            .clip(RoundedCornerShape(20.dp))
                                                            .background(Color(0xFFFFF3F3))
                                                            .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(20.dp))
                                                            .clickable { searchQuery = "" }
                                                            .padding(horizontal = 20.dp, vertical = 8.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text("Explore more", color = Color(0xFFC62828), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(12.dp))
                                                        }
                                                    }
                                                }
                                            }

                                            // 7. POPULAR RESTAURANTS AROUND YOU (Filters row & list)
                                            item {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    ZeroSectionHeader("POPULAR RESTAURANTS AROUND YOU")
                                                    Spacer(modifier = Modifier.height(12.dp))
                                                    
                                                    // Filter Chips matching Image 8
                                                    LazyRow(
                                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        item {
                                                            FilterChip(
                                                                label = "Filters ▾",
                                                                selected = filterTopRated || filterParking || filterOutdoor || filterVegOnly,
                                                                onClick = { /* Toggle menu */ }
                                                            )
                                                        }
                                                        item {
                                                            FilterChip(
                                                                label = "Offers ✅",
                                                                selected = filterNoWaiting,
                                                                onClick = { filterNoWaiting = !filterNoWaiting }
                                                            )
                                                        }
                                                        item {
                                                            FilterChip(
                                                                label = "Near & Top Rated",
                                                                selected = filterTopRated,
                                                                onClick = { filterTopRated = !filterTopRated }
                                                            )
                                                        }
                                                        item {
                                                            FilterChip(
                                                                label = "Today's Deals",
                                                                selected = filterQuickWait,
                                                                onClick = { filterQuickWait = !filterQuickWait }
                                                            )
                                                        }
                                                        item {
                                                            FilterChip(
                                                                label = "Pure Veg",
                                                                selected = filterVegOnly,
                                                                onClick = { filterVegOnly = !filterVegOnly }
                                                            )
                                                        }
                                                        item {
                                                            FilterChip(
                                                                label = "Outdoor Seating",
                                                                selected = filterOutdoor,
                                                                onClick = { filterOutdoor = !filterOutdoor }
                                                            )
                                                        }
                                                        item {
                                                            FilterChip(
                                                                label = "Parking Available",
                                                                selected = filterParking,
                                                                onClick = { filterParking = !filterParking }
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Restaurant List
                                            if (filteredDiningRestaurants.isEmpty()) {
                                                item {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = ZeroTextSecondary, modifier = Modifier.size(48.dp))
                                                        Spacer(modifier = Modifier.height(12.dp))
                                                        Text("No Dine-in Restaurants Found", color = ZeroTextPrimary, fontWeight = FontWeight.Bold)
                                                        Text("Try adjusting filters or search term", color = ZeroTextSecondary, fontSize = 15.sp)
                                                    }
                                                }
                                            } else {
                                                items(filteredDiningRestaurants) { diningItem ->
                                                    DiningRestaurantCard(
                                                        item = diningItem,
                                                        onClick = {
                                                            selectedRestaurant = diningItem.restaurant
                                                            tablesList = generateTablesForRestaurant(diningItem.restaurant.id)
                                                            selectedTable = null
                                                            uiState = DiningUiState.RESERVATION_FLOW
                                                        }
                                                    )
                                                }
                                            }
                                        } // end else branch of when
                                    } // end when (activeDiningTab)
                                } // end LazyColumn

                                // Floating Map Button at the bottom center of the list matching Image 8
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 24.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(Color(0xFF00ADB5), Color(0xFF005B5C))
                                                    )
                                                )
                                                .clickable { showMapView = true }
                                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                                .shadow(8.dp, RoundedCornerShape(24.dp))
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Map,
                                                    contentDescription = "Map icon",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Map",
                                                    color = Color.White,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                DiningUiState.RESERVATION_FLOW -> {
                    selectedRestaurant?.let { rest ->
                        SmartReservationWizardSheet(
                            restaurant = rest,
                            table = selectedTable ?: generateTablesForRestaurant(rest.id).first { it.status == "Available" },
                            initialGuestCount = guestCount,
                            bookingDate = bookingDate,
                            bookingTime = bookingTime,
                            viewModel = viewModel,
                            onDismiss = {
                                uiState = DiningUiState.LIST_OR_MAP
                                selectedRestaurant = null
                                selectedTable = null
                            },
                            onReservationConfirmed = { confirmedEntity ->
                                activeReservation = confirmedEntity
                                uiState = DiningUiState.CONFIRMATION
                            }
                        )
                    }
                }
                
                DiningUiState.CONFIRMATION -> {
                    activeReservation?.let { res ->
                        ReservationConfirmationView(
                            reservation = res,
                            selectedTable = selectedTable,
                            onBackToMain = {
                                uiState = DiningUiState.LIST_OR_MAP
                                selectedRestaurant = null
                                selectedTable = null
                                activeReservation = null
                            },
                            viewModel = viewModel
                        )
                    }
                }

                DiningUiState.QR_SCANNER -> {
                    MobileScannerQrWidget(
                        viewModel = viewModel,
                        onBack = {
                            uiState = DiningUiState.LIST_OR_MAP
                        }
                    )
                }

                DiningUiState.MY_RESERVATIONS -> {
                    MyDiningReservationsView(
                        viewModel = viewModel,
                        onBack = {
                            uiState = DiningUiState.LIST_OR_MAP
                        }
                    )
                }
            }
        }

        // Realtime Table Taken alert dialog popup
        if (showUnavailableAlert) {
            AlertDialog(
                onDismissRequest = { showUnavailableAlert = false },
                icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ZeroPrimary) },
                title = { Text("Real-time Availability Alert", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text(alertMessage, color = ZeroTextPrimary) },
                confirmButton = {
                    TextButton(onClick = { showUnavailableAlert = false }) {
                        Text("OK", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = ZeroCard,
                shape = RoundedCornerShape(20.dp)
            )
        }

        // Simulated payment checkout sheet modal with automated locking state
        if (showPaymentSheet && selectedRestaurant != null && selectedTable != null) {
            SmartReservationWizardSheet(
                restaurant = selectedRestaurant!!,
                table = selectedTable!!,
                initialGuestCount = guestCount,
                bookingDate = bookingDate,
                bookingTime = bookingTime,
                viewModel = viewModel,
                onDismiss = { showPaymentSheet = false },
                onReservationConfirmed = { confirmedEntity ->
                    showPaymentSheet = false
                    
                    // Locally update selected table's status as Reserved
                    val updated = tablesList.map {
                        if (it.id == selectedTable!!.id) it.copy(status = "Reserved") else it
                    }
                    tablesList = updated

                    activeReservation = confirmedEntity
                    uiState = DiningUiState.CONFIRMATION
                }
            )
        }
    }
}

// Interactive Step Progress
@Composable
fun InteractiveStepProgress(currentStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Step 1
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (currentStep >= 1) ZeroPrimary else ZeroCardSecondary)
                    .border(1.dp, if (currentStep >= 1) ZeroPrimary else ZeroBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "1",
                    color = if (currentStep >= 1) Color.White else ZeroTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Select Table",
                color = if (currentStep >= 1) ZeroTextPrimary else ZeroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Connector line
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .padding(horizontal = 8.dp)
                .background(if (currentStep >= 2) ZeroPrimary else ZeroBorder)
        )

        // Step 2
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (currentStep >= 2) ZeroPrimary else ZeroCard)
                    .border(1.dp, if (currentStep >= 2) ZeroPrimary else ZeroBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "2",
                    color = if (currentStep >= 2) Color.White else ZeroTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Details",
                color = if (currentStep >= 2) ZeroTextPrimary else ZeroTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Legends Section
@Composable
fun FloorLegend() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem("Available", Color(0xFF66D13D))
        LegendItem("Reserved", Color(0xFFFFD54F))
        LegendItem("Occupied", Color(0xFFE57373))
        LegendItem("Cleaning", Color(0xFF9E9E9E))
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

// Pinch to zoom floor blueprint view wrapper
@Composable
fun FloorPlanView(
    tables: List<TableUiModel>,
    selectedTable: TableUiModel?,
    onSelectTable: (TableUiModel) -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val borderColor = ZeroBorder
    val textPrimaryColor = ZeroTextPrimary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Floor canvas map box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DarkBackground)
                .border(2.dp, ZeroBorder, RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.8f, 2.5f)
                        offset = if (scale > 1f) {
                            // Bound translations so we don't drag too far off
                            Offset(
                                x = (offset.x + pan.x).coerceIn(-200f * scale, 200f * scale),
                                y = (offset.y + pan.y).coerceIn(-200f * scale, 200f * scale)
                            )
                        } else {
                            Offset.Zero
                        }
                    }
                }
                .testTag("floor_plan_container")
        ) {
            // Content graphics layer affected by scale/pan
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            ) {
                // Background blueprints layout lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid points
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 15f), 0f)
                    val stroke = Stroke(width = 1f, pathEffect = pathEffect)

                    // Draw blueprint layout rooms
                    // 1. VIP Area
                    drawRect(
                        color = Color(0xFFE5A93B).copy(alpha = 0.08f),
                        topLeft = Offset(w * 0.28f, h * 0.12f),
                        size = androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.45f)
                    )
                    // VIP Border
                    drawRect(
                        color = Color(0xFFE5A93B).copy(alpha = 0.3f),
                        topLeft = Offset(w * 0.28f, h * 0.12f),
                        size = androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.45f),
                        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                    )

                    // 2. Private Dining Cabin Rooms (dashed borders)
                    drawRect(
                        color = textPrimaryColor.copy(alpha = 0.03f),
                        topLeft = Offset(w * 0.74f, h * 0.12f),
                        size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.45f)
                    )
                    drawRect(
                        color = borderColor.copy(alpha = 0.5f),
                        topLeft = Offset(w * 0.74f, h * 0.12f),
                        size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.45f),
                        style = Stroke(width = 1f, pathEffect = pathEffect)
                    )

                    // 3. Garden/Outdoor Seating (dashed green line)
                    drawRect(
                        color = Color(0xFF4CAF50).copy(alpha = 0.05f),
                        topLeft = Offset(w * 0.04f, h * 0.65f),
                        size = androidx.compose.ui.geometry.Size(w * 0.92f, h * 0.28f)
                    )
                    drawRect(
                        color = Color(0xFF4CAF50).copy(alpha = 0.3f),
                        topLeft = Offset(w * 0.04f, h * 0.65f),
                        size = androidx.compose.ui.geometry.Size(w * 0.92f, h * 0.28f),
                        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
                    )
                }

                // Decorative Infrastructure Markers
                InfrastructureMarker(label = "🚪 MAIN ENTRANCE", x = 20.dp, y = 20.dp, color = ZeroPrimary)
                InfrastructureMarker(label = "🛎️ RECEPTION", x = 140.dp, y = 20.dp, color = ZeroTextPrimary)
                InfrastructureMarker(label = "🍳 KITCHEN AREA", x = 20.dp, y = 250.dp, color = Color.LightGray)
                InfrastructureMarker(label = "🚻 WASHROOMS", x = 20.dp, y = 145.dp, color = Color.LightGray)
                InfrastructureMarker(label = "🚨 EMERGENCY EXIT", x = 255.dp, y = 20.dp, color = Color(0xFFE57373))
                InfrastructureMarker(label = "🛋️ WAITING AREA", x = 20.dp, y = 80.dp, color = Color.LightGray)

                // Layout Area Labels
                Text(
                    text = "⭐ VIP SEATING",
                    color = Color(0xFFE5A93B),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.offset(x = 110.dp, y = 60.dp)
                )
                Text(
                    text = "🪟 WINDOW SEATING",
                    color = Color(0xFF00ADB5),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 10.dp, y = 185.dp)
                )
                Text(
                    text = "🚪 PRIVATE CABINS",
                    color = ZeroTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 245.dp, y = 185.dp)
                )
                Text(
                    text = "🌿 GARDEN & ROOFTOP SEATING",
                    color = Color(0xFF4CAF50),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = 10.dp, y = 300.dp)
                )

                // Render each table at mapped coordinates
                tables.forEach { table ->
                    val isSelected = selectedTable?.id == table.id
                    TableShapeComponent(
                        table = table,
                        isSelected = isSelected,
                        onClick = { onSelectTable(table) },
                        modifier = Modifier.offset(x = (table.xOffset / 1.8f).dp, y = (table.yOffset / 1.15f).dp)
                    )
                }
            }

            // Zoom/Pinch visual instructions overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ZoomIn, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pinch to Zoom & Drag", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Quick reset zoom/pan floating button
            if (scale != 1f || offset != Offset.Zero) {
                IconButton(
                    onClick = {
                        scale = 1f
                        offset = Offset.Zero
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(ZeroPrimary)
                        .size(32.dp)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset", tint = Color.Black, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// Table Shape Composable representing exact styles with interactive chairs clustered
@Composable
fun TableShapeComponent(
    table: TableUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tableColor = when (table.status) {
        "Available" -> Color(0xFF66D13D)
        "Reserved" -> Color(0xFFFFD54F)
        "Occupied" -> Color(0xFFE57373)
        "Unavailable" -> Color(0xFF9E9E9E)
        else -> Color.Gray
    }

    // Glowing border for selected table
    val borderBrush = if (isSelected) {
        Brush.sweepGradient(listOf(ZeroPrimary, Color.Cyan, ZeroPrimary))
    } else {
        Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    }

    val glowModifier = if (isSelected) {
        Modifier
            .shadow(12.dp, RoundedCornerShape(12.dp), ambientColor = ZeroPrimary, spotColor = ZeroPrimary)
            .border(2.5.dp, borderBrush, RoundedCornerShape(12.dp))
    } else {
        Modifier
    }

    // Box containing table and clustered chairs
    Box(
        modifier = modifier
            .then(glowModifier)
            .clickable { onClick() }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Render chairs first in background
        ChairsLayout(tableShape = table.shape, capacity = table.capacity, statusColor = tableColor)

        // Draw the main table shape on top
        Box(
            modifier = Modifier
                .size(width = if (table.shape == "Rectangle" || table.shape == "Sofa") 48.dp else 34.dp, height = 34.dp)
                .clip(if (table.shape == "Round") CircleShape else RoundedCornerShape(6.dp))
                .background(tableColor)
                .border(
                    width = 1.dp,
                    color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.2f),
                    shape = if (table.shape == "Round") CircleShape else RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(
                    text = table.tableNumber,
                    color = if (table.status == "Available") Color.Black else Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                // Small indicator of capacity
                Text(
                    text = "👤${table.capacity}",
                    color = if (table.status == "Available") Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Render visual chairs around the table
@Composable
fun ChairsLayout(tableShape: String, capacity: Int, statusColor: Color) {
    Box(modifier = Modifier.size(width = if (tableShape == "Rectangle" || tableShape == "Sofa") 64.dp else 46.dp, height = 46.dp)) {
        val chairColor = statusColor.copy(alpha = 0.5f)
        val chairSize = 7.dp

        when (capacity) {
            2 -> {
                // Left & Right chairs
                Box(modifier = Modifier.align(Alignment.CenterStart).size(chairSize).clip(CircleShape).background(chairColor))
                Box(modifier = Modifier.align(Alignment.CenterEnd).size(chairSize).clip(CircleShape).background(chairColor))
            }
            4 -> {
                // Top, bottom, left, right chairs
                Box(modifier = Modifier.align(Alignment.TopCenter).size(chairSize).clip(CircleShape).background(chairColor))
                Box(modifier = Modifier.align(Alignment.BottomCenter).size(chairSize).clip(CircleShape).background(chairColor))
                Box(modifier = Modifier.align(Alignment.CenterStart).size(chairSize).clip(CircleShape).background(chairColor))
                Box(modifier = Modifier.align(Alignment.CenterEnd).size(chairSize).clip(CircleShape).background(chairColor))
            }
            6 -> {
                // Long rectangle style. 3 top, 3 bottom chairs
                Row(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                }
                Row(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                }
            }
            else -> {
                // For VIP Table 8 capacity: clustered chairs
                Row(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                }
                Row(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                    Box(modifier = Modifier.size(chairSize).clip(CircleShape).background(chairColor))
                }
                Box(modifier = Modifier.align(Alignment.CenterStart).size(chairSize).clip(CircleShape).background(chairColor))
                Box(modifier = Modifier.align(Alignment.CenterEnd).size(chairSize).clip(CircleShape).background(chairColor))
            }
        }
    }
}

// Decorative infrastructure nodes on blueprint map
@Composable
fun InfrastructureMarker(label: String, x: androidx.compose.ui.unit.Dp, y: androidx.compose.ui.unit.Dp, color: Color) {
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .border(0.5.dp, color.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(text = label, color = color, fontSize = 7.sp, fontWeight = FontWeight.Black)
    }
}

// Booking Confirmation Success Page
@Composable
fun BookingSummaryScreen(
    reservation: DiningReservationEntity,
    selectedTable: TableUiModel?,
    onBackToMain: () -> Unit,
    viewModel: ZeroViewModel
) {
    var checkInDone by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Actions mock notifications
    var showSuccessToast by remember { mutableStateOf(false) }
    var toastText by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Glowing success ring
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(ZeroPrimary.copy(alpha = 0.15f))
                    .border(2.dp, ZeroPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = ZeroPrimary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Reservation Confirmed! 🎉",
                color = ZeroTextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Table locked securely. Walk in, skip all waiting queues.",
                color = ZeroTextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Core Ticket glass card
            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth().border(1.dp, ZeroBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Header ticket details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BOOKING ID", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(reservation.reservationId, color = ZeroPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (checkInDone) Color(0xFF4CAF50).copy(alpha = 0.15f) else ZeroPrimary.copy(alpha = 0.15f))
                                .border(1.dp, if (checkInDone) Color(0xFF4CAF50) else ZeroPrimary, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (checkInDone) "CHECKED IN" else "CONFIRMED",
                                color = if (checkInDone) Color(0xFF4CAF50) else ZeroPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Divider(color = ZeroBorder, modifier = Modifier.padding(vertical = 16.dp))

                    // Deep visual ticket info table
                    TicketRow(label = "Restaurant", val1 = reservation.restaurantName)
                    TicketRow(label = "Reserved Table", val1 = "Table ${selectedTable?.tableNumber ?: "T01"} (${selectedTable?.area ?: "VIP Area"})")
                    TicketRow(label = "Schedule", val1 = "${reservation.date}, ${reservation.time}")
                    TicketRow(label = "Guests Capacity", val1 = "${reservation.guestsCount} Guests")
                    TicketRow(label = "Est. Seating Time", val1 = "Immediate (0 wait-time)")
                    TicketRow(label = "Dining Duration", val1 = "2 Hours Slot")
                    TicketRow(label = "Special Upgrade", val1 = if (reservation.specialNotes.contains("Upgrades:")) reservation.specialNotes.substringBefore(". Notes:") else "Standard Table Setup")

                    Divider(color = ZeroBorder, modifier = Modifier.padding(vertical = 16.dp))

                    // Stylized vector High-Tech QR code
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "STAFF SCAN QR FOR INSTANT CHECK-IN",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Compose drawn QR
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Draw futuristic visual QR matrix
                                drawRect(color = Color.Black, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(35f, 35f))
                                drawRect(color = Color.Black, topLeft = Offset(w - 35f, 0f), size = androidx.compose.ui.geometry.Size(35f, 35f))
                                drawRect(color = Color.Black, topLeft = Offset(0f, h - 35f), size = androidx.compose.ui.geometry.Size(35f, 35f))

                                // Random dotted grid matrix
                                for (x in 3..w.toInt() - 3 step 15) {
                                    for (y in 3..h.toInt() - 3 step 15) {
                                        // Draw square pixel matrices randomly
                                        if ((x * y).hashCode() % 3 == 0) {
                                            drawRect(
                                                color = Color.Black,
                                                topLeft = Offset(x.toFloat(), y.toFloat()),
                                                size = androidx.compose.ui.geometry.Size(10f, 10f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Arrive by ${reservation.time}. Slot locked securely.",
                            color = ZeroPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action row buttons: Download, Share, Calendar, Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButtonAction(icon = Icons.Default.Download, label = "Save", onClick = {
                    showSuccessToast = true
                    toastText = "💾 Reservation PDF saved to device storage!"
                }, modifier = Modifier.weight(1f))

                IconButtonAction(icon = Icons.Default.Share, label = "Share", onClick = {
                    showSuccessToast = true
                    toastText = "✉️ Sharing invite link copied to clipboard!"
                }, modifier = Modifier.weight(1f))

                IconButtonAction(icon = Icons.Default.CalendarMonth, label = "Calendar", onClick = {
                    showSuccessToast = true
                    toastText = "🗓️ Booking event added to your Google Calendar!"
                }, modifier = Modifier.weight(1f))

                IconButtonAction(icon = Icons.Default.Navigation, label = "Navigate", onClick = {
                    showSuccessToast = true
                    toastText = "🧭 Navigation path initiated in background map!"
                }, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Interactive Check-In trigger button for arriving
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                border = BoxBorder(1.dp, ZeroBorder, RoundedCornerShape(16.dp)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Arrived at the Restaurant? 📍",
                        color = ZeroTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Show this screen to the restaurant staff OR tap the check-in button below to auto-verify via Bluetooth radar.",
                        color = ZeroTextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Button(
                        onClick = {
                            checkInDone = true
                            viewModel.sendDiningNotification(
                                "Table Checked In! 🍽️",
                                "Welcome to ${reservation.restaurantName}! Your table ${selectedTable?.tableNumber ?: "T01"} is occupied. Walk in and sit immediately."
                            )
                        },
                        enabled = !checkInDone,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("check_in_button")
                    ) {
                        Text(
                            text = if (checkInDone) "✓ Table Checked-In & Occupied" else "Arrive & Check-In Now",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Return button
            TextButton(
                onClick = onBackToMain,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).testTag("back_to_dining_hub_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Return to Fastest Dining Hub", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Action Toast Banner
        AnimatedVisibility(
            visible = showSuccessToast,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZeroPrimary)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(toastText, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "DISMISS",
                        color = Color.Black,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.clickable { showSuccessToast = false }
                    )
                }
            }

            // Auto dismiss toast
            LaunchedEffect(showSuccessToast) {
                if (showSuccessToast) {
                    delay(3500)
                    showSuccessToast = false
                }
            }
        }
    }
}

@Composable
fun TicketRow(label: String, val1: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = ZeroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(val1, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun IconButtonAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ZeroCard)
            .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Simulated checkout flow dialog sheet modal
@Composable
fun CheckoutModal(
    restaurantName: String,
    table: TableUiModel?,
    guestCount: Int,
    bookingDate: String,
    bookingTime: String,
    addons: Set<String>,
    onDismiss: () -> Unit,
    onPaymentComplete: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var progressMsg by remember { mutableStateOf("Locking Table ${table?.tableNumber ?: "T01"} securely... 🔒") }

    LaunchedEffect(step) {
        if (step == 1) {
            delay(1200)
            progressMsg = "Establishing Realtime sync via Supabase... 🌐"
            step = 2
        } else if (step == 2) {
            delay(1000)
            progressMsg = "Completing transaction fees... 💳"
            step = 3
        } else if (step == 3) {
            delay(800)
            onPaymentComplete()
        }
    }

    AlertDialog(
        onDismissRequest = {}, // Force non-cancellable during secure table lock
        confirmButton = {},
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = ZeroPrimary, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Instant Checkout Processing",
                    color = ZeroTextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = progressMsg,
                    color = ZeroPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "Table lock secures your seat. If checkout is closed, the table becomes available again instantly.",
                    color = ZeroTextSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        },
        containerColor = DarkBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.border(1.dp, ZeroPrimary, RoundedCornerShape(24.dp))
    )
}

// Simple layout area text boxes on blueprint plan
@Composable
fun FloorAreaLabel(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(text = text, color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

// Visual layout components
@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) ZeroPrimary.copy(alpha = 0.2f) else ZeroCard)
            .border(1.dp, if (selected) ZeroPrimary else ZeroBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                color = if (selected) ZeroPrimary else ZeroTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun DiningRestaurantCard(
    item: DineInRestaurantWrapper,
    onClick: () -> Unit
) {
    val rest = item.restaurant
    var isFavorite by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("dining_restaurant_card_${rest.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ZeroCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, ZeroBorder)
    ) {
        Column {
            // Real Image Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = rest.imageUrl,
                    contentDescription = rest.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Left: PRO / Discount Tags & Top Right: Favorite
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (rest.isPremium) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Black.copy(alpha = 0.8f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "PRO DINE-IN",
                                    color = Color(0xFFFFD700),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        
                        val discount = rest.discountText.ifEmpty { item.diningOffers }
                        if (discount.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF16A34A))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = discount.uppercase(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { isFavorite = !isFavorite },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f))
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color.Red else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Table Availability Badge (bottom right)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (item.availableTables > 0) Color(0xFF16A34A) else Color(0xFFEF4444))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (item.availableTables > 0) "${item.availableTables} Tables Left" else "Restaurant Full",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Waiting Time Overlay (bottom left)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Wait time",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (item.waitTimeMins == 0) "Immediate Seating" else "Wait: ${item.waitTimeMins} Mins",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Info details below Image
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rest.name,
                            color = ZeroTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${rest.cuisine} • ₹${item.priceForTwo} for two",
                            color = ZeroTextSecondary,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Rating Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF16A34A))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = rest.rating.toString(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Preparation Time Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = "Prep time",
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Prep Time: ${rest.prepTime}",
                            color = ZeroTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = "${rest.distance} km away",
                        color = Color(0xFF16A34A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prominent "Book Now" Button to fulfill requirement
                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("dining_restaurant_book_button_${rest.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF16A34A),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventSeat,
                            contentDescription = "Seat icon",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Book Now",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveDiningMapView(
    restaurants: List<DineInRestaurantWrapper>,
    onSelectRestaurant: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItem by remember { mutableStateOf<DineInRestaurantWrapper?>(restaurants.firstOrNull()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val gridColor = ZeroBorder.copy(alpha = 0.3f)
                val circleColor = ZeroPrimary.copy(alpha = 0.05f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2
                    val cy = h / 2

                    drawRect(color = DarkBorder)
                    drawLine(color = gridColor, start = Offset(0f, cy), end = Offset(w, cy), strokeWidth = 1f)
                    drawLine(color = gridColor, start = Offset(cx, 0f), end = Offset(cx, h), strokeWidth = 1f)

                    drawCircle(color = circleColor, radius = cx * 0.3f, center = center)
                    drawCircle(color = circleColor, radius = cx * 0.6f, center = center)
                    drawCircle(color = circleColor, radius = cx * 0.9f, center = center)
                }

                restaurants.forEachIndexed { index, item ->
                    val offsetX = when (index) {
                        0 -> (-100).dp
                        1 -> 120.dp
                        2 -> (-60).dp
                        3 -> 80.dp
                        4 -> (-120).dp
                        5 -> 40.dp
                        else -> 0.dp
                    }
                    val offsetY = when (index) {
                        0 -> (-120).dp
                        1 -> (-80).dp
                        2 -> 100.dp
                        3 -> 140.dp
                        4 -> 20.dp
                        5 -> (-40).dp
                        else -> 0.dp
                    }

                    val isSelected = selectedItem?.restaurant?.id == item.restaurant.id

                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(x = offsetX, y = offsetY)
                            .clickable { selectedItem = item }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ZeroPrimary else ZeroCard)
                                    .border(1.dp, if (isSelected) Color.White else ZeroBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.restaurant.logoUrl, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (item.availableTables > 0) "🟢 ${item.availableTables} T" else "🔴 Full",
                                        color = if (isSelected) Color.White else ZeroTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) ZeroPrimary else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(ZeroPrimary)
                        .border(2.dp, Color.White, CircleShape)
                )
            }
        }

        selectedItem?.let { item ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                Card(
                    onClick = { onSelectRestaurant(item.restaurant.id) },
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    shape = RoundedCornerShape(20.dp),
                    border = BoxBorder(1.dp, ZeroPrimary, RoundedCornerShape(20.dp)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = item.restaurant.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.restaurant.name,
                                color = ZeroTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${item.restaurant.cuisine} • ${item.restaurant.distance} km",
                                color = ZeroTextSecondary,
                                fontSize = 14.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (item.availableTables > 0) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFFE57373).copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (item.availableTables > 0) "${item.availableTables} Tables Left" else "Restaurant Full",
                                        color = if (item.availableTables > 0) Color(0xFF4CAF50) else Color(0xFFE57373),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Wait: ${item.waitTimeMins}m",
                                    color = ZeroPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// Top level data wrapper class for Dining restaurants
data class DineInRestaurantWrapper(
    val restaurant: Restaurant,
    val availableTables: Int,
    val waitTimeMins: Int,
    val priceForTwo: Int,
    val diningOffers: String,
    val facilities: List<String>,
    val isVegOnly: Boolean
)

// Helper composables
@Composable
fun PaddingBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
fun BoxBorder(width: androidx.compose.ui.unit.Dp, color: Color, shape: RoundedCornerShape) =
    androidx.compose.foundation.BorderStroke(width, color)

@Composable
fun DiningDashboardTabs(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(ZeroCard, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val tabs = listOf(
            Triple("explore", "Dine-In Explore", Icons.Default.Restaurant),
            Triple("smart_hub", "Smart Hub", Icons.Default.CompareArrows),
            Triple("journey", "Live Journey & Social", Icons.Default.DirectionsCar)
        )

        tabs.forEach { (tabId, label, icon) ->
            val isSelected = selectedTab == tabId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) ZeroPrimary else Color.Transparent)
                    .clickable { onTabSelected(tabId) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color.Black else ZeroTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        color = if (isSelected) Color.Black else ZeroTextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}



@Composable
fun LiveJourneyDashboard(
    viewModel: ZeroViewModel,
    restaurants: List<DineInRestaurantWrapper> = emptyList(),
    onSelectRestaurant: (String) -> Unit = {},
    onNavigateToExplore: () -> Unit,
    chatLog: List<String>,
    onChatInputChanged: (String) -> Unit,
    chatMessageInput: String,
    onSendMessage: () -> Unit,
    invitedFriendsList: List<String>,
    onFriendNameInputChanged: (String) -> Unit,
    friendNameInput: String,
    onAddFriend: () -> Unit,
    splitBillTotal: String,
    onSplitBillTotalChanged: (String) -> Unit,
    splitGuestsCount: String,
    onSplitGuestsCountChanged: (String) -> Unit,
    isAddedToCalendar: Boolean,
    onAddToCalendar: () -> Unit,
    journeyState: String,
    onJourneyStateChanged: (String) -> Unit,
    journeyDistanceKm: Float,
    onJourneyDistanceKmChanged: (Float) -> Unit,
    journeyEtaMins: Int,
    onJourneyEtaMinsChanged: (Int) -> Unit,
    journeyTrafficCondition: String,
    onJourneyTrafficConditionChanged: (String) -> Unit
) {
    val activeReservation = viewModel.diningReservations.collectAsStateWithLifecycle(initialValue = emptyList()).value.firstOrNull { it.status != "CANCELLED" && it.status != "DINING_COMPLETED" }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (activeReservation == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZeroPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(ZeroPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.DirectionsBike,
                            contentDescription = null,
                            tint = ZeroPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Active Food Order or Table Booking",
                        color = ZeroTextPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select a restaurant below to book a table or pre-order food to start tracking your Live Journey in real time!",
                        color = ZeroTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            Text(
                text = "Available Restaurants for Live Journey",
                color = ZeroTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            restaurants.forEach { item ->
                val rest = item.restaurant
                Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ZeroBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectRestaurant(rest.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AsyncImage(
                                model = rest.imageUrl,
                                contentDescription = rest.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rest.name,
                                    color = ZeroTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${rest.cuisine} • ${"%.1f".format(rest.distance)} km away",
                                    color = ZeroTextSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF388E3C))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "★ ${rest.rating}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "⚡ ${item.waitTimeMins}m ETA",
                                        color = ZeroPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    viewModel.reserveTable(
                                        restaurantId = rest.id,
                                        restaurantName = rest.name,
                                        imageUrl = rest.imageUrl,
                                        date = "Today",
                                        time = "7:30 PM",
                                        guestsCount = 2,
                                        seatingPreference = "Indoor",
                                        specialOccasion = "Dinner",
                                        specialNotes = "Live Journey reservation"
                                    )
                                    android.widget.Toast.makeText(context, "Table Booked! Live Journey Started for ${rest.name}", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Book Table & Track", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { onSelectRestaurant(rest.id) },
                                border = BorderStroke(1.dp, ZeroPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Fastfood, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Order Food", color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            // ACTIVE BOOKING DETAILS & LIVE JOURNEY SIMULATION
            Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ZeroPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(ZeroPrimary.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                    Text(text = "🎯", fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(activeReservation.restaurantName, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Status: ${activeReservation.status}", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            // Calendar Integration Button
                            if (!isAddedToCalendar) {
                                Button(
                                    onClick = onAddToCalendar,
                                    colors = ButtonDefaults.buttonColors(containerColor = ZeroBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = ZeroTextPrimary, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sync", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF4CAF50).copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Synced ✓", color = Color(0xFF4CAF50), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Divider(color = ZeroBorder, modifier = Modifier.padding(vertical = 12.dp))

                        // Dynamic Tracker UI
                        Text("Live Journey Simulator", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Track remaining distance, estimated arrival, and traffic on your way.",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Current Simulation State display
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ZeroBorder.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Distance: ${"%.1f".format(journeyDistanceKm)} km", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("ETA: $journeyEtaMins mins", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(journeyTrafficCondition, fontSize = 15.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))

                                // Dotted dynamic map progress bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.dp)
                                            .background(ZeroBorder)
                                    )
                                    val progressFraction = ((4.5f - journeyDistanceKm) / 4.5f).coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progressFraction)
                                            .height(3.dp)
                                            .background(ZeroPrimary)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (LocalContext.current.resources.displayMetrics.widthPixels * 0.18f * progressFraction).dp)
                                    ) {
                                        Text("🚗", fontSize = 14.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Trigger Simulator State Buttons
                        Text("Advance Simulation State:", color = ZeroTextSecondary, fontSize = 15.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val simulationSteps = listOf(
                                Triple("Journey Started", 4.0f, 13),
                                Triple("10 Mins Away", 2.8f, 10),
                                Triple("5 Mins Away", 1.2f, 5),
                                Triple("Arrived 🏁", 0.0f, 0)
                            )
                            simulationSteps.forEach { (stepName, dist, eta) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (journeyState == stepName) ZeroPrimary else ZeroCard)
                                        .border(1.dp, if (journeyState == stepName) ZeroPrimary else ZeroBorder, RoundedCornerShape(8.dp))
                                        .clickable {
                                            onJourneyStateChanged(stepName)
                                            onJourneyDistanceKmChanged(dist)
                                            onJourneyEtaMinsChanged(eta)
                                            if (dist == 0.0f) {
                                                onJourneyTrafficConditionChanged("Arrived 🎉")
                                                // Automatically simulate GPS fence enter upon reaching destination
                                                viewModel.simulateGeofenceTrigger(activeReservation.reservationId)
                                            } else if (dist < 2.0f) {
                                                onJourneyTrafficConditionChanged("Heavy Traffic 🔴")
                                            } else {
                                                onJourneyTrafficConditionChanged("Light Traffic 🟢")
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = stepName,
                                        color = if (journeyState == stepName) Color.Black else ZeroTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

            // SOCIAL DINING: INVITE FRIENDS & SPLIT BILL
            Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ZeroBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.People, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Social Dining & Split Bill",
                                color = ZeroTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Invite friends to your live table reservation and compute shares instantly",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Invited list
                        Text("Active Guests attending:", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            invitedFriendsList.forEach { f ->
                                Box(
                                    modifier = Modifier
                                        .background(ZeroBorder.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(f, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZeroTextField(
                                value = friendNameInput,
                                onValueChange = onFriendNameInputChanged,
                                placeholder = "Add guest name...",
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onAddFriend,
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text("Add", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        Divider(color = ZeroBorder, modifier = Modifier.padding(vertical = 12.dp))

                        // Split Bill Engine
                        Text("Instant Bill Split Share", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Total Bill (₹)", color = ZeroTextSecondary, fontSize = 15.sp)
                                ZeroTextField(
                                    value = splitBillTotal,
                                    onValueChange = onSplitBillTotalChanged,
                                    placeholder = "₹ Total Amount",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No of Guests", color = ZeroTextSecondary, fontSize = 15.sp)
                                ZeroTextField(
                                    value = splitGuestsCount,
                                    onValueChange = onSplitGuestsCountChanged,
                                    placeholder = "Guests",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Share computation result
                        val totalVal = splitBillTotal.toDoubleOrNull() ?: 0.0
                        val countVal = splitGuestsCount.toIntOrNull() ?: 1
                        val individualShare = if (countVal > 0) totalVal / countVal else totalVal

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(ZeroPrimary.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Per Person Share: ₹${"%.2f".format(individualShare)}",
                                color = ZeroPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

            // IN-APP RES HOST LIVE CHAT
            Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ZeroBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live Restaurant Host Chat",
                                color = ZeroTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Send special table setup requests directly to the restaurant host",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Chat Log Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(ZeroBorder.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(chatLog) { logMsg ->
                                    val isUser = logMsg.startsWith("User:")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isUser) ZeroPrimary else ZeroCard)
                                                .border(1.dp, ZeroBorder, RoundedCornerShape(8.dp))
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = logMsg.substringAfter(":").trim(),
                                                color = if (isUser) Color.Black else ZeroTextPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZeroTextField(
                                value = chatMessageInput,
                                onValueChange = onChatInputChanged,
                                placeholder = "Type table setup request...",
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onSendMessage,
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text("Send", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
        }
    }
}

@Composable
fun ZeroSectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0xFFBDBDBD))
                    )
                )
        )
        Text(
            text = title,
            color = Color(0xFF616161),
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFBDBDBD), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun DiningLocationHeader(
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onToggleDayMode: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Location",
                tint = Color(0xFF16A34A),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Shapur Nagar",
                        color = ZeroTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Dropdown",
                        tint = ZeroTextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Bonthapalle",
                    color = ZeroTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Day Toggle
            // Day/Night Toggle
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZeroCardSecondary)
                    .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                    .clickable { onToggleDayMode() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isLightThemeActive) Icons.Default.WbSunny else Icons.Default.DarkMode,
                        contentDescription = "Theme Mode",
                        tint = if (isLightThemeActive) Color(0xFFE5A93B) else Color(0xFFFFD54F),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isLightThemeActive) "DAY" else "NIGHT",
                        color = ZeroTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Notifications
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ZeroCardSecondary)
                    .border(1.dp, ZeroBorder, CircleShape)
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = ZeroTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    // Notification red badge
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .align(Alignment.TopEnd)
                    )
                }
            }

            // Avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF16A34A))
                    .clickable { onProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "D",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RedesignedDiningHero(
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("All", "Bestseller", "Salads", "Bowls", "Beverages", "Desserts")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            // Background Image
            AsyncImage(
                model = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800&auto=format&fit=crop&q=80",
                contentDescription = "Premium restaurant photography",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            
            // Dark Gradient Overlay matching image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF16A34A).copy(alpha = 0.8f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "DINE-IN REDEFINED",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Fastest Dining ⚡",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Order ahead. We'll have it ready when you arrive.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Search & Chips
                Column {
                    // Search Input Field
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChanged,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color(0xFF0F172A),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search dishes, cuisines...",
                                        color = Color.Gray,
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        )
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice search",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filter",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFF16A34A) else Color.White.copy(alpha = 0.2f))
                                    .clickable { onCategorySelected(cat) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class BenefitModel(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@Composable
fun BenefitsCardsSection() {
    val benefits = listOf(
        BenefitModel("Real-time ETA", "Instant route tracking", Icons.Default.DirectionsBike, Color(0xFFE0F2FE)),
        BenefitModel("Zero Waiting", "Skip any queues", Icons.Default.FlashOn, Color(0xFFFEF9C3)),
        BenefitModel("Freshly Prepared", "Hot food guaranteed", Icons.Default.LocalDining, Color(0xFFDCFCE7)),
        BenefitModel("Table Ready", "Assigned seating", Icons.Default.EventSeat, Color(0xFFF3E8FF)),
        BenefitModel("Pre-order", "Book meals in advance", Icons.Default.ShoppingCart, Color(0xFFFFE4E6)),
        BenefitModel("Live Kitchen", "Watch stream online", Icons.Default.Videocam, Color(0xFFE0F2FE))
    )
    
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = "Dine-In Benefits ✨",
            color = ZeroTextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(benefits) { ben ->
                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .height(110.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ben.color.copy(alpha = 0.9f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ben.icon,
                                contentDescription = ben.title,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        
                        Column {
                            Text(
                                text = ben.title,
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ben.description,
                                color = Color.DarkGray,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAccessSection(
    onExploreClick: () -> Unit,
    onBookTableClick: () -> Unit,
    onSmartHubClick: () -> Unit,
    onLiveJourneyClick: () -> Unit,
    onQrScanClick: () -> Unit
) {
    val items = listOf(
        Triple("Explore", Icons.Default.Explore, onExploreClick),
        Triple("Book Table", Icons.Default.EventSeat, onBookTableClick),
        Triple("Smart Hub", Icons.Default.DeviceHub, onSmartHubClick),
        Triple("Journey", Icons.Default.DirectionsBike, onLiveJourneyClick),
        Triple("QR Scan", Icons.Default.QrCodeScanner, onQrScanClick)
    )
    
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = "Quick Access ⚡",
            color = ZeroTextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (label, icon, action) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { action() }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF16A34A).copy(alpha = 0.1f))
                            .border(1.dp, Color(0xFF16A34A).copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        color = ZeroTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun RedesignedCategorySelector(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf(
        "Nearby Restaurants",
        "Featured Restaurants",
        "Recommended",
        "Top Rated",
        "Fastest Serving",
        "Luxury Dining",
        "Family Dining",
        "Cafés",
        "Rooftop Dining",
        "Fine Dining"
    )
    
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = "Categories 🍽️",
            color = ZeroTextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF16A34A) else ZeroCardSecondary)
                        .border(1.dp, if (isSelected) Color.Transparent else ZeroBorder, RoundedCornerShape(20.dp))
                        .clickable { onCategorySelected(cat) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else ZeroTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DiningHeroSection(
    searchQuery: String,
    onPromoCardClick: () -> Unit
) {
    // Keep compatible definition to avoid any import/reference errors on outer layout layers
}

@Composable
fun DiningHeaderRow(
    supabaseStatus: String,
    showMapView: Boolean,
    onQrScanClick: () -> Unit,
    onMapViewClick: () -> Unit,
    onMyBookingsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "DINE-IN REDEFINED",
                color = ZeroPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Fastest Dining ⚡",
                color = ZeroTextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .background(
                        if (supabaseStatus == "CONNECTED") Color(0xFF1B5E20) else ZeroCard,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            if (supabaseStatus == "CONNECTED") Color(0xFF4CAF50) else ZeroPrimary,
                            CircleShape
                        )
                )
                Text(
                    text = "SUPABASE: $supabaseStatus",
                    color = if (supabaseStatus == "CONNECTED") Color(0xFFA5D6A7) else ZeroTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Map View Switcher & QR Scanner Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onQrScanClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZeroCard,
                    contentColor = ZeroPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.testTag("qr_scanner_launch_button")
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Launch QR scanner",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "QR Scan",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onMapViewClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showMapView) ZeroPrimary else ZeroCard,
                    contentColor = if (showMapView) Color.Black else ZeroTextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.testTag("dining_map_toggle")
            ) {
                Icon(
                    imageVector = if (showMapView) Icons.Default.List else Icons.Default.Map,
                    contentDescription = "Map view toggle",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showMapView) "List View" else "Map View",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onMyBookingsClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZeroCard,
                    contentColor = ZeroPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.testTag("my_bookings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Book,
                    contentDescription = "My bookings",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "My Bookings",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
