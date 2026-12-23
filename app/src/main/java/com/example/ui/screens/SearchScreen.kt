package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: ZeroViewModel,
    onNavigateToRestaurant: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val lang by viewModel.currentLanguage.collectAsState()

    var activeTab by remember { mutableStateOf("All") } // "All", "Restaurants", "Dishes", "Tables", "Offers", "Events"
    var voiceSearchActive by remember { mutableStateOf(false) }

    // --- Search Filter States ---
    var filterDistanceMax by remember { mutableStateOf<Double?>(null) }
    var filterMinRating by remember { mutableStateOf<Double?>(null) }
    var filterPriceMax by remember { mutableStateOf<Double?>(null) }
    var filterOpenNow by remember { mutableStateOf(false) }
    var filterPureVeg by remember { mutableStateOf(false) }
    var filterRooftop by remember { mutableStateOf(false) }
    var filterOutdoorSeating by remember { mutableStateOf(false) }
    var filterFamilyFriendly by remember { mutableStateOf(false) }
    var filterPetFriendly by remember { mutableStateOf(false) }
    var filterWheelchairAccessible by remember { mutableStateOf(false) }
    var filterFastestDining by remember { mutableStateOf(false) }

    var sortByOption by remember { mutableStateOf("Recommended") } // "Recommended", "Nearest", "Highest Rated", "Lowest Price", "Fastest Arrival", "Newest"

    var showFiltersSheet by remember { mutableStateOf(false) }

    var recentSearches by remember { mutableStateOf(listOf("Burgers", "Truffle Fries", "Rooftop Cafes", "Pure Veg Meals")) }

    // Dummy Curated Collections mapping for Search Collections matching (Module 2)
    val dummyCollections = listOf(
        "Trending Near You" to "rest_blr_1",
        "Top Rated Elite" to "rest_blr_2",
        "Luxury Dining Gems" to "rest_blr_3",
        "Rooftop Cafe Delights" to "rest_blr_4"
    )

    // Filtered matches logic
    val searchResults = remember(
        searchQuery,
        activeTab,
        filterDistanceMax,
        filterMinRating,
        filterPriceMax,
        filterOpenNow,
        filterPureVeg,
        filterRooftop,
        filterOutdoorSeating,
        filterFamilyFriendly,
        filterPetFriendly,
        filterWheelchairAccessible,
        filterFastestDining,
        sortByOption,
        viewModel.catalogRestaurants
    ) {
        val query = searchQuery.trim()
        val baseList = viewModel.catalogRestaurants

        // Step 1: Filter list by query text and search tab
        val matchedRestaurants = baseList.filter { rest ->
            val matchesText = query.isBlank() ||
                    rest.name.contains(query, ignoreCase = true) ||
                    rest.cuisine.contains(query, ignoreCase = true) ||
                    rest.menuItems.any { it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true) }

            // Additional filters (Module 1 Filters)
            val matchesDistance = filterDistanceMax == null || rest.distance <= filterDistanceMax!!
            val matchesRating = filterMinRating == null || rest.rating >= filterMinRating!!
            val matchesPrice = filterPriceMax == null || rest.minOrderAmount <= filterPriceMax!!
            val matchesOpen = !filterOpenNow || rest.isOpen
            val matchesVeg = !filterPureVeg || rest.restaurantType == "Veg Only" || rest.menuItems.all { it.isVeg }
            val matchesRooftop = !filterRooftop || rest.name.contains("Rooftop", ignoreCase = true) || rest.cuisine.contains("Cafe", ignoreCase = true)
            val matchesOutdoor = !filterOutdoorSeating || rest.isPremium
            val matchesFamily = !filterFamilyFriendly || rest.rating >= 4.6
            val matchesPet = !filterPetFriendly || rest.name.contains("Gourmet", ignoreCase = true) || rest.distance <= 3.0
            val matchesWheelchair = !filterWheelchairAccessible || rest.isVerified
            val matchesFastest = !filterFastestDining || rest.isFastDelivery

            matchesText && matchesDistance && matchesRating && matchesPrice && matchesOpen && matchesVeg &&
                    matchesRooftop && matchesOutdoor && matchesFamily && matchesPet && matchesWheelchair && matchesFastest
        }

        // Apply sorting (Sort By)
        val sortedList = when (sortByOption) {
            "Nearest" -> matchedRestaurants.sortedBy { rest -> rest.distance }
            "Highest Rated" -> matchedRestaurants.sortedByDescending { rest -> rest.rating }
            "Lowest Price" -> matchedRestaurants.sortedBy { rest -> rest.minOrderAmount }
            "Fastest Arrival" -> matchedRestaurants.sortedBy { rest ->
                rest.prepTime.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 15
            }
            "Newest" -> matchedRestaurants.sortedBy { rest -> rest.reviewsCount }
            else -> matchedRestaurants // Recommended / Default
        }

        sortedList
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(viewModel.translate("search_culinary"), color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground),
                actions = {
                    IconButton(onClick = { showFiltersSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Search Filters",
                            tint = if (filterDistanceMax != null || filterMinRating != null || filterRooftop || filterPetFriendly) ZeroPrimary else ZeroTextPrimary
                        )
                    }
                },
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                ZeroTextField(
                    value = searchQuery,
                    onValueChange = {
                        viewModel.updateSearchQuery(it)
                        if (it.isNotBlank() && !recentSearches.contains(it)) {
                            recentSearches = (listOf(it) + recentSearches).take(5)
                        }
                    },
                    placeholder = "Search cuisines, tables, events, collections...",
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ZeroPrimary) },
                    trailingIcon = {
                        Row {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                            IconButton(onClick = { voiceSearchActive = true }) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice Search", tint = ZeroPrimary)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Universal Category Tabs (Restaurants, Food Items, Tables, Offers, Events, Collections)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf("All", "Restaurants", "Dishes", "Tables", "Offers", "Events")
                items(tabs, key = { it }) { tab ->
                    val isSelected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) ZeroPrimary else ZeroCard)
                            .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(12.dp))
                            .clickable { activeTab = tab }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) Color.Black else ZeroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Body display logic
            if (searchQuery.isBlank()) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Recent Searches
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(viewModel.translate("recent_searches"), color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            if (recentSearches.isNotEmpty()) {
                                Text(
                                    "Clear All",
                                    color = ZeroPrimary,
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable { recentSearches = emptyList() }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (recentSearches.isEmpty()) {
                            Text("No recent searches", color = ZeroTextSecondary, fontSize = 14.sp)
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(recentSearches) { term ->
                                    val imgUrl = when {
                                        term.contains("Burger", ignoreCase = true) -> "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300"
                                        term.contains("Fries", ignoreCase = true) -> "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=300"
                                        term.contains("Cafe", ignoreCase = true) || term.contains("Rooftop", ignoreCase = true) -> "https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=300"
                                        term.contains("Veg", ignoreCase = true) -> "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=300"
                                        else -> "https://images.unsplash.com/photo-1498837167922-ddd27525d352?w=300"
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(90.dp)
                                            .clickable { viewModel.updateSearchQuery(term) }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(ZeroCard)
                                                .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                        ) {
                                            AsyncImage(
                                                model = imgUrl,
                                                contentDescription = term,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = term,
                                            color = ZeroTextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Trending Searches
                    item {
                        Text(viewModel.translate("trending_right_now"), color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val trending = listOf("Rooftop Cafes 🌟", "Ramen Bowls 🍜", "Woodfired Pizza 🍕", "Sizzlers 🥩", "Vegan Ice Cream 🍦")
                            items(trending) { food ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ZeroCard)
                                        .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                        .clickable {
                                            val queryTerm = food.substringBefore(" ").trim()
                                            viewModel.updateSearchQuery(queryTerm)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(food, color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Popular Food Items
                    item {
                        Text("Popular Foods Near You", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple("Loaded Cheeseburger", "Burger Lab Gourmet", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=200"),
                                Triple("Truffle Butter Fries", "Burger Lab Gourmet", "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=200"),
                                Triple("Spicy Diavola Pizza", "La Saporito Pizzeria", "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=200")
                            ).forEach { (foodName, restName, img) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ZeroCard)
                                        .clickable { viewModel.updateSearchQuery(foodName) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = img,
                                        contentDescription = foodName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(foodName, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("By $restName", color = ZeroTextSecondary, fontSize = 15.sp)
                                    }
                                    Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                // Search Results list categorized based on active tab
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (searchResults.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 80.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No matches found for \"$searchQuery\"", color = ZeroTextSecondary, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Try adjusting search keywords or filters.", color = ZeroBorder, fontSize = 14.sp)
                            }
                        }
                    } else {
                        // Display sections depending on the ActiveTab selected
                        if (activeTab == "All" || activeTab == "Restaurants") {
                            item {
                                Text("Matching Restaurants", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            items(searchResults, key = { "rest_${it.id}" }) { rest ->
                                val isFav = favorites.any { it.restaurantId == rest.id }
                                RestaurantCard(
                                    restaurant = rest,
                                    isFavorite = isFav,
                                    onFavoriteClick = { viewModel.toggleFavorite(rest) },
                                    onClick = { onNavigateToRestaurant(rest.id) }
                                )
                            }
                        }

                        if (activeTab == "All" || activeTab == "Dishes") {
                            // Extract matching menu items
                            val matchingDishes = searchResults.flatMap { rest ->
                                rest.menuItems.filter {
                                    it.name.contains(searchQuery, ignoreCase = true) ||
                                            it.category.contains(searchQuery, ignoreCase = true)
                                }.map { item -> item to rest }
                            }

                            if (matchingDishes.isNotEmpty()) {
                                item {
                                    Text("Food & Special Dishes", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                items(matchingDishes, key = { "dish_${it.first.id}_${it.second.id}" }) { (dish, rest) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(ZeroCard)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                            .clickable { onNavigateToRestaurant(rest.id) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = dish.imageUrl,
                                            contentDescription = dish.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(70.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .border(1.dp, if (dish.isVeg) Color.Green else Color.Red)
                                                        .padding(2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(if (dish.isVeg) Color.Green else Color.Red)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(dish.name, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(dish.description, color = ZeroTextSecondary, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(dish.price.toInr(), color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("at ${rest.name}", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        if (activeTab == "All" || activeTab == "Tables") {
                            item {
                                Text("Dining Tables & Availability (Module 6)", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            items(searchResults) { rest ->
                                val listTables = listOf("2 Seater Window Side", "4 Seater Family Booth", "Rooftop Couple Alcove")
                                listTables.forEach { tableTitle ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ZeroCard)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                            .clickable { onNavigateToRestaurant(rest.id) }
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(tableTitle, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(rest.name, color = ZeroTextSecondary, fontSize = 15.sp)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ZeroPrimary.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("Reserve Now", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (activeTab == "All" || activeTab == "Offers") {
                            item {
                                Text("Active Offers & Discount Promo Codes", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            items(searchResults) { rest ->
                                if (rest.discountText.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ZeroPrimary.copy(alpha = 0.08f))
                                            .border(1.dp, ZeroPrimary, RoundedCornerShape(12.dp))
                                            .clickable { onNavigateToRestaurant(rest.id) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.LocalOffer, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(rest.discountText, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("Available at ${rest.name}", color = ZeroTextSecondary, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                        }

                        if (activeTab == "All" || activeTab == "Events") {
                            item {
                                Text("Live Restaurant Events (Module 10)", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            items(searchResults) { rest ->
                                val listEvents = listOf("Live Jazz Music Performance", "Chef Special Weekend Special", "Happy Hours Double Drinks")
                                listEvents.forEach { ev ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ZeroCard)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                            .clickable { onNavigateToRestaurant(rest.id) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(ev, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(rest.name, color = ZeroTextSecondary, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search Filters Bottom Sheet
        if (showFiltersSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFiltersSheet = false },
                containerColor = ZeroCard,
                dragHandle = { BottomSheetDefaults.DragHandle(color = ZeroBorder) }
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Smart Filters", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            TextButton(onClick = {
                                filterDistanceMax = null
                                filterMinRating = null
                                filterPriceMax = null
                                filterOpenNow = false
                                filterPureVeg = false
                                filterRooftop = false
                                filterOutdoorSeating = false
                                filterFamilyFriendly = false
                                filterPetFriendly = false
                                filterWheelchairAccessible = false
                                filterFastestDining = false
                                sortByOption = "Recommended"
                            }) {
                                Text("Reset All", color = ZeroPrimary)
                            }
                        }
                    }

                    // Sort By Options
                    item {
                        Text("Sort By", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val sorts = listOf("Recommended", "Nearest", "Highest Rated", "Lowest Price", "Fastest Arrival", "Newest")
                            sorts.forEach { option ->
                                val isSel = sortByOption == option
                                FilterChip(
                                    selected = isSel,
                                    onClick = { sortByOption = option },
                                    label = { Text(option) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ZeroPrimary,
                                        selectedLabelColor = Color.Black,
                                        containerColor = ZeroCardSecondary,
                                        labelColor = ZeroTextSecondary
                                    )
                                )
                            }
                        }
                    }

                    // Distance Filter
                    item {
                        Text("Distance Limit", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1.0, 3.0, 5.0).forEach { dist ->
                                val isSel = filterDistanceMax == dist
                                FilterChip(
                                    selected = isSel,
                                    onClick = { filterDistanceMax = if (isSel) null else dist },
                                    label = { Text("< $dist km") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ZeroPrimary,
                                        selectedLabelColor = Color.Black
                                    )
                                )
                            }
                        }
                    }

                    // Rating Filter
                    item {
                        Text("Minimum Rating", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4.5, 4.7, 4.9).forEach { rating ->
                                val isSel = filterMinRating == rating
                                FilterChip(
                                    selected = isSel,
                                    onClick = { filterMinRating = if (isSel) null else rating },
                                    label = { Text("★ $rating+") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ZeroPrimary,
                                        selectedLabelColor = Color.Black
                                    )
                                )
                            }
                        }
                    }

                    // Ambience & Accessibility Toggles
                    item {
                        Text("Ambience & Preferences", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Rooftop Dining" to { filterRooftop = !filterRooftop; filterRooftop },
                                "Outdoor Seating" to { filterOutdoorSeating = !filterOutdoorSeating; filterOutdoorSeating },
                                "Family Friendly" to { filterFamilyFriendly = !filterFamilyFriendly; filterFamilyFriendly },
                                "Pet Friendly Cafes" to { filterPetFriendly = !filterPetFriendly; filterPetFriendly },
                                "Wheelchair Accessible" to { filterWheelchairAccessible = !filterWheelchairAccessible; filterWheelchairAccessible },
                                "Fastest Arrival Mode" to { filterFastestDining = !filterFastestDining; filterFastestDining }
                            ).forEach { (label, toggleAction) ->
                                var checkedState by remember { mutableStateOf(false) }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            checkedState = toggleAction()
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(label, color = ZeroTextPrimary, fontSize = 15.sp)
                                    Switch(
                                        checked = checkedState,
                                        onCheckedChange = { checkedState = toggleAction() },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.Black,
                                            checkedTrackColor = ZeroPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { showFiltersSheet = false },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Apply Smart Filters", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Voice Search Simulated overlay Dialog
        if (voiceSearchActive) {
            AlertDialog(
                onDismissRequest = { voiceSearchActive = false },
                title = { Text("Voice Recognition Engine", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Listening for food queries...", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator(color = ZeroPrimary, strokeWidth = 3.dp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.updateSearchQuery("Burger Lab")
                            voiceSearchActive = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                    ) {
                        Text("Simulate: 'Burger Lab'")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { voiceSearchActive = false }) {
                        Text("Cancel", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}

// FlowRow implementation fallback for compose since FlowRow is available in experimental
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Row(
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}
