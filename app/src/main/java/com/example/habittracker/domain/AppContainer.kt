package com.example.habittracker.domain

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.habittracker.domain.database.AppDatabase
import com.example.habittracker.domain.manager.TaskCompletionManager
import com.example.habittracker.domain.repository.EventRepository
import com.example.habittracker.domain.repository.EventRepositoryImpl
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.SphereRepositoryImpl
import com.example.habittracker.domain.repository.TaskRepository
import com.example.habittracker.domain.repository.TaskRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
private val LAST_OPENED_DAY = intPreferencesKey("last_opened_day")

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
        try {
            runBlocking(Dispatchers.IO) {
                val prefs = context.dataStore.data.first()
                val lastDay = prefs[LAST_OPENED_DAY] ?: -1
                val today = LocalDate.now().toEpochDay().toInt()
                if (lastDay != today) {
                    database.taskDao().resetDailyProgress()
                    context.dataStore.edit { it[LAST_OPENED_DAY] = today }
                }
            }
        } catch (e: Exception) {
            Log.e("AppContainer", "Daily reset failed", e)
        }

    }
}