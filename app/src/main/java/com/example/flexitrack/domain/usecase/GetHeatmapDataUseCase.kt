package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHeatmapDataUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    /**
     * Returns a reactive stream of heatmap data covering the last [monthsBack] months.
     *
     * @param monthsBack Number of full months to look back from today (default: 12).
     */
    operator fun invoke(
        monthsBack: Int = 12,
        goalId: Long? = null,
    ): Flow<List<DayProgress>> =
        statsRepository.observeHeatmap(monthsBack, goalId)
}
