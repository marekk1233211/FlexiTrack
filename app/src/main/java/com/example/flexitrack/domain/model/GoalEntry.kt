package com.example.flexitrack.domain.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/**
 * Records the user's progress for a single [Goal] on a specific [date].
 *
 * @param value For [GoalType.BINARY]: 0.0 (not done) or 1.0 (done).
 *              For [GoalType.NUMERIC]: accumulated amount (e.g. 1750.0 ml).
 *              For [GoalType.TIMER]: accumulated seconds (e.g. 540.0 s).
 * @param completed True when [value] has reached or exceeded [Goal.targetValue]
 *                  (or the user manually toggled for BINARY goals).
 */
data class GoalEntry(
    val id: Long,
    val goalId: Long,
    val date: LocalDate,
    val value: Double,
    val completed: Boolean,
    val updatedAt: Instant,
)
