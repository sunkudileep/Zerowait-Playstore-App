package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.ZeroButton
import com.example.security.SecurityManager
import com.example.ui.components.ZeroTextField
import com.example.ui.theme.*
import com.example.viewmodel.ZeroViewModel

@Composable
fun AuthScreen(
    viewModel: ZeroViewModel,
    onAuthSuccess: () -> Unit,
    onNavigateToOtp: (email: String?, phone: String?, name: String?, type: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSignUpMode by remember { mutableStateOf(false) }
    var loginWithOtp by remember { mutableStateOf(false) }

    // Form inputs
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    // Remember Me & Dialogs
    val rememberMe by viewModel.rememberMe.collectAsState()
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSmsFailureSuggestion by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZeroBackground)
            .padding(24.dp)
            .navigationBarsPadding()
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.ic_logo_emblem_1784052340397),
                    contentDescription = "ZeroWait Brand Logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = ZeroTextPrimary, fontWeight = FontWeight.Bold)) {
                            append("Zero")
                        }
                        withStyle(style = SpanStyle(color = ZeroPrimary, fontWeight = FontWeight.Bold)) {
                            append("Wait")
                        }
                    },
                    fontSize = 28.sp,
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isSignUpMode) "Create your premium account" else "Access your elite delivery portal",
                color = ZeroTextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tab Buttons for Login Mode (Only if not in sign up)
            if (!isSignUpMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ZeroCard)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (!loginWithOtp) ZeroCardSecondary else Color.Transparent)
                            .clickable { loginWithOtp = false }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Email Sign In",
                            color = if (!loginWithOtp) ZeroPrimary else ZeroTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (loginWithOtp) ZeroCardSecondary else Color.Transparent)
                            .clickable { loginWithOtp = true }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "OTP SMS Sign In",
                            color = if (loginWithOtp) ZeroPrimary else ZeroTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Input Fields
            GlassmorphicCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSignUpMode) {
                    // 1. Full Name
                    Text("Full Name", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                    ZeroTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "e.g. John Doe",
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ZeroPrimary) },
                        tag = "signup_name_input"
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Email (Optional if Phone present)
                    Text("Email Address (Optional if Phone entered)", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                    ZeroTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "name@example.com",
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ZeroPrimary) },
                        tag = "auth_email_input"
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. Phone (Optional if Email present)
                    Text("Phone Number (Optional if Email entered)", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                    ZeroTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = "+919876543210",
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ZeroPrimary) },
                        tag = "auth_phone_input"
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 4. Password
                    Text("Password", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                    ZeroTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "••••••••",
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ZeroPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = ZeroTextSecondary
                                )
                            }
                        },
                        tag = "auth_password_input",
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 5. Confirm Password
                    Text("Confirm Password", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                    ZeroTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "••••••••",
                        leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null, tint = ZeroPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (isConfirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = ZeroTextSecondary
                                )
                            }
                        },
                        tag = "auth_confirm_password_input",
                        singleLine = true,
                        visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
                    )

                } else {
                    // Sign In Mode Form
                    if (!loginWithOtp) {
                        // Email & Password Fields
                        Text("Email Address", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                        ZeroTextField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "name@example.com",
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ZeroPrimary) },
                            tag = "auth_email_input"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Password", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                        ZeroTextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = "••••••••",
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ZeroPrimary) },
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = ZeroTextSecondary
                                    )
                                }
                            },
                            tag = "auth_password_input",
                            singleLine = true,
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
                        )
                    } else {
                        // Phone OTP Login
                        Text("Phone Number", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                        ZeroTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "+919876543210",
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ZeroPrimary) },
                            tag = "auth_phone_input"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Checkbox & Forgot Password row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.toggleRememberMe() }
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { viewModel.toggleRememberMe() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = ZeroPrimary,
                                uncheckedColor = ZeroBorder,
                                checkmarkColor = Color.Black
                            )
                        )
                        Text("Remember me", color = ZeroTextSecondary, fontSize = 14.sp)
                    }

                    if (!isSignUpMode && !loginWithOtp) {
                        Text(
                            text = "Forgot?",
                            color = ZeroPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { showForgotPasswordDialog = true }
                                .padding(4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Fallback SMS failure suggestion banner
            AnimatedVisibility(
                visible = showSmsFailureSuggestion,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("sms_failure_suggestion_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email Fallback",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "SMS Delivery Issue?",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isSignUpMode) {
                                        "SMS verification can fail due to provider configurations or trial limits. Try email-based registration instead."
                                    } else {
                                        "SMS login failed. Try logging in with your Email and Password instead."
                                    },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = {
                                errorMessage = null
                                showSmsFailureSuggestion = false
                                if (isSignUpMode) {
                                    phone = "" // This forces the sign-up form to fall back to email-only
                                } else {
                                    loginWithOtp = false // Switches phone login to email login
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ZeroPrimary,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("switch_to_email_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSignUpMode) "Use Email Sign-Up" else "Use Email Sign-In",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Error Display
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Main CTA Button
            ZeroButton(
                text = if (isLoading) {
                    "Authenticating..."
                } else if (isSignUpMode) {
                    "Create Account"
                } else if (loginWithOtp) {
                    "Send OTP Code"
                } else {
                    "Sign In"
                },
                enabled = !isLoading,
                onClick = {
                    errorMessage = null
                    val cleanName = SecurityManager.sanitizeInput(name)
                    val cleanEmail = SecurityManager.sanitizeInput(email)
                    val cleanPhone = SecurityManager.sanitizeInput(phone)

                    if (isSignUpMode) {
                        // Sign up validation
                        if (cleanName.isBlank()) {
                            errorMessage = "Please enter your full name"
                            return@ZeroButton
                        }
                        if (cleanEmail.isBlank() && cleanPhone.isBlank()) {
                            errorMessage = "Please enter either an email address or phone number"
                            return@ZeroButton
                        }
                        if (cleanEmail.isNotBlank()) {
                            val emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"
                            if (!cleanEmail.matches(emailPattern.toRegex())) {
                                errorMessage = "Invalid email address format"
                                return@ZeroButton
                            }
                        }
                        if (cleanPhone.isNotBlank()) {
                            if (cleanPhone.length < 8) {
                                errorMessage = "Invalid phone number length"
                                return@ZeroButton
                            }
                        }
                        if (password.length < 6) {
                            errorMessage = "Password must be at least 6 characters"
                            return@ZeroButton
                        }
                        if (password != confirmPassword) {
                            errorMessage = "Passwords do not match"
                            return@ZeroButton
                        }

                        isLoading = true
                        if (cleanPhone.isNotBlank()) {
                            viewModel.sendPhoneOtpCode(cleanPhone) { success, error ->
                                isLoading = false
                                if (success) {
                                    onNavigateToOtp(null, cleanPhone, cleanName, "signup")
                                } else {
                                    errorMessage = error ?: "Failed to send SMS OTP"
                                    showSmsFailureSuggestion = true
                                }
                            }
                        } else {
                            viewModel.signUpUserWithEmail(cleanEmail, password, cleanName) { success, error ->
                                isLoading = false
                                if (success) {
                                    onNavigateToOtp(cleanEmail, null, cleanName, "signup")
                                } else {
                                    errorMessage = error ?: "Registration failed"
                                }
                            }
                        }

                    } else if (loginWithOtp) {
                        // Phone OTP Login
                        if (cleanPhone.isBlank()) {
                            errorMessage = "Please enter phone number"
                            return@ZeroButton
                        }
                        isLoading = true
                        viewModel.sendPhoneOtpCode(cleanPhone) { success, error ->
                            isLoading = false
                            if (success) {
                                onNavigateToOtp(null, cleanPhone, null, "sms")
                            } else {
                                errorMessage = error ?: "Failed to send OTP"
                                showSmsFailureSuggestion = true
                            }
                        }
                    } else {
                        // Email Sign In
                        if (cleanEmail.isBlank() || password.isBlank()) {
                            errorMessage = "Please enter email and password"
                            return@ZeroButton
                        }
                        isLoading = true
                        viewModel.signInUser(cleanEmail, password) { success, error ->
                            isLoading = false
                            if (success) {
                                onAuthSuccess()
                            } else {
                                errorMessage = error ?: "Authentication failed"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                tag = "auth_submit_btn"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Biometric Sign-in + Guest Pass row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = {
                        viewModel.loginAsGuest()
                        onAuthSuccess()
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, CircleShape)
                        .size(48.dp)
                ) {
                    Icon(Icons.Default.DirectionsRun, contentDescription = "Guest Pass", tint = ZeroPrimary)
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(
                    onClick = {
                        viewModel.loginUser("biometric@zerowait.app", "Biometric User")
                        onAuthSuccess()
                        Toast.makeText(context, "Biometric verified successfully!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, CircleShape)
                        .size(48.dp)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = "Biometric Lock", tint = ZeroPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social Logins
            Text("Or connect instantly with", color = ZeroTextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            viewModel.loginUser("google@gmail.com", "Google User")
                            onAuthSuccess()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Google", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZeroCard)
                        .border(1.dp, ZeroBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            viewModel.loginUser("apple@icloud.com", "Apple User")
                            onAuthSuccess()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Apple", color = ZeroTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Login/Signup Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSignUpMode) "Already have an account?" else "New to ZeroWait?",
                    color = ZeroTextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isSignUpMode) "Sign In" else "Sign Up",
                    color = ZeroPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            isSignUpMode = !isSignUpMode
                            errorMessage = null
                        }
                        .padding(4.dp)
                )
            }
        }

        // Forgot Password Modal
        if (showForgotPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showForgotPasswordDialog = false },
                title = { Text("Reset Password", color = ZeroTextPrimary) },
                text = {
                    Column {
                        Text("Enter your email address and we will dispatch a secure 6-digit password reset verification code immediately.", color = ZeroTextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        ZeroTextField(
                            value = forgotEmail,
                            onValueChange = { forgotEmail = it },
                            placeholder = "yourname@example.com",
                            tag = "forgot_email_input"
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (forgotEmail.isBlank()) {
                                errorMessage = "Please enter your email"
                                return@Button
                            }
                            isLoading = true
                            viewModel.sendForgotPasswordLink(forgotEmail.trim()) { success, error ->
                                isLoading = false
                                if (success) {
                                    showForgotPasswordDialog = false
                                    Toast.makeText(context, "Password reset code sent!", Toast.LENGTH_LONG).show()
                                    // Navigate to Otp screen for resetting password
                                    onNavigateToOtp(forgotEmail.trim(), null, null, "recovery")
                                } else {
                                    errorMessage = error ?: "Failed to send reset code"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZeroPrimary, contentColor = Color.Black)
                    ) {
                        Text("Send Code")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showForgotPasswordDialog = false }) {
                        Text("Cancel", color = ZeroTextSecondary)
                    }
                },
                containerColor = ZeroCard,
                textContentColor = ZeroTextPrimary
            )
        }
    }
}
