package com.example.flexitrack.ui.stats

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.ui.components.EmptyState
import com.example.flexitrack.ui.components.ErrorState
import com.example.flexitrack.ui.components.GlobalStreakBanner
import com.example.flexitrack.ui.components.CompletionPeriodList
import com.example.flexitrack.ui.components.HeatmapGrid
import com.example.flexitrack.ui.components.HeatmapLegend
import com.example.flexitrack.ui.components.LineChart
import com.example.flexitrack.ui.components.LoadingState
import com.example.flexitrack.ui.components.PieChart
import com.example.flexitrack.ui.components.StreakBadge

@Composable
fun StatsRoute(
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatsScreen(
        uiState = uiState,
        onTabSelected = viewModel::onTabSelected,
        onHeatmapFilterSelected = viewModel::onHeatmapFilterSelected,
        onHeatmapDayClicked = viewModel::onHeatmapDayClicked,
        onChartBarPeriodSelected = viewModel::onChartBarPeriodSelected,
        onRetry = viewModel::onRetry,
    )

    HeatmapDayDetailSheet(
        visible = uiState.showDayDetailSheet,
        day = uiState.selectedDayProgress,
        items = uiState.dayDetailItems,
        isLoading = uiState.dayDetailLoading,
        onDismiss = viewModel::onDismissDayDetailSheet,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    uiState: StatsUiState,
    onTabSelected: (StatsTab) -> Unit,
    onHeatmapFilterSelected: (Long?) -> Unit,
    onHeatmapDayClicked: (DayProgress) -> Unit,
    onChartBarPeriodSelected: (ChartBarPeriod) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Statystyki") })
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingState(
                modifier = Modifier.padding(innerPadding),
                message = "Wczytywanie statystyk…",
            )
            uiState.errorMessage != null && uiState.heatmapDays.isEmpty() -> ErrorState(
                title = "Nie udało się wczytać",
                message = uiState.errorMessage,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                TabRow(selectedTabIndex = uiState.selectedTab.ordinal) {
                    Tab(
                        selected = uiState.selectedTab == StatsTab.OVERVIEW,
                        onClick = { onTabSelected(StatsTab.OVERVIEW) },
                        text = { Text("Przegląd") },
                    )
                    Tab(
                        selected = uiState.selectedTab == StatsTab.PER_GOAL,
                        onClick = { onTabSelected(StatsTab.PER_GOAL) },
                        text = { Text("Per cel") },
                    )
                }

                when (uiState.selectedTab) {
                    StatsTab.OVERVIEW -> StatsOverviewTab(
                        uiState = uiState,
                        onHeatmapFilterSelected = onHeatmapFilterSelected,
                        onHeatmapDayClicked = onHeatmapDayClicked,
                        modifier = Modifier.fillMaxSize(),
                    )
                    StatsTab.PER_GOAL -> StatsPerGoalTab(
                        goalsWithStreaks = uiState.goalsWithStreaks,
                        chartBarPeriod = uiState.chartBarPeriod,
                        onChartBarPeriodSelected = onChartBarPeriodSelected,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsOverviewTab(
    uiState: StatsUiState,
    onHeatmapFilterSelected: (Long?) -> Unit,
    onHeatmapDayClicked: (DayProgress) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GlobalStreakBanner(globalStreak = uiState.globalStreak)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryStatCard(
                title = "Aktywne cele",
                value = uiState.activeGoalsCount.toString(),
                modifier = Modifier.weight(1f),
            )
            SummaryStatCard(
                title = "Dziś ukończone",
                value = "${uiState.todayCompletionPercent}%",
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = "Podsumowania",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        PeriodSummaryCard(
            title = "Ten tydzień",
            summary = uiState.periodSummaries.week,
        )
        PeriodSummaryCard(
            title = "Ten miesiąc",
            summary = uiState.periodSummaries.month,
        )
        PeriodSummaryCard(
            title = "Cały czas",
            summary = uiState.periodSummaries.allTime,
        )

        Text(
            text = "Aktywność (ostatnie ${StatsViewModel.HEATMAP_WEEKS} tygodni)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        HeatmapFilterRow(
            goals = uiState.heatmapFilterGoals,
            selectedGoalId = uiState.heatmapFilterGoalId,
            onFilterSelected = onHeatmapFilterSelected,
        )

        if (uiState.heatmapDays.isEmpty()) {
            EmptyState(
                title = "Brak danych",
                message = "Zacznij logować cele, aby zobaczyć heatmapę aktywności.",
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                HeatmapGrid(
                    days = uiState.heatmapDays,
                    weeks = StatsViewModel.HEATMAP_WEEKS,
                    weekStart = uiState.weekStart,
                    onDayClick = onHeatmapDayClicked,
                )
            }
            HeatmapLegend(modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun HeatmapFilterRow(
    goals: List<Goal>,
    selectedGoalId: Long?,
    onFilterSelected: (Long?) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedGoalId == null,
                onClick = { onFilterSelected(null) },
                label = { Text("Wszystkie cele") },
            )
        }
        items(goals, key = { goal -> goal.id }) { goal ->
            FilterChip(
                selected = selectedGoalId == goal.id,
                onClick = { onFilterSelected(goal.id) },
                label = {
                    Text(
                        text = heatmapFilterChipLabel(goal),
                        maxLines = 1,
                    )
                },
            )
        }
    }
}

@Composable
private fun StatsPerGoalTab(
    goalsWithStreaks: List<GoalStreakItem>,
    chartBarPeriod: ChartBarPeriod,
    onChartBarPeriodSelected: (ChartBarPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (goalsWithStreaks.isEmpty()) {
        EmptyState(
            title = "Brak celów",
            message = "Dodaj cele w ustawieniach, aby zobaczyć statystyki per cel.",
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "bar_period") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = chartBarPeriod == ChartBarPeriod.WEEKLY,
                    onClick = { onChartBarPeriodSelected(ChartBarPeriod.WEEKLY) },
                    label = { Text("Słupki: tydzień") },
                )
                FilterChip(
                    selected = chartBarPeriod == ChartBarPeriod.MONTHLY,
                    onClick = { onChartBarPeriodSelected(ChartBarPeriod.MONTHLY) },
                    label = { Text("Słupki: miesiąc") },
                )
            }
        }
        items(goalsWithStreaks, key = { item -> item.goal.id }) { item ->
            GoalStatsCard(item = item, chartBarPeriod = chartBarPeriod)
        }
    }
}

@Composable
private fun PeriodSummaryCard(
    title: String,
    summary: PeriodSummaryUiData,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            PeriodSummaryRow(label = "Średnia", value = "${summary.averagePercent}%")
            PeriodSummaryRow(label = "Najlepszy dzień", value = summary.bestDayLabel)
            PeriodSummaryRow(label = "Aktualny streak", value = "${summary.currentStreak} dni")
        }
    }
}

@Composable
private fun PeriodSummaryRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun GoalStatsCard(
    item: GoalStreakItem,
    chartBarPeriod: ChartBarPeriod,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.goal.icon.orEmpty().ifEmpty { "🎯" }}  ${item.goal.name}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = buildString {
                            append(goalTypeLabel(item.goal.type))
                            if (item.goal.archived) {
                                append(" · zarchiwizowany")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = "Rekord: ${item.longestStreak} dni",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                StreakBadge(streakDays = item.currentStreak)
            }

            if (!item.charts.hasChartData) {
                Text(
                    text = "Brak danych wykresowych w ostatnich 12 miesiącach.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp),
                )
            } else {
                GoalChartsSection(
                    goal = item.goal,
                    charts = item.charts,
                    chartBarPeriod = chartBarPeriod,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun GoalChartsSection(
    goal: Goal,
    charts: GoalChartsUiData,
    chartBarPeriod: ChartBarPeriod,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (charts.showLineChart && charts.lineValues.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Wartość w czasie (ostatnie 30 dni)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = chartValueHint(goal),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LineChart(values = charts.lineValues)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (chartBarPeriod == ChartBarPeriod.WEEKLY) {
                    "Wskaźnik ukończenia (tygodnie)"
                } else {
                    "Wskaźnik ukończenia (miesiące)"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            CompletionPeriodList(periods = charts.completionPeriods)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dni zaliczone (30 dni)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${charts.completedDaysPercent.toInt()}% zaliczonych",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = "${charts.incompleteDaysPercent.toInt()}% bez zaliczenia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            PieChart(
                completedFraction = charts.completedDaysPercent / 100f,
            )
        }
    }
}

private fun chartValueHint(goal: Goal): String = when (goal.type) {
    GoalType.NUMERIC -> "Jednostka: ${goal.unit.orEmpty().ifEmpty { "—" }}"
    GoalType.TIMER   -> "Wartości w sekundach"
    GoalType.BINARY  -> ""
}

private fun goalTypeLabel(type: GoalType): String = when (type) {
    GoalType.BINARY  -> "Binarne"
    GoalType.NUMERIC -> "Liczbowe"
    GoalType.TIMER   -> "Czasowe"
}

private fun heatmapFilterChipLabel(goal: Goal): String {
    val icon = goal.icon.orEmpty().ifEmpty { "🎯" }
    val suffix = if (goal.archived) " (arch.)" else ""
    return "$icon ${goal.name}$suffix"
}
