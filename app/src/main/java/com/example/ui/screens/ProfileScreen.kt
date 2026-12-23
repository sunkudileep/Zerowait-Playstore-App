package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.AddressEntity
import com.example.data.DiningReservationEntity
import com.example.data.DiningReviewEntity
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ZeroViewModel,
    onNavigateToWallet: () -> Unit,
    onNavigateToAddresses: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToRestaurant: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Core states
    val currentUser by viewModel.currentUser.collectAsState()
    val balance by viewModel.walletBalance.collectAsState()
    val addresses by viewModel.addresses.collectAsState()
    val reservations by viewModel.diningReservations.collectAsState()
    val reviews by viewModel.getAllDiningReviews().collectAsState(initial = emptyList())
    
    // Preferences persistent helpers
    val sharedPrefs = remember(context) { context.getSharedPreferences("zero_wait_profile_prefs", android.content.Context.MODE_PRIVATE) }
    
    var profileImageUri by remember {
        mutableStateOf(sharedPrefs.getString("profile_image_uri", null))
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            sharedPrefs.edit().putString("profile_image_uri", it.toString()).apply()
            profileImageUri = it.toString()
        }
    }
    
    // Local lists for photo and card simulation
    val savedCards by viewModel.savedCards.collectAsState()
    
    var savedPhotos by remember {
        mutableStateOf(
            sharedPrefs.getStringSet("saved_photos", setOf(
                "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&caption=Amazing Biryani",
                "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&caption=Pizza Lovers",
                "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&caption=Burger Fest"
            ))?.toList() ?: listOf(
                "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&caption=Amazing Biryani",
                "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&caption=Pizza Lovers",
                "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&caption=Burger Fest"
            )
        )
    }

    var followerCount by remember { mutableStateOf(sharedPrefs.getInt("follower_count", 142)) }
    
    var followersList by remember {
        mutableStateOf(
            listOf(
                Triple("Rajesh Kumar", "Bengaluru", true),
                Triple("Priya Sharma", "Mumbai", false),
                Triple("Aisha Khan", "Hyderabad", true),
                Triple("Vikram Aditya", "Delhi", false)
            )
        )
    }

    // Active Selection State
    var activeTab by remember { mutableStateOf("Recently Viewed") }
    var activeMobileSubScreen by remember { mutableStateOf<String?>(null) }
    
    // Dialog control states
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }
    var showAddPhotoDialog by remember { mutableStateOf(false) }
    var showWriteReviewDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    // Helpers to save local lists
    val savePhotosLocal: (List<String>) -> Unit = { list ->
        savedPhotos = list
        sharedPrefs.edit().putStringSet("saved_photos", list.toSet()).apply()
    }

    Scaffold(
        containerColor = ZeroBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isTablet = maxWidth >= 720.dp
            
            Column(modifier = Modifier.fillMaxSize()) {
                if (isTablet) {
                    // --- 1. BANNER & HEADER SECTION (ZOMATO STYLE) ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        // Banner Image Backdrop (Dark thematic textured look)
                        AsyncImage(
                            model = "https://images.unsplash.com/photo-1508739773434-c26b3d09e071?w=1200&auto=format&fit=crop&q=80",
                            contentDescription = "Profile Banner Backdrop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Dark atmospheric gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        
                        // Content within the Banner
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left: Avatar & Profile name
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .border(3.dp, Color.White, CircleShape)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6B46C1)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentUser?.name?.take(1)?.uppercase() ?: "D",
                                        color = Color.White,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(16.dp))
                                
                                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                                    Text(
                                        text = currentUser?.name ?: "Dilip Sunku",
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(ZeroPrimary.copy(alpha = 0.25f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = currentUser?.membershipTier ?: "Platinum Elite",
                                                color = ZeroPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            
                            // Right Side: Stats (Reviews, Photos, Followers)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                BannerStatItem(count = reviews.size.toString(), label = "Reviews")
                                VerticalDivider()
                                BannerStatItem(count = savedPhotos.size.toString(), label = "Photos")
                                VerticalDivider()
                                BannerStatItem(count = followerCount.toString(), label = "Followers")
                            }
                        }
                        
                        // Edit Profile Button overlayed at top right of the banner
                        Button(
                            onClick = { showEditProfileDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .height(32.dp)
                                .testTag("edit_profile_btn")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit profile", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    // --- 2. BOTTOM MASTER-DETAIL CONTENT AREA ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // Left Pane: Navigation Sidebar
                        Row(
                            modifier = Modifier
                                .width(280.dp)
                                .fillMaxHeight()
                        ) {
                            Surface(
                                tonalElevation = 1.dp,
                                color = ZeroCard,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                SidebarContent(
                                    selectedTab = activeTab,
                                    onTabSelected = { activeTab = it },
                                    onLogout = {
                                        showLogoutConfirmDialog = true
                                    }
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(1.dp)
                                    .background(ZeroBorder)
                            )
                        }
                        
                        // Right Pane: Active Tab Details
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f)
                                .background(ZeroBackground)
                        ) {
                            DetailPaneContent(
                                tabName = activeTab,
                                viewModel = viewModel,
                                restaurants = viewModel.catalogRestaurants,
                                reviews = reviews,
                                savedCards = savedCards,
                                savedPhotos = savedPhotos,
                                followersList = followersList,
                                onNavigateToRestaurant = onNavigateToRestaurant,
                                onAddAddressClick = { showAddAddressDialog = true },
                                onAddCardClick = { showAddCardDialog = true },
                                onAddPhotoClick = { showAddPhotoDialog = true },
                                onWriteReviewClick = { showWriteReviewDialog = true },
                                onDeleteAddress = { id -> viewModel.removeAddress(id) },
                                onDeleteCard = { card -> viewModel.deleteCard(card) },
                                onDeletePhoto = { photo -> savePhotosLocal(savedPhotos - photo) },
                                onFollowToggle = { name ->
                                    followersList = followersList.map {
                                        if (it.first == name) {
                                            val nextFollowState = !it.third
                                            if (nextFollowState) followerCount++ else followerCount--
                                            it.copy(third = nextFollowState)
                                        } else it
                                    }
                                }
                            )
                        }
                    }
                } else {
                    // Smartphone / Mobile: Premium Redesigned Profile Screen (Exact to Mockup)
                    if (activeMobileSubScreen == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ZeroBackground)
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Dark Emerald Pine Header (#01573D)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF01573D))
                                    .padding(bottom = 32.dp)
                            ) {
                                // Settings Icon Top Right
                                IconButton(
                                    onClick = { onNavigateToSettings() },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .statusBarsPadding()
                                        .padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                // Profile Header Details Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .padding(start = 24.dp, top = 44.dp, end = 24.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Large Profile photo with edit badge
                                    Box(
                                        modifier = Modifier
                                            .size(85.dp)
                                            .clickable {
                                                try {
                                                    imagePickerLauncher.launch("image/*")
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Error opening gallery", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    ) {
                                        if (profileImageUri != null) {
                                            AsyncImage(
                                                model = profileImageUri,
                                                contentDescription = "Profile Photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .border(3.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                            )
                                        } else {
                                            // Beautiful elegant initials placeholder
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(Color(0xFF6B46C1), Color(0xFFFECA57))
                                                        )
                                                    )
                                                    .border(3.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = currentUser?.name?.take(1)?.uppercase() ?: "D",
                                                    color = Color.White,
                                                    fontSize = 32.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(26.dp)
                                                .background(Color.White, CircleShape)
                                                .border(1.5.dp, Color(0xFF01573D), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Profile Photo",
                                                tint = Color(0xFF01573D),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Hey, Dileep 👋",
                                            color = Color.White,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        
                                        Text(
                                            text = currentUser?.email ?: "dileep.kumar@email.com",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )

                                        // Gold Member Badge
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .padding(top = 8.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0xFFFECA57))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFF5D4037),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Gold Member",
                                                color = Color(0xFF5D4037),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            // White Rounded Content Card sliding over Green background
                            Surface(
                                color = ZeroCard,
                                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset(y = (-20).dp)
                                    .weight(1f, fill = false)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 24.dp, bottom = 90.dp)
                                ) {
                                    // My Account Section
                                    Text(
                                        text = "My Account",
                                        color = ZeroTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                                    )

                                    // Horizontal Quick Actions Row
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        AccountOptionItem(
                                            icon = Icons.Default.Person,
                                            label = "Personal Info",
                                            onClick = { showEditProfileDialog = true }
                                        )
                                        AccountOptionItem(
                                            icon = Icons.Default.LocationOn,
                                            label = "Addresses",
                                            onClick = { activeMobileSubScreen = "My addresses" }
                                        )
                                        AccountOptionItem(
                                            icon = Icons.Default.CreditCard,
                                            label = "Payment\nMethods",
                                            onClick = { activeMobileSubScreen = "Manage Cards" }
                                        )
                                        AccountOptionItem(
                                            icon = Icons.Default.Notifications,
                                            label = "Notifications",
                                            onClick = { activeMobileSubScreen = "Notifications" }
                                        )
                                    }

                                    Divider(color = ZeroBorder.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp))

                                    // Vertical Menu List
                                    ProfileMenuRow(
                                        icon = Icons.Default.History,
                                        title = "My Orders",
                                        onClick = { activeMobileSubScreen = "My Orders" }
                                    )
                                    ProfileMenuRow(
                                        icon = Icons.Default.FavoriteBorder,
                                        title = "Favourites",
                                        onClick = { activeMobileSubScreen = "Recently Viewed" }
                                    )
                                    ProfileMenuRow(
                                        icon = Icons.Default.Star,
                                        title = "Loyalty Points",
                                        badgeText = "320 pts",
                                        badgeColor = Color(0xFFE8F5E9),
                                        badgeTextColor = Color(0xFF2E7D32),
                                        onClick = { activeMobileSubScreen = "Loyalty Points" }
                                    )
                                    ProfileMenuRow(
                                        icon = Icons.Default.Star,
                                        title = "Gold Membership",
                                        badgeText = "Active",
                                        badgeColor = Color(0xFFE8F5E9),
                                        badgeTextColor = Color(0xFF2E7D32),
                                        onClick = { activeMobileSubScreen = "Gold Membership" }
                                    )
                                    ProfileMenuRow(
                                        icon = Icons.Default.Info,
                                        title = "Help & Support",
                                        onClick = { activeMobileSubScreen = "Help & Support" }
                                    )
                                    ProfileMenuRow(
                                        icon = Icons.Default.Info,
                                        title = "About ZeroWait",
                                        onClick = { activeMobileSubScreen = "Brand Board" }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Logout Button (Light red background, red bold text)
                                    Button(
                                        onClick = { showLogoutConfirmDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp)
                                            .height(50.dp)
                                    ) {
                                        Text(
                                            text = "Logout",
                                            color = Color(0xFFC62828),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Mobile subscreen detail pane view with dynamic back navigation header
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ZeroBackground)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .background(ZeroCard)
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            ) {
                                IconButton(onClick = { activeMobileSubScreen = null }) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = ZeroPrimary
                                    )
                                }
                                Text(
                                    text = activeMobileSubScreen ?: "",
                                    color = ZeroTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                            Divider(color = ZeroBorder, thickness = 1.dp)
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                DetailPaneContent(
                                    tabName = activeMobileSubScreen ?: "",
                                    viewModel = viewModel,
                                    restaurants = viewModel.catalogRestaurants,
                                    reviews = reviews,
                                    savedCards = savedCards,
                                    savedPhotos = savedPhotos,
                                    followersList = followersList,
                                    onNavigateToRestaurant = onNavigateToRestaurant,
                                    onAddAddressClick = { showAddAddressDialog = true },
                                    onAddCardClick = { showAddCardDialog = true },
                                    onAddPhotoClick = { showAddPhotoDialog = true },
                                    onWriteReviewClick = { showWriteReviewDialog = true },
                                    onDeleteAddress = { id -> viewModel.removeAddress(id) },
                                    onDeleteCard = { card -> viewModel.deleteCard(card) },
                                    onDeletePhoto = { photo -> savePhotosLocal(savedPhotos - photo) },
                                    onFollowToggle = { name ->
                                        followersList = followersList.map {
                                            if (it.first == name) {
                                                val nextFollowState = !it.third
                                                if (nextFollowState) followerCount++ else followerCount--
                                                it.copy(third = nextFollowState)
                                            } else it
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ========================================================
    // --- 3. DIALOGS & SHEET MODALS (FULLY OPERATIONAL) ---
    // ========================================================

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = { Text("Sign Out", fontWeight = FontWeight.Bold, color = ZeroTextPrimary) },
            text = { Text("Are you sure you want to sign out from your account?", color = ZeroTextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        viewModel.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Sign Out", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false }
                ) {
                    Text("Cancel", color = ZeroTextSecondary)
                }
            },
            containerColor = ZeroCard,
            tonalElevation = 6.dp
        )
    }

    // 1. Edit Profile Dialog
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(currentUser?.name ?: "Dilip Sunku") }
        var tempEmail by remember { mutableStateOf(currentUser?.email ?: "dilip@zomato.com") }
        
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile Details", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Your Name") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempEmail,
                        onValueChange = { tempEmail = it },
                        label = { Text("Email Address") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfileNameAndEmail(tempName, tempEmail)
                        showEditProfileDialog = false
                        Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = ZeroPrimary)
                }
            },
            containerColor = ZeroCard
        )
    }

    // 2. Add Saved Address Dialog
    if (showAddAddressDialog) {
        var addressType by remember { mutableStateOf("Home") }
        var addressLine by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text("Add Delivery Address", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Address Type", color = ZeroTextSecondary, fontSize = 14.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Home", "Work", "Other").forEach { type ->
                            val isSelected = addressType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ZeroPrimary else ZeroCardSecondary)
                                    .clickable { addressType = type }
                                    .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(8.dp))
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(type, color = if (isSelected) Color.White else ZeroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = addressLine,
                        onValueChange = { addressLine = it },
                        placeholder = { Text("Enter full address details...") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (addressLine.isNotBlank()) {
                            viewModel.addAddress(addressType, addressLine)
                            showAddAddressDialog = false
                            Toast.makeText(context, "Address added successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter address details.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Add Address", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddressDialog = false }) {
                    Text("Cancel", color = ZeroPrimary)
                }
            },
            containerColor = ZeroCard
        )
    }

    // 3. Add Saved Card Dialog
    if (showAddCardDialog) {
        var cardNumber by remember { mutableStateOf("") }
        var cardBrand by remember { mutableStateOf("Visa") }
        
        AlertDialog(
            onDismissRequest = { showAddCardDialog = false },
            title = { Text("Add Payment Card", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Visa", "MasterCard", "Rupay").forEach { brand ->
                            val isSelected = cardBrand == brand
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ZeroPrimary else ZeroCardSecondary)
                                    .clickable { cardBrand = brand }
                                    .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(8.dp))
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(brand, color = if (isSelected) Color.White else ZeroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 4) cardNumber = it },
                        label = { Text("Card Last 4 Digits") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cardNumber.length == 4) {
                            val newCardStr = "$cardBrand •••• $cardNumber"
                            viewModel.addCard(newCardStr)
                            showAddCardDialog = false
                            Toast.makeText(context, "Card linked successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter exactly 4 digits.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Link Card", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCardDialog = false }) {
                    Text("Cancel", color = ZeroPrimary)
                }
            },
            containerColor = ZeroCard
        )
    }

    // 4. Add Dining Photo Dialog
    if (showAddPhotoDialog) {
        var photoUrl by remember { mutableStateOf("") }
        var photoCaption by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showAddPhotoDialog = false },
            title = { Text("Upload Food & Table Photo", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = photoUrl,
                        onValueChange = { photoUrl = it },
                        label = { Text("Unsplash Photo URL (Optional)") },
                        placeholder = { Text("https://images.unsplash.com/photo-...") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = photoCaption,
                        onValueChange = { photoCaption = it },
                        label = { Text("Caption") },
                        placeholder = { Text("Loved the premium biryani here!") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalUrl = if (photoUrl.isNotBlank()) photoUrl else "https://images.unsplash.com/photo-1543007630-9710e4a00a20?w=500"
                        val finalPhoto = "$finalUrl?caption=$photoCaption"
                        savePhotosLocal(savedPhotos + finalPhoto)
                        showAddPhotoDialog = false
                        Toast.makeText(context, "Photo uploaded successfully!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Upload Photo", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPhotoDialog = false }) {
                    Text("Cancel", color = ZeroPrimary)
                }
            },
            containerColor = ZeroCard
        )
    }

    // 5. Write Dining Review Dialog
    if (showWriteReviewDialog) {
        val selectedRest = viewModel.catalogRestaurants.firstOrNull()
        var selectedRestName by remember { mutableStateOf(selectedRest?.name ?: "Gourmet Lab") }
        var rating by remember { mutableStateOf(5) }
        var reviewText by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showWriteReviewDialog = false },
            title = { Text("Write a Dining Review", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Reviewing: $selectedRestName", color = ZeroTextPrimary, fontWeight = FontWeight.Bold)
                    
                    Text("Rating stars", color = ZeroTextSecondary, fontSize = 15.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { index ->
                            IconButton(
                                onClick = { rating = index },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (index <= rating) AppColors.RatingStars else ZeroTextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        placeholder = { Text("How was the zero-wait service, food, and seating?") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCardSecondary,
                            unfocusedContainerColor = ZeroCardSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reviewText.isNotBlank()) {
                            viewModel.submitDiningReview(
                                restaurantId = selectedRest?.id ?: "rest_blr_1",
                                restaurantName = selectedRestName,
                                rating = rating.toDouble(),
                                foodRating = rating.toDouble(),
                                serviceRating = rating.toDouble(),
                                ambienceRating = rating.toDouble(),
                                cleanlinessRating = rating.toDouble(),
                                waitRating = rating.toDouble(),
                                reviewText = reviewText,
                                recommendedDishes = ""
                            )
                            showWriteReviewDialog = false
                            Toast.makeText(context, "Review submitted to ledger!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter some review description.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Submit Review", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWriteReviewDialog = false }) {
                    Text("Cancel", color = ZeroPrimary)
                }
            },
            containerColor = ZeroCard
        )
    }
}

// ==========================================
// --- AUXILIARY HELPERS & COMPOSABLES ---
// ==========================================

@Composable
fun BannerStatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun VerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(Color.White.copy(alpha = 0.25f))
    )
}

@Composable
fun SidebarContent(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // --- Category 1: Activity ---
        SidebarCategoryHeader(title = "ACTIVITY")
        SidebarItem(title = "Reviews", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.RateReview)
        SidebarItem(title = "Photos", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.PhotoLibrary)
        SidebarItem(title = "Followers", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.Group)
        SidebarItem(title = "Recently Viewed", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.History)
        
        Spacer(modifier = Modifier.height(14.dp))
        
        // --- Category 2: Online Ordering ---
        SidebarCategoryHeader(title = "ONLINE ORDERING")
        SidebarItem(title = "My addresses", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.LocationOn)
        
        Spacer(modifier = Modifier.height(14.dp))
        
        // --- Category 3: Payments ---
        SidebarCategoryHeader(title = "PAYMENTS")
        SidebarItem(title = "Manage Cards", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.CreditCard)
        
        Spacer(modifier = Modifier.height(14.dp))
        
        // --- Category 4: Table Booking ---
        SidebarCategoryHeader(title = "TABLE BOOKING")
        SidebarItem(title = "Your Bookings", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.Event)
        
        Spacer(modifier = Modifier.height(14.dp))
        
        // --- Category 5: Personalization ---
        SidebarCategoryHeader(title = "PERSONALIZATION")
        SidebarItem(title = "Dietary Plans", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.Restaurant)
        
        Spacer(modifier = Modifier.height(14.dp))
        
        // --- Category 6: Brand Identity ---
        SidebarCategoryHeader(title = "BRAND IDENTITY")
        SidebarItem(title = "Brand Board", currentSelection = selectedTab, onTabSelected = onTabSelected, icon = Icons.Default.Palette)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Divider(color = ZeroBorder, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(12.dp))
        
        // Logout Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onLogout() }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.Red, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text("Logout Profile", color = Color.Red, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SidebarCategoryHeader(title: String) {
    Text(
        text = title,
        color = ZeroTextSecondary,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
fun SidebarItem(
    title: String,
    currentSelection: String,
    onTabSelected: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val isSelected = currentSelection == title
    
    val backgroundModifier = if (isSelected) {
        Modifier.background(
            Brush.horizontalGradient(
                colors = listOf(ZeroPrimary.copy(alpha = 0.15f), Color.Transparent)
            )
        )
    } else {
        Modifier
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(backgroundModifier)
            .clickable { onTabSelected(title) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) ZeroPrimary else ZeroTextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = if (isSelected) ZeroPrimary else ZeroTextPrimary,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ZeroPrimary)
                )
            } else {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ZeroTextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun DetailPaneContent(
    tabName: String,
    viewModel: ZeroViewModel,
    restaurants: List<com.example.data.Restaurant>,
    reviews: List<DiningReviewEntity>,
    savedCards: List<String>,
    savedPhotos: List<String>,
    followersList: List<Triple<String, String, Boolean>>,
    onNavigateToRestaurant: (String) -> Unit,
    onAddAddressClick: () -> Unit,
    onAddCardClick: () -> Unit,
    onAddPhotoClick: () -> Unit,
    onWriteReviewClick: () -> Unit,
    onDeleteAddress: (Int) -> Unit,
    onDeleteCard: (String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onFollowToggle: (String) -> Unit
) {
    val addresses by viewModel.addresses.collectAsState()
    val reservations by viewModel.diningReservations.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = tabName,
            color = ZeroTextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (tabName) {
            "My Orders" -> {
                val orders by viewModel.pastOrders.collectAsState()
                if (orders.isEmpty()) {
                    EmptyStatePlaceholder(message = "You haven't placed any orders yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        orders.forEach { ord ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(ord.restaurantName, color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    when (ord.status) {
                                                        "DELIVERED" -> Color(0xFFE8F5E9)
                                                        "CANCELLED" -> Color(0xFFFFEBEE)
                                                        else -> ZeroPrimary.copy(alpha = 0.15f)
                                                    }
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = ord.status,
                                                color = when (ord.status) {
                                                    "DELIVERED" -> Color(0xFF2E7D32)
                                                    "CANCELLED" -> Color(0xFFC62828)
                                                    else -> ZeroPrimary
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(ord.itemsSummary, color = ZeroTextSecondary, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = ZeroBorder.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.US).format(java.util.Date(ord.timestamp)),
                                            color = ZeroTextSecondary.copy(alpha = 0.7f),
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Total: ₹${ord.totalAmount.toInt()}",
                                            color = ZeroPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Loyalty Points" -> {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ZeroPrimary.copy(alpha = 0.1f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, ZeroPrimary, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Your Reward Points", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("320 pts", color = ZeroPrimary, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = 320f / 500f,
                            color = ZeroPrimary,
                            trackColor = ZeroBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("180 points away from a FREE gourmet meal!", color = ZeroTextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text("Available Promos & Coupons", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("ZEROWAIT", "Flat 20% off up to ₹150", "Valid on orders above ₹400"),
                        Triple("GOLDSEAT", "Free priority table upgrade", "Applicable on Gold tier reservations"),
                        Triple("SWEETTREAT", "Free Chef Special Dessert", "Valid on orders above ₹600")
                    ).forEach { (code, desc, cond) ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ZeroCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(desc, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(cond, color = ZeroTextSecondary, fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ZeroPrimary.copy(alpha = 0.15f))
                                        .border(1.dp, ZeroPrimary, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(code, color = ZeroPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

            "Gold Membership" -> {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2027)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFFFFD700), RoundedCornerShape(24.dp))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ZeroWait", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp)
                                    Text("GOLD MEMBER", color = Color(0xFFFFD700), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(40.dp))
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                            Text("Dileep Sunku", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("MEMBER ID: ZW-89304-DL", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                Text("STATUS: ACTIVE", color = Color(0xFF22C55E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text("Your Premium Privileges", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(
                        Pair("⚡ Instant Table Pre-seating", "Bypass standard live waiting queues with automated table assignments."),
                        Pair("👨‍🍳 Chef's Priority Queue", "Your pre-ordered meals are prioritised first in our partner kitchen queues."),
                        Pair("🎁 Complimentary Desserts", "Enjoy free curated chef specials with every order above ₹500."),
                        Pair("🛡️ Premium Customer Care", "Direct phone assistance and live dispatch monitors for your orders.")
                    ).forEach { (title, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ZeroCard, RoundedCornerShape(12.dp))
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(title, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(desc, color = ZeroTextSecondary, fontSize = 13.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            }

            "Notifications" -> {
                val notifications = remember {
                    listOf(
                        Triple("Table Reserved Successfully", "Your reservation at Gourmet Lab for Table T02 is confirmed.", "10 mins ago"),
                        Triple("Pre-order Prepared", "Your Chef Special Biryani is pre-staged and prepared.", "30 mins ago"),
                        Triple("Welcome Offer Activated", "Enjoy free delivery on your first 3 orders with coupon ZEROWAIT.", "1 hour ago"),
                        Triple("Gold Tier Unlocked", "Congratulations! You have been upgraded to the Gold Membership tier.", "Yesterday")
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    notifications.forEach { (title, desc, time) ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ZeroCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ZeroPrimary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(desc, color = ZeroTextSecondary, fontSize = 13.sp, lineHeight = 15.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(time, color = ZeroTextSecondary.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            "Help & Support" -> {
                Text(
                    text = "Have questions or need help? Our support team is available 24/7.",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Quick Support Contacts", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Call Toll-Free: 1800-ZW-HELP (9943)", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Email: concierge@zerowait.app", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text("Frequently Asked Questions", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Pair("How does pre-ordering work?", "You can order meals before arriving at the restaurant so that they are freshly prepared and served immediately when you sit down."),
                        Pair("How do I bypass the waiting list?", "By checking into a table via the app, ZeroWait allocates and schedules a seating arrangement dynamically to prevent waiting."),
                        Pair("Can I pay via UPI or Wallet?", "Yes! ZeroWait supports direct wallet top-ups, UPI links, and physical card processing securely with zero latency.")
                    ).forEach { (q, a) ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ZeroCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(q, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(a, color = ZeroTextSecondary, fontSize = 13.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            }

            "Recently Viewed" -> {
                Text(
                    text = "Restaurants you visited or explored recently",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val recentSpots = restaurants.take(3)
                if (recentSpots.isEmpty()) {
                    EmptyStatePlaceholder(message = "No recently viewed restaurants yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        recentSpots.forEach { rest ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToRestaurant(rest.id) }
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = rest.imageUrl,
                                        contentDescription = rest.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(70.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rest.name, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text(rest.cuisine, color = ZeroTextSecondary, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = AppColors.RatingStars, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(rest.rating.toString(), color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("(${rest.reviewsCount} reviews)", color = ZeroTextSecondary, fontSize = 15.sp)
                                        }
                                    }
                                    Icon(
                                        Icons.Default.KeyboardArrowRight,
                                        contentDescription = "Details",
                                        tint = ZeroPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "Reviews" -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your written restaurant ledger reviews", color = ZeroTextSecondary, fontSize = 14.sp)
                    Button(
                        onClick = onWriteReviewClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add review", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (reviews.isEmpty()) {
                    EmptyStatePlaceholder(message = "No reviews written yet. Tap 'Add review' to leave feedback!")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        reviews.forEach { rev ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(rev.restaurantName, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            (1..5).forEach { starIndex ->
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = if (starIndex <= rev.rating) AppColors.RatingStars else ZeroTextSecondary.copy(alpha = 0.3f),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = rev.reviewText,
                                        color = ZeroTextSecondary,
                                        fontSize = 14.sp,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Posted: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(java.util.Date(rev.timestamp))}",
                                        color = ZeroTextSecondary.copy(alpha = 0.7f),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "Photos" -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your uploaded gourmet dishes", color = ZeroTextSecondary, fontSize = 14.sp)
                    Button(
                        onClick = onAddPhotoClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Photo", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (savedPhotos.isEmpty()) {
                    EmptyStatePlaceholder(message = "No photos added yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        savedPhotos.chunked(2).forEach { rowPhotos ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowPhotos.forEach { photoData ->
                                    val url = photoData.substringBefore("?caption=")
                                    val caption = photoData.substringAfter("?caption=", "Gourmet Dish")
                                    
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                        ) {
                                            AsyncImage(
                                                model = url,
                                                contentDescription = caption,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            
                                            IconButton(
                                                onClick = { onDeletePhoto(photoData) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                                    .size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = "Delete Photo", tint = Color.White, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Text(
                                            text = caption,
                                            color = ZeroTextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(8.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (rowPhotos.size == 1) {
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            "Followers" -> {
                Text(
                    text = "Food enthusiasts following your dining journeys",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    followersList.forEach { (name, location, isFollowingBack) ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ZeroCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(ZeroPrimary.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(name.take(1), color = ZeroPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(name, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text(location, color = ZeroTextSecondary, fontSize = 15.sp)
                                    }
                                }
                                
                                Button(
                                    onClick = { onFollowToggle(name) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowingBack) ZeroCardSecondary else ZeroPrimary,
                                        contentColor = if (isFollowingBack) ZeroTextPrimary else Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(28.dp)
                                        .border(
                                            width = 1.dp,
                                            color = if (isFollowingBack) ZeroBorder else Color.Transparent,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                ) {
                                    Text(
                                        text = if (isFollowingBack) "Following" else "Follow Back",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "My addresses" -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saved Delivery Locations", color = ZeroTextSecondary, fontSize = 14.sp)
                    Button(
                        onClick = onAddAddressClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Address", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (addresses.isEmpty()) {
                    EmptyStatePlaceholder(message = "No saved delivery addresses.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        addresses.forEach { addr ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = when (addr.type) {
                                                "Home" -> Icons.Default.Home
                                                "Work" -> Icons.Default.Work
                                                else -> Icons.Default.LocationOn
                                            },
                                            contentDescription = null,
                                            tint = ZeroPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(addr.type, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                if (addr.isDefault) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(ZeroPrimary.copy(alpha = 0.15f))
                                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                                    ) {
                                                        Text("DEFAULT", color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(addr.addressLine, color = ZeroTextSecondary, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    
                                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Address", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Manage Cards" -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Linked Payment Methods", color = ZeroTextSecondary, fontSize = 14.sp)
                    Button(
                        onClick = onAddCardClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Card", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (savedCards.isEmpty()) {
                    EmptyStatePlaceholder(message = "No linked cards yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        savedCards.forEach { card ->
                            val isVisa = card.contains("Visa")
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (isVisa) {
                                                listOf(ZeroPrimary, ZeroPrimary.copy(alpha = 0.8f))
                                            } else {
                                                listOf(Color(0xFF2D3748), Color(0xFF1A202C))
                                            }
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isVisa) "VISA GOLD" else "MASTERCARD ELITE",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        
                                        IconButton(
                                            onClick = { onDeleteCard(card) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Unlink Card", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    
                                    Text(
                                        text = card.substringAfter(" •••• ").padStart(16, '•').chunked(4).joinToString(" "),
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp
                                    )
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("CARD HOLDER", color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                                        Text("EXPIRES", color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Your Bookings" -> {
                Text(
                    text = "Dine-in tables and slot reservations",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (reservations.isEmpty()) {
                    EmptyStatePlaceholder(message = "No active dine-in table bookings.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        reservations.forEach { res ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Event, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(res.restaurantName, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                        
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when (res.status) {
                                                        "BOOKING_CONFIRMED", "TABLE_READY" -> Color(0xFF16A34A).copy(alpha = 0.15f)
                                                        "CANCELLED" -> Color.Red.copy(alpha = 0.15f)
                                                        else -> ZeroPrimary.copy(alpha = 0.15f)
                                                    }
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = res.status.replace("_", " "),
                                                color = when (res.status) {
                                                    "BOOKING_CONFIRMED", "TABLE_READY" -> Color(0xFF16A34A)
                                                    "CANCELLED" -> Color.Red
                                                    else -> ZeroPrimary
                                                },
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Divider(color = ZeroBorder, thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    BookingInfoRow(label = "Reservation ID", value = res.reservationId)
                                    BookingInfoRow(label = "Date & Time", value = "${res.date} at ${res.time}")
                                    BookingInfoRow(label = "Guests & Seating", value = "${res.guestsCount} Guests (${res.seatingPreference})")
                                    if (res.specialOccasion.isNotBlank() && res.specialOccasion != "None") {
                                        BookingInfoRow(label = "Occasion", value = res.specialOccasion)
                                    }
                                    if (res.preOrderSummary.isNotBlank()) {
                                        BookingInfoRow(label = "Pre-order items", value = res.preOrderSummary)
                                        BookingInfoRow(label = "Pre-order total", value = "₹${res.preOrderAmount}")
                                    }
                                    
                                    if (res.status != "CANCELLED" && res.status != "DINING_COMPLETED") {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Button(
                                                onClick = { viewModel.cancelDiningReservation(res.reservationId) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f), contentColor = Color.Red),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp)
                                            ) {
                                                Text("Cancel Table", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            }
                                            
                                            Button(
                                                onClick = { viewModel.updateDiningReservationGuests(res.reservationId, res.guestsCount + 1) },
                                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp)
                                            ) {
                                                Text("+1 Guest", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "Dietary Plans" -> {
                val activeConstraints by viewModel.dietaryConstraints.collectAsState()
                
                Text(
                    text = "Configure your personalized dietary preferences. Menu screens will dynamically highlight warnings or matching badges for items.",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                val options = listOf(
                    Triple("Gluten-Free", "Avoid wheat, barley, and rye. Flag dishes with gluten.", "🌾"),
                    Triple("Vegan", "Strictly plant-based. Flag dishes containing dairy, eggs, or meat.", "🌱"),
                    Triple("Nut-Allergy", "Avoid peanuts, tree nuts, etc. Flag dishes with potential allergens.", "🥜"),
                    Triple("Keto", "High fat, low carb dishes. Highlight keto friendly choices.", "🥑")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    options.forEach { (title, description, icon) ->
                        val isSelected = activeConstraints.contains(title)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) ZeroPrimary.copy(alpha = 0.08f) else ZeroCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val updated = activeConstraints.toMutableSet()
                                    if (isSelected) {
                                        updated.remove(title)
                                    } else {
                                        updated.add(title)
                                    }
                                    viewModel.updateDietaryConstraints(updated)
                                }
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) ZeroPrimary else ZeroBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ZeroPrimary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = icon,
                                        color = if (isSelected) ZeroPrimary else ZeroTextPrimary,
                                        fontSize = 18.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        color = if (isSelected) ZeroPrimary else ZeroTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = description,
                                        color = ZeroTextSecondary,
                                        fontSize = 15.sp
                                    )
                                }

                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        val updated = activeConstraints.toMutableSet()
                                        if (checked) {
                                            updated.add(title)
                                        } else {
                                            updated.remove(title)
                                        }
                                        viewModel.updateDietaryConstraints(updated)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = ZeroPrimary,
                                        checkmarkColor = Color.Black,
                                        uncheckedColor = ZeroTextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
            "Brand Board" -> {
                Text(
                    text = "Discover the professional brand architecture and premium design strategy of ZeroWait.",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Render the generated Brand Identity Presentation Image
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ZeroBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ZeroWait Premium Brand Presentation",
                                color = ZeroTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(ZeroPrimary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Agency Original", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Image(
                            painter = painterResource(id = com.example.R.drawable.img_brand_board_1784051468592),
                            contentDescription = "ZeroWait brand presentation layout",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.5f)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = ZeroBorder)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Brand Concept Breakdown",
                            color = ZeroTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Text(
                            text = "Our corporate visual identity represents a seamless synthesis of precision technology and instant dining experiences, avoiding old-fashioned, generic restaurant tropes (like hats or cutlery).",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        // Element grid
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val items = listOf(
                                Triple("📍 Location Pin", "Restaurant Discovery", "Enables seamless, high-end regional catalog exploration."),
                                Triple("⚡ Lightning Bolt", "Instant Preparation", "Communicates our predictive smart culinary pre-staging speed."),
                                Triple("🕒 Clock (Zero Waiting)", "Time Efficiency", "Embodies our core product promise of zero transit latency."),
                                Triple("🍽 Plate", "Premium Dining Experience", "Represents the elevation of fine, freshly-served gourmet dining."),
                                Triple("➜ Navigation Arrow", "ETA & Route Accuracy", "Supports intelligent GPS location monitoring for flawless delivery timing."),
                                Triple("💨 Speed Lines", "Fast Arrival", "Visually anchors instant logistic and dispatch coordination.")
                            )
                            
                            items.forEach { (title, subtitle, desc) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ZeroCardSecondary, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(title, color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("•", color = ZeroTextSecondary, fontSize = 15.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(subtitle, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(desc, color = ZeroTextSecondary, fontSize = 15.sp, lineHeight = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Color Palette Swatches
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ZeroBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Official Corporate Palette",
                            color = ZeroTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val colors = listOf(
                                Triple("Primary Teal", "#009E99", Color(0xFF009E99)),
                                Triple("Secondary Aqua", "#18D4CF", Color(0xFF18D4CF)),
                                Triple("Dark Navy", "#1F2937", Color(0xFF1F2937)),
                                Triple("Background", "#F8FAFC", Color(0xFFF8FAFC)),
                                Triple("Pure White", "#FFFFFF", Color(0xFFFFFFFF))
                            )
                            
                            colors.forEach { (name, hex, value) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(ZeroCardSecondary, RoundedCornerShape(12.dp))
                                        .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(value)
                                            .border(1.dp, ZeroBorder, RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(name, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(hex, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = ZeroTextSecondary, fontSize = 15.sp)
        Text(value, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EmptyStatePlaceholder(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Inbox, contentDescription = null, tint = ZeroTextSecondary.copy(alpha = 0.3f), modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(message, color = ZeroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun AccountOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(ZeroCardSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ZeroPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = ZeroTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun ProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    badgeText: String? = null,
    badgeColor: Color = Color(0xFFE8F5E9),
    badgeTextColor: Color = Color(0xFF2E7D32),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ZeroPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = ZeroTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeColor)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    color = badgeTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = ZeroTextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
    }
}
