package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.SegmentedTabControl
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectMode: (AuthMode) -> Unit,
    onSelectSignupType: (SignupType) -> Unit,
    onIdentifierChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSendPasswordReset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val primary = MaterialTheme.colorScheme.primary
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.14f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.5f, size.height * 0.14f)
                )
            }
            .safeDrawingPadding()
            .imePadding()
    ) {
        // Sleek compact pill toggle (EN | বাং) in top-right corner
        LanguagePillToggle(
            selectedLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 64.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // App Branding Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_logo),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.authSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = semantic.mutedText,
                    textAlign = TextAlign.Center
                )
            }

            // Main Auth Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = semantic.cardSurface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SegmentedTabControl(
                        items = listOf(
                            AuthMode.LOGIN to strings.authLogin,
                            AuthMode.CREATE_ACCOUNT to strings.authCreateAccount
                        ),
                        selected = uiState.mode,
                        onSelect = onSelectMode,
                        testTagPrefix = "auth_mode"
                    )

                    // Create Account 2-Pill Mode Selector: Email (Verified) vs Quick (Username)
                    AnimatedVisibility(visible = uiState.mode == AuthMode.CREATE_ACCOUNT) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SignupModePill(
                                    label = strings.authSignupModeEmail,
                                    selected = uiState.signupType == SignupType.EMAIL,
                                    onClick = { onSelectSignupType(SignupType.EMAIL) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "auth_signup_email_pill"
                                )
                                SignupModePill(
                                    label = strings.authSignupModeQuick,
                                    selected = uiState.signupType == SignupType.QUICK,
                                    onClick = { onSelectSignupType(SignupType.QUICK) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "auth_signup_quick_pill"
                                )
                            }

                            AnimatedVisibility(visible = uiState.signupType == SignupType.QUICK) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = semantic.warning.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = semantic.warning,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.authQuickAccountWarning,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = semantic.warning
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dynamic Primary Identifier Field (Username or Email / Email / Username)
                    val isEmailSignup = uiState.mode == AuthMode.CREATE_ACCOUNT && uiState.signupType == SignupType.EMAIL
                    val isQuickSignup = uiState.mode == AuthMode.CREATE_ACCOUNT && uiState.signupType == SignupType.QUICK

                    val fieldLabel = when {
                        uiState.mode == AuthMode.LOGIN -> strings.authUsernameOrEmailLabel
                        isEmailSignup -> strings.authEmailLabel
                        else -> strings.authUsernameLabel
                    }
                    val fieldPlaceholder = when {
                        uiState.mode == AuthMode.LOGIN -> strings.authUsernameOrEmailPlaceholder
                        isEmailSignup -> strings.authEmailPlaceholder
                        else -> strings.authUsernamePlaceholder
                    }
                    val leadingIcon = when {
                        isEmailSignup -> Icons.Rounded.Email
                        isQuickSignup -> Icons.Rounded.AlternateEmail
                        else -> Icons.Rounded.Person
                    }

                    OutlinedTextField(
                        value = uiState.identifier,
                        onValueChange = onIdentifierChanged,
                        label = { Text(fieldLabel) },
                        placeholder = { Text(fieldPlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = leadingIcon,
                                contentDescription = null,
                                tint = primary
                            )
                        },
                        supportingText = if (isQuickSignup) {
                            {
                                Text(
                                    text = strings.authUsernameHint,
                                    color = semantic.mutedText
                                )
                            }
                        } else null,
                        singleLine = true,
                        enabled = !uiState.isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (isQuickSignup) KeyboardType.Ascii else KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primary,
                            unfocusedBorderColor = semantic.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input")
                    )

                    // Password Field
                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = onPasswordChanged,
                        label = { Text(strings.authPasswordLabel) },
                        placeholder = { Text(strings.authPasswordPlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = primary
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("auth_toggle_password")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (passwordVisible) {
                                        strings.authHidePassword
                                    } else {
                                        strings.authShowPassword
                                    },
                                    tint = semantic.mutedText
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        enabled = !uiState.isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primary,
                            unfocusedBorderColor = semantic.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    // Forgot Password link on Login screen
                    if (uiState.mode == AuthMode.LOGIN) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            TextButton(
                                onClick = {
                                    if (uiState.identifier.isNotBlank() && !uiState.identifier.contains("@")) {
                                        // Show inline note immediately if they typed a quick username
                                        onSendPasswordReset(uiState.identifier)
                                    } else {
                                        showForgotDialog = true
                                    }
                                },
                                enabled = !uiState.isLoading,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .testTag("auth_forgot_password_button")
                            ) {
                                Text(
                                    text = strings.authForgotPassword,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Positive Info Banner (e.g., reset email sent)
                    val resolvedInfo = when (uiState.infoKey) {
                        AuthInfoKey.RESET_EMAIL_SENT -> strings.authResetSentMessage
                        AuthInfoKey.VERIFICATION_EMAIL_RESENT -> strings.authResendSuccess
                        null -> null
                    }
                    AnimatedVisibility(visible = resolvedInfo != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = semantic.income.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, semantic.income.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_info_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = semantic.income,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = resolvedInfo.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.income,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Friendly Error Message Banner (switches instantaneously on EN/BN toggle!)
                    val resolvedError = uiState.errorKey?.let { strings.authErrorMessage(it) }
                    AnimatedVisibility(visible = resolvedError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = semantic.expense.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, semantic.expense.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = semantic.expense,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = resolvedError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.expense,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Primary Submit CTA
                    Button(
                        onClick = onSubmit,
                        enabled = !uiState.isLoading &&
                            uiState.identifier.isNotBlank() &&
                            uiState.password.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (uiState.mode == AuthMode.LOGIN) {
                                    strings.authSigningIn
                                } else {
                                    strings.authCreatingAccount
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = if (uiState.mode == AuthMode.LOGIN) {
                                    strings.authLogin
                                } else {
                                    strings.authCreateAccount
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Offline-first + Cloud Sync reassurance footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = strings.cloudOfflineTagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.mutedText
                )
            }
        }
    }

    if (showForgotDialog) {
        var resetEmail by remember(uiState.identifier) {
            mutableStateOf(if (uiState.identifier.contains("@")) uiState.identifier else "")
        }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text(strings.authResetDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.authResetDialogSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.mutedText
                    )
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it.replace(" ", "").take(100) },
                        label = { Text(strings.authEmailLabel) },
                        placeholder = { Text(strings.authEmailPlaceholder) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_reset_email_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showForgotDialog = false
                        onSendPasswordReset(resetEmail)
                    },
                    modifier = Modifier.testTag("auth_reset_send_button")
                ) {
                    Text(strings.authSendResetLink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
fun EmailVerificationScreen(
    email: String,
    uiState: AuthUiState,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCheckVerified: () -> Unit,
    onResendEmail: () -> Unit,
    onChangeAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        LanguagePillToggle(
            selectedLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkEmailRead,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Text(
                text = strings.authVerifyTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = semantic.cardSurface,
                border = BorderStroke(1.dp, primary.copy(alpha = 0.35f))
            ) {
                Text(
                    text = email,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Text(
                text = strings.authVerifySubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = semantic.mutedText,
                textAlign = TextAlign.Center
            )

            val resolvedInfo = if (uiState.infoKey == AuthInfoKey.VERIFICATION_EMAIL_RESENT) {
                strings.authResendSuccess
            } else null
            AnimatedVisibility(visible = resolvedInfo != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = semantic.income.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, semantic.income.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = resolvedInfo.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.income,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            val resolvedError = uiState.errorKey?.let { strings.authErrorMessage(it) }
            AnimatedVisibility(visible = resolvedError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = semantic.expense.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, semantic.expense.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = resolvedError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.expense,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = onCheckVerified,
                enabled = !uiState.isCheckingVerification,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("verify_continue_button")
            ) {
                if (uiState.isCheckingVerification) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(strings.authVerifyChecking, fontWeight = FontWeight.SemiBold)
                } else {
                    Text(strings.authVerifyContinueButton, fontWeight = FontWeight.SemiBold)
                }
            }

            OutlinedButton(
                onClick = onResendEmail,
                enabled = !uiState.isResendingVerification && uiState.resendCooldownSeconds == 0,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("verify_resend_button")
            ) {
                Text(
                    text = if (uiState.resendCooldownSeconds > 0) {
                        strings.resendCooldownLabel(uiState.resendCooldownSeconds)
                    } else {
                        strings.authResendEmail
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(
                onClick = onChangeAccount,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("verify_change_account_button")
            ) {
                Text(
                    text = strings.authChangeAccount,
                    color = semantic.mutedText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SignupModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val semantic = TakaFlowTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    val bg by animateColorAsState(
        targetValue = if (selected) primary.copy(alpha = 0.16f) else semantic.elevatedSurface.copy(alpha = 0.6f),
        animationSpec = tween(160),
        label = "signupPillBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) primary else semantic.cardBorder,
        animationSpec = tween(160),
        label = "signupPillBorder"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) primary else semantic.mutedText,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LanguagePillToggle(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.testTag("auth_language_toggle"),
        shape = RoundedCornerShape(24.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            LanguagePillOption(
                label = "EN",
                selected = selectedLanguage == AppLanguage.EN,
                primary = primary,
                mutedText = semantic.mutedText,
                onClick = { onSelectLanguage(AppLanguage.EN) },
                testTag = "auth_lang_en"
            )
            LanguagePillOption(
                label = "বাং",
                selected = selectedLanguage == AppLanguage.BN,
                primary = primary,
                mutedText = semantic.mutedText,
                onClick = { onSelectLanguage(AppLanguage.BN) },
                testTag = "auth_lang_bn"
            )
        }
    }
}

@Composable
private fun LanguagePillOption(
    label: String,
    selected: Boolean,
    primary: Color,
    mutedText: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val bg by animateColorAsState(
        targetValue = if (selected) primary.copy(alpha = 0.2f) else Color.Transparent,
        animationSpec = tween(160),
        label = "langPillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) primary else mutedText,
        animationSpec = tween(160),
        label = "langPillFg"
    )
    Box(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg
        )
    }
}
