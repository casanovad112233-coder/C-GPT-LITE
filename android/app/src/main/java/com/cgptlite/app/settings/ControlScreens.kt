package com.cgptlite.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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
fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Storage & privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Tasks, research plans and notes are stored in the app-private SQLite database on this device. They are not synced to a server.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("Provider preference is stored locally. No provider credentials are stored by this build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text("Do not uninstall or clear app storage if you need the locally saved data. Export/restore is not implemented yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
