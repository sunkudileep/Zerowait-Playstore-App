package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Send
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
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(
    viewModel: ZeroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showChatDialog by remember { mutableStateOf(false) }
    var chatMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ZeroWait Support", color = ZeroTextPrimary, fontWeight = FontWeight.Bold) },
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
            // Live Agent card
            item {
                GlassmorphicCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowEffect = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Elite Support Dispatch", color = ZeroTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Available 24/7/365 with zero hold times.", color = ZeroTextSecondary, fontSize = 14.sp)
                        }

                        ZeroButton(
                            text = "Chat",
                            onClick = { showChatDialog = true },
                            tag = "help_chat_agent_btn"
                        )
                    }
                }
            }

            // FAQs header
            item {
                Text("Frequently Asked Questions", color = ZeroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            // Accordion FAQ items
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FAQAccordionItem(
                        question = "What makes ZeroWait faster than other apps?",
                        answer = "Our intelligent culinary predictive modeling pre-stages meals during driver routes, resulting in immediate pick ups and zero transit delays."
                    )
                    FAQAccordionItem(
                        question = "Can I refund orders directly into my digital Wallet?",
                        answer = "Yes. In case of rare delays or corrections, compensations are credited to your digital ZeroWallet instantly with zero hold times."
                    )
                    FAQAccordionItem(
                        question = "How do I secure Elite Tier Membership status?",
                        answer = "Complete 5 standard orders per month to automatically maintain complimentary Platinum Elite Tier benefits, including free packaging."
                    )
                }
            }
        }

        val chatMessages by viewModel.chatMessages.collectAsState()

        // Live Support Chat Pop-up dialog
        if (showChatDialog) {
            AlertDialog(
                onDismissRequest = { showChatDialog = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = ZeroPrimary, modifier = Modifier.size(24.dp))
                        Text("ZeroWait AI Support", color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                    ) {
                        Text("Instant support powered by Gemini AI with zero holding time.", color = ZeroTextSecondary, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Message list
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ZeroBackground)
                                .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            val listState = rememberLazyListState()
                            LaunchedEffect(chatMessages.size) {
                                if (chatMessages.isNotEmpty()) {
                                    listState.animateScrollToItem(chatMessages.size - 1)
                                }
                            }
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(chatMessages) { msg ->
                                    val isUser = msg.isUser
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        topStart = 12.dp,
                                                        topEnd = 12.dp,
                                                        bottomStart = if (isUser) 12.dp else 0.dp,
                                                        bottomEnd = if (isUser) 0.dp else 12.dp
                                                    )
                                                )
                                                .background(if (isUser) ZeroPrimary else ZeroCard)
                                                .border(1.dp, if (isUser) Color.Transparent else ZeroBorder, RoundedCornerShape(12.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                                .widthIn(max = 220.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = if (isUser) "You" else "ZeroWait Support",
                                                    color = if (isUser) Color.Black else ZeroPrimary,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = msg.text,
                                                    color = if (isUser) Color.Black else ZeroTextPrimary,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick Suggestion Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val suggestions = listOf("Cook time?", "Refund?", "Elite Tier?")
                            suggestions.forEach { suggestion ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(ZeroCard)
                                        .border(1.dp, ZeroBorder, RoundedCornerShape(50))
                                        .clickable {
                                            viewModel.sendChatMessage(suggestion)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(suggestion, color = ZeroPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Input field
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = chatMessage,
                                onValueChange = { chatMessage = it },
                                placeholder = { Text("Ask support...", color = ZeroTextSecondary, fontSize = 14.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ZeroTextPrimary,
                                    unfocusedTextColor = ZeroTextPrimary,
                                    focusedBorderColor = ZeroPrimary,
                                    unfocusedBorderColor = ZeroBorder,
                                    focusedContainerColor = ZeroBackground,
                                    unfocusedContainerColor = ZeroBackground
                                ),
                                textStyle = LocalTextStyle.current.copy(fontSize = 15.sp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (chatMessage.isNotBlank()) {
                                        viewModel.sendChatMessage(chatMessage)
                                        chatMessage = ""
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ZeroPrimary)
                                    .size(48.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showChatDialog = false }) {
                        Text("Close Chat", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}

@Composable
fun FAQAccordionItem(
    question: String,
    answer: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZeroCard)
            .border(1.dp, ZeroBorder, RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(question, color = ZeroTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = ZeroPrimary
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = ZeroBorder)
                Spacer(modifier = Modifier.height(8.dp))
                Text(answer, color = ZeroTextSecondary, fontSize = 14.sp, lineHeight = 16.sp)
            }
        }
    }
}
