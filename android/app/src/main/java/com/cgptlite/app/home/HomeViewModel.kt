package com.cgptlite.app.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private suspend fun <T> safely(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: Exception) {
    Result.failure(error)
}

data class HomeUiState(
    val tasks: List<HomeTask> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val notice: String? = null
)

class HomeViewModel(private val store: HomeTaskStore) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            safely { withContext(Dispatchers.IO) { store.listTasks() } }
                .onSuccess { tasks ->
                    _state.value = _state.value.copy(tasks = tasks, isLoading = false)
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message ?: "Could not load your tasks."
                    )
                }
        }
    }

    fun addTask(rawTitle: String) {
        val title = HomeTaskValidation.normalizeTitle(rawTitle)
        if (title == null) {
            _state.value = _state.value.copy(error = "Enter a task of 1–200 characters.", notice = null)
            return
        }
        _state.value = _state.value.copy(isSaving = true, error = null, notice = null)
        viewModelScope.launch {
            safely {
                withContext(Dispatchers.IO) {
                    store.addTask(title)
                    store.listTasks()
                }
            }.onSuccess { tasks ->
                _state.value = _state.value.copy(tasks = tasks, isSaving = false, notice = "Task saved on this device.")
            }.onFailure { error ->
                _state.value = _state.value.copy(isSaving = false, error = error.message ?: "Could not save this task.")
            }
        }
    }

    fun setCompleted(task: HomeTask, completed: Boolean) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    check(store.setCompleted(task.id, completed)) { "This task is no longer available." }
                    store.listTasks()
                }
            }.onSuccess { tasks ->
                _state.value = _state.value.copy(tasks = tasks, error = null, notice = null)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message ?: "Could not update this task.")
            }
        }
    }

    fun deleteTask(task: HomeTask) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    check(store.deleteTask(task.id)) { "This task is no longer available." }
                    store.listTasks()
                }
            }.onSuccess { tasks ->
                _state.value = _state.value.copy(tasks = tasks, error = null, notice = "Task deleted.")
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message ?: "Could not delete this task.")
            }
        }
    }
}

class HomeViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(HomeTaskStore(appContext)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
