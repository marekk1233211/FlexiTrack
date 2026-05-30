package com.example.flexitrack.ui.stats

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.ui.components.CompletionPeriodItem
import com.example.flexitrack.ui.components.CompletionPeriodLabels
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

object GoalChartMapper {

    private const val LINE_CHART_DAYS = 30
    private const val PIE_PERIOD_DAYS = 30
    private const val WEEKLY_BAR_COUNT = 8
    private const val MONTHLY_BAR_COUNT = 6

    fun build(
        goal: Goal,
        entries: List<GoalEntry>,
        weekStart: DayOfWeek,
        today: LocalDate,
        barPeriod: ChartBarPeriod,
    ): GoalChartsUiData {
        val entryByDate = entries.associateBy { it.date }
        val lineValues = buildLineValues(goal, entryByDate, today)
        val completionPeriods = when (barPeriod) {
            ChartBarPeriod.WEEKLY -> buildWeeklyCompletionPeriods(entryByDate, today, weekStart)
            ChartBarPeriod.MONTHLY -> buildMonthlyCompletionPeriods(entryByDate, today)
        }
        val (completedPercent, incompletePercent) = buildPiePercents(entryByDate, today)

        val hasChartData = lineValues.any { it > 0f } ||
            completionPeriods.any { it.completionRatio > 0f } ||
            completedPercent > 0f

        return GoalChartsUiData(
            lineValues = lineValues,
            showLineChart = goal.type == GoalType.NUMERIC || goal.type == GoalType.TIMER,
            completionPeriods = completionPeriods,
            completedDaysPercent = completedPercent,
            incompleteDaysPercent = incompletePercent,
            hasChartData = hasChartData,
        )
    }

    fun buildWeeklyCompletionPeriodsFromDayProgress(
        days: List<DayProgress>,
        today: LocalDate,
        weekStart: DayOfWeek,
        weekCount: Int = 4,
    ): List<CompletionPeriodItem> {
        val lastWeekStart = alignToWeekStart(today, weekStart)
        return (0 until weekCount).map { weekIndex ->
            val weekStartDate = lastWeekStart.minus(weekIndex * 7, DateTimeUnit.DAY)
            val weekEndDate = weekStartDate.plus(6, DateTimeUnit.DAY)
            val weekDays = days.filter { day -> day.date in weekStartDate..weekEndDate }
            val ratio = if (weekDays.isEmpty()) {
                0f
            } else {
                weekDays.map(DayProgress::completionRatio).average().toFloat()
            }
            CompletionPeriodItem(
                label = CompletionPeriodLabels.weekRange(weekStartDate, weekEndDate),
                completionRatio = ratio,
            )
        }.reversed()
    }

    private fun buildLineValues(
        goal: Goal,
        entryByDate: Map<LocalDate, GoalEntry>,
        today: LocalDate,
    ): List<Float> {
        if (goal.type != GoalType.NUMERIC && goal.type != GoalType.TIMER) {
            return emptyList()
        }
        val start = today.minus(LINE_CHART_DAYS - 1, DateTimeUnit.DAY)
        return datesInRange(start..today).map { date ->
            entryByDate[date]?.value?.toFloat() ?: 0f
        }
    }

    private fun buildWeeklyCompletionPeriods(
        entryByDate: Map<LocalDate, GoalEntry>,
        today: LocalDate,
        weekStart: DayOfWeek,
    ): List<CompletionPeriodItem> {
        val lastWeekStart = alignToWeekStart(today, weekStart)
        return (0 until WEEKLY_BAR_COUNT).map { weekIndex ->
            val weekStartDate = lastWeekStart.minus(weekIndex * 7, DateTimeUnit.DAY)
            val weekEndDate = weekStartDate.plus(6, DateTimeUnit.DAY)
            CompletionPeriodItem(
                label = CompletionPeriodLabels.weekRange(weekStartDate, weekEndDate),
                completionRatio = averageCompletionRate(entryByDate, weekStartDate..weekEndDate),
            )
        }.reversed()
    }

    private fun buildMonthlyCompletionPeriods(
        entryByDate: Map<LocalDate, GoalEntry>,
        today: LocalDate,
    ): List<CompletionPeriodItem> {
        val start = today.minus(MONTHLY_BAR_COUNT - 1, DateTimeUnit.MONTH)
        val daysByMonth = datesInRange(start..today)
            .groupBy { date -> date.year to date.month.number }

        return daysByMonth.entries
            .sortedWith(compareBy({ it.key.first }, { it.key.second }))
            .map { (key, dates) ->
                val rangeStart = dates.first()
                CompletionPeriodItem(
                    label = CompletionPeriodLabels.monthYear(rangeStart.month, key.first),
                    completionRatio = averageCompletionRate(
                        entryByDate,
                        dates.first()..dates.last(),
                    ),
                )
            }
    }

    private fun buildPiePercents(
        entryByDate: Map<LocalDate, GoalEntry>,
        today: LocalDate,
    ): Pair<Float, Float> {
        val start = today.minus(PIE_PERIOD_DAYS - 1, DateTimeUnit.DAY)
        val days = datesInRange(start..today)
        if (days.isEmpty()) return 0f to 100f

        val completedCount = days.count { date -> entryByDate[date]?.completed == true }
        val completedPercent = (completedCount.toFloat() / days.size) * 100f
        val incompletePercent = (100f - completedPercent).coerceIn(0f, 100f)
        return completedPercent to incompletePercent
    }

    private fun averageCompletionRate(
        entryByDate: Map<LocalDate, GoalEntry>,
        range: ClosedRange<LocalDate>,
    ): Float {
        val days = datesInRange(range)
        if (days.isEmpty()) return 0f
        val sum = days.sumOf { date ->
            if (entryByDate[date]?.completed == true) 1.0 else 0.0
        }
        return (sum / days.size).toFloat()
    }

    private fun datesInRange(range: ClosedRange<LocalDate>): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        var current = range.start
        while (current <= range.endInclusive) {
            dates.add(current)
            current = current.plus(1, DateTimeUnit.DAY)
        }
        return dates
    }

    private fun alignToWeekStart(date: LocalDate, weekStart: DayOfWeek): LocalDate {
        val daysFromWeekStart = (date.dayOfWeek.ordinal - weekStart.ordinal + 7) % 7
        return date.minus(daysFromWeekStart, DateTimeUnit.DAY)
    }
}
