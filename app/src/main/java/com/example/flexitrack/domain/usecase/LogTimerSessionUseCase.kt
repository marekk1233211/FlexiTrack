package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.repository.GoalEntryRepository
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class LogTimerSessionUseCase @Inject constructor(
    private val goalEntryRepository: GoalEntryRepository,
) {
    /**
     * Adds a completed timer session to the daily total for [goalId] on [date].
     *
     * @param seconds Duration of the session in seconds (must be > 0).
     *
     * The repository implementation adds [seconds] to the existing accumulated
     * value and marks the entry as completed when total seconds >= goal targetValue.
     */
    suspend operator fun invoke(goalId: Long, date: LocalDate, seconds: Double) {
        require(seconds > 0) { "Timer session duration must be positive, was $seconds" }
        goalEntryRepository.incrementValue(goalId = goalId, date = date, delta = seconds)
    }
}
