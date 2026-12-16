package com.cgptlite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CgptLiteApp() }
    }
}

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    AI_HUB("AI Hub", Icons.Default.Bolt),
    R_AND_D("R&D", Icons.Default.Science),
    KNOWLEDGE("Knowledge", Icons.Default.Storage),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
private fun CgptLiteApp() {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME.name) }
    CgptLiteTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(bottomBar = {
                NavigationBar {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(selected = selectedTab == tab.name, onClick = { selectedTab = tab.name }, icon = { Icon(tab.icon, contentDescription = tab.label) }, label = { Text(tab.label) })
                    }
                }
            }) { padding ->
                when (AppTab.valueOf(selectedTab)) {
                    AppTab.HOME -> HomeScreen(Modifier.padding(padding))
                    AppTab.AI_HUB -> AiHubScreen(Modifier.padding(padding))
                    AppTab.R_AND_D -> ResearchScreen(Modifier.padding(padding))
                    AppTab.KNOWLEDGE -> KnowledgeScreen(Modifier.padding(padding))
                    AppTab.SETTINGS -> SettingsScreen(Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) { content() }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(18.dp))
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("C~GPT-LITE", "Unified AI and research workspace")
    InfoCard("System status", "Android foundation initialized. Connect a backend to enable live services.")
    Spacer(Modifier.height(12.dp))
    InfoCard("AI Hub", "A single place for approved AI providers. Provider connections are not active yet.")
    Spacer(Modifier.height(12.dp))
    InfoCard("R&D Laboratory", "Research missions, specialist bots and the learning chain will be connected in the next phase.")
}

@Composable
private fun AiHubScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("AI Hub", "Provider registry — connection status")
    val providers = listOf("OpenAI / ChatGPT", "Google / Gemini", "Anthropic / Claude", "xAI / Grok")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(providers) { provider -> InfoCard(provider, "Not connected · Add credentials through the secure connection flow (coming next).") }
    }
}

@Composable
private fun ResearchScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("R&D Laboratory", "Research orchestration")
    InfoCard("Mission queue", "No missions yet. Mission creation and scheduling are not connected in this build.")
    Spacer(Modifier.height(12.dp))
    InfoCard("Learning chain", "RAG → Long-term Memory → Knowledge Graph → Fine-tuning → Evaluation Loop → Agentic Workflow")
    Spacer(Modifier.height(12.dp))
    InfoCard("Cross-agent learning", "Shared knowledge will retain source, verification state and revision history.")
}

@Composable
private fun KnowledgeScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("Knowledge", "Sources, memory and verified findings")
    InfoCard("Knowledge base", "No sources have been indexed yet.")
    Spacer(Modifier.height(12.dp))
    InfoCard("Evidence policy", "Research claims will keep source references and verification status; unverified outputs will not become shared facts automatically.")
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    var apiUrl by rememberSaveable { mutableStateOf("https://") }
    ScreenColumn(modifier) {
        PageTitle("Settings", "Application and backend connection")
        OutlinedTextField(value = apiUrl, onValueChange = { apiUrl = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Backend HTTPS URL") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        Text("Connection settings are currently session-only. Secure token storage and a live connection test will be implemented before provider credentials are supported.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { /* Intentionally disabled until secure connection flow exists. */ }, enabled = false) { Text("Test connection — not available yet") }
    }
}
