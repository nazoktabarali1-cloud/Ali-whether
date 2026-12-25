package com.abohava.weather.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.abohava.weather.data.CloudSyncManager
import com.abohava.weather.data.CloudSyncResult
import com.abohava.weather.data.FavoritesStore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudSyncDialog(
    store: FavoritesStore,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onPulledData: (CloudSyncResult) -> Unit
) {
    val syncManager = remember(store) { CloudSyncManager(store) }
    val initialSettings = remember(store) { store.loadSyncSettings() }
    val scope = rememberCoroutineScope()

    var serverUrl: String by remember { mutableStateOf(initialSettings.serverUrl) }
    var userId: String by remember { mutableStateOf(initialSettings.userId) }
    var apiKey: String by remember { mutableStateOf(initialSettings.apiKey) }
    var lastSyncAt: Long by remember { mutableStateOf(initialSettings.lastSyncAt) }
    var isBusy: Boolean by remember { mutableStateOf(false) }
    var statusMessage: String? by remember { mutableStateOf(null) }
    var isError: Boolean by remember { mutableStateOf(false) }

    val formattedLastSync = remember(lastSyncAt, isPersian) {
        if (lastSyncAt <= 0L) {
            if (isPersian) "هنوز همگام‌سازی نشده" else "Not synced yet"
        } else {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(lastSyncAt))
        }
    }

    Dialog(onDismissRequest = { if (!isBusy) onDismiss() }) {
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            accentGlow = MaterialTheme.colorScheme.primary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isPersian) "همگام‌سازی ابری" else "Cloud Sync",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GlassIconButton(
                        onClick = onDismiss,
                        enabled = !isBusy,
                        size = 32.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = if (isPersian) "بستن" else "Close",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Server URL") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                        )
                    )

                    OutlinedTextField(
                        value = userId,
                        onValueChange = { userId = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("User ID") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                        )
                    )

                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isBusy,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("API Key (Optional)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "آخرین همگام‌سازی:" else "Last sync:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = formattedLastSync,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (isBusy) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "در حال ارتباط با سرور..." else "Syncing with server...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                statusMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.error else Color(0xFF81C784)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassButton(
                        onClick = {
                            scope.launch {
                                isBusy = true
                                statusMessage = null
                                isError = false
                                syncManager.push(serverUrl, userId, apiKey)
                                    .onSuccess { res ->
                                        lastSyncAt = store.loadSyncSettings().lastSyncAt
                                        statusMessage = if (isPersian) {
                                            "آپلود موفق (${res.syncedCitiesCount} شهر و تنظیمات)"
                                        } else {
                                            "Push succeeded (${res.syncedCitiesCount} cities & settings)"
                                        }
                                    }
                                    .onFailure { err ->
                                        isError = true
                                        statusMessage = if (isPersian) {
                                            "خطا در آپلود: ${err.message ?: "نامشخص"}"
                                        } else {
                                            "Push failed: ${err.message ?: "Unknown error"}"
                                        }
                                    }
                                isBusy = false
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        accentColor = MaterialTheme.colorScheme.primary,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "آپلود (Push)" else "Push", fontSize = 13.sp)
                    }

                    GlassButton(
                        onClick = {
                            scope.launch {
                                isBusy = true
                                statusMessage = null
                                isError = false
                                syncManager.pull(serverUrl, userId, apiKey)
                                    .onSuccess { res ->
                                        lastSyncAt = store.loadSyncSettings().lastSyncAt
                                        onPulledData(res)
                                        statusMessage = if (isPersian) {
                                            if (res.appliedRemoteData) {
                                                "دریافت و ادغام موفق (${res.syncedCitiesCount} شهر)"
                                            } else {
                                                "داده‌های محلی جدیدتر هستند (${res.syncedCitiesCount} شهر)"
                                            }
                                        } else {
                                            if (res.appliedRemoteData) {
                                                "Pull & merge succeeded (${res.syncedCitiesCount} cities)"
                                            } else {
                                                "Local data is already up to date (${res.syncedCitiesCount} cities)"
                                            }
                                        }
                                    }
                                    .onFailure { err ->
                                        isError = true
                                        statusMessage = if (isPersian) {
                                            "خطا در دریافت: ${err.message ?: "نامشخص"}"
                                        } else {
                                            "Pull failed: ${err.message ?: "Unknown error"}"
                                        }
                                    }
                                isBusy = false
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f),
                        accentColor = Color(0xFF4FC3F7),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "دریافت (Pull)" else "Pull", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
