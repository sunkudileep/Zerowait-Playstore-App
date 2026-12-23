package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.data.Restaurant
import com.example.ui.components.*
import com.example.ui.motion.*
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.viewmodel.Coupon
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ZeroViewModel,
    onNavigateToRestaurant: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToOffers: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeSection by viewModel.activeSection.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val addresses by viewModel.addresses.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()

    // Smart Context State Collection
    val isLiveLocationEnabled by viewModel.isLiveLocationEnabled.collectAsState()
    val isSmartDetectorEnabled by viewModel.isSmartDetectorEnabled.collectAsState()
    val activeLocationType by viewModel.activeLocationType.collectAsState()
    val currentWeather by viewModel.currentWeather.collectAsState()
    val currentDayOfWeek by viewModel.currentDayOfWeek.collectAsState()
    val simulatedTime by viewModel.simulatedTime.collectAsState()
    val smartContextCards by viewModel.smartContextCards.collectAsState()
    val locationPermissionStatus by viewModel.locationPermissionStatus.collectAsState()

    val showNearWorkAlert by viewModel.showNearWorkAlert.collectAsState()
    val showTravelAlert by viewModel.showTravelAlert.collectAsState()
    val showFrequentLocationSaveAlert by viewModel.showFrequentLocationSaveAlert.collectAsState()
    val birthdaySimulated by viewModel.birthdaySimulated.collectAsState()
    val anniversarySimulated by viewModel.anniversarySimulated.collectAsState()

    // Filter states
    val selectedCuisine by viewModel.selectedCuisine.collectAsState()
    val maxDistance by viewModel.maxDistance.collectAsState()
    val maxDeliveryTime by viewModel.maxDeliveryTime.collectAsState()
    val minRating by viewModel.minRating.collectAsState()
    val maxPrice by viewModel.maxPrice.collectAsState()
    val offersOnly by viewModel.offersOnly.collectAsState()
    val freeDeliveryOnly by viewModel.freeDeliveryOnly.collectAsState()
    val openNowOnly by viewModel.openNowOnly.collectAsState()
    val pureVegOnly by viewModel.pureVegOnly.collectAsState()
    val nonVegOnly by viewModel.nonVegOnly.collectAsState()
    val fastDeliveryOnly by viewModel.fastDeliveryOnly.collectAsState()
    val newlyAddedOnly by viewModel.newlyAddedOnly.collectAsState()
    val premiumOnly by viewModel.premiumOnly.collectAsState()
    val topRatedOnly by viewModel.topRatedOnly.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()

    var showAddressSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showInteractiveMap by remember { mutableStateOf(false) }
    val defaultAddress = addresses.find { it.isDefault } ?: addresses.firstOrNull()

    val context = LocalContext.current
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                val spokenText = results[0]
                viewModel.updateSearchQuery(spokenText)
            }
        }
    }

    // 1. Core Reactive Filtering and Sorting Logic based on Selected Location & Filters
    val filteredRestaurants = remember(
        searchQuery,
        selectedCuisine,
        maxDistance,
        maxDeliveryTime,
        minRating,
        maxPrice,
        offersOnly,
        freeDeliveryOnly,
        openNowOnly,
        pureVegOnly,
        nonVegOnly,
        fastDeliveryOnly,
        newlyAddedOnly,
        premiumOnly,
        topRatedOnly,
        sortBy,
        viewModel.catalogRestaurants
    ) {
        viewModel.catalogRestaurants.filter { rest ->
            // MUST deliver to user's address (distance <= deliveryRadius)
            val matchesLocation = rest.distance <= rest.deliveryRadius
            if (!matchesLocation) return@filter false

            // Kitchen must be active, open, verified and accepting orders
            val matchesOperational = rest.isOpen && rest.isActive && rest.isVerified && rest.acceptingOrders
            if (!matchesOperational) return@filter false

            // Text Query Search matching restaurants, dishes, cuisines or categories
            val matchesSearch = searchQuery.isBlank() ||
                    rest.name.contains(searchQuery, ignoreCase = true) ||
                    rest.cuisine.contains(searchQuery, ignoreCase = true) ||
                    rest.menuItems.any {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
                    }

            // Specific Cuisines Filtering
            val matchesCuisine = selectedCuisine == null || rest.cuisine.contains(selectedCuisine!!, ignoreCase = true)

            // Distance threshold
            val matchesDistance = maxDistance == null || rest.distance <= maxDistance!!

            // Delivery Prep/Arrival Time Threshold
            val basePrep = rest.prepTime.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 12
            val estTime = (rest.distance * 6 + basePrep).toInt()
            val matchesDeliveryTime = maxDeliveryTime == null || estTime <= maxDeliveryTime!!

            // Rating
            val matchesRating = minRating == null || rest.rating >= minRating!!

            // Budget/Price (min order amount)
            val matchesPrice = maxPrice == null || rest.minOrderAmount <= maxPrice!!

            // Discounts/Offers Only
            val matchesOffers = !offersOnly || rest.discountText.isNotEmpty()

            // Free Delivery Only
            val matchesFree = !freeDeliveryOnly || rest.deliveryFee == 0.0

            // Pure Veg Only (Checks restaurantType or menu item composition)
            val matchesPureVeg = !pureVegOnly || rest.restaurantType == "Veg Only" || rest.menuItems.all { it.isVeg }

            // Non-Veg Specials
            val matchesNonVeg = !nonVegOnly || rest.restaurantType == "Non-Veg" || rest.menuItems.any { !it.isVeg }

            // Fast Delivery Badge
            val matchesFast = !fastDeliveryOnly || rest.isFastDelivery

            // Newly Added (simulate based on low reviews count)
            val matchesNew = !newlyAddedOnly || rest.reviewsCount < 400

            // Premium Class
            val matchesPremium = !premiumOnly || rest.isPremium

            // Top Rated (rating >= 4.7)
            val matchesTop = !topRatedOnly || rest.rating >= 4.7

            matchesSearch && matchesCuisine && matchesDistance && matchesDeliveryTime &&
                    matchesRating && matchesPrice && matchesOffers && matchesFree &&
                    matchesPureVeg && matchesNonVeg && matchesFast && matchesNew &&
                    matchesPremium && matchesTop
        }.sortedWith { a, b ->
            when (sortBy) {
                "Popularity" -> b.reviewsCount.compareTo(a.reviewsCount)
                "Nearest" -> a.distance.compareTo(b.distance)
                "Fastest Delivery" -> {
                    val aPrep = a.prepTime.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 12
                    val bPrep = b.prepTime.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 12
                    val aTime = (a.distance * 6 + aPrep)
                    val bTime = (b.distance * 6 + bPrep)
                    aTime.compareTo(bTime)
                }
                "Highest Rated" -> b.rating.compareTo(a.rating)
                "Lowest Price" -> a.minOrderAmount.compareTo(b.minOrderAmount)
                "Highest Price" -> b.minOrderAmount.compareTo(a.minOrderAmount)
                "Newest" -> b.id.compareTo(a.id) // alphabetical mock newest
                "Most Ordered" -> b.reviewsCount.compareTo(a.reviewsCount)
                else -> a.distance.compareTo(b.distance) // default to Recommended (Nearest)
            }
        }
    }

    val isAnyFilterActive = selectedCuisine != null || maxDistance != null || maxDeliveryTime != null ||
            minRating != null || maxPrice != null || offersOnly || freeDeliveryOnly ||
            pureVegOnly || nonVegOnly || fastDeliveryOnly || newlyAddedOnly || premiumOnly || topRatedOnly

    Scaffold(
        topBar = {
            if (activeSection != "dining") {
                val isDining = false
    
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .background(if (isDining) Color(0xFF2E1153) else Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                // Location Pin Column
                Column(
                    modifier = Modifier
                        .clickable { showAddressSheet = true }
                        .testTag("address_header_trigger")
                        .weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location Pin",
                            tint = ZeroPrimary, // Emerald green location pin
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (activeLocationType) {
                                "GPS" -> "Shapur Nagar"
                                "Home" -> "Shapur Nagar"
                                "Work" -> "Work Address"
                                else -> if (currentUser != null && currentUser!!.city.isNotEmpty() && currentUser!!.city != "Koramangala" && currentUser!!.city != "Bengaluru") currentUser!!.city else "Shapur Nagar"
                            },
                            color = if (isDining) Color.White else ZeroTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = if (isDining) Color.White else ZeroTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when (activeLocationType) {
                            "GPS" -> "Bonthapalle"
                            "Home" -> "Bonthapalle"
                            else -> currentUser?.address?.substringBefore(",") ?: "Bonthapalle"
                        },
                        color = if (isDining) Color(0xFFB39DDB) else ZeroTextSecondary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Actions Column
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Night Mode Toggle (Day/Night Theme Switch)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                viewModel.setThemeMode(
                                    if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                )
                            }
                            .background(
                                if (isDining) {
                                    Color.White.copy(alpha = 0.15f)
                                } else {
                                    if (themeMode == ThemeMode.DARK) Color.White.copy(alpha = 0.12f) else ZeroCardSecondary
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDining) Color.White.copy(alpha = 0.2f) else ZeroBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("dark_mode_header_toggle")
                    ) {
                        Icon(
                            imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = "Theme Toggle",
                            tint = if (isDining) {
                                Color.White
                            } else {
                                if (themeMode == ThemeMode.DARK) Color(0xFFFFD54F) else Color(0xFFF57C00)
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (themeMode == ThemeMode.DARK) "NIGHT" else "DAY",
                            color = if (isDining) Color.White else ZeroTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Notification bell icon with badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isDining) Color.White.copy(alpha = 0.15f) else ZeroCardSecondary)
                            .clickable { }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = if (isDining) Color.White else ZeroTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Profile / Initial G
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF006450)) // Deep Green profile
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser?.name?.take(1)?.uppercase() ?: "G",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
            }
        },
floatingActionButton = {
    var showAssistantSheet by remember { mutableStateOf(false) }
    val haptics = rememberAppHaptics()

    FloatingActionButton(
        onClick = {
            haptics.success()
            showAssistantSheet = true
        },
        containerColor = ZeroPrimary,
        contentColor = Color.Black,
        shape = CircleShape,
        modifier = Modifier
            .padding(bottom = 72.dp)
            .animatedGlow(color = ZeroPrimary)
            .breathingPulse(minScale = 0.98f, maxScale = 1.04f)
            .bounceClick(pressedScale = 0.92f)
            .testTag("ai_assistant_fab")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = "AI Assistant")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ask AI", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }

    if (showAssistantSheet) {
        val plannerMessages by viewModel.plannerMessages.collectAsState()
        val isPlannerLoading by viewModel.isPlannerLoading.collectAsState()
        val walletBalance by viewModel.walletBalance.collectAsState()
        val dietaryConstraints by viewModel.dietaryConstraints.collectAsState()
        val simulatedTime by viewModel.simulatedTime.collectAsState()

        var userInput by remember { mutableStateOf("") }
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()

        LaunchedEffect(plannerMessages.size) {
            if (plannerMessages.isNotEmpty()) {
                listState.animateScrollToItem(plannerMessages.size - 1)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showAssistantSheet = false },
            containerColor = ZeroCard,
            dragHandle = { BottomSheetDefaults.DragHandle(color = ZeroBorder) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .navigationBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ZeroPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Culinary Concierge AI", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Your Personalized AI Dining Planner", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.clearPlannerHistory() },
                            modifier = Modifier.testTag("planner_clear_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear History", tint = ZeroPrimary)
                        }
                        IconButton(onClick = { showAssistantSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = ZeroTextPrimary)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))

                // Context Tags fed to Gemini
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ZeroCardSecondary)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📍 Time: $simulatedTime", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("💰 Budget: ₹${walletBalance}", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "🌿 Preferences: ${dietaryConstraints.joinToString(", ").ifEmpty { "None" }}",
                        color = ZeroTextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Chat Log Window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ZeroCardSecondary)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(plannerMessages) { msg ->
                            val isUser = msg.isUser
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                            ) {
                                Text(
                                    text = if (isUser) "You" else "Concierge",
                                    color = if (isUser) ZeroPrimary else ZeroTextSecondary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isUser) ZeroPrimary.copy(alpha = 0.15f) else ZeroCard)
                                        .border(1.dp, if (isUser) ZeroPrimary else ZeroBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = ZeroTextPrimary,
                                        fontSize = 15.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }

                        if (isPlannerLoading) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text("Concierge", color = ZeroTextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ZeroCard)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = ZeroPrimary,
                                            strokeWidth = 2.dp
                                        )
                                        Text("Consulting menus and preferences...", color = ZeroTextSecondary, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Predefined Fast Search Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val chips = listOf(
                        "Vegan high-protein dish under ₹300 prepared in 15 mins" to "planner_chip_1",
                        "Plan a custom healthy dining itinerary" to "planner_chip_2",
                        "Recommend budget dinner under ₹200" to "planner_chip_3"
                    )
                    items(chips) { (label, tag) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ZeroCard)
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.sendPlannerMessage(label)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag(tag)
                        ) {
                            Text(label, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input field & Send button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ZeroTextField(
                        value = userInput,
                        onValueChange = { userInput = it },
                        placeholder = "Ask Culinary Concierge...",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("planner_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (userInput.isNotBlank()) {
                                viewModel.sendPlannerMessage(userInput)
                                userInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ZeroPrimary)
                            .testTag("planner_send_button")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                    }
                }
            }
        }
    }
},
containerColor = ZeroBackground,
modifier = modifier
) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
        ) {
            if (activeSection == "dining") {
                FastestDiningScreen(
                    viewModel = viewModel,
                    onNavigateToRestaurant = onNavigateToRestaurant,
                    modifier = Modifier.weight(1f)
                )
            } else if (activeSection == "smart_hub") {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    SmartHubDashboard(
                        viewModel = viewModel,
                        restaurants = emptyList(),
                        onSelectRestaurant = { id -> onNavigateToRestaurant(id) },
                        selectedBudgetLimit = 1500,
                        onBudgetSelected = {},
                        compareRest1Id = null,
                        onCompareRest1Selected = {},
                        compareRest2Id = null,
                        onCompareRest2Selected = {}
                    )
                }
            } else if (activeSection == "scan") {
                MobileScannerQrWidget(
                    viewModel = viewModel,
                    onBack = {
                        viewModel.setActiveSection("delivery")
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 90.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // --- 1. Location Onboarding Permission Screen (First Launch) ---
                    if (locationPermissionStatus == "Not Requested") {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(2.dp, ZeroPrimary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ZeroPrimary.copy(alpha = 0.15f))
                                                .size(40.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = ZeroPrimary)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            "Enable Live Location",
                                            color = ZeroTextPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        "Discover nearby gourmet restaurants, track ultra-precise deliveries, get accurate dining arrivals, and unlock context-based premium dining recommendations.",
                                        color = ZeroTextSecondary,
                                        fontSize = 14.sp,
                                        lineHeight = 16.sp
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = { viewModel.toggleLiveLocation(true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1.2f)
                                        ) {
                                            Text("Allow Location", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.setLocationPermissionStatus("Denied") },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ZeroTextPrimary),
                                            border = BorderStroke(1.dp, ZeroBorder),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Not Now", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- 2. Smart Location Detector Alert Banners ---
                    if (isSmartDetectorEnabled) {
                        // Near Work Switch Prompt
                        if (showNearWorkAlert) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Work, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Workplace Detected 💼", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("You are near your Work address. Would you like to switch your active location?", color = ZeroTextSecondary, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    viewModel.selectLocationType("Work")
                                                    viewModel.dismissNearWorkAlert()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("Switch to Work", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            }
                                            TextButton(onClick = { viewModel.dismissNearWorkAlert() }) {
                                                Text("Not Now", color = ZeroTextSecondary, fontSize = 15.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Travel Switch Prompt (e.g., reaching Hyderabad)
                        if (showTravelAlert) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Welcome to Hyderabad! ✈️", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("You are currently in Hyderabad. Would you like to explore elite restaurants here?", color = ZeroTextSecondary, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    viewModel.toggleLiveLocation(true)
                                                    viewModel.dismissTravelAlert()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("Explore Hyderabad", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            }
                                            TextButton(onClick = { viewModel.dismissTravelAlert() }) {
                                                Text("Keep Koramangala", color = ZeroTextSecondary, fontSize = 15.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Frequent Location Learning suggestion
                        if (showFrequentLocationSaveAlert != null) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Save Frequent Address? ⭐", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Would you like to save this delivery address for faster checkouts next time?", color = ZeroTextSecondary, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            listOf("Home", "Work", "Parents", "Hostel").forEach { category ->
                                                Button(
                                                    onClick = {
                                                        viewModel.addAddress(category, showFrequentLocationSaveAlert!!)
                                                        viewModel.dismissFrequentLocationSaveAlert()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = ZeroCardSecondary, contentColor = ZeroTextPrimary),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(category, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        TextButton(
                                            onClick = { viewModel.dismissFrequentLocationSaveAlert() },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text("Maybe Later", color = ZeroTextSecondary, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- Hero Banner: FASTEST DINING ---
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .clickable { onNavigateToOffers() }
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                                AsyncImage(
                                    model = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800",
                                    contentDescription = "First Order Offer",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Dark Gradient Overlay
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "50% OFF",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "ON FIRST ORDER",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Order now and save big!",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { onNavigateToOffers() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ZeroPrimary),
                                        shape = RoundedCornerShape(24.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text("Claim Offer", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    // --- Custom Search Row ---
                    item {
                        ZeroTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = "Search restaurants, cuisines...",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = ZeroPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            trailingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = ZeroTextSecondary)
                                        }
                                    } else {
                                        // Real Voice Search
                                        IconButton(onClick = {
                                            val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak now to search...")
                                            }
                                            try {
                                                speechRecognizerLauncher.launch(intent)
                                            } catch (e: Exception) {
                                                android.widget.Toast.makeText(context, "Voice Search is not supported on this device.", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }) {
                                            Icon(Icons.Default.Mic, contentDescription = "Voice Search", tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                                        }
                                        // Filter Icon (navigates to Search details)
                                        IconButton(onClick = onNavigateToSearch) {
                                            Icon(Icons.Default.Tune, contentDescription = "Filters", tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }

                    // --- Quick Actions Row ---
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val actions = listOf(
                                Triple("Dine-in", "Pre-order", Icons.Default.RestaurantMenu),
                                Triple("Smart Hub", "Nearby offers", Icons.Default.CardGiftcard),
                                Triple("Live Journey", "Track ETA", Icons.Default.Map),
                                Triple("Scan QR", "At Restaurant", Icons.Default.QrCodeScanner)
                            )
                            actions.forEach { (title, subtitle, icon) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            when(title) {
                                                "Smart Hub" -> viewModel.setActiveSection("smart_hub")
                                                "Live Journey" -> viewModel.setActiveSection("journey")
                                                "Scan QR" -> viewModel.setActiveSection("scan")
                                                "Dine-in" -> viewModel.setActiveSection("dining")
                                            }
                                        }
                                ) {
                                    Icon(imageVector = icon, contentDescription = title, tint = ZeroPrimary, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = title,
                                        color = ZeroTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitle,
                                        color = ZeroTextSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // --- Recommended For You Row ---
                    val recommendedList = filteredRestaurants.filter { it.rating >= 4.6 && it.distance <= 2.5 }
                    if (recommendedList.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Recommended for you", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("View all", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(recommendedList, key = { it.id }) { rest ->
                                        CompactRestaurantCard(
                                            restaurant = rest,
                                            onClick = { onNavigateToRestaurant(rest.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- Top cuisines Row ---
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Top cuisines", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("View all", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { })
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val foodCategories = listOf(
                                    "Healthy" to "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=150&auto=format&fit=crop&q=80",
                                    "Indian" to "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=150&auto=format&fit=crop&q=80",
                                    "Biryani" to "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=150&auto=format&fit=crop&q=80",
                                    "Italian" to "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=150&auto=format&fit=crop&q=80",
                                    "Asian" to "https://images.unsplash.com/photo-1562967914-608f82629710?w=150&auto=format&fit=crop&q=80"
                                )
                                items(foodCategories, key = { it.first }) { (name, imageUrl) ->
                                    val isSelected = selectedCuisine?.equals(name, ignoreCase = true) == true
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clickable {
                                                if (isSelected) {
                                                    viewModel.setCuisineFilter(null)
                                                } else {
                                                    viewModel.setCuisineFilter(name)
                                                }
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                        ) {
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = name,
                                            color = ZeroTextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- Refined Filters Section ---
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Refined Filters",
                                    color = ZeroTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isAnyFilterActive) {
                                    Text(
                                        text = "Clear All",
                                        color = ZeroPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.clearAllFilters() }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Sorting dropdown chip
                                item {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ZeroPrimary.copy(alpha = 0.15f))
                                            .border(1.dp, ZeroPrimary, RoundedCornerShape(12.dp))
                                            .clickable { showSortMenu = true }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Sort, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(sortBy, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(14.dp))
                                        }
                                        DropdownMenu(
                                            expanded = showSortMenu,
                                            onDismissRequest = { showSortMenu = false },
                                            modifier = Modifier.background(ZeroCard)
                                        ) {
                                            listOf(
                                                "Recommended", "Popularity", "Nearest", "Fastest Delivery",
                                                "Highest Rated", "Lowest Price", "Highest Price", "Newest", "Most Ordered"
                                            ).forEach { option ->
                                                DropdownMenuItem(
                                                    text = { Text(option, color = ZeroTextPrimary) },
                                                    onClick = {
                                                        viewModel.setSortBy(option)
                                                        showSortMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Healthy Mode chip
                                item {
                                    FilterToggleChip(
                                        text = "Healthy Mode",
                                        isSelected = pureVegOnly,
                                        onToggle = { viewModel.togglePureVegOnly() }
                                    )
                                }

                                // Non Veg Specials chip
                                item {
                                    FilterToggleChip(
                                        text = "Non-Veg",
                                        isSelected = nonVegOnly,
                                        onToggle = { viewModel.toggleNonVegOnly() }
                                    )
                                }

                                // Free Delivery chip
                                item {
                                    FilterToggleChip(
                                        text = "Free Delivery",
                                        isSelected = freeDeliveryOnly,
                                        onToggle = { viewModel.toggleFreeDeliveryOnly() }
                                    )
                                }

                                // Fast Delivery chip
                                item {
                                    FilterToggleChip(
                                        text = "Fast Delivery ⚡",
                                        isSelected = fastDeliveryOnly,
                                        onToggle = { viewModel.toggleFastDeliveryOnly() }
                                    )
                                }

                                // Top Rated chip
                                item {
                                    FilterToggleChip(
                                        text = "Top Rated ⭐",
                                        isSelected = topRatedOnly,
                                        onToggle = { viewModel.toggleTopRatedOnly() }
                                    )
                                }

                                // Premium chip
                                item {
                                    FilterToggleChip(
                                        text = "Premium 👑",
                                        isSelected = premiumOnly,
                                        onToggle = { viewModel.togglePremiumOnly() }
                                    )
                                }

                                // Newly added chip
                                item {
                                    FilterToggleChip(
                                        text = "Newly Added 🆕",
                                        isSelected = newlyAddedOnly,
                                        onToggle = { viewModel.toggleNewlyAddedOnly() }
                                    )
                                }

                                // Offers chip
                                item {
                                    FilterToggleChip(
                                        text = "Offers & Discounts",
                                        isSelected = offersOnly,
                                        onToggle = { viewModel.toggleOffersOnly() }
                                    )
                                }
                            }
                        }
                    }

                    // --- "RECOMMENDED FOR YOU" Header ---
                    item {
                        Text(
                            text = "RECOMMENDED FOR YOU",
                            color = ZeroTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    // --- 4. Zomato-style Food & Brand Inspiration Sections ---
                    if (true) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Inspiration for your first order",
                                color = ZeroTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val inspirations = listOf(
                                    "Biryani" to "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=300&auto=format&fit=crop&q=80",
                                    "Pizza" to "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=300&auto=format&fit=crop&q=80",
                                    "Chicken" to "https://images.unsplash.com/photo-1562967914-608f82629710?w=300&auto=format&fit=crop&q=80",
                                    "Burger" to "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80",
                                    "Veg Meal" to "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=300&auto=format&fit=crop&q=80",
                                    "Dosa" to "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=300&auto=format&fit=crop&q=80"
                                )
                                items(inspirations, key = { it.first }) { (name, imageUrl) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(80.dp)
                                            .clickable {
                                                viewModel.updateSearchQuery(name)
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(CircleShape)
                                                .background(ZeroCardSecondary)
                                                .border(1.5.dp, ZeroBorder, CircleShape)
                                        ) {
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = name,
                                            color = ZeroTextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Top brands for you",
                                color = ZeroTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val brands = listOf(
                                    Triple("Pista House", "https://images.unsplash.com/photo-1633945274405-b6c8069047b0?w=300&auto=format&fit=crop&q=80", "30 min"),
                                    Triple("Pista House Bakery", "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=300&auto=format&fit=crop&q=80", "20 min"),
                                    Triple("Domino's Pizza", "https://images.unsplash.com/photo-1590947132387-155cc02f3212?w=300&auto=format&fit=crop&q=80", "30 min"),
                                    Triple("KFC", "https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?w=300&auto=format&fit=crop&q=80", "34 min"),
                                    Triple("Cream Stone", "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=300&auto=format&fit=crop&q=80", "20 min"),
                                    Triple("Burger King", "https://images.unsplash.com/photo-1534790566985-aae57c6a96e9?w=300&auto=format&fit=crop&q=80", "34 min")
                                )
                                items(brands, key = { it.first }) { (name, imageUrl, time) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(90.dp)
                                            .clickable {
                                                viewModel.updateSearchQuery(name)
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(CircleShape)
                                                .background(ZeroCardSecondary)
                                                .border(1.5.dp, ZeroBorder, CircleShape)
                                        ) {
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = name,
                                            color = ZeroTextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = time,
                                            color = ZeroTextSecondary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }



            // 4. Slider Promo Offers Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(colors = listOf(Color(0xFF111827), Color(0xFF1F2937))))
                        .border(1.dp, Color(0xFF374151), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset(x = 30.dp, y = (-20).dp)
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(ZeroPrimary.copy(alpha = 0.12f))
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "ZERO WAIT FOOD",
                                color = ZeroPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = androidx.compose.ui.text.buildAnnotatedString {
                                    append("Flat ")
                                    withStyle(style = SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                        append("50% OFF")
                                    }
                                    append("\non your first orders.")
                                },
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 22.sp
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ZeroPrimary)
                                .shadow(8.dp, CircleShape, spotColor = ZeroPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalMall,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // --- CURATED DISCOVER COLLECTIONS (Module 2) ---
            item {
                var selectedCollection by remember { mutableStateOf<CuratedCollectionInfo?>(null) }
                val isDark = themeMode == ThemeMode.DARK

                val allCuratedCollections = listOf(
                    CuratedCollectionInfo("trending", "Trending Near You", "Hot & happening right now", "🔥", "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400&auto=format&fit=crop&q=80", Color(0xFFFFF7ED), Color(0xFF0C1926), Color(0xFFFFEDD5), Color(0xFF1F3244)) { it.rating >= 4.3 || it.reviewsCount > 300 },
                    CuratedCollectionInfo("top_rated", "Top Rated Elite", "Top rated by our elite users", "⭐", "https://images.unsplash.com/photo-1550966871-3ed3cdb5ed0c?w=400&auto=format&fit=crop&q=80", Color(0xFFFEFCE8), Color(0xFF0C1926), Color(0xFFFEF08A), Color(0xFF1F3244)) { it.rating >= 4.5 },
                    CuratedCollectionInfo("hidden_gems", "Hidden Gems", "Hidden places, worth discovering", "💎", "https://images.unsplash.com/photo-1552566626-52f8b828add9?w=400&auto=format&fit=crop&q=80", Color(0xFFEFF6FF), Color(0xFF0C1926), Color(0xFFBFDBFE), Color(0xFF1F3244)) { it.rating >= 4.2 && it.reviewsCount < 400 },
                    CuratedCollectionInfo("cafes", "Cafe Collection", "Perfect cafés for every mood", "☕", "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?w=400&auto=format&fit=crop&q=80", Color(0xFFFAF5FF), Color(0xFF0C1926), Color(0xFFE9D5FF), Color(0xFF1F3244)) { it.cuisine.contains("Cafe", ignoreCase = true) || it.cuisine.contains("Coffee", ignoreCase = true) || it.cuisine.contains("Bakery", ignoreCase = true) },
                    CuratedCollectionInfo("street_food", "Street Food Specials", "Best street food in town", "🌮", "https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=400&auto=format&fit=crop&q=80", Color(0xFFFFF1F2), Color(0xFF0C1926), Color(0xFFFECDD3), Color(0xFF1F3244)) { it.cuisine.contains("Street", ignoreCase = true) || it.cuisine.contains("Snacks", ignoreCase = true) || it.cuisine.contains("Chaat", ignoreCase = true) || it.cuisine.contains("Rolls", ignoreCase = true) },
                    CuratedCollectionInfo("romantic", "Romantic Dining", "Set the mood just right", "❤️", "https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&auto=format&fit=crop&q=80", Color(0xFFFFF1F2), Color(0xFF0C1926), Color(0xFFFFE4E6), Color(0xFF1F3244)) { it.cuisine.contains("Italian", ignoreCase = true) || it.cuisine.contains("Continental", ignoreCase = true) || it.isPremium },
                    CuratedCollectionInfo("outdoor", "Outdoor Dining", "Dine under the open sky", "🌿", "https://images.unsplash.com/photo-1537047902294-62a40c20a6ae?w=400&auto=format&fit=crop&q=80", Color(0xFFF0FDF4), Color(0xFF0C1926), Color(0xFFBBF7D0), Color(0xFF1F3244)) { it.rating >= 4.0 },
                    CuratedCollectionInfo("pet_friendly", "Pet Friendly", "Great places for you & your pet", "🐾", "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=400&auto=format&fit=crop&q=80", Color(0xFFEFF6FF), Color(0xFF0C1926), Color(0xFFC7D2FE), Color(0xFF1F3244)) { it.cuisine.contains("Cafe", ignoreCase = true) || it.rating >= 4.2 },
                    CuratedCollectionInfo("rooftop", "Rooftop Escapes", "Views, vibes & good times", "🎵", "https://images.unsplash.com/photo-1533105079780-92b9be482077?w=400&auto=format&fit=crop&q=80", Color(0xFFF5F3FF), Color(0xFF0C1926), Color(0xFFDDD6FE), Color(0xFF1F3244)) { it.isPremium || it.cuisine.contains("Lounge", ignoreCase = true) || it.rating >= 4.4 },
                    CuratedCollectionInfo("healthy", "Healthy Choices", "Eat clean, feel great", "🥗", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400&auto=format&fit=crop&q=80", Color(0xFFECFDF5), Color(0xFF0C1926), Color(0xFFA7F3D0), Color(0xFF1F3244)) { it.restaurantType == "Veg Only" || it.cuisine.contains("Healthy", ignoreCase = true) || it.cuisine.contains("Salad", ignoreCase = true) },
                    CuratedCollectionInfo("luxury", "Luxury Dining", "Indulge in luxury & elegance", "👑", "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=400&auto=format&fit=crop&q=80", Color(0xFFFFFBEB), Color(0xFF0C1926), Color(0xFFFDE68A), Color(0xFF1F3244)) { it.isPremium || it.minOrderAmount >= 199.0 || it.rating >= 4.6 },
                    CuratedCollectionInfo("celebration", "Celebration Specials", "Make every occasion special", "🎂", "https://images.unsplash.com/photo-1530103862676-de8c9debad1d?w=400&auto=format&fit=crop&q=80", Color(0xFFFDF2F8), Color(0xFF0C1926), Color(0xFFFBCFE8), Color(0xFF1F3244)) { it.isPremium || it.minOrderAmount >= 149.0 || it.rating >= 4.4 },
                    CuratedCollectionInfo("quick_bites", "Quick Bites", "Quick, tasty & satisfying", "⚡", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&auto=format&fit=crop&q=80", Color(0xFFFEF3C7), Color(0xFF0C1926), Color(0xFFFDE68A), Color(0xFF1F3244)) { it.isFastDelivery || it.cuisine.contains("Fast Food", ignoreCase = true) || it.cuisine.contains("Burger", ignoreCase = true) },
                    CuratedCollectionInfo("budget", "Budget Friendly", "Great food, great prices", "₹", "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=400&auto=format&fit=crop&q=80", Color(0xFFECFDF5), Color(0xFF0C1926), Color(0xFFA7F3D0), Color(0xFF1F3244)) { it.minOrderAmount <= 150.0 },
                    CuratedCollectionInfo("newly_opened", "Newly Opened", "Fresh places, worth trying", "🆕", "https://images.unsplash.com/photo-1559339352-11d035aa65de?w=400&auto=format&fit=crop&q=80", Color(0xFFFFF7ED), Color(0xFF0C1926), Color(0xFFFFEDD5), Color(0xFF1F3244)) { it.isFeatured || it.id.hashCode() % 2 == 0 },
                    CuratedCollectionInfo("local_favs", "Local Favorites", "Loved by locals, recommended", "❤️", "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400&auto=format&fit=crop&q=80", Color(0xFFFFF1F2), Color(0xFF0C1926), Color(0xFFFECDD3), Color(0xFF1F3244)) { it.reviewsCount > 400 || it.rating >= 4.4 },
                    CuratedCollectionInfo("family", "Family Friendly", "Perfect places for family time", "👨‍👩‍👧‍👦", "https://images.unsplash.com/photo-1525610553991-2bede1a236e2?w=400&auto=format&fit=crop&q=80", Color(0xFFEFF6FF), Color(0xFF0C1926), Color(0xFFBFDBFE), Color(0xFF1F3244)) { it.cuisine.contains("North Indian", ignoreCase = true) || it.cuisine.contains("Chinese", ignoreCase = true) || it.minOrderAmount in 99.0..250.0 },
                    CuratedCollectionInfo("weekend_vibes", "Weekend Vibes", "Unwind & enjoy the weekend", "🎉", "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400&auto=format&fit=crop&q=80", Color(0xFFF5F3FF), Color(0xFF0C1926), Color(0xFFDDD6FE), Color(0xFF1F3244)) { it.isPremium || it.rating >= 4.3 }
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Curated Discover Collections",
                                color = ZeroTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Curated by experts for every vibe",
                                color = ZeroTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = "View All",
                            color = ZeroPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                selectedCollection = allCuratedCollections.first()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Single Horizontal Scrollable Row for ALL Collections
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allCuratedCollections) { item ->
                            CuratedCollectionCard(item = item, isDark = isDark) {
                                selectedCollection = item
                            }
                        }
                    }
                }

                // Real-Time Curated Collection BottomSheet
                selectedCollection?.let { col ->
                    val matchingRestaurants = viewModel.catalogRestaurants.filter { col.filterPredicate(it) }
                    ModalBottomSheet(
                        onDismissRequest = { selectedCollection = null },
                        containerColor = ZeroCard,
                        dragHandle = { BottomSheetDefaults.DragHandle(color = ZeroBorder) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                                .navigationBarsPadding()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ZeroPrimary.copy(alpha = 0.15f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(col.emoji, fontSize = 20.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(col.name, color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(col.subtitle, color = ZeroTextSecondary, fontSize = 12.sp)
                                    }
                                }
                                IconButton(onClick = { selectedCollection = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = ZeroTextPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${matchingRestaurants.size} Curated Spots",
                                    color = ZeroPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = {
                                        viewModel.updateSearchQuery(col.name)
                                        selectedCollection = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Apply Filter to Feed", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyColumn(
                                modifier = Modifier.heightIn(max = 400.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(matchingRestaurants, key = { it.id }) { rest ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ZeroCardSecondary)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(14.dp))
                                            .clickable {
                                                selectedCollection = null
                                                onNavigateToRestaurant(rest.id)
                                            }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = rest.imageUrl,
                                            contentDescription = rest.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rest.name, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(rest.cuisine, color = ZeroTextSecondary, fontSize = 12.sp, maxLines = 1)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("★ ${rest.rating}", color = ZeroPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(rest.eta, color = ZeroTextSecondary, fontSize = 12.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("₹${rest.minOrderAmount.toInt()} min", color = ZeroTextSecondary, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }



            // ===============================================================
            // DYNAMIC CAROUSELS FOR SPECIFIC LOCALLY-AVAILABLE DISCOVERY SECTIONS
            // ===============================================================

            // Section 2: ⭐ Top Rated (Horizontal Row)
            val topRatedList = filteredRestaurants.filter { it.rating >= 4.7 }
            if (topRatedList.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⭐ Top Rated", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(topRatedList, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: ⚡ Fastest Delivery (Horizontal Row)
            val fastestList = filteredRestaurants.filter { it.isFastDelivery || it.distance <= 1.2 }
            if (fastestList.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚡ Fastest Delivery", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(fastestList, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: 🥘 Popular Near You
            val popularList = filteredRestaurants.filter { it.reviewsCount >= 500 }
            if (popularList.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🥘 Popular Near You", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(popularList, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Section 5: 👑 Premium Curated Kitchens
            val premiumList = filteredRestaurants.filter { it.isPremium }
            if (premiumList.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👑 Premium Restaurants", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(premiumList, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Section 6: 🥗 Healthy Specials
            val vegSpecials = filteredRestaurants.filter { it.restaurantType == "Veg Only" }
            if (vegSpecials.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🥗 Healthy Specials", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(vegSpecials, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Section 7: 🎁 Featured Offers (Coupons/Deals)
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎁", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Featured Offers", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "See All",
                            color = ZeroPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigateToOffers() }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(end = 16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val isDark = themeMode == ThemeMode.DARK

                        val offers = listOf(
                            FeaturedOfferData(
                                code = "ZeroWait Pro",
                                title = "FREE DELIVERY",
                                subtitle = "On all orders above ₹199",
                                imageUrl = "https://images.unsplash.com/photo-1526367790999-0150786686a2?w=400&auto=format&fit=crop&q=80",
                                darkCardBg = Color(0xFF0C1926),
                                lightCardBg = Color(0xFFEBF7F5),
                                darkBorder = Color(0xFF1B2E40),
                                lightBorder = Color(0xFFD0EFE9),
                                darkButtonBg = Color(0xFF00C896),
                                lightButtonBg = Color(0xFF00C896)
                            ),
                            FeaturedOfferData(
                                code = "RAINY50",
                                title = "FLAT 50% OFF",
                                subtitle = "Cozy up with 50% off on top spots",
                                imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400&auto=format&fit=crop&q=80",
                                darkCardBg = Color(0xFF0C1926),
                                lightCardBg = Color(0xFFFEF7E6),
                                darkBorder = Color(0xFF1B2E40),
                                lightBorder = Color(0xFFFBEAD0),
                                darkButtonBg = Color(0xFF00C896),
                                lightButtonBg = Color(0xFFFF9F1C)
                            ),
                            FeaturedOfferData(
                                code = "WELCOME100",
                                title = "₹100 CASHBACK",
                                subtitle = "Assured cashback on UPI payments",
                                imageUrl = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=400&auto=format&fit=crop&q=80",
                                darkCardBg = Color(0xFF0C1926),
                                lightCardBg = Color(0xFFEBF7F5),
                                darkBorder = Color(0xFF1B2E40),
                                lightBorder = Color(0xFFD0EFE9),
                                darkButtonBg = Color(0xFF00C896),
                                lightButtonBg = Color(0xFF00C896)
                            )
                        )

                        items(offers, key = { it.code }) { offer ->
                            val cardBg = if (isDark) offer.darkCardBg else offer.lightCardBg
                            val borderColor = if (isDark) offer.darkBorder else offer.lightBorder
                            val buttonBg = if (isDark) offer.darkButtonBg else offer.lightButtonBg

                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                modifier = Modifier
                                    .width(300.dp)
                                    .height(150.dp)
                                    .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                                    .clickable { onNavigateToOffers() }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isDark) Color(0xFF00C896).copy(alpha = 0.2f) else Color(0xFFD1FADF))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = offer.code,
                                                    color = Color(0xFF00966D),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = offer.title,
                                                color = if (isDark) Color.White else Color(0xFF0F172A),
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = offer.subtitle,
                                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Surface(
                                            shape = CircleShape,
                                            color = buttonBg,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowForward,
                                                    contentDescription = "Apply Offer",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    AsyncImage(
                                        model = offer.imageUrl,
                                        contentDescription = offer.title,
                                        modifier = Modifier
                                            .size(110.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 8: 🍔 Recently Ordered & Continue Previous Order
            val recentlyOrderedRestaurants = filteredRestaurants.take(2)
            if (recentlyOrderedRestaurants.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🍔 Recently Ordered", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(recentlyOrderedRestaurants, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Continue Previous Order Card
                        val lastRest = recentlyOrderedRestaurants.first()
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ZeroCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                .clickable { onNavigateToRestaurant(lastRest.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = lastRest.logoUrl,
                                        fontSize = 24.sp,
                                        modifier = Modifier.padding(end = 10.dp)
                                    )
                                    Column {
                                        Text("Continue Previous Order", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                        Text("Reorder from ${lastRest.name}", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("1x Gourmet Combo • Active promo applied", color = ZeroTextSecondary, fontSize = 15.sp)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ZeroPrimary)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Reorder", color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Section 9: 🍂 Seasonal Offers
            val seasonalSpots = filteredRestaurants.filter { it.distance <= 2.2 }
            if (seasonalSpots.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🍂 Cozy Monsoon Specials", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(seasonalSpots.take(3), key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Section 10: ☕ Nearby Cafes
            val cafeSpots = filteredRestaurants.filter { it.cuisine.contains("Cafe", ignoreCase = true) || it.name.contains("Cafe", ignoreCase = true) || it.cuisine.contains("Bakery", ignoreCase = true) }
            if (cafeSpots.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("☕ Nearby Artisanal Cafes", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("See All", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cafeSpots, key = { it.id }) { rest ->
                                CompactRestaurantCard(
                                    restaurant = rest,
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }
                    }
                }
            }
            }

            // Main Listing Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Food Delivery Restaurants in ${currentUser?.city ?: "Koramangala"}",
                        color = ZeroTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "See All",
                        color = ZeroPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { /* Main focus */ }
                    )
                }
            }

            // 7. Core Lazy Loading / Infinite vertical list
            if (filteredRestaurants.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = null,
                            tint = ZeroBorder,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No kitchens deliver to this location or match filters.",
                            color = ZeroTextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(filteredRestaurants, key = { it.id }) { rest ->
                    val isFavorite = favorites.any { it.restaurantId == rest.id }
                    RestaurantCard(
                        restaurant = rest,
                        isFavorite = isFavorite,
                        onFavoriteClick = { viewModel.toggleFavorite(rest) },
                        onClick = { onNavigateToRestaurant(rest.id) }
                    )
                }
            }
        }
    }
}

        // Address Picker Sheet modal
        if (showAddressSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddressSheet = false },
                containerColor = ZeroCard,
                dragHandle = { BottomSheetDefaults.DragHandle(color = ZeroBorder) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Delivery Address",
                            color = ZeroTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showAddressSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = ZeroTextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // --- 1. USE CURRENT LOCATION (GPS) SECTION ---
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.toggleLiveLocation(true)
                                showAddressSheet = false
                            }
                            .border(1.dp, ZeroPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ZeroPrimary.copy(alpha = 0.15f))
                                    .size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = ZeroPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Use Current Location",
                                    color = ZeroTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Enable location permission for smart reverse geocoding",
                                    color = ZeroTextSecondary,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- 2. OPEN INTERACTIVE MAP SECTION ---
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAddressSheet = false
                                showInteractiveMap = true
                            }
                            .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    tint = ZeroTextPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Explore & Pin on Map",
                                    color = ZeroTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Set location by dragging pin on interactive map",
                                    color = ZeroTextSecondary,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Saved Addresses",
                        color = ZeroTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    addresses.forEach { addr ->
                        val isSelected = activeLocationType == addr.type
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) ZeroCardSecondary else Color.Transparent)
                                .border(
                                    width = 1.dp, 
                                    color = if (isSelected) ZeroPrimary.copy(alpha = 0.3f) else Color.Transparent, 
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    viewModel.selectDefaultAddress(addr.id)
                                    viewModel.selectLocationType(addr.type)
                                    showAddressSheet = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (addr.type) {
                                    "Home" -> Icons.Default.Home
                                    "Work" -> Icons.Default.Work
                                    "Parents" -> Icons.Default.Star
                                    "Hostel" -> Icons.Default.School
                                    "Gym" -> Icons.Default.FitnessCenter
                                    else -> Icons.Default.LocationOn
                                },
                                contentDescription = null,
                                tint = if (isSelected) ZeroPrimary else ZeroTextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = addr.type,
                                    color = ZeroTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = addr.addressLine,
                                    color = ZeroTextSecondary,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ZeroPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- 3. SEARCH ADDRESS IN-LINE ---
                    var bottomSheetSearchInput by remember { mutableStateOf("") }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZeroTextField(
                            value = bottomSheetSearchInput,
                            onValueChange = { bottomSheetSearchInput = it },
                            placeholder = "Search street or location...",
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (bottomSheetSearchInput.isNotBlank()) {
                                    viewModel.addAddress("Other", bottomSheetSearchInput)
                                    viewModel.selectLocationType("Other")
                                    bottomSheetSearchInput = ""
                                    showAddressSheet = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        if (showInteractiveMap) {
            AlertDialog(
                onDismissRequest = { showInteractiveMap = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = ZeroPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Interactive Simulation Map", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Drag or click the map below to move the delivery pin. Nearby premium restaurants are displayed on the map.", color = ZeroTextSecondary, fontSize = 15.sp)
                        
                        var searchInput by remember { mutableStateOf("") }
                        var dragOffsetLat by remember { mutableStateOf(0.0) }
                        var dragOffsetLng by remember { mutableStateOf(0.0) }

                        // Search Mock Location
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            ZeroTextField(
                                value = searchInput,
                                onValueChange = { searchInput = it },
                                placeholder = "Search area (e.g. Indiranagar, HSR)",
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (searchInput.isNotBlank()) {
                                        val mockAddr = when {
                                            searchInput.contains("hsr", ignoreCase = true) -> "HSR Layout Sector 2, Bengaluru, Karnataka"
                                            searchInput.contains("indira", ignoreCase = true) -> "Indiranagar 100 Feet Rd, Bengaluru, Karnataka"
                                            searchInput.contains("electronic", ignoreCase = true) -> "Electronic City Phase I, Bengaluru, Karnataka"
                                            else -> "$searchInput, Bengaluru, Karnataka"
                                        }
                                        viewModel.updateUserLocationStates(
                                            lat = 12.9345 + (0.02 * Math.random()),
                                            lng = 77.6268 + (0.02 * Math.random()),
                                            address = mockAddr,
                                            city = "Bengaluru",
                                            state = "Karnataka",
                                            pincode = "560034",
                                            country = "India"
                                        )
                                        searchInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White)
                            ) {
                                Text("Find", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Map Drawing Canvas representing live Bengaluru grid
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1F2937))
                                .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                .clickable {
                                    // Simulated tap coordinates shifting pin slightly
                                    dragOffsetLat = (Math.random() - 0.5) * 0.01
                                    dragOffsetLng = (Math.random() - 0.5) * 0.01
                                    viewModel.updateUserLocationStates(
                                        lat = 12.9345 + dragOffsetLat,
                                        lng = 77.6268 + dragOffsetLng,
                                        address = "Gourmet Street, Block 4, Koramangala, Bengaluru, Karnataka",
                                        city = "Bengaluru",
                                        state = "Karnataka",
                                        pincode = "560034",
                                        country = "India"
                                    )
                                }
                        ) {
                            // Custom drawings representing map grid
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Draw road grid (lines)
                                drawLine(Color(0xFF374151), androidx.compose.ui.geometry.Offset(0f, h/2), androidx.compose.ui.geometry.Offset(w, h/2), strokeWidth = 4f)
                                drawLine(Color(0xFF374151), androidx.compose.ui.geometry.Offset(w/2, 0f), androidx.compose.ui.geometry.Offset(w/2, h), strokeWidth = 4f)
                                drawLine(Color(0xFF374151), androidx.compose.ui.geometry.Offset(0f, h/4), androidx.compose.ui.geometry.Offset(w, h/4), strokeWidth = 2f)
                                drawLine(Color(0xFF374151), androidx.compose.ui.geometry.Offset(0f, 3*h/4), androidx.compose.ui.geometry.Offset(w, 3*h/4), strokeWidth = 2f)
                                drawLine(Color(0xFF374151), androidx.compose.ui.geometry.Offset(w/4, 0f), androidx.compose.ui.geometry.Offset(w/4, h), strokeWidth = 2f)
                                drawLine(Color(0xFF374151), androidx.compose.ui.geometry.Offset(3*w/4, 0f), androidx.compose.ui.geometry.Offset(3*w/4, h), strokeWidth = 2f)

                                // Draw park/lake representation (ovals)
                                drawOval(Color(0xFF10B981).copy(alpha = 0.15f), androidx.compose.ui.geometry.Offset(20f, 20f), androidx.compose.ui.geometry.Size(120f, 80f))
                                drawOval(Color(0xFF00ADB5).copy(alpha = 0.15f), androidx.compose.ui.geometry.Offset(w - 150f, h - 100f), androidx.compose.ui.geometry.Size(100f, 60f))

                                // Draw nearby restaurants (glowing green dots)
                                drawCircle(ZeroPrimary, radius = 6f, center = androidx.compose.ui.geometry.Offset(w/3, h/3)) // Burger Lab
                                drawCircle(ZeroPrimary, radius = 6f, center = androidx.compose.ui.geometry.Offset(2*w/3, 2*h/3)) // La Saporito
                                drawCircle(ZeroPrimary, radius = 6f, center = androidx.compose.ui.geometry.Offset(w/4, 3*h/4)) // Coastal Cabin

                                // Draw active pin in the center with a pulsing radius
                                drawCircle(ZeroPrimary.copy(alpha = 0.25f), radius = 30f, center = androidx.compose.ui.geometry.Offset(w/2, h/2))
                                drawCircle(Color.White, radius = 10f, center = androidx.compose.ui.geometry.Offset(w/2, h/2))
                                drawCircle(ZeroPrimary, radius = 6f, center = androidx.compose.ui.geometry.Offset(w/2, h/2))
                            }

                            // Interactive floating tooltips
                            Text(
                                "🍔 Burger Lab (0.8 km)", 
                                color = ZeroPrimary, 
                                fontSize = 15.sp, 
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.TopStart).padding(start = 30.dp, top = 40.dp)
                            )
                            Text(
                                "🍕 La Saporito (1.2 km)", 
                                color = ZeroPrimary, 
                                fontSize = 15.sp, 
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 40.dp, bottom = 40.dp)
                            )

                            Text(
                                "📍 Click Map to Re-Center Pin", 
                                color = Color.White, 
                                fontSize = 15.sp, 
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                            )
                        }

                        // Display Current Location Info
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ZeroCardSecondary)
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("Confirmed Delivery Details", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(currentUser?.address ?: "Resolving GPS coordinates...", color = ZeroTextPrimary, fontSize = 15.sp, maxLines = 2, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showInteractiveMap = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White)
                    ) {
                        Text("Confirm Location", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = ZeroCard,
                titleContentColor = ZeroTextPrimary,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}

@Composable
fun FilterToggleChip(
    text: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ZeroPrimary else ZeroCard)
            .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(12.dp))
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else ZeroTextSecondary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CompactRestaurantCard(
    restaurant: Restaurant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(140.dp)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            AsyncImage(
                model = restaurant.imageUrl,
                contentDescription = restaurant.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Time Badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZeroPrimary)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = restaurant.eta,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = restaurant.name,
            color = ZeroTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = restaurant.cuisine,
            color = ZeroTextSecondary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "${restaurant.rating} (${restaurant.reviewsCount})", color = ZeroTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun RestaurantCard(
    restaurant: Restaurant,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .testTag("restaurant_card_${restaurant.id}")
            .padding(vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            AsyncImage(
                model = restaurant.imageUrl,
                contentDescription = restaurant.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Top Left Tags & Top Right Favorite
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (restaurant.isPremium) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.8f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("PRO", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    if (restaurant.discountText.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ZeroPrimary)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(restaurant.discountText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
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

            // Bottom Left ETA
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZeroCardSecondary)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = restaurant.eta,
                    color = ZeroTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = restaurant.name,
                    color = ZeroTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${restaurant.cuisine} • ₹${restaurant.minOrderAmount} for one",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF16A34A))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = restaurant.rating.toString(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = ZeroBorder.copy(alpha = 0.5f), thickness = 1.dp)
    }
}

private data class FeaturedOfferData(
    val code: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val darkCardBg: Color,
    val lightCardBg: Color,
    val darkBorder: Color,
    val lightBorder: Color,
    val darkButtonBg: Color,
    val lightButtonBg: Color
)

private data class CuratedCollectionInfo(
    val id: String,
    val name: String,
    val subtitle: String,
    val emoji: String,
    val imageUrl: String,
    val lightBg: Color,
    val darkBg: Color,
    val lightBorder: Color,
    val darkBorder: Color,
    val filterPredicate: (Restaurant) -> Boolean
)

@Composable
private fun CuratedCollectionCard(
    item: CuratedCollectionInfo,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isDark) item.darkBg else Color.White
    val borderColor = if (isDark) item.darkBorder else item.lightBorder

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = Modifier
            .width(152.dp)
            .height(192.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Emoji Icon badge
            Surface(
                shape = CircleShape,
                color = if (isDark) Color(0xFF132235) else item.lightBg,
                border = BorderStroke(1.dp, if (isDark) Color(0xFF1F3244) else item.lightBorder),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(item.emoji, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Middle Image thumbnail
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Title & Subtitle
            Column {
                Text(
                    text = item.name,
                    color = if (isDark) Color.White else Color(0xFF0F172A),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
