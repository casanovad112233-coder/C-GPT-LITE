package com.cgptlite.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cgptlite.app.ai.AiConversationPanel
import com.cgptlite.app.ai.AiConversationViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel, conversationViewModel: AiConversationViewModel, modifier: Modifier = Modifier) {
    var draft by rememberSaveable { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<HomeTask?>(null) }
    val state by viewModel.state.collectAsState()
    LaunchedEffect(state.notice) {
        if (state.notice == "Task saved on this device.") draft = ""
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("C~GPT-LITE", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Your daily workspace", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { AiConversationPanel(conversationViewModel) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("QUICK CAPTURE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("What do you need to get done?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 200) draft = it },
                        modifier = Modifier.fillMaxWidth().testTag("home_task_input"),
                        label = { Text("Add a task or idea") },
                        supportingText = { Text("${draft.length}/200 · Saved privately on this device") },
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4
                    )
                    Button(
                        onClick = {
                            viewModel.addTask(draft)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("home_task_save"),
                        enabled = draft.isNotBlank() && !state.isSaving
                    ) {
                        Text(if (state.isSaving) "Saving…" else "Save to my workspace")
                    }
                    Text(
                        "Tasks remain stored locally. AI conversation uses the private backend configured in AI Hub.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("MY TASKS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${state.tasks.count { !it.isCompleted }} open · ${state.tasks.count { it.isCompleted }} completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = viewModel::refresh) { Text("Refresh") }
            }
        }
        if (state.isLoading) item { Text("Loading your saved tasks…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        state.error?.let { message ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(message, modifier = Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                    TextButton(onClick = viewModel::refresh) { Text("Try again") }
                }
            }
        }
        state.notice?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) } }
        if (!state.isLoading && state.error == null && state.tasks.isEmpty()) {
            item {
                Text("No tasks yet. Add your first task above.", modifier = Modifier.testTag("home_empty_state"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(state.tasks, key = { it.id }) { task ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        modifier = Modifier.semantics { contentDescription = if (task.isCompleted) "Task completed: ${task.title}" else "Mark ${task.title} complete" },
                        checked = task.isCompleted,
                        onCheckedChange = { viewModel.setCompleted(task, it) }
                    )
                    Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                        Text(task.title, style = MaterialTheme.typography.bodyLarge)
                        Text(if (task.isCompleted) "Completed" else "Open", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { pendingDelete = task }) { Text("Delete") }
                }
            }
        }
    }
    pendingDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this task?") },
            text = { Text("\"${task.title}\" will be permanently removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(task)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Keep task") } }
        )
    }
}
