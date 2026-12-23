package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MenuItem
import com.example.data.Restaurant
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.VegNonVegBadge
import com.example.ui.components.ZeroButton
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.viewmodel.getDietaryBadges
import com.example.viewmodel.DietaryBadge
import com.example.utils.toInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    viewModel: ZeroViewModel,
    restaurantId: String,
    onBack: () -> Unit,
    onNavigateToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val restaurant = viewModel.catalogRestaurants.find { it.id == restaurantId } ?: viewModel.catalogRestaurants.first()
    val favorites by viewModel.favorites.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val dietaryConstraints by viewModel.dietaryConstraints.collectAsState()
    val isFavorite = favorites.any { it.restaurantId == restaurant.id }

    var menuSearchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeCustomizationItem by remember { mutableStateOf<MenuItem?>(null) }

    val menuCategories = remember(restaurant.menuItems) {
        (listOf("All", "Healthy Choices", "Bestsellers") + restaurant.menuItems.map { it.category }.distinct().sorted()).distinct()
    }

    val filteredMenuItems = remember(menuSearchQuery, selectedCategory, restaurant.menuItems) {
        restaurant.menuItems.filter { item ->
            val matchSearch = menuSearchQuery.isBlank() ||
                    item.name.contains(menuSearchQuery, ignoreCase = true) || 
                    item.description.contains(menuSearchQuery, ignoreCase = true) ||
                    item.category.contains(menuSearchQuery, ignoreCase = true)
            val matchCategory = when (selectedCategory) {
                "All" -> true
                "Healthy Choices" -> item.isVeg
                "Bestsellers" -> item.isBestSeller
                else -> item.category.equals(selectedCategory, ignoreCase = true)
            }
            matchSearch && matchCategory
        }
    }

    Scaffold(
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                val totalCartQty = cartItems.sumOf { it.quantity }
                val totalCartPrice = cartItems.sumOf { it.price * it.quantity }
                Surface(
                    color = ZeroCard,
                    border = BorderStroke(1.dp, ZeroBorder),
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
                            Text("$totalCartQty Items added", color = ZeroTextSecondary, fontSize = 14.sp)
                            Text(
                                text = totalCartPrice.toInr(),
                                color = ZeroPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ZeroButton(
                            text = "View Cart",
                            onClick = onNavigateToCart,
                            icon = Icons.Default.ShoppingCart,
                            tag = "detail_view_cart_btn"
                        )
                    }
                }
            }
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                bottom = innerPadding.calculateBottomPadding() + 40.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            // Full-bleed top cover image with back navigation overlay
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    AsyncImage(
                        model = restaurant.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Black gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                    )

                    // Navigation Overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .size(40.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }

                        Row {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(restaurant) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) ZeroPrimary else Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = onNavigateToCart,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .size(40.dp)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = Color.White)
                            }
                        }
                    }

                    // Restaurant Info Overlay (aligned bottom)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = restaurant.logoUrl,
                                fontSize = 28.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = restaurant.name,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Info Card Block
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = restaurant.cuisine,
                        color = ZeroTextSecondary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats indicators
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ZeroCard)
                            .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFE5A93B), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(restaurant.rating.toString(), color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text("${restaurant.reviewsCount} reviews", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${restaurant.distance} km", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text("Distance", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(restaurant.eta, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text("Delivery time", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Active Coupon Info
                    GlassmorphicCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("PROMOTION ACTIVE", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(restaurant.discountText, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Dynamic Scrolling Category Filters (All, Veg Only, Bestsellers, Pizza, Burgers, etc.)
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(menuCategories, key = { it }) { cat ->
                        val isSelected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ZeroPrimary else ZeroCard)
                                .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("menu_category_chip_$cat")
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color.Black else ZeroTextSecondary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Menu Search Input
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    ZeroTextField(
                        value = menuSearchQuery,
                        onValueChange = { menuSearchQuery = it },
                        placeholder = "Search items by name or category...",
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ZeroPrimary) },
                        trailingIcon = {
                            if (menuSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { menuSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = Color.Gray)
                                }
                            }
                        },
                        tag = "menu_search_input"
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Menu Section Title
            item {
                Text(
                    text = "Gourmet Menu (${filteredMenuItems.size})",
                    color = ZeroTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            // Interactive Menu Items List
            if (filteredMenuItems.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No dishes found",
                            tint = ZeroBorder,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No dishes match your selection",
                            color = ZeroTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try typing a different name, or tap another category chip above.",
                            color = ZeroTextSecondary,
                            fontSize = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                items(filteredMenuItems, key = { it.id }) { item ->
                    val quantityInCart = cartItems.find { it.itemId == item.id }?.quantity ?: 0
                    MenuItemRow(
                        item = item,
                        quantityInCart = quantityInCart,
                        dietaryConstraints = dietaryConstraints,
                        onAddClick = {
                            if (item.variants.isNotEmpty() || item.addOns.isNotEmpty()) {
                                activeCustomizationItem = item
                            } else {
                                viewModel.addToCart(item, restaurant)
                            }
                        },
                        onIncrease = {
                            val cartItem = cartItems.find { it.itemId == item.id }
                            if (cartItem != null) {
                                viewModel.increaseCartItemQuantity(cartItem)
                            }
                        },
                        onDecrease = {
                            val cartItem = cartItems.find { it.itemId == item.id }
                            if (cartItem != null) {
                                viewModel.decreaseCartItemQuantity(cartItem)
                            }
                        }
                    )
                }
            }
        }

        // Customization Dialog for Variants & Addons
        activeCustomizationItem?.let { item ->
            var selectedVariantIndex by remember { mutableStateOf(0) }
            val selectedAddons = remember { mutableStateListOf<Boolean>().apply { addAll(List(item.addOns.size) { false }) } }
            var specialInstructions by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { activeCustomizationItem = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VegNonVegBadge(isVeg = item.isVeg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(item.name, color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Variants
                        if (item.variants.isNotEmpty()) {
                            Text("Choose Size/Variant", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            item.variants.forEachIndexed { idx, varName ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedVariantIndex = idx }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedVariantIndex == idx,
                                        onClick = { selectedVariantIndex = idx },
                                        colors = RadioButtonDefaults.colors(selectedColor = ZeroPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(varName, color = ZeroTextPrimary, fontSize = 14.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Add-ons
                        if (item.addOns.isNotEmpty()) {
                            Text("Select Add-ons (Optional)", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            item.addOns.forEachIndexed { idx, addOn ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedAddons[idx] = !selectedAddons[idx] }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = selectedAddons[idx],
                                        onCheckedChange = { selectedAddons[idx] = it },
                                        colors = CheckboxDefaults.colors(checkedColor = ZeroPrimary, checkmarkColor = Color.Black)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(addOn.name, color = ZeroTextPrimary, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text("+${addOn.price.toInr()}", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Special instructions text box
                        Text("Special Instructions", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        ZeroTextField(
                            value = specialInstructions,
                            onValueChange = { specialInstructions = it },
                            placeholder = "e.g., No onions, extra spicy..."
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val variantText = if (item.variants.isNotEmpty()) item.variants[selectedVariantIndex] else ""
                            val checkedAddonsText = item.addOns.filterIndexed { idx, _ -> selectedAddons[idx] }.joinToString { it.name }
                            val totalCustomText = listOfNotNull(
                                variantText.takeIf { it.isNotBlank() },
                                checkedAddonsText.takeIf { it.isNotBlank() },
                                specialInstructions.takeIf { it.isNotBlank() }
                            ).joinToString(" | ")

                            viewModel.addToCart(item, restaurant, 1, totalCustomText)
                            activeCustomizationItem = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                    ) {
                        Text("Confirm Add", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeCustomizationItem = null }) {
                        Text("Cancel", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}

@Composable
fun MenuItemRow(
    item: MenuItem,
    quantityInCart: Int,
    onAddClick: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
    dietaryConstraints: Set<String> = emptySet()
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(0.5.dp, ZeroBorder)
            .background(ZeroCard)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.3f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VegNonVegBadge(isVeg = item.isVeg)
                if (item.isBestSeller) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE5A93B).copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("★ BESTSELLER", color = Color(0xFFE5A93B), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                color = ZeroTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.description,
                color = ZeroTextSecondary,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            val badges = getDietaryBadges(item, dietaryConstraints)
            if (badges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    badges.forEach { badge ->
                        val bgColor = if (badge.isWarning) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                        val textColor = if (badge.isWarning) Color(0xFFC62828) else Color(0xFF2E7D32)
                        val borderColor = if (badge.isWarning) Color(0xFFFFCDD2) else Color(0xFFC8E6C9)
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(bgColor)
                                .border(0.5.dp, borderColor, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(badge.icon, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = badge.label,
                                    color = textColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                     text = item.price.toInr(),
                     color = ZeroPrimary,
                     fontSize = 15.sp,
                     fontWeight = FontWeight.Bold
                )
                // Fake original price for strikeout
                Text(
                     text = (item.price * 1.25).toInr(),
                     color = ZeroTextSecondary,
                     fontSize = 14.sp,
                     textDecoration = TextDecoration.LineThrough,
                     modifier = Modifier.padding(start = 8.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "• ${item.prepTime} • ${item.calories} kcal",
                    color = ZeroTextSecondary,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Food photo and Add Button Column
        Column(
            modifier = Modifier.weight(0.7f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Add button / Quantity selector
            if (quantityInCart == 0) {
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("menu_item_add_${item.id}")
                ) {
                    Text("ADD", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZeroCardSecondary)
                        .border(1.dp, ZeroPrimary, RoundedCornerShape(12.dp))
                        .height(34.dp)
                        .padding(horizontal = 4.dp)
                ) {
                    IconButton(onClick = onDecrease, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = quantityInCart.toString(),
                        color = ZeroTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = onIncrease, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
