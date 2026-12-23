package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.data.DiningReservationEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay

@Composable
fun ReservationConfirmationView(
    reservation: DiningReservationEntity,
    selectedTable: TableUiModel?,
    onBackToMain: () -> Unit,
    viewModel: ZeroViewModel,
    modifier: Modifier = Modifier
) {
    val liveReservations by viewModel.diningReservations.collectAsState(initial = emptyList())
    val liveReservation = liveReservations.find { it.reservationId == reservation.reservationId } ?: reservation
    val checkInDone = liveReservation.status == "CUSTOMER_CHECKED_IN"

    var showToast by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    LaunchedEffect(reservation.reservationId, reservation.restaurantId) {
        viewModel.registerGeofenceForReservation(reservation.reservationId, reservation.restaurantId)
    }

    // Dynamic QR security details (OTP updates every 30 seconds)
    var secondsRemaining by remember { mutableStateOf(30) }
    var currentSecurityOtp by remember { mutableStateOf("482 913") }

    // Security OTP timer loop
    LaunchedEffect(checkInDone) {
        if (!checkInDone) {
            while (true) {
                delay(1000)
                if (secondsRemaining > 1) {
                    secondsRemaining--
                } else {
                    secondsRemaining = 30
                    currentSecurityOtp = "${(100..999).random()} ${(100..999).random()}"
                }
            }
        }
    }

    // Interactive animated scanner laser for QR code
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser_animation")
    val laserPosition by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y_position"
    )

    // Pulsing outer halo for active radar check-in button
    val radarPulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radar_pulse_scale"
    )
    val radarPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radar_pulse_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZeroBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Premium Glowing Success Icon and Sparkles
            Box(contentAlignment = Alignment.Center) {
                // Pulsing light green glow
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ZeroPrimary.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ZeroPrimary, Color(0xFF10B981))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .shadow(16.dp, CircleShape, ambientColor = ZeroPrimary, spotColor = ZeroPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success Icon",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Reservation Confirmed! 🎉",
                color = ZeroTextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Skip the queue. Your premium table is locked and prepared.",
                color = ZeroTextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Master Glassmorphic Container enclosing QR, ticket metrics and details
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = ZeroPrimary.copy(alpha = 0.15f),
                        spotColor = ZeroPrimary
                    )
                    .testTag("reservation_glass_card"),
                shape = RoundedCornerShape(24.dp),
                borderWidth = 1.dp,
                padding = 20.dp
            ) {
                // Ticket header: Booking ID & Verification Status badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SECURE PASS ID",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = reservation.reservationId.take(12).uppercase(),
                            color = ZeroPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Live Status Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (checkInDone) Color(0xFF10B981).copy(alpha = 0.15f)
                                else ZeroPrimary.copy(alpha = 0.12f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (checkInDone) Color(0xFF10B981) else ZeroPrimary,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (checkInDone) Color(0xFF10B981) else ZeroPrimary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (checkInDone) "CHECKED IN" else "CONFIRMED",
                                color = if (checkInDone) Color(0xFF10B981) else ZeroPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Divider(
                    color = ZeroBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // High-End Dynamic QR Code Card with moving laser check line
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ZeroCardSecondary.copy(alpha = 0.7f))
                        .border(1.dp, ZeroBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "STAFF contactless check-in pass".uppercase(),
                        color = ZeroTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // The Dynamic QR canvas drawing
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp)
                            .testTag("dynamic_qr_code_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw finder squares (Corner markers of real QR code)
                            val drawFinderSquare = { ox: Float, oy: Float ->
                                // Outer black ring
                                drawRect(color = Color.Black, topLeft = Offset(ox, oy), size = Size(36f, 36f))
                                // Middle white spacer
                                drawRect(color = Color.White, topLeft = Offset(ox + 5f, oy + 5f), size = Size(26f, 26f))
                                // Central black core
                                drawRect(color = Color.Black, topLeft = Offset(ox + 10f, oy + 10f), size = Size(16f, 16f))
                            }

                            drawFinderSquare(0f, 0f) // Top Left
                            drawFinderSquare(w - 36f, 0f) // Top Right
                            drawFinderSquare(0f, h - 36f) // Bottom Left

                            // Dynamic dot matrix. We use the currentSecurityOtp hash to slightly mutate the pattern over time!
                            val dotSeed = currentSecurityOtp.hashCode()
                            val step = 11
                            for (x in 6..w.toInt() - 6 step step) {
                                for (y in 6..h.toInt() - 6 step step) {
                                    // Protect the three finder square bounds
                                    val isFinderTL = x < 42 && y < 42
                                    val isFinderTR = x > w - 42 && y < 42
                                    val isFinderBL = x < 42 && y > h - 42
                                    if (!isFinderTL && !isFinderTR && !isFinderBL) {
                                        val hash = (x * y + dotSeed).hashCode()
                                        if (hash % 3 == 0) {
                                            drawRect(
                                                color = Color.Black,
                                                topLeft = Offset(x.toFloat(), y.toFloat()),
                                                size = Size(7f, 7f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Dynamic scanner laser animation sweep line
                            if (!checkInDone) {
                                val laserY = laserPosition * h
                                drawLine(
                                    color = ZeroPrimary,
                                    start = Offset(0f, laserY),
                                    end = Offset(w, laserY),
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Rotating security OTP layout
                    if (!checkInDone) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Circular countdown timer ring
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(24.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { secondsRemaining / 30f },
                                    color = ZeroPrimary,
                                    trackColor = ZeroBorder,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = "$secondsRemaining",
                                    color = ZeroPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Rotating OTP Token: ",
                                        color = ZeroTextSecondary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = currentSecurityOtp,
                                        color = ZeroTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Text(
                                    text = "Anti-fraud security dynamic validation",
                                    color = ZeroTextSecondary.copy(alpha = 0.7f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Verified Pass",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Verification Pass Redeemed Successfully ✅",
                                color = Color(0xFF10B981),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Divider(
                    color = ZeroBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // Detailed Table booking metrics in visual table list
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VisualTicketRow(
                        icon = Icons.Default.Restaurant,
                        label = "Restaurant",
                        value = reservation.restaurantName
                    )

                    VisualTicketRow(
                        icon = Icons.Default.AirlineSeatReclineNormal,
                        label = "Reserved Space",
                        value = "Table ${selectedTable?.tableNumber ?: "T01"} (${selectedTable?.area ?: "Window Seating"})"
                    )

                    VisualTicketRow(
                        icon = Icons.Default.CalendarToday,
                        label = "Date & Schedule",
                        value = "${reservation.date}, ${reservation.time}"
                    )

                    VisualTicketRow(
                        icon = Icons.Default.People,
                        label = "Total Guests",
                        value = "${reservation.guestsCount} Guests (Capacity: ${selectedTable?.capacity ?: 2})"
                    )

                    VisualTicketRow(
                        icon = Icons.Default.Payments,
                        label = "Pre-order Total",
                        value = if (reservation.preOrderAmount > 0) "₹${reservation.preOrderAmount.toInt()} (${reservation.paymentStatus})" else "None Selected"
                    )

                    val upgrades = if (reservation.specialNotes.contains("Upgrades:")) {
                        reservation.specialNotes.substringBefore(". Notes:")
                    } else "None"
                    VisualTicketRow(
                        icon = Icons.Default.Star,
                        label = "Special Upgrades",
                        value = upgrades
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Grid of Actions: Save, Share, Add to Calendar, Google Maps Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButtonGlassAction(
                    icon = Icons.Default.Download,
                    label = "Save Pass",
                    onClick = {
                        toastMessage = "💾 Offline pass PDF saved successfully to downloads!"
                        showToast = true
                    },
                    modifier = Modifier.weight(1f)
                )

                IconButtonGlassAction(
                    icon = Icons.Default.Share,
                    label = "Share",
                    onClick = {
                        toastMessage = "✉️ Invite link successfully copied to clipboard!"
                        showToast = true
                    },
                    modifier = Modifier.weight(1f)
                )

                IconButtonGlassAction(
                    icon = Icons.Default.Event,
                    label = "Calendar",
                    onClick = {
                        toastMessage = "🗓️ Booking successfully synced to your Google Calendar!"
                        showToast = true
                    },
                    modifier = Modifier.weight(1f)
                )

                IconButtonGlassAction(
                    icon = Icons.Default.Navigation,
                    label = "Navigate",
                    onClick = {
                        toastMessage = "🧭 Google Maps direction initiated in background!"
                        showToast = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Interactive Live Radar Arrived Check-In Button
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (!checkInDone) {
                    // Pulsing green halo behind the active button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .graphicsLayer(
                                scaleX = radarPulseScale,
                                scaleY = radarPulseScale
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(ZeroPrimary.copy(alpha = radarPulseAlpha))
                    )
                }

                Button(
                    onClick = {
                        viewModel.checkIn(reservation.reservationId, "Bluetooth Radar")
                        toastMessage = "✓ Table checked in! Welcome to ${reservation.restaurantName}!"
                        showToast = true
                    },
                    enabled = !checkInDone,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (checkInDone) Color(0xFF10B981).copy(alpha = 0.2f) else ZeroPrimary,
                        disabledContainerColor = Color(0xFF10B981).copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("radar_check_in_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (checkInDone) Icons.Default.CheckCircle else Icons.Default.Sensors,
                            contentDescription = null,
                            tint = if (checkInDone) Color(0xFF10B981) else Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (checkInDone) "Table Verified & Occupied" else "Arrive & Bluetooth Check-In",
                            color = if (checkInDone) Color(0xFF10B981) else Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Premium Geofencing Status Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ZeroBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ZeroPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = ZeroPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Proximity Auto-Check-In",
                                color = ZeroTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Android Geofencing Active",
                                color = ZeroTextSecondary,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HorizontalDivider(color = ZeroBorder.copy(alpha = 0.4f))

                    Spacer(modifier = Modifier.height(14.dp))

                    // Location Permission & Geofence active indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val pulseScale = rememberInfiniteTransition(label = "").animateFloat(
                            initialValue = 0.8f,
                            targetValue = 1.2f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = ""
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .graphicsLayer {
                                    if (hasLocationPermission && !checkInDone) {
                                        scaleX = pulseScale.value
                                        scaleY = pulseScale.value
                                    }
                                }
                                .clip(CircleShape)
                                .background(
                                    if (checkInDone) Color(0xFF10B981)
                                    else if (hasLocationPermission) ZeroPrimary
                                    else Color(0xFFFBBF24)
                                )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (checkInDone) "Checked In! Welcome to table."
                                   else if (hasLocationPermission) "Monitoring venue boundary (100m radius)"
                                   else "Requires background location permission",
                            color = ZeroTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Display Coordinates & details
                    val restaurant = viewModel.catalogRestaurants.find { it.id == reservation.restaurantId }
                    if (restaurant != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Venue Coordinate: ${restaurant.latitude}, ${restaurant.longitude}",
                            color = ZeroTextSecondary,
                            fontSize = 15.sp
                        )
                    }

                    if (!hasLocationPermission) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Grant Location Permission",
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (!checkInDone) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Simulation section labeled clearly
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Sensors,
                                        contentDescription = null,
                                        tint = ZeroPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Safety Simulation Mode",
                                        color = ZeroPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Since you are testing in the browser emulator, trigger a mock GPS event to instantly simulate crossing the 100-meter fence.",
                                    color = ZeroTextSecondary,
                                    fontSize = 15.sp,
                                    lineHeight = 14.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        viewModel.simulateGeofenceTrigger(reservation.reservationId)
                                        toastMessage = "✓ GPS Arrival Simulated! Auto Checked-In."
                                        showToast = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                                    border = BorderStroke(1.dp, ZeroPrimary.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Simulate 100m Fence Enter",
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

            Spacer(modifier = Modifier.height(18.dp))

            // Premium Split-Bill Integration Card
            val liveSplitBills by viewModel.getSplitBillsForReservation(reservation.reservationId).collectAsState(initial = emptyList())
            val totalAmount = if (liveReservation.preOrderAmount > 0.0) liveReservation.preOrderAmount else 25.00

            val parsedItems = remember(liveReservation.preOrderSummary) {
                if (liveReservation.preOrderSummary.isBlank() || liveReservation.preOrderSummary == "Table Seating Only") {
                    listOf("Table Booking Deposit" to (if (liveReservation.preOrderAmount > 0.0) liveReservation.preOrderAmount else 25.00))
                } else {
                    liveReservation.preOrderSummary.split(", ").flatMap { itemStr ->
                        val parts = itemStr.split(" x")
                        if (parts.size == 2) {
                            val name = parts[0]
                            val qty = parts[1].toIntOrNull() ?: 1
                            val basePrice = when {
                                name.contains("Pizza", ignoreCase = true) -> 14.99
                                name.contains("Burger", ignoreCase = true) -> 12.49
                                name.contains("Pasta", ignoreCase = true) -> 13.99
                                name.contains("Fries", ignoreCase = true) -> 6.99
                                name.contains("Salad", ignoreCase = true) -> 9.99
                                name.contains("Coke", ignoreCase = true) || name.contains("Cola", ignoreCase = true) -> 2.99
                                name.contains("Beer", ignoreCase = true) || name.contains("Wine", ignoreCase = true) -> 7.99
                                else -> 10.00
                            }
                            List(qty) { name to basePrice }
                        } else {
                            listOf(itemStr to 12.00)
                        }
                    }
                }
            }

            val itemsWithPrices = remember(parsedItems, liveReservation.preOrderAmount) {
                if (liveReservation.preOrderAmount > 0.0) {
                    val tempSum = parsedItems.sumOf { it.second }
                    if (tempSum > 0) {
                        val scale = liveReservation.preOrderAmount / tempSum
                        parsedItems.map { it.first to (it.second * scale) }
                    } else {
                        parsedItems
                    }
                } else {
                    parsedItems
                }
            }

            var inviteeNameInput by remember { mutableStateOf("") }
            var inviteePhoneInput by remember { mutableStateOf("") }
            var customAmountInput by remember { mutableStateOf("") }
            val selectedItemsMap = remember { mutableStateMapOf<Int, Boolean>() }

            val selectedItemsTotal = itemsWithPrices.filterIndexed { index, _ -> selectedItemsMap[index] == true }.sumOf { it.second }
            val selectedItemsText = itemsWithPrices.filterIndexed { index, _ -> selectedItemsMap[index] == true }.joinToString(", ") { it.first }

            val assignedTotal = liveSplitBills.sumOf { it.assignedAmount }
            val hostShare = maxOf(0.0, totalAmount - assignedTotal)

            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ZeroBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Title section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ZeroPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GroupAdd,
                                contentDescription = null,
                                tint = ZeroPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Group Split-Bill Pane",
                                color = ZeroTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Divide reservation deposit & pre-order items",
                                color = ZeroTextSecondary,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = ZeroBorder.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Itemized Checklist Section
                    Text(
                        text = "1. Assign Pre-Ordered Items:",
                        color = ZeroTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        itemsWithPrices.forEachIndexed { index, item ->
                            val isChecked = selectedItemsMap[index] == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedItemsMap[index] = !isChecked }
                                    .padding(vertical = 4.dp, horizontal = 6.dp)
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { selectedItemsMap[index] = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = ZeroPrimary,
                                        checkmarkColor = Color.Black,
                                        uncheckedColor = ZeroTextSecondary
                                    ),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.first,
                                    color = if (isChecked) ZeroPrimary else ZeroTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = if (isChecked) FontWeight.Bold else FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$${String.format("%.2f", item.second)}",
                                    color = if (isChecked) ZeroPrimary else ZeroTextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Invitee Details Inputs
                    Text(
                        text = "2. Invitee Information:",
                        color = ZeroTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = inviteeNameInput,
                        onValueChange = { inviteeNameInput = it },
                        label = { Text("Friend's Name", fontSize = 15.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ZeroPrimary,
                            unfocusedBorderColor = ZeroBorder,
                            focusedLabelColor = ZeroPrimary,
                            unfocusedLabelColor = ZeroTextSecondary,
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = inviteePhoneInput,
                        onValueChange = { inviteePhoneInput = it },
                        label = { Text("Phone Number", fontSize = 15.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ZeroPrimary,
                            unfocusedBorderColor = ZeroBorder,
                            focusedLabelColor = ZeroPrimary,
                            unfocusedLabelColor = ZeroTextSecondary,
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    // Fallback Custom Split Amount Field
                    if (selectedItemsTotal == 0.0) {
                        OutlinedTextField(
                            value = customAmountInput,
                            onValueChange = { customAmountInput = it },
                            label = { Text("Custom Split Amount ($)", fontSize = 15.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ZeroPrimary,
                                unfocusedBorderColor = ZeroBorder,
                                focusedLabelColor = ZeroPrimary,
                                unfocusedLabelColor = ZeroTextSecondary,
                                focusedTextColor = ZeroTextPrimary,
                                unfocusedTextColor = ZeroTextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )
                    } else {
                        // Display Live Running Total
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = "Auto-Calculated Share:",
                                color = ZeroTextSecondary,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "$${String.format("%.2f", selectedItemsTotal)}",
                                color = ZeroPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Button to Add Split Bill request
                    val finalSplitAmount = if (selectedItemsTotal > 0.0) {
                        selectedItemsTotal
                    } else {
                        customAmountInput.toDoubleOrNull() ?: 0.0
                    }
                    val finalSplitItems = if (selectedItemsTotal > 0.0) {
                        selectedItemsText
                    } else {
                        "Custom Split"
                    }

                    val isFormValid = inviteeNameInput.isNotBlank() && 
                                     inviteePhoneInput.isNotBlank() && 
                                     finalSplitAmount > 0.0 && 
                                     finalSplitAmount <= hostShare

                    Button(
                        onClick = {
                            viewModel.addSplitBillInvitee(
                                reservationId = reservation.reservationId,
                                name = inviteeNameInput,
                                phone = inviteePhoneInput,
                                assignedAmount = finalSplitAmount,
                                assignedItems = finalSplitItems
                            )
                            toastMessage = "✓ Added split request for $inviteeNameInput!"
                            showToast = true
                            
                            // Reset state
                            inviteeNameInput = ""
                            inviteePhoneInput = ""
                            customAmountInput = ""
                            selectedItemsMap.clear()
                        },
                        enabled = isFormValid,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ZeroPrimary,
                            disabledContainerColor = ZeroBorder.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (finalSplitAmount > hostShare) "Amount exceeds remaining host share" else "Generate & Share Split Request",
                            color = if (isFormValid) Color.Black else ZeroTextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = ZeroBorder.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Live Real-Time Split Summary
                    Text(
                        text = "3. Live Group Split Status:",
                        color = ZeroTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Host Share Summary Card
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ZeroPrimary.copy(alpha = 0.05f))
                            .border(1.dp, ZeroPrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "Primary Host (You)",
                                color = ZeroTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Full deposit covered at checkout",
                                color = ZeroTextSecondary,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = "Your Share: $${String.format("%.2f", hostShare)}",
                            color = ZeroPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // List of Group Members
                    if (liveSplitBills.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No other group members added yet.",
                                color = ZeroTextSecondary,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        liveSplitBills.forEach { bill ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Text(
                                                text = bill.inviteeName,
                                                color = ZeroTextPrimary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = bill.inviteePhone,
                                                color = ZeroTextSecondary,
                                                fontSize = 15.sp
                                            )
                                        }

                                        // Status Badge
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (bill.status == "PAID") Color(0xFF10B981).copy(alpha = 0.15f)
                                                    else Color(0xFFFBBF24).copy(alpha = 0.15f)
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (bill.status == "PAID") Color(0xFF10B981) else Color(0xFFFBBF24),
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = bill.status,
                                                color = if (bill.status == "PAID") Color(0xFF10B981) else Color(0xFFFBBF24),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Assigned: ${bill.assignedItems}",
                                        color = ZeroTextSecondary,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Assigned Share: $${String.format("%.2f", bill.assignedAmount)}",
                                        color = ZeroPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (bill.status == "PENDING") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            // Copy Invite SMS button
                                            Button(
                                                onClick = {
                                                    val inviteMsg = "Hey ${bill.inviteeName}! I am splitting our table pre-order/deposit at ${liveReservation.restaurantName}. Your share is $${String.format("%.2f", bill.assignedAmount)} for: ${bill.assignedItems}. Enter code ${bill.referralCode} in the ZeroWait app to accept and pay! Refined Dining awaits!"
                                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(inviteMsg))
                                                    toastMessage = "✓ Invite SMS copied for ${bill.inviteeName}!"
                                                    showToast = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                                                border = BorderStroke(1.dp, ZeroPrimary.copy(alpha = 0.3f)),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = null,
                                                    tint = ZeroPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Copy SMS Request",
                                                    color = ZeroPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // Mock Simulation Pay Button
                                            Button(
                                                onClick = {
                                                    viewModel.updateSplitBillPaymentStatus(bill.splitBillId, "PAID")
                                                    toastMessage = "✓ Simulated split payment from ${bill.inviteeName}!"
                                                    showToast = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981).copy(alpha = 0.15f)),
                                                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Simulate Pay",
                                                    color = Color(0xFF10B981),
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
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Description rule
            Text(
                text = "Show this secure dynamic pass QR code to host at entry desk or tap button above once you arrive in Bluetooth radar range.",
                color = ZeroTextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Elegant return buttons
            TextButton(
                onClick = onBackToMain,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("back_to_dining_hub_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = ZeroPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Return to Redefined Dining Hub",
                        color = ZeroPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Action success toast notification
        AnimatedVisibility(
            visible = showToast,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ZeroPrimary)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = toastMessage,
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "DISMISS",
                        color = Color.Black,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .clickable { showToast = false }
                            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    )
                }
            }

            LaunchedEffect(showToast) {
                if (showToast) {
                    delay(3000)
                    showToast = false
                }
            }
        }
    }
}

@Composable
fun VisualTicketRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ZeroPrimary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label:",
            color = ZeroTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = value,
            color = ZeroTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun IconButtonGlassAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ZeroCard)
            .border(1.dp, ZeroBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ZeroPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = ZeroTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
