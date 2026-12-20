package com.cgptlite.app.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AiConnectionSettings() {
    val context = LocalContext.current
    val store = remember(context) { BackendConnectionStore(context) }
    var url by rememberSaveable { mutableStateOf(store.savedBaseUrl()) }
    var token by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(store.hasToken()) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Secure backend connection", style = MaterialTheme.typography.titleMedium)
            Text("The provider key stays on the backend. This app encrypts its backend bearer token with Android Keystore.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Backend HTTPS URL") }, placeholder = { Text("https://your-private-api.example") }, singleLine = true)
            OutlinedTextField(value = token, onValueChange = { token = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(if (saved) "Replace bearer token (optional)" else "Backend bearer token") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true)
            Button(onClick = {
                try {
                    store.save(url, token); token = ""; saved = true; error = null
                    message = "Saved securely. Live backend connectivity has not yet been checked."
                } catch (failure: Exception) {
                    error = failure.message ?: "Could not save the backend connection."; message = null
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Save backend connection") }
            if (saved) OutlinedButton(onClick = {
                try {
                    store.clear(); url = ""; token = ""; saved = false; error = null
                    message = "Saved backend credentials cleared from this device."
                } catch (failure: Exception) { error = failure.message ?: "Could not clear the connection." }
            }, modifier = Modifier.fillMaxWidth()) { Text("Forget backend connection") }
            message?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Text("Server setup: CGPT_LITE_API_TOKEN, ANTHROPIC_API_KEY and ANTHROPIC_MODEL (or all three tier model variables). HTTPS required. Private prototype only.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
    }
}
