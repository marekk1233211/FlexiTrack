package com.example.flexitrack.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.model.TodayGoalItem
import com.example.flexitrack.ui.components.LoadingState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapDayDetailSheet(
    visible: Boolean,
    day: DayProgress?,
    items: List<TodayGoalItem>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
) {
    if (!visible || day == null) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = formatDayTitle(day.date),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${day.goalsCompleted} / ${day.goalsTotal} celów ukończonych" +
                    " (${(day.completionRatio * 100).toInt()}%)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            )

            when {
                isLoading -> LoadingState(message = "Wczytywanie celów…")
                items.isEmpty() -> Text(
                    text = "Brak aktywnych celów dla tego dnia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    items(items, key = { item -> item.goal.id }) { item ->
                        DayGoalDetailRow(item = item)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun DayGoalDetailRow(
    item: TodayGoalItem,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${item.goal.icon.orEmpty().ifEmpty { "🎯" }}  ${item.goal.name}",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = formatDayGoalStatus(item),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Text(
            text = if (item.entry?.completed == true) "✓" else "—",
            style = MaterialTheme.typography.titleLarge,
            color = if (item.entry?.completed == true) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

private fun formatDayTitle(date: LocalDate): String =
    "${date.day}.${date.month.number}.${date.year}"

private fun formatDayGoalStatus(item: TodayGoalItem): String {
    val entry = item.entry ?: return "Brak wpisu"
    if (entry.completed) return "Ukończono"
    val target = item.goal.targetValue
    return when (item.goal.type) {
        GoalType.BINARY -> "Nieukończone"
        GoalType.NUMERIC,
        GoalType.TIMER -> {
            val percent = if (target != null && target > 0) {
                ((entry.value / target) * 100).toInt().coerceIn(0, 99)
            } else {
                0
            }
            "W toku ($percent%)"
        }
    }
}
