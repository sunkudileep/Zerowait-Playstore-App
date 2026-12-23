package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ZeroButton
import com.example.ui.theme.*

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentWord: String,
    val imageResId: Int
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = listOf(
        OnboardingPage(
            title = "Curated Culinary Art",
            description = "Explore premium handcrafted dishes from top-tier Michelin-star restaurants near you.",
            icon = Icons.Default.Restaurant,
            accentWord = "Art",
            imageResId = com.example.R.drawable.img_onboarding_art_1783531713607
        ),
        OnboardingPage(
            title = "Lightning Fast Prep",
            description = "Smart routing matches your order instantly. Fresh food prepped with absolute speed.",
            icon = Icons.Default.FlashOn,
            accentWord = "Prep",
            imageResId = com.example.R.drawable.img_onboarding_speed_1783531728563
        ),
        OnboardingPage(
            title = "Zero Wait Deliveries",
            description = "Direct routing with zero stops. Your gourmet package arrives steaming hot.",
            icon = Icons.Default.LocalShipping,
            accentWord = "Deliveries",
            imageResId = com.example.R.drawable.img_onboarding_delivery_1783531741647
        )
    )

    var currentPage by remember { mutableStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZeroBackground)
            .padding(24.dp)
            .navigationBarsPadding()
            .statusBarsPadding()
    ) {
        // Skip Button
        if (currentPage < pages.size - 1) {
            TextButton(
                onClick = onFinish,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = "Skip",
                    color = ZeroTextSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Center Content Slide
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 40.dp)
        ) {
            // Beautiful Hero Banner Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ZeroCard)
                    .border(
                        width = 1.dp,
                        color = ZeroPrimary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = pages[currentPage].imageResId),
                    contentDescription = pages[currentPage].title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Text Titles
            Text(
                text = pages[currentPage].title,
                color = ZeroTextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = pages[currentPage].description,
                color = ZeroTextSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Bottom Controls
        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page Indicator Pills
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                pages.forEachIndexed { index, _ ->
                    val isSelected = index == currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(if (isSelected) 24.dp else 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) ZeroPrimary else ZeroBorder)
                    )
                }
            }

            // Main CTA Button
            ZeroButton(
                text = if (currentPage == pages.size - 1) "Get Started" else "Next",
                onClick = {
                    if (currentPage < pages.size - 1) {
                        currentPage++
                    } else {
                        onFinish()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                icon = if (currentPage == pages.size - 1) null else Icons.Default.ArrowForward,
                tag = "onboarding_cta_btn"
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
