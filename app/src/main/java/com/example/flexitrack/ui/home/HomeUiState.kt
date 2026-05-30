package com.example.flexitrack.ui.home

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.HeatmapMonthsOption
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.ui.stats.GoalStreakItem
import kotlinx.datetime.DayOfWeek

data class HomeUiState(
    val widgets: List<HomeWidget> = emptyList(),
    val isLoadingLayout: Boolean = true,
    val heatmapMonths: HeatmapMonthsOption = HeatmapMonthsOption.THREE,
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val heatmapDays: List<DayProgress> = emptyList(),
    val globalStreak: GlobalStreakInfo = GlobalStreakInfo(
        currentStreak = 0,
        longestStreak = 0,
        lastPerfectDate = null,
        todayGoalsCompleted = 0,
        todayGoalsTotal = 0,
    ),
    val goalsWithStreaks: List<GoalStreakItem> = emptyList(),
    val todayCompletionPercent: Int = 0,
    val weekAveragePercent: Int = 0,
    val isLoadingWidgetData: Boolean = true,
)
