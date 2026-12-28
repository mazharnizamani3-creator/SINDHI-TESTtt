package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppLanguage
import com.example.data.launchInteractiveGoogleSignIn
import com.example.ui.AuthFeedback
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthScreen(
    language: AppLanguage,
    feedback: AuthFeedback = AuthFeedback(),
    onGoogleAuthSuccess: (FirebaseUser) -> Unit = {},
    onLogin: (String, String) -> Unit = { _, _ -> },
    onRegister: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onGuestLogin: () -> Unit = {},
    onForgotPasswordEmail: (String, (String) -> Unit) -> Unit = { _, _ -> },
    onToggleLanguage: () -> Unit,
    onClearError: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Exception) {
            null
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Sign Up
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }
    var forgotResult by remember { mutableStateOf<String?>(null) }

    val isSd = language == AppLanguage.SINDHI

    // Redirect to Login tab after successful Sign Up
    LaunchedEffect(feedback.successMessage) {
        if (!feedback.successMessage.isNullOrBlank()) {
            selectedTab = 0
            password = ""
            localError = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. REAL MOHENJO-DARO PHOTO HEADER BANNER WITH DARK-EMERALD GRADIENT OVERLAY
        val hasMohenjoDrawable = remember(context) {
            try {
                ContextCompat.getDrawable(context, R.drawable.mohenjodaro_hero) != null
            } catch (_: Exception) {
                false
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .background(EmeraldDark)
        ) {
            if (hasMohenjoDrawable) {
                Image(
                    painter = painterResource(id = R.drawable.mohenjodaro_hero),
                    contentDescription = "Mohenjo-daro Ancient Civilization",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Dark-emerald gradient overlay for crisp text legibility and cultural identity
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                EmeraldDark.copy(alpha = 0.72f),
                                EmeraldDark.copy(alpha = 0.34f),
                                EmeraldDark.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Diagonal Ajrak Red top-right ribbon corner accent
            Canvas(modifier = Modifier.fillMaxSize()) {
                val corner = Path().apply {
                    moveTo(size.width * 0.72f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.48f)
                    close()
                }
                drawPath(corner, color = AjrakRed.copy(alpha = 0.90f))
                drawLine(
                    color = GoldBright,
                    start = Offset(size.width * 0.72f, 0f),
                    end = Offset(size.width, size.height * 0.48f),
                    strokeWidth = 2.5.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(size.width * 0.79f, 0f),
                    end = Offset(size.width, size.height * 0.36f),
                    strokeWidth = 1.2.dp.toPx(),
                    // subtle woven stripe
                )
            }

            // Safe top bar: Brand pill & language switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(100),
                    color = EmeraldDark.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f))
                ) {
                    EnglishText(
                        text = "SMART SINDH",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(100),
                    color = CreamCard.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(100))
                        .clickable { onToggleLanguage() }
                        .testTag("auth_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = "Switch Language",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        EnglishText(
                            text = if (isSd) "English | سنڌي ✓" else "English ✓ | سنڌي",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Banner Title floating near bottom-left of Mohenjo-daro artwork
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, bottom = 36.dp)
            ) {
                EnglishText(
                    text = "Smart Sindh",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                SindhiText(
                    text = "سمارٽ سنڌ — ڀليڪار",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. MODERN CREAM CARD OVERLAPPING BANNER
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp)
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(28.dp),
            color = CreamCard,
            border = BorderStroke(1.dp, CreamOutline),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Login / Sign Up Pill Toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(100),
                    color = Color(0xFFEDE6D6),
                    border = BorderStroke(1.dp, CreamOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        AuthPillSwitch(
                            label = if (isSd) "لاگ ان" else "Login",
                            selected = selectedTab == 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_login"),
                            onClick = {
                                selectedTab = 0
                                localError = null
                                onClearError()
                            }
                        )
                        AuthPillSwitch(
                            label = if (isSd) "سائين اپ" else "Sign Up",
                            selected = selectedTab == 1,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_signup"),
                            onClick = {
                                selectedTab = 1
                                localError = null
                                onClearError()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Optional Name Field (Sign Up)
                if (selectedTab == 1) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; localError = null; onClearError() },
                        label = { EnglishText(if (isSd) "پورو نالو" else "Full Name", color = CharcoalMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it; localError = null; onClearError() },
                        label = { EnglishText(if (isSd) "فون نمبر" else "Phone Number", color = CharcoalMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_phone_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Email Address Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null; onClearError() },
                    label = { EnglishText(if (isSd) "اي ميل ايڊريس" else "Email Address", color = CharcoalMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password Field with visibility toggle
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null; onClearError() },
                    label = { EnglishText(if (isSd) "پاسورڊ" else "Password", color = CharcoalMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.testTag("auth_password_toggle")
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = CharcoalMuted
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input")
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Remember Me & Forgot Password Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { rememberMe = !rememberMe }
                            .padding(end = 6.dp)
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldPrimary,
                                checkmarkColor = Color.White,
                                uncheckedColor = CharcoalMuted
                            )
                        )
                        EnglishText(
                            text = "Remember Me",
                            style = MaterialTheme.typography.labelMedium,
                            color = CharcoalText,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (selectedTab == 0) {
                        TextButton(
                            onClick = {
                                forgotEmail = email
                                forgotResult = null
                                showForgotDialog = true
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            EnglishText(
                                text = "Forgot Password?",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Green Success Banner (e.g. after Sign Up)
                if (!feedback.successMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_success_banner"),
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPrimary.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Success",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            EnglishText(
                                text = feedback.successMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Inline Validation / Feedback Error
                val errorText = localError ?: feedback.errorMessage
                if (!errorText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_error_banner"),
                        shape = RoundedCornerShape(12.dp),
                        color = AjrakRed.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Error",
                                tint = AjrakRed,
                                modifier = Modifier.size(18.dp)
                            )
                            EnglishText(
                                text = errorText,
                                style = MaterialTheme.typography.bodySmall,
                                color = AjrakRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (selectedTab == 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                    EnglishText(
                        text = if (isSd) {
                            "پاسورڊ گهٽ ۾ گهٽ 7 اکر هجي ۽ ان ۾ انگريزي اکر ۽ نمبر شامل هجن."
                        } else {
                            "Password must be at least 7 characters and include both letters and numbers."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CharcoalMuted,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Emerald Submit Button: Login -> / Sign Up ->
                Button(
                    enabled = !feedback.isLoading && !isGoogleLoading,
                    onClick = {
                        val trimmedName = fullName.trim()
                        val trimmedEmail = email.trim()
                        val trimmedPass = password.trim()
                        val validEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
                        if (selectedTab == 0) {
                            if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
                                localError = if (isSd) "مهرباني ڪري اي ميل ۽ پاسورڊ داخل ڪريو." else "Please enter your email and password."
                            } else if (!validEmail) {
                                localError = if (isSd) "مهرباني ڪري درست اي ميل ايڊريس لکو." else "Please enter a valid email address."
                            } else {
                                localError = null
                                onLogin(trimmedEmail, trimmedPass)
                            }
                        } else {
                            val hasLetter = trimmedPass.any { it.isLetter() }
                            val hasDigit = trimmedPass.any { it.isDigit() }
                            when {
                                trimmedName.length < 2 -> {
                                    localError = if (isSd) "مهرباني ڪري پنهنجو پورو نالو لکو." else "Please enter your full name (at least 2 characters)."
                                }
                                !validEmail -> {
                                    localError = if (isSd) "مهرباني ڪري درست اي ميل ايڊريس لکو." else "Please enter a valid email address."
                                }
                                trimmedPass.length < 7 || !hasLetter || !hasDigit -> {
                                    localError = if (isSd) {
                                        "پاسورڊ گهٽ ۾ گهٽ 7 اکر هجي، جنهن ۾ اکر ۽ نمبر ٻئي شامل هجن."
                                    } else {
                                        "Password must be at least 7 characters long and contain both letters and numbers."
                                    }
                                }
                                else -> {
                                    localError = null
                                    onRegister(trimmedName, trimmedEmail, phoneNumber.trim(), trimmedPass)
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_submit_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = EmeraldPrimary.copy(alpha = 0.65f),
                        disabledContentColor = Color.White
                    )
                ) {
                    if (feedback.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        EnglishText(
                            text = if (selectedTab == 1) {
                                if (isSd) "اڪائونٽ ٺهي رهيو آهي..." else "Creating account..."
                            } else {
                                if (isSd) "سائين ان ٿي رهيو آهي..." else "Signing in..."
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        EnglishText(
                            text = if (selectedTab == 0) {
                                if (isSd) "لاگ ان" else "Login"
                            } else {
                                if (isSd) "سائين اپ" else "Sign Up"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // — OR — Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CreamOutline)
                    EnglishText(
                        text = "OR",
                        style = MaterialTheme.typography.labelSmall,
                        color = CharcoalMuted,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CreamOutline)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Google Sign-In (Credential Manager -> Firebase Auth)
                Button(
                    onClick = {
                        localError = null
                        isGoogleLoading = true
                        launchInteractiveGoogleSignIn(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = { user ->
                                isGoogleLoading = false
                                onGoogleAuthSuccess(user)
                            },
                            onAuthError = { msg ->
                                isGoogleLoading = false
                                localError = msg
                            },
                            onAuthCancelled = {
                                isGoogleLoading = false
                            }
                        )
                    },
                    enabled = !isGoogleLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent.copy(alpha = 0.22f),
                        contentColor = EmeraldDark
                    ),
                    border = BorderStroke(1.2.dp, GoldAccent)
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = EmeraldPrimary,
                            strokeWidth = 2.4.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            EnglishText(
                                text = "G",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        EnglishText(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                EnglishText(
                    text = "Sign in or create your free Smart Sindh account to continue.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CharcoalMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. Footer Greeting + Ajrak Emerald-Gold Trim
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EnglishText(
                text = "Welcome to Smart Sindh",
                style = MaterialTheme.typography.labelMedium,
                color = CharcoalMuted,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = AjrakRed,
                modifier = Modifier.size(15.dp)
            )
        }

        DeveloperSignatureFooter(
            modifier = Modifier
                .padding(top = 2.dp, bottom = 10.dp)
                .navigationBarsPadding()
        )

        AjrakBorderStrip(
            height = 10.dp,
            primaryColor = EmeraldPrimary,
            accentColor = GoldBright,
            backgroundColor = EmeraldDark
        )
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = CreamCard,
            title = {
                EnglishText(
                    text = "Reset Password",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldDark,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EnglishText(
                        text = "Enter your registered email address to receive reset guidance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalMuted
                    )
                    OutlinedTextField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = { EnglishText("Email Address") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = authTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!forgotResult.isNullOrBlank()) {
                        EnglishText(
                            text = forgotResult.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onForgotPasswordEmail(forgotEmail.trim()) { msg ->
                            forgotResult = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    EnglishText("Send", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    EnglishText("Close", color = CharcoalMuted)
                }
            }
        )
    }
}

@Composable
private fun AuthPillSwitch(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(100))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(100),
        color = if (selected) RoyalEmerald else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            EnglishText(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else CharcoalText,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EmeraldPrimary,
    unfocusedBorderColor = CreamOutline,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White.copy(alpha = 0.85f),
    focusedTextColor = CharcoalText,
    unfocusedTextColor = CharcoalText,
    cursorColor = EmeraldPrimary
)
