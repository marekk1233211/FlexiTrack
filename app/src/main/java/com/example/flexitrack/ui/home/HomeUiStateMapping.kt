package com.example.flexitrack.ui.home

import com.example.flexitrack.ui.customize.CustomizeUiState

internal fun HomeUiState.toCustomizeUiState(): CustomizeUiState =
    CustomizeUiState(
        heatmapMonths = heatmapMonths,
        weekStart = weekStart,
        previewHeatmapDays = heatmapDays,
        previewGlobalStreak = globalStreak,
        previewGoalsWithStreaks = goalsWithStreaks,
        previewTodayCompletionPercent = todayCompletionPercent,
        previewWeekAveragePercent = weekAveragePercent,
        isLoadingPreview = isLoadingWidgetData,
    )
