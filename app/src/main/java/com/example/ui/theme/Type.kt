package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ==========================================
// MASTER TYPOGRAPHY & TEXT RENDERING SYSTEM
// ==========================================

val PreferredFontFamily = FontFamily.SansSerif

// Tabular numbers feature setting for crisp alignment of digits
const val TabularFiguresSetting = "tnum"

object ZeroTypography {
    val displayLarge = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.4).sp
    )

    val displayMedium = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.2).sp
    )

    val pageTitle = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 30.sp,
        lineHeight = 33.sp,
        letterSpacing = 0.sp
    )

    val headline = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 26.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.sp
    )

    val sectionTitle = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    )

    val titleLarge = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    )

    val titleMedium = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    )

    val subtitle = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 18.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    )

    val restaurantName = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 18.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    )

    val priceText = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 18.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = TabularFiguresSetting
    )

    val bodyLarge = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Medium, // 500
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    )

    val buttonText = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    )

    val foodName = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    )

    val discount = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    )

    val bodyMedium = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Normal, // 400
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    )

    val searchPlaceholder = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Medium, // 500
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    )

    val secondaryBody = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Normal, // 400
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )

    val description = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Normal, // 400
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )

    val rating = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = TabularFiguresSetting
    )

    val eta = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Bold, // 700
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = TabularFiguresSetting
    )

    val caption = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Medium, // 500
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    )

    val navigation = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    )

    val chipText = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.SemiBold, // 600
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    )

    val smallLabel = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Medium, // 500
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp
    )

    val tinyLabel = TextStyle(
        fontFamily = PreferredFontFamily,
        fontWeight = FontWeight.Medium, // 500
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp
    )
}

// Material 3 Typography mapping mapped precisely to the Master Typography scale
val Typography = Typography(
    displayLarge = ZeroTypography.displayLarge,
    displayMedium = ZeroTypography.displayMedium,
    displaySmall = ZeroTypography.pageTitle,
    headlineLarge = ZeroTypography.pageTitle,
    headlineMedium = ZeroTypography.headline,
    headlineSmall = ZeroTypography.sectionTitle,
    titleLarge = ZeroTypography.titleLarge,
    titleMedium = ZeroTypography.titleMedium,
    titleSmall = ZeroTypography.subtitle,
    bodyLarge = ZeroTypography.bodyLarge,
    bodyMedium = ZeroTypography.bodyMedium,
    bodySmall = ZeroTypography.secondaryBody,
    labelLarge = ZeroTypography.buttonText,
    labelMedium = ZeroTypography.caption,
    labelSmall = ZeroTypography.smallLabel
)

