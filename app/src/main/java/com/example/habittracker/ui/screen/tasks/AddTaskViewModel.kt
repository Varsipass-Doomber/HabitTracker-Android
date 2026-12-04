package com.example.habittracker.ui.screen.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.SphereEntity
import com.example.habittracker.domain.model.TaskEntity
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddTaskViewModel(
    private val taskRepository: TaskRepository,
    sphereRepository: SphereRepository,
    private val taskId: Long? = null
): ViewModel() {
    val spheres: StateFlow<List<SphereEntity>> = sphereRepository.getAllSpheres()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var editTask by mutableStateOf<TaskEntity?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    init {
        if (taskId != null) {
            loadTask(taskId)
        }
    }

    private fun loadTask(id: Long) {
        viewModelScope.launch {
            isLoading = true
            editTask = taskRepository.getTaskById(id)
            isLoading = false
        }
    }

    fun saveTask(
        title: String, sphereId: Long?,
        importance: Int, difficulty: Int,
        repeatType: String, deadline: Long? = null,
        targetQuantity: Int, repeatDays: String?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val currentTask = editTask

            if (currentTask != null) {
                taskRepository.updateTask(currentTask.copy(
                    title = title, sphereId = sphereId, importance = importance,
                    difficulty = difficulty, repeatType = repeatType,
                    deadline = deadline, targetQuantity = targetQuantity, repeatDays = repeatDays
                ))
            } else {
                taskRepository.addTask(TaskEntity(
                    title = title, sphereId = sphereId, importance = importance,
                    difficulty = difficulty, repeatType = repeatType,
                    deadline = deadline, targetQuantity = targetQuantity, repeatDays = repeatDays
                ))
            }
        }
    }

    fun deleteTask() {
        editTask?.let { task ->
            viewModelScope.launch {
                taskRepository.deleteTask(task)
            }
        }
    }

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            sphereRepository: SphereRepository,
            taskId: Long?
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddTaskViewModel(taskRepository, sphereRepository, taskId) as T
            }
        }
    }
}