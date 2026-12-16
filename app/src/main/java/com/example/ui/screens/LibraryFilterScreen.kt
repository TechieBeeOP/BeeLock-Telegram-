package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CloudFileEntity
import com.example.data.storage.DeviceFileItem
import com.example.data.storage.PeopleCluster
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.StarToggleButton
import com.example.ui.components.displayFileName
import com.example.ui.components.formatFileSize

@Composable
fun LibraryFilterScreen(
    filterType: String,
    images: List<DeviceFileItem>,
    videos: List<DeviceFileItem>,
    audio: List<DeviceFileItem>,
    peopleClusters: List<PeopleCluster>,
    cloudFiles: List<CloudFileEntity>,
    starredDeviceFiles: List<DeviceFileItem>,
    showFileExtensions: Boolean,
    onBack: () -> Unit,
    onOpenDeviceFile: (DeviceFileItem) -> Unit,
    onToggleDeviceStar: (DeviceFileItem) -> Unit,
    onInspectCloudFile: (CloudFileEntity) -> Unit,
    onToggleCloudStar: (CloudFileEntity) -> Unit
) {
    val title = when (filterType) {
        "photos_videos" -> "Photos & Videos"
        "images" -> "Images"
        "videos" -> "Videos"
        "music", "audio" -> "Music & Audio"
        "people" -> "People"
        "starred" -> "Starred"
        else -> "Library"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = title, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (filterType) {
                "people" -> {
                    items(peopleClusters, key = { it.id }) { cluster ->
                        GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 14.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Face, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                Column {
                                    Text(cluster.name, style = MaterialTheme.typography.titleMedium)
                                    Text(cluster.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                "starred" -> {
                    val starredCloud = cloudFiles.filter { it.isStarred }
                    if (starredCloud.isEmpty() && starredDeviceFiles.isEmpty()) {
                        item {
                            EmptyLibraryCard("No starred files yet", "Tap the star icon on any cloud or device file to pin it here.")
                        }
                    } else {
                        if (starredCloud.isNotEmpty()) {
                            item { Text("Starred in Cloud", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                            items(starredCloud, key = { "sc_${it.id}" }) { file ->
                                GlassCard(onClick = { onInspectCloudFile(file) }, shape = RoundedCornerShape(18.dp), contentPadding = 12.dp) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        FileTypeBadge(fileName = file.name)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(displayFileName(file.name, showFileExtensions, false), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(formatFileSize(file.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        StarToggleButton(isStarred = true, onToggle = { onToggleCloudStar(file) }, testTag = "lib_unstar_cloud_${file.id}")
                                    }
                                }
                            }
                        }
                        if (starredDeviceFiles.isNotEmpty()) {
                            item { Text("Starred on Device", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                            items(starredDeviceFiles, key = { "sd_${it.path}" }) { item ->
                                DeviceLibraryRow(
                                    item = item,
                                    showExtensions = showFileExtensions,
                                    onClick = { onOpenDeviceFile(item) },
                                    onToggleStar = { onToggleDeviceStar(item) }
                                )
                            }
                        }
                    }
                }
                else -> {
                    val list = when (filterType) {
                        "photos_videos" -> (images + videos).sortedByDescending { it.lastModified }
                        "images" -> images
                        "videos" -> videos
                        "music", "audio" -> audio
                        else -> emptyList()
                    }
                    if (list.isEmpty()) {
                        item {
                            EmptyLibraryCard("No media items found", "Media files on your device or workspace will appear here automatically.")
                        }
                    } else {
                        items(list, key = { it.path }) { item ->
                            DeviceLibraryRow(
                                item = item,
                                showExtensions = showFileExtensions,
                                onClick = { onOpenDeviceFile(item) },
                                onToggleStar = { onToggleDeviceStar(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceLibraryRow(
    item: DeviceFileItem,
    showExtensions: Boolean,
    onClick: () -> Unit,
    onToggleStar: () -> Unit
) {
    GlassCard(onClick = onClick, shape = RoundedCornerShape(18.dp), contentPadding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FileTypeBadge(fileName = item.name, isDirectory = item.isDirectory, category = item.category)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    displayFileName(item.name, showExtensions, item.isDirectory),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatFileSize(item.sizeBytes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StarToggleButton(
                isStarred = item.isStarred,
                onToggle = onToggleStar,
                testTag = "lib_star_${item.name}"
            )
        }
    }
}

@Composable
private fun EmptyLibraryCard(title: String, subtitle: String) {
    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
