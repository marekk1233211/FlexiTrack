package com.example.flexitrack.ui.stats

import com.example.flexitrack.ui.components.CompletionPeriodItem

enum class ChartBarPeriod {
    WEEKLY,
    MONTHLY,
}

data class GoalChartsUiData(
    val lineValues: List<Float> = emptyList(),
    val showLineChart: Boolean = false,
    val completionPeriods: List<CompletionPeriodItem> = emptyList(),
    val completedDaysPercent: Float = 0f,
    val incompleteDaysPercent: Float = 100f,
    val hasChartData: Boolean = false,
)
