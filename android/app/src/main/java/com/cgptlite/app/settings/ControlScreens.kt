package com.cgptlite.app.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import com.cgptlite.app.workspace.WorkspaceViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AiHubScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferences = remember { ProviderPreferenceStore(context) }
    var preferred by remember { mutableStateOf(preferences.preferredProvider()) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val providers = listOf("OpenAI", "Gemini", "Claude", "Grok")

    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI Hub", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Provider preferences and connection readiness.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            modifier = Modifier.testTag("provider_${provider.lowercase()}")
                        )
                        Text(provider, modifier = Modifier.weight(1f))
                        Text("Not connected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                saveError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Connection status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("No provider adapter or secure credential flow is active. This preference is stored locally only; it does not connect to a provider, send prompts, or incur API charges.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        modifier = modifier.fillMaxSize().padding(18.dp),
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
                exportMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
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
                Text("Export creates a JSON backup of tasks, research plans and notes. Restore/import is not implemented yet. Do not uninstall or clear app storage until you have verified your exported backup.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
