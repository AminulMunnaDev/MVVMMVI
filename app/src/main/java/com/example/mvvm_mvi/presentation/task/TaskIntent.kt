package com.example.mvvm_mvi.presentation.task

import com.example.mvvm_mvi.data.model.Task

sealed interface TaskIntent {

    data object LoadTasks : TaskIntent

    data class AddTask(
        val title: String,
        val description: String
    ) : TaskIntent

    data class UpdateTask(
        val task: Task
    ) : TaskIntent

    data class DeleteTask(
        val taskId: String
    ) : TaskIntent

    data class ToggleTask(
        val task: Task
    ) : TaskIntent
}
