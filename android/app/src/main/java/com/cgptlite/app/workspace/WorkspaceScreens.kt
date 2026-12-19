package com.cgptlite.app.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ResearchScreen(viewModel: WorkspaceViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()
    var missionTitle by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.notice) {
        if (state.notice?.startsWith("Mission saved locally") == true) missionTitle = ""
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("R&D Laboratory", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Plan and preserve research missions on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("NEW MISSION", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = missionTitle,
                        onValueChange = { if (it.length <= 200) missionTitle = it },
                        modifier = Modifier.fillMaxWidth().testTag("mission_input"),
                        label = { Text("Research question or mission") },
                        supportingText = { Text("${missionTitle.length}/200") }
                    )
                    Button(
                        onClick = { viewModel.addMission(missionTitle) },
                        enabled = missionTitle.isNotBlank() && !state.isSaving,
                        modifier = Modifier.fillMaxWidth().testTag("mission_save")
                    ) { Text("Save mission plan") }
                    Text("Saved as PLANNED. No BOT or research execution is running.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (state.isLoading) item { Text("Loading missions and notes…") }
        state.error?.let { error ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(error, color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = viewModel::refresh) { Text("Try again") }
                    }
                }
            }
        }
        state.notice?.let { notice -> item { Text(notice, color = MaterialTheme.colorScheme.primary) } }
        item { Text("MISSION QUEUE · LOCAL PLANS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (!state.isLoading && state.error == null && state.missions.isEmpty()) item { Text("No mission plans yet. Create one above.") }
        items(state.missions, key = { "mission-${it.id}" }) { mission ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(14.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(mission.title, style = MaterialTheme.typography.bodyLarge)
                        Text("PLANNED · Local only", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { viewModel.deleteMission(mission.id) }) { Text("Delete") }
                }
            }
        }
    }
}

@Composable
fun KnowledgeScreen(viewModel: WorkspaceViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.notice) {
        if (state.notice == "Note saved on this device.") {
            title = ""
            body = ""
        }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Knowledge", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Create and keep private notes locally. No cloud indexing is active.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SAVE A NOTE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 200) title = it },
                        modifier = Modifier.fillMaxWidth().testTag("knowledge_title"),
                        label = { Text("Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { if (it.length <= 20_000) body = it },
                        modifier = Modifier.fillMaxWidth().testTag("knowledge_body"),
                        label = { Text("Note content") },
                        minLines = 3,
                        maxLines = 8,
                        supportingText = { Text("${body.length}/20,000") }
                    )
                    Button(
                        onClick = { viewModel.addNote(title, body) },
                        enabled = title.isNotBlank() && body.isNotBlank() && !state.isSaving,
                        modifier = Modifier.fillMaxWidth().testTag("knowledge_save")
                    ) { Text("Save note on device") }
                }
            }
        }
        if (state.isLoading) item { Text("Loading saved notes…") }
        state.error?.let { error ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(error, color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = viewModel::refresh) { Text("Try again") }
                    }
                }
            }
        }
        state.notice?.let { notice -> item { Text(notice, color = MaterialTheme.colorScheme.primary) } }
        item { Text("SAVED NOTES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (!state.isLoading && state.error == null && state.notes.isEmpty()) item { Text("No notes saved yet.") }
        items(state.notes, key = { "note-${it.id}" }) { note ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(note.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { viewModel.deleteNote(note.id) }) { Text("Delete") }
                    }
                    Text(note.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
