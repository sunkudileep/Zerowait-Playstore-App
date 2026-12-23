package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.Restaurant
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.launch

enum class SmartHubCardType {
    NEARBY_OFFERS,
    LOYALTY_REWARDS,
    GOLD_MEMBERSHIP,
    FAVOURITES,
    ORDER_HISTORY,
    SUPPORT,
    WALLET,
    REFER_EARN,
    PAYMENT_METHODS,
    SAVED_ADDRESSES
}

data class SmartHubFeatureItem(
    val type: SmartHubCardType,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badgeText: String? = null,
    val gradientColors: List<Color>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartHubDashboard(
    viewModel: ZeroViewModel,
    restaurants: List<DineInRestaurantWrapper>,
    onSelectRestaurant: (String) -> Unit,
    selectedBudgetLimit: Int,
    onBudgetSelected: (Int) -> Unit,
    compareRest1Id: String?,
    onCompareRest1Selected: (String?) -> Unit,
    compareRest2Id: String?,
    onCompareRest2Selected: (String?) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // ViewModel State Flow Collectors
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val walletBalance by viewModel.walletBalance.collectAsStateWithLifecycle()
    val favoritesList by viewModel.favorites.collectAsStateWithLifecycle()
    val addressesList by viewModel.addresses.collectAsStateWithLifecycle()
    val notificationsList by viewModel.notifications.collectAsStateWithLifecycle()
    val savedCardsList by viewModel.savedCards.collectAsStateWithLifecycle()
    val activeOrder by viewModel.activeOrder.collectAsStateWithLifecycle()
    val diningReservations by viewModel.diningReservations.collectAsStateWithLifecycle()

    // Sheet Modal States
    var activeModalCard by remember { mutableStateOf<SmartHubCardType?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var isDayMode by remember { mutableStateOf(true) }

    // User Profile Display Values
    val userName = currentUser?.name ?: "Dilip Sunku"
    val userLocationName = currentUser?.city ?: "Shapur Nagar"
    val userSubLocality = currentUser?.address?.split(",")?.firstOrNull() ?: "Bonthapalle"
    val membershipTier = currentUser?.membershipTier ?: "Platinum Elite"

    // Smart Hub Grid Items Definition (10 Core Feature Cards)
    val hubCards = remember(favoritesList.size, walletBalance) {
        listOf(
            SmartHubFeatureItem(
                type = SmartHubCardType.NEARBY_OFFERS,
                title = "Nearby Offers",
                subtitle = "Best deals around you",
                icon = Icons.Default.Sell,
                badgeText = "20% OFF",
                gradientColors = listOf(Color(0xFF059669), Color(0xFF10B981))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.LOYALTY_REWARDS,
                title = "Loyalty & Rewards",
                subtitle = "Earn points & save more",
                icon = Icons.Default.CardGiftcard,
                badgeText = "450 Pts",
                gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.GOLD_MEMBERSHIP,
                title = "Gold Membership",
                subtitle = "Priority & exclusive benefits",
                icon = Icons.Default.WorkspacePremium,
                badgeText = "VIP",
                gradientColors = listOf(Color(0xFFB45309), Color(0xFFEAB308))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.FAVOURITES,
                title = "Favourites",
                subtitle = "Your saved places",
                icon = Icons.Default.Favorite,
                badgeText = "${favoritesList.size} Saved",
                gradientColors = listOf(Color(0xFFDC2626), Color(0xFFEF4444))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.ORDER_HISTORY,
                title = "Order History",
                subtitle = "View past orders",
                icon = Icons.Default.ReceiptLong,
                badgeText = "${diningReservations.size} Orders",
                gradientColors = listOf(Color(0xFF0284C7), Color(0xFF38BDF8))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.SUPPORT,
                title = "Support",
                subtitle = "We're here to help",
                icon = Icons.Default.Forum,
                badgeText = "24/7",
                gradientColors = listOf(Color(0xFF0D9488), Color(0xFF14B8A6))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.WALLET,
                title = "Wallet",
                subtitle = "Payments & refunds",
                icon = Icons.Default.AccountBalanceWallet,
                badgeText = "₹${walletBalance.toInt()}",
                gradientColors = listOf(Color(0xFF7C3AED), Color(0xFFA855F7))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.REFER_EARN,
                title = "Refer & Earn",
                subtitle = "Invite friends",
                icon = Icons.Default.Share,
                badgeText = "Earn ₹200",
                gradientColors = listOf(Color(0xFFEA580C), Color(0xFFFB923C))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.PAYMENT_METHODS,
                title = "Saved Payment Methods",
                subtitle = "Cards, UPI & Wallets",
                icon = Icons.Default.CreditCard,
                badgeText = "UPI & Cards",
                gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
            ),
            SmartHubFeatureItem(
                type = SmartHubCardType.SAVED_ADDRESSES,
                title = "Saved Addresses",
                subtitle = "Home, Office & Others",
                icon = Icons.Default.LocationOn,
                badgeText = "${addressesList.size} Saved",
                gradientColors = listOf(Color(0xFF2563EB), Color(0xFF60A5FA))
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smart_hub_main_container"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- 1. HEADER SECTION ---
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Title Header Text
                Text(
                    text = "Smart Hub",
                    color = ZeroTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Everything you need, in one place.",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // --- 2. FLOATING QUICK ACTIONS BAR ---
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Quick Actions",
                    color = ZeroTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionPill(
                        icon = Icons.Default.Restaurant,
                        label = "Reserve Table",
                        onClick = { onSelectRestaurant(restaurants.firstOrNull()?.restaurant?.id ?: "rest_1") }
                    )
                    QuickActionPill(
                        icon = Icons.Default.QrCodeScanner,
                        label = "Scan QR",
                        onClick = { Toast.makeText(context, "Switching to QR Scanner...", Toast.LENGTH_SHORT).show() }
                    )
                    QuickActionPill(
                        icon = Icons.Default.DirectionsRun,
                        label = "Track Order",
                        onClick = { viewModel.setActiveSection("journey") }
                    )
                    QuickActionPill(
                        icon = Icons.Default.Spa,
                        label = "Healthy Mode",
                        onClick = { Toast.makeText(context, "Healthy Dining Mode Enabled!", Toast.LENGTH_SHORT).show() }
                    )
                }
            }
        }

        // --- 3. RESPONSIVE 2-COLUMN FEATURE GRID (Cards 1-10) ---
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Pair up elements for a clean responsive 2-column grid inside a Column
            hubCards.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        SmartHubFeatureCard(
                            item = item,
                            onClick = { activeModalCard = item.type },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // --- 4. PROMOTIONAL BANNER AT BOTTOM ---
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ZeroPrimary.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { activeModalCard = SmartHubCardType.NEARBY_OFFERS }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                // High Quality Real Food Photograph
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1544025162-d76694265947?w=800",
                    contentDescription = "Gourmet Dining Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark Glassmorphism Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.88f),
                                    Color.Black.copy(alpha = 0.60f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Banner Content
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = ZeroPrimary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "EXCLUSIVE OFFER",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Get 20% OFF on your next dine-in!",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "Use code: ",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "SMART20",
                            color = Color(0xFFFFD54F),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Button(
                    onClick = { activeModalCard = SmartHubCardType.NEARBY_OFFERS },
                    colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Explore Offers", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- 5. LIVE STATISTICS WIDGET ---
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QueryStats, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Dining Statistics",
                        color = ZeroTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatCounterPill(number = "14", label = "Visited")
                    StatCounterPill(number = "₹2,450", label = "Saved")
                    StatCounterPill(number = "450", label = "Points")
                    StatCounterPill(number = "28", label = "Orders")
                }
            }
        }

        // --- 6. RECENT ACTIVITY STREAM ---
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Recent Activity",
                    color = ZeroTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val activities = listOf(
                    Triple("Checked in at Saffron Grill & Rooftop", "Table T07 • 15 mins ago", Icons.Default.CheckCircle),
                    Triple("Top-Up ₹1,000 to ZeroWallet", "Via UPI GPay • Yesterday", Icons.Default.AccountBalanceWallet),
                    Triple("Earned +150 Loyalty Points", "Dine-in Order #ZW-8821", Icons.Default.Stars)
                )

                activities.forEach { act ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ZeroPrimary.copy(alpha = 0.12f),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(act.third, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(act.first, color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(act.second, color = ZeroTextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // --- 7. BUDGET OPTIMIZER & COMPARISON MATRIX MODULES ---
        SmartBudgetAndCompareSection(
            restaurants = restaurants,
            selectedBudgetLimit = selectedBudgetLimit,
            onBudgetSelected = onBudgetSelected,
            compareRest1Id = compareRest1Id,
            onCompareRest1Selected = onCompareRest1Selected,
            compareRest2Id = compareRest2Id,
            onCompareRest2Selected = onCompareRest2Selected,
            onSelectRestaurant = onSelectRestaurant
        )
    }

    // --- MODAL SHEETS FOR CARDS 1 TO 10 ---
    when (activeModalCard) {
        SmartHubCardType.NEARBY_OFFERS -> OffersModalSheet(onDismiss = { activeModalCard = null })
        SmartHubCardType.LOYALTY_REWARDS -> LoyaltyRewardsModalSheet(onDismiss = { activeModalCard = null })
        SmartHubCardType.GOLD_MEMBERSHIP -> GoldMembershipModalSheet(onDismiss = { activeModalCard = null })
        SmartHubCardType.FAVOURITES -> FavouritesModalSheet(favoritesList = favoritesList, viewModel = viewModel, onDismiss = { activeModalCard = null })
        SmartHubCardType.ORDER_HISTORY -> OrderHistoryModalSheet(reservations = diningReservations, onDismiss = { activeModalCard = null })
        SmartHubCardType.SUPPORT -> SupportModalSheet(onDismiss = { activeModalCard = null })
        SmartHubCardType.WALLET -> WalletModalSheet(balance = walletBalance, viewModel = viewModel, onDismiss = { activeModalCard = null })
        SmartHubCardType.REFER_EARN -> ReferAndEarnModalSheet(onDismiss = { activeModalCard = null })
        SmartHubCardType.PAYMENT_METHODS -> PaymentMethodsModalSheet(savedCards = savedCardsList, onDismiss = { activeModalCard = null })
        SmartHubCardType.SAVED_ADDRESSES -> SavedAddressesModalSheet(addresses = addressesList, viewModel = viewModel, onDismiss = { activeModalCard = null })
        null -> {}
    }

    // Notifications Bottom Sheet
    if (showNotificationsSheet) {
        NotificationsModalSheet(notifications = notificationsList, onDismiss = { showNotificationsSheet = false })
    }

    // Profile Dialog
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            confirmButton = {
                Button(onClick = { showProfileDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)) {
                    Text("Close", color = Color.White)
                }
            },
            title = { Text(userName, color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tier: $membershipTier", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                    Text("Location: $userLocationName", color = ZeroTextSecondary)
                    Text("Address: ${currentUser?.address}", color = ZeroTextSecondary, fontSize = 12.sp)
                }
            },
            containerColor = ZeroCard,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ==========================================
// FEATURE CARD & UI HELPER COMPONENTS
// ==========================================
@Composable
fun SmartHubFeatureCard(
    item: SmartHubFeatureItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ZeroCard),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ZeroBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Premium Icon Box
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(colors = item.gradientColors)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (item.badgeText != null) {
                    Surface(
                        color = item.gradientColors.first().copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.badgeText,
                            color = item.gradientColors.first(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.title,
                color = ZeroTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.subtitle,
                color = ZeroTextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun QuickActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ZeroCardSecondary)
                .border(1.dp, ZeroBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = ZeroTextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatCounterPill(
    number: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = number, color = ZeroPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(text = label, color = ZeroTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

// ==========================================
// FEATURE MODAL SHEETS (1 TO 10)
// ==========================================

// 1. NEARBY OFFERS MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersModalSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Nearby Offers & Coupons", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            val offers = listOf(
                Triple("SMART20", "20% OFF on next dine-in order (Up to ₹150)", "Valid on orders > ₹500"),
                Triple("ZEROWAIT50", "Flat 50% OFF on first table check-in", "Valid for new guests"),
                Triple("GOLDPARTY", "Free Chef Special Dessert platter", "Exclusive Gold member perk")
            )

            offers.forEach { offer ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Sell, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(offer.first, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Black)
                            Text(offer.second, color = ZeroTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(offer.third, color = ZeroTextSecondary, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { Toast.makeText(context, "Code ${offer.first} applied!", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                        ) {
                            Text("Apply", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// 2. LOYALTY REWARDS MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyRewardsModalSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Loyalty & Reward Points", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Current Points: 450 Pts (Gold Tier)", color = ZeroPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(progress = 0.45f, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = ZeroPrimary)
            Text("550 points needed for ₹500 Dining Pass", color = ZeroTextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Claimable Vouchers", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFFF59E0B))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Free Beverage Pass @ 300 Pts", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 3. GOLD MEMBERSHIP MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldMembershipModalSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ZeroWait Gold Pass", color = ZeroTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            Text("Status: ACTIVE • Valid till Dec 31, 2026", color = ZeroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(16.dp))
            val perks = listOf("⚡ 0-Minute Hold Priority Seating", "🍸 Free Chef Appetizer on every visit", "💎 2x Loyalty Points Booster")
            perks.forEach { perk ->
                Text("• $perk", color = ZeroTextPrimary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

// 4. FAVOURITES MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesModalSheet(favoritesList: List<com.example.data.FavoriteEntity>, viewModel: ZeroViewModel, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Saved Favorite Places (${favoritesList.size})", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            if (favoritesList.isEmpty()) {
                Text("No saved restaurants yet. Tap heart icons on restaurants to add favorites!", color = ZeroTextSecondary, fontSize = 13.sp)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(favoritesList) { fav ->
                        Card(colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(fav.restaurantName, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("${fav.cuisine} • ⭐ ${fav.rating}", color = ZeroTextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. ORDER HISTORY MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryModalSheet(reservations: List<com.example.data.DiningReservationEntity>, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Dine-In & Order History", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            if (reservations.isEmpty()) {
                Text("No past orders found.", color = ZeroTextSecondary, fontSize = 13.sp)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(reservations) { res ->
                        Card(colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(res.restaurantName, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("${res.date} at ${res.time} • ${res.guestsCount} Guests", color = ZeroTextSecondary, fontSize = 12.sp)
                                Text("Status: ${res.status}", color = ZeroPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 6. SUPPORT MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportModalSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ZeroWait Customer Support", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = { Toast.makeText(context, "AI Customer Support Agent connected!", Toast.LENGTH_SHORT).show() },
                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chat with AI Assistant", color = Color.White)
            }
            OutlinedButton(
                onClick = { Toast.makeText(context, "Calling Restaurant Support: 1800-ZEROWAIT", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Phone, contentDescription = null, tint = ZeroPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Call Restaurant Helpdesk", color = ZeroTextPrimary)
            }
        }
    }
}

// 7. WALLET MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletModalSheet(balance: Double, viewModel: ZeroViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("ZeroWallet Digital Balance", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("₹${String.format("%.2f", balance)}", color = ZeroPrimary, fontSize = 28.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(vertical = 8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(500, 1000, 2000).forEach { amt ->
                    Button(
                        onClick = {
                            viewModel.addWalletFunds(amt.toDouble())
                            Toast.makeText(context, "Added ₹$amt to ZeroWallet!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+₹$amt", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// 8. REFER AND EARN MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferAndEarnModalSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Share, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(36.dp))
            Text("Invite Friends & Earn ₹200", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text("Share your code with foodies:", color = ZeroTextSecondary, fontSize = 12.sp)
            Surface(color = ZeroCardSecondary, shape = RoundedCornerShape(12.dp), modifier = Modifier.padding(vertical = 12.dp)) {
                Text("ZW-DILIP-99", color = ZeroPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
            Button(
                onClick = { Toast.makeText(context, "Referral code copied!", Toast.LENGTH_SHORT).show() },
                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
            ) {
                Text("Copy & Share Code", color = Color.White)
            }
        }
    }
}

// 9. PAYMENT METHODS MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsModalSheet(savedCards: List<String>, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Saved Payment Methods", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text("• Google Pay / PhonePe UPI (Default)", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("• HDFC Visa Credit Card •••• 4242", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            Text("• ZeroWallet Balance", color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

// 10. SAVED ADDRESSES MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedAddressesModalSheet(addresses: List<com.example.data.AddressEntity>, viewModel: ZeroViewModel, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Saved Addresses", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            if (addresses.isEmpty()) {
                Text("No saved addresses.", color = ZeroTextSecondary, fontSize = 13.sp)
            } else {
                addresses.forEach { addr ->
                    Card(colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(addr.type, color = ZeroPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(addr.addressLine, color = ZeroTextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// NOTIFICATIONS MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsModalSheet(notifications: List<com.example.viewmodel.NotificationItem>, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Live Notifications", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            if (notifications.isEmpty()) {
                Text("No new notifications.", color = ZeroTextSecondary, fontSize = 13.sp)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(notifications) { notif ->
                        Card(colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(notif.title, color = ZeroTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(notif.desc, color = ZeroTextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// BUDGET & COMPARE REUSABLE MODULE
@Composable
fun SmartBudgetAndCompareSection(
    restaurants: List<DineInRestaurantWrapper>,
    selectedBudgetLimit: Int,
    onBudgetSelected: (Int) -> Unit,
    compareRest1Id: String?,
    onCompareRest1Selected: (String?) -> Unit,
    compareRest2Id: String?,
    onCompareRest2Selected: (String?) -> Unit,
    onSelectRestaurant: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Budget Estimator Card
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Budget Optimizer", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(500, 1000, 1500, 2000, 3000).forEach { opt ->
                        val isSelected = selectedBudgetLimit == opt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ZeroPrimary else ZeroCardSecondary)
                                .clickable { onBudgetSelected(opt) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("₹$opt", color = if (isSelected) Color.White else ZeroTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val matches = restaurants.filter { it.priceForTwo <= selectedBudgetLimit }
                Text("Matching options under ₹$selectedBudgetLimit: ${matches.size}", color = ZeroTextSecondary, fontSize = 12.sp)
            }
        }

        // Side-by-Side Comparison Matrix Card
        Card(
            colors = CardDefaults.cardColors(containerColor = ZeroCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ZeroBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Side-by-Side Comparison Matrix", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Select restaurants to compare prices, wait times & ratings side-by-side.", color = ZeroTextSecondary, fontSize = 12.sp)
            }
        }
    }
}
