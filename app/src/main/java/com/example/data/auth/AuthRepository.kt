package com.example.data.auth

import android.util.Patterns
import com.example.ui.i18n.AuthErrorKey
import com.example.util.awaitResult
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.map

data class AuthUser(
    val uid: String,
    val username: String,
    val email: String,
    val isEmailAccount: Boolean,
    val isEmailVerified: Boolean
) {
    val displayLabel: String
        get() = if (isEmailAccount) email else "@$username"

    val requiresEmailVerification: Boolean
        get() = isEmailAccount && !isEmailVerified
}

class AuthFailureException(
    val errorKey: AuthErrorKey,
    cause: Throwable? = null
) : Exception(errorKey.name, cause)

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = Firebase.auth
) {
    private val manualRefreshTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 4)

    companion object {
        const val SYNTHETIC_DOMAIN = "@takaflow.app"
        private val USERNAME_REGEX = Regex("^[a-z0-9_]{3,20}$")

        fun sanitizeUsername(raw: String): String = raw.trim().lowercase()

        fun sanitizeEmail(raw: String): String = raw.trim().lowercase()

        fun isEmailInput(raw: String): Boolean = raw.trim().contains("@")

        fun validateUsername(raw: String): AuthErrorKey? {
            val cleaned = sanitizeUsername(raw)
            return when {
                cleaned.isEmpty() -> AuthErrorKey.USERNAME_EMPTY
                cleaned.contains(" ") -> AuthErrorKey.USERNAME_SPACES
                cleaned.length < 3 -> AuthErrorKey.USERNAME_TOO_SHORT
                cleaned.length > 20 -> AuthErrorKey.USERNAME_TOO_LONG
                !USERNAME_REGEX.matches(cleaned) -> AuthErrorKey.USERNAME_INVALID_CHARS
                else -> null
            }
        }

        fun validateEmail(raw: String): AuthErrorKey? {
            val cleaned = sanitizeEmail(raw)
            return when {
                cleaned.isEmpty() -> AuthErrorKey.EMAIL_EMPTY
                cleaned.endsWith(SYNTHETIC_DOMAIN) -> AuthErrorKey.EMAIL_INVALID
                !Patterns.EMAIL_ADDRESS.matcher(cleaned).matches() -> AuthErrorKey.EMAIL_INVALID
                else -> null
            }
        }

        fun validateLoginIdentifier(raw: String): AuthErrorKey? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return AuthErrorKey.IDENTIFIER_EMPTY
            return if (trimmed.contains("@")) {
                if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
                    AuthErrorKey.EMAIL_INVALID
                } else {
                    null
                }
            } else {
                validateUsername(trimmed)
            }
        }

        fun validatePassword(password: String): AuthErrorKey? {
            return when {
                password.isEmpty() -> AuthErrorKey.PASSWORD_EMPTY
                password.length < 6 -> AuthErrorKey.PASSWORD_TOO_SHORT
                else -> null
            }
        }

        fun toSyntheticEmail(username: String): String =
            "${sanitizeUsername(username)}$SYNTHETIC_DOMAIN"

        fun fromFirebaseUser(user: FirebaseUser): AuthUser {
            val rawEmail = user.email.orEmpty().trim().lowercase()
            val isQuickSynthetic = rawEmail.endsWith(SYNTHETIC_DOMAIN)
            val extractedUsername = rawEmail
                .substringBefore("@")
                .takeIf { it.isNotBlank() }
                ?: "user"
            return AuthUser(
                uid = user.uid,
                username = extractedUsername,
                email = rawEmail,
                isEmailAccount = !isQuickSynthetic && rawEmail.isNotBlank(),
                isEmailVerified = isQuickSynthetic || user.isEmailVerified
            )
        }
    }

    val currentUser: AuthUser?
        get() = firebaseAuth.currentUser?.let(::fromFirebaseUser)

    private val listenerFlow: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.let(::fromFirebaseUser))
        }
        firebaseAuth.addAuthStateListener(listener)
        trySend(firebaseAuth.currentUser?.let(::fromFirebaseUser))
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    val authStateFlow: Flow<AuthUser?> = merge(
        listenerFlow,
        manualRefreshTrigger.map { firebaseAuth.currentUser?.let(::fromFirebaseUser) }
    )

    suspend fun signIn(identifier: String, password: String): Result<AuthUser> {
        validateLoginIdentifier(identifier)?.let { return Result.failure(AuthFailureException(it)) }
        validatePassword(password)?.let { return Result.failure(AuthFailureException(it)) }

        val resolvedEmail = if (isEmailInput(identifier)) {
            sanitizeEmail(identifier)
        } else {
            toSyntheticEmail(identifier)
        }

        return try {
            val result = firebaseAuth
                .signInWithEmailAndPassword(resolvedEmail, password)
                .awaitResult()
            val user = result.user
                ?: return Result.failure(AuthFailureException(AuthErrorKey.LOGIN_FAILED))
            val authUser = fromFirebaseUser(user)
            manualRefreshTrigger.tryEmit(Unit)
            Result.success(authUser)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(
                AuthFailureException(
                    mapAuthErrorKey(e, isRegistration = false, isEmailMode = isEmailInput(identifier)),
                    e
                )
            )
        }
    }

    suspend fun createEmailAccount(email: String, password: String): Result<AuthUser> {
        validateEmail(email)?.let { return Result.failure(AuthFailureException(it)) }
        validatePassword(password)?.let { return Result.failure(AuthFailureException(it)) }

        val cleanedEmail = sanitizeEmail(email)
        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(cleanedEmail, password)
                .awaitResult()
            val user = result.user
                ?: return Result.failure(AuthFailureException(AuthErrorKey.CREATE_FAILED))
            try {
                user.sendEmailVerification().awaitResult()
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Account created; user can tap Resend Email on verification screen
            }
            val authUser = fromFirebaseUser(user)
            manualRefreshTrigger.tryEmit(Unit)
            Result.success(authUser)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(
                AuthFailureException(
                    mapAuthErrorKey(e, isRegistration = true, isEmailMode = true),
                    e
                )
            )
        }
    }

    suspend fun createQuickAccount(username: String, password: String): Result<AuthUser> {
        validateUsername(username)?.let { return Result.failure(AuthFailureException(it)) }
        validatePassword(password)?.let { return Result.failure(AuthFailureException(it)) }

        return try {
            val result = firebaseAuth
                .createUserWithEmailAndPassword(toSyntheticEmail(username), password)
                .awaitResult()
            val user = result.user
                ?: return Result.failure(AuthFailureException(AuthErrorKey.CREATE_FAILED))
            val authUser = fromFirebaseUser(user)
            manualRefreshTrigger.tryEmit(Unit)
            Result.success(authUser)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(
                AuthFailureException(
                    mapAuthErrorKey(e, isRegistration = true, isEmailMode = false),
                    e
                )
            )
        }
    }

    suspend fun sendPasswordReset(identifier: String): Result<Unit> {
        val trimmed = identifier.trim()
        if (trimmed.isEmpty() || !trimmed.contains("@")) {
            return Result.failure(AuthFailureException(AuthErrorKey.RESET_EMAIL_ONLY))
        }
        validateEmail(trimmed)?.let {
            return Result.failure(AuthFailureException(it))
        }

        return try {
            firebaseAuth.sendPasswordResetEmail(sanitizeEmail(trimmed)).awaitResult()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            val key = when (e) {
                is FirebaseNetworkException -> AuthErrorKey.NO_INTERNET
                is FirebaseTooManyRequestsException -> AuthErrorKey.TOO_MANY_ATTEMPTS
                else -> AuthErrorKey.RESET_FAILED
            }
            Result.failure(AuthFailureException(key, e))
        }
    }

    suspend fun reloadAndCheckVerified(): Result<Boolean> {
        val user = firebaseAuth.currentUser
            ?: return Result.failure(AuthFailureException(AuthErrorKey.LOGIN_FAILED))
        return try {
            user.reload().awaitResult()
            val refreshed = firebaseAuth.currentUser
            manualRefreshTrigger.tryEmit(Unit)
            Result.success(refreshed?.isEmailVerified == true)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            val key = when (e) {
                is FirebaseNetworkException -> AuthErrorKey.NO_INTERNET
                is FirebaseTooManyRequestsException -> AuthErrorKey.TOO_MANY_ATTEMPTS
                else -> AuthErrorKey.LOGIN_FAILED
            }
            Result.failure(AuthFailureException(key, e))
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        val user = firebaseAuth.currentUser
            ?: return Result.failure(AuthFailureException(AuthErrorKey.RESEND_FAILED))
        return try {
            user.sendEmailVerification().awaitResult()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            val key = when (e) {
                is FirebaseNetworkException -> AuthErrorKey.NO_INTERNET
                is FirebaseTooManyRequestsException -> AuthErrorKey.TOO_MANY_ATTEMPTS
                else -> AuthErrorKey.RESEND_FAILED
            }
            Result.failure(AuthFailureException(key, e))
        }
    }

    suspend fun reauthenticateAndDeleteAccount(
        password: String,
        onDeleteCloudData: suspend (uid: String) -> Unit
    ): Result<Unit> {
        if (password.isEmpty()) {
            return Result.failure(AuthFailureException(AuthErrorKey.PASSWORD_EMPTY))
        }
        val user = firebaseAuth.currentUser
            ?: return Result.failure(AuthFailureException(AuthErrorKey.DELETE_FAILED))
        val userEmail = user.email
            ?: return Result.failure(AuthFailureException(AuthErrorKey.DELETE_FAILED))

        return try {
            val credential = EmailAuthProvider.getCredential(userEmail, password)
            user.reauthenticate(credential).awaitResult()
            onDeleteCloudData(user.uid)
            user.delete().awaitResult()
            manualRefreshTrigger.tryEmit(Unit)
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            val key = when (e) {
                is FirebaseAuthInvalidCredentialsException -> AuthErrorKey.DELETE_WRONG_PASSWORD
                is FirebaseNetworkException -> AuthErrorKey.NO_INTERNET
                is FirebaseTooManyRequestsException -> AuthErrorKey.TOO_MANY_ATTEMPTS
                else -> {
                    val msg = e.localizedMessage.orEmpty()
                    if (msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ||
                        msg.contains("wrong-password", ignoreCase = true) ||
                        msg.contains("credential is incorrect", ignoreCase = true)
                    ) {
                        AuthErrorKey.DELETE_WRONG_PASSWORD
                    } else if (msg.contains("network", ignoreCase = true)) {
                        AuthErrorKey.NO_INTERNET
                    } else {
                        AuthErrorKey.DELETE_FAILED
                    }
                }
            }
            Result.failure(AuthFailureException(key, e))
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
        manualRefreshTrigger.tryEmit(Unit)
    }

    private fun mapAuthErrorKey(
        e: Exception,
        isRegistration: Boolean,
        isEmailMode: Boolean
    ): AuthErrorKey {
        return when (e) {
            is FirebaseAuthUserCollisionException -> {
                if (isEmailMode) AuthErrorKey.EMAIL_TAKEN else AuthErrorKey.USERNAME_TAKEN
            }
            is FirebaseAuthWeakPasswordException -> AuthErrorKey.PASSWORD_TOO_SHORT
            is FirebaseAuthInvalidUserException -> AuthErrorKey.INVALID_CREDENTIALS
            is FirebaseAuthInvalidCredentialsException -> {
                if (isRegistration) AuthErrorKey.INVALID_FORMAT else AuthErrorKey.INVALID_CREDENTIALS
            }
            is FirebaseNetworkException -> AuthErrorKey.NO_INTERNET
            is FirebaseTooManyRequestsException -> AuthErrorKey.TOO_MANY_ATTEMPTS
            else -> {
                val msg = e.localizedMessage.orEmpty()
                when {
                    msg.contains("network", ignoreCase = true) ||
                        msg.contains("unable to resolve host", ignoreCase = true) ->
                        AuthErrorKey.NO_INTERNET
                    msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ||
                        msg.contains("supplied auth credential is incorrect", ignoreCase = true) ->
                        AuthErrorKey.INVALID_CREDENTIALS
                    msg.contains("EMAIL_EXISTS", ignoreCase = true) ->
                        if (isEmailMode) AuthErrorKey.EMAIL_TAKEN else AuthErrorKey.USERNAME_TAKEN
                    else -> if (isRegistration) AuthErrorKey.CREATE_FAILED else AuthErrorKey.LOGIN_FAILED
                }
            }
        }
    }
}
