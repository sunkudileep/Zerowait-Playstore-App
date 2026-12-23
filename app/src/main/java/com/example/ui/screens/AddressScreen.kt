package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroButton
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressScreen(
    viewModel: ZeroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val addresses by viewModel.addresses.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTag by remember { mutableStateOf("Home") }
    var addressInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved Addresses", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ZeroTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ZeroBackground),
                modifier = Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            Surface(
                color = ZeroCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ZeroBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    ZeroButton(
                        text = "Add New Address Location",
                        onClick = { showAddDialog = true },
                        icon = Icons.Default.AddLocation,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "address_add_new_btn"
                    )
                }
            }
        },
        containerColor = ZeroBackground,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 80.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Auto Detect location trigger bar
            item {
                GlassmorphicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.addAddress("GPS Pin", "Gourmet Penthouse 90, Times Square NY")
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Detect Current GPS Location", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Mock high precision GPS coordinates", color = ZeroTextSecondary, fontSize = 15.sp)
                        }
                    }
                }
            }

            // Existing Saved Addresses
            items(addresses) { addr ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ZeroCardSecondary)
                                .size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (addr.type) {
                                    "Home" -> Icons.Default.Home
                                    "Work" -> Icons.Default.Work
                                    else -> Icons.Default.LocationOn
                                },
                                contentDescription = null,
                                tint = ZeroPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(addr.type, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(addr.addressLine, color = ZeroTextSecondary, fontSize = 14.sp, maxLines = 1)
                        }
                    }

                    IconButton(onClick = { viewModel.removeAddress(addr.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Add Address Custom Dialog Modal
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add New Location", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Location Tag", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Home", "Work", "Parents", "Hostel", "Gym", "Other").forEach { tag ->
                                val isSelected = selectedTag == tag
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ZeroPrimary else ZeroCardSecondary)
                                        .border(1.dp, if (isSelected) ZeroPrimary else ZeroBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedTag = tag }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tag, color = if (isSelected) Color.Black else ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Full Address Details", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        ZeroTextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            placeholder = "Flat No, Complex, Landmark..."
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (addressInput.isNotBlank()) {
                                viewModel.addAddress(selectedTag, addressInput)
                                addressInput = ""
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                    ) {
                        Text("Save Address")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}
