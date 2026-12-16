package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.PersonalTelegramCredentials
import com.example.data.db.CloudFileEntity
import com.example.data.db.CloudFolderEntity
import com.example.data.storage.StorageOverview
import com.example.ui.components.BeeLockLogoAvatar
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroPrimaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StarToggleButton
import com.example.ui.components.TextInputDialog
import com.example.ui.components.displayFileName
import com.example.ui.components.formatFileSize
import java.util.Calendar

@Composable
fun HomeScreen(
    credentials: PersonalTelegramCredentials,
    cloudFolders: List<CloudFolderEntity>,
    cloudFiles: List<CloudFileEntity>,
    storageOverview: StorageOverview,
    isSyncing: Boolean,
    showFileExtensions: Boolean,
    starredCount: Int,
    onOpenSearch: () -> Unit,
    onOpenCloud: () -> Unit,
    onOpenCloudFolder: (Long) -> Unit,
    onUploadClick: () -> Unit,
    onCreateCloudFolder: (String) -> Unit,
    onSyncClick: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenLibraryFilter: (String) -> Unit,
    onOpenStorageAnalyzer: () -> Unit,
    onOpenSettings: () -> Unit,
    onInspectCloudFile: (CloudFileEntity) -> Unit,
    onToggleCloudStar: (CloudFileEntity) -> Unit
) {
    var showNewFolderDialog by remember { mutableStateOf(false) }

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "syncSpin")
    val syncRotation by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "syncAngle"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Greeting + Profile + BeeLock Logo + Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${credentials.displayName} · BeeLock Cloud",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenSettings)
                    ) {
                        BeeLockLogoAvatar(
                            size = 44.dp,
                            showBadge = true,
                            badgeColor = if (credentials.sessionState.isConfigured) {
                                Color(0xFF10B981)
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }
        }

        // Search pill
        item {
            GlassCard(
                shape = RoundedCornerShape(28.dp),
                onClick = onOpenSearch,
                contentPadding = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_bar")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Search files, photos, people",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Primary Hero Cloud Card
        item {
            HeroPrimaryCard(
                onClick = onOpenCloud,
                modifier = Modifier.testTag("home_hero_cloud_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BeeLock Cloud",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${cloudFiles.size} files in ${cloudFolders.size} folders · tap for overview",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = if (credentials.sessionState.isConfigured) "TDLib Ready" else "Local Cloud",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroActionPill(
                        icon = Icons.Filled.CloudUpload,
                        label = "Upload",
                        onClick = onUploadClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_upload_button")
                    )
                    HeroActionPill(
                        icon = Icons.Filled.CreateNewFolder,
                        label = "Folder",
                        onClick = { showNewFolderDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_new_folder_button")
                    )
                    HeroActionPill(
                        icon = Icons.Filled.Sync,
                        label = if (isSyncing) "Syncing" else "Sync",
                        iconRotation = if (isSyncing) syncRotation else 0f,
                        onClick = onSyncClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_sync_button")
                    )
                }
            }
        }

        // Folders Section
        item {
            SectionHeader(
                title = "Folders",
                actionLabel = "See all",
                onActionClick = onOpenCloud
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cloudFolders, key = { it.id }) { folder ->
                    val count = cloudFiles.count { it.folderId == folder.id }
                    GlassCard(
                        onClick = { onOpenCloudFolder(folder.id) },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = 14.dp,
                        modifier = Modifier
                            .width(142.dp)
                            .testTag("home_folder_${folder.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$count ${if (count == 1) "file" else "files"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    GlassCard(
                        onClick = { showNewFolderDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = 14.dp,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier
                            .width(142.dp)
                            .testTag("home_add_folder_card")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "+ New folder",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Create in cloud",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Private Vault Card
        item {
            GlassCard(
                onClick = onOpenVault,
                shape = RoundedCornerShape(22.dp),
                contentPadding = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_private_vault_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Private Vault", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "End-to-end encrypted · PIN protected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Private Vault",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Library Card List
        item {
            SectionHeader(title = "Library")
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                contentPadding = 6.dp
            ) {
                LibraryRow(
                    icon = Icons.Filled.PhotoLibrary,
                    title = "Photos & videos",
                    subtitle = "On this phone",
                    onClick = { onOpenLibraryFilter("photos_videos") },
                    testTag = "library_photos_videos"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                LibraryRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Music",
                    subtitle = "Songs, albums, playlists",
                    onClick = { onOpenLibraryFilter("music") },
                    testTag = "library_music"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                LibraryRow(
                    icon = Icons.Filled.Face,
                    title = "People",
                    subtitle = "Grouped by face",
                    onClick = { onOpenLibraryFilter("people") },
                    testTag = "library_people"
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                LibraryRow(
                    icon = Icons.Filled.Star,
                    title = "Starred",
                    subtitle = "Cloud and device ($starredCount)",
                    onClick = { onOpenLibraryFilter("starred") },
                    testTag = "library_starred"
                )
            }
        }

        // On this device quick filter chips
        item {
            SectionHeader(title = "On this device")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    AssistChip(
                        onClick = { onOpenLibraryFilter("images") },
                        label = { Text("${storageOverview.imagesCount} Images") },
                        leadingIcon = {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.testTag("device_chip_images")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenLibraryFilter("videos") },
                        label = { Text("${storageOverview.videosCount} Videos") },
                        leadingIcon = {
                            Icon(Icons.Filled.VideoFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.testTag("device_chip_videos")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenLibraryFilter("audio") },
                        label = { Text("${storageOverview.audioCount} Audio") },
                        leadingIcon = {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.testTag("device_chip_audio")
                    )
                }
            }
        }

        // Phone storage progress card
        item {
            val pctInt = (storageOverview.usedPercent * 100).toInt()
            GlassCard(
                onClick = onOpenStorageAnalyzer,
                shape = RoundedCornerShape(22.dp),
                contentPadding = 16.dp,
                modifier = Modifier.testTag("home_phone_storage_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Phone storage", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "$pctInt%",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { storageOverview.usedPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${formatFileSize(storageOverview.usedBytes)} of ${formatFileSize(storageOverview.totalBytes)} used",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Recent in cloud
        item {
            SectionHeader(
                title = "Recent in cloud",
                actionLabel = "Open Cloud",
                onActionClick = onOpenCloud
            )
        }

        items(cloudFiles.take(5), key = { it.id }) { file ->
            GlassCard(
                onClick = { onInspectCloudFile(file) },
                shape = RoundedCornerShape(18.dp),
                contentPadding = 12.dp,
                modifier = Modifier.testTag("recent_cloud_file_${file.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FileTypeBadge(fileName = file.name)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayFileName(file.name, showFileExtensions, isDirectory = false),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatFileSize(file.sizeBytes)} · ${formatRelativeTime(file.updatedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StarToggleButton(
                        isStarred = file.isStarred,
                        onToggle = { onToggleCloudStar(file) },
                        testTag = "recent_star_${file.id}"
                    )
                }
            }
        }
    }

    if (showNewFolderDialog) {
        TextInputDialog(
            title = "New Cloud Folder",
            label = "Folder name",
            onDismiss = { showNewFolderDialog = false },
            onConfirm = onCreateCloudFolder
        )
    }
}

@Composable
private fun HeroActionPill(
    icon: ImageVector,
    label: String,
    iconRotation: Float = 0f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.22f),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(iconRotation)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LibraryRow(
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
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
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

fun formatRelativeTime(timestamp: Long): String {
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val mins = diff / 60_000L
    if (mins < 2) return "Just now"
    if (mins < 60) return "$mins mins ago"
    val hours = mins / 60
    if (hours < 24) return "$hours ${if (hours == 1L) "hour" else "hours"} ago"
    val days = hours / 24
    return "$days ${if (days == 1L) "day" else "days"} ago"
}
