package com.example.flexitrack.domain.model

import kotlinx.datetime.LocalDate

/**
 * Streak of consecutive calendar days on which every active goal was completed.
 */
data class GlobalStreakInfo(
    val currentStreak: Int,
    val longestStreak: Int,
    val lastPerfectDate: LocalDate?,
    val todayGoalsCompleted: Int,
    val todayGoalsTotal: Int,
) {
    val isTodayPerfect: Boolean =
        todayGoalsTotal > 0 && todayGoalsCompleted == todayGoalsTotal
}
