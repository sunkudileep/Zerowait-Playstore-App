package com.example

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ZeroWaitTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class ZeroWaitVisualRegressionTest {

    @get:Rule 
    val composeTestRule = createComposeRule()

    @Test
    fun splashScreen_darkTheme_screenshot() {
        composeTestRule.setContent {
            ZeroWaitTheme(themeMode = ThemeMode.DARK) {
                SplashScreen(onSplashComplete = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/splash_screen_dark.png")
    }

    @Test
    fun splashScreen_lightTheme_screenshot() {
        composeTestRule.setContent {
            ZeroWaitTheme(themeMode = ThemeMode.LIGHT) {
                SplashScreen(onSplashComplete = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/splash_screen_light.png")
    }

    @Test
    fun onboardingScreen_darkTheme_screenshot() {
        composeTestRule.setContent {
            ZeroWaitTheme(themeMode = ThemeMode.DARK) {
                OnboardingScreen(onFinish = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/onboarding_screen_dark.png")
    }
}

