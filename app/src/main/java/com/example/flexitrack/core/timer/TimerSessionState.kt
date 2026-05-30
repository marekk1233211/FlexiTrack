package com.example.flexitrack.core.timer

import com.example.flexitrack.ui.components.TimerUiState
import com.example.flexitrack.ui.today.GoalTimerSession

data class PersistedTimerSession(
    val goalId: Long,
    val goalName: String,
    val timerState: TimerUiState,
    val accumulatedSeconds: Long = 0L,
    val segmentStartMillis: Long? = null,
) {
    fun elapsedSeconds(nowMillis: Long = System.currentTimeMillis()): Long {
        val segmentSeconds = if (timerState == TimerUiState.RUNNING && segmentStartMillis != null) {
            ((nowMillis - segmentStartMillis) / 1000L).coerceAtLeast(0L)
        } else {
            0L
        }
        return accumulatedSeconds + segmentSeconds
    }
}

fun PersistedTimerSession.toGoalTimerSession(): GoalTimerSession =
    GoalTimerSession(
        timerState = timerState,
        accumulatedSeconds = accumulatedSeconds,
        segmentStartMillis = segmentStartMillis,
    )
