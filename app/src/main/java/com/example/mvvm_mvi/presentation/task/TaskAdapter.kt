package com.example.mvvm_mvi.presentation.task

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mvvm_mvi.data.model.Task
import com.example.mvvm_mvi.databinding.ItemTaskBinding

class TaskAdapter(
    private val onToggle: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks = mutableListOf<Task>()

    fun submitList(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(
        val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = tasks[position]

        holder.binding.tvTitle.text = task.title
        holder.binding.tvDescription.text = task.description

        holder.binding.checkCompleted.setOnCheckedChangeListener(null)

        holder.binding.checkCompleted.isChecked = task.isCompleted

        holder.binding.checkCompleted.setOnCheckedChangeListener { _, _ ->
            onToggle(task)
        }

        holder.binding.btnDelete.setOnClickListener {
            onDelete(task)
        }
    }

    override fun getItemCount() = tasks.size
}
