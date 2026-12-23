package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==========================================
// APP COLORS
// ==========================================
object AppColors {
    val PrimaryGreen = Color(0xFF00C896) // Vibrant Teal/Emerald Green #00C896
    val PrimaryGreenLight = Color(0xFF00C896) // Vibrant Teal/Emerald Green #00C896
    val DarkGreen = Color(0xFF008E76) // Secondary Green #008E76
    val DarkGreenLight = Color(0xFF008E76) // Secondary Green #008E76
    val Success = Color(0xFF22C55E) // #22C55E
    val Warning = Color(0xFFF59E0B) // Accent/Warning Amber/Yellow #F59E0B
    val Error = Color(0xFFEF4444) // Clean Crimson/Red #EF4444
    val RatingStars = Color(0xFFF59E0B)
    val OfferBadge = Color(0xFF22C55E) // Soft Green Accent

    object Light {
        val Background = Color(0xFFF8FAFC) // Premium Slate-50 Warm White Background
        val Surface = Color(0xFFFFFFFF) // Pure White
        val Cards = Color(0xFFFFFFFF) // Pure White Surface
        val PrimaryText = Color(0xFF0F172A) // Slate-900 Ultra High Contrast Primary Text
        val SecondaryText = Color(0xFF334155) // Slate-700 High Contrast Readable Secondary Text
        val HintText = Color(0xFF475569) // Slate-600 Clear Hint Text
        val Divider = Color(0xFFE5E7EB) // Gray-200 Light divider
        val Borders = Color(0xFFCBD5E1) // Slate-300 Clear visible borders
    }

    object Dark {
        val Background = Color(0xFF0F172A) // Deep Slate-900 Dark mode background
        val Surface = Color(0xFF1E293B) // Slate-800 Dark mode surface
        val Cards = Color(0xFF1E293B) // Slate-800 Cards
        val CardSecondary = Color(0xFF334155) // Slate-700 secondary containers
        val PrimaryText = Color(0xFFF8FAFC) // Slate-50 Pure High Contrast White
        val SecondaryText = Color(0xFFE2E8F0) // Slate-200 Ultra Readable Secondary Text
        val HintText = Color(0xFF94A3B8) // Slate-400 Subtle grey
        val Divider = Color(0xFF334155) // Slate-700 divider
        val Borders = Color(0xFF475569) // Slate-600 clear borders
    }
}

// ==========================================
// TYPOGRAPHY (Material 3 with custom scales)
// ==========================================
object AppTextStyles {
    val heroTitle = ZeroTypography.displayLarge
    val largeHeading = ZeroTypography.pageTitle
    val sectionHeading = ZeroTypography.headline
    val restaurantName = ZeroTypography.restaurantName
    val cardTitle = ZeroTypography.titleMedium
    val bodyText = ZeroTypography.bodyLarge
    val caption = ZeroTypography.caption
    val labels = ZeroTypography.secondaryBody
}

// ==========================================
// SPACING (Strict 8-Point Grid)
// ==========================================
object AppSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 40.dp
    val h48 = 48.dp
    val h64 = 64.dp
}

// ==========================================
// BORDERS & CORNER RADIUS (20px / 20.dp default for premium cards)
// ==========================================
object AppRadius {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp // 20px requested premium card radius
    val xxl = 24.dp
    val xxxl = 32.dp

    val shapeXs = RoundedCornerShape(xs)
    val shapeSm = RoundedCornerShape(sm)
    val shapeMd = RoundedCornerShape(md)
    val shapeLg = RoundedCornerShape(lg)
    val shapeXl = RoundedCornerShape(xl)
    val shapeXxl = RoundedCornerShape(xxl)
}

// ==========================================
// SHADOWS (Elevation levels)
// ==========================================
object AppShadows {
    val none = 0.dp
    val sm = 2.dp
    val md = 4.dp
    val lg = 8.dp
    val xl = 16.dp
}

// ==========================================
// REUSABLE ICONS
// ==========================================
object AppIcons {
    val Search = Icons.Default.Search
    val Location = Icons.Default.LocationOn
    val Notification = Icons.Default.Notifications
    val Settings = Icons.Default.Settings
    val Profile = Icons.Default.Person
    val Star = Icons.Default.Star
    val Favorite = Icons.Default.Favorite
    val FavoriteBorder = Icons.Default.FavoriteBorder
    val Time = Icons.Default.AccessTime
    val Back = Icons.AutoMirrored.Filled.ArrowBack
    val ArrowForward = Icons.AutoMirrored.Filled.KeyboardArrowRight
    val Filter = Icons.Default.FilterList
    val Food = Icons.Default.Restaurant
}
