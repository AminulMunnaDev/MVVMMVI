package com.example.mvvm_mvi.data.repository
import com.example.mvvm_mvi.data.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await


class TaskRepositoryImpl(
    private val firestore: FirebaseFirestore
) : TaskRepository {

    private val tasksCollection = firestore.collection("tasks")

    override fun getTasks(): Flow<List<Task>> = callbackFlow {

        val listener = tasksCollection
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val tasks = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(Task::class.java)
                        ?.copy(id = document.id)
                } ?: emptyList()

                trySend(tasks)
            }

        awaitClose {
            listener.remove()
        }
    }

    override suspend fun addTask(task: Task) {
        tasksCollection.add(task).await()
    }

    override suspend fun updateTask(task: Task) {
        tasksCollection
            .document(task.id)
            .set(task)
            .await()
    }

    override suspend fun deleteTask(taskId: String) {
        tasksCollection
            .document(taskId)
            .delete()
            .await()
    }
}
