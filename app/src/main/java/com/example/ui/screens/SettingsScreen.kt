package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ZeroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var locationAccessAllowed by remember { mutableStateOf(true) }
    val currentLang by viewModel.currentLanguage.collectAsState()
    var selectedLanguage by remember { mutableStateOf(currentLang) }

    var showLanguageSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Privacy", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ZeroTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground),
                modifier = Modifier.statusBarsPadding()
            )
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // General Preferences
            item {
                Text("App Permissions", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
                ) {
                    SettingSwitchRow(
                        title = "Push Notifications",
                        desc = "Receive order statuses and hot coupon drops",
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                    Divider(color = ZeroBorder)
                    SettingSwitchRow(
                        title = "High Precision Location",
                        desc = "Optimize location accuracy and speed up checkouts",
                        checked = locationAccessAllowed,
                        onCheckedChange = { locationAccessAllowed = it }
                    )
                }
            }

            // Location Intelligence & Privacy
            item {
                val isLiveLocationEnabled by viewModel.isLiveLocationEnabled.collectAsState()
                val isSmartDetectorEnabled by viewModel.isSmartDetectorEnabled.collectAsState()
                
                Text("Location Intelligence & Privacy", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
                ) {
                    SettingSwitchRow(
                        title = "Smart Reverse Geocoding",
                        desc = "Convert GPS coordinates to physical address details automatically",
                        checked = isLiveLocationEnabled,
                        onCheckedChange = { viewModel.toggleLiveLocation(it) }
                    )
                    Divider(color = ZeroBorder)
                    SettingSwitchRow(
                        title = "Smart Detector Alerts",
                        desc = "Notify when near work or arriving in a new city",
                        checked = isSmartDetectorEnabled,
                        onCheckedChange = { viewModel.toggleSmartDetector(it) }
                    )
                    Divider(color = ZeroBorder)
                    
                    // Clear History / Delete Recent Locations action row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.clearLocationHistory()
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Clear Recent Locations", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Wipe recent addresses and search logs", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                        Text("Clear", color = Color.Red, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Localization preferences
            item {
                Text("Localization Configuration", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
                        .clickable { showLanguageSheet = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Default Language", color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(selectedLanguage, color = ZeroTextSecondary, fontSize = 14.sp)
                        }
                    }
                    Icon(Icons.Default.Language, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(16.dp))
                }
            }

            // Appearance / Theme Section
            item {
                val themeMode by viewModel.themeMode.collectAsState()
                Text("Appearance", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Choose Theme Mode", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.values().forEach { mode ->
                            val isSelected = themeMode == mode
                            val label = when (mode) {
                                ThemeMode.SYSTEM -> "System"
                                ThemeMode.LIGHT -> "Light"
                                ThemeMode.DARK -> "Dark"
                            }
                            Button(
                                onClick = { viewModel.setThemeMode(mode) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) ZeroPrimary else ZeroCardSecondary,
                                    contentColor = if (isSelected) Color.Black else ZeroTextPrimary
                                ),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Legal documentation cards
            item {
                Text("About ZeroWait", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Version: 1.0.0 (Gourmet Elite)", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Terms of Use & Privacy Policy", color = ZeroTextSecondary, fontSize = 15.sp, modifier = Modifier.clickable {  })
                    }
                }
            }
        }

        // Language Picker bottom sheet Modal
        if (showLanguageSheet) {
            ModalBottomSheet(
                onDismissRequest = { showLanguageSheet = false },
                containerColor = ZeroCard,
                dragHandle = { BottomSheetDefaults.DragHandle(color = ZeroBorder) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .navigationBarsPadding()
                ) {
                    Text("Select Language", color = ZeroTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    listOf("English", "Hindi", "Telugu", "Tamil", "Kannada", "Malayalam", "Marathi", "Bengali", "Español", "Français").forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedLanguage = lang
                                    viewModel.setLanguage(lang)
                                    showLanguageSheet = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(lang, color = ZeroTextPrimary, fontSize = 14.sp)
                            if (selectedLanguage == lang) {
                                Icon(Icons.Default.Language, contentDescription = "Selected language", tint = ZeroPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1.5f)) {
            Text(title, color = ZeroTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = ZeroTextSecondary, fontSize = 15.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = ZeroPrimary,
                uncheckedThumbColor = ZeroTextSecondary,
                uncheckedTrackColor = ZeroCardSecondary
            )
        )
    }
}
