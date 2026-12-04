package com.example.habittracker.domain.utils

import kotlin.math.pow

object XpCalculator {
    fun calculateTaskXp(difficulty: Int, importance: Int): Int {
        return difficulty * importance
    }

    fun getXpForNextLevel(currentLevel: Int): Int {
        return (75f * currentLevel.toDouble().pow(0.75)).toInt()
    }

    fun calculateNewLevel(currentLevel: Int, totalEarnedXp: Int): Pair<Int, Int> {
        var level = currentLevel
        var xp = totalEarnedXp
        var requiredXp = getXpForNextLevel(level)

        while (xp >= requiredXp) {
            xp -= requiredXp
            level++
            requiredXp = getXpForNextLevel(level)
        }
        return Pair(level, xp)
    }
}