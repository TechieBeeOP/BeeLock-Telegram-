package com.example.data.cloud

import android.content.Context
import com.example.data.crypto.KeystoreCryptoManager
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.io.File
import java.util.concurrent.atomic.AtomicLong

enum class TelegramSessionState(val label: String, val isConfigured: Boolean) {
    NOT_CONFIGURED("Not configured · No Telegram session", false),
    CREDENTIALS_SAVED("API credentials saved · TDLib session required", true),
    AWAITING_CODE("Verification code pending", true),
    AWAITING_PASSWORD("Two-step password pending", true),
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

/**
 * Encrypts and stores personal Telegram API credentials (api_id, api_hash, phone)
 * using Android Keystore AES-256-GCM before persisting to DataStore.
 * Never embeds or ships hardcoded API keys.
 */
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

    suspend fun updateSessionState(state: TelegramSessionState) {
        val current = prefsRepo.preferencesFlow.kotlinxFirstOrDefault()
        prefsRepo.saveTelegramCredentials(
            displayName = current.telegramDisplayName,
            encryptedApiId = current.encryptedApiId,
            encryptedApiHash = current.encryptedApiHash,
            encryptedPhone = current.encryptedPhone,
            sessionState = state.name
        )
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

private suspend fun kotlinx.coroutines.flow.Flow<UserPreferences>.kotlinxFirstOrDefault(): UserPreferences {
    var result = UserPreferences()
    collect { item ->
        result = item
        throw StopSingleCollectException()
    }
    return result
}

private class StopSingleCollectException : Throwable()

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
    suspend fun sendPhoneNumber(apiId: Int, apiHash: String, phoneNumber: String): Result<Unit>
    suspend fun submitLoginCode(code: String): Result<Unit>
    suspend fun submitTwoFaPassword(password: String): Result<Unit>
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

class LiveTdLibClientAdapter(
    private val context: Context
) : TdLibClientAdapter {

    @Volatile
    private var client: Client? = null

    @Volatile
    private var currentApiId: Int = 0

    @Volatile
    private var currentApiHash: String = ""

    private val _authState = MutableStateFlow<TdApi.AuthorizationState?>(null)
    val authState: StateFlow<TdApi.AuthorizationState?> = _authState.asStateFlow()

    private fun ensureClient(apiId: Int, apiHash: String, databaseDir: String): Client? {
        if (!TdLibNativeBridge.isTdLibAvailable()) return null
        if (client != null && currentApiId == apiId && currentApiHash == apiHash) {
            return client
        }

        val created = Client.create(
            { obj ->
                if (obj is TdApi.UpdateAuthorizationState) {
                    _authState.value = obj.authorizationState
                    when (obj.authorizationState) {
                        is TdApi.AuthorizationStateWaitTdlibParameters -> {
                            val params = TdApi.SetTdlibParameters().apply {
                                this.apiId = apiId
                                this.apiHash = apiHash
                                this.databaseDirectory = databaseDir
                                this.filesDirectory = File(context.filesDir, "tdlib_files").apply { mkdirs() }.absolutePath
                                this.useFileDatabase = true
                                this.useChatInfoDatabase = true
                                this.useMessageDatabase = true
                                this.useSecretChats = false
                                this.systemLanguageCode = "en"
                                this.deviceModel = "Poco F3"
                                this.systemVersion = "Android"
                                this.applicationVersion = "1.0"
                            }
                            client?.send(params) {}
                        }
                    }
                }
            },
            null,
            null
        )
        currentApiId = apiId
        currentApiHash = apiHash
        client = created
        return created
    }

    override suspend fun configureParameters(apiId: Int, apiHash: String, databaseDir: String): Boolean =
        withContext(Dispatchers.IO) {
            File(databaseDir).mkdirs()
            ensureClient(apiId, apiHash, databaseDir) != null
        }

    override suspend fun sendPhoneNumber(apiId: Int, apiHash: String, phoneNumber: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val dbDir = File(context.filesDir, "tdlib_db").apply { mkdirs() }.absolutePath
            val c = ensureClient(apiId, apiHash, dbDir)
                ?: return@withContext Result.failure(
                    IllegalStateException("TDLib native library (libtdjni.so) is not available")
                )

            val deferred = CompletableDeferred<Result<Unit>>()
            c.send(TdApi.SetAuthenticationPhoneNumber(phoneNumber.trim(), null)) { result ->
                when (result) {
                    is TdApi.Ok -> deferred.complete(Result.success(Unit))
                    is TdApi.Error -> deferred.complete(Result.failure(IllegalStateException(result.message)))
                    else -> deferred.complete(Result.failure(IllegalStateException("Unexpected auth response")))
                }
            }
            withTimeout(20_000L) { deferred.await() }
        }

    override suspend fun submitLoginCode(code: String): Result<Unit> = withContext(Dispatchers.IO) {
        val c = client ?: return@withContext Result.failure(IllegalStateException("TDLib client not initialized"))
        val deferred = CompletableDeferred<Result<Unit>>()
        c.send(TdApi.CheckAuthenticationCode(code.trim())) { result ->
            when (result) {
                is TdApi.Ok -> deferred.complete(Result.success(Unit))
                is TdApi.Error -> deferred.complete(Result.failure(IllegalStateException(result.message)))
                else -> deferred.complete(Result.failure(IllegalStateException("Unexpected OTP response")))
            }
        }
        withTimeout(20_000L) { deferred.await() }
    }

    override suspend fun submitTwoFaPassword(password: String): Result<Unit> = withContext(Dispatchers.IO) {
        val c = client ?: return@withContext Result.failure(IllegalStateException("TDLib client not initialized"))
        val deferred = CompletableDeferred<Result<Unit>>()
        c.send(TdApi.CheckAuthenticationPassword(password)) { result ->
            when (result) {
                is TdApi.Ok -> deferred.complete(Result.success(Unit))
                is TdApi.Error -> deferred.complete(Result.failure(IllegalStateException(result.message)))
                else -> deferred.complete(Result.failure(IllegalStateException("Unexpected 2FA response")))
            }
        }
        withTimeout(20_000L) { deferred.await() }
    }

    private suspend fun getSavedMessagesChatId(c: Client): Result<Long> {
        val meDeferred = CompletableDeferred<Result<Long>>()
        c.send(TdApi.GetMe()) { result ->
            when (result) {
                is TdApi.User -> meDeferred.complete(Result.success(result.id))
                is TdApi.Error -> meDeferred.complete(Result.failure(IllegalStateException(result.message)))
                else -> meDeferred.complete(Result.failure(IllegalStateException("Could not resolve current Telegram user")))
            }
        }
        val userId = withTimeout(15_000L) { meDeferred.await() }.getOrElse { return Result.failure(it) }

        val chatDeferred = CompletableDeferred<Result<Long>>()
        c.send(TdApi.CreatePrivateChat(userId, false)) { result ->
            when (result) {
                is TdApi.Chat -> chatDeferred.complete(Result.success(result.id))
                is TdApi.Error -> chatDeferred.complete(Result.failure(IllegalStateException(result.message)))
                else -> chatDeferred.complete(Result.failure(IllegalStateException("Could not open Saved Messages chat")))
            }
        }
        return withTimeout(15_000L) { chatDeferred.await() }
    }

    override suspend fun uploadDocumentToSavedMessages(
        file: File,
        fileName: String,
        caption: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!file.exists() || !file.canRead()) {
            return@withContext Result.failure(IllegalStateException("File cannot be read: $fileName"))
        }
        val c = client ?: return@withContext Result.failure(
            IllegalStateException("TDLib session not initialized. Save credentials and sign in first.")
        )

        val chatId = getSavedMessagesChatId(c).getOrElse { return@withContext Result.failure(it) }

        val inputFile = TdApi.InputFileLocal(file.absolutePath)
        val formattedCaption = TdApi.FormattedText(caption, emptyArray())
        val content = TdApi.InputMessageDocument(inputFile, null, false, formattedCaption)

        val sentMessageId = AtomicLong(0L)
        val sendDeferred = CompletableDeferred<Result<String>>()

        c.send(TdApi.SendMessage(chatId, 0, null, null, null, content)) { result ->
            when (result) {
                is TdApi.Message -> {
                    sentMessageId.set(result.id)
                    val remoteId = (result.content as? TdApi.MessageDocument)?.document?.document?.remote?.id
                    val idString = if (!remoteId.isNullOrBlank()) {
                        remoteId
                    } else {
                        "tg_msg_${sentMessageId.get()}"
                    }
                    sendDeferred.complete(Result.success(idString))
                }
                is TdApi.Error -> {
                    sendDeferred.complete(Result.failure(IllegalStateException(result.message)))
                }
                else -> {
                    sendDeferred.complete(Result.failure(IllegalStateException("Unexpected sendMessage response")))
                }
            }
        }

        withTimeout(120_000L) { sendDeferred.await() }
    }

    override suspend fun syncSavedMessagesAndFolders(): SyncResult = withContext(Dispatchers.IO) {
        val c = client
        if (c == null || !TdLibNativeBridge.isTdLibAvailable()) {
            return@withContext SyncResult(
                syncedFiles = 0,
                syncedFolders = 0,
                message = "TDLib session not active"
            )
        }
        val chatResult = getSavedMessagesChatId(c)
        if (chatResult.isFailure) {
            return@withContext SyncResult(
                syncedFiles = 0,
                syncedFolders = 0,
                message = chatResult.exceptionOrNull()?.message ?: "Telegram session not authenticated"
            )
        }
        SyncResult(
            syncedFiles = 0,
            syncedFolders = 0,
            message = "Connected to Telegram Saved Messages"
        )
    }
}
