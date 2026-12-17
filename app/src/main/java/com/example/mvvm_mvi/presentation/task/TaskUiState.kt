package com.example.mvvm_mvi.presentation.task

import com.example.mvvm_mvi.data.model.Task

data class TaskUiState(
    val isLoading: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)
