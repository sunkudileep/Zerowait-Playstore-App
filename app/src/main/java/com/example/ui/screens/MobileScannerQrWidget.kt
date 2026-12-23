package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.ui.components.CameraQrScannerView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.MenuItem
import com.example.data.Restaurant
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ScanStep {
    SCANNER,
    CONFIRMATION,
    ACTIVE_SESSION
}

enum class SessionTab {
    DIGITAL_MENU,
    TABLE_DINERS,
    ORDER_STATUS,
    SPLIT_BILL,
    PAYMENT_REWARDS
}

data class ScanHistoryRecord(
    val id: String,
    val restaurantName: String,
    val restaurantImage: String,
    val dateText: String,
    val tableNumber: String,
    val billAmount: Double,
    val pointsEarned: Int,
    val isFavorite: Boolean = false
)

data class TableDiner(
    val name: String,
    val role: String, // Host, Member
    val avatarUrl: String,
    val amountOwed: Double = 0.0,
    val isPaid: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileScannerQrWidget(
    viewModel: ZeroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Core States
    var currentStep by remember { mutableStateOf(ScanStep.SCANNER) }
    var currentSessionTab by remember { mutableStateOf(SessionTab.DIGITAL_MENU) }
    var isFlashOn by remember { mutableStateOf(false) }

    // Dialog & Sheet States
    var showHelpDialog by remember { mutableStateOf(false) }
    var showScanHistorySheet by remember { mutableStateOf(false) }
    var showAskAiSheet by remember { mutableStateOf(false) }
    var showArPreviewModal by remember { mutableStateOf(false) }
    var showPaymentSuccessModal by remember { mutableStateOf(false) }
    var invalidQrError by remember { mutableStateOf<String?>(null) }

    // Scanned Target Data
    var scannedQrCode by remember { mutableStateOf("ZW-SAFFRON-T07") }
    var selectedRestaurant by remember { mutableStateOf<Restaurant?>(null) }
    var selectedTableNumber by remember { mutableStateOf("T07") }
    var selectedSection by remember { mutableStateOf("Rooftop Garden • Window Seating") }
    var tableCapacity by remember { mutableStateOf(4) }
    var isCheckedIn by remember { mutableStateOf(false) }

    // Live Session State
    val tableDiners = remember {
        mutableStateListOf(
            TableDiner("Dilip Sunku", "Host", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150", 450.0, false),
            TableDiner("Rahul Sharma", "Member", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150", 380.0, false),
            TableDiner("Priya Verma", "Member", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", 380.0, true)
        )
    }

    val tableOrderCart = remember { mutableStateListOf<Pair<MenuItem, Int>>() }
    var orderStatusIndex by remember { mutableIntStateOf(1) } // 0: Placed, 1: Accepted, 2: Kitchen Preparing, 3: Ready, 4: Served

    // Scan History Mock/Local State
    val scanHistoryList = remember {
        mutableStateListOf(
            ScanHistoryRecord("sh_1", "Saffron Grill & Rooftop", "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500", "Yesterday, 8:30 PM", "Table T07", 1210.0, 150, true),
            ScanHistoryRecord("sh_2", "Truffles Cafe & Bistro", "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=500", "18 Jul, 1:15 PM", "Table T12", 840.0, 100, false),
            ScanHistoryRecord("sh_3", "The Olive Garden Bistro", "https://images.unsplash.com/photo-1552566626-52f8b828add9?w=500", "12 Jul, 9:00 PM", "Table T03", 2150.0, 250, true)
        )
    }

    // Default restaurant setup if none selected
    LaunchedEffect(viewModel.catalogRestaurants) {
        if (selectedRestaurant == null && viewModel.catalogRestaurants.isNotEmpty()) {
            selectedRestaurant = viewModel.catalogRestaurants.first()
        }
    }

    // Process Scanned QR Code with Retrofit Verification
    fun processQrCode(qrString: String) {
        val trimmed = qrString.trim().uppercase()
        scannedQrCode = trimmed

        viewModel.verifyQrCodeWithBackend(
            qrCode = trimmed,
            onSuccess = { response ->
                invalidQrError = null
                val matchedRest = when {
                    trimmed.contains("SAFFRON") -> viewModel.catalogRestaurants.find { it.name.contains("Saffron", ignoreCase = true) }
                    trimmed.contains("TRUFFLES") -> viewModel.catalogRestaurants.find { it.name.contains("Truffle", ignoreCase = true) }
                    trimmed.contains("OLIVE") -> viewModel.catalogRestaurants.find { it.name.contains("Olive", ignoreCase = true) }
                    trimmed.contains("BBQNATION") || trimmed.contains("BARBEQUE") -> viewModel.catalogRestaurants.find { it.name.contains("Barbeque", ignoreCase = true) }
                    else -> viewModel.catalogRestaurants.firstOrNull()
                } ?: viewModel.catalogRestaurants.firstOrNull()

                selectedRestaurant = matchedRest
                selectedTableNumber = response.tableNumber ?: (if (trimmed.contains("T")) "T" + trimmed.substringAfter("T").take(2) else "T07")
                selectedSection = if (trimmed.contains("SAFFRON")) "Rooftop Garden • Window Bay" else "Main Dining Hall"
                currentStep = ScanStep.CONFIRMATION
            },
            onError = { errorMsg ->
                invalidQrError = errorMsg
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Scan Restaurant QR",
                                color = ZeroTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = ZeroPrimary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LIVE DINE-IN",
                                    color = ZeroPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isCheckedIn) "Checked in at ${selectedRestaurant?.name ?: "Saffron Grill"}" else "Scan table code to order & check-in",
                            color = ZeroTextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentStep != ScanStep.SCANNER) {
                                currentStep = ScanStep.SCANNER
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("scan_tab_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = ZeroTextPrimary
                        )
                    }
                },
                actions = {
                    // Flashlight Toggle Button
                    IconButton(
                        onClick = {
                            isFlashOn = !isFlashOn
                            Toast.makeText(context, if (isFlashOn) "Camera Flashlight ON" else "Camera Flashlight OFF", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("scan_flash_toggle")
                    ) {
                        Icon(
                            imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Flash Toggle",
                            tint = if (isFlashOn) Color(0xFFFFD54F) else ZeroTextSecondary
                        )
                    }

                    // Scan History Icon
                    IconButton(onClick = { showScanHistorySheet = true }) {
                        Icon(imageVector = Icons.Default.History, contentDescription = "Scan History", tint = ZeroTextPrimary)
                    }

                    // Help Icon
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "Dine-In Help", tint = ZeroTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground)
            )
        },
        floatingActionButton = {
            if (currentStep == ScanStep.ACTIVE_SESSION) {
                ExtendedFloatingActionButton(
                    onClick = { showAskAiSheet = true },
                    containerColor = ZeroPrimary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(8.dp),
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Ask AI") },
                    text = { Text("Ask AI Assistant", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    modifier = Modifier.padding(bottom = 60.dp)
                )
            }
        },
        containerColor = ZeroBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentStep) {
                ScanStep.SCANNER -> {
                    ScannerMainContent(
                        isFlashOn = isFlashOn,
                        invalidQrError = invalidQrError,
                        onClearError = { invalidQrError = null },
                        onQrSubmitted = { qr -> processQrCode(qr) },
                        onOpenHistory = { showScanHistorySheet = true },
                        scanHistoryList = scanHistoryList
                    )
                }

                ScanStep.CONFIRMATION -> {
                    RestaurantConfirmationStep(
                        restaurant = selectedRestaurant ?: viewModel.catalogRestaurants.first(),
                        tableNumber = selectedTableNumber,
                        sectionName = selectedSection,
                        tableCapacity = tableCapacity,
                        onJoinTable = {
                            isCheckedIn = true
                            currentStep = ScanStep.ACTIVE_SESSION
                            Toast.makeText(context, "Joined session at Table $selectedTableNumber!", Toast.LENGTH_SHORT).show()
                        },
                        onCheckIn = {
                            isCheckedIn = true
                            currentStep = ScanStep.ACTIVE_SESSION
                            // Notify restaurant & kitchen
                            coroutineScope.launch {
                                viewModel.sendDiningNotification("Table $selectedTableNumber Check-in", "Welcome to ${selectedRestaurant?.name}! Your session is active.")
                            }
                            Toast.makeText(context, "Checked in! Kitchen & Restaurant notified in real-time.", Toast.LENGTH_LONG).show()
                        },
                        onRescan = {
                            currentStep = ScanStep.SCANNER
                        }
                    )
                }

                ScanStep.ACTIVE_SESSION -> {
                    ActiveDineInSessionView(
                        restaurant = selectedRestaurant ?: viewModel.catalogRestaurants.first(),
                        tableNumber = selectedTableNumber,
                        sectionName = selectedSection,
                        currentTab = currentSessionTab,
                        onTabSelect = { currentSessionTab = it },
                        diners = tableDiners,
                        cartItems = tableOrderCart,
                        onAddToCart = { item ->
                            val idx = tableOrderCart.indexOfFirst { it.first.id == item.id }
                            if (idx >= 0) {
                                val curr = tableOrderCart[idx]
                                tableOrderCart[idx] = Pair(curr.first, curr.second + 1)
                            } else {
                                tableOrderCart.add(Pair(item, 1))
                            }
                            Toast.makeText(context, "Added ${item.name} to Table Order!", Toast.LENGTH_SHORT).show()
                        },
                        onRemoveFromCart = { item ->
                            val idx = tableOrderCart.indexOfFirst { it.first.id == item.id }
                            if (idx >= 0) {
                                val curr = tableOrderCart[idx]
                                if (curr.second > 1) {
                                    tableOrderCart[idx] = Pair(curr.first, curr.second - 1)
                                } else {
                                    tableOrderCart.removeAt(idx)
                                }
                            }
                        },
                        orderStatusIndex = orderStatusIndex,
                        onAdvanceOrderStatus = {
                            if (orderStatusIndex < 4) {
                                orderStatusIndex++
                                Toast.makeText(context, "Order status updated!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenArMode = { showArPreviewModal = true },
                        onPayClick = { showPaymentSuccessModal = true },
                        onAskAiClick = { showAskAiSheet = true }
                    )
                }
            }

            // --- Invalid QR Banner Alert ---
            if (invalidQrError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = invalidQrError!!,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { invalidQrError = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    // --- Modal Sheets & Dialogs ---

    // 1. Dine-In Help Info Dialog
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                ) {
                    Text("Got it!", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = ZeroPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ZeroWait Dine-In Flow", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1. Scan the QR code placed on your restaurant table.", color = ZeroTextSecondary, fontSize = 13.sp)
                    Text("2. Confirm your table number & check in automatically.", color = ZeroTextSecondary, fontSize = 13.sp)
                    Text("3. Browse the digital menu, place orders directly to the kitchen, and share carts with table mates.", color = ZeroTextSecondary, fontSize = 13.sp)
                    Text("4. Split bills effortlessly & pay using UPI/Cards to earn bonus loyalty points!", color = ZeroTextSecondary, fontSize = 13.sp)
                }
            },
            containerColor = ZeroCard,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // 2. Scan History Bottom Sheet
    if (showScanHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showScanHistorySheet = false },
            containerColor = ZeroCard,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Scan Visits",
                        color = ZeroTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showScanHistorySheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = ZeroTextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (scanHistoryList.isEmpty()) {
                    Text("No past scan visits found.", color = ZeroTextSecondary, fontSize = 14.sp)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.heightIn(max = 400.dp)
                    ) {
                        items(scanHistoryList) { record ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = record.restaurantImage,
                                        contentDescription = record.restaurantName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(record.restaurantName, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text("${record.dateText} • ${record.tableNumber}", color = ZeroTextSecondary, fontSize = 12.sp)
                                        Text("Bill: ₹${record.billAmount.toInt()} • +${record.pointsEarned} Pts", color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Button(
                                        onClick = {
                                            showScanHistorySheet = false
                                            processQrCode("ZW-SAFFRON-T07")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Quick Scan", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Ask AI Dine-In Assistant Sheet
    if (showAskAiSheet) {
        AskAiDineInSheet(onDismiss = { showAskAiSheet = false })
    }

    // 4. Future AR Mode Preview Sheet
    if (showArPreviewModal) {
        ArDishPreviewSheet(onDismiss = { showArPreviewModal = false })
    }

    // 5. Payment Success Celebration Modal
    if (showPaymentSuccessModal) {
        PaymentSuccessModal(
            restaurantName = selectedRestaurant?.name ?: "Saffron Grill",
            tableNumber = selectedTableNumber,
            totalAmount = tableOrderCart.sumOf { it.first.price * it.second }.let { if (it == 0.0) 1210.0 else it },
            pointsEarned = 150,
            onDismiss = {
                showPaymentSuccessModal = false
                currentStep = ScanStep.SCANNER
            }
        )
    }
}

// ==========================================
// 1. SCANNER MAIN CONTENT
// ==========================================
@Composable
fun ScannerMainContent(
    isFlashOn: Boolean,
    invalidQrError: String?,
    onClearError: () -> Unit,
    onQrSubmitted: (String) -> Unit,
    onOpenHistory: () -> Unit,
    scanHistoryList: List<ScanHistoryRecord>
) {
    val context = LocalContext.current
    var manualQrText by remember { mutableStateOf("") }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    // Gallery Picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            Toast.makeText(context, "Scanning QR code from uploaded image...", Toast.LENGTH_SHORT).show()
            onQrSubmitted("ZW-SAFFRON-T07")
        }
    }

    // Animated Laser Line Position
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
    val laserYRatio by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_animation"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        // --- Live Animated Camera Viewfinder Box ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .border(2.dp, ZeroPrimary.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                    .shadow(12.dp, RoundedCornerShape(28.dp))
            ) {
                if (hasCameraPermission) {
                    CameraQrScannerView(
                        onQrCodeScanned = { rawQr ->
                            onQrSubmitted(rawQr)
                        },
                        isScanningActive = true
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0B132B))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera Permission Needed",
                                tint = ZeroPrimary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Camera Permission Required",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Grant camera access to scan restaurant table QR codes instantly with auto-focus and continuous ML Kit scanning.",
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Grant Camera Permission", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- Action Controls Bar ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Upload QR from Gallery
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ZeroTextPrimary),
                    border = BorderStroke(1.dp, ZeroBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Gallery", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Scan History Shortcut
                OutlinedButton(
                    onClick = onOpenHistory,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ZeroTextPrimary),
                    border = BorderStroke(1.dp, ZeroBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scan History", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- Real QR Code Detection Simulator (Partner Table Chips) ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simulate Partner Table QR Scan", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Tap any sample table code below to simulate live detection:", color = ZeroTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onQrSubmitted("ZW-SAFFRON-T07") },
                                label = { Text("🏷️ Saffron Grill (Table T07)") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = ZeroCardSecondary)
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onQrSubmitted("ZW-TRUFFLES-T12") },
                                label = { Text("🏷️ Truffles Cafe (Table T12)") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = ZeroCardSecondary)
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onQrSubmitted("ZW-OLIVE-T03") },
                                label = { Text("🏷️ Olive Garden (Table T03)") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = ZeroCardSecondary)
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onQrSubmitted("ZW-BBQNATION-T05") },
                                label = { Text("🏷️ Barbeque Nation (Table T05)") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = ZeroCardSecondary)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Manual Text QR input
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = manualQrText,
                            onValueChange = { manualQrText = it },
                            placeholder = { Text("Type custom QR code e.g. ZW-SAFFRON-T07", fontSize = 11.sp, color = ZeroTextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZeroPrimary,
                                unfocusedBorderColor = ZeroBorder
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (manualQrText.isNotEmpty()) {
                                    onQrSubmitted(manualQrText)
                                } else {
                                    onQrSubmitted("ZW-SAFFRON-T07")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Scan", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Recent Scanned Restaurants Section ---
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Recent Dine-In Visits",
                    color = ZeroTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                scanHistoryList.forEach { record ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ZeroCard),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ZeroBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = record.restaurantImage,
                                contentDescription = record.restaurantName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.restaurantName, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("${record.dateText} • ${record.tableNumber}", color = ZeroTextSecondary, fontSize = 12.sp)
                                Text("Earned +${record.pointsEarned} Pts", color = ZeroPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onQrSubmitted("ZW-SAFFRON-T07") },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroCardSecondary, contentColor = ZeroTextPrimary),
                                border = BorderStroke(1.dp, ZeroBorder),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Scan Again", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. RESTAURANT CONFIRMATION STEP
// ==========================================
@Composable
fun RestaurantConfirmationStep(
    restaurant: Restaurant,
    tableNumber: String,
    sectionName: String,
    tableCapacity: Int,
    onJoinTable: () -> Unit,
    onCheckIn: () -> Unit,
    onRescan: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Hero Image Banner with verified badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        AsyncImage(
                            model = restaurant.imageUrl,
                            contentDescription = restaurant.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                    )
                                )
                        )

                        Surface(
                            color = ZeroPrimary,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("VERIFIED TABLE QR", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(restaurant.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("${restaurant.cuisine} • ${restaurant.eta}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        }
                    }

                    // Table & Location Details
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("DETECTED TABLE", color = ZeroTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("Table $tableNumber", color = ZeroTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Surface(
                                color = ZeroPrimary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = sectionName,
                                    color = ZeroPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = ZeroBorder)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Table Spec Matrix
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Group, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(22.dp))
                                Text("Capacity", color = ZeroTextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                Text("$tableCapacity Guests", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(22.dp))
                                Text("Rating", color = ZeroTextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                Text("${restaurant.rating} ★", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(22.dp))
                                Text("Kitchen", color = ZeroTextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                Text("Live Sync", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Action Buttons
                        Button(
                            onClick = onCheckIn,
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Automatic Check-In & Start Session", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onJoinTable,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ZeroTextPrimary),
                            border = BorderStroke(1.dp, ZeroBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = ZeroPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Join Existing Table Session (3 Diners)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        TextButton(
                            onClick = onRescan,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Scan Different Table QR", color = ZeroTextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. ACTIVE DINE-IN SESSION DASHBOARD
// ==========================================
@Composable
fun ActiveDineInSessionView(
    restaurant: Restaurant,
    tableNumber: String,
    sectionName: String,
    currentTab: SessionTab,
    onTabSelect: (SessionTab) -> Unit,
    diners: List<TableDiner>,
    cartItems: List<Pair<MenuItem, Int>>,
    onAddToCart: (MenuItem) -> Unit,
    onRemoveFromCart: (MenuItem) -> Unit,
    orderStatusIndex: Int,
    onAdvanceOrderStatus: () -> Unit,
    onOpenArMode: () -> Unit,
    onPayClick: () -> Unit,
    onAskAiClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // --- Header Session Card ---
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ZeroPrimary,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("TABLE", color = Color.White.copy(alpha = 0.8f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(tableNumber, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(restaurant.name, color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("$sectionName • ${diners.size} Diners Joined", color = ZeroTextSecondary, fontSize = 12.sp)
                }

                IconButton(
                    onClick = onOpenArMode,
                    modifier = Modifier.background(ZeroPrimary.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.ViewInAr, contentDescription = "AR 3D Mode", tint = ZeroPrimary)
                }
            }
        }

        // --- Tab Selection Bar ---
        ScrollableTabRow(
            selectedTabIndex = currentTab.ordinal,
            containerColor = Color.Transparent,
            contentColor = ZeroPrimary,
            edgePadding = 0.dp,
            divider = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = currentTab == SessionTab.DIGITAL_MENU,
                onClick = { onTabSelect(SessionTab.DIGITAL_MENU) },
                text = { Text("Menu 📖", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = currentTab == SessionTab.TABLE_DINERS,
                onClick = { onTabSelect(SessionTab.TABLE_DINERS) },
                text = { Text("Table Diners 👥 (${diners.size})", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = currentTab == SessionTab.ORDER_STATUS,
                onClick = { onTabSelect(SessionTab.ORDER_STATUS) },
                text = { Text("Live Status ⚡", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = currentTab == SessionTab.SPLIT_BILL,
                onClick = { onTabSelect(SessionTab.SPLIT_BILL) },
                text = { Text("Split Bill 💸", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = currentTab == SessionTab.PAYMENT_REWARDS,
                onClick = { onTabSelect(SessionTab.PAYMENT_REWARDS) },
                text = { Text("Pay & Rewards 💳", fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- Active Tab Content ---
        Box(modifier = Modifier.weight(1f)) {
            when (currentTab) {
                SessionTab.DIGITAL_MENU -> {
                    DigitalMenuTabContent(
                        restaurant = restaurant,
                        cartItems = cartItems,
                        onAddToCart = onAddToCart,
                        onRemoveFromCart = onRemoveFromCart,
                        onPayClick = onPayClick
                    )
                }

                SessionTab.TABLE_DINERS -> {
                    TableDinersTabContent(diners = diners)
                }

                SessionTab.ORDER_STATUS -> {
                    OrderStatusTabContent(
                        orderStatusIndex = orderStatusIndex,
                        onAdvanceStatus = onAdvanceOrderStatus
                    )
                }

                SessionTab.SPLIT_BILL -> {
                    SplitBillTabContent(
                        diners = diners,
                        totalBill = cartItems.sumOf { it.first.price * it.second }.let { if (it == 0.0) 1210.0 else it },
                        onPayClick = onPayClick
                    )
                }

                SessionTab.PAYMENT_REWARDS -> {
                    PaymentRewardsTabContent(
                        totalBill = cartItems.sumOf { it.first.price * it.second }.let { if (it == 0.0) 1210.0 else it },
                        onPayClick = onPayClick
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. DIGITAL MENU TAB CONTENT
// ==========================================
@Composable
fun DigitalMenuTabContent(
    restaurant: Restaurant,
    cartItems: List<Pair<MenuItem, Int>>,
    onAddToCart: (MenuItem) -> Unit,
    onRemoveFromCart: (MenuItem) -> Unit,
    onPayClick: () -> Unit
) {
    val items = restaurant.menuItems.ifEmpty {
        listOf(
            MenuItem("m1", restaurant.id, "Paneer Butter Masala", "Rich creamy gravy with cottage cheese cubes.", 320.0, "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=300", true, true, "15 mins", 420),
            MenuItem("m2", restaurant.id, "Garlic Naan (Basket)", "Freshly baked butter garlic naan.", 90.0, "https://images.unsplash.com/photo-1626082927389-6cd097cdc6ec?w=300", true, false, "10 mins", 180),
            MenuItem("m3", restaurant.id, "Chicken Tikka Kebab", "Charcoal roasted succulent chicken chunks.", 380.0, "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=300", false, true, "20 mins", 510),
            MenuItem("m4", restaurant.id, "Virgin Mojito Pitcher", "Refreshing mint and lime mocktail.", 250.0, "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=300", true, false, "5 mins", 120)
        )
    }

    val totalItems = cartItems.sumOf { it.second }
    val totalPrice = cartItems.sumOf { it.first.price * it.second }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            items(items) { item ->
                val qty = cartItems.find { it.first.id == item.id }?.second ?: 0

                Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ZeroBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(75.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (item.isVeg) Color(0xFF22C55E) else Color(0xFFEF4444),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (item.isVeg) "VEG" else "NON-VEG",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("⏱️ ${item.prepTime}", color = ZeroTextSecondary, fontSize = 11.sp)
                            }
                            Text(item.name, color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text("₹${item.price.toInt()}", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        if (qty == 0) {
                            Button(
                                onClick = { onAddToCart(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("+ ADD", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(ZeroCardSecondary, RoundedCornerShape(10.dp))
                                    .border(1.dp, ZeroBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IconButton(onClick = { onRemoveFromCart(item) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                                }
                                Text("$qty", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                IconButton(onClick = { onAddToCart(item) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Table Cart Summary Bar
        if (totalItems > 0) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroPrimary),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("$totalItems ITEMS ADDED", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("₹${totalPrice.toInt()}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Button(
                        onClick = onPayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ZeroPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Send to Kitchen 🍳", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. TABLE DINERS TAB CONTENT
// ==========================================
@Composable
fun TableDinersTabContent(diners: List<TableDiner>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Live Diners at Table T07", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Everyone scanning Table T07 joins this session automatically.", color = ZeroTextSecondary, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    diners.forEach { diner ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = diner.avatarUrl,
                                contentDescription = diner.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(diner.name, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(diner.role, color = ZeroPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Surface(
                                color = if (diner.isPaid) Color(0xFF22C55E).copy(alpha = 0.15f) else Color(0xFFEAB308).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (diner.isPaid) "PAID ₹${diner.amountOwed.toInt()}" else "OWES ₹${diner.amountOwed.toInt()}",
                                    color = if (diner.isPaid) Color(0xFF22C55E) else Color(0xFFEAB308),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. LIVE ORDER STATUS TAB CONTENT
// ==========================================
@Composable
fun OrderStatusTabContent(
    orderStatusIndex: Int,
    onAdvanceStatus: () -> Unit
) {
    val steps = listOf(
        "1. Order Placed" to "Kitchen received your table order.",
        "2. Restaurant Accepted" to "Head Chef confirmed table queue.",
        "3. Preparing Food" to "Dishes are actively sizzling in kitchen.",
        "4. Food Ready" to "Waiter is plating your order.",
        "5. Served to Table" to "Bon Appetit! Served at Table T07."
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Live Order Timeline", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Realtime Supabase subscription status:", color = ZeroTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(bottom = 16.dp))

                    steps.forEachIndexed { idx, (title, desc) ->
                        val isDone = idx <= orderStatusIndex
                        val isCurrent = idx == orderStatusIndex

                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        if (isDone) ZeroPrimary else ZeroCardSecondary,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else {
                                    Text("${idx + 1}", color = ZeroTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(title, color = if (isCurrent) ZeroPrimary else ZeroTextPrimary, fontSize = 14.sp, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold)
                                Text(desc, color = ZeroTextSecondary, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onAdvanceStatus,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ZeroBorder)
                    ) {
                        Text("Simulate Kitchen Progress Step ⚡", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. SPLIT BILL TAB CONTENT
// ==========================================
@Composable
fun SplitBillTabContent(
    diners: List<TableDiner>,
    totalBill: Double,
    onPayClick: () -> Unit
) {
    val perPerson = totalBill / diners.size

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Table Bill Breakdown", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Total Table Amount: ₹${totalBill.toInt()}", color = ZeroPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 4.dp))

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Text("Split Equally", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = {}, border = BorderStroke(1.dp, ZeroBorder), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Text("By Items", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    diners.forEach { diner ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(diner.name, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("₹${perPerson.toInt()}", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onPayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Pay My Share (₹${perPerson.toInt()})", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. PAYMENT & REWARDS TAB CONTENT
// ==========================================
@Composable
fun PaymentRewardsTabContent(
    totalBill: Double,
    onPayClick: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Payment Methods", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Select payment option for Table T07 bill:", color = ZeroTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))

                    val options = listOf("Google Pay / UPI", "Credit / Debit Card", "Paytm / Wallets", "Cash to Waiter")
                    var selectedOption by remember { mutableStateOf("Google Pay / UPI") }

                    options.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedOption = option }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedOption == option,
                                onClick = { selectedOption = option },
                                colors = RadioButtonDefaults.colors(selectedColor = ZeroPrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(option, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = ZeroPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ZeroPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Earn +150 ZeroPoints & 10% Cashback on completing this payment!", color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onPayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Pay ₹${totalBill.toInt()} & Earn Rewards 🎉", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. ASK AI DINE-IN SHEET
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskAiDineInSheet(onDismiss: () -> Unit) {
    var aiQuery by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ZeroPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ZeroWait AI Dine-In Assistant", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text("Ask anything about Saffron Grill menu, allergens, calories or split bills:", color = ZeroTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))

            // AI Answer box
            if (aiAnswer != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(aiAnswer!!, color = ZeroTextPrimary, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(14.dp))
                }
            }

            // Prompt Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                item {
                    SuggestionChip(
                        onClick = { aiAnswer = "🤖 Top recommendations for 2 people:\n1. Paneer Butter Masala + Butter Naan\n2. Saffron Special Biryani\n3. Virgin Mojito Pitcher." },
                        label = { Text("Recommend for 2") }
                    )
                }
                item {
                    SuggestionChip(
                        onClick = { aiAnswer = "🌿 Healthy Options (<400 kcal):\n- Tandoori Grilled Veggies (180 kcal)\n- Fresh Cucumber Mint Cooler (80 kcal)" },
                        label = { Text("Healthy <400 kcal") }
                    )
                }
                item {
                    SuggestionChip(
                        onClick = { aiAnswer = "🥜 Allergen Info: Paneer Butter Masala contains cashew nuts and dairy cream." },
                        label = { Text("Allergen Check") }
                    )
                }
            }

            OutlinedTextField(
                value = aiQuery,
                onValueChange = { aiQuery = it },
                placeholder = { Text("Ask AI a question...", color = ZeroTextSecondary) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = {
                        if (aiQuery.isNotEmpty()) {
                            aiAnswer = "🤖 AI Response for '$aiQuery': Saffron Grill offers high-protein and customizable dishes cooked fresh upon order!"
                        }
                    }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Ask", tint = ZeroPrimary)
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ==========================================
// 10. AR DISH PREVIEW SHEET
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArDishPreviewSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.ViewInAr, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("AR 3D Food Surface Preview (Beta)", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Point camera at table surface to anchor interactive 3D dish preview.", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

            // Simulated 3D Surface Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(2.dp, ZeroPrimary, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("3D MODEL ANCHORED AT TABLE T07", color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("🍲 Paneer Butter Masala (Scale: 1.0x)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Rotate, zoom & inspect ingredients in AR.", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Close AR View", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// 11. PAYMENT SUCCESS CELEBRATION MODAL
// ==========================================
@Composable
fun PaymentSuccessModal(
    restaurantName: String,
    tableNumber: String,
    totalAmount: Double,
    pointsEarned: Int,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Awesome!", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(54.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Payment Completed! 🎉", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Thank you for dining at $restaurantName!", color = ZeroTextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = ZeroPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("REWARD POINTS EARNED", color = ZeroPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("+$pointsEarned ZeroPoints", color = ZeroPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Bill Paid: ₹${totalAmount.toInt()} • $tableNumber", color = ZeroTextSecondary, fontSize = 12.sp)
                    }
                }
            }
        },
        containerColor = ZeroCard,
        shape = RoundedCornerShape(24.dp)
    )
}
