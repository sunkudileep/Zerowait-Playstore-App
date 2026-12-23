package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MenuItem
import com.example.data.Restaurant
import com.example.ui.motion.*
import com.example.ui.theme.*

// ==========================================
// 1. DISH / MENU ITEM CARD
// ==========================================
@Composable
fun DishCard(
    menuItem: MenuItem,
    onAddToCart: (MenuItem) -> Unit,
    modifier: Modifier = Modifier,
    onFavoriteToggle: (() -> Unit)? = null,
    isFavorite: Boolean = false
) {
    val haptics = rememberMotionHaptic()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ZeroCard,
        border = BorderStroke(1.dp, ZeroBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Veg / Non-Veg Indicator
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .border(
                                1.5.dp,
                                if (menuItem.isVeg) Color(0xFF10B981) else Color(0xFFEF4444),
                                RoundedCornerShape(3.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (menuItem.isVeg) Color(0xFF10B981) else Color(0xFFEF4444))
                        )
                    }

                    if (menuItem.isBestSeller) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Bestseller",
                                color = Color(0xFFD97706),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (menuItem.calories > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "🔥 ${menuItem.calories} kcal",
                            fontSize = 10.sp,
                            color = ZeroTextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = menuItem.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = ZeroTextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = menuItem.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ZeroTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₹${menuItem.price.toInt()}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = ZeroTextPrimary
                        )
                    )

                    if (menuItem.discount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val originalPrice = (menuItem.price * (1 + menuItem.discount / 100)).toInt()
                        Text(
                            text = "₹$originalPrice",
                            fontSize = 12.sp,
                            color = ZeroTextSecondary,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }

            // Image & Add Button
            Box(
                modifier = Modifier.size(100.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncImage(
                    model = menuItem.imageUrl,
                    contentDescription = menuItem.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ZeroPrimary,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .offset(y = 8.dp)
                        .height(32.dp)
                        .pressAnimation(pressedScale = 0.92f) {
                            haptics.click()
                            onAddToCart(menuItem)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ADD",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. NUTRITION CARD FOR HEALTHY MARKETPLACE
// ==========================================
@Composable
fun NutritionCard(
    title: String,
    calories: Int,
    proteinGrams: Int,
    carbsGrams: Int,
    fatGrams: Int,
    tags: List<String>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ZeroCard,
        border = BorderStroke(1.dp, ZeroBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ZeroTextPrimary
                    )
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "🌱 Healthy Choice",
                        color = Color(0xFF059669),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Macro breakdown grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                MacroItem(label = "Calories", value = "$calories", unit = "kcal", color = Color(0xFFF59E0B))
                MacroItem(label = "Protein", value = "${proteinGrams}g", unit = "P", color = Color(0xFF3B82F6))
                MacroItem(label = "Carbs", value = "${carbsGrams}g", unit = "C", color = Color(0xFF10B981))
                MacroItem(label = "Fat", value = "${fatGrams}g", unit = "F", color = Color(0xFFEF4444))
            }

            if (tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tags) { tag ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ZeroCardSecondary,
                            border = BorderStroke(1.dp, ZeroBorder)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ZeroTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroItem(
    label: String,
    value: String,
    unit: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = ZeroTextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

// ==========================================
// 3. DINING & TABLE RESERVATION CARD
// ==========================================
@Composable
fun DiningCard(
    restaurantName: String,
    imageUrl: String,
    rating: Double,
    availableTablesCount: Int,
    avgCostForTwo: Int,
    onReserveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberMotionHaptic()

    AnimatedCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onReserveClick,
        elevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = restaurantName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF10B981)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EventSeat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$availableTablesCount Tables Left",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = restaurantName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ZeroTextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "₹$avgCostForTwo for two • Fine Dining",
                    fontSize = 12.sp,
                    color = ZeroTextSecondary
                )
            }

            AnimatedButton(
                text = "Reserve",
                onClick = {
                    haptics.click()
                    onReserveClick()
                },
                variant = ButtonVariant.Primary,
                modifier = Modifier.height(36.dp)
            )
        }
    }
}

// ==========================================
// 4. AI RECOMMENDATION CAROUSEL CARD
// ==========================================
@Composable
fun AIRecommendationSection(
    promptText: String,
    onPromptClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberMotionHaptic()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ZeroCard,
        border = BorderStroke(1.dp, ZeroPrimary.copy(alpha = 0.3f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .animatedGlow(ZeroPrimary.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Companion",
                    tint = ZeroPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Smart Recommendation",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = ZeroTextPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = promptText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = ZeroTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                AnimatedButton(
                    text = "Explore AI Picks",
                    onClick = {
                        haptics.click()
                        onPromptClick(promptText)
                    },
                    variant = ButtonVariant.AI,
                    modifier = Modifier.height(36.dp)
                )
            }
        }
    }
}

// ==========================================
// 5. REUSABLE ADVANCED FILTER SHEET
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedFilterSheet(
    onDismiss: () -> Unit,
    onApplyFilters: (selectedCuisines: List<String>, isVegOnly: Boolean, isRating4Plus: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isVegOnly by remember { mutableStateOf(false) }
    var isRating4Plus by remember { mutableStateOf(true) }
    val selectedCuisines = remember { mutableStateListOf<String>() }

    val cuisinesList = listOf("North Indian", "South Indian", "Chinese", "Italian", "Burgers", "Healthy", "Desserts")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ZeroCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter & Sort",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = ZeroTextPrimary
                    )
                )

                TextButton(onClick = {
                    isVegOnly = false
                    isRating4Plus = false
                    selectedCuisines.clear()
                }) {
                    Text("Reset All", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Dietary Preference", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ZeroTextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedChip(
                    text = "Veg Only 🌱",
                    selected = isVegOnly,
                    onSelectedChange = { isVegOnly = it }
                )
                AnimatedChip(
                    text = "Rated 4.0+ ⭐",
                    selected = isRating4Plus,
                    onSelectedChange = { isRating4Plus = it }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Cuisines", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ZeroTextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cuisinesList) { cuisine ->
                    val isSelected = selectedCuisines.contains(cuisine)
                    AnimatedChip(
                        text = cuisine,
                        selected = isSelected,
                        onSelectedChange = {
                            if (isSelected) selectedCuisines.remove(cuisine) else selectedCuisines.add(cuisine)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedButton(
                text = "Apply Filters",
                onClick = {
                    onApplyFilters(selectedCuisines.toList(), isVegOnly, isRating4Plus)
                    onDismiss()
                },
                variant = ButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
