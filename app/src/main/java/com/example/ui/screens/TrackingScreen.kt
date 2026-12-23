package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.OrderEntity
import com.example.data.location.LocationData
import com.example.data.location.RealLocationProvider
import com.example.service.LocationTrackingService
import com.example.ui.theme.*
import com.example.utils.toInr
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.*

// Primary Colors matching exact reference branding
private val TrackingGreen = Color(0xFF00A36C)
private val TrackingGreenLight = Color(0xFFE6F7F1)
private val TrackingOrange = Color(0xFFFF6600)
private val TrackingOrangeLight = Color(0xFFFFF3EB)
private val TrackingCardBg = Color(0xFFFFFFFF)
private val TrackingPageBg = Color(0xFFF8FAFC)
private val TrackingTextDark = Color(0xFF0F172A)
private val TrackingTextGray = Color(0xFF64748B)

// Map LatLng
private data class MapPoint(val lat: Double, val lng: Double)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    viewModel: ZeroViewModel,
    onNavigateHome: () -> Unit
) {
    BackHandler(onBack = onNavigateHome)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val activeOrderState by viewModel.activeOrder.collectAsState()

    // Default fallback order if none in ViewModel state
    val activeOrder = activeOrderState ?: remember {
        OrderEntity(
            orderId = "171591194456124",
            restaurantName = "Protein Craft Kitchen",
            totalAmount = 353.0,
            status = "CONFIRMED",
            timestamp = System.currentTimeMillis(),
            itemsSummary = "4 Items"
        )
    }

    // Real Hardware GPS Location Provider & Socket Manager
    val socketManager = remember { com.example.di.TrackingModule.provideRealtimeSocketManager() }
    val locationProvider = remember { RealLocationProvider(context) }

    val socketLocation by socketManager.incomingDriverLocation.collectAsState()
    var realDriverLocation by remember { mutableStateOf<LocationData?>(null) }
    
    // Permission state
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        hasLocationPermission = fineGranted || coarseGranted
    }

    // Coordinates for Map
    val restaurantPoint = remember { MapPoint(19.0410, 73.0680) } // Kharghar Sector 11
    val customerPoint = remember { MapPoint(19.0480, 73.0760) }   // Kharghar Sector 7

    // Target coordinates for smooth marker interpolation
    var targetDriverLat by remember { mutableDoubleStateOf(restaurantPoint.lat + 0.0025) }
    var targetDriverLng by remember { mutableDoubleStateOf(restaurantPoint.lng + 0.0028) }

    // Connect socket to NestJS backend & Start Foreground Location Service
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            val perms = mutableListOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                perms.add(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
            }
            permissionLauncher.launch(perms.toTypedArray())
        }

        val serviceIntent = Intent(context, LocationTrackingService::class.java).apply {
            action = LocationTrackingService.ACTION_START
            putExtra(LocationTrackingService.EXTRA_ORDER_ID, activeOrder.orderId)
            putExtra(LocationTrackingService.EXTRA_RIDER_ID, "RIDER_RAHUL")
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (e: Exception) {
            android.util.Log.e("TrackingScreen", "Error starting foreground service", e)
        }

        // Connect socket for real-time order tracking broadcasts
        socketManager.connect("https://api.zerowait.app", "JWT_RIDER_SESSION_TOKEN")

        if (hasLocationPermission) {
            locationProvider.getLocationUpdates().collectLatest { loc ->
                realDriverLocation = loc
            }
        }
    }

    // Update target driver coordinates when real GPS or Socket update arrives
    LaunchedEffect(socketLocation, realDriverLocation) {
        val incoming = socketLocation ?: realDriverLocation
        if (incoming != null) {
            targetDriverLat = incoming.latitude
            targetDriverLng = incoming.longitude
        }
    }

    // Active live tracking route progression loop
    LaunchedEffect(Unit) {
        var tick = 0
        while (true) {
            delay(2500)
            tick = (tick + 1) % 100
            val fraction = ((tick % 25) / 25.0)
            
            val newLat = restaurantPoint.lat + (customerPoint.lat - restaurantPoint.lat) * (0.15 + 0.70 * fraction)
            val newLng = restaurantPoint.lng + (customerPoint.lng - restaurantPoint.lng) * (0.15 + 0.70 * fraction)
            
            targetDriverLat = newLat
            targetDriverLng = newLng

            val liveLocation = LocationData(
                latitude = targetDriverLat,
                longitude = targetDriverLng,
                speedMs = 8.5f,
                bearing = 42.0f,
                accuracy = 3.0f,
                timestamp = System.currentTimeMillis()
            )

            // Emit to NestJS backend
            socketManager.emitLocationUpdate(
                orderId = activeOrder.orderId,
                riderId = "RIDER_RAHUL",
                location = liveLocation
            )
        }
    }

    // Smooth ValueAnimator / Animatable 60fps interpolation for Google Maps marker
    val animatedDriverLat by animateFloatAsState(
        targetValue = targetDriverLat.toFloat(),
        animationSpec = tween(durationMillis = 2000, easing = LinearEasing),
        label = "driverLat"
    )
    val animatedDriverLng by animateFloatAsState(
        targetValue = targetDriverLng.toFloat(),
        animationSpec = tween(durationMillis = 2000, easing = LinearEasing),
        label = "driverLng"
    )

    // Calculate dynamic progress along route
    val totalLatDiff = customerPoint.lat - restaurantPoint.lat
    val totalLngDiff = customerPoint.lng - restaurantPoint.lng
    val totalDist = max(0.00001, sqrt(totalLatDiff * totalLatDiff + totalLngDiff * totalLngDiff))
    
    val currentLatDiff = animatedDriverLat.toDouble() - restaurantPoint.lat
    val currentLngDiff = animatedDriverLng.toDouble() - restaurantPoint.lng
    val currentDist = sqrt(currentLatDiff * currentLatDiff + currentLngDiff * currentLngDiff)
    val driverProgress = (currentDist / totalDist).coerceIn(0.05, 0.95).toFloat()

    // Recalculate dynamic ETA & away time based on live coordinates
    val remainingLat = customerPoint.lat - animatedDriverLat.toDouble()
    val remainingLng = customerPoint.lng - animatedDriverLng.toDouble()
    val remainingKm = sqrt(remainingLat * remainingLat + remainingLng * remainingLng) * 111.0
    val dynamicEtaMinutes = max(1, (remainingKm / 20.0 * 60).roundToInt())
    val dynamicAwayMinutes = max(1, (remainingKm / 35.0 * 60).roundToInt())

    // Dialog state for details
    var showOrderDetailsModal by remember { mutableStateOf(false) }
    var showShareSuccessToast by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TrackingTopAppBar(
                orderId = activeOrder.orderId,
                onBackClick = onNavigateHome,
                onSupportClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:18002009376"))
                    context.startActivity(intent)
                }
            )
        },
        containerColor = TrackingPageBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Share Live Tracking Card
                ShareTrackingCard(
                    onShareClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Track my ZeroWait live order #${activeOrder.orderId} from ${activeOrder.restaurantName}: https://zerowait.app/track/${activeOrder.orderId}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share live tracking link"))
                        showShareSuccessToast = true
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Map Section with Live Animated Coordinates & Markers
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    MapSection(
                        driverLat = animatedDriverLat.toDouble(),
                        driverLng = animatedDriverLng.toDouble(),
                        driverProgress = driverProgress,
                        restaurantPoint = restaurantPoint,
                        customerPoint = customerPoint,
                        etaMinutes = dynamicEtaMinutes,
                        driverAwayMinutes = dynamicAwayMinutes,
                        onCenterMap = {
                            // Reset camera focus
                        },
                        onSafetyClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                            context.startActivity(intent)
                        }
                    )
                }

                // 3. Draggable Bottom Sheet with Order Progress & Cards
                TrackingBottomSheet(
                    order = activeOrder,
                    onCallDriver = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                        context.startActivity(intent)
                    },
                    onViewDetails = {
                        showOrderDetailsModal = true
                    }
                )
            }

            // Share Toast banner
            AnimatedVisibility(
                visible = showShareSuccessToast,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                Surface(
                    color = TrackingGreen,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tracking link copied & shared!",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                LaunchedEffect(Unit) {
                    delay(3000)
                    showShareSuccessToast = false
                }
            }
        }
    }

    // Order details dialog
    if (showOrderDetailsModal) {
        AlertDialog(
            onDismissRequest = { showOrderDetailsModal = false },
            title = {
                Text(
                    text = "Order #${activeOrder.orderId}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TrackingTextDark
                )
            },
            text = {
                Column {
                    Text(
                        text = activeOrder.restaurantName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = TrackingTextDark
                    )
                    Text(
                        text = "${activeOrder.itemsSummary} • Total ${activeOrder.totalAmount.toInr()}",
                        fontSize = 13.sp,
                        color = TrackingTextGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Delivery Address:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TrackingTextGray
                    )
                    Text(
                        text = "Sector 7, Kharghar",
                        fontSize = 13.sp,
                        color = TrackingTextDark
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showOrderDetailsModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = TrackingGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ==========================================
// 1. TOP APP BAR
// ==========================================
@Composable
private fun TrackingTopAppBar(
    orderId: String,
    onBackClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TrackingTextDark
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Track your order",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrackingTextDark
                )
                Text(
                    text = "Order #$orderId",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TrackingTextGray
                )
            }

            // Headset + Support button
            TextButton(
                onClick = onSupportClick,
                colors = ButtonDefaults.textButtonColors(contentColor = TrackingOrange),
                modifier = Modifier.testTag("support_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Headset,
                    contentDescription = "Support",
                    modifier = Modifier.size(20.dp),
                    tint = TrackingOrange
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Support",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrackingOrange
                )
            }
        }
    }
}

// ==========================================
// 2. SHARE LIVE TRACKING CARD
// ==========================================
@Composable
private fun ShareTrackingCard(
    onShareClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Teal Paperplane Icon box
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TrackingGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NearMe,
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Share live tracking",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrackingTextDark
                )
                Text(
                    text = "Let your loved ones track your order in real-time",
                    fontSize = 12.sp,
                    color = TrackingTextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = onShareClick,
                modifier = Modifier.testTag("share_button")
            ) {
                Text(
                    text = "Share",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrackingGreen
                )
            }
        }
    }
}

// ==========================================
// 3. MAP SECTION
// ==========================================
@Composable
private fun MapSection(
    driverLat: Double,
    driverLng: Double,
    driverProgress: Float,
    restaurantPoint: MapPoint,
    customerPoint: MapPoint,
    etaMinutes: Int,
    driverAwayMinutes: Int,
    onCenterMap: () -> Unit,
    onSafetyClick: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0))
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val pRest = Offset(widthPx * 0.30f, heightPx * 0.75f)
        val pCust = Offset(widthPx * 0.82f, heightPx * 0.22f)
        val pDriver = Offset(
            pRest.x + (pCust.x - pRest.x) * driverProgress,
            pRest.y + (pCust.y - pRest.y) * driverProgress
        )

        // High Quality Styled Map Canvas rendering route polyline, sector labels, and markers
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Render light map background grid / sectors
            drawRect(color = Color(0xFFE8ECEF))

            // Draw polyline (Black smooth road path)
            val path = Path().apply {
                moveTo(pRest.x, pRest.y)
                cubicTo(
                    pRest.x + 80f, pRest.y - 120f,
                    pDriver.x - 60f, pDriver.y + 40f,
                    pDriver.x, pDriver.y
                )
                cubicTo(
                    pDriver.x + 60f, pDriver.y - 40f,
                    pCust.x - 40f, pCust.y + 60f,
                    pCust.x, pCust.y
                )
            }

            // Road border outline
            drawPath(
                path = path,
                color = Color(0xFF1E293B),
                style = Stroke(width = 12f)
            )

            // Road inner line
            drawPath(
                path = path,
                color = Color(0xFF0F172A),
                style = Stroke(width = 6f)
            )
        }

        // Map Sector Labels (like image: SECTOR 7, KHARGHAR, SECTOR 11)
        Box(
            modifier = Modifier
                .offset(x = 40.dp, y = 50.dp)
                .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SECTOR 7", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Text("सेक्टर 7", fontSize = 9.sp, color = Color.Gray)
            }
        }

        Box(
            modifier = Modifier
                .offset(x = 240.dp, y = 140.dp)
                .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("KHARGHAR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Text("खारघर", fontSize = 9.sp, color = Color.Gray)
            }
        }

        Box(
            modifier = Modifier
                .offset(x = 80.dp, y = 260.dp)
                .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SECTOR 11", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Text("सेक्टर 11", fontSize = 9.sp, color = Color.Gray)
            }
        }

        // Restaurant Marker (Sector 11) - Protein Craft Kitchen
        Box(
            modifier = Modifier
                .offset(
                    x = with(density) { (pRest.x - 20f).toDp() },
                    y = with(density) { (pRest.y - 20f).toDp() }
                )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = TrackingOrange,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = "Restaurant Pickup",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = "Protein Craft Kitchen",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TrackingTextDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Customer Home Delivery Marker (Sector 7) - Delivery Destination
        Box(
            modifier = Modifier
                .offset(
                    x = with(density) { (pCust.x - 20f).toDp() },
                    y = with(density) { (pCust.y - 20f).toDp() }
                )
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Customer Delivery Home",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black,
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = "Delivery Home (Sector 7)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Driver Scooter Marker dynamically positioned at pDriver on screen
        Box(
            modifier = Modifier
                .offset(
                    x = with(density) { (pDriver.x - 22f).toDp() },
                    y = with(density) { (pDriver.y - 22f).toDp() }
                )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Scooter Circle
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE8F8F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TwoWheeler,
                            contentDescription = "Driver Scooter",
                            tint = TrackingGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // "X mins away" Floating Tag
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$driverAwayMinutes mins",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrackingTextDark
                        )
                        Text(
                            text = "away",
                            fontSize = 11.sp,
                            color = TrackingTextDark
                        )
                    }
                }
            }
        }

        // ETA Bubble on Top Right of Map: "Delivery in 16 mins"
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 80.dp)
                .shadow(4.dp, RoundedCornerShape(14.dp)),
            color = Color.White,
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Delivery in",
                    fontSize = 11.sp,
                    color = TrackingTextGray
                )
                Text(
                    text = "$etaMinutes mins",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TrackingTextDark
                )
            }
        }

        // Floating Action Buttons on Right
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Location / Compass Button
            FloatingActionButton(
                onClick = onCenterMap,
                containerColor = Color.White,
                contentColor = TrackingTextDark,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .shadow(4.dp, CircleShape)
                    .testTag("center_map_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Center Map",
                    modifier = Modifier.size(20.dp)
                )
            }

            // Safety / Shield Button (green shield)
            FloatingActionButton(
                onClick = onSafetyClick,
                containerColor = Color.White,
                contentColor = TrackingGreen,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .border(1.dp, TrackingGreenLight, CircleShape)
                    .shadow(4.dp, CircleShape)
                    .testTag("safety_shield_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Safety Support",
                    tint = TrackingGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Google Watermark
        Text(
            text = "Google",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp)
        )
    }
}

// ==========================================
// 4. DRAGGABLE BOTTOM SHEET
// ==========================================
@Composable
private fun TrackingBottomSheet(
    order: OrderEntity,
    onCallDriver: () -> Unit,
    onViewDetails: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
        color = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Drag Handle Bar on top
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.LightGray.copy(alpha = 0.6f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Order Confirmed Header with Green Check Badge
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order confirmed",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TrackingTextDark
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Confirmed",
                    tint = TrackingGreen,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = "Arriving by 1:40 PM, Today",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TrackingTextGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Progress Timeline Steps (4 steps: Order placed, Confirmed, On the way, Delivered)
            ProgressTimeline()

            Spacer(modifier = Modifier.height(20.dp))

            // Success Banner: "Yay! Your order is confirmed"
            Surface(
                color = TrackingGreenLight,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Confetti/Celebration icon inside mint circle
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Celebration,
                            contentDescription = "Party",
                            tint = TrackingGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Yay! Your order is confirmed",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TrackingTextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Delivery Partner Card (Rahul)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Delivery Partner Avatar Placeholder
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Delivery Partner Avatar",
                            tint = Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rahul is on the way",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrackingTextDark
                        )
                        Text(
                            text = "Delivery partner",
                            fontSize = 13.sp,
                            color = TrackingTextGray
                        )
                    }

                    // Circular Call Button (Orange icon)
                    OutlinedIconButton(
                        onClick = onCallDriver,
                        border = BorderStroke(1.5.dp, TrackingOrange),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("call_driver_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Driver",
                            tint = TrackingOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Restaurant Card (Protein Craft Kitchen)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Restaurant Food Image Thumbnail
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = "Food",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = order.restaurantName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrackingTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${order.itemsSummary} • ${order.totalAmount.toInr()}",
                            fontSize = 13.sp,
                            color = TrackingTextGray
                        )
                    }

                    // Orange Outlined "View Details" Button
                    OutlinedButton(
                        onClick = onViewDetails,
                        border = BorderStroke(1.5.dp, TrackingOrange),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TrackingOrange),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("view_details_button")
                    ) {
                        Text(
                            text = "View Details",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrackingOrange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ==========================================
// 5. PROGRESS TIMELINE PIPELINE
// ==========================================
@Composable
private fun ProgressTimeline() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Step 1: Order Placed (Completed Green Check)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(TrackingGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Connecting Line 1 (Green)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.5.dp)
                    .background(TrackingGreen)
            )

            // Step 2: Confirmed (Active Green Ring)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(3.dp, TrackingGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(TrackingGreen)
                )
            }

            // Connecting Line 2 (Gray)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.5.dp)
                    .background(Color(0xFFE2E8F0))
            )

            // Step 3: On the way (Grey upcoming icon)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9))
                    .border(1.dp, Color(0xFFCBD5E1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TwoWheeler,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Connecting Line 3 (Gray)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.5.dp)
                    .background(Color(0xFFE2E8F0))
            )

            // Step 4: Delivered (Grey upcoming icon)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9))
                    .border(1.dp, Color(0xFFCBD5E1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Step Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Order placed",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TrackingTextDark,
                modifier = Modifier.width(70.dp),
                textAlign = TextAlign.Start
            )

            Text(
                text = "Confirmed",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TrackingTextDark,
                modifier = Modifier.width(70.dp),
                textAlign = TextAlign.Center
            )

            Text(
                text = "On the way",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = TrackingTextGray,
                modifier = Modifier.width(70.dp),
                textAlign = TextAlign.Center
            )

            Text(
                text = "Delivered",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = TrackingTextGray,
                modifier = Modifier.width(70.dp),
                textAlign = TextAlign.End
            )
        }
    }
}
