package com.example.flexitrack.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.flexitrack.ui.components.GlobalStreakBanner
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.ui.components.ConfettiOverlay
import com.example.flexitrack.ui.components.EmptyState
import com.example.flexitrack.ui.components.ErrorState
import com.example.flexitrack.ui.components.LoadingState
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.todayIn

@Composable
fun TodayRoute(
    onAddGoal: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(uiState.celebration) {
        if (uiState.celebration != null) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.items.isEmpty(), uiState.isLoading) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        if (uiState.isLoading || uiState.items.isEmpty()) return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearError()
    }

    TodayScreen(
        uiState = uiState,
        onAddGoal = onAddGoal,
        onRetry = viewModel::onRetry,
        snackbarHostState = snackbarHostState,
        onBinaryToggle = viewModel::onBinaryToggle,
        onNumericIncrement = viewModel::onNumericIncrement,
        onNumericDecrement = viewModel::onNumericDecrement,
        onNumericQuickEntryChange = viewModel::onNumericQuickEntryChange,
        onNumericQuickEntrySubmit = viewModel::onNumericQuickEntrySubmit,
        onTimerStart = viewModel::onTimerStart,
        onTimerPause = viewModel::onTimerPause,
        onTimerStop = viewModel::onTimerStop,
        onCelebrationFinished = viewModel::clearCelebration,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    uiState: TodayUiState,
    onAddGoal: () -> Unit,
    onRetry: () -> Unit,
    onBinaryToggle: (Long) -> Unit,
    onNumericIncrement: (Long, Double) -> Unit,
    onNumericDecrement: (Long, Double) -> Unit,
    onNumericQuickEntryChange: (Long, String) -> Unit,
    onNumericQuickEntrySubmit: (Long) -> Unit,
    onTimerStart: (Long) -> Unit,
    onTimerPause: (Long) -> Unit,
    onTimerStop: (Long) -> Unit,
    onCelebrationFinished: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val dateLabel = uiState.dateLabel.ifEmpty {
        rememberDefaultDateLabel()
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Dziś")
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingState(
                modifier = Modifier.padding(innerPadding),
                message = "Wczytywanie celów…",
            )
            uiState.errorMessage != null && uiState.items.isEmpty() -> ErrorState(
                title = "Nie udało się wczytać",
                message = uiState.errorMessage,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            uiState.items.isEmpty() -> EmptyState(
                title = "Brak celów na dziś",
                message = "Dodaj aktywne cele w ustawieniach, aby śledzić postęp.",
                actionLabel = "Dodaj cel",
                onAction = onAddGoal,
                modifier = Modifier.padding(innerPadding),
            )
            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                GlobalStreakBanner(
                    globalStreak = uiState.globalStreak,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                TodayGoalsContent(
                    items = uiState.items,
                    timerSessions = uiState.timerSessions,
                    timerTick = uiState.timerTick,
                    streaksByGoalId = uiState.streaksByGoalId,
                    numericQuickEntry = uiState.numericQuickEntry,
                    onBinaryToggle = onBinaryToggle,
                    onNumericIncrement = onNumericIncrement,
                    onNumericDecrement = onNumericDecrement,
                    onNumericQuickEntryChange = onNumericQuickEntryChange,
                    onNumericQuickEntrySubmit = onNumericQuickEntrySubmit,
                    onTimerStart = onTimerStart,
                    onTimerPause = onTimerPause,
                    onTimerStop = onTimerStop,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                )
            }
        }
    }

        uiState.celebration?.let {
            ConfettiOverlay(
                visible = true,
                onFinished = onCelebrationFinished,
            )
        }
    }
}

@Composable
private fun rememberDefaultDateLabel(): String {
    val today = remember {
        Clock.System.todayIn(TimeZone.currentSystemDefault())
    }
    return remember(today) {
        "${today.day}.${today.month.number.toString().padStart(2, '0')}.${today.year}"
    }
}

