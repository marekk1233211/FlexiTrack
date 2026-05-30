package com.example.flexitrack.domain.model

import kotlinx.datetime.LocalDate

/**
 * Aggregated completion summary for a single calendar day.
 * Used to colour heatmap cells.
 *
 * @param completionRatio Fraction of goals completed on [date], in range 0.0–1.0.
 *                        0.0 means no goals were completed; 1.0 means all were completed.
 * @param goalsCompleted  Number of goals that reached [GoalEntry.completed] == true.
 * @param goalsTotal      Total number of active goals on [date].
 */
data class DayProgress(
    val date: LocalDate,
    val completionRatio: Float,
    val goalsCompleted: Int,
    val goalsTotal: Int,
)
