package com.example.mvvm_mvi.presentation.task

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mvvm_mvi.data.repository.TaskRepositoryImpl
import com.example.mvvm_mvi.databinding.ActivityTaskBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import androidx.appcompat.app.AlertDialog
import com.example.mvvm_mvi.databinding.DialogAddTaskBinding


class TaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskBinding
    private lateinit var viewModel: TaskViewModel
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = TaskRepositoryImpl(
            FirebaseFirestore.getInstance()
        )

        val factory = TaskViewModelFactory(repository)

        viewModel = ViewModelProvider(
            this,
            factory
        )[TaskViewModel::class.java]

        setupRecyclerView()
        setupListeners()
        observeState()
        observeEffects()

        viewModel.onIntent(TaskIntent.LoadTasks)
    }

    private fun setupRecyclerView() {

        adapter = TaskAdapter(
            onToggle = { task ->
                viewModel.onIntent(
                    TaskIntent.ToggleTask(task)
                )
            },
            onDelete = { task ->
                viewModel.onIntent(
                    TaskIntent.DeleteTask(task.id)
                )
            }
        )

        binding.recyclerView.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerView.adapter = adapter
    }

    private fun setupListeners() {

        binding.btnAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun observeState() {

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.uiState.collect { state ->

                    binding.progressBar.visibility =
                        if (state.isLoading) View.VISIBLE
                        else View.GONE

                    binding.tvEmpty.visibility =
                        if (state.isEmpty) View.VISIBLE
                        else View.GONE

                    adapter.submitList(state.tasks)

                    state.error?.let {
                        Toast.makeText(
                            this@TaskActivity,
                            it,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun observeEffects() {

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.effect.collect { effect ->

                    when (effect) {

                        is TaskEffect.ShowMessage -> {
                            Snackbar.make(
                                binding.root,
                                effect.message,
                                Snackbar.LENGTH_SHORT
                            ).show()
                        }

                        TaskEffect.TaskAdded -> Unit
                    }
                }
            }
        }
    }

    private fun showAddTaskDialog() {

        val dialogBinding = DialogAddTaskBinding.inflate(
            layoutInflater
        )

        AlertDialog.Builder(this)
            .setTitle("Add Study Task")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->

                val title = dialogBinding.etTitle.text.toString().trim()
                val description =
                    dialogBinding.etDescription.text.toString().trim()

                if (title.isNotEmpty()) {

                    viewModel.onIntent(
                        TaskIntent.AddTask(title, description)
                    )

                } else {
                    Toast.makeText(
                        this,
                        "Enter task title",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}