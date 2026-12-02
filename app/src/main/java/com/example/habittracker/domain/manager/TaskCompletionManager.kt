package com.example.habittracker.domain.manager

import com.example.habittracker.domain.model.EventEntity
import com.example.habittracker.domain.model.TaskEntity
import com.example.habittracker.domain.repository.EventRepository
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import kotlin.math.pow

data class LevelUpEvent(
    val sphereName: String,
    val newLevel: Int
)

class TaskCompletionManager(
    private val taskRepository: TaskRepository,
    private val sphereRepository: SphereRepository,
    private val eventRepository: EventRepository
) {
    suspend fun completeTask(task: TaskEntity): LevelUpEvent? {
        if (task.status == TaskEntity.STATUS_COMPLETED) return null

        if (task.targetQuantity > 1) {
            val newProgress = task.currentProgress + 1
            if (newProgress < task.targetQuantity) {
                taskRepository.updateTask(task.copy(currentProgress = newProgress))
                return null
            }
        }

        val earnedXp = task.importance * task.difficulty

        eventRepository.logEvent(
            EventEntity(
                taskId = task.id,
                sphereId = task.sphereId,
                xpEarned = earnedXp,
            )
        )

        taskRepository.updateTask(task.copy(status = TaskEntity.STATUS_COMPLETED))

        if (task.sphereId != null) {
            val sphere = sphereRepository.getSphereByIdSuspend(task.sphereId)
            if (sphere != null) {
                val newTotalXp = sphere.currentXp + earnedXp
                val (newLevel, remainingXp) = calculateLevel(sphere.level, newTotalXp)

                val levelUpEvent = if (newLevel > sphere.level) {
                    LevelUpEvent(sphereName = sphere.name, newLevel = newLevel)
                } else null

                sphereRepository.updateSphere(
                    sphere.copy(level = newLevel, currentXp = remainingXp
                    )
                )
                return levelUpEvent
            }
        }
        return null
    }

    private fun calculateLevel(currentLevel: Int, totalXp: Int): Pair<Int, Int> {
        var level = currentLevel
        var xp = totalXp
        var requiredXp = (100 * level.toDouble().pow(1.2)).toInt()

        while (xp >= requiredXp) {
            xp -= requiredXp
            level++
            requiredXp = (100 * level.toDouble().pow(1.2)).toInt()
        }
        return Pair(level, xp)
    }
}