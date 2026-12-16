package com.example.data.storage

import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import com.example.data.crypto.KeystoreCryptoManager
import com.example.data.db.BeeLockDatabase
import com.example.data.db.RecycleBinEntity
import com.example.data.db.StarredDeviceFileEntity
import com.example.data.db.VaultEntryEntity
import com.example.ui.components.FileCategory
import com.example.ui.components.inferCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.UUID

class DeviceStorageManager(
    private val context: Context,
    private val db: BeeLockDatabase,
    private val crypto: KeystoreCryptoManager
) {
    private val recycleDao = db.recycleBinDao()
    private val vaultDao = db.vaultEntryDao()
    private val starredDao = db.starredDeviceFileDao()

    val workspaceRoot: File
        get() = File(context.filesDir, "internal_workspace").apply { mkdirs() }

    val trashDir: File
        get() = File(context.filesDir, "recycle_bin_store").apply { mkdirs() }

    val vaultDir: File
        get() = File(context.filesDir, "encrypted_vault").apply { mkdirs() }

    fun hasAllFilesAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasMediaPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun resolveBrowseRoot(): File {
        val extRoot = Environment.getExternalStorageDirectory()
        return if (hasAllFilesAccess() && extRoot.exists() && extRoot.canRead()) {
            extRoot
        } else {
            workspaceRoot
        }
    }

    fun resolveDownloadsDir(): File {
        val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return if (hasAllFilesAccess() && publicDownloads.exists() && publicDownloads.canWrite()) {
            publicDownloads
        } else {
            File(workspaceRoot, "Download").apply { mkdirs() }
        }
    }

    suspend fun ensureWorkspaceSeeded() = withContext(Dispatchers.IO) {
        val marker = File(workspaceRoot, ".beelock_seeded")
        if (!marker.exists()) {
            val dirs = listOf(
                "Bee Browser File",
                "DCIM",
                "Documents",
                "Download",
                "Movies",
                "Music",
                "Pictures",
                "Ringtones",
                ".beelock_config"
            )
            dirs.forEach { File(workspaceRoot, it).mkdirs() }

            File(workspaceRoot, "Download/BeeLock_Welcome.txt").writeText(
                "Welcome to BeeLock!\nYour open-source encrypted vault, device file manager, and personal Telegram Cloud workspace."
            )
            File(workspaceRoot, "Documents/Security_Checklist.md").writeText(
                "# BeeLock Self-Custody Checklist\n1. Personal Telegram api_id/api_hash\n2. Hardware Keystore AES-256-GCM Vault\n3. Recycle Bin 30-day safety net"
            )
            File(workspaceRoot, "Documents/Security_Checklist_Copy.md").writeText(
                "# BeeLock Self-Custody Checklist\n1. Personal Telegram api_id/api_hash\n2. Hardware Keystore AES-256-GCM Vault\n3. Recycle Bin 30-day safety net"
            )
            File(workspaceRoot, "Pictures/.nomedia").writeText("")
            File(workspaceRoot, ".beelock_config/.session_note").writeText("Hidden dot-file example for BeeLock")
            marker.writeText("seeded")
        }
    }

    suspend fun listDirectory(
        directoryPath: String,
        showHidden: Boolean,
        sortOrder: FileSortOrder,
        starredPaths: Set<String>
    ): List<DeviceFileItem> = withContext(Dispatchers.IO) {
        val dir = File(directoryPath)
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()

        val children = dir.listFiles()?.toList().orEmpty()
            .filter { file -> showHidden || !file.name.startsWith(".") }
            .map { file ->
                val isDir = file.isDirectory
                DeviceFileItem(
                    path = file.absolutePath,
                    name = file.name,
                    isDirectory = isDir,
                    sizeBytes = if (isDir) 0L else file.length(),
                    lastModified = file.lastModified(),
                    mimeType = if (isDir) "inode/directory" else guessMime(file.name),
                    category = inferCategory(file.name),
                    isHidden = file.name.startsWith("."),
                    childCount = if (isDir) file.listFiles()?.count { showHidden || !it.name.startsWith(".") } ?: 0 else 0,
                    isStarred = starredPaths.contains(file.absolutePath)
                )
            }

        when (sortOrder) {
            FileSortOrder.NAME_ASC -> children.sortedWith(compareBy<DeviceFileItem> { !it.isDirectory }.thenBy { it.name.lowercase() })
            FileSortOrder.DATE_DESC -> children.sortedWith(compareBy<DeviceFileItem> { !it.isDirectory }.thenByDescending { it.lastModified })
            FileSortOrder.SIZE_DESC -> children.sortedWith(compareBy<DeviceFileItem> { !it.isDirectory }.thenByDescending { it.sizeBytes })
        }
    }

    suspend fun createFolder(parentPath: String, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = name.trim()
            if (clean.isEmpty()) error("Folder name cannot be empty")
            val target = File(parentPath, clean)
            if (target.exists()) error("Folder already exists")
            if (!target.mkdirs()) error("Unable to create folder in this directory")
            target
        }
    }

    suspend fun renameItem(path: String, newName: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = newName.trim()
            if (clean.isEmpty()) error("Name cannot be empty")
            val src = File(path)
            if (!src.exists()) error("File not found")
            val dst = File(src.parentFile, clean)
            if (dst.exists()) error("An item named '$clean' already exists")
            if (!src.renameTo(dst)) error("Rename failed for ${src.name}")
            dst
        }
    }

    suspend fun deleteOrTrash(item: DeviceFileItem, useRecycleBin: Boolean): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(item.path)
            if (!file.exists()) error("File no longer exists")
            if (useRecycleBin) {
                val trashTarget = File(trashDir, "${UUID.randomUUID()}_${file.name}")
                val size = if (file.isDirectory) file.walkTopDown().filter { it.isFile }.sumOf { it.length() } else file.length()
                val moved = file.renameTo(trashTarget)
                if (!moved) {
                    file.copyRecursively(trashTarget, overwrite = true)
                    file.deleteRecursively()
                }
                recycleDao.insertTrash(
                    RecycleBinEntity(
                        originalPath = file.absolutePath,
                        trashPath = trashTarget.absolutePath,
                        name = file.name,
                        isDirectory = item.isDirectory,
                        sizeBytes = size
                    )
                )
                true
            } else {
                file.deleteRecursively()
                false
            }
        }
    }

    suspend fun restoreFromTrash(entry: RecycleBinEntity): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val trashed = File(entry.trashPath)
            val original = File(entry.originalPath)
            original.parentFile?.mkdirs()
            val target = if (original.exists()) {
                File(original.parentFile, "restored_${original.name}")
            } else original
            if (trashed.exists()) {
                if (!trashed.renameTo(target)) {
                    trashed.copyRecursively(target, overwrite = true)
                    trashed.deleteRecursively()
                }
            }
            recycleDao.deleteTrashById(entry.id)
            target
        }
    }

    suspend fun deleteTrashForever(entry: RecycleBinEntity) = withContext(Dispatchers.IO) {
        File(entry.trashPath).deleteRecursively()
        recycleDao.deleteTrashById(entry.id)
    }

    suspend fun toggleStarDeviceFile(item: DeviceFileItem) {
        if (item.isStarred) {
            starredDao.unstar(item.path)
        } else {
            starredDao.star(
                StarredDeviceFileEntity(
                    path = item.path,
                    name = item.name,
                    sizeBytes = item.sizeBytes,
                    mimeType = item.mimeType,
                    isDirectory = item.isDirectory
                )
            )
        }
    }

    suspend fun moveFileToVault(sourceFile: File): Result<VaultEntryEntity> = withContext(Dispatchers.IO) {
        runCatching {
            if (!sourceFile.exists() || !sourceFile.isFile) error("Only readable files can be encrypted in Vault")
            val rawBytes = sourceFile.readBytes()
            val (cipherBytes, iv) = crypto.encryptBytes(rawBytes)
            val blobFile = File(vaultDir, "${UUID.randomUUID()}.beelock")
            blobFile.writeBytes(cipherBytes)
            val entry = VaultEntryEntity(
                originalName = sourceFile.name,
                mimeType = guessMime(sourceFile.name),
                sizeBytes = sourceFile.length(),
                encryptedBlobPath = blobFile.absolutePath,
                ivBase64 = iv
            )
            val id = vaultDao.insertEntry(entry)
            sourceFile.delete()
            entry.copy(id = id)
        }
    }

    suspend fun importUriToVault(uri: Uri): Result<VaultEntryEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            var name = "vault_item_${System.currentTimeMillis()}"
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) name = cursor.getString(idx) ?: name
            }
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Unable to read file")
            val (cipherBytes, iv) = crypto.encryptBytes(rawBytes)
            val blobFile = File(vaultDir, "${UUID.randomUUID()}.beelock")
            blobFile.writeBytes(cipherBytes)
            val entry = VaultEntryEntity(
                originalName = name,
                mimeType = resolver.getType(uri) ?: guessMime(name),
                sizeBytes = rawBytes.size.toLong(),
                encryptedBlobPath = blobFile.absolutePath,
                ivBase64 = iv
            )
            val id = vaultDao.insertEntry(entry)
            entry.copy(id = id)
        }
    }

    suspend fun decryptVaultEntryToTemp(entry: VaultEntryEntity): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val blob = File(entry.encryptedBlobPath)
            if (!blob.exists()) error("Encrypted vault blob missing")
            val plain = crypto.decryptBytes(blob.readBytes(), entry.ivBase64)
            val previewDir = File(context.cacheDir, "vault_preview").apply { mkdirs() }
            val outFile = File(previewDir, entry.originalName)
            outFile.writeBytes(plain)
            outFile
        }
    }

    suspend fun deleteVaultEntry(entry: VaultEntryEntity) = withContext(Dispatchers.IO) {
        File(entry.encryptedBlobPath).delete()
        vaultDao.deleteEntry(entry.id)
    }

    suspend fun scanStorageOverview(): StorageOverview = withContext(Dispatchers.IO) {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes
        val free = stat.availableBytes
        val used = (total - free).coerceAtLeast(0L)
        val pct = if (total > 0L) (used.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f) else 0f

        val images = scanMediaStore(FileCategory.IMAGE, emptySet())
        val videos = scanMediaStore(FileCategory.VIDEO, emptySet())
        val audio = scanMediaStore(FileCategory.AUDIO, emptySet())

        val imgBytes = images.sumOf { it.sizeBytes }
        val vidBytes = videos.sumOf { it.sizeBytes }
        val audBytes = audio.sumOf { it.sizeBytes }

        val docsBytes = resolveBrowseRoot().walkTopDown()
            .maxDepth(4)
            .filter { it.isFile && inferCategory(it.name) in setOf(FileCategory.DOCUMENT, FileCategory.ARCHIVE, FileCategory.CODE, FileCategory.FONT) }
            .sumOf { it.length() }

        val accounted = imgBytes + vidBytes + audBytes + docsBytes
        val otherBytes = (used - accounted).coerceAtLeast(0L)

        StorageOverview(
            totalBytes = total,
            usedBytes = used,
            freeBytes = free,
            usedPercent = pct,
            imagesBytes = imgBytes,
            videosBytes = vidBytes,
            audioBytes = audBytes,
            docsAndArchivesBytes = docsBytes,
            appsAndOtherBytes = otherBytes,
            imagesCount = images.size,
            videosCount = videos.size,
            audioCount = audio.size
        )
    }

    suspend fun scanMediaStore(
        category: FileCategory,
        starredPaths: Set<String>
    ): List<DeviceFileItem> = withContext(Dispatchers.IO) {
        val uri = when (category) {
            FileCategory.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            FileCategory.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            FileCategory.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            else -> return@withContext emptyList()
        }

        val items = mutableListOf<DeviceFileItem>()
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.DATA
        )

        runCatching {
            context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
                val dataCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol) ?: "media_$id"
                    val size = cursor.getLong(sizeCol)
                    val modified = cursor.getLong(dateCol) * 1000L
                    val mime = cursor.getString(mimeCol) ?: guessMime(name)
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val resolvedPath = rawPath ?: ContentUris.withAppendedId(uri, id).toString()

                    items.add(
                        DeviceFileItem(
                            path = resolvedPath,
                            name = name,
                            isDirectory = false,
                            sizeBytes = size,
                            lastModified = modified,
                            mimeType = mime,
                            category = category,
                            isStarred = starredPaths.contains(resolvedPath)
                        )
                    )
                }
            }
        }

        // Also include matching files from workspaceRoot
        workspaceRoot.walkTopDown().filter { it.isFile && inferCategory(it.name) == category }.forEach { f ->
            if (items.none { it.path == f.absolutePath }) {
                items.add(
                    DeviceFileItem(
                        path = f.absolutePath,
                        name = f.name,
                        isDirectory = false,
                        sizeBytes = f.length(),
                        lastModified = f.lastModified(),
                        mimeType = guessMime(f.name),
                        category = category,
                        isStarred = starredPaths.contains(f.absolutePath)
                    )
                )
            }
        }
        items
    }

    suspend fun scanAllAccessibleFiles(
        showHidden: Boolean,
        starredPaths: Set<String>
    ): List<DeviceFileItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<DeviceFileItem>()
        val roots = linkedSetOf(resolveBrowseRoot(), workspaceRoot)
        for (root in roots) {
            if (!root.exists()) continue
            root.walkTopDown()
                .maxDepth(5)
                .onEnter { dir -> showHidden || !dir.name.startsWith(".") }
                .filter { it != root && (showHidden || !it.name.startsWith(".")) }
                .take(400)
                .forEach { f ->
                    result.add(
                        DeviceFileItem(
                            path = f.absolutePath,
                            name = f.name,
                            isDirectory = f.isDirectory,
                            sizeBytes = if (f.isDirectory) 0L else f.length(),
                            lastModified = f.lastModified(),
                            mimeType = if (f.isDirectory) "inode/directory" else guessMime(f.name),
                            category = inferCategory(f.name),
                            isHidden = f.name.startsWith("."),
                            isStarred = starredPaths.contains(f.absolutePath)
                        )
                    )
                }
        }
        result.distinctBy { it.path }
    }

    suspend fun scanHiddenFiles(starredPaths: Set<String>): List<DeviceFileItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<DeviceFileItem>()
        val roots = linkedSetOf(resolveBrowseRoot(), workspaceRoot)
        for (root in roots) {
            if (!root.exists()) continue
            root.walkTopDown()
                .maxDepth(5)
                .filter { it != root && it.name.startsWith(".") && it.name != ".beelock_seeded" }
                .take(200)
                .forEach { f ->
                    result.add(
                        DeviceFileItem(
                            path = f.absolutePath,
                            name = f.name,
                            isDirectory = f.isDirectory,
                            sizeBytes = if (f.isDirectory) 0L else f.length(),
                            lastModified = f.lastModified(),
                            mimeType = if (f.isDirectory) "inode/directory" else guessMime(f.name),
                            category = inferCategory(f.name),
                            isHidden = true,
                            isStarred = starredPaths.contains(f.absolutePath)
                        )
                    )
                }
        }
        result.distinctBy { it.path }
    }

    suspend fun scanLargeFiles(minBytes: Long, starredPaths: Set<String>): List<DeviceFileItem> = withContext(Dispatchers.IO) {
        scanAllAccessibleFiles(showHidden = false, starredPaths = starredPaths)
            .filter { !it.isDirectory && it.sizeBytes >= minBytes }
            .sortedByDescending { it.sizeBytes }
    }

    suspend fun findDuplicateGroups(starredPaths: Set<String>): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val allFiles = scanAllAccessibleFiles(showHidden = false, starredPaths = starredPaths)
            .filter { !it.isDirectory && it.sizeBytes > 0L }

        val bySize = allFiles.groupBy { it.sizeBytes }.filterValues { it.size > 1 }
        val groups = mutableListOf<DuplicateGroup>()

        for ((size, candidates) in bySize) {
            val byHash = candidates.groupBy { item -> computeSha256(File(item.path)) }
            for ((hash, dupes) in byHash) {
                if (hash.isNotBlank() && dupes.size > 1) {
                    groups.add(DuplicateGroup(sha256 = hash, sizeBytes = size, files = dupes))
                }
            }
        }
        groups.sortedByDescending { it.reclaimableBytes }
    }

    private fun computeSha256(file: File): String {
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            FileInputStream(file).use { fis ->
                while (true) {
                    val read = fis.read(buffer)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        }.getOrDefault("")
    }

    private fun guessMime(name: String): String {
        return when (name.substringAfterLast('.', "").lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "mp3" -> "audio/mpeg"
            "pdf" -> "application/pdf"
            "zip" -> "application/zip"
            "apk" -> "application/vnd.android.package-archive"
            "txt", "md", "kt", "json", "xml" -> "text/plain"
            else -> "application/octet-stream"
        }
    }
}
