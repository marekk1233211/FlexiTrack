package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.model.StreakInfo
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import javax.inject.Inject

class CalculateStreakUseCase @Inject constructor() {

    /**
     * Computes streak statistics for a goal given its full entry history.
     *
     * @param goalId  The goal these entries belong to.
     * @param entries All historical entries for the goal, in any order.
     *                Only entries with [GoalEntry.completed] == true count toward the streak.
     * @param today   Reference date for the active streak (defaults to the device local date).
     */
    operator fun invoke(
        goalId: Long,
        entries: List<GoalEntry>,
        today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    ): StreakInfo {
        val completedDates = entries
            .filter { entry -> entry.completed }
            .map { entry -> entry.date }
            .toSet()

        if (completedDates.isEmpty()) {
            return StreakInfo(
                goalId = goalId,
                currentStreak = 0,
                longestStreak = 0,
                lastCompletedDate = null,
            )
        }

        val lastCompleted = completedDates.max()
        val currentStreak = calculateCurrentStreak(
            today = today,
            completedDates = completedDates,
        )
        val longestStreak = calculateLongestStreak(completedDates)

        return StreakInfo(
            goalId = goalId,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastCompletedDate = lastCompleted,
        )
    }

    /**
     * Walks backward from [today] (or yesterday when today is not completed) while each day
     * is present in [completedDates], counting consecutive completed days.
     */
    private fun calculateCurrentStreak(
        today: LocalDate,
        completedDates: Set<LocalDate>,
    ): Int {
        var streak = 0
        var day = if (today in completedDates) {
            today
        } else {
            today.minus(1, DateTimeUnit.DAY)
        }

        while (day in completedDates) {
            streak++
            day = day.minus(1, DateTimeUnit.DAY)
        }

        return streak
    }

    /**
     * Finds the maximum length of consecutive completed days across all history.
     */
    private fun calculateLongestStreak(completedDates: Set<LocalDate>): Int {
        val sortedAscending = completedDates.sorted()
        if (sortedAscending.isEmpty()) return 0

        var longest = 1
        var current = 1

        for (index in 1 until sortedAscending.size) {
            val previous = sortedAscending[index - 1]
            val expectedNext = previous.plus(1, DateTimeUnit.DAY)
            if (sortedAscending[index] == expectedNext) {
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
