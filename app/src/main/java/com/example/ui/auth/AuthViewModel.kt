package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AuthFailureException
import com.example.data.auth.AuthRepository
import com.example.data.auth.AuthUser
import com.example.data.remote.FirestoreProvider
import com.example.ui.i18n.AuthErrorKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN,
    CREATE_ACCOUNT
}

enum class SignupType {
    EMAIL,
    QUICK
}

enum class AuthInfoKey {
    RESET_EMAIL_SENT,
    VERIFICATION_EMAIL_RESENT
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val signupType: SignupType = SignupType.EMAIL,
    val identifier: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isCheckingVerification: Boolean = false,
    val isResendingVerification: Boolean = false,
    val resendCooldownSeconds: Int = 0,
    val errorKey: AuthErrorKey? = null,
    val infoKey: AuthInfoKey? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = authRepository.authStateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = authRepository.currentUser
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var cooldownJob: Job? = null

    fun setMode(mode: AuthMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                identifier = "",
                password = "",
                errorKey = null,
                infoKey = null
            )
        }
    }

    fun setSignupType(type: SignupType) {
        _uiState.update {
            it.copy(
                signupType = type,
                identifier = "",
                errorKey = null,
                infoKey = null
            )
        }
    }

    fun onIdentifierChanged(value: String) {
        val state = _uiState.value
        val filtered = when {
            state.mode == AuthMode.CREATE_ACCOUNT && state.signupType == SignupType.QUICK ->
                value.replace(" ", "").lowercase().take(20)
            else ->
                value.replace(" ", "").take(100)
        }
        _uiState.update { it.copy(identifier = filtered, errorKey = null, infoKey = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value.take(64), errorKey = null, infoKey = null) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorKey = null, infoKey = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val identifierError = when (state.mode) {
            AuthMode.LOGIN -> AuthRepository.validateLoginIdentifier(state.identifier)
            AuthMode.CREATE_ACCOUNT -> when (state.signupType) {
                SignupType.EMAIL -> AuthRepository.validateEmail(state.identifier)
                SignupType.QUICK -> AuthRepository.validateUsername(state.identifier)
            }
        }
        if (identifierError != null) {
            _uiState.update { it.copy(errorKey = identifierError, infoKey = null) }
            return
        }

        AuthRepository.validatePassword(state.password)?.let { key ->
            _uiState.update { it.copy(errorKey = key, infoKey = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorKey = null, infoKey = null) }
            val result = when (state.mode) {
                AuthMode.LOGIN -> authRepository.signIn(state.identifier, state.password)
                AuthMode.CREATE_ACCOUNT -> when (state.signupType) {
                    SignupType.EMAIL -> authRepository.createEmailAccount(state.identifier, state.password)
                    SignupType.QUICK -> authRepository.createQuickAccount(state.identifier, state.password)
                }
            }

            result.onSuccess { user ->
                if (state.mode == AuthMode.CREATE_ACCOUNT) {
                    FirestoreProvider.seedDefaultCategoriesForUser(user.uid)
                    if (state.signupType == SignupType.EMAIL) {
                        startResendCooldown()
                    }
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        identifier = "",
                        password = "",
                        errorKey = null,
                        infoKey = null
                    )
                }
            }.onFailure { err ->
                val key = (err as? AuthFailureException)?.errorKey ?: if (state.mode == AuthMode.LOGIN) {
                    AuthErrorKey.LOGIN_FAILED
                } else {
                    AuthErrorKey.CREATE_FAILED
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorKey = key,
                        infoKey = null
                    )
                }
            }
        }
    }

    fun sendPasswordReset(emailInput: String) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorKey = null, infoKey = null) }
            val result = authRepository.sendPasswordReset(emailInput)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorKey = null,
                        infoKey = AuthInfoKey.RESET_EMAIL_SENT
                    )
                }
            }.onFailure { err ->
                val key = (err as? AuthFailureException)?.errorKey ?: AuthErrorKey.RESET_FAILED
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorKey = key,
                        infoKey = null
                    )
                }
            }
        }
    }

    fun checkEmailVerified() {
        if (_uiState.value.isCheckingVerification) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingVerification = true, errorKey = null, infoKey = null) }
            val result = authRepository.reloadAndCheckVerified()
            result.onSuccess { verified ->
                if (verified) {
                    _uiState.update {
                        it.copy(
                            isCheckingVerification = false,
                            errorKey = null,
                            infoKey = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isCheckingVerification = false,
                            errorKey = AuthErrorKey.EMAIL_NOT_VERIFIED_YET
                        )
                    }
                }
            }.onFailure { err ->
                val key = (err as? AuthFailureException)?.errorKey ?: AuthErrorKey.LOGIN_FAILED
                _uiState.update {
                    it.copy(
                        isCheckingVerification = false,
                        errorKey = key
                    )
                }
            }
        }
    }

    fun resendVerificationEmail() {
        val state = _uiState.value
        if (state.isResendingVerification || state.resendCooldownSeconds > 0) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResendingVerification = true, errorKey = null, infoKey = null) }
            val result = authRepository.resendVerificationEmail()
            result.onSuccess {
                startResendCooldown()
                _uiState.update {
                    it.copy(
                        isResendingVerification = false,
                        errorKey = null,
                        infoKey = AuthInfoKey.VERIFICATION_EMAIL_RESENT
                    )
                }
            }.onFailure { err ->
                val key = (err as? AuthFailureException)?.errorKey ?: AuthErrorKey.RESEND_FAILED
                _uiState.update {
                    it.copy(
                        isResendingVerification = false,
                        errorKey = key,
                        infoKey = null
                    )
                }
            }
        }
    }

    private fun startResendCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (remaining in 60 downTo 1) {
                _uiState.update { it.copy(resendCooldownSeconds = remaining) }
                delay(1_000L)
            }
            _uiState.update { it.copy(resendCooldownSeconds = 0) }
        }
    }

    suspend fun deleteAccountWithPassword(
        password: String,
        onDeleteCloudData: suspend (uid: String) -> Unit,
        onAfterDeleteLocalCleanup: suspend () -> Unit
    ): Result<Unit> {
        val result = authRepository.reauthenticateAndDeleteAccount(
            password = password,
            onDeleteCloudData = onDeleteCloudData
        )
        if (result.isSuccess) {
            onAfterDeleteLocalCleanup()
            cooldownJob?.cancel()
            _uiState.value = AuthUiState(mode = AuthMode.LOGIN)
        }
        return result
    }

    fun signOut() {
        cooldownJob?.cancel()
        authRepository.signOut()
        _uiState.value = AuthUiState(mode = AuthMode.LOGIN)
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
