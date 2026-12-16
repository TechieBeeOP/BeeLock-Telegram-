package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.RecycleBinEntity
import com.example.data.storage.DeviceFileItem
import com.example.data.storage.DuplicateGroup
import com.example.data.storage.StorageOverview
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.formatFileSize

@Composable
fun StorageAnalyzerScreen(
    overview: StorageOverview,
    onBack: () -> Unit,
    onOpenLargeFiles: () -> Unit,
    onOpenDuplicates: () -> Unit
) {
    val total = overview.totalBytes.coerceAtLeast(1L).toFloat()
    val breakdown = listOf(
        Triple("Images", overview.imagesBytes, Color(0xFFEC4899)),
        Triple("Videos", overview.videosBytes, Color(0xFF6366F1)),
        Triple("Audio", overview.audioBytes, Color(0xFF0D9488)),
        Triple("Docs & Archives", overview.docsAndArchivesBytes, MaterialTheme.colorScheme.primary),
        Triple("Apps & System", overview.appsAndOtherBytes, Color(0xFF64748B))
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = "Storage Analyzer", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 18.dp) {
                    Text(
                        "${formatFileSize(overview.usedBytes)} used of ${formatFileSize(overview.totalBytes)}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { overview.usedPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "${formatFileSize(overview.freeBytes)} free space remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(breakdown) { (label, bytes, color) ->
                val ratio = (bytes / total).coerceIn(0f, 1f)
                GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.titleSmall)
                        Text(formatFileSize(bytes), style = MaterialTheme.typography.labelLarge, color = color)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = color,
                        trackColor = color.copy(alpha = 0.16f)
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onOpenLargeFiles, modifier = Modifier.weight(1f)) {
                        Text("Large files")
                    }
                    OutlinedButton(onClick = onOpenDuplicates, modifier = Modifier.weight(1f)) {
                        Text("Duplicates")
                    }
                }
            }
        }
    }
}

@Composable
fun LargeFilesScreen(
    largeFiles: List<DeviceFileItem>,
    thresholdMb: Int,
    isScanning: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onChangeThresholdMb: (Int) -> Unit,
    onDeleteSelected: (List<DeviceFileItem>) -> Unit,
    onOpenFile: (DeviceFileItem) -> Unit
) {
    LaunchedEffect(Unit) { onRefresh() }
    val selected = remember { mutableStateListOf<String>() }

    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = "Large Files", onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(50, 10, 1).forEach { mb ->
                FilterChip(
                    selected = thresholdMb == mb,
                    onClick = { onChangeThresholdMb(mb) },
                    label = { Text("> $mb MB") }
                )
            }
        }

        if (selected.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${selected.size} selected", style = MaterialTheme.typography.titleSmall)
                Button(
                    onClick = {
                        val targets = largeFiles.filter { selected.contains(it.path) }
                        onDeleteSelected(targets)
                        selected.clear()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clean selected")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isScanning) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            if (largeFiles.isEmpty() && !isScanning) {
                item {
                    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
                        Text("No files over $thresholdMb MB found", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Try lowering the threshold chip above or your storage is already clean.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(largeFiles, key = { it.path }) { item ->
                    val checked = selected.contains(item.path)
                    GlassCard(
                        onClick = { onOpenFile(item) },
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) selected.add(item.path) else selected.remove(item.path)
                                }
                            )
                            FileTypeBadge(fileName = item.name, category = item.category)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatFileSize(item.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DuplicatesScreen(
    groups: List<DuplicateGroup>,
    isScanning: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCleanExtras: (List<DeviceFileItem>) -> Unit
) {
    LaunchedEffect(Unit) { onRefresh() }
    val totalReclaimable = groups.sumOf { it.reclaimableBytes }

    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = "Duplicates", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isScanning) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            item {
                GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${groups.size} duplicate group(s)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Reclaimable: ${formatFileSize(totalReclaimable)} via SHA-256 verification",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (groups.isNotEmpty()) {
                            Button(onClick = {
                                val extras = groups.flatMap { it.files.drop(1) }
                                onCleanExtras(extras)
                            }) {
                                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Keep 1 Each")
                            }
                        }
                    }
                }
            }

            if (groups.isEmpty() && !isScanning) {
                item {
                    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
                        Text("Zero duplicate files detected", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Identical files sharing the same size and SHA-256 hash appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(groups, key = { it.sha256 }) { group ->
                    GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${group.files.size} copies · ${formatFileSize(group.sizeBytes)} each",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = { onCleanExtras(group.files.drop(1)) }) {
                                Text("Remove ${group.files.size - 1} extra")
                            }
                        }
                        group.files.forEachIndexed { idx, f ->
                            Text(
                                text = "${if (idx == 0) "[Keep] " else "[Copy] "}${f.name}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecycleBinScreen(
    entries: List<RecycleBinEntity>,
    onBack: () -> Unit,
    onRestore: (RecycleBinEntity) -> Unit,
    onDeleteForever: (RecycleBinEntity) -> Unit,
    onEmptyAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Recycle Bin", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            if (entries.isNotEmpty()) {
                TextButton(onClick = onEmptyAll) {
                    Text("Empty", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (entries.isEmpty()) {
                item {
                    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
                        Text("Recycle bin is empty", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Files deleted while 'Use recycle bin' is enabled are held safely for 30 days.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FileTypeBadge(fileName = entry.name, isDirectory = entry.isDirectory)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatFileSize(entry.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onRestore(entry) }, modifier = Modifier.testTag("restore_${entry.id}")) {
                                Icon(Icons.Filled.Restore, contentDescription = "Restore", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteForever(entry) }, modifier = Modifier.testTag("delete_forever_${entry.id}")) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = "Delete forever", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HiddenFilesScreen(
    hiddenFiles: List<DeviceFileItem>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenFile: (DeviceFileItem) -> Unit,
    onDeleteItem: (DeviceFileItem) -> Unit
) {
    LaunchedEffect(Unit) { onRefresh() }
    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = "Hidden Files", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hiddenFiles.isEmpty()) {
                item {
                    GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("No dot-files found in scanned folders", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            } else {
                items(hiddenFiles, key = { it.path }) { item ->
                    GlassCard(
                        onClick = { if (!item.isDirectory) onOpenFile(item) },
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
                                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.path, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onDeleteItem(item) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete hidden item", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopSubScreenHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
