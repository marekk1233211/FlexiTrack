package com.example.flexitrack.ui.home.widgets

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.ui.components.EmptyState
import com.example.flexitrack.ui.components.ErrorState
import com.example.flexitrack.ui.components.LoadingState
import com.example.flexitrack.ui.today.TodayGoalsContent
import com.example.flexitrack.ui.today.TodayViewModel

@Composable
fun TodayListHomeWidget(
    onAddGoal: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorMessage = uiState.errorMessage

    when {
        uiState.isLoading -> LoadingState(
            modifier = modifier.fillMaxWidth(),
            message = "Wczytywanie celów…",
        )
        errorMessage != null && uiState.items.isEmpty() -> ErrorState(
            title = "Nie udało się wczytać",
            message = errorMessage,
            onRetry = viewModel::onRetry,
            modifier = modifier.fillMaxWidth(),
        )
        uiState.items.isEmpty() -> EmptyState(
            title = "Brak celów na dziś",
            message = "Dodaj aktywne cele w ustawieniach.",
            actionLabel = "Dodaj cel",
            onAction = onAddGoal,
            modifier = modifier.fillMaxWidth(),
        )
        else -> TodayGoalsContent(
            items = uiState.items,
            timerSessions = uiState.timerSessions,
            timerTick = uiState.timerTick,
            streaksByGoalId = uiState.streaksByGoalId,
            numericQuickEntry = uiState.numericQuickEntry,
            onBinaryToggle = viewModel::onBinaryToggle,
            onNumericIncrement = viewModel::onNumericIncrement,
            onNumericDecrement = viewModel::onNumericDecrement,
            onNumericQuickEntryChange = viewModel::onNumericQuickEntryChange,
            onNumericQuickEntrySubmit = viewModel::onNumericQuickEntrySubmit,
            onTimerStart = viewModel::onTimerStart,
            onTimerPause = viewModel::onTimerPause,
            onTimerStop = viewModel::onTimerStop,
            modifier = modifier.fillMaxWidth(),
            nestedInParentList = true,
        )
    }
}
