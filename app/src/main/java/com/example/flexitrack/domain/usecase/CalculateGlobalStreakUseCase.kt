package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import javax.inject.Inject

class CalculateGlobalStreakUseCase @Inject constructor() {

    operator fun invoke(
        dailyProgress: List<DayProgress>,
        today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    ): GlobalStreakInfo {
        val todayProgress = dailyProgress.firstOrNull { progress -> progress.date == today }
        val perfectDates = dailyProgress
            .filter { progress -> progress.isPerfectDay() }
            .map { progress -> progress.date }
            .toSet()

        if (perfectDates.isEmpty()) {
            return GlobalStreakInfo(
                currentStreak = 0,
                longestStreak = 0,
                lastPerfectDate = null,
                todayGoalsCompleted = todayProgress?.goalsCompleted ?: 0,
                todayGoalsTotal = todayProgress?.goalsTotal ?: 0,
            )
        }

        return GlobalStreakInfo(
            currentStreak = calculateCurrentStreak(today, perfectDates),
            longestStreak = calculateLongestStreak(perfectDates),
            lastPerfectDate = perfectDates.max(),
            todayGoalsCompleted = todayProgress?.goalsCompleted ?: 0,
            todayGoalsTotal = todayProgress?.goalsTotal ?: 0,
        )
    }

    private fun DayProgress.isPerfectDay(): Boolean =
        goalsTotal > 0 && goalsCompleted == goalsTotal

    private fun calculateCurrentStreak(
        today: LocalDate,
        perfectDates: Set<LocalDate>,
    ): Int {
        var streak = 0
        var day = if (today in perfectDates) {
            today
        } else {
            today.minus(1, DateTimeUnit.DAY)
        }

        while (day in perfectDates) {
            streak++
            day = day.minus(1, DateTimeUnit.DAY)
        }

        return streak
    }

    private fun calculateLongestStreak(perfectDates: Set<LocalDate>): Int {
        val sortedAscending = perfectDates.sorted()
        if (sortedAscending.isEmpty()) return 0

        var longest = 1
        var current = 1

        for (index in 1 until sortedAscending.size) {
            val expected = sortedAscending[index - 1].plus(1, DateTimeUnit.DAY)
            if (sortedAscending[index] == expected) {
                current++
                if (current > longest) {
                    longest = current
                }
            } else {
                current = 1
            }
        }

        return longest
    }
}
