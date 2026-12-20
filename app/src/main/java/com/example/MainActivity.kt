package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.AuthRepository
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirestoreProvider
import com.example.data.repository.FinanceRepository
import com.example.ui.MainViewModel
import com.example.ui.TakaFlowApp
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.EmailVerificationScreen
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.security.BiometricHelper
import com.example.ui.security.PinLockOverlay
import com.example.ui.theme.TakaFlowAppTheme
import kotlinx.coroutines.launch

/**
 * Extends FragmentActivity (required for androidx.biometric.BiometricPrompt with Compose).
 */
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Cloud Firestore with offline PersistentCacheSettings before any cache reads
        val firestore = FirestoreProvider.getInstance()
        val authRepository = AuthRepository()
        val preferencesRepository = UserPreferencesRepository(applicationContext)
        val authViewModelFactory = AuthViewModel.Factory(authRepository)

        setContent {
            val scope = rememberCoroutineScope()
            val preferences by preferencesRepository.userPreferencesFlow
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
            val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
            val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

            // Lightweight session PIN/Biometric lock state: locks on cold launch & resume from background
            var isSessionUnlocked by rememberSaveable { mutableStateOf(false) }
            var wentToBackground by remember { mutableStateOf(false) }
            var resumeSyncTick by remember { mutableStateOf(0) }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, preferences.isPinLockEnabled) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> {
                            wentToBackground = true
                        }
                        Lifecycle.Event.ON_START -> {
                            if (wentToBackground) {
                                if (preferences.isPinLockEnabled) {
                                    isSessionUnlocked = false
                                }
                                resumeSyncTick++
                            }
                            wentToBackground = false
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            TakaFlowAppTheme(
                preferences = preferences
            ) {
                val strings = LocalAppStrings.current
                val haptics = LocalHapticFeedback.current
                val signedInUser = currentUser
                val showPinOverlay = signedInUser != null &&
                    !signedInUser.requiresEmailVerification &&
                    preferences.isPinLockEnabled &&
                    !isSessionUnlocked

                val biometricAvailable = remember { BiometricHelper.isBiometricAvailable(this@MainActivity) }
                val biometricReady = biometricAvailable && preferences.isBiometricEnabled

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        signedInUser == null -> {
                            AuthScreen(
                                uiState = authUiState,
                                currentLanguage = preferences.language,
                                onSelectLanguage = { lang ->
                                    scope.launch { preferencesRepository.setLanguage(lang) }
                                },
                                onSelectMode = authViewModel::setMode,
                                onSelectSignupType = authViewModel::setSignupType,
                                onIdentifierChanged = authViewModel::onIdentifierChanged,
                                onPasswordChanged = authViewModel::onPasswordChanged,
                                onSubmit = authViewModel::submit,
                                onSendPasswordReset = authViewModel::sendPasswordReset
                            )
                        }
                        signedInUser.requiresEmailVerification -> {
                            EmailVerificationScreen(
                                email = signedInUser.email,
                                uiState = authUiState,
                                currentLanguage = preferences.language,
                                onSelectLanguage = { lang ->
                                    scope.launch { preferencesRepository.setLanguage(lang) }
                                },
                                onCheckVerified = authViewModel::checkEmailVerified,
                                onResendEmail = authViewModel::resendVerificationEmail,
                                onChangeAccount = authViewModel::signOut
                            )
                        }
                        else -> {
                            // Instant-open: keyed strictly by UID so switching accounts cleanly resets repository
                            key(signedInUser.uid) {
                                val mainFactory = remember(signedInUser.uid) {
                                    val repository = FinanceRepository(
                                        uid = signedInUser.uid,
                                        preferencesRepository = preferencesRepository,
                                        firestore = firestore
                                    )
                                    MainViewModel.Factory(repository, preferencesRepository)
                                }
                                val mainViewModel: MainViewModel = viewModel(
                                    key = "main_${signedInUser.uid}",
                                    factory = mainFactory
                                )

                                // Trigger throttled 1-read delta sync when returning from background
                                androidx.compose.runtime.LaunchedEffect(resumeSyncTick) {
                                    if (resumeSyncTick > 0) {
                                        mainViewModel.triggerBackgroundSync()
                                    }
                                }

                                TakaFlowApp(
                                    viewModel = mainViewModel,
                                    authUser = signedInUser,
                                    isBiometricAvailable = biometricAvailable,
                                    onSignOut = {
                                        isSessionUnlocked = false
                                        authViewModel.signOut()
                                    },
                                    onDeleteAccount = { password ->
                                        authViewModel.deleteAccountWithPassword(
                                            password = password,
                                            onDeleteCloudData = { uid ->
                                                FinanceRepository.deleteAllUserDataForUid(uid, firestore)
                                            },
                                            onAfterDeleteLocalCleanup = {
                                                isSessionUnlocked = false
                                                preferencesRepository.clearAllOnAccountDeleted()
                                            }
                                        )
                                    },
                                    onPinConfiguredInSession = {
                                        isSessionUnlocked = true
                                    }
                                )
                            }
                        }
                    }

                    if (showPinOverlay) {
                        PinLockOverlay(
                            onVerifyPin = { pin -> preferencesRepository.verifyPin(pin) },
                            onUnlocked = { isSessionUnlocked = true },
                            isBiometricAvailableAndEnabled = biometricReady,
                            onTriggerBiometric = {
                                BiometricHelper.authenticate(
                                    activity = this@MainActivity,
                                    title = strings.biometricPromptTitle,
                                    subtitle = strings.biometricPromptSubtitle,
                                    negativeButtonText = strings.biometricPromptUsePin,
                                    onSuccess = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        isSessionUnlocked = true
                                    },
                                    onFallbackToPin = {
                                        // Stay smoothly on the 4-digit PIN pad
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
