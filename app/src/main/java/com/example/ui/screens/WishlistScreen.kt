package com.example.ui.screens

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    viewModel: ZeroViewModel,
    onNavigateToRestaurant: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    val savedCollections by viewModel.savedCollections.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newColName by remember { mutableStateOf("") }
    var activeCollectionName by remember { mutableStateOf<String?>(null) }
    var selectedRestForCollections by remember { mutableStateOf<com.example.data.Restaurant?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Your Wishlist", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        if (viewModel.supabaseClient.isConfigured()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(Color(0xFF4CAF50))
                                )
                                Text(
                                    text = "Supabase Synced",
                                    color = Color(0xFF4CAF50),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Text(
                                text = "Local Mode",
                                color = ZeroPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                actions = {
                    if (viewModel.supabaseClient.isConfigured()) {
                        IconButton(onClick = { viewModel.syncFavoritesWithSupabase() }) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Sync Favorites",
                                tint = ZeroPrimary
                            )
                        }
                    }
                },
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
            // Section: Custom Saved Collections Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Saved Collections",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Organize your favorite restaurants",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp
                        )
                    }
                    TextButton(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = ZeroPrimary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Section: Custom Saved Collections Carousel
            item {
                if (savedCollections.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ZeroCard)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No collections created yet.", color = ZeroTextSecondary, fontSize = 14.sp)
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(savedCollections.keys.toList()) { colName ->
                            val itemIds = savedCollections[colName] ?: emptyList()
                            Box(
                                modifier = Modifier
                                    .width(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCard)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .clickable { activeCollectionName = colName }
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = ZeroPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = colName,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${itemIds.size} spots",
                                        color = ZeroTextSecondary,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section: Favorites Title
            item {
                Text(
                    text = "All Saved Favorites",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (favorites.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = ZeroBorder,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No general favorites", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Tap the heart icon on any restaurant.", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                    }
                }
            } else {
                items(favorites) { fav ->
                    val fullRestaurant = viewModel.catalogRestaurants.find { it.id == fav.restaurantId }
                        ?: com.example.data.Restaurant(
                            id = fav.restaurantId,
                            name = fav.restaurantName,
                            imageUrl = fav.imageUrl,
                            logoUrl = "",
                            cuisine = fav.cuisine,
                            rating = fav.rating,
                            reviewsCount = 100,
                            distance = 1.5,
                            eta = "20 mins",
                            prepTime = "15 mins",
                            deliveryFee = 25.0,
                            discountText = "",
                            isPremium = false,
                            isFastDelivery = true,
                            latitude = 0.0,
                            longitude = 0.0
                        )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ZeroCard)
                            .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
                            .clickable { onNavigateToRestaurant(fav.restaurantId) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = fav.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fav.restaurantName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = fav.cuisine,
                                color = ZeroTextSecondary,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFE5A93B), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(fav.rating.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }

                        // Button to manage collections
                        IconButton(
                            onClick = {
                                selectedRestForCollections = fullRestaurant
                            }
                        ) {
                            Icon(Icons.Default.CreateNewFolder, contentDescription = "Manage Collections", tint = ZeroPrimary)
                        }

                        IconButton(
                            onClick = {
                                viewModel.toggleFavorite(fullRestaurant)
                            }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorite", tint = ZeroPrimary)
                        }
                    }
                }
            }
        }
    }

    // Dialogs & Sheets
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = ZeroCard,
            title = { Text("Create Collection", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newColName,
                    onValueChange = { newColName = it },
                    label = { Text("Collection Name", color = ZeroPrimary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ZeroPrimary,
                        unfocusedBorderColor = ZeroBorder,
                        focusedLabelColor = ZeroPrimary,
                        unfocusedLabelColor = ZeroTextSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newColName.isNotBlank()) {
                            viewModel.createCollection(newColName.trim())
                            newColName = ""
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                ) {
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    if (selectedRestForCollections != null) {
        val rest = selectedRestForCollections!!
        ModalBottomSheet(
            onDismissRequest = { selectedRestForCollections = null },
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
                    Column {
                        Text("Organize Restaurant", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(rest.name, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { selectedRestForCollections = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Select collections to add or remove this restaurant:", color = ZeroTextSecondary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    savedCollections.forEach { (colName, list) ->
                        val isContained = list.contains(rest.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ZeroCardSecondary)
                                .clickable {
                                    viewModel.toggleRestaurantInCollection(colName, rest.id)
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = if (isContained) ZeroPrimary else ZeroTextSecondary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(colName, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Checkbox(
                                checked = isContained,
                                onCheckedChange = {
                                    viewModel.toggleRestaurantInCollection(colName, rest.id)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = ZeroPrimary,
                                    uncheckedColor = ZeroBorder,
                                    checkmarkColor = Color.Black
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { selectedRestForCollections = null },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (activeCollectionName != null) {
        val colName = activeCollectionName!!
        val restIds = savedCollections[colName] ?: emptyList()
        val restList = viewModel.catalogRestaurants.filter { restIds.contains(it.id) }

        ModalBottomSheet(
            onDismissRequest = { activeCollectionName = null },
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
                    Column {
                        Text("$colName Collection", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("${restList.size} Saved Spots", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { activeCollectionName = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = ZeroTextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (restList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = ZeroBorder, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("This collection is empty", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Organize spots by clicking the folder icon on any favorite.", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)
                    ) {
                        items(restList) { rest ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ZeroCardSecondary)
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                                    .clickable {
                                        activeCollectionName = null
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
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rest.name, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(rest.cuisine, color = ZeroTextSecondary, fontSize = 15.sp, maxLines = 1)
                                    Text("★ ${rest.rating} • ${rest.distance} km", color = ZeroPrimary, fontSize = 15.sp)
                                }
                                IconButton(
                                    onClick = {
                                        viewModel.toggleRestaurantInCollection(colName, rest.id)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red.copy(alpha = 0.8f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { activeCollectionName = null },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
