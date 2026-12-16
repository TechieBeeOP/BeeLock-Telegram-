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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.VaultEntryEntity
import com.example.ui.components.BeeLockLogoAvatar
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.formatFileSize

@Composable
fun VaultScreen(
    hasPin: Boolean,
    isUnlocked: Boolean,
    canUseBiometric: Boolean,
    entries: List<VaultEntryEntity>,
    autoLockSeconds: Int,
    onBack: () -> Unit,
    onSetupPin: (String) -> Unit,
    onUnlockWithPin: (String) -> Boolean,
    onUnlockWithRecoveryKey: (String) -> Boolean,
    onTriggerBiometric: () -> Unit,
    onLockVault: () -> Unit,
    onImportFileToVault: () -> Unit,
    onOpenVaultEntry: (VaultEntryEntity) -> Unit,
    onDeleteVaultEntry: (VaultEntryEntity) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("vault_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Private Vault", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            if (isUnlocked) {
                IconButton(onClick = onLockVault, modifier = Modifier.testTag("vault_lock_now_button")) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock Vault now")
                }
            }
        }

        if (!hasPin) {
            // First-time PIN setup
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                GlassCard(shape = RoundedCornerShape(24.dp), contentPadding = 22.dp) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BeeLockLogoAvatar(size = 64.dp, showBadge = true)
                        Text("Create Your Vault PIN", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Files moved into Private Vault are encrypted on-device with Android Keystore AES-256-GCM.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) { pinInput = it; errorMsg = null } },
                            label = { Text("Enter 4–8 digit PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("vault_setup_pin_input")
                        )
                        OutlinedTextField(
                            value = confirmPinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) { confirmPinInput = it; errorMsg = null } },
                            label = { Text("Confirm PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("vault_setup_confirm_input")
                        )
                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                when {
                                    pinInput.length < 4 -> errorMsg = "PIN must be at least 4 digits"
                                    pinInput != confirmPinInput -> errorMsg = "PINs do not match"
                                    else -> {
                                        onSetupPin(pinInput)
                                        pinInput = ""
                                        confirmPinInput = ""
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("vault_create_pin_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Enable Private Vault")
                        }
                    }
                }
            }
        } else if (!isUnlocked) {
            // Locked Vault Gate
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                GlassCard(shape = RoundedCornerShape(24.dp), contentPadding = 22.dp) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BeeLockLogoAvatar(size = 64.dp, showBadge = true)
                        Text("Vault Locked", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Enter your PIN or authenticate with biometrics to decrypt your private files.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) { pinInput = it; errorMsg = null } },
                            label = { Text("Vault PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("vault_unlock_pin_input")
                        )
                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                if (!onUnlockWithPin(pinInput)) {
                                    errorMsg = "Incorrect Vault PIN"
                                } else {
                                    pinInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("vault_unlock_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Unlock Vault")
                        }
                        if (canUseBiometric) {
                            OutlinedButton(
                                onClick = onTriggerBiometric,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vault_biometric_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Use Biometrics")
                            }
                        }
                        TextButton(onClick = { showRecoveryDialog = true }) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Recovery Key")
                        }
                    }
                }
            }
        } else {
            // Unlocked Encrypted Files List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("AES-256-GCM Encrypted", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${entries.size} item(s) · Auto-lock ${if (autoLockSeconds == 0) "immediate" else "${autoLockSeconds}s"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalButton(
                                onClick = onImportFileToVault,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("vault_add_file_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Encrypt")
                            }
                        }
                    }
                }

                if (entries.isEmpty()) {
                    item {
                        GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 24.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
                                Text("Your Private Vault is empty", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Tap 'Encrypt' above or choose 'Move to Private Vault' from any file's menu in Internal Storage.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        GlassCard(
                            onClick = { onOpenVaultEntry(entry) },
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = 12.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FileTypeBadge(fileName = entry.originalName)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.originalName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatFileSize(entry.sizeBytes)} · Encrypted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteVaultEntry(entry) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete encrypted item", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        var keyInput by remember { mutableStateOf("") }
        var keyErr by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            title = { Text("Recover Vault Access") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your 16-character recovery key (e.g., XXXX-XXXX-XXXX-XXXX).", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it; keyErr = null },
                        label = { Text("Recovery Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (keyErr != null) {
                        Text(keyErr!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (onUnlockWithRecoveryKey(keyInput)) {
                        showRecoveryDialog = false
                    } else {
                        keyErr = "Recovery key did not match"
                    }
                }) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecoveryDialog = false }) { Text("Cancel") }
            }
        )
    }
}
