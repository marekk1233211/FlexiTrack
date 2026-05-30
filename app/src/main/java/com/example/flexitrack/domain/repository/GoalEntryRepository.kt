package com.example.flexitrack.domain.repository

import com.example.flexitrack.domain.model.GoalEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface GoalEntryRepository {

    /** Emits all entries for every active goal on the given [date]. */
    fun observeEntriesForDate(date: LocalDate): Flow<List<GoalEntry>>

    /**
     * Emits all entries for a single goal within a date range.
     * Useful for chart and stats screens.
     */
    fun observeEntriesForGoal(
        goalId: Long,
        range: ClosedRange<LocalDate>,
    ): Flow<List<GoalEntry>>

    /**
     * Inserts a new entry or replaces an existing one for the same (goalId, date) pair.
     * The implementation is responsible for setting [GoalEntry.completed]
     * based on [GoalEntry.value] vs the goal's targetValue.
     */
    suspend fun upsertEntry(entry: GoalEntry)

    /**
     * Adds [delta] to the existing value for (goalId, date).
     * Creates the entry with value = delta if it does not yet exist.
     * After updating, re-evaluates [GoalEntry.completed].
     */
    suspend fun incrementValue(goalId: Long, date: LocalDate, delta: Double)
}
