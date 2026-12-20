package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.auth.AuthFailureException
import com.example.ui.i18n.AuthErrorKey
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import kotlinx.coroutines.launch

@Composable
internal fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("privacy_policy_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GppGood,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = strings.privacyPolicyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PrivacySectionBlock(
                    heading = strings.privacyDisclaimerHeading,
                    body = strings.privacyDisclaimerBody
                )
                HorizontalDivider(color = semantic.cardBorder)
                PrivacySectionBlock(
                    heading = strings.privacyDataHeading,
                    body = strings.privacyDataBody
                )
                HorizontalDivider(color = semantic.cardBorder)
                PrivacySectionBlock(
                    heading = strings.privacyDeletionHeading,
                    body = strings.privacyDeletionBody
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("privacy_policy_close_button")
            ) {
                Text(strings.closeLabel)
            }
        }
    )
}

@Composable
private fun PrivacySectionBlock(
    heading: String,
    body: String
) {
    val semantic = TakaFlowTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = semantic.mutedText
        )
    }
}

/**
 * Play Store-compliant 2-step permanent account & cloud data deletion flow:
 * Step 1: Clear irreversible warning.
 * Step 2: Re-enter current password to re-authenticate with Firebase Auth before wiping
 * all Firestore subcollections (transactions, categories, loans) and deleting the user account.
 */
@Composable
internal fun DeleteAccountFlowDialog(
    accountLabel: String,
    onConfirmDelete: suspend (String) -> Result<Unit>,
    onDismiss: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(1) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (step == 1) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) onDismiss() },
            modifier = Modifier.testTag("delete_account_step1_dialog"),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = semantic.expense
                    )
                    Text(
                        text = strings.deleteAccountStep1Title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = semantic.elevatedSurface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = accountLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Text(
                        text = strings.deleteAccountStep1Body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.mutedText
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { step = 2 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.expense,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delete_account_continue_button")
                ) {
                    Text(strings.deleteAccountContinue)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) onDismiss() },
            modifier = Modifier.testTag("delete_account_step2_dialog"),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = semantic.expense
                    )
                    Text(
                        text = strings.deleteAccountStep2Title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.deleteAccountStep2Body,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.mutedText
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        enabled = !isDeleting,
                        label = { Text(strings.authPasswordLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPassword) strings.authHidePassword else strings.authShowPassword
                                )
                            }
                        },
                        visualTransformation = if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        singleLine = true,
                        isError = errorMessage != null,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_password_input")
                    )

                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = semantic.expense
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDeleting && password.isNotEmpty(),
                    onClick = {
                        isDeleting = true
                        errorMessage = null
                        scope.launch {
                            val result = onConfirmDelete(password)
                            result.onSuccess {
                                onDismiss()
                            }.onFailure { err ->
                                isDeleting = false
                                val key = (err as? AuthFailureException)?.errorKey
                                    ?: AuthErrorKey.DELETE_FAILED
                                errorMessage = strings.authErrorMessage(key)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.expense,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delete_account_permanent_button")
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.deleteAccountDeleting)
                    } else {
                        Text(strings.deleteAccountPermanentAction)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
internal fun CustomAccentColorDialog(
    initialHexWithoutHash: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    var hexDigits by remember { mutableStateOf(initialHexWithoutHash.uppercase().take(6)) }

    val parsedColorLong = remember(hexDigits) {
        if (hexDigits.length == 6 && Regex("^[0-9A-F]{6}$").matches(hexDigits)) {
            hexDigits.toLongOrNull(16)?.let { 0xFF000000L or it }
        } else null
    }
    val isValid = parsedColorLong != null
    val previewColor = parsedColorLong?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    val previewOnColor = if (previewColor.luminance() > 0.52f) Color(0xFF041312) else Color.White

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ColorLens,
                    contentDescription = null,
                    tint = previewColor
                )
                Text(strings.customColorDialogTitle)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = previewColor,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .testTag("custom_color_live_preview")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.customColorLivePreview,
                                style = MaterialTheme.typography.labelMedium,
                                color = previewOnColor.copy(alpha = 0.8f)
                            )
                            Text(
                                text = if (isValid) "#$hexDigits" else strings.customColorInvalidHex,
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = previewOnColor
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = previewOnColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = previewOnColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = hexDigits,
                    onValueChange = { raw ->
                        val cleaned = raw
                            .removePrefix("#")
                            .uppercase()
                            .filter { it in '0'..'9' || it in 'A'..'F' }
                            .take(6)
                        hexDigits = cleaned
                    },
                    label = { Text(strings.customColorHexLabel) },
                    prefix = {
                        Text(
                            text = "#",
                            style = MaterialTheme.typography.titleMedium,
                            color = previewColor,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    placeholder = { Text("00D4AA") },
                    isError = hexDigits.isNotEmpty() && !isValid,
                    supportingText = {
                        if (hexDigits.isNotEmpty() && !isValid) {
                            Text(strings.customColorHexError)
                        } else {
                            Text(strings.customColorExample)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_hex_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        onApply("#$hexDigits")
                    }
                },
                enabled = isValid,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("apply_custom_hex_button")
            ) {
                Text(strings.apply)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}
