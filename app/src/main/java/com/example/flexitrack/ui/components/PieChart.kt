package com.example.flexitrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PieChart(
    completedFraction: Float,
    modifier: Modifier = Modifier,
    completedColor: Color = MaterialTheme.colorScheme.primary,
    remainingColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    val fraction = completedFraction.coerceIn(0f, 1f)

    Canvas(modifier = modifier.size(120.dp)) {
        drawArc(
            color = remainingColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = true,
        )
        if (fraction > 0f) {
            drawArc(
                color = completedColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = true,
            )
        }
    }
}
