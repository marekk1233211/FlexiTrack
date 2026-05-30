package com.example.flexitrack.ui.stats

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.model.TodayGoalItem
import kotlinx.datetime.DayOfWeek

enum class StatsTab {
    OVERVIEW,
    PER_GOAL,
}

data class GoalStreakItem(
    val goal: Goal,
    val currentStreak: Int,
    val longestStreak: Int,
    val charts: GoalChartsUiData = GoalChartsUiData(),
)

data class StatsUiState(
    val selectedTab: StatsTab = StatsTab.OVERVIEW,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val globalStreak: GlobalStreakInfo = GlobalStreakInfo(
        currentStreak = 0,
        longestStreak = 0,
        lastPerfectDate = null,
        todayGoalsCompleted = 0,
        todayGoalsTotal = 0,
    ),
    val activeGoalsCount: Int = 0,
    val todayCompletionPercent: Int = 0,
    val periodSummaries: StatsPeriodSummaries = StatsPeriodSummaries(),
    val heatmapDays: List<DayProgress> = emptyList(),
    val heatmapFilterGoalId: Long? = null,
    val heatmapFilterGoals: List<Goal> = emptyList(),
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val goalsWithStreaks: List<GoalStreakItem> = emptyList(),
    val chartBarPeriod: ChartBarPeriod = ChartBarPeriod.WEEKLY,
    val showDayDetailSheet: Boolean = false,
    val selectedDayProgress: DayProgress? = null,
    val dayDetailItems: List<TodayGoalItem> = emptyList(),
    val dayDetailLoading: Boolean = false,
)
