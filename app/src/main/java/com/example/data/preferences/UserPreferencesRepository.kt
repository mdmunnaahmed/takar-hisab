package com.example.data.preferences

import android.content.Context
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentColorOption
import com.example.data.model.AppLanguage
import com.example.data.model.LogoColorPreset
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "takaflow_prefs")

@Keep
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val selectedPresetId: String = "logo_green",
    val customColorHex: String? = null,
    val accentColor: AccentColorOption = AccentColorOption.TEAL,
    val customAccentHex: String? = null,
    val currencySymbol: String = "৳",
    val language: AppLanguage = AppLanguage.EN,
    val isPinLockEnabled: Boolean = false,
    val isBiometricEnabled: Boolean = false
) {
    val selectedPreset: LogoColorPreset
        get() = LogoColorPreset.fromId(selectedPresetId)

    val isCustomActive: Boolean
        get() = selectedPresetId == "custom"

    fun resolvedPrimaryColor(): Color {
        if (selectedPresetId == "custom") {
            val hex = (customColorHex ?: customAccentHex ?: "#00B86B").removePrefix("#")
            if (hex.length == 6) {
                val rgb = hex.toLongOrNull(16)
                if (rgb != null) return Color(0xFF000000L or rgb)
            }
            return Color(0xFF00B86B)
        }
        return selectedPreset.color
    }

    fun resolvedAccentColorLong(): Long {
        if (selectedPresetId == "custom") {
            val hex = (customColorHex ?: customAccentHex)?.removePrefix("#")
            if (hex != null && hex.length == 6) {
                val rgb = hex.toLongOrNull(16)
                if (rgb != null) return 0xFF000000L or rgb
            }
            return 0xFF00B86BL
        }
        return selectedPreset.color.value.toLong()
    }
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTED_PRESET_ID = stringPreferencesKey("selected_preset_id")
        val CUSTOM_COLOR_HEX = stringPreferencesKey("custom_color_hex")
        val CUSTOM_FLAT_COLOR_HEX = stringPreferencesKey("custom_flat_color_hex")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val CUSTOM_ACCENT_HEX = stringPreferencesKey("custom_accent_hex")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val PIN_HASH = stringPreferencesKey("pin_hash_sha256")
        val PIN_SALT = stringPreferencesKey("pin_salt_hex")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_lock_enabled")
        val SYNC_DEVICE_ID = stringPreferencesKey("sync_device_id")

        fun lastSyncedAtKey(uid: String) = longPreferencesKey("last_synced_at_$uid")
        fun lastSyncCheckAtKey(uid: String) = longPreferencesKey("last_sync_check_at_$uid")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rawCustomColor = prefs[Keys.CUSTOM_COLOR_HEX]
            ?: prefs[Keys.CUSTOM_FLAT_COLOR_HEX]
            ?: prefs[Keys.CUSTOM_ACCENT_HEX]
        val cleanedCustom = rawCustomColor?.trim()?.takeIf { Regex("^#[0-9A-Fa-f]{6}$").matches(it) }

        val rawPreset = prefs[Keys.SELECTED_PRESET_ID]
        val migratedPresetId = LogoColorPreset.fromId(rawPreset).id

        val hasPin = !prefs[Keys.PIN_HASH].isNullOrBlank()
        val bioEnabled = hasPin && (prefs[Keys.BIOMETRIC_ENABLED] ?: false)

        UserPreferences(
            themeMode = ThemeMode.fromValue(prefs[Keys.THEME_MODE]),
            selectedPresetId = if (rawPreset == "custom") "custom" else migratedPresetId,
            customColorHex = cleanedCustom,
            accentColor = AccentColorOption.fromKey(prefs[Keys.ACCENT_COLOR]),
            customAccentHex = cleanedCustom,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL]?.takeIf { it.isNotBlank() } ?: "৳",
            language = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
            isPinLockEnabled = hasPin,
            isBiometricEnabled = bioEnabled
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.value }
    }

    suspend fun setSelectedPresetId(presetId: String) {
        context.dataStore.edit {
            it[Keys.SELECTED_PRESET_ID] = presetId
        }
    }

    suspend fun setCustomColorHex(hex: String) {
        val normalized = normalizeHex(hex) ?: return
        context.dataStore.edit {
            it[Keys.SELECTED_PRESET_ID] = "custom"
            it[Keys.CUSTOM_COLOR_HEX] = normalized
            it[Keys.CUSTOM_FLAT_COLOR_HEX] = normalized
            it[Keys.CUSTOM_ACCENT_HEX] = normalized
        }
    }

    suspend fun setCustomFlatColorHex(hex: String) {
        setCustomColorHex(hex)
    }

    suspend fun setAccentColor(accent: AccentColorOption) {
        context.dataStore.edit {
            it[Keys.ACCENT_COLOR] = accent.key
            it.remove(Keys.CUSTOM_ACCENT_HEX)
        }
    }

    suspend fun setCustomAccentHex(hex: String) {
        setCustomColorHex(hex)
    }

    suspend fun setCurrencySymbol(symbol: String) {
        val cleaned = symbol.trim().take(4)
        if (cleaned.isNotEmpty()) {
            context.dataStore.edit { it[Keys.CURRENCY_SYMBOL] = cleaned }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setPin(pin: String) {
        require(pin.length == 4 && pin.all { it.isDigit() }) { "PIN must be 4 digits" }
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltHex = bytesToHex(saltBytes)
        val hashHex = sha256Hex("$saltHex:$pin")
        context.dataStore.edit {
            it[Keys.PIN_SALT] = saltHex
            it[Keys.PIN_HASH] = hashHex
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        if (pin.length != 4 || !pin.all { it.isDigit() }) return false
        val prefs = context.dataStore.data.first()
        val storedHash = prefs[Keys.PIN_HASH] ?: return false
        val storedSalt = prefs[Keys.PIN_SALT] ?: return false
        val candidateHash = sha256Hex("$storedSalt:$pin")
        return MessageDigest.isEqual(
            storedHash.toByteArray(Charsets.UTF_8),
            candidateHash.toByteArray(Charsets.UTF_8)
        )
    }

    suspend fun clearPin() {
        context.dataStore.edit {
            it.remove(Keys.PIN_HASH)
            it.remove(Keys.PIN_SALT)
            it[Keys.BIOMETRIC_ENABLED] = false
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val hasPin = !prefs[Keys.PIN_HASH].isNullOrBlank()
            prefs[Keys.BIOMETRIC_ENABLED] = enabled && hasPin
        }
    }

    // Delta Sync local metadata helpers
    suspend fun getOrCreateDeviceId(): String {
        val existing = context.dataStore.data.first()[Keys.SYNC_DEVICE_ID]
        if (!existing.isNullOrBlank()) return existing
        val generated = UUID.randomUUID().toString()
        context.dataStore.edit { prefs ->
            if (prefs[Keys.SYNC_DEVICE_ID].isNullOrBlank()) {
                prefs[Keys.SYNC_DEVICE_ID] = generated
            }
        }
        return context.dataStore.data.first()[Keys.SYNC_DEVICE_ID] ?: generated
    }

    suspend fun getLastSyncedAt(uid: String): Long {
        if (uid.isBlank()) return 0L
        return context.dataStore.data.first()[Keys.lastSyncedAtKey(uid)] ?: 0L
    }

    suspend fun setLastSyncedAt(uid: String, timestamp: Long) {
        if (uid.isBlank()) return
        context.dataStore.edit { it[Keys.lastSyncedAtKey(uid)] = timestamp }
    }

    suspend fun getLastSyncCheckAt(uid: String): Long {
        if (uid.isBlank()) return 0L
        return context.dataStore.data.first()[Keys.lastSyncCheckAtKey(uid)] ?: 0L
    }

    suspend fun setLastSyncCheckAt(uid: String, timestamp: Long) {
        if (uid.isBlank()) return
        context.dataStore.edit { it[Keys.lastSyncCheckAtKey(uid)] = timestamp }
    }

    suspend fun clearAllOnAccountDeleted() {
        context.dataStore.edit { prefs ->
            val keepLanguage = prefs[Keys.APP_LANGUAGE]
            val keepDeviceId = prefs[Keys.SYNC_DEVICE_ID]
            prefs.clear()
            if (keepLanguage != null) {
                prefs[Keys.APP_LANGUAGE] = keepLanguage
            }
            if (keepDeviceId != null) {
                prefs[Keys.SYNC_DEVICE_ID] = keepDeviceId
            }
        }
    }

    companion object {
        fun normalizeHex(input: String): String? {
            val cleaned = input.trim().removePrefix("#").uppercase()
            return if (Regex("^[0-9A-F]{6}$").matches(cleaned)) "#$cleaned" else null
        }

        private fun sha256Hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
            return bytesToHex(bytes)
        }

        private fun bytesToHex(bytes: ByteArray): String {
            val sb = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                sb.append(String.format("%02x", b))
            }
            return sb.toString()
        }
    }
}
