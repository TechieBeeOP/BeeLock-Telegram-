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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.cloud.PersonalTelegramCredentials
import com.example.ui.components.BeeLockLogoAvatar
import com.example.ui.components.GlassCard

@Composable
fun TelegramCredentialsScreen(
    credentials: PersonalTelegramCredentials,
    onBack: () -> Unit,
    onSaveCredentials: (apiId: String, apiHash: String, phone: String, displayName: String, verifyImmediately: Boolean) -> Unit,
    onDisconnect: () -> Unit
) {
    var apiId by remember(credentials.apiId) { mutableStateOf(credentials.apiId) }
    var apiHash by remember(credentials.apiHash) { mutableStateOf(credentials.apiHash) }
    var phone by remember(credentials.phoneNumber) { mutableStateOf(credentials.phoneNumber) }
    var displayName by remember(credentials.displayName) { mutableStateOf(credentials.displayName) }
    var verifySession by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopSubScreenHeader(title = "Personal Telegram API", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    contentPadding = 16.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BeeLockLogoAvatar(size = 48.dp, showBadge = true)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(credentials.sessionState.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Zero third-party servers. Credentials are encrypted on-device with Android Keystore AES-256-GCM for TDLib/MTProto.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("my.telegram.org API Keys", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Profile Label") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("tg_display_name_input")
                        )
                        OutlinedTextField(
                            value = apiId,
                            onValueChange = { if (it.all(Char::isDigit)) apiId = it },
                            label = { Text("Telegram api_id") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("tg_api_id_input")
                        )
                        OutlinedTextField(
                            value = apiHash,
                            onValueChange = { apiHash = it },
                            label = { Text("Telegram api_hash") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("tg_api_hash_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone number (optional, e.g. +15551234567)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("tg_phone_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Mark session ready for TDLib sync", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Validates format and prepares local TDLib client parameters",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = verifySession, onCheckedChange = { verifySession = it })
                        }

                        Button(
                            onClick = { onSaveCredentials(apiId, apiHash, phone, displayName, verifySession) },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("tg_save_credentials_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Encrypt & Save Credentials")
                        }

                        if (credentials.sessionState.isConfigured) {
                            OutlinedButton(
                                onClick = onDisconnect,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Clear Saved Credentials")
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(shape = RoundedCornerShape(20.dp), contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("TDLib / MTProto Architecture", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "BeeLock separates the TdLibClientAdapter protocol layer from local Cloud persistence. Drop in native libtdjni.so binaries to bind your saved api_id and api_hash directly to Telegram Saved Messages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
