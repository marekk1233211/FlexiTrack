package com.example.flexitrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.flexitrack.core.theme.StreakGold
import com.example.flexitrack.core.theme.StreakOrange

@Composable
fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier,
) {
    val label = when (streakDays) {
        0    -> "Brak serii"
        1    -> "1 dzień"
        else -> "$streakDays dni"
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(StreakOrange.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "🔥",
            modifier = Modifier.padding(end = 4.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = StreakGold,
        )
    }
}
