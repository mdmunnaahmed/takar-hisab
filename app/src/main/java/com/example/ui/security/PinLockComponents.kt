package com.example.ui.security

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen minimalist dark Compose PIN & Fingerprint Lock overlay shown on app launch / resume.
 * Auto-triggers BiometricPrompt when enabled, and shows a Fingerprint button in the bottom-left
 * keypad slot for 1-tap re-trigger anytime.
 */
@Composable
fun PinLockOverlay(
    onVerifyPin: suspend (String) -> Boolean,
    onUnlocked: () -> Unit,
    isBiometricAvailableAndEnabled: Boolean = false,
    onTriggerBiometric: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var entered by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }

    // Auto-trigger native Fingerprint prompt immediately when lock overlay appears
    LaunchedEffect(isBiometricAvailableAndEnabled) {
        if (isBiometricAvailableAndEnabled && onTriggerBiometric != null) {
            onTriggerBiometric()
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("pin_lock_overlay"),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            PinPadLayout(
                title = strings.pinEnterTitle,
                subtitle = strings.pinEnterSubtitle,
                enteredLength = entered.length,
                errorMessage = if (isError) strings.pinIncorrectError else null,
                showBiometricKey = isBiometricAvailableAndEnabled && onTriggerBiometric != null,
                onBiometricClick = { onTriggerBiometric?.invoke() },
                onDigit = { digit ->
                    if (checking || entered.length >= 4) return@PinPadLayout
                    isError = false
                    val next = entered + digit
                    entered = next
                    if (next.length == 4) {
                        checking = true
                        scope.launch {
                            val ok = onVerifyPin(next)
                            if (ok) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onUnlocked()
                            } else {
                                isError = true
                                delay(280)
                                entered = ""
                                checking = false
                            }
                        }
                    }
                },
                onBackspace = {
                    if (!checking && entered.isNotEmpty()) {
                        isError = false
                        entered = entered.dropLast(1)
                    }
                }
            )
        }
    }
}

enum class PinDialogMode {
    CREATE,
    DISABLE
}

/**
 * Reusable pure-Compose full-screen dialog for creating/changing or disabling the 4-digit PIN.
 */
@Composable
fun PinSetupDialog(
    mode: PinDialogMode,
    onVerifyCurrentPin: suspend (String) -> Boolean,
    onSaveNewPin: suspend (String) -> Unit,
    onDisablePin: suspend () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var stepConfirm by remember { mutableStateOf(false) }
    var firstPin by remember { mutableStateOf("") }
    var entered by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val title = when {
        mode == PinDialogMode.DISABLE -> strings.pinDisableTitle
        stepConfirm -> strings.pinConfirmTitle
        else -> strings.pinCreateTitle
    }
    val subtitle = when {
        mode == PinDialogMode.DISABLE -> strings.pinDisableSubtitle
        stepConfirm -> strings.pinConfirmSubtitle
        else -> strings.pinCreateSubtitle
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pin_setup_dialog"),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .testTag("pin_setup_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.cancel,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    PinPadLayout(
                        title = title,
                        subtitle = subtitle,
                        enteredLength = entered.length,
                        errorMessage = errorMessage,
                        showBiometricKey = false,
                        onBiometricClick = {},
                        onDigit = { digit ->
                            if (busy || entered.length >= 4) return@PinPadLayout
                            errorMessage = null
                            val next = entered + digit
                            entered = next
                            if (next.length == 4) {
                                busy = true
                                scope.launch {
                                    when (mode) {
                                        PinDialogMode.DISABLE -> {
                                            val ok = onVerifyCurrentPin(next)
                                            if (ok) {
                                                onDisablePin()
                                            } else {
                                                errorMessage = strings.pinIncorrectError
                                                delay(260)
                                                entered = ""
                                                busy = false
                                            }
                                        }
                                        PinDialogMode.CREATE -> {
                                            if (!stepConfirm) {
                                                firstPin = next
                                                delay(120)
                                                entered = ""
                                                stepConfirm = true
                                                busy = false
                                            } else if (next == firstPin) {
                                                onSaveNewPin(next)
                                            } else {
                                                errorMessage = strings.pinMismatchError
                                                delay(300)
                                                firstPin = ""
                                                entered = ""
                                                stepConfirm = false
                                                busy = false
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        onBackspace = {
                            if (!busy && entered.isNotEmpty()) {
                                errorMessage = null
                                entered = entered.dropLast(1)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PinPadLayout(
    title: String,
    subtitle: String,
    enteredLength: Int,
    errorMessage: String?,
    showBiometricKey: Boolean,
    onBiometricClick: () -> Unit,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val primary = MaterialTheme.colorScheme.primary
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = semantic.mutedText,
                textAlign = TextAlign.Center
            )
        }

        // 4 PIN Indicator Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            repeat(4) { index ->
                val filled = index < enteredLength
                val dotColor by animateColorAsState(
                    targetValue = when {
                        errorMessage != null -> semantic.expense
                        filled -> primary
                        else -> semantic.cardBorder
                    },
                    animationSpec = tween(140),
                    label = "pinDot"
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (filled) dotColor else semantic.elevatedSurface)
                ) {
                    if (!filled) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = CircleShape,
                            color = semantic.elevatedSurface,
                            border = BorderStroke(1.5.dp, dotColor)
                        ) {}
                    }
                }
            }
        }

        AnimatedVisibility(visible = errorMessage != null) {
            Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = semantic.expense,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Minimalist Numeric Keypad (1-9, fingerprint/blank, 0, backspace)
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            rows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    row.forEach { digit ->
                        PinDigitKey(
                            digit = digit,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDigit(digit)
                            }
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBiometricKey) {
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBiometricClick()
                        },
                        shape = CircleShape,
                        color = primary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.36f)),
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("pin_key_biometric")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = strings.biometricKeypadAction,
                                tint = primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(72.dp))
                }

                PinDigitKey(
                    digit = "0",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDigit("0")
                    }
                )

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBackspace()
                        }
                        .testTag("pin_key_backspace"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = strings.pinBackspaceAction,
                        tint = semantic.mutedText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    digit: String,
    onClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier
            .size(72.dp)
            .testTag("pin_key_$digit")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
