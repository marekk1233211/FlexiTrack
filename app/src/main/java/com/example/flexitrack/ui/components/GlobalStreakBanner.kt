package com.example.flexitrack.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.flexitrack.core.theme.StreakGold
import com.example.flexitrack.core.theme.StreakOrange
import com.example.flexitrack.domain.model.GlobalStreakInfo

@Composable
fun GlobalStreakBanner(
    globalStreak: GlobalStreakInfo,
    modifier: Modifier = Modifier,
) {
    if (globalStreak.todayGoalsTotal == 0) return

    val streakLabel = when (globalStreak.currentStreak) {
        0 -> "Brak globalnej serii"
        1 -> "Globalna seria: 1 dzień"
        else -> "Globalna seria: ${globalStreak.currentStreak} dni"
    }

    val todayLabel = when {
        globalStreak.isTodayPerfect ->
            "Dziś ukończono wszystkie cele (${globalStreak.todayGoalsCompleted}/${globalStreak.todayGoalsTotal})"
        else ->
            "Dziś: ${globalStreak.todayGoalsCompleted}/${globalStreak.todayGoalsTotal} celów"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = StreakOrange.copy(alpha = 0.12f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "🌍 $streakLabel",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = StreakGold,
            )
            Text(
                text = todayLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            if (globalStreak.longestStreak > globalStreak.currentStreak) {
                Text(
                    text = "Rekord: ${globalStreak.longestStreak} dni",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
