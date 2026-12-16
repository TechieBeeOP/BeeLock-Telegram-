package com.example.data.storage

import com.example.ui.components.FileCategory

enum class FileSortOrder(val label: String) {
    NAME_ASC("Name (A–Z)"),
    DATE_DESC("Newest first"),
    SIZE_DESC("Largest first")
}

data class DeviceFileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val mimeType: String,
    val category: FileCategory,
    val isHidden: Boolean = name.startsWith("."),
    val childCount: Int = 0,
    val isStarred: Boolean = false
)

data class StorageOverview(
    val totalBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val freeBytes: Long = 0L,
    val usedPercent: Float = 0f,
    val imagesBytes: Long = 0L,
    val videosBytes: Long = 0L,
    val audioBytes: Long = 0L,
    val docsAndArchivesBytes: Long = 0L,
    val appsAndOtherBytes: Long = 0L,
    val imagesCount: Int = 0,
    val videosCount: Int = 0,
    val audioCount: Int = 0
)

data class DuplicateGroup(
    val sha256: String,
    val sizeBytes: Long,
    val files: List<DeviceFileItem>
) {
    val reclaimableBytes: Long get() = if (files.size > 1) sizeBytes * (files.size - 1) else 0L
}

data class PeopleCluster(
    val id: String,
    val name: String,
    val photoCount: Int,
    val subtitle: String
)
