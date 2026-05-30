package com.example.flexitrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.flexitrack.core.theme.GoalTimerColor

enum class TimerUiState {
    IDLE,
    RUNNING,
    PAUSED,
}

@Composable
fun TimerTile(
    title: String,
    currentSeconds: Double,
    targetSeconds: Double,
    timerState: TimerUiState,
    sessionElapsedSeconds: Long,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = GoalTimerColor,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            GoalProgressBar(
                current = currentSeconds,
                target = targetSeconds,
                unit = "s",
                progressColor = accentColor,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            if (timerState != TimerUiState.IDLE) {
                Text(
                    text = "Session: ${formatDuration(sessionElapsedSeconds)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (timerState) {
                    TimerUiState.IDLE, TimerUiState.PAUSED -> {
                        Button(
                            onClick = onStart,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = if (timerState == TimerUiState.PAUSED) "Resume" else "Start")
                        }
                    }
                    TimerUiState.RUNNING -> {
                        OutlinedButton(
                            onClick = onPause,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = "Pause")
                        }
                    }
                }
                if (timerState != TimerUiState.IDLE) {
                    OutlinedButton(
                        onClick = onStop,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = "Stop")
                    }
                }
            }
        }
    }
}

fun formatDuration(totalSeconds: Long): String {
    val hours   = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return when {
        hours > 0   -> "%d:%02d:%02d".format(hours, minutes, seconds)
        minutes > 0 -> "%d:%02d".format(minutes, seconds)
        else        -> "0:%02d".format(seconds)
    }
}
