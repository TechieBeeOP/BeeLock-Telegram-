package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.storage.DeviceFileItem
import com.example.data.storage.FileSortOrder
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.FilePropertiesDialog
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.TextInputDialog
import com.example.ui.components.displayFileName
import com.example.ui.components.formatFileSize
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
fun FilesScreen(
    currentPath: String,
    rootPath: String,
    items: List<DeviceFileItem>,
    hasAllFilesAccess: Boolean,
    sortOrder: FileSortOrder,
    isGridMode: Boolean,
    showFileExtensions: Boolean,
    useRecycleBin: Boolean,
    confirmBeforeDeleting: Boolean,
    canNavigateUp: Boolean,
    onRequestAllFilesAccess: () -> Unit,
    onNavigateToFolder: (String) -> Unit,
    onNavigateUp: () -> Unit,
    onOpenSearch: () -> Unit,
    onCycleSortOrder: () -> Unit,
    onToggleGridMode: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onRenameItem: (DeviceFileItem, String) -> Unit,
    onDeleteItem: (DeviceFileItem) -> Unit,
    onToggleStar: (DeviceFileItem) -> Unit,
    onMoveToVault: (DeviceFileItem) -> Unit,
    onCompressItem: (DeviceFileItem) -> Unit,
    onShareItem: (DeviceFileItem) -> Unit,
    onOpenFile: (DeviceFileItem) -> Unit
) {
    var showCreateFolder by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<DeviceFileItem?>(null) }
    var propertiesTarget by remember { mutableStateOf<DeviceFileItem?>(null) }
    var deleteTarget by remember { mutableStateOf<DeviceFileItem?>(null) }

    if (canNavigateUp) {
        BackHandler { onNavigateUp() }
    }

    val headerTitle = remember(currentPath, rootPath) {
        if (currentPath == rootPath || !canNavigateUp) {
            "Internal Storage"
        } else {
            File(currentPath).name.ifBlank { "Internal Storage" }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (canNavigateUp) {
                IconButton(onClick = onNavigateUp, modifier = Modifier.testTag("files_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up one folder")
                }
            }
            Column(modifier = Modifier.weight(1f).padding(start = if (canNavigateUp) 4.dp else 8.dp)) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${items.size} items · ${sortOrder.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("files_search_button")) {
                Icon(Icons.Filled.Search, contentDescription = "Search files")
            }
            IconButton(onClick = onCycleSortOrder, modifier = Modifier.testTag("files_sort_button")) {
                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort files")
            }
            IconButton(onClick = onToggleGridMode, modifier = Modifier.testTag("files_grid_toggle")) {
                Icon(
                    if (isGridMode) Icons.AutoMirrored.Filled.ViewList else Icons.Filled.GridView,
                    contentDescription = "Toggle grid or list view"
                )
            }
            IconButton(onClick = { showCreateFolder = true }, modifier = Modifier.testTag("files_new_folder_button")) {
                Icon(Icons.Filled.CreateNewFolder, contentDescription = "Create folder")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!hasAllFilesAccess) {
                item {
                    GlassCard(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        contentPadding = 16.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable All Files Access", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Grant full storage permission on Android 15–17 to browse Android, DCIM, Download, and all device folders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRequestAllFilesAccess,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("grant_all_files_button")
                        ) {
                            Text("Grant Storage Permission")
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                            Text("This folder is empty", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap the + folder icon above to create a subfolder.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (isGridMode) {
                val rows = items.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            DeviceFileCard(
                                item = item,
                                showExtensions = showFileExtensions,
                                isGrid = true,
                                onClick = { if (item.isDirectory) onNavigateToFolder(item.path) else onOpenFile(item) },
                                onRename = { renameTarget = item },
                                onProperties = { propertiesTarget = item },
                                onToggleStar = { onToggleStar(item) },
                                onMoveToVault = { onMoveToVault(item) },
                                onCompress = { onCompressItem(item) },
                                onShare = { onShareItem(item) },
                                onDelete = {
                                    if (confirmBeforeDeleting) deleteTarget = item else onDeleteItem(item)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                items(items, key = { it.path }) { item ->
                    DeviceFileCard(
                        item = item,
                        showExtensions = showFileExtensions,
                        isGrid = false,
                        onClick = { if (item.isDirectory) onNavigateToFolder(item.path) else onOpenFile(item) },
                        onRename = { renameTarget = item },
                        onProperties = { propertiesTarget = item },
                        onToggleStar = { onToggleStar(item) },
                        onMoveToVault = { onMoveToVault(item) },
                        onCompress = { onCompressItem(item) },
                        onShare = { onShareItem(item) },
                        onDelete = {
                            if (confirmBeforeDeleting) deleteTarget = item else onDeleteItem(item)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showCreateFolder) {
        TextInputDialog(
            title = "New Folder",
            label = "Folder name",
            onDismiss = { showCreateFolder = false },
            onConfirm = onCreateFolder
        )
    }

    renameTarget?.let { target ->
        TextInputDialog(
            title = "Rename",
            label = "New name",
            initialValue = target.name,
            confirmLabel = "Rename",
            onDismiss = { renameTarget = null },
            onConfirm = { newName -> onRenameItem(target, newName) }
        )
    }

    propertiesTarget?.let { target ->
        FilePropertiesDialog(
            item = target,
            onDismiss = { propertiesTarget = null }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            itemName = target.name,
            useRecycleBin = useRecycleBin,
            onDismiss = { deleteTarget = null },
            onConfirm = { onDeleteItem(target) }
        )
    }
}

@Composable
private fun DeviceFileCard(
    item: DeviceFileItem,
    showExtensions: Boolean,
    isGrid: Boolean,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onProperties: () -> Unit,
    onToggleStar: () -> Unit,
    onMoveToVault: () -> Unit,
    onCompress: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val dateLabel = remember(item.lastModified) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(item.lastModified))
    }

    GlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        contentPadding = 12.dp,
        modifier = modifier.testTag("device_item_${item.name}")
    ) {
        if (isGrid) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FileTypeBadge(fileName = item.name, isDirectory = item.isDirectory, category = item.category)
                FileItemOverflowMenu(
                    expanded = menuExpanded,
                    onOpenMenu = { menuExpanded = true },
                    onDismiss = { menuExpanded = false },
                    item = item,
                    onRename = onRename,
                    onProperties = onProperties,
                    onToggleStar = onToggleStar,
                    onMoveToVault = onMoveToVault,
                    onCompress = onCompress,
                    onShare = onShare,
                    onDelete = onDelete
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = displayFileName(item.name, showExtensions, item.isDirectory),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (item.isDirectory) "${item.childCount} items · $dateLabel" else "${formatFileSize(item.sizeBytes)} · $dateLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FileTypeBadge(fileName = item.name, isDirectory = item.isDirectory, category = item.category)
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = displayFileName(item.name, showExtensions, item.isDirectory),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.isStarred) {
                            Icon(Icons.Filled.Star, contentDescription = "Starred", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        text = if (item.isDirectory) "${item.childCount} items · $dateLabel" else "${formatFileSize(item.sizeBytes)} · $dateLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FileItemOverflowMenu(
                    expanded = menuExpanded,
                    onOpenMenu = { menuExpanded = true },
                    onDismiss = { menuExpanded = false },
                    item = item,
                    onRename = onRename,
                    onProperties = onProperties,
                    onToggleStar = onToggleStar,
                    onMoveToVault = onMoveToVault,
                    onCompress = onCompress,
                    onShare = onShare,
                    onDelete = onDelete
                )
            }
        }
    }
}

@Composable
private fun FileItemOverflowMenu(
    expanded: Boolean,
    onOpenMenu: () -> Unit,
    onDismiss: () -> Unit,
    item: DeviceFileItem,
    onRename: () -> Unit,
    onProperties: () -> Unit,
    onToggleStar: () -> Unit,
    onMoveToVault: () -> Unit,
    onCompress: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Box {
        IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("more_${item.name}")) {
            Icon(Icons.Filled.MoreVert, contentDescription = "File actions", modifier = Modifier.size(20.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
            DropdownMenuItem(
                text = { Text("Rename") },
                leadingIcon = { Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = null) },
                onClick = { onDismiss(); onRename() }
            )
            DropdownMenuItem(
                text = { Text("Properties") },
                leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) },
                onClick = { onDismiss(); onProperties() }
            )
            DropdownMenuItem(
                text = { Text(if (item.isStarred) "Unstar" else "Star / Pin") },
                leadingIcon = {
                    Icon(
                        if (item.isStarred) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null
                    )
                },
                onClick = { onDismiss(); onToggleStar() }
            )
            if (!item.isDirectory) {
                DropdownMenuItem(
                    text = { Text("Move to Private Vault") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    onClick = { onDismiss(); onMoveToVault() }
                )
            }
            DropdownMenuItem(
                text = { Text("Compress to ZIP") },
                leadingIcon = { Icon(Icons.Filled.Archive, contentDescription = null) },
                onClick = { onDismiss(); onCompress() }
            )
            DropdownMenuItem(
                text = { Text("Create Share Link") },
                leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                onClick = { onDismiss(); onShare() }
            )
            DropdownMenuItem(
                text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                onClick = { onDismiss(); onDelete() }
            )
        }
    }
}
