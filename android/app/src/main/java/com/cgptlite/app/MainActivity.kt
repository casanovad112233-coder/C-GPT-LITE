package com.cgptlite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
            Scaffold(
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab.name,
                                onClick = { selectedTab = tab.name },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            ) { padding ->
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
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("C~GPT-LITE", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Your AI research and execution workspace",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill("FOUNDATION")
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("CORE WORKFLOW", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Reason → Execute → Audit", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WorkflowStep("01", "Reason", "Plan & analyze")
                        Text("→", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        WorkflowStep("02", "Execute", "Within permission")
                        Text("→", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        WorkflowStep("03", "Audit", "Verify & log")
                    }
                    Surface(
                        color = Color(0xFF26321A),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "Ready for the next authorized mission",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            color = Color(0xFFD6FF4A),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        item {
            DashboardSectionCard(title = "AI PROVIDERS", trailing = "4 planned") {
                ProviderLine("OpenAI", "Not connected")
                ProviderLine("Gemini", "Not connected")
                ProviderLine("Claude", "Not connected")
                ProviderLine("Grok", "Not connected")
                Text(
                    "Provider adapters and secure credential flow are not implemented yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            DashboardSectionCard(title = "RESEARCH LAB", trailing = "Planned") {
                Text("Multi-agent research workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Specialist agents will research, critique findings and share verified knowledge. No agents are executing in this scaffold.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            DashboardSectionCard(title = "LEARNING CHAIN", trailing = "6 linked stages") {
                Text(
                    "RAG  →  Long-term Memory  →  Knowledge Graph  →  Fine-tuning  →  Evaluation Loop  →  Agentic Workflow",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
                Text(
                    "Retrieval and memory do not update model weights; fine-tuning requires curated data and evaluation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            DashboardSectionCard(title = "MISSION QUEUE", trailing = "Not connected") {
                Text("Mission execution is not active.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "The backend prototype can store queued missions, but the Android client is not connected and no agent executor is implemented.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            DashboardSectionCard(title = "PRIVACY & CONTROL", trailing = "Local-first") {
                Text("Cloud actions require explicit consent.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Least privilege, allowlisted tools, approval gates and an auditable execution history remain core requirements.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatusPill(label: String) {
    Surface(color = Color(0xFF26321A), shape = CircleShape) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            color = Color(0xFFD6FF4A),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun WorkflowStep(number: String, title: String, detail: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(82.dp)) {
        Surface(color = Color(0xFF26321A), shape = CircleShape, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(number, color = Color(0xFFD6FF4A), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(
            detail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DashboardSectionCard(
    title: String,
    trailing: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(trailing, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            content()
        }
    }
}

@Composable
private fun ProviderLine(name: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AiHubScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("AI Hub", "Provider registry — connection status")
    val providers = listOf("OpenAI / ChatGPT", "Google / Gemini", "Anthropic / Claude", "xAI / Grok")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(providers) { provider ->
            InfoCard(provider, "Not connected · Secure provider adapters are not implemented yet.")
        }
    }
}

@Composable
private fun ResearchScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("R&D Laboratory", "Research orchestration")
    InfoCard("Mission queue", "The backend can store queued missions; Android mission submission and execution are not connected.")
    Spacer(Modifier.height(12.dp))
    InfoCard("Learning chain", "RAG → Long-term Memory → Knowledge Graph → Fine-tuning → Evaluation Loop → Agentic Workflow")
    Spacer(Modifier.height(12.dp))
    InfoCard("Cross-agent learning", "Shared knowledge will retain source, verification state, confidence and revision history.")
}

@Composable
private fun KnowledgeScreen(modifier: Modifier = Modifier) = ScreenColumn(modifier) {
    PageTitle("Knowledge", "Sources, memory and verified findings")
    InfoCard("Knowledge base", "No sources have been indexed by this app yet.")
    Spacer(Modifier.height(12.dp))
    InfoCard("Evidence policy", "Research claims will keep source references and verification status; unverified outputs will not become shared facts automatically.")
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    var apiUrl by rememberSaveable { mutableStateOf("https://") }
    ScreenColumn(modifier) {
        PageTitle("Settings", "Application and backend connection")
        OutlinedTextField(
            value = apiUrl,
            onValueChange = { apiUrl = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Backend HTTPS URL") },
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Connection settings are currently session-only. Secure token storage and a live connection test will be implemented before provider credentials are supported.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { /* Intentionally disabled until secure connection flow exists. */ }, enabled = false) {
            Text("Test connection — not available yet")
        }
    }
}
