package com.cgptlite.app.workspace

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cgptlite.app.data.LocalWorkspaceRepository
import com.cgptlite.app.data.WorkspaceBackupPreview
import com.cgptlite.app.data.WorkspaceRestoreResult
import com.cgptlite.app.data.WorkspaceRepository
import com.cgptlite.app.data.local.LocalWorkspaceDatabase
import com.cgptlite.app.home.KnowledgeNote
import com.cgptlite.app.home.ResearchMission
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WorkspaceUiState(
    val missions: List<ResearchMission> = emptyList(),
    val notes: List<KnowledgeNote> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val notice: String? = null
)

class WorkspaceViewModel(
    private val repository: WorkspaceRepository
) : ViewModel() {
    private val _state = MutableStateFlow(WorkspaceUiState())
    val state: StateFlow<WorkspaceUiState> = _state.asStateFlow()

    init { refresh() }

    suspend fun exportSnapshot(): String = repository.exportSnapshot()

    fun previewSnapshot(snapshot: String): WorkspaceBackupPreview =
        repository.previewSnapshot(snapshot)

    suspend fun restoreSnapshot(
        snapshot: String,
        replaceExisting: Boolean
    ): WorkspaceRestoreResult {
        val result = repository.restoreSnapshot(snapshot, replaceExisting)
        val missions = repository.missions()
        val notes = repository.notes()
        _state.value = _state.value.copy(
            missions = missions,
            notes = notes,
            isLoading = false,
            error = null,
            notice = if (replaceExisting) {
                "Workspace restored. A private safety backup was saved."
            } else {
                "Backup merged. Existing ID conflicts were skipped."
            }
        )
        return result
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            runCatching {
                repository.missions() to repository.notes()
            }.onSuccess { (missions, notes) ->
                _state.value = _state.value.copy(
                    missions = missions, notes = notes, isLoading = false
                )
            }.onFailure { error ->
                if (error is CancellationException) throw error
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message ?: "Could not load local workspace data."
                )
            }
        }
    }

    fun addMission(title: String) {
        if (title.trim().isEmpty() || title.trim().length > 200) {
            _state.value = _state.value.copy(error = "Mission title must contain 1–200 characters.", notice = null)
            return
        }
        save {
            repository.addMission(title)
            _state.value = _state.value.copy(
                missions = repository.missions(),
                notice = "Mission saved locally. It has not been executed."
            )
        }
    }

    fun deleteMission(id: Long) = save {
        repository.deleteMission(id)
        _state.value = _state.value.copy(missions = repository.missions(), notice = "Mission removed.")
    }

    fun addNote(title: String, body: String) {
        if (title.trim().isEmpty() || title.trim().length > 200 || body.trim().isEmpty() || body.trim().length > 20_000) {
            _state.value = _state.value.copy(
                error = "Add a title (1–200 characters) and note content (1–20,000 characters).",
                notice = null
            )
            return
        }
        save {
            repository.addNote(title, body)
            _state.value = _state.value.copy(
                notes = repository.notes(),
                notice = "Note saved on this device."
            )
        }
    }

    fun deleteNote(id: Long) = save {
        repository.deleteNote(id)
        _state.value = _state.value.copy(notes = repository.notes(), notice = "Note deleted.")
    }

    private fun save(operation: suspend () -> Unit) {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true, error = null, notice = null)
            try {
                operation()
                _state.value = _state.value.copy(isSaving = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = error.message ?: "The operation failed. Your existing data was kept."
                )
            }
        }
    }
}

class WorkspaceViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkspaceViewModel::class.java)) {
            return WorkspaceViewModel(
                LocalWorkspaceRepository(
                    LocalWorkspaceDatabase(appContext),
                    appContext.filesDir.resolve("workspace-backups")
                )
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
