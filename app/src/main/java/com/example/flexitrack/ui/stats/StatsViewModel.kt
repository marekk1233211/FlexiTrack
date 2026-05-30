package com.example.flexitrack.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import com.example.flexitrack.domain.repository.StatsRepository
import com.example.flexitrack.domain.usecase.GetGoalChartDataUseCase
import com.example.flexitrack.domain.usecase.GetGoalsForDateUseCase
import com.example.flexitrack.domain.usecase.GetHeatmapDataUseCase
import com.example.flexitrack.domain.usecase.GetTodayGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val statsRepository: StatsRepository,
    private val goalRepository: GoalRepository,
    private val settingsRepository: SettingsRepository,
    private val getHeatmapDataUseCase: GetHeatmapDataUseCase,
    private val getTodayGoalsUseCase: GetTodayGoalsUseCase,
    private val getGoalsForDateUseCase: GetGoalsForDateUseCase,
    private val getGoalChartDataUseCase: GetGoalChartDataUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    private val heatmapFilterGoalId = MutableStateFlow<Long?>(null)
    private val chartBarPeriod = MutableStateFlow(ChartBarPeriod.WEEKLY)

    private var overviewJob: Job? = null
    private var perGoalJob: Job? = null
    private var dayDetailJob: Job? = null

    init {
        observeOverviewData()
        observePerGoalData()
    }

    fun onTabSelected(tab: StatsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onHeatmapFilterSelected(goalId: Long?) {
        heatmapFilterGoalId.value = goalId
        _uiState.update { it.copy(heatmapFilterGoalId = goalId) }
    }

    fun onChartBarPeriodSelected(period: ChartBarPeriod) {
        chartBarPeriod.value = period
        _uiState.update { it.copy(chartBarPeriod = period) }
    }

    fun onHeatmapDayClicked(day: DayProgress) {
        dayDetailJob?.cancel()
        _uiState.update {
            it.copy(
                showDayDetailSheet = true,
                selectedDayProgress = day,
                dayDetailItems = emptyList(),
                dayDetailLoading = true,
            )
        }
        dayDetailJob = viewModelScope.launch {
            val filterGoalId = _uiState.value.heatmapFilterGoalId
            val items = getGoalsForDateUseCase(day.date, filterGoalId).first()
            _uiState.update {
                it.copy(
                    dayDetailItems = items,
                    dayDetailLoading = false,
                )
            }
        }
    }

    fun onDismissDayDetailSheet() {
        dayDetailJob?.cancel()
        _uiState.update {
            it.copy(
                showDayDetailSheet = false,
                selectedDayProgress = null,
                dayDetailItems = emptyList(),
                dayDetailLoading = false,
            )
        }
    }

    fun onRetry() {
        observeOverviewData()
        observePerGoalData()
    }

    private fun observeOverviewData() {
        overviewJob?.cancel()
        overviewJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            heatmapFilterGoalId.flatMapLatest { filterGoalId ->
                combine(
                    combine(
                        statsRepository.observeGlobalStreak(),
                        getHeatmapDataUseCase(
                            monthsBack = HEATMAP_MONTHS_BACK,
                            goalId = filterGoalId,
                        ),
                        settingsRepository.observeWeekStart(),
                    ) { globalStreak, heatmapDays, weekStart ->
                        Triple(globalStreak, heatmapDays, weekStart)
                    },
                    combine(
                        getTodayGoalsUseCase(),
                        goalRepository.observeActiveGoals(),
                        goalRepository.observeAllGoals(),
                        displayStreakFlow(filterGoalId),
                    ) { todayGoals, activeGoals, allGoals, displayStreak ->
                        StatsOverviewExtras(todayGoals, activeGoals, allGoals, displayStreak)
                    },
                ) { base, extras ->
                    val (globalStreak, heatmapDays, weekStart) = base
                    val todayGoals = extras.todayGoals
                    val activeGoals = extras.activeGoals
                    val displayStreak = extras.displayStreak
                    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
                    val todayCompletionPercent = if (todayGoals.isEmpty()) {
                        0
                    } else {
                        val completed = todayGoals.count { item -> item.entry?.completed == true }
                        ((completed.toFloat() / todayGoals.size) * 100f).toInt()
                    }

                    _uiState.value.copy(
                        isLoading = false,
                        errorMessage = null,
                        globalStreak = globalStreak,
                        heatmapDays = heatmapDays,
                        weekStart = weekStart,
                        activeGoalsCount = activeGoals.size,
                        heatmapFilterGoals = extras.allGoals,
                        todayCompletionPercent = todayCompletionPercent,
                        periodSummaries = PeriodSummaryMapper.build(
                            days = heatmapDays,
                            today = today,
                            weekStart = weekStart,
                            currentStreak = displayStreak,
                        ),
                    )
                }
            }
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Nie udało się wczytać statystyk",
                        )
                    }
                }
                .collect { overviewState ->
                    _uiState.update { current ->
                        overviewState.copy(
                            selectedTab = current.selectedTab,
                            heatmapFilterGoalId = current.heatmapFilterGoalId,
                            goalsWithStreaks = current.goalsWithStreaks,
                            chartBarPeriod = current.chartBarPeriod,
                            showDayDetailSheet = current.showDayDetailSheet,
                            selectedDayProgress = current.selectedDayProgress,
                            dayDetailItems = current.dayDetailItems,
                            dayDetailLoading = current.dayDetailLoading,
                            periodSummaries = current.periodSummaries,
                        )
                    }
                }
        }
    }

    private fun displayStreakFlow(goalId: Long?): Flow<Int> =
        if (goalId == null) {
            statsRepository.observeGlobalStreak().map { it.currentStreak }
        } else {
            statsRepository.observeStreak(goalId).map { it.currentStreak }
        }

    private fun observePerGoalData() {
        perGoalJob?.cancel()
        perGoalJob = viewModelScope.launch {
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            val chartRangeStart = today.minus(CHART_DATA_MONTHS_BACK, DateTimeUnit.MONTH)
            val chartRange = chartRangeStart..today

            combine(
                goalRepository.observeAllGoals(),
                chartBarPeriod,
                settingsRepository.observeWeekStart(),
            ) { goals, barPeriod, weekStart ->
                Triple(goals, barPeriod, weekStart)
            }
                .flatMapLatest { (goals, barPeriod, weekStart) ->
                    if (goals.isEmpty()) {
                        flowOf(emptyList())
                    } else {
                        val goalFlows = goals.map { goal ->
                            combine(
                                statsRepository.observeStreak(goal.id),
                                getGoalChartDataUseCase(goal.id, chartRange),
                            ) { streak, entries ->
                                GoalStreakItem(
                                    goal = goal,
                                    currentStreak = streak.currentStreak,
                                    longestStreak = streak.longestStreak,
                                    charts = GoalChartMapper.build(
                                        goal = goal,
                                        entries = entries,
                                        weekStart = weekStart,
                                        today = today,
                                        barPeriod = barPeriod,
                                    ),
                                )
                            }
                        }
                        combine(goalFlows) { items -> items.toList() }
                    }
                }
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            errorMessage = error.message ?: "Nie udało się wczytać celów",
                        )
                    }
                }
                .collect { items ->
                    _uiState.update { current ->
                        current.copy(goalsWithStreaks = items)
                    }
                }
        }
    }

    companion object {
        const val HEATMAP_WEEKS = 53
        const val HEATMAP_MONTHS_BACK = 12
        private const val CHART_DATA_MONTHS_BACK = 12
    }
}

private data class StatsOverviewExtras(
    val todayGoals: List<TodayGoalItem>,
    val activeGoals: List<Goal>,
    val allGoals: List<Goal>,
    val displayStreak: Int,
)
