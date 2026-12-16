package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.storage.DeviceFileItem
import com.example.data.storage.StorageOverview
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroPrimaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatFileSize

@Composable
fun ToolsScreen(
    storageOverview: StorageOverview,
    recycleBinCount: Int,
    compressProgress: Float?,
    availableFilesForCompress: List<DeviceFileItem>,
    onOpenStorageAnalyzer: () -> Unit,
    onOpenLargeFiles: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenRecycleBin: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenHiddenFiles: () -> Unit,
    onCompressSelected: (List<DeviceFileItem>, String) -> Unit
) {
    var showCompressPicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Tools", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Free up space and manage your files",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme-colored Storage Analyzer Card
        item {
            val pct = (storageOverview.usedPercent * 100).toInt()
            HeroPrimaryCard(
                onClick = onOpenStorageAnalyzer,
                modifier = Modifier.testTag("tools_storage_analyzer_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                        CircularProgressIndicator(
                            progress = { storageOverview.usedPercent },
                            modifier = Modifier.size(64.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 6.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Storage analyzer",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${formatFileSize(storageOverview.usedBytes)} of ${formatFileSize(storageOverview.totalBytes)} used",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                        Text(
                            "${formatFileSize(storageOverview.freeBytes)} available",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open storage breakdown",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        if (compressProgress != null) {
            item {
                GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 14.dp) {
                    Text("Compressing archive to Downloads...", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { compressProgress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Clean up section
        item {
            SectionHeader(title = "Clean up")
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 6.dp) {
                ToolRow(
                    icon = Icons.Filled.Storage,
                    title = "Large files",
                    subtitle = "Files over 50 MB, biggest first",
                    onClick = onOpenLargeFiles,
                    testTag = "tool_large_files"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ToolRow(
                    icon = Icons.Filled.ContentCopy,
                    title = "Duplicates",
                    subtitle = "Identical copies taking extra space",
                    onClick = onOpenDuplicates,
                    testTag = "tool_duplicates"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ToolRow(
                    icon = Icons.Filled.DeleteOutline,
                    title = "Recycle bin",
                    subtitle = if (recycleBinCount > 0) "$recycleBinCount item(s) · Restore or delete" else "Restore or permanently delete",
                    onClick = onOpenRecycleBin,
                    testTag = "tool_recycle_bin"
                )
            }
        }

        // Files section
        item {
            SectionHeader(title = "Files")
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 6.dp) {
                ToolRow(
                    icon = Icons.Filled.Download,
                    title = "Downloads",
                    subtitle = "Open your Downloads folder",
                    onClick = onOpenDownloads,
                    testTag = "tool_downloads"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ToolRow(
                    icon = Icons.Filled.VisibilityOff,
                    title = "Hidden files",
                    subtitle = "Dot-files and hidden folders",
                    onClick = onOpenHiddenFiles,
                    testTag = "tool_hidden_files"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ToolRow(
                    icon = Icons.Filled.Archive,
                    title = "Compress",
                    subtitle = "Zip files into Downloads",
                    onClick = { showCompressPicker = true },
                    testTag = "tool_compress"
                )
            }
        }
    }

    if (showCompressPicker) {
        CompressFilesDialog(
            candidates = availableFilesForCompress.filter { !it.isDirectory }.take(40),
            onDismiss = { showCompressPicker = false },
            onConfirm = { selected, archiveName ->
                onCompressSelected(selected, archiveName)
                showCompressPicker = false
            }
        )
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CompressFilesDialog(
    candidates: List<DeviceFileItem>,
    onDismiss: () -> Unit,
    onConfirm: (List<DeviceFileItem>, String) -> Unit
) {
    val selectedPaths = remember { mutableStateListOf<String>() }
    var archiveName by remember { mutableStateOf("BeeLock_Archive_${System.currentTimeMillis() / 1000}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create ZIP Archive") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = archiveName,
                    onValueChange = { archiveName = it },
                    label = { Text("Archive filename (.zip)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Select files (${selectedPaths.size} chosen):", style = MaterialTheme.typography.labelMedium)
                if (candidates.isEmpty()) {
                    Text("No files indexed yet. Open Settings → Rebuild file index.", style = MaterialTheme.typography.bodySmall)
                } else {
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(candidates, key = { it.path }) { item ->
                            val checked = selectedPaths.contains(item.path)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedPaths.remove(item.path) else selectedPaths.add(item.path)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) selectedPaths.add(item.path) else selectedPaths.remove(item.path)
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                                    Text(formatFileSize(item.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = candidates.filter { selectedPaths.contains(it.path) }
                    onConfirm(chosen, archiveName)
                },
                enabled = selectedPaths.isNotEmpty() && archiveName.isNotBlank()
            ) {
                Text("Compress")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
