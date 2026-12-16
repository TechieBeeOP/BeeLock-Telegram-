package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cloud_folders")
data class CloudFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val parentId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val telegramChatId: String = "saved_messages"
)

@Entity(tableName = "cloud_files")
data class CloudFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderId: Long? = null,
    val name: String,
    val mimeType: String,
    val category: String,
    val sizeBytes: Long,
    val localStoragePath: String? = null,
    val cachedPath: String? = null,
    val telegramFileId: String? = null,
    val isStarred: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_entries")
data class VaultEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val encryptedBlobPath: String,
    val ivBase64: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recycle_bin")
data class RecycleBinEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalPath: String,
    val trashPath: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val deletedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L
)

@Entity(tableName = "share_links")
data class ShareLinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val filePath: String,
    val shareUrl: String,
    val downloadCount: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "starred_device_files")
data class StarredDeviceFileEntity(
    @PrimaryKey val path: String,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String,
    val isDirectory: Boolean,
    val starredAt: Long = System.currentTimeMillis()
)
