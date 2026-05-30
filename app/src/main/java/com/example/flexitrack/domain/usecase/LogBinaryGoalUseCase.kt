package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.repository.GoalEntryRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class LogBinaryGoalUseCase @Inject constructor(
    private val goalEntryRepository: GoalEntryRepository,
) {
    suspend operator fun invoke(goalId: Long, date: LocalDate) {
        val existing = goalEntryRepository
            .observeEntriesForGoal(goalId = goalId, range = date..date)
            .first()
            .firstOrNull()

        val newCompleted = existing?.completed != true
        val newValue     = if (newCompleted) 1.0 else 0.0

        goalEntryRepository.upsertEntry(
            GoalEntry(
                id        = existing?.id ?: 0L,
                goalId    = goalId,
                date      = date,
                value     = newValue,
                completed = newCompleted,
                updatedAt = Clock.System.now(),
            )
        )
    }
}
