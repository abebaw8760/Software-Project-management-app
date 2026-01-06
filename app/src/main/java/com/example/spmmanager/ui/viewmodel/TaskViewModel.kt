package com.example.spmmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spmmanager.data.entity.Task
import com.example.spmmanager.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository,
    private val projectId: Long
) : ViewModel() {
    val tasks: StateFlow<List<Task>> = repository.getTasksByProjectId(projectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todoTasks: StateFlow<List<Task>> = repository.getTasksByProjectIdAndStatus(projectId, "To-do")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val doingTasks: StateFlow<List<Task>> = repository.getTasksByProjectIdAndStatus(projectId, "Doing")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val doneTasks: StateFlow<List<Task>> = repository.getTasksByProjectIdAndStatus(projectId, "Done")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun insertTask(task: Task) {
        viewModelScope.launch {
            repository.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun getTaskById(id: Long) {
        viewModelScope.launch {
            val task = repository.getTaskById(id)
            _uiState.value = _uiState.value.copy(selectedTask = task)
        }
    }
}

data class TaskUiState(
    val selectedTask: Task? = null
)

