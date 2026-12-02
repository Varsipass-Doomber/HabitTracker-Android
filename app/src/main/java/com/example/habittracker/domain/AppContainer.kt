package com.example.habittracker.domain

import android.content.Context
import com.example.habittracker.domain.database.AppDatabase
import com.example.habittracker.domain.manager.TaskCompletionManager
import com.example.habittracker.domain.repository.EventRepository
import com.example.habittracker.domain.repository.EventRepositoryImpl
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.SphereRepositoryImpl
import com.example.habittracker.domain.repository.TaskRepository
import com.example.habittracker.domain.repository.TaskRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context)

//    Repositories
    val sphereRepository: SphereRepository = SphereRepositoryImpl(database.sphereDao())
    val taskRepository: TaskRepository = TaskRepositoryImpl(database.taskDao())
    val eventRepository: EventRepository = EventRepositoryImpl(database.eventDao())

    val taskCompletionManager = TaskCompletionManager(
        taskRepository = taskRepository,
        sphereRepository = sphereRepository,
        eventRepository = eventRepository
    )

    init {
        CoroutineScope(Dispatchers.IO).launch {
            database.taskDao().resetDailyProgress()
        }
    }
}