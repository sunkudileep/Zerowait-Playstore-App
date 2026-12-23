package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Dynamic theme tracking state
var isLightThemeActive by mutableStateOf(false)

// Reference AppColors from DesignTokens with perfect adaptive contrast
val ZeroPrimary: Color
    get() = if (isLightThemeActive) AppColors.PrimaryGreenLight else AppColors.PrimaryGreen

val ZeroPrimaryVariant: Color
    get() = if (isLightThemeActive) AppColors.DarkGreenLight else AppColors.DarkGreen

// Raw Dark theme values
val DarkPrimary = AppColors.PrimaryGreen
val DarkPrimaryVariant = AppColors.DarkGreen
val DarkBackground = AppColors.Dark.Background
val DarkCard = AppColors.Dark.Cards
val DarkCardSecondary = AppColors.Dark.CardSecondary
val DarkBorder = AppColors.Dark.Borders
val DarkTextPrimary = AppColors.Dark.PrimaryText
val DarkTextSecondary = AppColors.Dark.SecondaryText

// Raw Light theme values
val LightPrimary = AppColors.PrimaryGreenLight
val LightPrimaryVariant = AppColors.DarkGreenLight
val LightBackground = AppColors.Light.Background
val LightCard = AppColors.Light.Cards
val LightCardSecondary = Color(0xFFF1F5F9) // Warm Slate light grey for beautiful visual separation
val LightBorder = AppColors.Light.Borders
val LightTextPrimary = AppColors.Light.PrimaryText
val LightTextSecondary = AppColors.Light.SecondaryText

val ZeroBackground: Color
    get() = if (isLightThemeActive) LightBackground else DarkBackground

val ZeroCard: Color
    get() = if (isLightThemeActive) LightCard else DarkCard

val ZeroCardSecondary: Color
    get() = if (isLightThemeActive) LightCardSecondary else DarkCardSecondary

val ZeroBorder: Color
    get() = if (isLightThemeActive) LightBorder else DarkBorder

val ZeroTextPrimary: Color
    get() = if (isLightThemeActive) LightTextPrimary else DarkTextPrimary

val ZeroTextSecondary: Color
    get() = if (isLightThemeActive) LightTextSecondary else DarkTextSecondary

val ZeroAccentGlow: Color
    get() = ZeroPrimary.copy(alpha = 0.2f)

// Material 3 mappings
val Primary: Color
    get() = ZeroPrimary

val OnPrimary = Color.White

val Secondary: Color
    get() = ZeroPrimaryVariant

val OnSecondary = Color.White

val Background: Color
    get() = ZeroBackground

val OnBackground: Color
    get() = ZeroTextPrimary

val Surface: Color
    get() = ZeroCard

val OnSurface: Color
    get() = ZeroTextPrimary

val SurfaceVariant: Color
    get() = ZeroCardSecondary

val OnSurfaceVariant: Color
    get() = ZeroTextSecondary

val Outline: Color
    get() = ZeroBorder
