package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.PersonalTelegramCredentials
import com.example.data.db.CloudFileEntity
import com.example.data.db.CloudFolderEntity
import com.example.data.storage.FileSortOrder
import com.example.ui.components.BeeLockLogoAvatar
import com.example.ui.components.FileCategory
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarToggleButton
import com.example.ui.components.TextInputDialog
import com.example.ui.components.displayFileName
import com.example.ui.components.formatFileSize

@Composable
fun CloudScreen(
    credentials: PersonalTelegramCredentials,
    folders: List<CloudFolderEntity>,
    files: List<CloudFileEntity>,
    currentFolderId: Long?,
    filterCategory: FileCategory?,
    sortOrder: FileSortOrder,
    isGridMode: Boolean,
    showFileExtensions: Boolean,
    onOpenSearch: () -> Unit,
    onToggleFilterCategory: (FileCategory) -> Unit,
    onToggleSortOrder: () -> Unit,
    onToggleGridMode: () -> Unit,
    onOpenTelegramCredentials: () -> Unit,
    onUploadClick: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onOpenFolder: (Long?) -> Unit,
    onToggleStar: (CloudFileEntity) -> Unit,
    onDownloadAndOpen: (CloudFileEntity) -> Unit,
    onShareCloudFile: (CloudFileEntity) -> Unit,
    onDeleteCloudFile: (CloudFileEntity) -> Unit,
    onSyncNow: () -> Unit
) {
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var inspectingFile by remember { mutableStateOf<CloudFileEntity?>(null) }

    if (currentFolderId != null) {
        BackHandler { onOpenFolder(null) }
    }

    val activeFolder = folders.find { it.id == currentFolderId }
    val visibleFiles = remember(files, currentFolderId, filterCategory, sortOrder) {
        val base = files.filter { file ->
            val matchesFolder = if (currentFolderId == null) true else file.folderId == currentFolderId
            val matchesCat = filterCategory == null || file.category == filterCategory.name
            matchesFolder && matchesCat
        }
        when (sortOrder) {
            FileSortOrder.NAME_ASC -> base.sortedBy { it.name.lowercase() }
            FileSortOrder.DATE_DESC -> base.sortedByDescending { it.updatedAt }
            FileSortOrder.SIZE_DESC -> base.sortedByDescending { it.sizeBytes }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Action Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("cloud_search_action")) {
                Icon(Icons.Filled.Search, contentDescription = "Search cloud")
            }
            IconButton(
                onClick = { onToggleFilterCategory(FileCategory.IMAGE) },
                modifier = Modifier.testTag("cloud_filter_images")
            ) {
                Icon(
                    Icons.Filled.Image,
                    contentDescription = "Filter images",
                    tint = if (filterCategory == FileCategory.IMAGE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onToggleFilterCategory(FileCategory.AUDIO) },
                modifier = Modifier.testTag("cloud_filter_audio")
            ) {
                Icon(
                    Icons.Filled.AudioFile,
                    contentDescription = "Filter audio",
                    tint = if (filterCategory == FileCategory.AUDIO) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleSortOrder, modifier = Modifier.testTag("cloud_sort_toggle")) {
                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Toggle sort (${sortOrder.label})")
            }
            IconButton(onClick = onToggleGridMode, modifier = Modifier.testTag("cloud_view_toggle")) {
                Icon(
                    if (isGridMode) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
                    contentDescription = "Toggle Grid or List"
                )
            }
            Box {
                IconButton(onClick = { showMoreMenu = true }, modifier = Modifier.testTag("cloud_more_menu")) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More cloud options")
                }
                DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Telegram API Credentials") },
                        leadingIcon = { Icon(Icons.Filled.VpnKey, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onOpenTelegramCredentials()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Sync Now") },
                        leadingIcon = { Icon(Icons.Filled.CloudDone, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onSyncNow()
                        }
                    )
                }
            }
        }

        // Scrollable Body
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title + Active Status + Profile + Telegram Credentials shortcut
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeFolder != null) {
                        IconButton(onClick = { onOpenFolder(null) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Cloud root")
                        }
                    } else {
                        BeeLockLogoAvatar(size = 44.dp, showBadge = true)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = activeFolder?.name ?: "Cloud",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (credentials.sessionState.isConfigured) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(
                            text = "${credentials.displayName} · ${credentials.sessionState.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = onOpenTelegramCredentials,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("cloud_api_setup_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.VpnKey, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (credentials.sessionState.isConfigured) "API Ready" else "Setup API",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Dual Large Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onUploadClick,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("cloud_upload_button")
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Upload")
                    }
                    FilledTonalButton(
                        onClick = { showNewFolderDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("cloud_new_folder_button")
                    ) {
                        Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+ New folder")
                    }
                }
            }

            // Folders section (at root)
            if (currentFolderId == null && folders.isNotEmpty()) {
                item {
                    SectionHeader(title = "Folders")
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(folders, key = { it.id }) { folder ->
                            val count = files.count { it.folderId == folder.id }
                            GlassCard(
                                onClick = { onOpenFolder(folder.id) },
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = 14.dp,
                                modifier = Modifier
                                    .width(150.dp)
                                    .testTag("cloud_folder_${folder.name.lowercase()}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text(folder.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("$count files", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Files Header
            item {
                val filterLabel = filterCategory?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "All"
                SectionHeader(title = "Files ($filterLabel · ${visibleFiles.size})")
            }

            if (visibleFiles.isEmpty()) {
                item {
                    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                            Text("No cloud files match here", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Upload a file or clear category filters to view your cloud items.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (isGridMode) {
                val rows = visibleFiles.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { file ->
                            CloudFileGridCard(
                                file = file,
                                showExtensions = showFileExtensions,
                                onClick = { inspectingFile = file },
                                onToggleStar = { onToggleStar(file) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(visibleFiles, key = { it.id }) { file ->
                    GlassCard(
                        onClick = { inspectingFile = file },
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = 12.dp,
                        modifier = Modifier.testTag("cloud_file_row_${file.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FileTypeBadge(fileName = file.name)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayFileName(file.name, showFileExtensions, false),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatFileSize(file.sizeBytes)} · ${if (file.cachedPath != null) "Cached" else "Cloud"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StarToggleButton(
                                isStarred = file.isStarred,
                                onToggle = { onToggleStar(file) },
                                testTag = "cloud_star_${file.id}"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        TextInputDialog(
            title = "New Cloud Folder",
            label = "Folder name",
            onDismiss = { showNewFolderDialog = false },
            onConfirm = onCreateFolder
        )
    }

    inspectingFile?.let { file ->
        AlertDialog(
            onDismissRequest = { inspectingFile = null },
            title = { Text(file.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Size: ${formatFileSize(file.sizeBytes)}", style = MaterialTheme.typography.bodyMedium)
                    Text("MIME: ${file.mimeType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("TDLib Object ID: ${file.telegramFileId ?: "Pending"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onDownloadAndOpen(file)
                    inspectingFile = null
                }) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download & Open")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onShareCloudFile(file)
                        inspectingFile = null
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share")
                    }
                    TextButton(onClick = {
                        onDeleteCloudFile(file)
                        inspectingFile = null
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        )
    }
}

@Composable
private fun CloudFileGridCard(
    file: CloudFileEntity,
    showExtensions: Boolean,
    onClick: () -> Unit,
    onToggleStar: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        contentPadding = 12.dp,
        modifier = modifier.testTag("cloud_file_card_${file.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            FileTypeBadge(fileName = file.name, size = 42.dp)
            StarToggleButton(
                isStarred = file.isStarred,
                onToggle = onToggleStar,
                testTag = "cloud_grid_star_${file.id}"
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = displayFileName(file.name, showExtensions, false),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = formatFileSize(file.sizeBytes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
