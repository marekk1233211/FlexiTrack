package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.repository.GoalEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class GetGoalChartDataUseCase @Inject constructor(
    private val goalEntryRepository: GoalEntryRepository,
) {
    /**
     * Returns a time-series of entries for [goalId] within [range].
     * The UI layer is responsible for mapping entries to the desired chart type
     * (line chart for NUMERIC/TIMER, bar chart for completion rate, etc.).
     *
     * @param goalId Goal to fetch data for.
     * @param range  Inclusive date range.
     */
    operator fun invoke(
        goalId: Long,
        range: ClosedRange<LocalDate>,
    ): Flow<List<GoalEntry>> =
        goalEntryRepository.observeEntriesForGoal(goalId = goalId, range = range)
}
