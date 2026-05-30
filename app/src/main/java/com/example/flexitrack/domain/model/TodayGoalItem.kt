package com.example.flexitrack.domain.model

/**
 * Pairs a [Goal] with its [GoalEntry] for today.
 * [entry] is null when the user has not yet interacted with this goal today.
 */
data class TodayGoalItem(
    val goal: Goal,
    val entry: GoalEntry?,
)
