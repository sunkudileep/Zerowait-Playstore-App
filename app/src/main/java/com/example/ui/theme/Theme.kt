package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = OnPrimary,
    secondary = DarkPrimaryVariant,
    onSecondary = OnSecondary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardSecondary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder
)

val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = OnPrimary,
    secondary = LightPrimaryVariant,
    onSecondary = OnSecondary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCardSecondary,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder
)

// Reusable design tokens for theme color schemes
object AppTheme {
    val LightTheme = LightColorScheme
    val DarkTheme = DarkColorScheme
}

@Composable
fun animateColorScheme(targetColorScheme: ColorScheme): ColorScheme {
    val duration = 400
    val primary = animateColorAsState(targetValue = targetColorScheme.primary, animationSpec = tween(duration), label = "primary")
    val onPrimary = animateColorAsState(targetValue = targetColorScheme.onPrimary, animationSpec = tween(duration), label = "onPrimary")
    val secondary = animateColorAsState(targetValue = targetColorScheme.secondary, animationSpec = tween(duration), label = "secondary")
    val onSecondary = animateColorAsState(targetValue = targetColorScheme.onSecondary, animationSpec = tween(duration), label = "onSecondary")
    val background = animateColorAsState(targetValue = targetColorScheme.background, animationSpec = tween(duration), label = "background")
    val onBackground = animateColorAsState(targetValue = targetColorScheme.onBackground, animationSpec = tween(duration), label = "onBackground")
    val surface = animateColorAsState(targetValue = targetColorScheme.surface, animationSpec = tween(duration), label = "surface")
    val onSurface = animateColorAsState(targetValue = targetColorScheme.onSurface, animationSpec = tween(duration), label = "onSurface")
    val surfaceVariant = animateColorAsState(targetValue = targetColorScheme.surfaceVariant, animationSpec = tween(duration), label = "surfaceVariant")
    val onSurfaceVariant = animateColorAsState(targetValue = targetColorScheme.onSurfaceVariant, animationSpec = tween(duration), label = "onSurfaceVariant")
    val outline = animateColorAsState(targetValue = targetColorScheme.outline, animationSpec = tween(duration), label = "outline")

    return targetColorScheme.copy(
        primary = primary.value,
        onPrimary = onPrimary.value,
        secondary = secondary.value,
        onSecondary = onSecondary.value,
        background = background.value,
        onBackground = onBackground.value,
        surface = surface.value,
        onSurface = onSurface.value,
        surfaceVariant = surfaceVariant.value,
        onSurfaceVariant = onSurfaceVariant.value,
        outline = outline.value
    )
}

@Composable
fun ZeroWaitTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    isLightThemeActive = !darkTheme

    val baseScheme = if (darkTheme) AppTheme.DarkTheme else AppTheme.LightTheme
    val animatedScheme = animateColorScheme(baseScheme)

    MaterialTheme(
        colorScheme = animatedScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val mode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT
    ZeroWaitTheme(themeMode = mode, content = content)
}
