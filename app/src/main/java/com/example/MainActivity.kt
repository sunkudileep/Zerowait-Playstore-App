package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import com.example.ui.motion.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import com.example.utils.DeepLinkManager
import com.example.utils.NotificationHelper

class MainActivity : ComponentActivity() {

    private val pendingDeepLink = mutableStateOf<android.net.Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Notification Channels on startup
        com.example.utils.NotificationHelper.createNotificationChannels(this)

        pendingDeepLink.value = intent?.data

        enableEdgeToEdge()
        setContent {
            val viewModel: ZeroViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()

            ZeroWaitTheme(themeMode = themeMode) {
                val navController = rememberNavController()
                val userState by viewModel.currentUser.collectAsState()

                // Decide start destination based on onboarding/auth state
                val startDestination = when {
                    userState == null -> "splash"
                    else -> "home"
                }

                // Deep Link Auto Routing Effect
                val deepLinkUri by pendingDeepLink
                LaunchedEffect(deepLinkUri) {
                    deepLinkUri?.let { uri ->
                        val destination = com.example.utils.DeepLinkManager.parseUri(uri)
                        if (destination != null) {
                            val route = com.example.utils.DeepLinkManager.destinationToRoute(destination)
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                            pendingDeepLink.value = null
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ZeroBackground
                ) {
                    MainAppLayout(
                        navController = navController,
                        viewModel = viewModel,
                        startDestination = startDestination
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLink.value = intent.data
    }
}

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

@Composable
fun MainAppLayout(
    navController: NavHostController,
    viewModel: ZeroViewModel,
    startDestination: String
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val userState by viewModel.currentUser.collectAsState()

    LaunchedEffect(userState) {
        if (userState == null && currentRoute != null) {
            val isPublicRoute = currentRoute == "splash" || currentRoute == "onboarding" || currentRoute == "auth" || currentRoute.startsWith("otp")
            if (!isPublicRoute) {
                navController.navigate("auth") {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
            }
        }
    }

    val activeSection by viewModel.activeSection.collectAsState()
    val pureVegOnly by viewModel.pureVegOnly.collectAsState()

    val isOffline by viewModel.isOffline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val networkType by viewModel.networkType.collectAsState()

    // Define routes that should show the persistent custom Bottom Navigation bar
    val mainBottomRoutes = listOf("home", "search", "orders", "offers", "profile", "healthy_home")
    val showBottomBar = currentRoute in mainBottomRoutes

    val permissionsOnboardingCompleted by viewModel.permissionsOnboardingCompleted.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val selectedTabId = when {
                    currentRoute == "home" && activeSection == "dining" -> "dining"
                    currentRoute == "home" && activeSection == "scan" -> "scan"
                    currentRoute == "healthy_home" -> "healthy"
                    currentRoute == "profile" -> "profile"
                    else -> "home"
                }

                val bottomNavItems = remember {
                    listOf(
                        AnimatedBottomNavItem("home", "Home", Icons.Default.Home),
                        AnimatedBottomNavItem("dining", "Dining", Icons.Default.Restaurant),
                        AnimatedBottomNavItem("scan", "Scan", Icons.Default.QrCodeScanner),
                        AnimatedBottomNavItem("healthy", "Healthy", Icons.Default.Spa),
                        AnimatedBottomNavItem("profile", "Profile", Icons.Default.Person)
                    )
                }

                AnimatedBottomNavBar(
                    items = bottomNavItems,
                    selectedId = selectedTabId,
                    onItemSelected = { item ->
                        when (item.id) {
                            "home" -> {
                                viewModel.setActiveSection("delivery")
                                if (currentRoute != "home") {
                                    navController.navigate("home") { popUpTo("home") { inclusive = false } }
                                }
                            }
                            "dining" -> {
                                viewModel.setActiveSection("dining")
                                if (currentRoute != "home") {
                                    navController.navigate("home") { popUpTo("home") { inclusive = false } }
                                }
                            }
                            "scan" -> {
                                viewModel.setActiveSection("scan")
                                if (currentRoute != "home") {
                                    navController.navigate("home") { popUpTo("home") { inclusive = false } }
                                }
                            }
                            "healthy" -> {
                                if (currentRoute != "healthy_home") {
                                    navController.navigate("healthy_home") {
                                        popUpTo("home") { saveState = false }
                                        launchSingleTop = true
                                    }
                                }
                            }
                            "profile" -> {
                                if (currentRoute != "profile") {
                                    navController.navigate("profile") { popUpTo("home") }
                                }
                            }
                        }
                    }
                )
            }
        },
        containerColor = ZeroBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            com.example.ui.components.NetworkStatusBanner(
                isOffline = isOffline,
                isSyncing = isSyncing,
                networkType = networkType,
                onRetry = { viewModel.syncRestaurantsAndMenusFromNetwork() }
            )

            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { MotionTransitions.EnterFromRight },
                exitTransition = { MotionTransitions.ExitToLeft },
                popEnterTransition = { MotionTransitions.PopEnterFromLeft },
                popExitTransition = { MotionTransitions.PopExitToRight },
                modifier = Modifier.weight(1f)
            ) {
            // 1. Splash Screen
            composable("splash") {
                SplashScreen(
                    onSplashComplete = {
                        navController.navigate("onboarding") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            // 2. Onboarding Slide Screen
            composable("onboarding") {
                OnboardingScreen(
                    onFinish = {
                        navController.navigate("auth") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }

            // 3. Multi-Channel Authentication Screen
            composable("auth") {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = {
                        navController.navigate("home") {
                            popUpTo("auth") { inclusive = true }
                        }
                    },
                    onNavigateToOtp = { email, phone, name, type ->
                        val emailArg = email ?: ""
                        val phoneArg = phone ?: ""
                        val nameArg = name ?: ""
                        navController.navigate("otp?email=$emailArg&phone=$phoneArg&name=$nameArg&type=$type")
                    }
                )
            }

            // 3b. Real-time OTP Verification Screen
            composable("otp?email={email}&phone={phone}&name={name}&type={type}") { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email")?.ifBlank { null }
                val phone = backStackEntry.arguments?.getString("phone")?.ifBlank { null }
                val name = backStackEntry.arguments?.getString("name")?.ifBlank { null }
                val type = backStackEntry.arguments?.getString("type") ?: "signup"
                OtpScreen(
                    viewModel = viewModel,
                    email = email,
                    phone = phone,
                    fullName = name,
                    otpType = type,
                    onVerifySuccess = {
                        navController.navigate("home") {
                            popUpTo("auth") { inclusive = true }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            // 4. Primary Home Explorer Screen
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToRestaurant = { id ->
                        navController.navigate("restaurant/$id")
                    },
                    onNavigateToNotifications = {
                        navController.navigate("notifications")
                    },
                    onNavigateToSearch = {
                        navController.navigate("search")
                    },
                    onNavigateToProfile = {
                        navController.navigate("profile")
                    },
                    onNavigateToWallet = {
                        navController.navigate("wallet")
                    },
                    onNavigateToOffers = {
                        navController.navigate("offers")
                    }
                )
            }

            // 5. Restaurant Details & Food Customizer
            composable("restaurant/{id}") { backStackEntry ->
                val restaurantId = backStackEntry.arguments?.getString("id") ?: ""
                RestaurantDetailScreen(
                    viewModel = viewModel,
                    restaurantId = restaurantId,
                    onBack = { navController.popBackStack() },
                    onNavigateToCart = { navController.navigate("cart") }
                )
            }

            // 6. Dynamic Cart Screen
            composable("cart") {
                CartScreen(
                    viewModel = viewModel,
                    onNavigateToCheckout = { navController.navigate("checkout") },
                    onBack = { navController.popBackStack() }
                )
            }

            // 7. Secure Checkout Options Screen
            composable("checkout") {
                CheckoutScreen(
                    viewModel = viewModel,
                    onNavigateToTracking = {
                        navController.navigate("tracking") {
                            popUpTo("home") { saveState = false }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 8. Live Radar Tracking Map Simulator
            composable("tracking") {
                TrackingScreen(
                    viewModel = viewModel,
                    onNavigateHome = {
                        try {
                            val popped = navController.popBackStack("home", false)
                            if (!popped) {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        } catch (e: Exception) {
                            navController.navigate("home") {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            // 9. Orders History Dashboard
            composable("orders") {
                OrdersScreen(
                    viewModel = viewModel,
                    onNavigateToTracking = { navController.navigate("tracking") }
                )
            }

            // 9b. Healthy Mode Independent Ecosystem
            composable("healthy_home") {
                HealthyHomeScreen(
                    viewModel = viewModel,
                    onNavigateToRestaurant = { id ->
                        navController.navigate("restaurant/$id")
                    },
                    onBack = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                )
            }

            // 10. Exclusive Offers & Discounts Panel
            composable("offers") {
                OffersScreen(viewModel = viewModel)
            }

            // 11. Search Culinary Grid Panel
            composable("search") {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateToRestaurant = { id ->
                        navController.navigate("restaurant/$id")
                    }
                )
            }

            // 12. Wishlist Favorites Screen
            composable("wishlist") {
                WishlistScreen(
                    viewModel = viewModel,
                    onNavigateToRestaurant = { id ->
                        navController.navigate("restaurant/$id")
                    }
                )
            }

            // 13. System Alerts & Notifications Updates
            composable("notifications") {
                NotificationsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 14. Wallet Balance & Transaction Ledger Screen
            composable("wallet") {
                WalletScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 15. Profile Management Dashboard
            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToWallet = { navController.navigate("wallet") },
                    onNavigateToAddresses = { navController.navigate("address") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToHelp = { navController.navigate("help") },
                    onNavigateToRestaurant = { id -> navController.navigate("restaurant/$id") },
                    onLogout = {
                        navController.navigate("auth") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

            // 16. App Permissions & Settings Configuration
            composable("settings") {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 17. Help Desk FAQs & Live Ticket Panel
            composable("help") {
                HelpCenterScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // 18. Address Management Screen
            composable("address") {
                AddressScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

    if (userState != null && !permissionsOnboardingCompleted) {
        PermissionsOnboardingOverlay(
            viewModel = viewModel,
            onDismiss = { viewModel.completePermissionsOnboarding() }
        )
    }
}
}

@Composable
fun PermissionsOnboardingOverlay(
    viewModel: ZeroViewModel,
    onDismiss: () -> Unit
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Retrieve result
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        // Save states in ViewModel if desired, then dismiss
        if (locationGranted) {
            viewModel.setLocationPermissionStatus("Granted")
        } else {
            viewModel.setLocationPermissionStatus("Denied")
        }
        
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable(enabled = false) {} // block clicks to background
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ZeroBorder, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Shield / Verification Header Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ZeroPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Permissions Required",
                        tint = ZeroPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Heading & Subheading
                Text(
                    text = "Welcome to ZeroWait!",
                    color = ZeroTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Text(
                    text = "To deliver lightning fast gourmet experiences, we require three core permissions. This only needs to be configured once.",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 16.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Permission Item 1: Notifications
                PermissionItem(
                    icon = Icons.Default.NotificationsActive,
                    title = "Instant Push Alerts",
                    description = "Real-time updates when your food is prepped, cooked, and dispatched to you."
                )

                // Permission Item 2: Location
                PermissionItem(
                    icon = Icons.Default.MyLocation,
                    title = "Precision GPS Location",
                    description = "Locate premium venues nearby and receive orders with speed."
                )

                // Permission Item 3: Camera
                PermissionItem(
                    icon = Icons.Default.PhotoCamera,
                    title = "Dynamic Camera Scanner",
                    description = "Scan restaurant-specific QR codes at tables to summon waiters and order instantly."
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            val permissionList = mutableListOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.CAMERA
                            )
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                permissionList.add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            permissionLauncher.launch(permissionList.toTypedArray())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Grant All Permissions", fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ZeroTextPrimary),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ZeroBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("Not Now (Configure Later)", fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ZeroCardSecondary, RoundedCornerShape(12.dp))
            .border(1.dp, ZeroBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ZeroPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ZeroPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = ZeroTextPrimary,
                fontSize = 15.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = description,
                color = ZeroTextSecondary,
                fontSize = 15.sp,
                lineHeight = 14.sp
            )
        }
    }
}
