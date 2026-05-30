package com.example.flexitrack.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.ui.components.BinaryCheckTile
import com.example.flexitrack.ui.components.NumericIncrementTile
import com.example.flexitrack.ui.components.StreakBadge
import com.example.flexitrack.ui.components.TimerTile

@Composable
fun TodayGoalsContent(
    items: List<TodayGoalItem>,
    timerSessions: Map<Long, GoalTimerSession>,
    timerTick: Long,
    streaksByGoalId: Map<Long, Int>,
    numericQuickEntry: Map<Long, String>,
    onBinaryToggle: (Long) -> Unit,
    onNumericIncrement: (Long, Double) -> Unit,
    onNumericDecrement: (Long, Double) -> Unit,
    onNumericQuickEntryChange: (Long, String) -> Unit,
    onNumericQuickEntrySubmit: (Long) -> Unit,
    onTimerStart: (Long) -> Unit,
    onTimerPause: (Long) -> Unit,
    onTimerStop: (Long) -> Unit,
    modifier: Modifier = Modifier,
    nestedInParentList: Boolean = false,
) {
    if (nestedInParentList) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items.forEach { item ->
                key(item.goal.id) {
                    TodayGoalRow(
                        item = item,
                        timerSessions = timerSessions,
                        timerTick = timerTick,
                        streaksByGoalId = streaksByGoalId,
                        numericQuickEntry = numericQuickEntry,
                        onBinaryToggle = onBinaryToggle,
                        onNumericIncrement = onNumericIncrement,
                        onNumericDecrement = onNumericDecrement,
                        onNumericQuickEntryChange = onNumericQuickEntryChange,
                        onNumericQuickEntrySubmit = onNumericQuickEntrySubmit,
                        onTimerStart = onTimerStart,
                        onTimerPause = onTimerPause,
                        onTimerStop = onTimerStop,
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { item -> item.goal.id }) { item ->
                TodayGoalRow(
                    item = item,
                    timerSessions = timerSessions,
                    timerTick = timerTick,
                    streaksByGoalId = streaksByGoalId,
                    numericQuickEntry = numericQuickEntry,
                    onBinaryToggle = onBinaryToggle,
                    onNumericIncrement = onNumericIncrement,
                    onNumericDecrement = onNumericDecrement,
                    onNumericQuickEntryChange = onNumericQuickEntryChange,
                    onNumericQuickEntrySubmit = onNumericQuickEntrySubmit,
                    onTimerStart = onTimerStart,
                    onTimerPause = onTimerPause,
                    onTimerStop = onTimerStop,
                )
            }
        }
    }
}

@Composable
private fun TodayGoalRow(
    item: TodayGoalItem,
    timerSessions: Map<Long, GoalTimerSession>,
    timerTick: Long,
    streaksByGoalId: Map<Long, Int>,
    numericQuickEntry: Map<Long, String>,
    onBinaryToggle: (Long) -> Unit,
    onNumericIncrement: (Long, Double) -> Unit,
    onNumericDecrement: (Long, Double) -> Unit,
    onNumericQuickEntryChange: (Long, String) -> Unit,
    onNumericQuickEntrySubmit: (Long) -> Unit,
    onTimerStart: (Long) -> Unit,
    onTimerPause: (Long) -> Unit,
    onTimerStop: (Long) -> Unit,
) {
    TodayGoalListItem(
        item = item,
        timerSession = timerSessions[item.goal.id],
        timerTick = timerTick,
        currentStreak = streaksByGoalId[item.goal.id] ?: 0,
        quickEntryValue = numericQuickEntry[item.goal.id].orEmpty(),
        onBinaryToggle = { onBinaryToggle(item.goal.id) },
        onNumericIncrement = { step -> onNumericIncrement(item.goal.id, step) },
        onNumericDecrement = { step -> onNumericDecrement(item.goal.id, step) },
        onQuickEntryChange = { value -> onNumericQuickEntryChange(item.goal.id, value) },
        onQuickEntrySubmit = { onNumericQuickEntrySubmit(item.goal.id) },
        onTimerStart = { onTimerStart(item.goal.id) },
        onTimerPause = { onTimerPause(item.goal.id) },
        onTimerStop = { onTimerStop(item.goal.id) },
    )
}

@Composable
private fun TodayGoalListItem(
    item: TodayGoalItem,
    timerSession: GoalTimerSession?,
    timerTick: Long,
    currentStreak: Int,
    quickEntryValue: String,
    onBinaryToggle: () -> Unit,
    onNumericIncrement: (Double) -> Unit,
    onNumericDecrement: (Double) -> Unit,
    onQuickEntryChange: (String) -> Unit,
    onQuickEntrySubmit: () -> Unit,
    onTimerStart: () -> Unit,
    onTimerPause: () -> Unit,
    onTimerStop: () -> Unit,
) {
    val goal = item.goal
    val currentValue = item.entry?.value ?: 0.0
    val accentColor = goalAccentColor(goal)
    val title = goalDisplayTitle(goal)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            StreakBadge(streakDays = currentStreak)
        }

        when (goal.type) {
            GoalType.BINARY -> {
                BinaryCheckTile(
                    title = title,
                    checked = currentValue >= 1.0 || item.entry?.completed == true,
                    onToggle = onBinaryToggle,
                    accentColor = accentColor,
                )
            }
            GoalType.NUMERIC -> {
                val target = goal.targetValue ?: 1.0
                val step = defaultNumericStep(goal)
                NumericIncrementTile(
                    title = title,
                    current = currentValue,
                    target = target,
                    unit = goal.unit,
                    step = step,
                    onIncrement = { onNumericIncrement(step) },
                    onDecrement = { onNumericDecrement(step) },
                    quickEntryValue = quickEntryValue,
                    onQuickEntryChange = onQuickEntryChange,
                    onQuickEntrySubmit = onQuickEntrySubmit,
                    accentColor = accentColor,
                )
            }
            GoalType.TIMER -> {
                val targetSeconds = goal.targetValue ?: 1.0
                val session = timerSession ?: GoalTimerSession()
                key(timerTick) {
                    TimerTile(
                        title = title,
                        currentSeconds = currentValue,
                        targetSeconds = targetSeconds,
                        timerState = session.timerState,
                        sessionElapsedSeconds = session.elapsedSeconds(),
                        onStart = onTimerStart,
                        onPause = onTimerPause,
                        onStop = onTimerStop,
                        accentColor = accentColor,
                    )
                }
            }
        }
    }
}

internal fun goalDisplayTitle(goal: Goal): String {
    val icon = goal.icon?.takeIf { it.isNotBlank() } ?: "🎯"
    return "$icon  ${goal.name}"
}

internal fun goalAccentColor(goal: Goal): Color {
    goal.colorHex?.let { hex ->
        runCatching { parseColorHex(hex) }.getOrNull()?.let { return it }
    }
    return when (goal.type) {
        GoalType.BINARY  -> com.example.flexitrack.core.theme.GoalBinaryColor
        GoalType.NUMERIC -> com.example.flexitrack.core.theme.GoalNumericColor
        GoalType.TIMER   -> com.example.flexitrack.core.theme.GoalTimerColor
    }
}

private fun parseColorHex(hex: String): Color {
    val normalized = hex.removePrefix("#")
    val argb = when (normalized.length) {
        6 -> "FF$normalized"
        8 -> normalized
        else -> error("Invalid color hex: $hex")
    }
    return Color(argb.toLong(16).toInt())
}
