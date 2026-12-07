package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

internal val Context.lakshyaPreferencesDataStore by preferencesDataStore(name = "lakshya_settings")

data class AppSettingsState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePalette: AppThemePalette = AppThemePalette.ROYAL_BLUE,
    val notificationsEnabled: Boolean = true,
    val passwordLockEnabled: Boolean = false,
    val hasCustomPassword: Boolean = false,
    val lastLoginAtMillis: Long = 0L
)

class AppPreferencesStore(private val context: Context) {
    private val keyLang = stringPreferencesKey("app_language")
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keyThemePalette = stringPreferencesKey("theme_palette")
    private val keyNotifications = booleanPreferencesKey("notifications_enabled")
    private val keyPasswordEnabled = booleanPreferencesKey("password_lock_enabled")
    private val keyPasswordSalt = stringPreferencesKey("password_salt")
    private val keyPasswordHash = stringPreferencesKey("password_hash")
    private val keyLastLoginAt = longPreferencesKey("last_login_at")

    val settingsFlow: Flow<AppSettingsState> = context.lakshyaPreferencesDataStore.data.map { prefs ->
        val hash = prefs[keyPasswordHash].orEmpty()
        AppSettingsState(
            language = AppLanguage.fromCode(prefs[keyLang]),
            themeMode = ThemeMode.fromCode(prefs[keyThemeMode]),
            themePalette = AppThemePalette.fromCode(prefs[keyThemePalette]),
            notificationsEnabled = prefs[keyNotifications] ?: true,
            passwordLockEnabled = (prefs[keyPasswordEnabled] ?: false) && hash.isNotBlank(),
            hasCustomPassword = hash.isNotBlank(),
            lastLoginAtMillis = prefs[keyLastLoginAt] ?: 0L
        )
    }

    val languageFlow: Flow<AppLanguage> = settingsFlow.map { it.language }

    suspend fun setLanguage(language: AppLanguage) {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs[keyLang] = language.code
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs[keyThemeMode] = mode.code
        }
    }

    suspend fun setThemePalette(palette: AppThemePalette) {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs[keyThemePalette] = palette.code
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs[keyNotifications] = enabled
        }
    }

    suspend fun recordLoginTimestamp(millis: Long = System.currentTimeMillis()) {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs[keyLastLoginAt] = millis
        }
    }

    suspend fun setCustomLoginPassword(rawPassword: String, enableLock: Boolean = true) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPassword(rawPassword, salt)
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs[keyPasswordSalt] = salt
            prefs[keyPasswordHash] = hash
            prefs[keyPasswordEnabled] = enableLock
        }
    }

    suspend fun setPasswordLockEnabled(enabled: Boolean) {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            val hasHash = !prefs[keyPasswordHash].isNullOrBlank()
            prefs[keyPasswordEnabled] = enabled && hasHash
        }
    }

    suspend fun clearCustomPassword() {
        context.lakshyaPreferencesDataStore.edit { prefs ->
            prefs.remove(keyPasswordSalt)
            prefs.remove(keyPasswordHash)
            prefs[keyPasswordEnabled] = false
        }
    }

    suspend fun verifyPassword(candidate: String): Boolean {
        var matched = false
        context.lakshyaPreferencesDataStore.edit { prefs ->
            val salt = prefs[keyPasswordSalt].orEmpty()
            val expectedHash = prefs[keyPasswordHash].orEmpty()
            if (salt.isNotBlank() && expectedHash.isNotBlank()) {
                val actualHash = hashPassword(candidate, salt)
                matched = MessageDigest.isEqual(
                    expectedHash.toByteArray(Charsets.UTF_8),
                    actualHash.toByteArray(Charsets.UTF_8)
                )
            }
        }
        return matched
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var bytes = "$salt:$password:lakshya_v1".toByteArray(Charsets.UTF_8)
        repeat(1000) {
            bytes = digest.digest(bytes)
        }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
