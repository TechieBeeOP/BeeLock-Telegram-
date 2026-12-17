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

    private val uploadStagingDir: File
        get() = File(context.cacheDir, "tg_upload_staging").apply { mkdirs() }

    private val cloudCacheDir: File
        get() = File(context.cacheDir, "beelock_cloud_cache").apply { mkdirs() }

    override val folders: Flow<List<CloudFolderEntity>> = folderDao.observeAllFolders()
    override val files: Flow<List<CloudFileEntity>> = fileDao.observeAllFiles()
    override val starredFiles: Flow<List<CloudFileEntity>> = fileDao.observeStarredFiles()
    override val shareLinks: Flow<List<ShareLinkEntity>> = shareDao.observeLinks()

    override suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (folderDao.countFolders() == 0) {
            val now = System.currentTimeMillis()
            folderDao.insertFolder(
                CloudFolderEntity(name = "Facebook", createdAt = now - 86_400_000L * 12)
            )
            folderDao.insertFolder(
                CloudFolderEntity(name = "Muse", createdAt = now - 86_400_000L * 5)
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
        val stagedFile = File(uploadStagingDir, "${UUID.randomUUID()}_$fileName")
        resolver.openInputStream(uri)?.use { input ->
            stagedFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file"))

        val actualSize = if (stagedFile.length() > 0L) stagedFile.length() else fileSize

        val uploadResult = tdLibAdapter.uploadDocumentToSavedMessages(
            file = stagedFile,
            fileName = fileName,
            caption = "BeeLock · $fileName"
        )

        stagedFile.delete()

        val remoteTelegramId = uploadResult.getOrElse { error ->
            return@withContext Result.failure(error)
        }

        val entity = CloudFileEntity(
            folderId = folderId,
            name = fileName,
            mimeType = mime,
            category = inferCategory(fileName).name,
            sizeBytes = actualSize,
            localStoragePath = null,
            cachedPath = null,
            telegramFileId = remoteTelegramId,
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
            fileDao.setCachedPath(file.id, target.absolutePath)
            Result.success(target)
        } else {
            Result.failure(IllegalStateException("Real Telegram download is not wired yet for '${file.name}'"))
        }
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
        val totalFiles = fileDao.countFiles()
        val totalFolders = folderDao.countFolders()
        SyncResult(
            syncedFiles = totalFiles,
            syncedFolders = totalFolders,
            message = adapterResult.message
        )
    }

    override suspend fun createShareLink(fileName: String, filePath: String): ShareLinkEntity {
        val code = UUID.randomUUID().toString().take(8)
        val link = ShareLinkEntity(
            fileName = fileName,
            filePath = filePath,
            shareUrl = "https://t.me/c/saved_messages/$code",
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
