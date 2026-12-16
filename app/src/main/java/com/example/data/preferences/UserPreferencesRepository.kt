package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.BeeLockPalette
import com.example.ui.theme.SurfaceStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "beelock_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: BeeLockPalette = BeeLockPalette.ORANGE_WHITE,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.LIQUID_GLASS,
    val showHiddenFiles: Boolean = false,
    val showFileExtensions: Boolean = true,
    val useRecycleBin: Boolean = true,
    val confirmBeforeDeleting: Boolean = true,
    val appLockEnabled: Boolean = false,
    val vaultPinHash: String = "",
    val vaultAutoLockSeconds: Int = 60,
    val vaultRecoveryKey: String = "",
    val uploadWifiOnly: Boolean = true,
    val syncFolderPath: String = "",
    val syncFolderName: String = "",
    val autoSyncEnabled: Boolean = false,
    val lastSyncTimestamp: Long = 0L,
    val proRestored: Boolean = false,
    val telegramDisplayName: String = "TechieBee",
    val encryptedApiId: String = "",
    val encryptedApiHash: String = "",
    val encryptedPhone: String = "",
    val telegramSessionState: String = "NOT_CONFIGURED"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val SURFACE_STYLE = stringPreferencesKey("surface_style")
        val SHOW_HIDDEN_FILES = booleanPreferencesKey("show_hidden_files")
        val SHOW_FILE_EXTENSIONS = booleanPreferencesKey("show_file_extensions")
        val USE_RECYCLE_BIN = booleanPreferencesKey("use_recycle_bin")
        val CONFIRM_BEFORE_DELETING = booleanPreferencesKey("confirm_before_deleting")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        val VAULT_AUTO_LOCK_SECONDS = intPreferencesKey("vault_auto_lock_seconds")
        val VAULT_RECOVERY_KEY = stringPreferencesKey("vault_recovery_key")
        val UPLOAD_WIFI_ONLY = booleanPreferencesKey("upload_wifi_only")
        val SYNC_FOLDER_PATH = stringPreferencesKey("sync_folder_path")
        val SYNC_FOLDER_NAME = stringPreferencesKey("sync_folder_name")
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
        val PRO_RESTORED = booleanPreferencesKey("pro_restored")
        val TELEGRAM_DISPLAY_NAME = stringPreferencesKey("telegram_display_name")
        val ENCRYPTED_API_ID = stringPreferencesKey("encrypted_api_id")
        val ENCRYPTED_API_HASH = stringPreferencesKey("encrypted_api_hash")
        val ENCRYPTED_PHONE = stringPreferencesKey("encrypted_phone")
        val TELEGRAM_SESSION_STATE = stringPreferencesKey("telegram_session_state")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.entries.find { it.id == prefs[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
            colorPalette = BeeLockPalette.entries.find { it.id == prefs[Keys.COLOR_PALETTE] } ?: BeeLockPalette.ORANGE_WHITE,
            surfaceStyle = SurfaceStyle.entries.find { it.id == prefs[Keys.SURFACE_STYLE] } ?: SurfaceStyle.LIQUID_GLASS,
            showHiddenFiles = prefs[Keys.SHOW_HIDDEN_FILES] ?: false,
            showFileExtensions = prefs[Keys.SHOW_FILE_EXTENSIONS] ?: true,
            useRecycleBin = prefs[Keys.USE_RECYCLE_BIN] ?: true,
            confirmBeforeDeleting = prefs[Keys.CONFIRM_BEFORE_DELETING] ?: true,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            vaultPinHash = prefs[Keys.VAULT_PIN_HASH] ?: "",
            vaultAutoLockSeconds = prefs[Keys.VAULT_AUTO_LOCK_SECONDS] ?: 60,
            vaultRecoveryKey = prefs[Keys.VAULT_RECOVERY_KEY] ?: "",
            uploadWifiOnly = prefs[Keys.UPLOAD_WIFI_ONLY] ?: true,
            syncFolderPath = prefs[Keys.SYNC_FOLDER_PATH] ?: "",
            syncFolderName = prefs[Keys.SYNC_FOLDER_NAME] ?: "",
            autoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: false,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TIMESTAMP] ?: 0L,
            proRestored = prefs[Keys.PRO_RESTORED] ?: false,
            telegramDisplayName = prefs[Keys.TELEGRAM_DISPLAY_NAME] ?: "TechieBee",
            encryptedApiId = prefs[Keys.ENCRYPTED_API_ID] ?: "",
            encryptedApiHash = prefs[Keys.ENCRYPTED_API_HASH] ?: "",
            encryptedPhone = prefs[Keys.ENCRYPTED_PHONE] ?: "",
            telegramSessionState = prefs[Keys.TELEGRAM_SESSION_STATE] ?: "NOT_CONFIGURED"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setColorPalette(palette: BeeLockPalette) {
        context.dataStore.edit { it[Keys.COLOR_PALETTE] = palette.id }
    }

    suspend fun setSurfaceStyle(style: SurfaceStyle) {
        context.dataStore.edit { it[Keys.SURFACE_STYLE] = style.id }
    }

    suspend fun setShowHiddenFiles(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HIDDEN_FILES] = enabled }
    }

    suspend fun setShowFileExtensions(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_FILE_EXTENSIONS] = enabled }
    }

    suspend fun setUseRecycleBin(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_RECYCLE_BIN] = enabled }
    }

    suspend fun setConfirmBeforeDeleting(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_BEFORE_DELETING] = enabled }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    }

    suspend fun setVaultPinHash(hash: String) {
        context.dataStore.edit { it[Keys.VAULT_PIN_HASH] = hash }
    }

    suspend fun setVaultAutoLockSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.VAULT_AUTO_LOCK_SECONDS] = seconds }
    }

    suspend fun setVaultRecoveryKey(key: String) {
        context.dataStore.edit { it[Keys.VAULT_RECOVERY_KEY] = key }
    }

    suspend fun setUploadWifiOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.UPLOAD_WIFI_ONLY] = enabled }
    }

    suspend fun setSyncFolder(path: String, name: String, autoSync: Boolean) {
        context.dataStore.edit {
            it[Keys.SYNC_FOLDER_PATH] = path
            it[Keys.SYNC_FOLDER_NAME] = name
            it[Keys.AUTO_SYNC_ENABLED] = autoSync
        }
    }

    suspend fun setLastSyncTimestamp(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_TIMESTAMP] = timestamp }
    }

    suspend fun setProRestored(restored: Boolean) {
        context.dataStore.edit { it[Keys.PRO_RESTORED] = restored }
    }

    suspend fun saveTelegramCredentials(
        displayName: String,
        encryptedApiId: String,
        encryptedApiHash: String,
        encryptedPhone: String,
        sessionState: String
    ) {
        context.dataStore.edit {
            it[Keys.TELEGRAM_DISPLAY_NAME] = displayName.ifBlank { "TechieBee" }
            it[Keys.ENCRYPTED_API_ID] = encryptedApiId
            it[Keys.ENCRYPTED_API_HASH] = encryptedApiHash
            it[Keys.ENCRYPTED_PHONE] = encryptedPhone
            it[Keys.TELEGRAM_SESSION_STATE] = sessionState
        }
    }
}
