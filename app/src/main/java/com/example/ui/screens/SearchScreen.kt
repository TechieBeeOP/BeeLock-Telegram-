package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CloudFileEntity
import com.example.data.storage.DeviceFileItem
import com.example.ui.components.FileCategory
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.StarToggleButton
import com.example.ui.components.displayFileName
import com.example.ui.components.formatFileSize

private enum class SearchChip(val label: String) {
    ALL("All"),
    IMAGES("Images"),
    VIDEOS("Videos"),
    AUDIO("Audio"),
    DOCS("Docs")
}

@Composable
fun SearchScreen(
    initialCategory: String?,
    deviceFiles: List<DeviceFileItem>,
    cloudFiles: List<CloudFileEntity>,
    showFileExtensions: Boolean,
    onBack: () -> Unit,
    onOpenDeviceFile: (DeviceFileItem) -> Unit,
    onOpenDeviceFolder: (String) -> Unit,
    onToggleDeviceStar: (DeviceFileItem) -> Unit,
    onInspectCloudFile: (CloudFileEntity) -> Unit,
    onToggleCloudStar: (CloudFileEntity) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedChip by rememberSaveable {
        mutableStateOf(
            when (initialCategory?.lowercase()) {
                "images" -> SearchChip.IMAGES
                "videos" -> SearchChip.VIDEOS
                "audio" -> SearchChip.AUDIO
                "docs" -> SearchChip.DOCS
                else -> SearchChip.ALL
            }
        )
    }

    val shouldShowResults = query.isNotBlank() || selectedChip != SearchChip.ALL

    val matchingCloud = remember(cloudFiles, query, selectedChip) {
        if (!shouldShowResults) emptyList()
        else cloudFiles.filter { file ->
            val qMatch = query.isBlank() || file.name.contains(query, ignoreCase = true)
            val catMatch = when (selectedChip) {
                SearchChip.ALL -> true
                SearchChip.IMAGES -> file.category == FileCategory.IMAGE.name
                SearchChip.VIDEOS -> file.category == FileCategory.VIDEO.name
                SearchChip.AUDIO -> file.category == FileCategory.AUDIO.name
                SearchChip.DOCS -> file.category in setOf(
                    FileCategory.DOCUMENT.name,
                    FileCategory.CODE.name,
                    FileCategory.FONT.name,
                    FileCategory.ARCHIVE.name
                )
            }
            qMatch && catMatch
        }
    }

    val matchingDevice = remember(deviceFiles, query, selectedChip) {
        if (!shouldShowResults) emptyList()
        else deviceFiles.filter { item ->
            val qMatch = query.isBlank() || item.name.contains(query, ignoreCase = true)
            val catMatch = when (selectedChip) {
                SearchChip.ALL -> true
                SearchChip.IMAGES -> !item.isDirectory && item.category == FileCategory.IMAGE
                SearchChip.VIDEOS -> !item.isDirectory && item.category == FileCategory.VIDEO
                SearchChip.AUDIO -> !item.isDirectory && item.category == FileCategory.AUDIO
                SearchChip.DOCS -> !item.isDirectory && item.category in setOf(
                    FileCategory.DOCUMENT,
                    FileCategory.CODE,
                    FileCategory.FONT,
                    FileCategory.ARCHIVE
                )
            }
            qMatch && catMatch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Search Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search files and folders") },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_query_input")
            )
        }

        // Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SearchChip.entries) { chip ->
                FilterChip(
                    selected = selectedChip == chip,
                    onClick = { selectedChip = chip },
                    label = { Text(chip.label) },
                    modifier = Modifier.testTag("search_chip_${chip.label.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!shouldShowResults) {
            // Centered Initial Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.size(84.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Search across Cloud & Device", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Type a filename or tap a category chip above to filter documents, photos, videos, and audio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (matchingCloud.isEmpty() && matchingDevice.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No matching files", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Try a different keyword or rebuild the file index in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (matchingCloud.isNotEmpty()) {
                    item {
                        Text(
                            "In BeeLock Cloud (${matchingCloud.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(matchingCloud, key = { "cloud_${it.id}" }) { file ->
                        GlassCard(
                            onClick = { onInspectCloudFile(file) },
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = 12.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FileTypeBadge(fileName = file.name)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        displayFileName(file.name, showFileExtensions, false),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${formatFileSize(file.sizeBytes)} · Cloud",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StarToggleButton(
                                    isStarred = file.isStarred,
                                    onToggle = { onToggleCloudStar(file) },
                                    testTag = "search_cloud_star_${file.id}"
                                )
                            }
                        }
                    }
                }

                if (matchingDevice.isNotEmpty()) {
                    item {
                        Text(
                            "On This Device (${matchingDevice.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(matchingDevice, key = { "dev_${it.path}" }) { item ->
                        GlassCard(
                            onClick = { if (item.isDirectory) onOpenDeviceFolder(item.path) else onOpenDeviceFile(item) },
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = 12.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FileTypeBadge(fileName = item.name, isDirectory = item.isDirectory, category = item.category)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        displayFileName(item.name, showFileExtensions, item.isDirectory),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (item.isDirectory) "Folder" else formatFileSize(item.sizeBytes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StarToggleButton(
                                    isStarred = item.isStarred,
                                    onToggle = { onToggleDeviceStar(item) },
                                    testTag = "search_dev_star_${item.name}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
