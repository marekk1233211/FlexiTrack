package com.example.flexitrack.ui.customize

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.core.util.moveItem
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.ui.stats.GoalStreakItem
import com.example.flexitrack.domain.model.HeatmapMonthsOption
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import com.example.flexitrack.domain.repository.StatsRepository
import com.example.flexitrack.domain.usecase.GetHeatmapDataUseCase
import com.example.flexitrack.domain.usecase.GetTodayGoalsUseCase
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
class CustomizeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val goalRepository: GoalRepository,
    private val statsRepository: StatsRepository,
    private val getHeatmapDataUseCase: GetHeatmapDataUseCase,
    private val getTodayGoalsUseCase: GetTodayGoalsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomizeUiState())
    val uiState: StateFlow<CustomizeUiState> = _uiState.asStateFlow()

    private val heatmapMonthsSelection = MutableStateFlow(HeatmapMonthsOption.THREE)

    init {
        observeCustomization()
        observePreviewData()
    }

    fun onWidgetToggled(widget: HomeWidget, enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                widgetItems = state.widgetItems.map { item ->
                    if (item.widget == widget) item.copy(enabled = enabled) else item
                },
            )
        }
        persistWidgetConfiguration()
    }

    fun onWidgetReordered(fromIndex: Int, toIndex: Int) {
        val items = _uiState.value.widgetItems
        if (fromIndex !in items.indices || toIndex !in items.indices) return
        _uiState.update { state ->
            state.copy(
                widgetItems = CustomizeWidgetItems.moveItem(
                    items = items,
                    fromIndex = fromIndex,
                    toIndex = toIndex,
                ),
            )
        }
        persistWidgetConfiguration()
    }

    fun onGoalReordered(fromIndex: Int, toIndex: Int) {
        val goals = _uiState.value.activeGoals
        if (fromIndex !in goals.indices || toIndex !in goals.indices) return
        val reordered = goals.moveItem(fromIndex, toIndex)
        _uiState.update { it.copy(activeGoals = reordered) }
        viewModelScope.launch {
            runCatching { goalRepository.reorder(reordered.map(Goal::id)) }
        }
    }

    fun onPresetSelected(layout: HomeLayout) {
        viewModelScope.launch {
            settingsRepository.setHomeLayout(layout)
        }
    }

    fun onHeatmapMonthsSelected(option: HeatmapMonthsOption) {
        heatmapMonthsSelection.value = option
        _uiState.update { it.copy(heatmapMonths = option) }
        viewModelScope.launch {
            settingsRepository.setHeatmapMonthsBack(option.months)
        }
    }

    fun previewHeatmapWeeks(): Int {
        val months = _uiState.value.heatmapMonths.months
        return (months * 5).coerceIn(4, 53)
    }

    private fun observeCustomization() {
        viewModelScope.launch {
            combine(
                settingsRepository.observeWidgetOrder(),
                settingsRepository.observeHeatmapMonthsBack(),
                settingsRepository.observeWeekStart(),
                settingsRepository.observeHomeLayout(),
                goalRepository.observeActiveGoals(),
            ) { widgetOrder, heatmapMonths, weekStart, homeLayout, activeGoals ->
                WidgetCustomizationSnapshot(
                    widgetOrder = widgetOrder,
                    heatmapMonths = heatmapMonths,
                    weekStart = weekStart,
                    homeLayout = homeLayout,
                    activeGoals = activeGoals,
                )
            }.collect { snapshot ->
                val monthsOption = HeatmapMonthsOption.fromMonths(snapshot.heatmapMonths)
                heatmapMonthsSelection.value = monthsOption
                _uiState.update { state ->
                    state.copy(
                        selectedLayout = snapshot.homeLayout,
                        widgetItems = CustomizeWidgetItems.fromSavedOrder(snapshot.widgetOrder),
                        activeGoals = snapshot.activeGoals,
                        heatmapMonths = monthsOption,
                        weekStart = snapshot.weekStart,
                    )
                }
            }
        }
    }

    private fun observePreviewData() {
        viewModelScope.launch {
            heatmapMonthsSelection.flatMapLatest { monthsOption ->
                combine(
                    getTodayGoalsUseCase(),
                    getHeatmapDataUseCase(monthsBack = monthsOption.months),
                    settingsRepository.observeWeekStart(),
                    statsRepository.observeGlobalStreak(),
                    goalRepository.observeActiveGoals(),
                ) { todayGoals, heatmapDays, weekStart, globalStreak, activeGoals ->
                    PreviewSnapshot(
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
                    combine(streakFlows) { streakItems ->
                        snapshot to streakItems.toList()
                    }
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
                        isLoadingPreview = false,
                        previewTodayGoals = snapshot.todayGoals,
                        previewHeatmapDays = snapshot.heatmapDays,
                        previewGlobalStreak = snapshot.globalStreak,
                        previewGoalsWithStreaks = goalsWithStreaks,
                        previewTodayCompletionPercent = todayPercent,
                        previewWeekAveragePercent = weekAverage,
                        weekStart = snapshot.weekStart,
                    )
                }
            }
        }
    }

    private fun persistWidgetConfiguration() {
        viewModelScope.launch {
            settingsRepository.setHomeLayout(HomeLayout.CUSTOM)
            settingsRepository.setWidgetOrder(
                CustomizeWidgetItems.enabledWidgets(_uiState.value.widgetItems),
            )
        }
    }

    private data class WidgetCustomizationSnapshot(
        val widgetOrder: List<HomeWidget>,
        val heatmapMonths: Int,
        val weekStart: DayOfWeek,
        val homeLayout: HomeLayout,
        val activeGoals: List<Goal>,
    )

    private data class PreviewSnapshot(
        val todayGoals: List<TodayGoalItem>,
        val heatmapDays: List<DayProgress>,
        val weekStart: DayOfWeek,
        val globalStreak: GlobalStreakInfo,
        val activeGoals: List<Goal>,
    )
}
