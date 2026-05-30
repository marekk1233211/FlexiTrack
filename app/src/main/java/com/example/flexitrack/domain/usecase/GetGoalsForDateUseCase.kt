package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.domain.repository.GoalEntryRepository
import com.example.flexitrack.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class GetGoalsForDateUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val goalEntryRepository: GoalEntryRepository,
) {
    /**
     * Goals paired with entries for [date].
     *
     * Without [goalId]: active goals only (dzisiejszy widok / przegląd).
     * With [goalId]: that goal even when archived (szczegóły dnia w statystykach).
     */
    operator fun invoke(date: LocalDate, goalId: Long? = null): Flow<List<TodayGoalItem>> {
        val goalsFlow = if (goalId != null) {
            goalRepository.observeAllGoals()
        } else {
            goalRepository.observeActiveGoals()
        }
        return combine(
            goalsFlow,
            goalEntryRepository.observeEntriesForDate(date),
        ) { goals, entries ->
            val entryMap = entries.associateBy { it.goalId }
            val filteredGoals = goalId?.let { id -> goals.filter { it.id == id } } ?: goals
            filteredGoals.map { goal ->
                TodayGoalItem(goal = goal, entry = entryMap[goal.id])
            }
        }
    }
}
