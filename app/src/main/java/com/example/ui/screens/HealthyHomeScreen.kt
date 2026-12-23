package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MenuItem
import com.example.data.Restaurant
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ==========================================
// DATA MODELS FOR HEALTHY MODE ECOSYSTEM
// ==========================================

data class HealthyCategory(
    val id: String,
    val name: String,
    val imageUrl: String
)

data class HealthyRestaurant(
    val id: String,
    val name: String,
    val coverImage: String,
    val logoUrl: String,
    val rating: Double,
    val reviewsCount: Int,
    val distance: Double,
    val eta: String,
    val healthScore: Int,
    val organicBadge: Boolean,
    val healthyCertified: Boolean,
    val priceRange: String,
    val isOpen: Boolean = true,
    val preOrderAvailable: Boolean = true,
    val dineInAvailable: Boolean = true,
    val isFavorite: Boolean = false
)

data class HealthyVendor(
    val id: String,
    val name: String,
    val type: String, // "Organic Farm", "Home Chef", "Meal Prep", "Smoothie Bar"
    val imageUrl: String,
    val address: String,
    val healthScore: Int
)

data class MacroNutrients(
    val calories: Int,
    val protein: Double, // g
    val carbs: Double, // g
    val fat: Double, // g
    val fiber: Double, // g
    val sugar: Double // g
)

data class MicroNutrients(
    val sodium: Double = 0.0, // mg
    val calcium: Double = 0.0, // mg
    val iron: Double = 0.0, // mg
    val potassium: Double = 0.0, // mg
    val vitA: Double = 0.0, // %
    val vitB: Double = 0.0, // %
    val vitC: Double = 0.0, // %
    val vitD: Double = 0.0, // %
    val vitE: Double = 0.0, // %
    val magnesium: Double = 0.0, // mg
    val zinc: Double = 0.0 // mg
)

data class HealthyMenuItem(
    val id: String,
    val restaurantId: String,
    val name: String,
    val price: Double,
    val imageUrl: String,
    val macros: MacroNutrients,
    val micros: MicroNutrients,
    val cookingMethod: String,
    val healthScore: Int,
    val isOrganic: Boolean,
    val isFresh: Boolean,
    val isHighProtein: Boolean,
    val ingredients: List<String>,
    val oilUsed: String,
    val prepTime: String,
    val chefNotes: String,
    val servings: String = "1 serving"
)

data class MealPlan(
    val id: String,
    val title: String,
    val duration: String, // "Weekly" or "Monthly"
    val imageUrl: String,
    val description: String,
    val price: Double,
    val type: String, // "Gym Plan", "Weight Loss", "Diabetic", "Heart Healthy"
    val isSubscribed: Boolean = false
)

data class HealthyChallenge(
    val id: String,
    val title: String,
    val target: String,
    val progress: Float, // 0.0 to 1.0
    val rewardPoints: Int,
    val badgeName: String,
    val type: String // "Streak", "Water", "Protein", "Fruit"
)

data class HealthyArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTime: String,
    val imageUrl: String,
    val content: String,
    val author: String
)

data class RotatingBanner(
    val id: String,
    val headline: String,
    val subHeadline: String,
    val imageUrl: String,
    val cta: String
)

data class ChatMessage(
    val message: String,
    val isUser: Boolean,
    val time: String = "Now",
    val recommendedDishId: String? = null
)

// ==========================================
// HEALTHY MODE HOMEPAGE MAIN COMPOSABLE
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthyHomeScreen(
    viewModel: ZeroViewModel,
    onNavigateToRestaurant: (String) -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Navigation and sub-tabs inside Healthy Mode
    var selectedSubTab by remember { mutableStateOf("Marketplace") }
    var selectedNutritionFilter by remember { mutableStateOf("All") }
    val healthyTabs = listOf("Marketplace", "Meal Plans", "Challenges", "Articles", "Wellness Map")

    // Database / Local State variables
    var showFoodDetailsItem by remember { mutableStateOf<HealthyMenuItem?>(null) }
    var showAiAssistant by remember { mutableStateOf(false) }
    var showMerchantPanel by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }

    // Dynamic filtering values
    var searchQuery by remember { mutableStateOf("") }
    var activeGoal by remember { mutableStateOf<String?>(null) }

    // Challenges logs state
    var loggedWaterCount by remember { mutableStateOf(4) } // 4 glasses out of 8
    var loggedVeggiesCount by remember { mutableStateOf(2) } // 2 portions out of 5
    var waterLoggedAnim by remember { mutableStateOf(false) }

    // Dynamic Filter State
    var filterCaloriesMax by remember { mutableStateOf<Float?>(null) }
    var filterProteinMin by remember { mutableStateOf<Float?>(null) }
    var filterOrganicOnly by remember { mutableStateOf(false) }
    var filterHighProteinOnly by remember { mutableStateOf(false) }
    var filterLowCarbOnly by remember { mutableStateOf(false) }
    var filterOilFreeOnly by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // --- Dynamic database seeding ---
    val bannersList = remember {
        listOf(
            RotatingBanner(
                id = "ban_1",
                headline = "Fresh Organic Meals",
                subHeadline = "100% farm-to-table organic macro salads",
                imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=800&auto=format&fit=crop&q=80",
                cta = "Explore Salads"
            ),
            RotatingBanner(
                id = "ban_2",
                headline = "Protein Rich Plates",
                subHeadline = "Custom curated keto & high-protein preps",
                imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800&auto=format&fit=crop&q=80",
                cta = "Fuel Up"
            ),
            RotatingBanner(
                id = "ban_3",
                headline = "Gym Meal Prep Experts",
                subHeadline = "Tailored macronutrients for muscle building",
                imageUrl = "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=800&auto=format&fit=crop&q=80",
                cta = "Order Prep"
            ),
            RotatingBanner(
                id = "ban_4",
                headline = "Antioxidant Rich Berry Bowls",
                subHeadline = "Fresh organic acai and multi-fruit bowls",
                imageUrl = "https://images.unsplash.com/photo-1511690656952-34342bb7c2f2?w=800&auto=format&fit=crop&q=80",
                cta = "Get Refresh"
            )
        )
    }

    // Rotating Banner Animation
    var currentBannerIndex by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentBannerIndex = (currentBannerIndex + 1) % bannersList.size
        }
    }

    val goalsList = listOf(
        "Weight Loss", "Muscle Gain", "Weight Gain", "Healthy Lifestyle",
        "Diabetes Care", "Heart Healthy", "Kids Nutrition", "Senior Nutrition", "Pregnancy Nutrition"
    )

    val categoriesList = remember {
        listOf(
            HealthyCategory("cat_h1", "Healthy Salads", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400&auto=format&fit=crop&q=80"),
            HealthyCategory("cat_h2", "Protein Meals", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&auto=format&fit=crop&q=80"),
            HealthyCategory("cat_h3", "Grilled Chicken", "https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=400&auto=format&fit=crop&q=80"),
            HealthyCategory("cat_h4", "Fresh Seafood", "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400&auto=format&fit=crop&q=80"),
            HealthyCategory("cat_h5", "Smoothies & Shakes", "https://images.unsplash.com/photo-1553530979-7ee52a2670c4?w=400&auto=format&fit=crop&q=80"),
            HealthyCategory("cat_h6", "Millet & Brown Rice", "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&auto=format&fit=crop&q=80")
        )
    }

    var healthyRestaurantsState = remember {
        mutableStateListOf(
            HealthyRestaurant(
                id = "h_rest_1",
                name = "Vitality Bowl Cafe",
                coverImage = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop&q=80",
                logoUrl = "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=100&auto=format&fit=crop&q=80",
                rating = 4.8,
                reviewsCount = 420,
                distance = 1.2,
                eta = "15-20 mins",
                healthScore = 98,
                organicBadge = true,
                healthyCertified = true,
                priceRange = "₹₹"
            ),
            HealthyRestaurant(
                id = "h_rest_2",
                name = "Protein Craft Kitchen",
                coverImage = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600&auto=format&fit=crop&q=80",
                logoUrl = "https://images.unsplash.com/photo-1502086223501-7ea6ecd79368?w=100&auto=format&fit=crop&q=80",
                rating = 4.7,
                reviewsCount = 890,
                distance = 2.4,
                eta = "20-25 mins",
                healthScore = 95,
                organicBadge = false,
                healthyCertified = true,
                priceRange = "₹₹₹"
            ),
            HealthyRestaurant(
                id = "h_rest_3",
                name = "The Organic Table",
                coverImage = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=600&auto=format&fit=crop&q=80",
                logoUrl = "https://images.unsplash.com/photo-1511690656952-34342bb7c2f2?w=100&auto=format&fit=crop&q=80",
                rating = 4.9,
                reviewsCount = 310,
                distance = 3.1,
                eta = "25-30 mins",
                healthScore = 99,
                organicBadge = true,
                healthyCertified = true,
                priceRange = "₹₹"
            ),
            HealthyRestaurant(
                id = "h_rest_4",
                name = "Lean Green Lab",
                coverImage = "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=600&auto=format&fit=crop&q=80",
                logoUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=100&auto=format&fit=crop&q=80",
                rating = 4.6,
                reviewsCount = 215,
                distance = 0.8,
                eta = "10-15 mins",
                healthScore = 94,
                organicBadge = false,
                healthyCertified = true,
                priceRange = "₹"
            )
        )
    }

    val vendorsList = remember {
        listOf(
            HealthyVendor("ven_1", "Green Earth Organic Farm", "Organic Farm", "https://images.unsplash.com/photo-1500937386664-56d1dfef3854?w=400", "Shamshabad, Hyderabad", 100),
            HealthyVendor("ven_2", "NutriJuice Cloud Kitchen", "Smoothie Bar", "https://images.unsplash.com/photo-1553530979-7ee52a2670c4?w=400", "Jubilee Hills, Hyderabad", 96),
            HealthyVendor("ven_3", "Chef Dev's Keto Kitchen", "Home Chef", "https://images.unsplash.com/photo-1556910103-1c02745aae4d?w=400", "Gachibowli, Hyderabad", 98),
            HealthyVendor("ven_4", "Healthy Tiffins", "Meal Prep", "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=400", "Madhapur, Hyderabad", 95)
        )
    }

    var healthyMenuItemsState = remember {
        mutableStateListOf(
            HealthyMenuItem(
                id = "hm_1",
                restaurantId = "h_rest_1",
                name = "Avocado Quinoa Salad",
                price = 320.0,
                imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600",
                macros = MacroNutrients(340, 12.5, 28.0, 18.0, 9.5, 3.0),
                micros = MicroNutrients(240.0, 80.0, 3.2, 450.0, 15.0, 10.0, 45.0, 10.0, 20.0, 60.0, 2.1),
                cookingMethod = "Freshly Tossed, Raw Organic Components",
                healthScore = 98,
                isOrganic = true,
                isFresh = true,
                isHighProtein = false,
                ingredients = listOf("Organic Avocado", "Royal White Quinoa", "Fresh Baby Spinach", "Cherry Tomatoes", "Cucumber", "Organic Extra Virgin Olive Oil Dressing"),
                oilUsed = "Extra Virgin Olive Oil",
                prepTime = "8 mins",
                chefNotes = "Completely organic ingredients sourced from local Green Earth Farm. Excellent for fiber and healthy monounsaturated fats."
            ),
            HealthyMenuItem(
                id = "hm_2",
                restaurantId = "h_rest_2",
                name = "Herb Baked Salmon Meal Prep",
                price = 450.0,
                imageUrl = "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=600",
                macros = MacroNutrients(480, 38.5, 12.0, 22.0, 4.0, 1.0),
                micros = MicroNutrients(310.0, 120.0, 2.8, 620.0, 10.0, 25.0, 15.0, 80.0, 40.0, 90.0, 4.5),
                cookingMethod = "Slow-baked in parchment",
                healthScore = 96,
                isOrganic = false,
                isFresh = true,
                isHighProtein = true,
                ingredients = listOf("Atlantic Salmon", "Asparagus spears", "Broccoli florets", "Lemon zest", "Fresh dill", "Extra virgin olive oil splash"),
                oilUsed = "Minimal Cold Pressed Extra Virgin Olive Oil",
                prepTime = "15 mins",
                chefNotes = "Slow baked at high humidity to lock in valuable Omega-3 fatty acids. Served with nutrient-dense asparagus."
            ),
            HealthyMenuItem(
                id = "hm_3",
                restaurantId = "h_rest_2",
                name = "High-Protein Chicken & Broccoli",
                price = 299.0,
                imageUrl = "https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=600",
                macros = MacroNutrients(380, 42.0, 14.0, 8.5, 5.0, 1.5),
                micros = MicroNutrients(180.0, 60.0, 2.1, 510.0, 5.0, 8.0, 80.0, 10.0, 15.0, 40.0, 3.2),
                cookingMethod = "Steam Grilled",
                healthScore = 95,
                isOrganic = false,
                isFresh = true,
                isHighProtein = true,
                ingredients = listOf("Hormone-free Double Chicken Breast", "Sautéed Broccoli", "Toasted Sesame Seeds", "Aromatic Herb Dusting"),
                oilUsed = "Air-sprayed Sesame Oil",
                prepTime = "12 mins",
                chefNotes = "An absolute fitness benchmark. High biological value protein with virtually zero processed sugars."
            ),
            HealthyMenuItem(
                id = "hm_4",
                restaurantId = "h_rest_3",
                name = "Açai Hemp Seed Berry Bowl",
                price = 350.0,
                imageUrl = "https://images.unsplash.com/photo-1511690656952-34342bb7c2f2?w=600",
                macros = MacroNutrients(290, 8.5, 42.0, 11.0, 8.0, 14.0),
                micros = MicroNutrients(15.0, 40.0, 4.5, 390.0, 40.0, 20.0, 120.0, 5.0, 35.0, 50.0, 1.8),
                cookingMethod = "Chilled Puree, Fresh Toppings",
                healthScore = 94,
                isOrganic = true,
                isFresh = true,
                isHighProtein = false,
                ingredients = listOf("Pure Organic Açai Berry pulp", "Unsweetened Almond Milk", "Organic Blueberries", "Toasted Hemp Seeds", "Chia Seeds"),
                oilUsed = "No Added Oils",
                prepTime = "6 mins",
                chefNotes = "Loaded with powerful anthocyanin antioxidants. Raw hemp seeds provide a complete vegetarian protein profile."
            ),
            HealthyMenuItem(
                id = "hm_5",
                restaurantId = "h_rest_4",
                name = "Brown Rice & Millet Power Bowl",
                price = 260.0,
                imageUrl = "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=600",
                macros = MacroNutrients(360, 14.0, 54.0, 6.0, 7.5, 2.0),
                micros = MicroNutrients(110.0, 90.0, 3.8, 480.0, 10.0, 15.0, 30.0, 10.0, 25.0, 70.0, 2.9),
                cookingMethod = "Pressure Cooked Grain Fusion",
                healthScore = 92,
                isOrganic = true,
                isFresh = true,
                isHighProtein = false,
                ingredients = listOf("Sorghum Millet", "Organic Brown Rice", "Steamed Green Peas", "Mung Bean Sprouts", "Himalayan Pink Salt"),
                oilUsed = "Cold Pressed Mustard Oil",
                prepTime = "10 mins",
                chefNotes = "High complex carbohydrate layout designed for sustained glycogen release and insulin control."
            )
        )
    }

    // Filter logic
    val filteredMenuItems = remember(
        searchQuery, activeGoal, filterCaloriesMax, filterProteinMin,
        filterOrganicOnly, filterHighProteinOnly, filterLowCarbOnly, filterOilFreeOnly,
        healthyMenuItemsState.size, selectedNutritionFilter
    ) {
        healthyMenuItemsState.filter { item ->
            // Search match
            val matchesSearch = if (searchQuery.isBlank()) true else {
                item.name.contains(searchQuery, ignoreCase = true) ||
                        item.chefNotes.contains(searchQuery, ignoreCase = true) ||
                        item.cookingMethod.contains(searchQuery, ignoreCase = true) ||
                        item.ingredients.any { it.contains(searchQuery, ignoreCase = true) }
            }

            // Goal match mapping
            val matchesGoal = when (activeGoal) {
                "Weight Loss" -> item.macros.calories < 350
                "Muscle Gain" -> item.macros.protein >= 30
                "Weight Gain" -> item.macros.calories >= 450
                "Healthy Lifestyle" -> item.healthScore >= 95
                "Diabetes Care" -> item.macros.sugar <= 5.0 && item.macros.carbs <= 30.0
                "Heart Healthy" -> item.macros.fat <= 12.0 && item.micros.sodium <= 200.0
                else -> true
            }

            // Advanced filters match
            val matchesCal = if (filterCaloriesMax != null) item.macros.calories <= filterCaloriesMax!! else true
            val matchesProt = if (filterProteinMin != null) item.macros.protein >= filterProteinMin!! else true
            val matchesOrganic = if (filterOrganicOnly) item.isOrganic else true
            val matchesHighProt = if (filterHighProteinOnly) item.isHighProtein else true
            val matchesLowCarb = if (filterLowCarbOnly) item.macros.carbs <= 20.0 else true
            val matchesOilFree = if (filterOilFreeOnly) item.oilUsed.contains("No Added", ignoreCase = true) || item.oilUsed.contains("Oil Free", ignoreCase = true) else true

            // Nutrition filters match (Protein, Calories, Low Carb, Keto, Vegan, Vegetarian, Diabetic, High Fiber, Weight Loss, Muscle Gain)
            val matchesNutritionFilter = when (selectedNutritionFilter) {
                "Protein" -> item.macros.protein >= 25.0 || item.isHighProtein
                "Calories" -> item.macros.calories <= 350
                "Low Carb" -> item.macros.carbs <= 25.0
                "Keto" -> item.macros.carbs <= 15.0 && item.macros.fat >= 20.0
                "Vegan" -> item.ingredients.any { it.contains("Açai", ignoreCase = true) || it.contains("Seed", ignoreCase = true) || it.contains("Quinoa", ignoreCase = true) || it.contains("Vegan", ignoreCase = true) || it.contains("Tofu", ignoreCase = true) }
                "Vegetarian" -> !item.name.contains("Chicken", ignoreCase = true) && !item.name.contains("Salmon", ignoreCase = true) && !item.name.contains("Beef", ignoreCase = true)
                "Diabetic" -> item.macros.carbs <= 30.0 && item.macros.sugar <= 5.0
                "High Fiber" -> item.macros.fiber >= 5.0
                "Weight Loss" -> item.macros.calories <= 320
                "Muscle Gain" -> item.macros.protein >= 35.0
                else -> true
            }

            matchesSearch && matchesGoal && matchesCal && matchesProt && matchesOrganic && matchesHighProt && matchesLowCarb && matchesOilFree && matchesNutritionFilter
        }
    }

    val mealPlansList = remember {
        mutableStateListOf(
            MealPlan("mp_1", "Extreme Lean Muscle", "Monthly", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400", "Tailored high protein meal prep for hard gainer gym enthusiasts. Includes 2 high-protein prep containers daily.", 4500.0, "Muscle Building"),
            MealPlan("mp_2", "Keto Fat Shredder", "Weekly", "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400", "Ultra low-carb high healthy fat setup keeping your body in deep thermogenic ketosis.", 1500.0, "Weight Loss"),
            MealPlan("mp_3", "Heart Smart Lifestyle", "Monthly", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400", "Sodium-restricted, cholesterol-free plant-based macro meals loaded with antioxidants and phytosterols.", 3800.0, "Heart Healthy"),
            MealPlan("mp_4", "Glycemic Shield Care", "Weekly", "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=400", "Slow digesting complex millet grains keeping blood sugar levels stabilized throughout the day.", 1600.0, "Diabetes Care")
        )
    }

    val challengesList = remember {
        listOf(
            HealthyChallenge("ch_1", "Streak Master", "Log healthy dinners for 5 days in a row", 0.8f, 250, "Green Legend Badge", "Streak"),
            HealthyChallenge("ch_2", "Water Balance", "Drink at least 8 glasses of pure mineral water daily", loggedWaterCount / 8f, 100, "Aqua King Badge", "Water"),
            HealthyChallenge("ch_3", "Veggie Power", "Log 5 portions of organic fresh vegetables", loggedVeggiesCount / 5f, 150, "Chlorophyll Hero Badge", "Protein"),
            HealthyChallenge("ch_4", "Sugar Detox Challenge", "Keep added sugar to 0g for 3 consecutive days", 0.33f, 300, "Zero Glycation Beacon", "Fruit")
        )
    }

    val articlesList = remember {
        listOf(
            HealthyArticle("art_1", "Unveiling the Power of Cold-Pressed Oils", "Nutrition", "5 mins read", "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400", "Modern commercial oils are highly processed with hexane extraction. Cold-pressing maintains double-bonded monounsaturated structures intact, preventing systemic cellular inflammation...", "Dr. Elena Rostov"),
            HealthyArticle("art_2", "Sorghum and Millet: Ancestral Grains for Modern Glycemic Control", "Expert Advice", "7 mins read", "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400", "Millet and Sorghum contain complex branched amyloses that require significant enzymatic cracking. This prevents rapid post-prandial glycemic spikes, lowering the pancreatic workload...", "Prof. Marcus Vance"),
            HealthyArticle("art_3", "The Bioavailability of Vegetarian Proteins Explained", "Workout Nutrition", "4 mins read", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400", "While animal protein has a superior PDCAAS rating, blending white royal quinoa with hemp seeds creates a complete amino acid profile with exceptional intestinal digestibility...", "Coach Dev")
        )
    }

    // --- MAIN SCREEN SCAFFOLD LAYOUT ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZeroBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Premium Location Header with Back Button (from mockup)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
                            .background(ZeroCardSecondary, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ZeroTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Shapur Nagar",
                                color = ZeroTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown",
                                tint = ZeroTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Bonthapalle",
                            color = ZeroTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Day Toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ZeroCardSecondary)
                            .clickable {
                                isLightThemeActive = !isLightThemeActive
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isLightThemeActive) Icons.Default.WbSunny else Icons.Default.DarkMode,
                                contentDescription = "Theme Mode",
                                tint = Color(0xFFE5A93B),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isLightThemeActive) "DAY" else "NIGHT",
                                color = ZeroTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Notifications
                    IconButton(
                        onClick = { },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ZeroCardSecondary)
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = ZeroTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            // Notification red badge
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }

                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF16A34A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Sub Navigation Segmented Control Tabs
            ScrollableTabRow(
                selectedTabIndex = healthyTabs.indexOf(selectedSubTab),
                containerColor = ZeroCard,
                contentColor = ZeroPrimary,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[healthyTabs.indexOf(selectedSubTab)]),
                        color = ZeroPrimary,
                        height = 3.dp
                    )
                }
            ) {
                healthyTabs.forEach { tabName ->
                    Tab(
                        selected = selectedSubTab == tabName,
                        onClick = { selectedSubTab = tabName },
                        text = {
                            Text(
                                text = tabName,
                                fontSize = 14.sp,
                                fontWeight = if (selectedSubTab == tabName) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            // Tab Content Router
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedSubTab) {
                    "Marketplace" -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            // 1. Premium Healthy Mode Hero Banner (from mockup image)
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .padding(horizontal = 16.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color(0xFF022E22), // Deep Forest Green from mockup
                                                        Color(0xFF0F5A47)  // Emerald Forest Gradient
                                                    )
                                                )
                                            )
                                    ) {
                                        // Left content Column
                                        Column(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(180.dp)
                                                .padding(start = 20.dp, top = 20.dp, bottom = 20.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Healthy Mode",
                                                    color = Color.White,
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.5.sp
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Good food. Better you.",
                                                    color = Color(0xFFA3E635), // Vibrant light lime green from mockup
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // Explore button
                                            Box(
                                                modifier = Modifier
                                                    .border(1.5.dp, Color.White, RoundedCornerShape(20.dp))
                                                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                                                    .clickable { }
                                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "Explore Healthy",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Right overlapping image (Round Plate of salad from mockup)
                                        Box(
                                            modifier = Modifier
                                                .size(180.dp)
                                                .align(Alignment.CenterEnd)
                                                .offset(x = 20.dp)
                                        ) {
                                            Card(
                                                modifier = Modifier.fillMaxSize(),
                                                shape = CircleShape,
                                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                                            ) {
                                                AsyncImage(
                                                    model = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500",
                                                    contentDescription = "Healthy Meal",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Large Premium Search Bar
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = {
                                            Text(
                                                "Search healthy meals...",
                                                color = ZeroTextSecondary.copy(alpha = 0.6f),
                                                fontSize = 14.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Search",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { /* simulated voice search */ }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Mic,
                                                        contentDescription = "Voice Search",
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                IconButton(onClick = { showFilterSheet = true }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Tune,
                                                        contentDescription = "Filters",
                                                        tint = ZeroPrimary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(2.dp, RoundedCornerShape(24.dp)),
                                        shape = RoundedCornerShape(24.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = ZeroCard,
                                            unfocusedContainerColor = ZeroCard,
                                            focusedBorderColor = ZeroPrimary,
                                            unfocusedBorderColor = ZeroBorder
                                        ),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
                                    )
                                }
                            }

                            // 3. Nutrition Filters Row (from mockup)
                            item {
                                Spacer(modifier = Modifier.height(14.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val filters = listOf(
                                        "All", "Protein", "Calories", "Low Carb", "Keto", 
                                        "Vegan", "Vegetarian", "Diabetic", "High Fiber", 
                                        "Weight Loss", "Muscle Gain"
                                    )
                                    items(filters) { f ->
                                        val isSelected = selectedNutritionFilter == f
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(
                                                    if (isSelected) Color(0xFF16A34A) else ZeroCardSecondary
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) Color.Transparent else ZeroBorder,
                                                    shape = RoundedCornerShape(20.dp)
                                                )
                                                .clickable {
                                                    selectedNutritionFilter = f
                                                }
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = f,
                                                color = if (isSelected) Color.White else ZeroTextPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }

                            // Smart Macro Calculator Component (Interactive!)
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                var calcWeight by remember { mutableStateOf(70f) }
                                var calcGoal by remember { mutableStateOf("Lose Weight") }

                                // Interactive Calculation
                                val calCalories = when (calcGoal) {
                                    "Lose Weight" -> (calcWeight * 22f).toInt()
                                    "Gain Muscle" -> (calcWeight * 28f).toInt()
                                    else -> (calcWeight * 24f).toInt()
                                }
                                val calProtein = when (calcGoal) {
                                    "Lose Weight" -> (calcWeight * 1.8f).toInt()
                                    "Gain Muscle" -> (calcWeight * 2.2f).toInt()
                                    else -> (calcWeight * 1.5f).toInt()
                                }
                                val calCarbs = when (calcGoal) {
                                    "Lose Weight" -> (calcWeight * 2.0f).toInt()
                                    "Gain Muscle" -> (calcWeight * 4.0f).toInt()
                                    else -> (calcWeight * 3.0f).toInt()
                                }
                                val calFat = when (calcGoal) {
                                    "Lose Weight" -> (calcWeight * 0.7f).toInt()
                                    "Gain Muscle" -> (calcWeight * 0.9f).toInt()
                                    else -> (calcWeight * 0.8f).toInt()
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                    border = BorderStroke(1.5.dp, ZeroPrimary.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Calculate,
                                                    contentDescription = "Calculator",
                                                    tint = Color(0xFF16A34A),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Smart Macro Calculator",
                                                    color = ZeroTextPrimary,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                            Card(
                                                shape = RoundedCornerShape(8.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFF16A34A).copy(alpha = 0.15f))
                                            ) {
                                                Text(
                                                    "LIVE CALC",
                                                    color = Color(0xFF16A34A),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Goal selection row
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            listOf("Lose Weight", "Gain Muscle", "Stay Fit").forEach { goal ->
                                                val isGoalSel = calcGoal == goal
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (isGoalSel) Color(0xFF16A34A) else ZeroCardSecondary
                                                        )
                                                        .clickable { calcGoal = goal }
                                                        .padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        goal,
                                                        color = if (isGoalSel) Color.White else ZeroTextPrimary,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Weight slider row
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "Your Weight: ${calcWeight.toInt()} kg",
                                                color = ZeroTextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Slider(
                                            value = calcWeight,
                                            onValueChange = { calcWeight = it },
                                            valueRange = 40f..120f,
                                            colors = SliderDefaults.colors(
                                                activeTrackColor = Color(0xFF16A34A),
                                                thumbColor = Color(0xFF16A34A)
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Results row with progress bars
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            listOf(
                                                Triple("🔥 Calories", "$calCalories kcal", Color(0xFFF97316)),
                                                Triple("🍗 Protein", "${calProtein}g", Color(0xFF3B82F6)),
                                                Triple("🍞 Carbs", "${calCarbs}g", Color(0xFFF59E0B)),
                                                Triple("🥑 Fat", "${calFat}g", Color(0xFF10B981))
                                            ).forEach { (label, value, color) ->
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(ZeroCardSecondary, RoundedCornerShape(14.dp))
                                                        .padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(label, color = ZeroTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Goal Selector Cards
                            item {
                                Spacer(modifier = Modifier.height(20.dp))
                                Column {
                                    Text(
                                        text = "Target Nutrition Goals",
                                        color = ZeroTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp)
                                    ) {
                                        items(goalsList) { goal ->
                                            val isSelected = activeGoal == goal
                                            Card(
                                                modifier = Modifier
                                                    .width(140.dp)
                                                    .height(85.dp)
                                                    .clickable {
                                                        activeGoal = if (isSelected) null else goal
                                                    },
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(
                                                    2.dp,
                                                    if (isSelected) ZeroPrimary else Color.Transparent
                                                ),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    // High-quality background based on goals
                                                    val goalImg = when (goal) {
                                                        "Weight Loss" -> "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=200"
                                                        "Muscle Gain" -> "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=200"
                                                        "Weight Gain" -> "https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=200"
                                                        "Diabetes Care" -> "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=200"
                                                        else -> "https://images.unsplash.com/photo-1511690656952-34342bb7c2f2?w=200"
                                                    }

                                                    AsyncImage(
                                                        model = goalImg,
                                                        contentDescription = goal,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color.Black.copy(alpha = 0.5f))
                                                    )
                                                    Text(
                                                        text = goal,
                                                        color = Color.White,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier
                                                            .align(Alignment.Center)
                                                            .padding(8.dp),
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Healthy Categories
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Column {
                                    Text(
                                        text = "Clean Categories",
                                        color = ZeroTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp)
                                    ) {
                                        items(categoriesList) { cat ->
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.clickable {
                                                    searchQuery = cat.name.replace("Healthy ", "").replace(" & Shakes", "")
                                                }
                                            ) {
                                                Card(
                                                    modifier = Modifier.size(72.dp),
                                                    shape = CircleShape,
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                                ) {
                                                    AsyncImage(
                                                        model = cat.imageUrl,
                                                        contentDescription = cat.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = cat.name,
                                                    color = ZeroTextPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.width(80.dp),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Featured Healthy Restaurants
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Column {
                                    Text(
                                        text = "Certified Healthy Kitchens",
                                        color = ZeroTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp)
                                    ) {
                                        items(healthyRestaurantsState, key = { it.id }) { rest ->
                                            Card(
                                                modifier = Modifier
                                                    .width(280.dp)
                                                    .height(220.dp)
                                                    .clickable { onNavigateToRestaurant(rest.id) },
                                                shape = RoundedCornerShape(24.dp),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                                colors = CardDefaults.cardColors(containerColor = ZeroCard)
                                            ) {
                                                Column(modifier = Modifier.fillMaxSize()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(120.dp)
                                                    ) {
                                                        AsyncImage(
                                                            model = rest.coverImage,
                                                            contentDescription = rest.name,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )

                                                        // Health Score Badge
                                                        Card(
                                                            shape = RoundedCornerShape(12.dp),
                                                            colors = CardDefaults.cardColors(containerColor = ZeroPrimary),
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(10.dp)
                                                        ) {
                                                            Text(
                                                                text = "Score: ${rest.healthScore}",
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                            )
                                                        }

                                                        // Organic Badge
                                                        if (rest.organicBadge) {
                                                            Card(
                                                                shape = RoundedCornerShape(12.dp),
                                                                colors = CardDefaults.cardColors(containerColor = AppColors.Success),
                                                                modifier = Modifier
                                                                    .align(Alignment.TopStart)
                                                                    .padding(10.dp)
                                                            ) {
                                                                Text(
                                                                    text = "100% Organic",
                                                                    color = Color.White,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 11.sp,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                                )
                                                            }
                                                        }
                                                    }

                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Text(
                                                            text = rest.name,
                                                            color = ZeroTextPrimary,
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Star,
                                                                    contentDescription = "Rating",
                                                                    tint = AppColors.RatingStars,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text(
                                                                    text = "${rest.rating} (${rest.reviewsCount})",
                                                                    color = ZeroTextSecondary,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                            Text(
                                                                text = "${rest.distance} km • ${rest.eta}",
                                                                color = ZeroTextSecondary,
                                                                fontSize = 12.sp,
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

                            // 6. Local Healthy Vendors Section
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Column {
                                    Text(
                                        text = "Verified Local Farms & Chefs",
                                        color = ZeroTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp)
                                    ) {
                                        items(vendorsList) { ven ->
                                            Card(
                                                modifier = Modifier
                                                    .width(220.dp)
                                                    .height(170.dp),
                                                shape = RoundedCornerShape(20.dp),
                                                colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    AsyncImage(
                                                        model = ven.imageUrl,
                                                        contentDescription = ven.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(
                                                                Brush.verticalGradient(
                                                                    listOf(
                                                                        Color.Transparent,
                                                                        Color.Black.copy(alpha = 0.85f)
                                                                    )
                                                                )
                                                            )
                                                    )

                                                    Column(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomStart)
                                                            .padding(12.dp)
                                                    ) {
                                                        Text(
                                                            text = ven.name,
                                                            color = Color.White,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${ven.type} • ${ven.address}",
                                                            color = Color.White.copy(alpha = 0.8f),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }

                                                    // Badge
                                                    Card(
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = CardDefaults.cardColors(containerColor = ZeroPrimary),
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "Trust: ${ven.healthScore}%",
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.sp,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 7. Featured Healthy Foods Grid
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Macronutrient Perfect Dishes",
                                    color = ZeroTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            items(filteredMenuItems, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .clickable { showFoodDetailsItem = item },
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                    border = BorderStroke(1.dp, ZeroBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left Image Column (mockup layout)
                                        Box(
                                            modifier = Modifier
                                                .size(110.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                        ) {
                                            AsyncImage(
                                                model = item.imageUrl,
                                                contentDescription = item.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            // Score Overlay (mockup detail)
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(Color(0xFF16A34A).copy(alpha = 0.9f))
                                                    .padding(vertical = 3.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Score: ${item.healthScore}",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }

                                            // Organic/Fresh Badge
                                            if (item.isOrganic) {
                                                Card(
                                                    shape = RoundedCornerShape(6.dp),
                                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFA3E635)),
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(4.dp)
                                                ) {
                                                    Text(
                                                        "ORGANIC",
                                                        color = Color(0xFF022E22),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        // Right Content Column
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = item.name,
                                                    color = ZeroTextPrimary,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }

                                            // Restaurant name (from mockup specification)
                                            Text(
                                                text = when (item.restaurantId) {
                                                    "h_rest_1" -> "Vitality Bowl Cafe"
                                                    "h_rest_2" -> "Protein Craft Kitchen"
                                                    "h_rest_3" -> "The Organic Table"
                                                    "h_rest_4" -> "Lean Green Lab"
                                                    else -> "Vitality Bowl Cafe"
                                                },
                                                color = Color(0xFF16A34A),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Spacer(modifier = Modifier.height(2.dp))

                                            // Prep time & cooking method
                                            Text(
                                                text = "⏱️ ${item.prepTime} • ${item.cookingMethod}",
                                                color = ZeroTextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            // Macros Display
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                MacroBadge("🔥 Cal", "${item.macros.calories}")
                                                MacroBadge("🍗 Prot", "${item.macros.protein}g")
                                                MacroBadge("🍞 Carb", "${item.macros.carbs}g")
                                                MacroBadge("🥑 Fat", "${item.macros.fat}g")
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "₹${item.price.toInt()}",
                                                    color = ZeroTextPrimary,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )

                                                Button(
                                                    onClick = {
                                                        val convertedItem = MenuItem(
                                                            id = item.id,
                                                            restaurantId = item.restaurantId,
                                                            name = item.name,
                                                            description = item.chefNotes,
                                                            price = item.price,
                                                            imageUrl = item.imageUrl,
                                                            isVeg = true,
                                                            calories = item.macros.calories
                                                        )
                                                        val parentRest = viewModel.catalogRestaurants.find { it.id == item.restaurantId } ?: Restaurant(
                                                            id = item.restaurantId,
                                                            name = when (item.restaurantId) {
                                                                "h_rest_1" -> "Vitality Bowl Cafe"
                                                                "h_rest_2" -> "Protein Craft Kitchen"
                                                                "h_rest_3" -> "The Organic Table"
                                                                "h_rest_4" -> "Lean Green Lab"
                                                                else -> "Vitality Bowl Cafe"
                                                            },
                                                            imageUrl = item.imageUrl,
                                                            logoUrl = "",
                                                            cuisine = "Healthy Choices",
                                                            rating = 4.8,
                                                            reviewsCount = 100,
                                                            distance = 1.0,
                                                            eta = "20 mins",
                                                            prepTime = "15 mins",
                                                            deliveryFee = 20.0,
                                                            discountText = "",
                                                            isPremium = false,
                                                            isFastDelivery = true,
                                                            latitude = 12.9,
                                                            longitude = 77.6
                                                        )
                                                        viewModel.addToCart(convertedItem, parentRest)
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = "Add",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Add", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Meal Plans" -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 90.dp, top = 16.dp)
                        ) {
                            item {
                                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(
                                        "Macronutrient-Tailored Subscriptions",
                                        color = ZeroTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Let our organic certified chefs prepare, measure, and deliver your daily macro-targets directly to your doorstep.",
                                        color = ZeroTextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }

                            items(mealPlansList) { plan ->
                                var isSubscribed by remember { mutableStateOf(plan.isSubscribed) }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp)
                                        ) {
                                            AsyncImage(
                                                model = plan.imageUrl,
                                                contentDescription = plan.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.45f))
                                            )
                                            Text(
                                                text = plan.type.uppercase(),
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(16.dp)
                                                    .background(ZeroPrimary, RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                            Text(
                                                text = plan.duration,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(16.dp)
                                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = plan.title,
                                                color = ZeroTextPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = plan.description,
                                                color = ZeroTextSecondary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "₹${plan.price} / ${plan.duration.lowercase()}",
                                                    color = ZeroPrimary,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )

                                                Button(
                                                    onClick = { isSubscribed = !isSubscribed },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isSubscribed) AppColors.Success else ZeroPrimary
                                                    ),
                                                    shape = RoundedCornerShape(16.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isSubscribed) Icons.Default.Check else Icons.Default.CalendarToday,
                                                        contentDescription = "Subscribe",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isSubscribed) "Active Plan" else "Subscribe Now",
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

                    "Challenges" -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 90.dp, top = 16.dp)
                        ) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .border(2.dp, ZeroPrimary.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            "Hydration & Longevity Trackers",
                                            color = ZeroTextPrimary,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Log water intake and veggie targets dynamically. Complete trackers to earn loyalty points and real discounts.",
                                            color = ZeroTextSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(modifier = Modifier.height(20.dp))

                                        // Water Tracker Interactive Row
                                        Text(
                                            "Daily Hydration: $loggedWaterCount / 8 Glasses",
                                            color = ZeroTextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            for (i in 1..8) {
                                                val isFilled = i <= loggedWaterCount
                                                IconButton(
                                                    onClick = {
                                                        loggedWaterCount = if (loggedWaterCount == i) i - 1 else i
                                                    },
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .background(
                                                            if (isFilled) ZeroPrimary else ZeroCardSecondary,
                                                            CircleShape
                                                        )
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.WaterDrop,
                                                        contentDescription = "Water",
                                                        tint = if (isFilled) Color.White else ZeroPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Veggies Tracker Interactive
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    "Daily Veggie Target: $loggedVeggiesCount / 5 portions",
                                                    color = ZeroTextPrimary,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "Click + to log one organic green portion",
                                                    color = ZeroTextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { if (loggedVeggiesCount > 0) loggedVeggiesCount-- },
                                                    modifier = Modifier.background(ZeroCardSecondary, CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Remove, "Less", tint = ZeroPrimary)
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    "$loggedVeggiesCount",
                                                    color = ZeroTextPrimary,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                IconButton(
                                                    onClick = { if (loggedVeggiesCount < 5) loggedVeggiesCount++ },
                                                    modifier = Modifier.background(ZeroPrimary, CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Add, "More", tint = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    "Active Bio-Challenges",
                                    color = ZeroTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            items(challengesList) { challenge ->
                                val progress = when (challenge.type) {
                                    "Water" -> loggedWaterCount / 8f
                                    "Protein" -> loggedVeggiesCount / 5f
                                    else -> challenge.progress
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(ZeroPrimary.copy(alpha = 0.15f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (challenge.type) {
                                                    "Water" -> Icons.Default.WaterDrop
                                                    "Protein" -> Icons.Default.Eco
                                                    "Streak" -> Icons.Default.LocalFireDepartment
                                                    else -> Icons.Default.Star
                                                },
                                                contentDescription = challenge.title,
                                                tint = ZeroPrimary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = challenge.title,
                                                color = ZeroTextPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = challenge.target,
                                                color = ZeroTextSecondary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = ZeroPrimary,
                                                trackColor = ZeroBorder.copy(alpha = 0.3f),
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "+${challenge.rewardPoints} pts",
                                                color = ZeroPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = challenge.badgeName.split(" ").first(),
                                                color = ZeroTextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Articles" -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 90.dp, top = 16.dp)
                        ) {
                            items(articlesList) { article ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                        ) {
                                            AsyncImage(
                                                model = article.imageUrl,
                                                contentDescription = article.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.4f))
                                            )
                                            Text(
                                                text = article.category.uppercase(),
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(16.dp)
                                                    .background(ZeroPrimary, RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                            Text(
                                                text = article.readTime,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(16.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = article.title,
                                                color = ZeroTextPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Written by ${article.author}",
                                                color = ZeroPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = article.content,
                                                color = ZeroTextSecondary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Wellness Map" -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Custom Vector Simulation Map
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val canvasWidth = size.width
                                val canvasHeight = size.height

                                // Draw abstract grid routes (roads)
                                drawRect(
                                    color = Color(0xFFE2E8F0),
                                    size = size
                                )

                                // Road 1
                                drawLine(
                                    color = Color.White,
                                    start = androidx.compose.ui.geometry.Offset(0f, canvasHeight * 0.3f),
                                    end = androidx.compose.ui.geometry.Offset(canvasWidth, canvasHeight * 0.3f),
                                    strokeWidth = 40f
                                )

                                // Road 2
                                drawLine(
                                    color = Color.White,
                                    start = androidx.compose.ui.geometry.Offset(canvasWidth * 0.5f, 0f),
                                    end = androidx.compose.ui.geometry.Offset(canvasWidth * 0.5f, canvasHeight),
                                    strokeWidth = 40f
                                )

                                // Green Belt / Park
                                drawCircle(
                                    color = Color(0xFFDCFCE7),
                                    radius = 150f,
                                    center = androidx.compose.ui.geometry.Offset(canvasWidth * 0.25f, canvasHeight * 0.65f)
                                )
                            }

                            // Interactive Pins
                            val pinLocations = listOf(
                                Triple("Green Earth Organic Farm", 0.25f, 0.45f),
                                Triple("Vitality Bowl Cafe", 0.52f, 0.28f),
                                Triple("Protein Craft Kitchen", 0.48f, 0.62f),
                                Triple("NutriJuice Smoothie Bar", 0.75f, 0.32f)
                            )

                            var activePinName by remember { mutableStateOf<String?>(null) }

                            pinLocations.forEach { (name, rX, rY) ->
                                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                    val x = maxWidth * rX
                                    val y = maxHeight * rY

                                    Box(
                                        modifier = Modifier
                                            .offset(x = x, y = y)
                                            .size(44.dp)
                                            .background(ZeroPrimary, CircleShape)
                                            .border(2.dp, Color.White, CircleShape)
                                            .clickable { activePinName = name },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = name,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            // Active pin overlay card
                            if (activePinName != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 100.dp, start = 16.dp, end = 16.dp)
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(containerColor = ZeroCard),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(60.dp)
                                                    .background(ZeroPrimary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Spa,
                                                    contentDescription = "Pin",
                                                    tint = ZeroPrimary,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = activePinName ?: "",
                                                    color = ZeroTextPrimary,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Verified Healthy Vendor • Hydrabad",
                                                    color = ZeroTextSecondary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            IconButton(onClick = { activePinName = null }) {
                                                Icon(Icons.Default.Close, "Close", tint = ZeroPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- FLOATING AI ASSISTANT TRIGGERS ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 100.dp)
        ) {
            FloatingActionButton(
                onClick = { showAiAssistant = true },
                containerColor = ZeroPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Assistant",
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // --- AI ASSISTANT SHEET DIALOG ---
        if (showAiAssistant) {
            var chatInputText by remember { mutableStateOf("") }
            val chatHistory = remember {
                mutableStateListOf(
                    ChatMessage("Welcome to ZeroWait AI Nutrition Companion! Ask me anything regarding your dietary targets, macros, or calorie goals.", false),
                    ChatMessage("Recommend protein lunch under ₹300", true),
                    ChatMessage("I found Protein Craft's High-Protein Chicken & Broccoli. It is loaded with 42g of high biological protein and cooked with air-sprayed sesame oil for only ₹299!", false, recommendedDishId = "hm_3")
                )
            }

            AlertDialog(
                onDismissRequest = { showAiAssistant = false },
                confirmButton = {},
                dismissButton = {},
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, "AI", tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Nutrition Assistant", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
                        }
                        IconButton(onClick = { showAiAssistant = false }) {
                            Icon(Icons.Default.Close, "Close", tint = ZeroPrimary)
                        }
                    }
                },
                text = {
                    Column(modifier = Modifier.height(350.dp)) {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(chatHistory) { msg ->
                                val alignment = if (msg.isUser) Alignment.End else Alignment.Start
                                val cardBg = if (msg.isUser) ZeroPrimary else ZeroCardSecondary
                                val textCol = if (msg.isUser) Color.White else ZeroTextPrimary

                                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardBg),
                                        modifier = Modifier.widthIn(max = 240.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(msg.message, color = textCol, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                                            // Inline Add button if recommended dish matches
                                            if (msg.recommendedDishId != null) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                val suggestedDish = healthyMenuItemsState.find { it.id == msg.recommendedDishId }
                                                if (suggestedDish != null) {
                                                    Button(
                                                        onClick = {
                                                            val convertedItem = MenuItem(
                                                                id = suggestedDish.id,
                                                                restaurantId = suggestedDish.restaurantId,
                                                                name = suggestedDish.name,
                                                                description = suggestedDish.chefNotes,
                                                                price = suggestedDish.price,
                                                                imageUrl = suggestedDish.imageUrl,
                                                                isVeg = true,
                                                                calories = suggestedDish.macros.calories
                                                            )
                                                            val parentRest = Restaurant(
                                                                id = suggestedDish.restaurantId,
                                                                name = when (suggestedDish.restaurantId) {
                                                                    "h_rest_1" -> "Vitality Bowl Cafe"
                                                                    "h_rest_2" -> "Protein Craft Kitchen"
                                                                    "h_rest_3" -> "The Organic Table"
                                                                    "h_rest_4" -> "Lean Green Lab"
                                                                    else -> "Protein Craft Kitchen"
                                                                },
                                                                imageUrl = suggestedDish.imageUrl,
                                                                logoUrl = "",
                                                                cuisine = "Healthy Choices",
                                                                rating = 4.7,
                                                                reviewsCount = 100,
                                                                distance = 1.0,
                                                                eta = "20 mins",
                                                                prepTime = "15 mins",
                                                                deliveryFee = 20.0,
                                                                discountText = "",
                                                                isPremium = false,
                                                                isFastDelivery = true,
                                                                latitude = 12.9,
                                                                longitude = 77.6
                                                            )
                                                            viewModel.addToCart(convertedItem, parentRest)
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Add suggested to Cart", color = ZeroPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Chat Input Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = chatInputText,
                                onValueChange = { chatInputText = it },
                                placeholder = { Text("Ask for macros, meals...", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ZeroCard,
                                    unfocusedContainerColor = ZeroCard
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (chatInputText.isNotBlank()) {
                                        chatHistory.add(ChatMessage(chatInputText, true))
                                        val query = chatInputText
                                        chatInputText = ""

                                        coroutineScope.launch {
                                            delay(1000)
                                            // Handle queries intelligently
                                            if (query.contains("vegan", ignoreCase = true) || query.contains("salad", ignoreCase = true)) {
                                                chatHistory.add(ChatMessage("I highly recommend our Organic Avocado Quinoa Salad from Vitality Bowl Cafe. It is raw, completely organic, and features an extra virgin olive oil dressing with only 340 calories!", false, recommendedDishId = "hm_1"))
                                            } else if (query.contains("keto", ignoreCase = true) || query.contains("salmon", ignoreCase = true)) {
                                                chatHistory.add(ChatMessage("Our Herb Baked Salmon Meal Prep is perfect for your ketogenic needs. Packed with 38.5g protein and baked inside parchment to preserve crucial Omega-3s!", false, recommendedDishId = "hm_2"))
                                            } else {
                                                chatHistory.add(ChatMessage("Based on your physical targets, I recommend incorporating high-fiber complex millets. Try our Sorghum Millet Crepe or Power Bowls!", false, recommendedDishId = "hm_5"))
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.background(ZeroPrimary, CircleShape)
                            ) {
                                Icon(Icons.Default.Send, "Send", tint = Color.White)
                            }
                        }
                    }
                }
            )
        }

        // --- FOOD DETAILS SHEET DIALOG ---
        if (showFoodDetailsItem != null) {
            val item = showFoodDetailsItem!!

            AlertDialog(
                onDismissRequest = { showFoodDetailsItem = null },
                confirmButton = {},
                dismissButton = {},
                modifier = Modifier.fillMaxWidth(0.95f),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ZeroTextPrimary)
                        IconButton(onClick = { showFoodDetailsItem = null }) {
                            Icon(Icons.Default.Close, "Close", tint = ZeroPrimary)
                        }
                    }
                },
                text = {
                    LazyColumn(
                        modifier = Modifier.height(450.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // Real Nutrition Facts Label (Apple level fidelity)
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(2.dp, ZeroTextPrimary, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Nutrition Facts", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                    Text("Serving Size: ${item.servings}", fontSize = 13.sp, color = Color.Black)
                                    Divider(color = Color.Black, thickness = 6.dp, modifier = Modifier.padding(vertical = 4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Amount Per Serving", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Calories", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                        Text("${item.macros.calories}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.Black)
                                    }
                                    Divider(color = Color.Black, thickness = 3.dp, modifier = Modifier.padding(vertical = 4.dp))

                                    // Macros rows
                                    NutritionLabelRow("Total Fat", "${item.macros.fat}g", "28%")
                                    NutritionLabelRow("Total Carbohydrates", "${item.macros.carbs}g", "10%", indent = true)
                                    NutritionLabelRow("Dietary Fiber", "${item.macros.fiber}g", "32%", indent = true)
                                    NutritionLabelRow("Total Sugars", "${item.macros.sugar}g", "0%", indent = true)
                                    NutritionLabelRow("Protein", "${item.macros.protein}g", "78%")

                                    Divider(color = Color.Black, thickness = 2.dp, modifier = Modifier.padding(vertical = 4.dp))

                                    // Micronutrients table
                                    NutritionMicroRow("Calcium ${item.micros.calcium}mg", "Iron ${item.micros.iron}mg")
                                    NutritionMicroRow("Sodium ${item.micros.sodium}mg", "Potassium ${item.micros.potassium}mg")
                                    NutritionMicroRow("Vitamin A ${item.micros.vitA}%", "Vitamin C ${item.micros.vitC}%")
                                    NutritionMicroRow("Vitamin D ${item.micros.vitD}%", "Vitamin E ${item.micros.vitE}%")
                                    NutritionMicroRow("Magnesium ${item.micros.magnesium}mg", "Zinc ${item.micros.zinc}mg")
                                }
                            }
                        }

                        item {
                            Text("Ingredients & Prep details", fontWeight = FontWeight.Bold, color = ZeroTextPrimary, fontSize = 14.sp)
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Ingredients: ${item.ingredients.joinToString(", ")}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Cooking Method: ${item.cookingMethod}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Oil selection: ${item.oilUsed}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Preparation Time: ${item.prepTime}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
                                }
                            }
                        }

                        item {
                            Text("Chef's Notes", fontWeight = FontWeight.Bold, color = ZeroTextPrimary, fontSize = 14.sp)
                            Text(item.chefNotes, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextSecondary)
                        }

                        item {
                            Button(
                                onClick = {
                                    // Add to real ZeroWait cart
                                    val convertedItem = MenuItem(
                                        id = item.id,
                                        restaurantId = item.restaurantId,
                                        name = item.name,
                                        description = item.chefNotes,
                                        price = item.price,
                                        imageUrl = item.imageUrl,
                                        isVeg = true,
                                        calories = item.macros.calories
                                    )
                                    val parentRest = viewModel.catalogRestaurants.find { it.id == item.restaurantId } ?: Restaurant(
                                        id = item.restaurantId,
                                        name = when (item.restaurantId) {
                                            "h_rest_1" -> "Vitality Bowl Cafe"
                                            "h_rest_2" -> "Protein Craft Kitchen"
                                            "h_rest_3" -> "The Organic Table"
                                            "h_rest_4" -> "Lean Green Lab"
                                            else -> "Vitality Bowl Cafe"
                                        },
                                        imageUrl = item.imageUrl,
                                        logoUrl = "",
                                        cuisine = "Healthy Choices",
                                        rating = 4.8,
                                        reviewsCount = 100,
                                        distance = 1.0,
                                        eta = "20 mins",
                                        prepTime = "15 mins",
                                        deliveryFee = 20.0,
                                        discountText = "",
                                        isPremium = false,
                                        isFastDelivery = true,
                                        latitude = 12.9,
                                        longitude = 77.6
                                    )
                                    viewModel.addToCart(convertedItem, parentRest)
                                    showFoodDetailsItem = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.ShoppingCart, "Add")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add to Shopping Cart", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            )
        }

        // --- MERCHANT CONTROL PANEL DIALOG ---
        if (showMerchantPanel) {
            var newDishName by remember { mutableStateOf("") }
            var newDishPrice by remember { mutableStateOf("") }
            var newDishCalories by remember { mutableStateOf("") }
            var newDishProtein by remember { mutableStateOf("") }
            var isOrganicChecked by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showMerchantPanel = false },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newDishName.isNotBlank() && newDishPrice.isNotBlank()) {
                                healthyMenuItemsState.add(
                                    HealthyMenuItem(
                                        id = "hm_custom_${System.currentTimeMillis()}",
                                        restaurantId = "h_rest_1",
                                        name = newDishName,
                                        price = newDishPrice.toDoubleOrNull() ?: 199.0,
                                        imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600",
                                        macros = MacroNutrients(
                                            calories = newDishCalories.toIntOrNull() ?: 300,
                                            protein = newDishProtein.toDoubleOrNull() ?: 20.0,
                                            carbs = 20.0,
                                            fat = 10.0,
                                            fiber = 5.0,
                                            sugar = 2.0
                                        ),
                                        micros = MicroNutrients(),
                                        cookingMethod = "Freshly Baked",
                                        healthScore = 95,
                                        isOrganic = isOrganicChecked,
                                        isFresh = true,
                                        isHighProtein = (newDishProtein.toDoubleOrNull() ?: 0.0) >= 25.0,
                                        ingredients = listOf("Custom organic protein", "Vitamins supplement blend"),
                                        oilUsed = "Olive Spray",
                                        prepTime = "10 mins",
                                        chefNotes = "Freshly uploaded custom healthy choice."
                                    )
                                )
                                showMerchantPanel = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)
                    ) {
                        Text("Publish Dish", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMerchantPanel = false }) {
                        Text("Cancel", color = ZeroPrimary)
                    }
                },
                title = { Text("Merchant Nutrition Console", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Upload Certified Organic & Micronutrient Foods", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextSecondary)
                        OutlinedTextField(value = newDishName, onValueChange = { newDishName = it }, label = { Text("Dish Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = newDishPrice, onValueChange = { newDishPrice = it }, label = { Text("Price (₹)") }, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = newDishCalories, onValueChange = { newDishCalories = it }, label = { Text("Calories") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = newDishProtein, onValueChange = { newDishProtein = it }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isOrganicChecked, onCheckedChange = { isOrganicChecked = it }, colors = CheckboxDefaults.colors(checkedColor = ZeroPrimary))
                            Text("100% Certified Organic Ingredients", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
                        }
                    }
                }
            )
        }

        // --- ADMIN PANEL DIALOG ---
        if (showAdminPanel) {
            AlertDialog(
                onDismissRequest = { showAdminPanel = false },
                confirmButton = {
                    Button(onClick = { showAdminPanel = false }, colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)) {
                        Text("Save & Exit", fontWeight = FontWeight.Bold)
                    }
                },
                title = { Text("Admin Quality Verification", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Audit and certify claims of local vendors.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextSecondary)

                        AdminAuditRow("Green Earth Organic Farm", "SGS Organic Certificate #921A", true)
                        AdminAuditRow("Protein Craft Kitchen", "Clean Label Certification", true)
                        AdminAuditRow("Vitality Bowl Cafe", "Air Fried Verification Certificate", true)
                    }
                }
            )
        }

        // --- FILTER SHEET DIALOG ---
        if (showFilterSheet) {
            AlertDialog(
                onDismissRequest = { showFilterSheet = false },
                confirmButton = {
                    Button(onClick = { showFilterSheet = false }, colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary)) {
                        Text("Apply Filters", fontWeight = FontWeight.Bold)
                    }
                },
                title = { Text("Advanced Bio-Filters", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Filter by macro-ratios and organic claims.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ZeroTextSecondary)

                        FilterCheckboxRow("100% Organic Certified", filterOrganicOnly) { filterOrganicOnly = it }
                        FilterCheckboxRow("High Protein Only (>= 25g)", filterHighProteinOnly) { filterHighProteinOnly = it }
                        FilterCheckboxRow("Low Carb Only (<= 20g)", filterLowCarbOnly) { filterLowCarbOnly = it }
                        FilterCheckboxRow("Zero Added Cooking Oil", filterOilFreeOnly) { filterOilFreeOnly = it }

                        Button(
                            onClick = {
                                filterOrganicOnly = false
                                filterHighProteinOnly = false
                                filterLowCarbOnly = false
                                filterOilFreeOnly = false
                                activeGoal = null
                                showFilterSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ZeroCardSecondary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reset All Filters", color = ZeroPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    }
}

// ==========================================
// COMPOSABLE HELPERS
// ==========================================

@Composable
fun MacroBadge(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = ZeroCardSecondary)
    ) {
        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$label: ",
                color = ZeroTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                color = ZeroPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun NutritionLabelRow(label: String, value: String, pct: String, indent: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = if (indent) 12.dp else 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (indent) FontWeight.Medium else FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.Black)
        }
        Text(text = pct, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.Black)
    }
    Divider(color = Color.Black.copy(alpha = 0.3f), thickness = 1.dp)
}

@Composable
fun NutritionMicroRow(col1: String, col2: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = col1, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Black, modifier = Modifier.weight(1f))
        Text(text = col2, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
    }
    Divider(color = Color.Black.copy(alpha = 0.2f), thickness = 1.dp)
}

@Composable
fun AdminAuditRow(title: String, claim: String, isApproved: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
            Text(claim, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ZeroTextSecondary)
        }
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.Success.copy(alpha = 0.15f))
        ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Done, "Approved", tint = AppColors.Success, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Approved", color = AppColors.Success, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Divider(color = ZeroBorder.copy(alpha = 0.3f))
}

@Composable
fun FilterCheckboxRow(label: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ZeroTextPrimary)
        Checkbox(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = ZeroPrimary)
        )
    }
}
