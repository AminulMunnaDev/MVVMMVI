package com.example.mvvm_mvi.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mvvm_mvi.data.model.Task
import com.example.mvvm_mvi.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<TaskEffect>()
    val effect = _effect.asSharedFlow()



    fun onIntent(intent: TaskIntent) {

        when (intent) {

            TaskIntent.LoadTasks -> {
                loadTasks()
            }

            is TaskIntent.AddTask -> {
                addTask(intent.title, intent.description)
            }

            is TaskIntent.UpdateTask -> {
                updateTask(intent.task)
            }

            is TaskIntent.DeleteTask -> {
                deleteTask(intent.taskId)
            }

            is TaskIntent.ToggleTask -> {
                updateTask(
                    intent.task.copy(
                        isCompleted = !intent.task.isCompleted
                    )
                )
            }
        }
    }

    private fun loadTasks() {
        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            repository.getTasks()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
                .collect { tasks ->

                    _uiState.value = TaskUiState(
                        isLoading = false,
                        tasks = tasks,
                        isEmpty = tasks.isEmpty()
                    )
                }
        }
    }


    private fun addTask(title: String, description: String) {
        viewModelScope.launch {
            try {
                repository.addTask(
                    Task(
                        title = title,
                        description = description,
                        isCompleted = false,
                        userId = ""
                    )
                )

                _effect.emit(
                    TaskEffect.ShowMessage("Task added successfully")
                )

            } catch (e: Exception) {
                _effect.emit(
                    TaskEffect.ShowMessage(
                        e.message ?: "Unable to add task"
                    )
                )
            }
        }
    }

    private fun updateTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.updateTask(task)

                _effect.emit(
                    TaskEffect.ShowMessage("Task updated")
                )

            } catch (e: Exception) {
                _effect.emit(
                    TaskEffect.ShowMessage(
                        e.message ?: "Update failed"
                    )
                )
            }
        }
    }

    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            try {
                repository.deleteTask(taskId)

                _effect.emit(
                    TaskEffect.ShowMessage("Task deleted")
                )

            } catch (e: Exception) {
                _effect.emit(
                    TaskEffect.ShowMessage(
                        e.message ?: "Delete failed"
                    )
                )
            }
        }
    }
}
class TaskViewModelFactory(
    private val repository: TaskRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}