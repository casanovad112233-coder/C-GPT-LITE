package com.cgptlite.app.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cgptlite.app.AppThemeChoice
import com.cgptlite.app.ai.AiConnectionSettings
import com.cgptlite.app.data.WorkspaceBackupCodec
import com.cgptlite.app.data.WorkspaceBackupPreview
import com.cgptlite.app.workspace.WorkspaceViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@Composable
fun AiHubScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferences = remember { ProviderPreferenceStore(context) }
    var preferred by remember { mutableStateOf(preferences.preferredProvider()) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val providers = listOf("OpenAI", "Gemini", "Claude", "Grok", "DeepSeek", "Z.AI GLM")
    val implementedProviders = setOf("Claude", "DeepSeek", "Z.AI GLM")

    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI Hub", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Connect the first real model adapter and manage the private backend connection.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        AiConnectionSettings()
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("PREFERRED PROVIDER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                providers.forEach { provider ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(
                            selected = preferred == provider,
                            onClick = {
                                try {
                                    preferences.setPreferredProvider(provider)
                                    preferred = provider
                                    saveError = null
                                } catch (error: Exception) {
                                    saveError = error.message ?: "Could not save this preference."
                                }
                            },
                            enabled = provider in implementedProviders,
                            modifier = Modifier.testTag("provider_${provider.lowercase()}")
                        )
                        Text(provider, modifier = Modifier.weight(1f))
                        Text(if (provider in implementedProviders) "Backend adapter" else "Not implemented", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                saveError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Connection status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Claude, DeepSeek and Z.AI GLM have backend adapters. Each provider needs its own API key and model configured on the backend. OpenAI, Gemini and Grok remain unavailable.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier,
    selectedTheme: AppThemeChoice = AppThemeChoice.SYSTEM,
    themeSaveError: String? = null,
    onThemeSelected: (AppThemeChoice) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var restoreMessage by remember { mutableStateOf<String?>(null) }
    var restoreError by remember { mutableStateOf<String?>(null) }
    var pendingRestoreSnapshot by remember { mutableStateOf<String?>(null) }
    var restorePreview by remember { mutableStateOf<WorkspaceBackupPreview?>(null) }
    var showReplaceConfirmation by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) {
            restoreMessage = "Restore cancelled. No data was changed."
        } else {
            scope.launch {
                try {
                    val snapshot = withContext(Dispatchers.IO) {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: error("Could not open the selected backup file.")
                        input.use { stream ->
                            val output = ByteArrayOutputStream()
                            val buffer = ByteArray(8 * 1024)
                            var total = 0
                            while (true) {
                                val count = stream.read(buffer)
                                if (count < 0) break
                                total += count
                                require(total <= WorkspaceBackupCodec.MAX_BACKUP_BYTES) {
                                    "Backup is larger than the 5 MB limit."
                                }
                                output.write(buffer, 0, count)
                            }
                            String(output.toByteArray(), Charsets.UTF_8)
                        }
                    }
                    val preview = withContext(Dispatchers.Default) {
                        viewModel.previewSnapshot(snapshot)
                    }
                    pendingRestoreSnapshot = snapshot
                    restorePreview = preview
                    restoreError = null
                    restoreMessage = null
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    pendingRestoreSnapshot = null
                    restorePreview = null
                    restoreError = error.message ?: "Could not read or validate this backup."
                }
            }
        }
    }

    fun applyRestore(replaceExisting: Boolean) {
        val snapshot = pendingRestoreSnapshot ?: return
        scope.launch {
            isRestoring = true
            restoreError = null
            try {
                val result = viewModel.restoreSnapshot(snapshot, replaceExisting)
                restoreMessage = buildString {
                    append(if (replaceExisting) "Workspace replaced. " else "Workspace merged. ")
                    append("Added ${result.addedTasks} tasks, ${result.addedMissions} missions, ")
                    append("${result.addedNotes} notes.")
                    val skipped = result.skippedTasks + result.skippedMissions + result.skippedNotes
                    if (skipped > 0) append(" Skipped $skipped ID conflicts.")
                    append(" Safety copy: ${result.safetyBackupFileName}")
                }
                pendingRestoreSnapshot = null
                restorePreview = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                restoreError = error.message ?: "Restore failed. Existing data was preserved."
            } finally {
                isRestoring = false
                showReplaceConfirmation = false
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) {
            exportMessage = "Export cancelled. No data was changed."
        } else {
            scope.launch {
                try {
                    val snapshot = viewModel.exportSnapshot()
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: error("Could not open the selected export destination.")
                        output.bufferedWriter(Charsets.UTF_8).use { it.write(snapshot) }
                    }
                    exportMessage = "Backup exported. Store the file somewhere safe."
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    exportMessage = error.message ?: "Could not export local data. Your database was not changed."
                }
            }
        }
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Choose an independent app theme. Your selection is saved on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(
                    AppThemeChoice.SYSTEM to "System",
                    AppThemeChoice.CRIMSON_EMERALD_DARK to "Crimson / Emerald Dark",
                    AppThemeChoice.EMERALD_DARK to "Emerald Dark",
                    AppThemeChoice.OCEAN_DARK to "Ocean Dark",
                    AppThemeChoice.LIGHT_NEUTRAL to "Light Neutral"
                ).forEach { (choice, label) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedTheme == choice,
                            onClick = { onThemeSelected(choice) },
                            modifier = Modifier.testTag("theme_" + choice.name.lowercase())
                        )
                        Text(label, modifier = Modifier.weight(1f))
                    }
                }
                themeSaveError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Storage & privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Tasks, research plans and notes are stored in the app-private SQLite database on this device. They are not synced to a server.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("Provider preference is stored locally. No provider credentials are stored by this build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { exportLauncher.launch("cgpt-lite-local-backup.json") },
                    modifier = Modifier.fillMaxWidth().testTag("export_local_data")
                ) { Text("Export local data (JSON)") }
                OutlinedButton(
                    onClick = { restoreLauncher.launch(arrayOf("*/*")) },
                    enabled = !isRestoring,
                    modifier = Modifier.fillMaxWidth().testTag("restore_local_data")
                ) { Text("Import / restore backup") }
                exportMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
                restoreMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
                restoreError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Network & account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Offline local workflows are available. Account sign-in, cloud sync, backend connection and remote AI requests are not implemented. The app does not claim to be online.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Data safety", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Import validates the version, record types, IDs, and size before changing data. Merge preserves existing IDs and skips collisions. Replace saves a private safety copy first and applies the imported rows in one SQLite transaction. Exported JSON contains the local notes and task text in readable form; store it privately. The app does not upload it.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    val preview = restorePreview
    if (preview != null && pendingRestoreSnapshot != null) {
        AlertDialog(
            onDismissRequest = { if (!isRestoring) { restorePreview = null; pendingRestoreSnapshot = null } },
            title = { Text("Review workspace backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("The file passed format and size validation.")
                    Text("Tasks: ${preview.taskCount}")
                    Text("Research plans: ${preview.missionCount}")
                    Text("Knowledge notes: ${preview.noteCount}")
                    Text("Choose how to apply it. Merge keeps current records and skips imported ID conflicts.")
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = !isRestoring,
                        onClick = { applyRestore(replaceExisting = false) }
                    ) { Text(if (isRestoring) "Restoring…" else "Merge") }
                    TextButton(
                        enabled = !isRestoring,
                        onClick = { showReplaceConfirmation = true }
                    ) { Text("Replace…") }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isRestoring,
                    onClick = { restorePreview = null; pendingRestoreSnapshot = null }
                ) { Text("Cancel") }
            }
        )
    }

    if (showReplaceConfirmation) {
        AlertDialog(
            onDismissRequest = { if (!isRestoring) showReplaceConfirmation = false },
            title = { Text("Replace all local workspace data?") },
            text = {
                Text("This replaces current tasks, research plans, and notes with the selected backup. A private safety copy is saved before the SQLite transaction. Continue only if this is the intended backup.")
            },
            confirmButton = {
                TextButton(
                    enabled = !isRestoring,
                    onClick = { applyRestore(replaceExisting = true) }
                ) { Text(if (isRestoring) "Restoring…" else "Replace local data") }
            },
            dismissButton = {
                TextButton(
                    enabled = !isRestoring,
                    onClick = { showReplaceConfirmation = false }
                ) { Text("Keep current data") }
            }
        )
    }
}
