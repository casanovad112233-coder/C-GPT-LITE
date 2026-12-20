package com.cgptlite.app.ai

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AiConversationMessage(val id: Long, val role: String, val text: String)
data class AiConversationState(
    val messages: List<AiConversationMessage> = emptyList(),
    val isSending: Boolean = false,
    val error: String? = null,
    val model: String? = null,
    val inputTokens: Int = 0,
    val outputTokens: Int = 0
)

class AiConversationViewModel(private val client: AiChatClient) : ViewModel() {
    private val _state = MutableStateFlow(AiConversationState())
    val state: StateFlow<AiConversationState> = _state.asStateFlow()
    private var nextId = 1L

    fun send(raw: String) {
        val prompt = raw.trim()
        if (prompt.isEmpty() || _state.value.isSending) return
        if (prompt.length > 16_000) {
            _state.value = _state.value.copy(error = "Keep each message under 16,000 characters.")
            return
        }
        val history = _state.value.messages.takeLast(30) + AiConversationMessage(nextId++, "user", prompt)
        _state.value = _state.value.copy(messages = history, isSending = true, error = null)
        viewModelScope.launch {
            try {
                val result = client.complete(history.map { AiChatTurn(it.role, it.text) })
                _state.value = _state.value.copy(
                    messages = history + AiConversationMessage(nextId++, "assistant", result.answer),
                    isSending = false, error = null, model = result.model,
                    inputTokens = result.inputTokens, outputTokens = result.outputTokens
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _state.value = _state.value.copy(isSending = false,
                    error = failure.message ?: "The AI request failed. Your message remains in this session.")
            }
        }
    }

    fun clearSession() {
        if (!_state.value.isSending) _state.value = AiConversationState()
    }
}

class AiConversationViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AiConversationViewModel::class.java)) {
            return AiConversationViewModel(AiChatClient(BackendConnectionStore(appContext))) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
