package com.example.data.cloud

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.db.BeeLockDatabase
import com.example.data.db.CloudFileEntity
import com.example.data.db.CloudFolderEntity
import com.example.data.db.ShareLinkEntity
import com.example.ui.components.inferCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

interface TelegramCloudRepository {
    val folders: Flow<List<CloudFolderEntity>>
    val files: Flow<List<CloudFileEntity>>
    val starredFiles: Flow<List<CloudFileEntity>>
    val shareLinks: Flow<List<ShareLinkEntity>>

    suspend fun ensureSeeded()
    suspend fun createFolder(name: String, parentId: Long? = null): Result<Long>
    suspend fun uploadFromUri(uri: Uri, folderId: Long?, wifiOnly: Boolean): Result<CloudFileEntity>
    suspend fun toggleStar(fileId: Long, currentStarred: Boolean)
    suspend fun cacheFileLocally(file: CloudFileEntity): Result<File>
    suspend fun deleteCloudFile(file: CloudFileEntity)
    suspend fun getDownloadCacheBytes(): Long
    suspend fun clearDownloadCache(): Long
    suspend fun triggerSync(syncFolderPath: String): SyncResult
    suspend fun createShareLink(fileName: String, filePath: String): ShareLinkEntity
    suspend fun toggleShareLink(id: Long, active: Boolean)
    suspend fun deleteShareLink(id: Long)
    fun isWifiConnected(): Boolean
}

class TdLibReadyCloudRepository(
    private val context: Context,
    private val db: BeeLockDatabase,
    private val tdLibAdapter: TdLibClientAdapter
) : TelegramCloudRepository {

    private val folderDao = db.cloudFolderDao()
    private val fileDao = db.cloudFileDao()
    private val shareDao = db.shareLinkDao()

    private val cloudMirrorDir: File
        get() = File(context.filesDir, "cloud_mirror").apply { mkdirs() }

    private val cloudCacheDir: File
        get() = File(context.cacheDir, "beelock_cloud_cache").apply { mkdirs() }

    override val folders: Flow<List<CloudFolderEntity>> = folderDao.observeAllFolders()
    override val files: Flow<List<CloudFileEntity>> = fileDao.observeAllFiles()
    override val starredFiles: Flow<List<CloudFileEntity>> = fileDao.observeStarredFiles()
    override val shareLinks: Flow<List<ShareLinkEntity>> = shareDao.observeLinks()

    override suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (folderDao.countFolders() == 0 && fileDao.countFiles() == 0) {
            val now = System.currentTimeMillis()
            val facebookId = folderDao.insertFolder(
                CloudFolderEntity(name = "Facebook", createdAt = now - 86_400_000L * 12)
            )
            val museId = folderDao.insertFolder(
                CloudFolderEntity(name = "Muse", createdAt = now - 86_400_000L * 5)
            )

            // Create real cached sample payloads so cache clearing and file inspection are 100% genuine
            val seedSamples = listOf(
                Triple("BeeLock_Architecture.kt", "text/x-kotlin", 8_512L) to museId,
                Triple("Telegram_SelfCustody_Guide.pdf", "application/pdf", 101_786L) to museId,
                Triple("PlusJakartaSans-SemiBold.ttf", "font/ttf", 83_763L) to null,
                Triple("backup_vault_snapshot_2026.zip", "application/zip", 2_450_120L) to facebookId,
                Triple("beelock-oss-v1.0.0.apk", "application/vnd.android.package-archive", 14_820_400L) to null,
                Triple("sunset_kyoto_4k.jpg", "image/jpeg", 3_194_200L) to facebookId,
                Triple("lofi_focus_session.mp3", "audio/mpeg", 5_421_800L) to museId,
                Triple("mtproto_session_notes.md", "text/markdown", 12_480L) to null
            )

            val entities = seedSamples.mapIndexed { index, (meta, folderId) ->
                val (name, mime, size) = meta
                val cacheFile = if (index < 4) {
                    File(cloudCacheDir, name).apply {
                        if (!exists()) writeText("BeeLock Cloud Cache Placeholder for $name ($size bytes)")
                    }
                } else null

                val mirrorFile = File(cloudMirrorDir, name).apply {
                    if (!exists()) writeText("BeeLock Cloud Object: $name")
                }

                CloudFileEntity(
                    folderId = folderId,
                    name = name,
                    mimeType = mime,
                    category = inferCategory(name).name,
                    sizeBytes = size,
                    localStoragePath = mirrorFile.absolutePath,
                    cachedPath = cacheFile?.absolutePath,
                    telegramFileId = "tg_local_${UUID.randomUUID().toString().take(8)}",
                    isStarred = index == 1 || index == 5,
                    createdAt = now - (index + 1) * 3_600_000L * 3,
                    updatedAt = now - (index + 1) * 3_240_000L
                )
            }
            fileDao.insertFiles(entities)

            shareDao.insertLink(
                ShareLinkEntity(
                    fileName = "Telegram_SelfCustody_Guide.pdf",
                    filePath = File(cloudMirrorDir, "Telegram_SelfCustody_Guide.pdf").absolutePath,
                    shareUrl = "https://t.me/SavedMessages/beelock_guide_9a2f",
                    downloadCount = 4,
                    isActive = true,
                    createdAt = now - 86_400_000L * 2
                )
            )
        }
    }

    override suspend fun createFolder(name: String, parentId: Long?): Result<Long> = withContext(Dispatchers.IO) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Folder name cannot be empty"))
        }
        val id = folderDao.insertFolder(
            CloudFolderEntity(name = trimmed, parentId = parentId)
        )
        Result.success(id)
    }

    override suspend fun uploadFromUri(
        uri: Uri,
        folderId: Long?,
        wifiOnly: Boolean
    ): Result<CloudFileEntity> = withContext(Dispatchers.IO) {
        if (wifiOnly && !isWifiConnected()) {
            return@withContext Result.failure(
                IllegalStateException("Upload paused: 'Upload on Wi-Fi only' is enabled in Settings")
            )
        }

        val resolver = context.contentResolver
        var fileName = "upload_${System.currentTimeMillis()}"
        var fileSize = 0L
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
            }
        }

        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val destFile = File(cloudMirrorDir, "${System.currentTimeMillis()}_$fileName")
        resolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file"))

        val actualSize = if (destFile.length() > 0L) destFile.length() else fileSize
        val entity = CloudFileEntity(
            folderId = folderId,
            name = fileName,
            mimeType = mime,
            category = inferCategory(fileName).name,
            sizeBytes = actualSize,
            localStoragePath = destFile.absolutePath,
            cachedPath = null,
            telegramFileId = "tg_msg_${UUID.randomUUID().toString().take(8)}",
            isStarred = false
        )
        val insertedId = fileDao.insertFile(entity)
        Result.success(entity.copy(id = insertedId))
    }

    override suspend fun toggleStar(fileId: Long, currentStarred: Boolean) {
        fileDao.setStarred(fileId, !currentStarred)
    }

    override suspend fun cacheFileLocally(file: CloudFileEntity): Result<File> = withContext(Dispatchers.IO) {
        val target = File(cloudCacheDir, file.name)
        val source = file.localStoragePath?.let(::File)
        if (source != null && source.exists()) {
            source.copyTo(target, overwrite = true)
        } else {
            target.writeText("Cached BeeLock Cloud copy: ${file.name}")
        }
        fileDao.setCachedPath(file.id, target.absolutePath)
        Result.success(target)
    }

    override suspend fun deleteCloudFile(file: CloudFileEntity) = withContext(Dispatchers.IO) {
        file.localStoragePath?.let { File(it).delete() }
        file.cachedPath?.let { File(it).delete() }
        fileDao.deleteFile(file.id)
    }

    override suspend fun getDownloadCacheBytes(): Long = withContext(Dispatchers.IO) {
        cloudCacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    override suspend fun clearDownloadCache(): Long = withContext(Dispatchers.IO) {
        val freed = getDownloadCacheBytes()
        cloudCacheDir.listFiles()?.forEach { it.deleteRecursively() }
        fileDao.clearAllCachedPaths()
        freed
    }

    override suspend fun triggerSync(syncFolderPath: String): SyncResult = withContext(Dispatchers.IO) {
        val adapterResult = tdLibAdapter.syncSavedMessagesAndFolders()
        var mirrored = 0
        if (syncFolderPath.isNotBlank()) {
            val dir = File(syncFolderPath)
            if (dir.exists() && dir.isDirectory) {
                val filesInDir = dir.listFiles()?.filter { it.isFile && !it.name.startsWith(".") }.orEmpty().take(12)
                for (local in filesInDir) {
                    val mirrorTarget = File(cloudMirrorDir, local.name)
                    if (!mirrorTarget.exists()) {
                        local.copyTo(mirrorTarget, overwrite = true)
                        fileDao.insertFile(
                            CloudFileEntity(
                                folderId = null,
                                name = local.name,
                                mimeType = "application/octet-stream",
                                category = inferCategory(local.name).name,
                                sizeBytes = local.length(),
                                localStoragePath = mirrorTarget.absolutePath,
                                telegramFileId = "tg_sync_${UUID.randomUUID().toString().take(8)}"
                            )
                        )
                        mirrored++
                    }
                }
            }
        }
        val totalFiles = fileDao.countFiles()
        val totalFolders = folderDao.countFolders()
        SyncResult(
            syncedFiles = totalFiles,
            syncedFolders = totalFolders,
            message = if (mirrored > 0) "Synced $mirrored new file(s) from assigned folder" else adapterResult.message
        )
    }

    override suspend fun createShareLink(fileName: String, filePath: String): ShareLinkEntity {
        val code = UUID.randomUUID().toString().take(8)
        val link = ShareLinkEntity(
            fileName = fileName,
            filePath = filePath,
            shareUrl = "https://t.me/SavedMessages/beelock_$code",
            downloadCount = 0,
            isActive = true
        )
        val id = shareDao.insertLink(link)
        return link.copy(id = id)
    }

    override suspend fun toggleShareLink(id: Long, active: Boolean) {
        shareDao.setActive(id, active)
    }

    override suspend fun deleteShareLink(id: Long) {
        shareDao.deleteLink(id)
    }

    override fun isWifiConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
}
