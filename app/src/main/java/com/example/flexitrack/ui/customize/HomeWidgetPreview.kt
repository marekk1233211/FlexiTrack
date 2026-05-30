package com.example.flexitrack.ui.customize

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.HomeWidgetCatalog
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.ui.components.CompletionPeriodList
import com.example.flexitrack.ui.stats.GoalChartMapper
import com.example.flexitrack.ui.components.GlobalStreakBanner
import com.example.flexitrack.ui.components.HeatmapGrid
import com.example.flexitrack.ui.components.LoadingState
import com.example.flexitrack.ui.components.StreakBadge
import com.example.flexitrack.ui.stats.GoalStreakItem
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

@Composable
fun HomeWidgetPreview(
    widget: HomeWidget,
    uiState: CustomizeUiState,
    heatmapWeeks: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = HomeWidgetCatalog.displayTitle(widget),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            when (widget) {
                HomeWidget.TodayList -> TodayListPreview(uiState.previewTodayGoals)
                HomeWidget.Heatmap -> HeatmapPreview(
                    days = uiState.previewHeatmapDays,
                    weeks = heatmapWeeks,
                    weekStart = uiState.weekStart,
                    isLoading = uiState.isLoadingPreview,
                )
                HomeWidget.WeeklyChart -> WeeklyChartPreview(
                    days = uiState.previewHeatmapDays,
                    weekStart = uiState.weekStart,
                )
                HomeWidget.TopStreaks -> TopStreaksPreview(uiState.previewGoalsWithStreaks)
                HomeWidget.QuickStats -> QuickStatsPreview(
                    globalStreak = uiState.previewGlobalStreak,
                    todayPercent = uiState.previewTodayCompletionPercent,
                    weekAveragePercent = uiState.previewWeekAveragePercent,
                )
            }
        }
    }
}

@Composable
private fun TodayListPreview(items: List<TodayGoalItem>) {
    if (items.isEmpty()) {
        PreviewPlaceholder("Brak aktywnych celów na dziś")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.take(3).forEach { item ->
            val done = item.entry?.completed == true
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${item.goal.icon.orEmpty().ifEmpty { "🎯" }} ${item.goal.name}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = if (done) "✓" else "—",
                    color = if (done) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
        if (items.size > 3) {
            Text(
                text = "+${items.size - 3} więcej",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HeatmapPreview(
    days: List<DayProgress>,
    weeks: Int,
    weekStart: DayOfWeek,
    isLoading: Boolean,
) {
    when {
        isLoading -> LoadingState(message = "Wczytywanie heatmapy…")
        days.isEmpty() -> PreviewPlaceholder("Brak danych heatmapy")
        else -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            HeatmapGrid(
                days = days,
                weeks = weeks,
                weekStart = weekStart,
                cellSize = 10.dp,
                cellSpacing = 2.dp,
            )
        }
    }
}

@Composable
private fun WeeklyChartPreview(
    days: List<DayProgress>,
    weekStart: DayOfWeek,
) {
    if (days.isEmpty()) {
        PreviewPlaceholder("Brak danych wykresu")
        return
    }
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    CompletionPeriodList(
        periods = GoalChartMapper.buildWeeklyCompletionPeriodsFromDayProgress(
            days = days,
            today = today,
            weekStart = weekStart,
            weekCount = 4,
        ),
    )
}

@Composable
private fun TopStreaksPreview(goalsWithStreaks: List<GoalStreakItem>) {
    if (goalsWithStreaks.isEmpty()) {
        PreviewPlaceholder("Brak celów ze streakami")
        return
    }
    val top = goalsWithStreaks.sortedByDescending { it.currentStreak }.take(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        top.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text(
                    text = "${item.goal.icon.orEmpty().ifEmpty { "🎯" }} ${item.goal.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                StreakBadge(streakDays = item.currentStreak)
            }
        }
    }
}

@Composable
private fun QuickStatsPreview(
    globalStreak: GlobalStreakInfo,
    todayPercent: Int,
    weekAveragePercent: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlobalStreakBanner(globalStreak = globalStreak)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PreviewStatChip(title = "Dziś", value = "$todayPercent%")
            PreviewStatChip(title = "Średnia 7 dni", value = "$weekAveragePercent%")
        }
    }
}

@Composable
private fun PreviewStatChip(
    title: String,
    value: String,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PreviewPlaceholder(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

