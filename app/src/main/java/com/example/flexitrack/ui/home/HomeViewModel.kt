package com.example.flexitrack.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.HeatmapMonthsOption
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import com.example.flexitrack.domain.repository.StatsRepository
import com.example.flexitrack.domain.usecase.GetHeatmapDataUseCase
import com.example.flexitrack.domain.usecase.GetTodayGoalsUseCase
import com.example.flexitrack.ui.stats.GoalStreakItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val goalRepository: GoalRepository,
    private val statsRepository: StatsRepository,
    private val getHeatmapDataUseCase: GetHeatmapDataUseCase,
    private val getTodayGoalsUseCase: GetTodayGoalsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val heatmapMonthsSelection = MutableStateFlow(HeatmapMonthsOption.THREE)

    init {
        observeWidgetLayout()
        observeWidgetData()
    }

    fun heatmapWeeks(): Int {
        val months = _uiState.value.heatmapMonths.months
        return (months * 5).coerceIn(4, 53)
    }

    private fun observeWidgetLayout() {
        viewModelScope.launch {
            combine(
                settingsRepository.observeWidgetOrder(),
                settingsRepository.observeHeatmapMonthsBack(),
            ) { widgetOrder, heatmapMonths ->
                val monthsOption = HeatmapMonthsOption.fromMonths(heatmapMonths)
                heatmapMonthsSelection.value = monthsOption
                Pair(widgetOrder, monthsOption)
            }.collect { (widgetOrder, monthsOption) ->
                _uiState.update { state ->
                    state.copy(
                        widgets = widgetOrder,
                        isLoadingLayout = false,
                        heatmapMonths = monthsOption,
                    )
                }
            }
        }
    }

    private fun observeWidgetData() {
        viewModelScope.launch {
            heatmapMonthsSelection.flatMapLatest { monthsOption ->
                combine(
                    getTodayGoalsUseCase(),
                    getHeatmapDataUseCase(monthsBack = monthsOption.months),
                    settingsRepository.observeWeekStart(),
                    statsRepository.observeGlobalStreak(),
                    goalRepository.observeActiveGoals(),
                ) { todayGoals, heatmapDays, weekStart, globalStreak, activeGoals ->
                    WidgetDataSnapshot(
                        todayGoals = todayGoals,
                        heatmapDays = heatmapDays,
                        weekStart = weekStart,
                        globalStreak = globalStreak,
                        activeGoals = activeGoals,
                    )
                }
            }.flatMapLatest { snapshot ->
                if (snapshot.activeGoals.isEmpty()) {
                    flowOf(snapshot to emptyList())
                } else {
                    val streakFlows = snapshot.activeGoals.map { goal ->
                        statsRepository.observeStreak(goal.id).map { streak ->
                            GoalStreakItem(
                                goal = goal,
                                currentStreak = streak.currentStreak,
                                longestStreak = streak.longestStreak,
                            )
                        }
                    }
                    combine(streakFlows) { items -> snapshot to items.toList() }
                }
            }.collect { (snapshot, goalsWithStreaks) ->
                val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
                val weekStartDate = today.minus(6, DateTimeUnit.DAY)
                val weekDays = snapshot.heatmapDays.filter { day ->
                    day.date in weekStartDate..today
                }
                val weekAverage = if (weekDays.isEmpty()) {
                    0
                } else {
                    (weekDays.map(DayProgress::completionRatio).average() * 100)
                        .toInt()
                        .coerceIn(0, 100)
                }
                val todayPercent = if (snapshot.todayGoals.isEmpty()) {
                    0
                } else {
                    val completed = snapshot.todayGoals.count { item ->
                        item.entry?.completed == true
                    }
                    ((completed.toFloat() / snapshot.todayGoals.size) * 100f).toInt()
                }

                _uiState.update { state ->
                    state.copy(
                        isLoadingWidgetData = false,
                        heatmapDays = snapshot.heatmapDays,
                        weekStart = snapshot.weekStart,
                        globalStreak = snapshot.globalStreak,
                        goalsWithStreaks = goalsWithStreaks,
                        todayCompletionPercent = todayPercent,
                        weekAveragePercent = weekAverage,
                    )
                }
            }
        }
    }

    private data class WidgetDataSnapshot(
        val todayGoals: List<TodayGoalItem>,
        val heatmapDays: List<DayProgress>,
        val weekStart: DayOfWeek,
        val globalStreak: GlobalStreakInfo,
        val activeGoals: List<Goal>,
    )
}
