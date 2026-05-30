package com.example.flexitrack.domain.repository

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.StreakInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface StatsRepository {

    /** Emits up-to-date streak information for a single goal. */
    fun observeStreak(goalId: Long): Flow<StreakInfo>

    /** Emits the global streak of days where every active goal was completed. */
    fun observeGlobalStreak(): Flow<GlobalStreakInfo>

    /**
     * Emits a [DayProgress] entry for every day in [range].
     * Days with no data are included with completionRatio = 0.
     */
    fun observeDailyProgress(range: ClosedRange<LocalDate>): Flow<List<DayProgress>>

    /**
     * Emits heatmap data covering the last [monthsBack] months up to today.
     * Returns one [DayProgress] per calendar day, ordered ascending by date.
     *
     * @param goalId When null, aggregates all active goals per day; otherwise only [goalId].
     */
    fun observeHeatmap(monthsBack: Int, goalId: Long? = null): Flow<List<DayProgress>>
}
