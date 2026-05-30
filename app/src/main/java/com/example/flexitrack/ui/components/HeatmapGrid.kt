package com.example.flexitrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flexitrack.core.theme.HeatmapLevel1Dark
import com.example.flexitrack.core.theme.HeatmapLevel1Light
import com.example.flexitrack.core.theme.HeatmapLevel2Dark
import com.example.flexitrack.core.theme.HeatmapLevel2Light
import com.example.flexitrack.core.theme.HeatmapLevel3Dark
import com.example.flexitrack.core.theme.HeatmapLevel3Light
import com.example.flexitrack.core.theme.HeatmapLevel4Dark
import com.example.flexitrack.core.theme.HeatmapLevel4Light
import com.example.flexitrack.core.theme.HeatmapLevel5Dark
import com.example.flexitrack.core.theme.HeatmapLevel5Light
import com.example.flexitrack.core.theme.HeatmapNoneDark
import com.example.flexitrack.core.theme.HeatmapNoneLight
import com.example.flexitrack.domain.model.DayProgress
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

@Composable
fun HeatmapGrid(
    days: List<DayProgress>,
    weeks: Int = 53,
    weekStart: DayOfWeek = DayOfWeek.MONDAY,
    cellSize: Dp = 12.dp,
    cellSpacing: Dp = 3.dp,
    onDayClick: (DayProgress) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val darkTheme = isSystemInDarkTheme()
    val progressByDate = remember(days) { days.associateBy { it.date } }
    val endDate = remember(days) {
        days.maxOfOrNull { it.date } ?: LocalDate(1970, 1, 1)
    }
    val grid = remember(days, weeks, weekStart, endDate) {
        buildHeatmapGrid(
            progressByDate = progressByDate,
            endDate        = endDate,
            weeks          = weeks,
            weekStart      = weekStart,
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(cellSpacing),
    ) {
        grid.forEach { weekColumn ->
            Column(verticalArrangement = Arrangement.spacedBy(cellSpacing)) {
                weekColumn.forEach { day ->
                    val ratio = day?.completionRatio ?: 0f
                    val color = heatmapColorForRatio(ratio, darkTheme)
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .clip(RoundedCornerShape(2.dp))
                            .background(color)
                            .then(
                                if (day != null) {
                                    Modifier.clickable { onDayClick(day) }
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
        }
    }
}

fun heatmapColorForRatio(ratio: Float, darkTheme: Boolean): Color {
    val none = if (darkTheme) HeatmapNoneDark else HeatmapNoneLight
    val l1   = if (darkTheme) HeatmapLevel1Dark else HeatmapLevel1Light
    val l2   = if (darkTheme) HeatmapLevel2Dark else HeatmapLevel2Light
    val l3   = if (darkTheme) HeatmapLevel3Dark else HeatmapLevel3Light
    val l4   = if (darkTheme) HeatmapLevel4Dark else HeatmapLevel4Light
    val l5   = if (darkTheme) HeatmapLevel5Dark else HeatmapLevel5Light

    return when {
        ratio <= 0f      -> none
        ratio <= 0.25f   -> l1
        ratio <= 0.50f   -> l2
        ratio <= 0.75f   -> l3
        ratio < 1f       -> l4
        else             -> l5
    }
}

private fun buildHeatmapGrid(
    progressByDate: Map<LocalDate, DayProgress>,
    endDate: LocalDate,
    weeks: Int,
    weekStart: DayOfWeek,
): List<List<DayProgress?>> {
    val lastWeekStart  = alignToWeekStart(endDate, weekStart)
    val firstWeekStart = lastWeekStart.minus((weeks - 1) * 7, DateTimeUnit.DAY)

    return (0 until weeks).map { weekIndex ->
        (0 until 7).map { dayIndex ->
            val date = firstWeekStart.plus(weekIndex * 7 + dayIndex, DateTimeUnit.DAY)
            progressByDate[date]
        }
    }
}

private fun alignToWeekStart(date: LocalDate, weekStart: DayOfWeek): LocalDate {
    val daysFromWeekStart = (date.dayOfWeek.ordinal - weekStart.ordinal + 7) % 7
    return date.minus(daysFromWeekStart, DateTimeUnit.DAY)
}
