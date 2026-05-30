package com.example.flexitrack.ui.today

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.core.notifications.MotivationNotificationScheduler
import com.example.flexitrack.core.timer.PersistedTimerSession
import com.example.flexitrack.core.timer.TimerService
import com.example.flexitrack.core.timer.TimerSessionStore
import com.example.flexitrack.core.timer.toGoalTimerSession
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.domain.repository.StatsRepository
import com.example.flexitrack.core.time.CurrentLocalDate
import com.example.flexitrack.domain.usecase.GetTodayGoalsUseCase
import com.example.flexitrack.domain.usecase.LogBinaryGoalUseCase
import com.example.flexitrack.domain.usecase.LogNumericProgressUseCase
import com.example.flexitrack.ui.components.TimerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import javax.inject.Inject

private fun formatTodayDateLabel(date: LocalDate): String =
    "${date.day}.${date.month.number.toString().padStart(2, '0')}.${date.year}"

@HiltViewModel
class TodayViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val getTodayGoalsUseCase: GetTodayGoalsUseCase,
    private val logBinaryGoalUseCase: LogBinaryGoalUseCase,
    private val logNumericProgressUseCase: LogNumericProgressUseCase,
    private val timerSessionStore: TimerSessionStore,
    private val statsRepository: StatsRepository,
    private val motivationNotificationScheduler: MotivationNotificationScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TodayUiState(
            isLoading = true,
            dateLabel = formatTodayDateLabel(CurrentLocalDate.today()),
        ),
    )
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null
    private var streaksJob: Job? = null
    private var timerTickerJob: Job? = null
    private var persistedGoalId: Long? = null
    private var completionSnapshot: Map<Long, Boolean> = emptyMap()
    private var skipCompletionDetection = true

    init {
        observeTodayGoals()
        observePersistedTimer()
        observeGlobalStreak()
    }

    fun onRetry() {
        observeTodayGoals()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearCelebration() {
        _uiState.update { it.copy(celebration = null) }
    }

    fun onBinaryToggle(goalId: Long) {
        runGoalAction {
            logBinaryGoalUseCase(goalId = goalId, date = today())
        }
    }

    fun onNumericIncrement(goalId: Long, step: Double) {
        if (step <= 0.0) return
        runGoalAction {
            logNumericProgressUseCase(goalId = goalId, date = today(), delta = step)
        }
    }

    fun onNumericDecrement(goalId: Long, step: Double) {
        if (step <= 0.0) return
        val current = currentValue(goalId) ?: return
        val delta = -minOf(step, current)
        if (delta == 0.0) return
        runGoalAction {
            logNumericProgressUseCase(goalId = goalId, date = today(), delta = delta)
        }
    }

    fun onNumericQuickEntryChange(goalId: Long, value: String) {
        _uiState.update { state ->
            state.copy(
                numericQuickEntry = state.numericQuickEntry + (goalId to value),
            )
        }
    }

    fun onNumericQuickEntrySubmit(goalId: Long) {
        val raw = _uiState.value.numericQuickEntry[goalId]?.trim().orEmpty()
        val targetValue = raw.replace(',', '.').toDoubleOrNull() ?: return
        val current = currentValue(goalId) ?: 0.0
        val delta = targetValue - current
        if (delta == 0.0) {
            clearNumericQuickEntry(goalId)
            return
        }
        runGoalAction(onSuccess = { clearNumericQuickEntry(goalId) }) {
            logNumericProgressUseCase(goalId = goalId, date = today(), delta = delta)
        }
    }

    fun onTimerStart(goalId: Long) {
        viewModelScope.launch {
            val goal = _uiState.value.items
                .firstOrNull { item -> item.goal.id == goalId }
                ?.goal
                ?: return@launch

            val existing = timerSessionStore.get()
            val accumulated = if (existing?.goalId == goalId) {
                existing.accumulatedSeconds
            } else {
                0L
            }

            timerSessionStore.save(
                PersistedTimerSession(
                    goalId = goalId,
                    goalName = goal.name,
                    timerState = TimerUiState.RUNNING,
                    accumulatedSeconds = accumulated,
                    segmentStartMillis = System.currentTimeMillis(),
                ),
            )
            TimerService.start(appContext)
            startTimerTicker()
        }
    }

    fun onTimerPause(goalId: Long) {
        viewModelScope.launch {
            val session = timerSessionStore.get() ?: return@launch
            if (session.goalId != goalId || session.timerState != TimerUiState.RUNNING) return@launch

            val now = System.currentTimeMillis()
            timerSessionStore.save(
                session.copy(
                    timerState = TimerUiState.PAUSED,
                    accumulatedSeconds = session.elapsedSeconds(now),
                    segmentStartMillis = null,
                ),
            )
            TimerService.sync(appContext)
            refreshTimerTicker()
        }
    }

    fun onTimerStop(goalId: Long) {
        viewModelScope.launch {
            val session = timerSessionStore.get()
            if (session?.goalId == goalId) {
                TimerService.stop(appContext)
            } else {
                _uiState.update { state ->
                    state.copy(timerSessions = state.timerSessions - goalId)
                }
                refreshTimerTicker()
            }
        }
    }

    private fun observeTodayGoals() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getTodayGoalsUseCase()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Nie udało się wczytać celów",
                        )
                    }
                }
                .collect { items ->
                    val celebration = resolveCompletionCelebration(items)
                    _uiState.update {
                        it.copy(
                            items = items,
                            isLoading = false,
                            dateLabel = formatTodayDateLabel(CurrentLocalDate.today()),
                            celebration = celebration ?: it.celebration,
                        )
                    }
                    observeStreaksForGoals(items)
                }
        }
    }

    private fun observeGlobalStreak() {
        viewModelScope.launch {
            statsRepository.observeGlobalStreak().collect { globalStreak ->
                _uiState.update { it.copy(globalStreak = globalStreak) }
                motivationNotificationScheduler.enqueueMilestoneCheck(appContext)
            }
        }
    }

    private fun observeStreaksForGoals(items: List<TodayGoalItem>) {
        streaksJob?.cancel()
        if (items.isEmpty()) {
            _uiState.update { it.copy(streaksByGoalId = emptyMap()) }
            return
        }

        streaksJob = viewModelScope.launch {
            val streakFlows = items.map { item ->
                statsRepository.observeStreak(item.goal.id).map { streak ->
                    item.goal.id to streak.currentStreak
                }
            }
            combine(streakFlows) { streakPairs ->
                streakPairs.toMap()
            }.collect { streaks ->
                _uiState.update { it.copy(streaksByGoalId = streaks) }
            }
        }
    }

    private fun observePersistedTimer() {
        viewModelScope.launch {
            timerSessionStore.sessionFlow.collect { persisted ->
                _uiState.update { state ->
                    val sessions = state.timerSessions.toMutableMap()
                    persistedGoalId?.let { previousId ->
                        if (persisted?.goalId != previousId) {
                            sessions.remove(previousId)
                        }
                    }
                    if (persisted != null) {
                        persistedGoalId = persisted.goalId
                        sessions[persisted.goalId] = persisted.toGoalTimerSession()
                    } else {
                        persistedGoalId?.let { id -> sessions.remove(id) }
                        persistedGoalId = null
                    }
                    state.copy(timerSessions = sessions)
                }
                refreshTimerTicker()
            }
        }
    }

    private fun runGoalAction(
        onSuccess: () -> Unit = {},
        block: suspend () -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            runCatching { block() }
                .onSuccess { onSuccess() }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            errorMessage = error.message ?: "Nie udało się zapisać postępu",
                        )
                    }
                }
        }
    }

    private fun currentValue(goalId: Long): Double? =
        _uiState.value.items
            .firstOrNull { item -> item.goal.id == goalId }
            ?.entry
            ?.value

    private fun clearNumericQuickEntry(goalId: Long) {
        _uiState.update { state ->
            state.copy(numericQuickEntry = state.numericQuickEntry - goalId)
        }
    }

    private fun startTimerTicker() {
        timerTickerJob?.cancel()
        timerTickerJob = viewModelScope.launch {
            while (isActive) {
                val hasRunning = _uiState.value.timerSessions.values.any { session ->
                    session.timerState == TimerUiState.RUNNING
                }
                if (!hasRunning) break
                _uiState.update { state -> state.copy(timerTick = state.timerTick + 1L) }
                delay(1_000L)
            }
        }
    }

    private fun refreshTimerTicker() {
        val hasRunning = _uiState.value.timerSessions.values.any { session ->
            session.timerState == TimerUiState.RUNNING
        }
        if (hasRunning) {
            startTimerTicker()
        } else {
            timerTickerJob?.cancel()
            timerTickerJob = null
        }
    }

    private fun today(): LocalDate = CurrentLocalDate.today()

    private fun resolveCompletionCelebration(
        items: List<TodayGoalItem>,
    ): GoalCompletionCelebration? {
        if (skipCompletionDetection) {
            skipCompletionDetection = false
            completionSnapshot = items.associate { item ->
                item.goal.id to isGoalCompleted(item)
            }
            return null
        }

        var celebration: GoalCompletionCelebration? = null
        val newSnapshot = mutableMapOf<Long, Boolean>()

        items.forEach { item ->
            val goalId = item.goal.id
            val completed = isGoalCompleted(item)
            newSnapshot[goalId] = completed

            val wasCompleted = completionSnapshot[goalId] ?: false
            if (completed && !wasCompleted && celebration == null) {
                celebration = GoalCompletionCelebration(
                    goalId = goalId,
                    goalName = item.goal.name,
                )
            }
        }

        completionSnapshot = newSnapshot
        return celebration
    }

    private fun isGoalCompleted(item: TodayGoalItem): Boolean =
        item.entry?.completed == true
}
