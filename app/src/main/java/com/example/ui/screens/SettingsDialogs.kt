package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.ShareLinkEntity
import com.example.ui.components.BeeLockLogoAvatar
import com.example.ui.components.GlassCard
import java.io.File

@Composable
fun VaultSecuritySettingsDialog(
    hasPin: Boolean,
    recoveryKey: String,
    autoLockSeconds: Int,
    onDismiss: () -> Unit,
    onSetPin: (String) -> Unit,
    onSetAutoLockSeconds: (Int) -> Unit,
    onRegenerateRecoveryKey: () -> Unit,
    onCopyRecoveryKey: (String) -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Private Vault Security") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Auto-lock timeout", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Now", 30 to "30s", 60 to "1m", 300 to "5m").forEach { (sec, label) ->
                        FilterChip(
                            selected = autoLockSeconds == sec,
                            onClick = { onSetAutoLockSeconds(sec) },
                            label = { Text(label) }
                        )
                    }
                }

                HorizontalDivider()
                Text(if (hasPin) "Change Vault PIN" else "Set Vault PIN", style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) { newPin = it; pinFeedback = null } },
                        label = { Text("4–8 digits") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        if (newPin.length >= 4) {
                            onSetPin(newPin)
                            newPin = ""
                            pinFeedback = "PIN updated"
                        } else {
                            pinFeedback = "Min 4 digits"
                        }
                    }) {
                        Text("Save")
                    }
                }
                if (pinFeedback != null) {
                    Text(pinFeedback!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }

                HorizontalDivider()
                Text("Recovery Key", style = MaterialTheme.typography.titleSmall)
                GlassCard(shape = RoundedCornerShape(14.dp), contentPadding = 10.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = recoveryKey.ifBlank { "Generating..." },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onCopyRecoveryKey(recoveryKey) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy recovery key", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                OutlinedButton(onClick = onRegenerateRecoveryKey, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Regenerate Recovery Key")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun ShareLinksManagerDialog(
    links: List<ShareLinkEntity>,
    onDismiss: () -> Unit,
    onCopyUrl: (String) -> Unit,
    onToggleLink: (ShareLinkEntity) -> Unit,
    onDeleteLink: (ShareLinkEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Links") },
        text = {
            if (links.isEmpty()) {
                Text(
                    "No share links created yet. Use the three-dot menu on any file to create a link.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(links, key = { it.id }) { link ->
                        GlassCard(shape = RoundedCornerShape(16.dp), contentPadding = 10.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(link.fileName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${link.downloadCount} downloads · ${if (link.isActive) "Active" else "Paused"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(checked = link.isActive, onCheckedChange = { onToggleLink(link) })
                            }
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { onCopyUrl(link.shareUrl) }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy")
                                }
                                TextButton(onClick = { onDeleteLink(link) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Revoke", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun FolderSyncPickerDialog(
    rootPath: String,
    currentSyncPath: String,
    autoSyncEnabled: Boolean,
    onDismiss: () -> Unit,
    onSelectFolder: (String, Boolean) -> Unit
) {
    val folders = remember(rootPath) {
        val root = File(rootPath)
        val subDirs = root.listFiles()?.filter { it.isDirectory && !it.name.startsWith(".") }?.map { it.absolutePath }.orEmpty()
        listOf(rootPath) + subDirs
    }
    var selectedPath by remember { mutableStateOf(currentSyncPath.ifBlank { folders.firstOrNull().orEmpty() }) }
    var autoSync by remember { mutableStateOf(autoSyncEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Folder to Sync") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Automatic background sync", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = autoSync, onCheckedChange = { autoSync = it })
                }
                LazyColumn(modifier = Modifier.height(210.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(folders) { path ->
                        val isSelected = path == selectedPath
                        GlassCard(
                            onClick = { selectedPath = path },
                            shape = RoundedCornerShape(14.dp),
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else null,
                            contentPadding = 10.dp
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(File(path).name.ifBlank { path }, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedPath.isNotBlank()) {
                        onSelectFolder(selectedPath, autoSync)
                    }
                    onDismiss()
                }
            ) {
                Text("Save Sync Rule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AboutBeeLockDialog(
    onDismiss: () -> Unit,
    onOpenTelegramSetup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BeeLockLogoAvatar(size = 44.dp)
                Column {
                    Text("BeeLock", style = MaterialTheme.typography.titleLarge)
                    Text("Version 1.0.0 · Open-Source Build", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "BeeLock is a Material 3 + Liquid Glass Android 15–17 file manager, AES-256-GCM encrypted Private Vault, and TDLib-ready personal Telegram Cloud client.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "• Zero third-party backend servers\n• Direct personal api_id / api_hash ownership\n• Hardware Keystore vault encryption",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onDismiss()
                onOpenTelegramSetup()
            }) {
                Text("Telegram API Setup")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
