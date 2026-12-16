package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.PersonalTelegramCredentials
import com.example.data.db.ShareLinkEntity
import com.example.data.preferences.UserPreferences
import com.example.ui.components.BeeLockLogoAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroPrimaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatFileSize
import com.example.ui.theme.BeeLockPalette
import com.example.ui.theme.SurfaceStyle
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    credentials: PersonalTelegramCredentials,
    downloadCacheBytes: Long,
    shareLinks: List<ShareLinkEntity>,
    browseRootPath: String,
    isIndexing: Boolean,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPaletteChange: (BeeLockPalette) -> Unit,
    onSurfaceStyleChange: (SurfaceStyle) -> Unit,
    onShowHiddenChange: (Boolean) -> Unit,
    onShowExtensionsChange: (Boolean) -> Unit,
    onUseRecycleBinChange: (Boolean) -> Unit,
    onConfirmDeleteChange: (Boolean) -> Unit,
    onAppLockChange: (Boolean) -> Unit,
    onSetupVaultPin: (String) -> Unit,
    onAutoLockChange: (Int) -> Unit,
    onRegenerateRecoveryKey: () -> Unit,
    onToggleShareLink: (ShareLinkEntity) -> Unit,
    onDeleteShareLink: (ShareLinkEntity) -> Unit,
    onUploadWifiOnlyChange: (Boolean) -> Unit,
    onAssignSyncFolder: (String, Boolean) -> Unit,
    onClearDownloadCache: () -> Unit,
    onRebuildIndex: () -> Unit,
    onRestorePro: () -> Unit,
    onOpenTelegramCredentials: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var disclaimerExpanded by remember { mutableStateOf(false) }
    var showVaultDialog by remember { mutableStateOf(false) }
    var showShareLinksDialog by remember { mutableStateOf(false) }
    var showSyncPickerDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = "Settings", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Expandable Telegram Disclaimer Banner
            item {
                GlassCard(
                    onClick = { disclaimerExpanded = !disclaimerExpanded },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    contentPadding = 16.dp,
                    modifier = Modifier.testTag("settings_telegram_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Telegram account, your responsibility", style = MaterialTheme.typography.titleSmall)
                            Text("4 things to know · 1 min read", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            if (disclaimerExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Expand notice"
                        )
                    }
                    AnimatedVisibility(visible = disclaimerExpanded) {
                        Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("1. You bring your own personal api_id and api_hash from my.telegram.org.", style = MaterialTheme.typography.bodySmall)
                            Text("2. BeeLock runs zero intermediary servers—your session connects directly.", style = MaterialTheme.typography.bodySmall)
                            Text("3. Telegram's Terms of Service and rate limits apply to your personal account.", style = MaterialTheme.typography.bodySmall)
                            Text("4. Private Vault files are encrypted locally with AES-256-GCM before leaving memory.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // BeeLock Pro Card
            item {
                HeroPrimaryCard(shape = RoundedCornerShape(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BeeLockLogoAvatar(size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("BeeLock Pro", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimary)
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                if (prefs.proRestored) "Open-source personal edition unlocked" else "All core vault, sync & tools active in OSS build",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = onRestorePro,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f),
                        modifier = Modifier.testTag("settings_restore_purchases")
                    ) {
                        Text(
                            text = if (prefs.proRestored) "Active · Personal OSS" else "Restore purchases",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Appearance Section
            item {
                SectionHeader(title = "Appearance")
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 16.dp) {
                    Text("Theme mode", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_mode_${mode.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Color palette (5 themes)", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BeeLockPalette.entries) { palette ->
                            val selected = prefs.colorPalette == palette
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onPaletteChange(palette) }
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("palette_${palette.id}")
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(palette.swatchPrimary))
                                    Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(palette.swatchSecondary))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = palette.displayName.substringBefore(" &"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Surface style", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SurfaceStyle.entries.forEach { style ->
                            val selected = prefs.surfaceStyle == style
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSurfaceStyleChange(style) }
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceContainerLow)
                                    .padding(12.dp)
                                    .testTag("surface_style_${style.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(style.label, style = MaterialTheme.typography.titleSmall)
                                    Text(style.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    if (selected) "Active" else "Select",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // File management Section
            item {
                SectionHeader(title = "File management")
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 8.dp) {
                    SettingsSwitchRow(
                        title = "Show hidden files",
                        subtitle = "Files and folders starting with a dot",
                        checked = prefs.showHiddenFiles,
                        onCheckedChange = onShowHiddenChange,
                        testTag = "switch_hidden_files"
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = "Show file extensions",
                        subtitle = "Display .pdf, .jpg and so on",
                        checked = prefs.showFileExtensions,
                        onCheckedChange = onShowExtensionsChange,
                        testTag = "switch_file_extensions"
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = "Use recycle bin",
                        subtitle = "Deleted files are kept for 30 days",
                        checked = prefs.useRecycleBin,
                        onCheckedChange = onUseRecycleBinChange,
                        testTag = "switch_recycle_bin"
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = "Confirm before deleting",
                        subtitle = "Ask before removing files",
                        checked = prefs.confirmBeforeDeleting,
                        onCheckedChange = onConfirmDeleteChange,
                        testTag = "switch_confirm_delete"
                    )
                }
            }

            // Security Section
            item {
                SectionHeader(title = "Security")
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 8.dp) {
                    SettingsSwitchRow(
                        title = "App lock",
                        subtitle = "Ask for fingerprint, face or screen lock to open BeeLock",
                        checked = prefs.appLockEnabled,
                        onCheckedChange = onAppLockChange,
                        icon = Icons.Filled.Fingerprint,
                        testTag = "switch_app_lock"
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.Lock,
                        title = "Private Vault",
                        subtitle = "End-to-end encrypted files, PIN, recovery key and auto-lock",
                        onClick = { showVaultDialog = true },
                        testTag = "settings_private_vault"
                    )
                }
            }

            // Sharing, Transfers, Folder Sync, Storage
            item {
                SectionHeader(title = "Cloud, Transfers & Storage")
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 8.dp) {
                    SettingsNavRow(
                        icon = Icons.Filled.VpnKey,
                        title = "Personal Telegram API",
                        subtitle = "${credentials.displayName} · ${credentials.sessionState.label}",
                        onClick = onOpenTelegramCredentials,
                        testTag = "settings_telegram_api"
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.Share,
                        title = "Share links",
                        subtitle = "Links you created: copy, see downloads, or turn them off (${shareLinks.size})",
                        onClick = { showShareLinksDialog = true },
                        testTag = "settings_share_links"
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = "Upload on Wi-Fi only",
                        subtitle = "Avoid using mobile data for uploads",
                        checked = prefs.uploadWifiOnly,
                        onCheckedChange = onUploadWifiOnlyChange,
                        testTag = "switch_wifi_only"
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.Sync,
                        title = "Assign a folder to sync",
                        subtitle = if (prefs.syncFolderName.isBlank()) "Keep a device folder backed up automatically" else "Syncing '${prefs.syncFolderName}' (${if (prefs.autoSyncEnabled) "Auto" else "Manual"})",
                        onClick = { showSyncPickerDialog = true },
                        testTag = "settings_folder_sync"
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.CleaningServices,
                        title = "Clear download cache",
                        subtitle = "Using ${formatFileSize(downloadCacheBytes)} · Opened cloud files kept on this phone. Your files stay safe in Telegram.",
                        onClick = onClearDownloadCache,
                        testTag = "settings_clear_cache"
                    )
                }
            }

            // Advanced Section
            item {
                SectionHeader(title = "Advanced")
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 8.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isIndexing) {
                                onRebuildIndex()
                                onShowMessage("Rebuilding device file index...")
                            }
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                            .testTag("settings_rebuild_index"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rebuild file index", style = MaterialTheme.typography.titleSmall)
                            Text("Rescan your device to refresh search results", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isIndexing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.Policy,
                        title = "Privacy policy",
                        subtitle = "Zero tracking · Personal Telegram API ownership",
                        onClick = { showPrivacyDialog = true },
                        testTag = "settings_privacy_policy"
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.SupportAgent,
                        title = "Contact support",
                        subtitle = "Open-source issue tracker & diagnostics",
                        onClick = { showSupportDialog = true },
                        testTag = "settings_contact_support"
                    )
                    SettingsDivider()
                    SettingsNavRow(
                        icon = Icons.Filled.Info,
                        title = "About BeeLock",
                        subtitle = "Version 1.0.0 · Personal Encrypted Cloud & Files",
                        onClick = { showAboutDialog = true },
                        testTag = "settings_about"
                    )
                }
            }
        }
    }

    if (showVaultDialog) {
        VaultSecuritySettingsDialog(
            hasPin = prefs.vaultPinHash.isNotBlank(),
            recoveryKey = prefs.vaultRecoveryKey,
            autoLockSeconds = prefs.vaultAutoLockSeconds,
            onDismiss = { showVaultDialog = false },
            onSetPin = onSetupVaultPin,
            onSetAutoLockSeconds = onAutoLockChange,
            onRegenerateRecoveryKey = onRegenerateRecoveryKey,
            onCopyRecoveryKey = { key ->
                clipboard.setText(AnnotatedString(key))
                onShowMessage("Recovery key copied")
            }
        )
    }

    if (showShareLinksDialog) {
        ShareLinksManagerDialog(
            links = shareLinks,
            onDismiss = { showShareLinksDialog = false },
            onCopyUrl = { url ->
                clipboard.setText(AnnotatedString(url))
                onShowMessage("Share link copied")
            },
            onToggleLink = onToggleShareLink,
            onDeleteLink = onDeleteShareLink
        )
    }

    if (showSyncPickerDialog) {
        FolderSyncPickerDialog(
            rootPath = browseRootPath,
            currentSyncPath = prefs.syncFolderPath,
            autoSyncEnabled = prefs.autoSyncEnabled,
            onDismiss = { showSyncPickerDialog = false },
            onSelectFolder = onAssignSyncFolder
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("BeeLock Privacy Policy") },
            text = {
                Text(
                    "BeeLock collects zero analytics, zero telemetry, and runs no third-party backend servers. " +
                        "Your Private Vault encrypts files locally with Android Keystore AES-256-GCM. " +
                        "Your Telegram API credentials (api_id and api_hash) remain encrypted on your device and connect directly to Telegram when TDLib is bound.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") } }
        )
    }

    if (showSupportDialog) {
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text("Contact Support & Feedback") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Share a bug report or feature idea for BeeLock v1.0.0:", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Describe issue or feedback") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onShowMessage("Diagnostics draft saved locally. Thank you!")
                        showSupportDialog = false
                    },
                    enabled = note.isNotBlank()
                ) { Text("Send") }
            },
            dismissButton = { TextButton(onClick = { showSupportDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAboutDialog) {
        AboutBeeLockDialog(
            onDismiss = { showAboutDialog = false },
            onOpenTelegramSetup = onOpenTelegramCredentials
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 12.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}
