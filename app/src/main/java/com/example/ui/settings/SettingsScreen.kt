package com.example.ui.settings

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.auth.AuthUser
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupPreview
import com.example.data.model.AccentColorOption
import com.example.data.model.AppLanguage
import com.example.data.model.LogoColorPreset
import com.example.data.model.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.repository.DatabaseSnapshot
import com.example.data.repository.SyncResult
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.security.PinDialogMode
import com.example.ui.security.PinSetupDialog
import com.example.ui.theme.TakaFlowTheme
import com.example.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DEVELOPER_FACEBOOK_URL = "https://www.facebook.com/munns2"
private const val SUPPORT_MAILTO_URI = "mailto:msdmunna77@gmail.com?subject=Takar%20Hisab%20Support"

private enum class ActiveSettingsSheet {
    MANAGE_ACCOUNT,
    APPEARANCE,
    SECURITY,
    BACKUP_EXPORT,
    ABOUT_SUPPORT
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    authUser: AuthUser,
    isCloudSynced: Boolean,
    isSyncing: Boolean,
    isBiometricAvailable: Boolean,
    onSyncNow: suspend () -> SyncResult,
    onSignOut: () -> Unit,
    onDeleteAccount: suspend (String) -> Result<Unit>,
    onOpenManageCategories: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPresetId: (String) -> Unit,
    onSelectCustomFlatHex: (String) -> Unit,
    onSelectCurrency: (String) -> Unit,
    onVerifyPin: suspend (String) -> Boolean,
    onSavePin: suspend (String) -> Unit,
    onClearPin: suspend () -> Unit,
    onSetBiometricEnabled: suspend (Boolean) -> Unit,
    onRequestSnapshot: suspend () -> DatabaseSnapshot,
    onConfirmRestore: suspend (DatabaseSnapshot, String?, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var activeSheet by remember { mutableStateOf<ActiveSettingsSheet?>(null) }
    var pendingRestorePreview by remember { mutableStateOf<BackupPreview?>(null) }
    var diagnosticErrorMsg by remember { mutableStateOf<String?>(null) }
    var showCustomCurrencyDialog by remember { mutableStateOf(false) }
    var showCustomAccentDialog by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var activePinDialogMode by remember { mutableStateOf<PinDialogMode?>(null) }
    var enableBiometricAfterPinSetup by remember { mutableStateOf(false) }

    fun openExternalUriSafely(uriString: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
            context.startActivity(intent)
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar(strings.externalAppUnavailable)
            }
        }
    }

    fun shareAppSafely() {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, strings.appName)
                putExtra(Intent.EXTRA_TEXT, strings.shareAppText)
            }
            context.startActivity(Intent.createChooser(sendIntent, strings.shareAppChooserTitle))
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar(strings.externalAppUnavailable)
            }
        }
    }

    // SAF Launcher: Export Full Backup (.json)
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val snapshot = onRequestSnapshot()
                    val json = withContext(Dispatchers.IO) {
                        BackupManager.buildPrettyJson(snapshot, preferences.currencySymbol)
                    }
                    val result = BackupManager.writeTextToUri(context, uri, json)
                    if (result.isSuccess) {
                        snackbarHostState.showSnackbar(
                            strings.backupExportedMsg(snapshot.transactions.size, snapshot.loanPersons.size)
                        )
                    } else {
                        val err = result.exceptionOrNull()
                        Log.e("TakaFlowBackup", "Export JSON stream write failed", err)
                        diagnosticErrorMsg = "${err?.javaClass?.simpleName ?: "Error"}: ${err?.message ?: "Failed to write file"}"
                    }
                } catch (t: Throwable) {
                    Log.e("TakaFlowBackup", "Export JSON exception", t)
                    diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message ?: "Export error"}"
                }
            }
        }
    }

    // SAF Launcher: Restore from Backup (.json)
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val readResult = BackupManager.readTextFromUri(context, uri)
                    readResult.onFailure { err ->
                        Log.e("TakaFlowBackup", "Read backup file failed", err)
                        diagnosticErrorMsg = "${err.javaClass.simpleName}: ${err.message ?: "File read error"}"
                    }.onSuccess { content ->
                        if (content.isBlank()) {
                            diagnosticErrorMsg = "IllegalArgumentException: Backup file is empty"
                            return@onSuccess
                        }
                        val parsed = withContext(Dispatchers.IO) {
                            BackupManager.parseAndValidateBackupJson(content)
                        }
                        parsed.onFailure { err ->
                            Log.e("TakaFlowBackup", "Parse backup JSON failed", err)
                            diagnosticErrorMsg = "${err.javaClass.simpleName}: ${err.message ?: "Schema error"}"
                        }.onSuccess { preview ->
                            pendingRestorePreview = preview
                        }
                    }
                } catch (t: Throwable) {
                    Log.e("TakaFlowBackup", "Import JSON exception", t)
                    diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message ?: "Import error"}"
                }
            }
        }
    }

    // SAF Launcher: Export Spreadsheet (.csv)
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val snapshot = onRequestSnapshot()
                    val csv = withContext(Dispatchers.IO) {
                        BackupManager.buildCsv(snapshot)
                    }
                    val result = BackupManager.writeTextToUri(context, uri, csv)
                    if (result.isSuccess) {
                        snackbarHostState.showSnackbar(
                            strings.csvExportedMsg(snapshot.transactions.size)
                        )
                    } else {
                        val err = result.exceptionOrNull()
                        Log.e("TakaFlowBackup", "Export CSV failed", err)
                        diagnosticErrorMsg = "${err?.javaClass?.simpleName ?: "Error"}: ${err?.message ?: "CSV export error"}"
                    }
                } catch (t: Throwable) {
                    Log.e("TakaFlowBackup", "Export CSV exception", t)
                    diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message ?: "Export CSV error"}"
                }
            }
        }
    }

    // Dynamic compact subtitles for scannable hub rows
    val themeSummary = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> strings.themeSystem
        ThemeMode.LIGHT -> strings.themeLight
        ThemeMode.DARK -> strings.themeDark
    }
    val accentSummary = if (preferences.isCustomActive) {
        preferences.customColorHex ?: strings.customColorTitle
    } else {
        if (preferences.language == AppLanguage.BN) preferences.selectedPreset.nameBn else preferences.selectedPreset.nameEn
    }
    val appearanceSubtitle = "$themeSummary • $accentSummary • ${preferences.currencySymbol}"

    val securitySubtitle = when {
        !preferences.isPinLockEnabled -> strings.securityStatusOff
        preferences.isBiometricEnabled && isBiometricAvailable -> strings.securityStatusPinBiometric
        else -> strings.securityStatusPin
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "settings_header") {
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Top Tappable Profile / Account Card
                item(key = "settings_profile_card") {
                    val avatarInitial = authUser.displayLabel.removePrefix("@").trim()
                        .firstOrNull()?.uppercaseChar()?.toString() ?: "U"
                    val isVerified = authUser.isEmailAccount
                    val badgeColor = if (isVerified) semantic.income else MaterialTheme.colorScheme.primary
                    val syncColor = if (isCloudSynced) semantic.income else semantic.warning

                    Surface(
                        onClick = { activeSheet = ActiveSettingsSheet.MANAGE_ACCOUNT },
                        shape = RoundedCornerShape(18.dp),
                        color = semantic.cardSurface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_account_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = avatarInitial,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = authUser.displayLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .testTag("settings_username_text")
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = badgeColor.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.30f)),
                                        modifier = Modifier.testTag("settings_account_badge")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isVerified) {
                                                    Icons.Rounded.VerifiedUser
                                                } else {
                                                    Icons.Rounded.Bolt
                                                },
                                                contentDescription = null,
                                                tint = badgeColor,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = if (isVerified) {
                                                    strings.accountBadgeVerifiedShort
                                                } else {
                                                    strings.accountBadgeQuickShort
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = badgeColor
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = syncColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isCloudSynced) strings.syncStatusSynced else strings.syncStatusOffline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = semantic.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = strings.manageAccountTitle,
                                tint = semantic.mutedText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Group 1 — Preferences (Categories, Appearance, inline Language toggle)
                item(key = "settings_group_preferences") {
                    SettingsGroupCard(title = strings.settingsGroupPreferences) {
                        HubNavigationRow(
                            icon = Icons.Rounded.Category,
                            iconTint = MaterialTheme.colorScheme.primary,
                            title = strings.settingsRowCategoriesTitle,
                            subtitle = strings.settingsRowCategoriesSubtitle,
                            testTag = "settings_manage_categories_button",
                            onClick = onOpenManageCategories
                        )
                        HorizontalDivider(
                            color = semantic.cardBorder,
                            modifier = Modifier.padding(start = 62.dp)
                        )
                        HubNavigationRow(
                            icon = Icons.Rounded.Palette,
                            iconTint = Color(preferences.resolvedAccentColorLong()),
                            title = strings.settingsRowAppearanceTitle,
                            subtitle = appearanceSubtitle,
                            testTag = "settings_appearance_row",
                            onClick = { activeSheet = ActiveSettingsSheet.APPEARANCE }
                        )
                        HorizontalDivider(
                            color = semantic.cardBorder,
                            modifier = Modifier.padding(start = 62.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(semantic.income.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = semantic.income,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = strings.settingsRowLanguageTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            CompactLanguagePill(
                                current = preferences.language,
                                onSelect = onSelectLanguage
                            )
                        }
                    }
                }

                // Group 2 — Security & Data
                item(key = "settings_group_security_data") {
                    SettingsGroupCard(title = strings.settingsGroupSecurityData) {
                        HubNavigationRow(
                            icon = Icons.Rounded.Lock,
                            iconTint = if (preferences.isPinLockEnabled) semantic.income else MaterialTheme.colorScheme.primary,
                            title = strings.settingsRowSecurityTitle,
                            subtitle = securitySubtitle,
                            testTag = "settings_security_row",
                            onClick = { activeSheet = ActiveSettingsSheet.SECURITY }
                        )
                        HorizontalDivider(
                            color = semantic.cardBorder,
                            modifier = Modifier.padding(start = 62.dp)
                        )
                        HubNavigationRow(
                            icon = Icons.Rounded.CloudUpload,
                            iconTint = semantic.warning,
                            title = strings.settingsRowBackupTitle,
                            subtitle = strings.settingsRowBackupSubtitle,
                            testTag = "settings_backup_row",
                            onClick = { activeSheet = ActiveSettingsSheet.BACKUP_EXPORT }
                        )
                    }
                }

                // Group 3 — Info & Community
                item(key = "settings_group_info_community") {
                    SettingsGroupCard(title = strings.settingsGroupInfoCommunity) {
                        HubNavigationRow(
                            icon = Icons.Rounded.Info,
                            iconTint = MaterialTheme.colorScheme.primary,
                            title = strings.settingsRowAboutTitle,
                            subtitle = strings.settingsRowAboutSubtitle,
                            testTag = "settings_about_row",
                            onClick = { activeSheet = ActiveSettingsSheet.ABOUT_SUPPORT }
                        )
                    }
                }
            }
        }
    }

    // Active Modal Bottom Sheet
    when (activeSheet) {
        ActiveSettingsSheet.MANAGE_ACCOUNT -> {
            ManageAccountSheet(
                authUser = authUser,
                isCloudSynced = isCloudSynced,
                isSyncing = isSyncing,
                onSyncNow = {
                    scope.launch {
                        val result = onSyncNow()
                        val msg = when (result) {
                            SyncResult.INITIAL_SYNC, SyncResult.SYNCED_UPDATES -> strings.syncResultSynced
                            SyncResult.UP_TO_DATE, SyncResult.THROTTLED -> strings.syncResultUpToDate
                            SyncResult.OFFLINE -> strings.syncResultOffline
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                },
                onSignOutClick = {
                    activeSheet = null
                    showSignOutConfirm = true
                },
                onDeleteAccountClick = {
                    activeSheet = null
                    showDeleteAccountDialog = true
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.APPEARANCE -> {
            AppearanceSheet(
                preferences = preferences,
                onSelectThemeMode = onSelectThemeMode,
                onSelectPresetId = onSelectPresetId,
                onSelectCustomFlatHex = onSelectCustomFlatHex,
                onOpenCustomAccentDialog = { showCustomAccentDialog = true },
                onSelectCurrency = onSelectCurrency,
                onOpenCustomCurrencyDialog = { showCustomCurrencyDialog = true },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.SECURITY -> {
            SecuritySheet(
                preferences = preferences,
                isBiometricAvailable = isBiometricAvailable,
                onTogglePin = { shouldEnable ->
                    enableBiometricAfterPinSetup = false
                    activePinDialogMode = if (shouldEnable) {
                        PinDialogMode.CREATE
                    } else {
                        PinDialogMode.DISABLE
                    }
                },
                onChangePin = {
                    enableBiometricAfterPinSetup = false
                    activePinDialogMode = PinDialogMode.CREATE
                },
                onToggleBiometric = { shouldEnable ->
                    if (shouldEnable && !preferences.isPinLockEnabled) {
                        enableBiometricAfterPinSetup = true
                        activePinDialogMode = PinDialogMode.CREATE
                        scope.launch {
                            snackbarHostState.showSnackbar(strings.biometricRequiresPinHint)
                        }
                    } else {
                        scope.launch {
                            onSetBiometricEnabled(shouldEnable)
                            snackbarHostState.showSnackbar(
                                if (shouldEnable) strings.biometricEnabledSnackbar else strings.biometricDisabledSnackbar
                            )
                        }
                    }
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.BACKUP_EXPORT -> {
            BackupExportSheet(
                onExportJson = {
                    activeSheet = null
                    val filename = "takar_hisab_backup_${DateUtils.todayIso()}.json"
                    try {
                        exportJsonLauncher.launch(filename)
                    } catch (t: Throwable) {
                        Log.e("TakaFlowBackup", "Export JSON SAF launch failed, trying MediaStore fallback", t)
                        scope.launch {
                            try {
                                val snapshot = onRequestSnapshot()
                                val json = withContext(Dispatchers.IO) {
                                    BackupManager.buildPrettyJson(snapshot, preferences.currencySymbol)
                                }
                                val res = BackupManager.saveBackupToDownloadsFallback(context, json, filename)
                                res.onSuccess { path ->
                                    snackbarHostState.showSnackbar("Backup saved: $path")
                                }.onFailure { err ->
                                    diagnosticErrorMsg = "${err.javaClass.simpleName}: ${err.message}"
                                }
                            } catch (err: Throwable) {
                                diagnosticErrorMsg = "${err.javaClass.simpleName}: ${err.message}"
                            }
                        }
                    }
                },
                onRestoreJson = {
                    activeSheet = null
                    try {
                        importJsonLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
                    } catch (t: Throwable) {
                        Log.e("TakaFlowBackup", "Import JSON SAF launch failed", t)
                        diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message}"
                    }
                },
                onExportCsv = {
                    activeSheet = null
                    try {
                        exportCsvLauncher.launch("takar_hisab_transactions_${DateUtils.todayIso()}.csv")
                    } catch (t: Throwable) {
                        Log.e("TakaFlowBackup", "Export CSV SAF launch failed", t)
                        diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message}"
                    }
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.ABOUT_SUPPORT -> {
            AboutSupportSheet(
                onOpenFacebook = { openExternalUriSafely(DEVELOPER_FACEBOOK_URL) },
                onContactSupport = { openExternalUriSafely(SUPPORT_MAILTO_URI) },
                onShareApp = { shareAppSafely() },
                onOpenPrivacyPolicy = {
                    activeSheet = null
                    showPrivacyPolicyDialog = true
                },
                onDismiss = { activeSheet = null }
            )
        }

        null -> Unit
    }

    // PIN Setup / Change / Disable Dialog
    activePinDialogMode?.let { mode ->
        PinSetupDialog(
            mode = mode,
            onVerifyCurrentPin = onVerifyPin,
            onSaveNewPin = { newPin ->
                onSavePin(newPin)
                val shouldAlsoEnableBio = enableBiometricAfterPinSetup
                enableBiometricAfterPinSetup = false
                if (shouldAlsoEnableBio && isBiometricAvailable) {
                    onSetBiometricEnabled(true)
                }
                activePinDialogMode = null
                snackbarHostState.showSnackbar(
                    if (shouldAlsoEnableBio) strings.biometricEnabledSnackbar else strings.pinEnabledSnackbar
                )
            },
            onDisablePin = {
                onClearPin()
                activePinDialogMode = null
                snackbarHostState.showSnackbar(strings.pinDisabledSnackbar)
            },
            onDismiss = {
                enableBiometricAfterPinSetup = false
                activePinDialogMode = null
            }
        )
    }

    // Privacy Policy & Terms Modal
    if (showPrivacyPolicyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyPolicyDialog = false })
    }

    // 2-Step Permanent Account Deletion Flow
    if (showDeleteAccountDialog) {
        DeleteAccountFlowDialog(
            accountLabel = authUser.displayLabel,
            onConfirmDelete = onDeleteAccount,
            onDismiss = { showDeleteAccountDialog = false }
        )
    }

    // Restore Confirmation Dialog
    pendingRestorePreview?.let { preview ->
        AlertDialog(
            onDismissRequest = { pendingRestorePreview = null },
            title = { Text(strings.restoreDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.restoreDialogBody,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.restoreCategoriesCount(preview.categoryCount), style = MaterialTheme.typography.labelLarge)
                    Text(strings.restoreTransactionsCount(preview.transactionCount), style = MaterialTheme.typography.labelLarge)
                    Text(strings.restoreLoansCount(preview.loanPersonCount, preview.loanEntryCount), style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = strings.restoreExportedAt(preview.exportedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.mutedText
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val toRestore = preview
                            pendingRestorePreview = null
                            scope.launch {
                                try {
                                    onConfirmRestore(toRestore.snapshot, toRestore.currency, false) // Merge
                                    snackbarHostState.showSnackbar(
                                        strings.restoredSuccessMsg(toRestore.transactionCount, toRestore.loanPersonCount)
                                    )
                                } catch (t: Throwable) {
                                    Log.e("TakaFlowBackup", "Restore execution exception", t)
                                    diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message ?: "Restore failed"}"
                                }
                            }
                        },
                        modifier = Modifier.testTag("confirm_restore_merge_button")
                    ) {
                        Text("Merge") // We will localize this
                    }
                    Button(
                        onClick = {
                            val toRestore = preview
                            pendingRestorePreview = null
                            scope.launch {
                                try {
                                    onConfirmRestore(toRestore.snapshot, toRestore.currency, true) // Replace
                                    snackbarHostState.showSnackbar(
                                        strings.restoredSuccessMsg(toRestore.transactionCount, toRestore.loanPersonCount)
                                    )
                                } catch (t: Throwable) {
                                    Log.e("TakaFlowBackup", "Restore execution exception", t)
                                    diagnosticErrorMsg = "${t.javaClass.simpleName}: ${t.message ?: "Restore failed"}"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = semantic.expense),
                        modifier = Modifier.testTag("confirm_restore_replace_button")
                    ) {
                        Text("Replace") // We will localize this
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRestorePreview = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showCustomCurrencyDialog) {
        var customText by remember { mutableStateOf(preferences.currencySymbol) }
        AlertDialog(
            onDismissRequest = { showCustomCurrencyDialog = false },
            title = { Text(strings.customCurrencyDialogTitle) },
            text = {
                OutlinedTextField(
                    value = customText,
                    onValueChange = { if (it.length <= 4) customText = it },
                    placeholder = { Text(strings.customCurrencyPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customText.trim().isNotEmpty()) {
                            onSelectCurrency(customText.trim())
                            showCustomCurrencyDialog = false
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCustomCurrencyDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showCustomAccentDialog) {
        val initialHex = preferences.customColorHex?.removePrefix("#") ?: "00B86B"
        CustomAccentColorDialog(
            initialHexWithoutHash = initialHex,
            onDismiss = { showCustomAccentDialog = false },
            onApply = { normalizedHex ->
                onSelectCustomFlatHex(normalizedHex)
                showCustomAccentDialog = false
            }
        )
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text(strings.signOutConfirmTitle) },
            text = {
                Text(strings.signOutConfirmBody(authUser.displayLabel))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.expense,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_sign_out_button")
                ) {
                    Text(strings.signOut)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Diagnostic Error Dialog
    diagnosticErrorMsg?.let { errorText ->
        AlertDialog(
            onDismissRequest = { diagnosticErrorMsg = null },
            title = { Text("Backup / Restore Error") },
            text = {
                SelectionContainer {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(errorText))
                        scope.launch { snackbarHostState.showSnackbar("Error details copied to clipboard") }
                        diagnosticErrorMsg = null
                    }
                ) {
                    Text("Copy Error")
                }
            },
            dismissButton = {
                TextButton(onClick = { diagnosticErrorMsg = null }) {
                    Text(strings.closeLabel)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = semantic.mutedText,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = semantic.cardSurface,
            border = BorderStroke(1.dp, semantic.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun HubNavigationRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = semantic.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = semantic.mutedText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CompactLanguagePill(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = semantic.elevatedSurface,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(AppLanguage.EN to "EN", AppLanguage.BN to "বাং").forEach { (lang, label) ->
                val selected = current == lang
                Surface(
                    onClick = { onSelect(lang) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) primary else Color.Transparent,
                    modifier = Modifier.testTag("settings_language_${lang.code.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else semantic.mutedText
                        )
                    }
                }
            }
        }
    }
}
