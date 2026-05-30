package com.example.flexitrack.domain.usecase

import com.example.flexitrack.core.time.CurrentLocalDate
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.domain.repository.GoalEntryRepository
import com.example.flexitrack.domain.repository.GoalRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class GetTodayGoalsUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val goalEntryRepository: GoalEntryRepository,
) {
    operator fun invoke(): Flow<List<TodayGoalItem>> =
        CurrentLocalDate.flow().flatMapLatest { today ->
            combine(
                goalRepository.observeActiveGoals(),
                goalEntryRepository.observeEntriesForDate(today),
            ) { goals, entries ->
                val entryMap = entries.associateBy { it.goalId }
                goals.map { goal -> TodayGoalItem(goal = goal, entry = entryMap[goal.id]) }
            }
        }
}
