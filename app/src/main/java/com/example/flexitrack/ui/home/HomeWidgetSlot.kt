package com.example.flexitrack.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.ui.customize.HomeWidgetPreview
import com.example.flexitrack.ui.home.widgets.TodayListHomeWidget

@Composable
fun HomeWidgetSlot(
    widget: HomeWidget,
    homeState: HomeUiState,
    heatmapWeeks: Int,
    onAddGoal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (widget) {
        HomeWidget.TodayList -> TodayListHomeWidget(
            onAddGoal = onAddGoal,
            modifier = modifier,
        )
        HomeWidget.Heatmap,
        HomeWidget.WeeklyChart,
        HomeWidget.TopStreaks,
        HomeWidget.QuickStats,
        -> HomeWidgetPreview(
            widget = widget,
            uiState = homeState.toCustomizeUiState(),
            heatmapWeeks = heatmapWeeks,
            modifier = modifier,
        )
    }
}
