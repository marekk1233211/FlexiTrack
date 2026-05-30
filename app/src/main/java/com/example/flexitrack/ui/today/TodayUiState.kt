package com.example.flexitrack.ui.today

import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.TodayGoalItem

data class GoalCompletionCelebration(
    val goalId: Long,
    val goalName: String,
)

data class TodayUiState(
    val items: List<TodayGoalItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dateLabel: String = "",
    val timerSessions: Map<Long, GoalTimerSession> = emptyMap(),
    val numericQuickEntry: Map<Long, String> = emptyMap(),
    val timerTick: Long = 0L,
    val celebration: GoalCompletionCelebration? = null,
    val streaksByGoalId: Map<Long, Int> = emptyMap(),
    val globalStreak: GlobalStreakInfo = GlobalStreakInfo(
        currentStreak = 0,
        longestStreak = 0,
        lastPerfectDate = null,
        todayGoalsCompleted = 0,
        todayGoalsTotal = 0,
    ),
)
