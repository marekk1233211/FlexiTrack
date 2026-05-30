package com.example.flexitrack.ui.stats

import com.example.flexitrack.domain.model.DayProgress
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.number

object PeriodSummaryMapper {

    fun build(
        days: List<DayProgress>,
        today: LocalDate,
        weekStart: DayOfWeek,
        currentStreak: Int,
    ): StatsPeriodSummaries {
        val weekStartDate = alignToWeekStart(today, weekStart)
        val monthStartDate = LocalDate(today.year, today.month, 1)

        return StatsPeriodSummaries(
            week = buildForPeriod(
                days = days.filter { it.date in weekStartDate..today },
                currentStreak = currentStreak,
            ),
            month = buildForPeriod(
                days = days.filter { it.date in monthStartDate..today },
                currentStreak = currentStreak,
            ),
            allTime = buildForPeriod(
                days = days,
                currentStreak = currentStreak,
            ),
        )
    }

    private fun buildForPeriod(
        days: List<DayProgress>,
        currentStreak: Int,
    ): PeriodSummaryUiData {
        if (days.isEmpty()) {
            return PeriodSummaryUiData(currentStreak = currentStreak)
        }

        val averagePercent = (days.map(DayProgress::completionRatio).average() * 100)
            .toInt()
            .coerceIn(0, 100)

        val bestDay = days
            .filter { it.completionRatio > 0f }
            .maxWithOrNull(
                compareBy<DayProgress> { it.completionRatio }
                    .thenBy { it.date },
            )

        return PeriodSummaryUiData(
            averagePercent = averagePercent,
            bestDayLabel = formatBestDay(bestDay),
            currentStreak = currentStreak,
        )
    }

    private fun formatBestDay(day: DayProgress?): String {
        if (day == null) return "—"
        val percent = (day.completionRatio * 100).toInt()
        return "${day.date.day}.${day.date.month.number}.${day.date.year} ($percent%)"
    }

    private fun alignToWeekStart(date: LocalDate, weekStart: DayOfWeek): LocalDate {
        val daysFromWeekStart = (date.dayOfWeek.ordinal - weekStart.ordinal + 7) % 7
        return date.minus(daysFromWeekStart, DateTimeUnit.DAY)
    }
}
