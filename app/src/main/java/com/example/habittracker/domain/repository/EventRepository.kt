package com.example.habittracker.domain.repository

import com.example.habittracker.domain.dao.EventDao
import com.example.habittracker.domain.model.EventEntity

interface EventRepository {
    suspend fun logEvent(event: EventEntity)
}

class EventRepositoryImpl(private val eventDao: EventDao) : EventRepository {
    override suspend fun logEvent(event: EventEntity) = eventDao.insertEvent(event)
}