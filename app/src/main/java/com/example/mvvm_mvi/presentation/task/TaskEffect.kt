package com.example.mvvm_mvi.presentation.task

sealed interface TaskEffect {

    data class ShowMessage(
        val message: String
    ) : TaskEffect

    data object TaskAdded : TaskEffect
}