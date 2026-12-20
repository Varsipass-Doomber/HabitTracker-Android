package com.example.habittracker.ui.screen.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.manager.LevelUpEvent
import com.example.habittracker.domain.manager.TaskCompletionManager
import com.example.habittracker.domain.model.SphereEntity
import com.example.habittracker.domain.model.TaskEntity
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

data class TaskWithSphere(
    val task: TaskEntity,
    val sphere: SphereEntity?
)

data class TasksUiState(
    val overdue: List<TaskWithSphere> = emptyList(),
    val today: List<TaskWithSphere> = emptyList(),
    val tomorrow: List<TaskWithSphere> = emptyList(),
    val soon: List<TaskWithSphere> = emptyList()
)


class TasksViewModel(
    taskRepository: TaskRepository,
    sphereRepository: SphereRepository,
    private val taskCompletionManager: TaskCompletionManager
): ViewModel() {
//    Creating combined flow to map spheres and tasks with each other
    val uiState: StateFlow<TasksUiState> = combine(
        taskRepository.getAllNotDeletedTasks(),
        sphereRepository.getAllSpheres()
    ) { tasks, spheres ->
        val tasksWithSpheres = tasks.map { task ->
            TaskWithSphere(task, spheres.find { it.id == task.sphereId })
        }

//        Time basics
        val zoneId: ZoneId = ZoneId.systemDefault()
        val todayDate: LocalDate = LocalDate.now(zoneId)

//        Time in millis
        val startOfToday: Long = todayDate
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        val startOfTomorrow: Long = todayDate
            .plusDays(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()


        val startOfDayAfter: Long = todayDate
            .plusDays(2)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        val overWeek: Long = todayDate
            .plusDays(7)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        val overdue = mutableListOf<TaskWithSphere>()
        val today = mutableListOf<TaskWithSphere>()
        val tomorrow = mutableListOf<TaskWithSphere>()
        val soon = mutableListOf<TaskWithSphere>()

        val todayDow = getDayOfWeek(startOfToday)

        tasksWithSpheres.forEach { tws ->
            val task = tws.task
            val isHabit = task.repeatType != TaskEntity.REPEAT_NONE

            if (isHabit) {
                if (isHabitActiveOnDay(task, todayDow) && task.status == TaskEntity.STATUS_ACTIVE) today.add(tws)
            } else {
                if (task.status == TaskEntity.STATUS_COMPLETED) return@forEach
                val deadline = task.deadline
                when {
                    deadline != null && deadline < startOfToday -> overdue.add(tws)
                    deadline != null && deadline in startOfToday until startOfTomorrow -> today.add(tws)
                    deadline != null && deadline in startOfTomorrow until startOfDayAfter -> tomorrow.add(tws)
                    deadline != null && deadline in startOfDayAfter until overWeek -> soon.add(tws)
                    deadline == null -> today.add(tws)
                }
            }
        }
    TasksUiState(overdue, today, tomorrow, soon)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState()
    )

    private val _levelUpEvent = MutableSharedFlow<LevelUpEvent>()
    val levelUpEvent: SharedFlow<LevelUpEvent> = _levelUpEvent.asSharedFlow()

    private fun isHabitActiveOnDay(task: TaskEntity, dayOfWeek: Int): Boolean = when (task.repeatType) {
        TaskEntity.REPEAT_DAILY -> true
        TaskEntity.REPEAT_WEEKLY -> task.repeatDays
            ?.split(",")?.mapNotNull { it.toIntOrNull() }?.contains(dayOfWeek) == true
        else -> false
    }

    private fun getDayOfWeek(timestamp: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    }

    fun completeTask(task: TaskEntity) {
        viewModelScope.launch {
            val event = taskCompletionManager.completeTask(task)
            if (event != null) {
                _levelUpEvent.emit(event)
            }
        }
    }

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            sphereRepository: SphereRepository,
            taskCompletionManager: TaskCompletionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TasksViewModel(taskRepository, sphereRepository, taskCompletionManager) as T
            }
        }
    }
}