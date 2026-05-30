package com.example.flexitrack.ui.customize

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.ui.stats.GoalStreakItem
import com.example.flexitrack.domain.model.HeatmapMonthsOption
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.TodayGoalItem
import kotlinx.datetime.DayOfWeek

data class WidgetCustomizeItem(
    val widget: HomeWidget,
    val enabled: Boolean,
)

data class CustomizeUiState(
    val selectedLayout: HomeLayout = HomeLayout.TODAY_LIST,
    val widgetItems: List<WidgetCustomizeItem> = emptyList(),
    val activeGoals: List<Goal> = emptyList(),
    val heatmapMonths: HeatmapMonthsOption = HeatmapMonthsOption.THREE,
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val previewTodayGoals: List<TodayGoalItem> = emptyList(),
    val previewHeatmapDays: List<DayProgress> = emptyList(),
    val previewGlobalStreak: GlobalStreakInfo = GlobalStreakInfo(
        currentStreak = 0,
        longestStreak = 0,
        lastPerfectDate = null,
        todayGoalsCompleted = 0,
        todayGoalsTotal = 0,
    ),
    val previewGoalsWithStreaks: List<GoalStreakItem> = emptyList(),
    val previewTodayCompletionPercent: Int = 0,
    val previewWeekAveragePercent: Int = 0,
    val isLoadingPreview: Boolean = true,
)
