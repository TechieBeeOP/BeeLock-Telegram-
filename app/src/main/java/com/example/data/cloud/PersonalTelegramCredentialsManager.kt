package com.example.data.cloud

import android.content.Context
import com.example.data.crypto.KeystoreCryptoManager
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import java.io.File

enum class TelegramSessionState(val label: String, val isConfigured: Boolean) {
    NOT_CONFIGURED("Not configured · No Telegram session", false),
    CREDENTIALS_SAVED("API credentials saved · TDLib session required", true),
    AWAITING_CODE("Verification code pending", true),
    TDLIB_MISSING("API saved · libtdjni.so / TDLib missing", false),
    READY_FOR_UPLOAD("Personal Telegram session ready", true);

    companion object {
        fun fromKey(key: String): TelegramSessionState =
            entries.find { it.name == key } ?: NOT_CONFIGURED
    }
}

data class PersonalTelegramCredentials(
    val apiId: String = "",
    val apiHash: String = "",
    val phoneNumber: String = "",
    val displayName: String = "TechieBee",
    val sessionState: TelegramSessionState = TelegramSessionState.NOT_CONFIGURED
)

class PersonalTelegramCredentialsManager(
    private val prefsRepo: UserPreferencesRepository,
    private val crypto: KeystoreCryptoManager
) {
    fun decryptCredentials(prefs: UserPreferences): PersonalTelegramCredentials {
        return PersonalTelegramCredentials(
            apiId = crypto.decryptString(prefs.encryptedApiId),
            apiHash = crypto.decryptString(prefs.encryptedApiHash),
            phoneNumber = crypto.decryptString(prefs.encryptedPhone),
            displayName = prefs.telegramDisplayName,
            sessionState = TelegramSessionState.fromKey(prefs.telegramSessionState)
        )
    }

    suspend fun saveCredentials(
        apiId: String,
        apiHash: String,
        phoneNumber: String,
        displayName: String,
        verifyImmediately: Boolean
    ): Result<TelegramSessionState> {
        val cleanId = apiId.trim()
        val cleanHash = apiHash.trim()
        val numericId = cleanId.toIntOrNull()
        if (numericId == null || numericId <= 0) {
            return Result.failure(IllegalArgumentException("Enter a valid numeric Telegram api_id from my.telegram.org"))
        }
        if (cleanHash.length < 16) {
            return Result.failure(IllegalArgumentException("Enter a valid Telegram api_hash (at least 16 characters)"))
        }

        val nativeAvailable = TdLibNativeBridge.isTdLibAvailable()
        val state = when {
            !nativeAvailable -> TelegramSessionState.TDLIB_MISSING
            verifyImmediately && phoneNumber.isNotBlank() -> TelegramSessionState.AWAITING_CODE
            else -> TelegramSessionState.CREDENTIALS_SAVED
        }

        prefsRepo.saveTelegramCredentials(
            displayName = displayName.trim().ifBlank { "TechieBee" },
            encryptedApiId = crypto.encryptString(cleanId),
            encryptedApiHash = crypto.encryptString(cleanHash),
            encryptedPhone = crypto.encryptString(phoneNumber.trim()),
            sessionState = state.name
        )
        return Result.success(state)
    }

    suspend fun disconnectSession() {
        prefsRepo.saveTelegramCredentials(
            displayName = "TechieBee",
            encryptedApiId = "",
            encryptedApiHash = "",
            encryptedPhone = "",
            sessionState = TelegramSessionState.NOT_CONFIGURED.name
        )
    }
}

object TdLibNativeBridge {
    @Volatile
    private var loaded: Boolean? = null

    fun isTdLibAvailable(): Boolean {
        loaded?.let { return it }
        val available = try {
            System.loadLibrary("tdjni")
            Class.forName("org.drinkless.tdlib.Client")
            true
        } catch (_: Throwable) {
            false
        }
        loaded = available
        return available
    }
}

interface TdLibClientAdapter {
    suspend fun configureParameters(apiId: Int, apiHash: String, databaseDir: String): Boolean
    suspend fun uploadDocumentToSavedMessages(
        file: File,
        fileName: String,
        caption: String = ""
    ): Result<String>
    suspend fun syncSavedMessagesAndFolders(): SyncResult
}

data class SyncResult(
    val syncedFiles: Int,
    val syncedFolders: Int,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

class RealOrUnboundTdLibAdapter(private val context: Context) : TdLibClientAdapter {
    override suspend fun configureParameters(apiId: Int, apiHash: String, databaseDir: String): Boolean {
        if (!TdLibNativeBridge.isTdLibAvailable()) return false
        return apiId > 0 && apiHash.isNotBlank() && File(databaseDir).parentFile != null && context.filesDir.exists()
    }

    override suspend fun uploadDocumentToSavedMessages(
        file: File,
        fileName: String,
        caption: String
    ): Result<String> {
        if (!file.exists() || !file.canRead()) {
            return Result.failure(IllegalStateException("File cannot be read: $fileName"))
        }
        if (!TdLibNativeBridge.isTdLibAvailable()) {
            return Result.failure(
                IllegalStateException("TDLib native library (libtdjni.so / org.drinkless.tdlib.Client) is not bundled yet")
            )
        }
        return Result.failure(
            IllegalStateException("TDLib native client is loaded, but live Telegram session/sendMessage handler is not wired yet")
        )
    }

    override suspend fun syncSavedMessagesAndFolders(): SyncResult {
        if (!TdLibNativeBridge.isTdLibAvailable()) {
            return SyncResult(
                syncedFiles = 0,
                syncedFolders = 0,
                message = "TDLib not bundled · Real Telegram sync unavailable"
            )
        }
        return SyncResult(
            syncedFiles = 0,
            syncedFolders = 0,
            message = "TDLib ready · Awaiting authenticated Telegram session"
        )
    }
}
