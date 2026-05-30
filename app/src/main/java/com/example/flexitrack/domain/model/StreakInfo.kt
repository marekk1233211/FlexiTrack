package com.example.flexitrack.domain.model

import kotlinx.datetime.LocalDate

/**
 * Streak statistics for a single [Goal].
 *
 * @param currentStreak  Number of consecutive days (ending today or yesterday) on which
 *                       the goal was completed.
 * @param longestStreak  All-time longest consecutive completion streak.
 * @param lastCompletedDate The most recent date on which the goal was completed,
 *                          or null if it has never been completed.
 */
data class StreakInfo(
    val goalId: Long,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastCompletedDate: LocalDate?,
)
