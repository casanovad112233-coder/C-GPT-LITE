package com.cgptlite.app.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AiConversationPanel(viewModel: AiConversationViewModel) {
    val state by viewModel.state.collectAsState()
    var draft by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.messages.size, state.isSending) {
        if (!state.isSending && state.messages.lastOrNull()?.role == "assistant") draft = ""
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row {
                Column(Modifier.weight(1f)) {
                    Text("AI CONVERSATION", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("Reason with your connected model", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                }
                if (state.messages.isNotEmpty()) OutlinedButton(onClick = viewModel::clearSession, enabled = !state.isSending) { Text("Clear") }
            }
            if (state.messages.isEmpty()) {
                Text("Connect your HTTPS backend in AI Hub. Provider API keys stay on the server; prompts go only to your configured backend.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            } else {
                Column(Modifier.fillMaxWidth().heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.messages.takeLast(12).forEach { message ->
                        Card(colors = CardDefaults.cardColors(containerColor =
                            if (message.role == "user") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                Text(if (message.role == "user") "YOU" else "C~GPT-LITE",
                                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(message.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            OutlinedTextField(value = draft, onValueChange = { if (it.length <= 16_000) draft = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Ask C~GPT-LITE") },
                placeholder = { Text("Explain, plan, analyze, or help me build…") },
                minLines = 2, maxLines = 5, enabled = !state.isSending)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.send(draft) }, enabled = draft.isNotBlank() && !state.isSending) {
                    Text(if (state.isSending) "Thinking…" else "Send")
                }
                if (state.isSending) Text("Waiting for the configured provider…", modifier = Modifier.padding(top = 10.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (state.contextNoteTitles.isNotEmpty()) Text("Grounded with local notes: " + state.contextNoteTitles.joinToString(", "), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            state.contextWarning?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            state.model?.let { Text("Model: $it · tokens in/out: ${state.inputTokens}/${state.outputTokens}",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall) }
        }
    }
}
