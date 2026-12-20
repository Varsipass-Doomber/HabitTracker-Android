package com.example.habittracker.ui.screen.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.TaskEntity
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import com.example.habittracker.ui.screen.tasks.TaskWithSphere
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val weekStart: LocalDate = LocalDate.now().let { it.minusDays((it.dayOfWeek.value - 1).toLong()) },
    val tasks: List<TaskWithSphere> = emptyList(),
    val dayColors: Map<LocalDate, List<String>> = emptyMap()
)

private const val DEFAULT_SPHERE_COLOR = "#7B5A43"

class CalendarViewModel(
    taskRepository: TaskRepository,
    sphereRepository: SphereRepository
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val weekStart = MutableStateFlow(LocalDate.now().with(DayOfWeek.MONDAY))

    val uiState: StateFlow<CalendarUiState> = combine(
        taskRepository.getAllNotDeletedTasks(),
        sphereRepository.getAllSpheres(),
        selectedDate,
        weekStart
    ) { tasks, spheres, selDate, wStart ->
        val zoneId = ZoneId.systemDefault()
        val dayStart = selDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEnd = selDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        val tasksForDay = tasks
            .filter {
                it.repeatType == TaskEntity.REPEAT_NONE &&
                        it.deadline != null &&
                        it.deadline >= dayStart &&
                        it.deadline < dayEnd
            }
            .map { TaskWithSphere(it, spheres.find { s -> s.id == it.sphereId }) }

        val weekEnd = wStart.plusDays(7)
        val colorsByDay = mutableMapOf<LocalDate, LinkedHashSet<String>>()

        tasks.filter { it.repeatType == TaskEntity.REPEAT_NONE && it.deadline != null }
            .forEach { task ->
                val date = Instant.ofEpochMilli(task.deadline!!).atZone(zoneId).toLocalDate()
                if (!date.isBefore(wStart) && date.isBefore(weekEnd)) {
                    val color = spheres.find { it.id == task.sphereId }?.colorHex ?: DEFAULT_SPHERE_COLOR
                    colorsByDay.getOrPut(date) { LinkedHashSet() }.add(color)
                }
            }

        val dayColors = colorsByDay.mapValues { it.value.toList() }

        CalendarUiState(selDate, wStart, tasksForDay, dayColors)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CalendarUiState()
    )

    fun selectDate(date: LocalDate) { selectedDate.value = date }
    fun previousWeek() {
        weekStart.value = weekStart.value.minusWeeks(1)
        selectedDate.value = selectedDate.value.minusWeeks(1)
    }
    fun nextWeek() {
        weekStart.value = weekStart.value.plusWeeks(1)
        selectedDate.value = selectedDate.value.plusWeeks(1)
    }
    fun goToToday() {
        val today = LocalDate.now()
        selectedDate.value = today
        weekStart.value = today.with(DayOfWeek.MONDAY)
    }

    companion object {
        fun provideFactory(
            taskRepository: TaskRepository,
            sphereRepository: SphereRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CalendarViewModel(taskRepository, sphereRepository) as T
        }
    }
}