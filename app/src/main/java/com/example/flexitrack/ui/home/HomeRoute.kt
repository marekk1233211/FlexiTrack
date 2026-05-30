package com.example.flexitrack.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.SnackbarHostState
import com.example.flexitrack.ui.today.TodayViewModel

@Composable
fun HomeRoute(
    onAddGoal: () -> Unit,
    onCustomizeHome: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    todayViewModel: TodayViewModel = hiltViewModel(),
) {
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val todayState by todayViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(todayState.celebration) {
        if (todayState.celebration != null) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        }
    }

    LaunchedEffect(todayState.errorMessage, todayState.items.isEmpty(), todayState.isLoading) {
        val message = todayState.errorMessage ?: return@LaunchedEffect
        if (todayState.isLoading || todayState.items.isEmpty()) return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        todayViewModel.clearError()
    }

    HomeScreen(
        homeState = homeState,
        todayState = todayState,
        heatmapWeeks = homeViewModel.heatmapWeeks(),
        onAddGoal = onAddGoal,
        onCustomizeHome = onCustomizeHome,
        snackbarHostState = snackbarHostState,
        onCelebrationFinished = todayViewModel::clearCelebration,
    )
}
