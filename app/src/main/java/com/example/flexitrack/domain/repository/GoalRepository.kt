package com.example.flexitrack.domain.repository

import com.example.flexitrack.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {

    /** Emits the ordered list of non-archived goals whenever it changes. */
    fun observeActiveGoals(): Flow<List<Goal>>

    /** Emits all goals (active and archived), ordered for management screens. */
    fun observeAllGoals(): Flow<List<Goal>>

    /** Returns the goal with the given [id], or null if not found. */
    suspend fun getGoal(id: Long): Goal?

    /**
     * Inserts a new goal or updates an existing one.
     * @return The row id of the inserted / updated goal.
     */
    suspend fun upsert(goal: Goal): Long

    /** Marks a goal as archived; it will no longer appear in active lists. */
    suspend fun archive(id: Long)

    /** Permanently deletes a goal and all its entries. */
    suspend fun delete(id: Long)

    /**
     * Persists the display order of goals.
     * @param ids Goal ids in the desired order, starting at position 0.
     */
    suspend fun reorder(ids: List<Long>)
}
