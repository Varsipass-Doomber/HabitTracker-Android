package com.example.habittracker.ui.screen.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.SphereEntity
import com.example.habittracker.domain.model.TaskEntity
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskFormUiState(
    val isLoading: Boolean = true,
    val taskId: Long? = null,
    val title: String = "",
    val allSpheres: List<SphereEntity> = emptyList(),
    val sphere: SphereEntity? = null,
    val importance: Int = 3,
    val difficulty: Int = 3,
    val repeatType: String = TaskEntity.REPEAT_NONE,
    val repeatDays: Set<Int> = emptySet(),
    val targetQuantity: Int = 1,
    val deadline: Long? = null,
    val isEditing: Boolean = false
)

class AddTaskViewModel(
    private val taskRepository: TaskRepository,
    sphereRepository: SphereRepository,
    private val taskId: Long? = null
) : ViewModel() {

    private val spheresFlow = sphereRepository.getAllSpheres()

    private val taskFlow = flow {
        if (taskId != null) {
            emit(taskRepository.getTaskById(taskId))
        } else {
            emit(null)
        }
    }

    val uiState: StateFlow<TaskFormUiState> = combine(spheresFlow, taskFlow) { spheres, task ->
        if (task == null) {
            TaskFormUiState(isLoading = false, allSpheres = spheres)
        } else {
            val selectedSphere = spheres.find { it.id == task.sphereId }
            val daysSet = task.repeatDays?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()

            TaskFormUiState(
                isLoading = false,
                taskId = task.id,
                title = task.title,
                allSpheres = spheres,
                sphere = selectedSphere,
                importance = task.importance,
                difficulty = task.difficulty,
                repeatType = task.repeatType,
                repeatDays = daysSet,
                targetQuantity = task.targetQuantity,
                deadline = task.deadline,
                isEditing = true
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TaskFormUiState())

    fun saveTask(
        title: String, sphereId: Long?, importance: Int, difficulty: Int,
        repeatType: String, deadline: Long?, targetQuantity: Int, repeatDays: String?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val currentTaskId = taskId
            if (currentTaskId != null) {
                val oldTask = taskRepository.getTaskById(currentTaskId)
                if (oldTask != null) {
                    taskRepository.updateTask(oldTask.copy(
                        title = title, sphereId = sphereId, importance = importance, difficulty = difficulty,
                        repeatType = repeatType, deadline = deadline, targetQuantity = targetQuantity, repeatDays = repeatDays
                    ))
                }
            } else {
                taskRepository.addTask(TaskEntity(
                    title = title, sphereId = sphereId, importance = importance, difficulty = difficulty,
                    repeatType = repeatType, deadline = deadline, targetQuantity = targetQuantity, repeatDays = repeatDays
                ))
            }
        }
    }

    fun deleteTask() {
        taskId?.let { id ->
            viewModelScope.launch {
                taskRepository.softDeleteTask(id)
            }
        }
    }

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            sphereRepository: SphereRepository,
            taskId: Long? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddTaskViewModel(taskRepository, sphereRepository, taskId) as T
            }
        }
    }
}