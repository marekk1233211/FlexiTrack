package com.example.flexitrack.domain.model

import kotlinx.datetime.LocalDate

/**
 * A daily goal defined by the user.
 *
 * @param targetValue For [GoalType.BINARY] this is null.
 *                    For [GoalType.NUMERIC] it holds the numeric target (e.g. 2500.0 for ml).
 *                    For [GoalType.TIMER] it holds the target in **seconds** (e.g. 900.0 for 15 min).
 */
data class Goal(
    val id: Long,
    val name: String,
    val type: GoalType,
    val unit: String?,
    val targetValue: Double?,
    val icon: String?,
    val colorHex: String?,
    val createdAt: LocalDate,
    val archived: Boolean,
    val sortOrder: Int,
)
