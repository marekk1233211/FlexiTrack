package com.example.flexitrack.ui.stats

data class PeriodSummaryUiData(
    val averagePercent: Int = 0,
    val bestDayLabel: String = "—",
    val currentStreak: Int = 0,
)

data class StatsPeriodSummaries(
    val week: PeriodSummaryUiData = PeriodSummaryUiData(),
    val month: PeriodSummaryUiData = PeriodSummaryUiData(),
    val allTime: PeriodSummaryUiData = PeriodSummaryUiData(),
)
