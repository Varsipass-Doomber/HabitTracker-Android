package com.example.habittracker.ui.screen.tasks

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
    sphereRepository: SphereRepository
): ViewModel() {
    val spheres: StateFlow<List<SphereEntity>> = sphereRepository.getAllSpheres()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveTask(
        title: String, sphereId: Long?, importance: Int,
        difficulty: Int, repeatType: String, deadline: Long? = null,
        targetQuantity: Int, repeatDays: String?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val task = TaskEntity(
                title = title,
                sphereId = sphereId,
                importance = importance,
                difficulty = difficulty,
                repeatType = repeatType,
                deadline = deadline,
                targetQuantity = targetQuantity,
                repeatDays = repeatDays
            )
            taskRepository.addTask(task)
        }
    }

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            sphereRepository: SphereRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddTaskViewModel(taskRepository, sphereRepository) as T
            }
        }
    }
}