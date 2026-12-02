package com.example.habittracker.domain.manager

import com.example.habittracker.domain.model.EventEntity
import com.example.habittracker.domain.model.TaskEntity
import com.example.habittracker.domain.repository.EventRepository
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import kotlin.math.pow

class TaskCompletionManager(
    private val taskRepository: TaskRepository,
    private val sphereRepository: SphereRepository,
    private val eventRepository: EventRepository
) {
    suspend fun completeTask(task: TaskEntity) {
        if (task.targetQuantity > 1) {
            val newProgress = task.currentProgress + 1
            if (newProgress < task.targetQuantity) {
                taskRepository.updateTask(task.copy(currentProgress = newProgress))
                return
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

        if (task.repeatType == TaskEntity.REPEAT_NONE) {
            taskRepository.updateTask(task.copy(status = TaskEntity.STATUS_COMPLETED))
        } else {
            taskRepository.updateTask(task.copy(currentProgress = 0))
        }

        if (task.sphereId != null) {
            val sphere = sphereRepository.getSphereByIdSuspend(task.sphereId)
            if (sphere != null) {
                val newTotalXp = sphere.currentXp + earnedXp
                val (newLevel, remainingXp) = calculateLevel(sphere.level, newTotalXp)

                sphereRepository.updateSphere(
                    sphere.copy(level = newLevel, currentXp = remainingXp
                    )
                )
            }
        }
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