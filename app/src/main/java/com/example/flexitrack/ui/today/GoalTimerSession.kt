package com.example.flexitrack.ui.today

import com.example.flexitrack.ui.components.TimerUiState

data class GoalTimerSession(
    val timerState: TimerUiState = TimerUiState.IDLE,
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
