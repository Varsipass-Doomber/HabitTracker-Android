package com.example.habittracker.domain.repository

import com.example.habittracker.domain.dao.TaskDao
import com.example.habittracker.domain.model.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllNotDeletedTasks(): Flow<List<TaskEntity>>
    suspend fun addTask(task: TaskEntity): Long
    suspend fun updateTask(task: TaskEntity)
    fun getTasksBySphere(sphereId: Long) : Flow<List<TaskEntity>>
    suspend fun getTaskById(taskId: Long): TaskEntity?
    suspend fun deleteTask(task: TaskEntity)
    suspend fun softDeleteTask(taskId: Long)
}

class TaskRepositoryImpl(private val taskDao: TaskDao) : TaskRepository {
    override fun getAllNotDeletedTasks() = taskDao.getAllNotDeletedTasks()
    override suspend fun addTask(task: TaskEntity) = taskDao.insertTask(task)
    override suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    override fun getTasksBySphere(sphereId: Long) = taskDao.getTasksBySphere(sphereId)
    override suspend fun getTaskById(taskId: Long): TaskEntity? = taskDao.getTaskById(taskId)
    override suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)
    override suspend fun softDeleteTask(taskId: Long) = taskDao.softDeleteTask(taskId)
}