package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.repository.GoalEntryRepository
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class LogNumericProgressUseCase @Inject constructor(
    private val goalEntryRepository: GoalEntryRepository,
) {
    /**
     * Adds [delta] to the current numeric value for [goalId] on [date].
     * The repository implementation handles completion detection and
     * creates the entry if it does not yet exist.
     *
     * @param delta Amount to add (negative values are allowed for corrections).
     */
    suspend operator fun invoke(goalId: Long, date: LocalDate, delta: Double) {
        goalEntryRepository.incrementValue(goalId = goalId, date = date, delta = delta)
    }
}
