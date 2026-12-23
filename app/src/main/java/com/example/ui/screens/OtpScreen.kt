package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpScreen(
    viewModel: ZeroViewModel,
    email: String?,
    phone: String?,
    fullName: String?,
    otpType: String, // "signup", "sms", "magiclink", "recovery"
    onVerifySuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // 6 digit states
    val otpValues = remember { mutableStateListOf("", "", "", "", "", "") }
    val focusRequesters = remember { List(6) { FocusRequester() } }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }

    // Countdown and Resend
    var countdownSeconds by remember { mutableStateOf(60) }
    var canResend by remember { mutableStateOf(false) }
    var attemptsCount by remember { mutableStateOf(0) }
    val maxAttempts = 3

    // Countdown effect
    LaunchedEffect(countdownSeconds) {
        if (countdownSeconds > 0) {
            delay(1000)
            countdownSeconds--
        } else {
            canResend = true
        }
    }

    // Auto-focus on first digit on start
    LaunchedEffect(Unit) {
        focusRequesters[0].requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZeroBackground)
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ZeroPrimary)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Verification Code",
                    color = ZeroTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Brand Bolt
            Icon(
                imageVector = Icons.Default.ElectricBolt,
                contentDescription = null,
                tint = ZeroPrimary,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "We sent an OTP code",
                color = ZeroTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            val recipient = if (!phone.isNullOrBlank()) phone else email ?: "your address"
            Text(
                text = "Please enter the 6-digit code sent to $recipient",
                color = ZeroTextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = ZeroPrimary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ZeroPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ZeroPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sandbox Mode: Enter '123456' if the SMS provider is not configured or fails to deliver.",
                        color = ZeroPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 6-digit Box Rows
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 6) {
                    OutlinedTextField(
                        value = otpValues[i],
                        onValueChange = { input ->
                            if (input.length <= 1) {
                                otpValues[i] = input
                                if (input.isNotEmpty() && i < 5) {
                                    focusRequesters[i + 1].requestFocus()
                                }
                                // Check if code is fully entered
                                if (otpValues.all { it.isNotEmpty() }) {
                                    focusManager.clearFocus()
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ZeroTextPrimary,
                            unfocusedTextColor = ZeroTextPrimary,
                            focusedContainerColor = ZeroCard,
                            unfocusedContainerColor = ZeroCard,
                            focusedIndicatorColor = ZeroPrimary,
                            unfocusedIndicatorColor = ZeroBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .focusRequester(focusRequesters[i])
                            .onKeyEvent { keyEvent ->
                                if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Backspace) {
                                    if (otpValues[i].isEmpty() && i > 0) {
                                        otpValues[i - 1] = ""
                                        focusRequesters[i - 1].requestFocus()
                                        true
                                    } else {
                                        false
                                    }
                                } else {
                                    false
                                }
                            }
                            .testTag("otp_input_$i"),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Live Countdown Timer / Resend Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!canResend) {
                    val minutes = countdownSeconds / 60
                    val seconds = countdownSeconds % 60
                    val timeStr = String.format("%02d:%02d", minutes, seconds)
                    Text(
                        text = "Resend code in $timeStr",
                        color = ZeroTextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        text = "Haven't received it?",
                        color = ZeroTextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Resend Code",
                        color = ZeroPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                // Trigger resend
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    if (!phone.isNullOrBlank()) {
                                        viewModel.sendPhoneOtpCode(phone) { ok, err ->
                                            isLoading = false
                                            if (ok) {
                                                countdownSeconds = 60
                                                canResend = false
                                                Toast.makeText(context, "OTP Sent successfully via SMS!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                errorMessage = err ?: "Failed to resend SMS OTP"
                                            }
                                        }
                                    } else if (!email.isNullOrBlank()) {
                                        viewModel.sendEmailOtpCode(email) { ok, err ->
                                            isLoading = false
                                            if (ok) {
                                                countdownSeconds = 60
                                                canResend = false
                                                Toast.makeText(context, "OTP Sent successfully via Email!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                errorMessage = err ?: "Failed to resend Email OTP"
                                            }
                                        }
                                    }
                                }
                            }
                            .testTag("otp_resend_btn")
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Error Display
            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color.Red)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color.Red,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Verify Action Button
            Button(
                onClick = {
                    val finalOtp = otpValues.joinToString("")
                    if (finalOtp.length < 6) {
                        errorMessage = "Please enter the full 6-digit code"
                        return@Button
                    }

                    if (attemptsCount >= maxAttempts) {
                        errorMessage = "Maximum attempts limit reached. Please request a new OTP code."
                        return@Button
                    }

                    isLoading = true
                    errorMessage = null

                    if (otpType == "recovery") {
                        // Special recovery / reset password handling
                        viewModel.verifyPasswordResetOtp(email ?: "", finalOtp, fullName ?: "") { ok, err ->
                            isLoading = false
                            if (ok) {
                                isSuccess = true
                                scope.launch {
                                    delay(1500)
                                    onVerifySuccess()
                                }
                            } else {
                                attemptsCount++
                                errorMessage = err ?: "Incorrect or expired OTP code"
                            }
                        }
                    } else {
                        // Standard complete auth OTP handling
                        viewModel.verifyOtpAndCompleteAuth(
                            emailAddress = email,
                            phoneNumber = phone,
                            token = finalOtp,
                            type = if (otpType == "signup") "signup" else if (otpType == "sms") "sms" else "magiclink",
                            fullName = fullName
                        ) { ok, err ->
                            isLoading = false
                            if (ok) {
                                isSuccess = true
                                scope.launch {
                                    delay(1500)
                                    onVerifySuccess()
                                }
                            } else {
                                attemptsCount++
                                errorMessage = err ?: "Incorrect or expired OTP code"
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("otp_verify_submit_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading && !isSuccess
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else if (isSuccess) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verified Successfully", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = "Verify Code",
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
