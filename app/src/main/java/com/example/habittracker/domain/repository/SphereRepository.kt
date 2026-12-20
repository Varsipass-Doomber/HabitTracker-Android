package com.example.habittracker.domain.repository

import com.example.habittracker.domain.dao.SphereDao
import com.example.habittracker.domain.model.SphereEntity
import kotlinx.coroutines.flow.Flow

interface SphereRepository {
    fun getAllSpheres(): Flow<List<SphereEntity>>
    suspend fun addSphere(sphere: SphereEntity): Long
    fun getSphereById(sphereId: Long): Flow<SphereEntity?>
    suspend fun getSphereByIdSuspend(sphereId: Long): SphereEntity?
    suspend fun updateSphere(sphere: SphereEntity)
    suspend fun deleteSphere(sphere: SphereEntity)
}

class SphereRepositoryImpl(private val sphereDao: SphereDao) : SphereRepository {
    override fun getAllSpheres() = sphereDao.getAllSpheres()
    override suspend fun addSphere(sphere: SphereEntity) = sphereDao.insertSphere(sphere)
    override fun getSphereById(sphereId: Long) = sphereDao.getSphereById(sphereId)
    override suspend fun getSphereByIdSuspend(sphereId: Long): SphereEntity? = sphereDao.getSphereByIdSuspend(sphereId)
    override suspend fun updateSphere(sphere: SphereEntity) = sphereDao.updateSphere(sphere)
    override suspend fun deleteSphere(sphere: SphereEntity) {
//        Not necessary
        sphereDao.detachTasksFromSphere(sphere.id)

        sphereDao.deleteSphere(sphere)
    }
}