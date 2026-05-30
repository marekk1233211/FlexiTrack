package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.DayProgress
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateGlobalStreakUseCaseTest {

    private val useCase = CalculateGlobalStreakUseCase()
    private val today = LocalDate(2026, 5, 28)

    @Test
    fun noPerfectDays_returnsZeroStreak() {
        val progress = listOf(
            day(today, goalsCompleted = 1, goalsTotal = 2),
            day(today.minusDays(1), goalsCompleted = 0, goalsTotal = 2),
        )

        val result = useCase(progress, today)

        assertEquals(0, result.currentStreak)
        assertEquals(0, result.longestStreak)
        assertEquals(1, result.todayGoalsCompleted)
        assertEquals(2, result.todayGoalsTotal)
        assertFalse(result.isTodayPerfect)
    }

    @Test
    fun threeConsecutivePerfectDaysIncludingToday_currentStreakIsThree() {
        val progress = listOf(
            day(today, goalsCompleted = 2, goalsTotal = 2),
            day(today.minusDays(1), goalsCompleted = 2, goalsTotal = 2),
            day(today.minusDays(2), goalsCompleted = 2, goalsTotal = 2),
        )

        val result = useCase(progress, today)

        assertEquals(3, result.currentStreak)
        assertEquals(3, result.longestStreak)
        assertTrue(result.isTodayPerfect)
    }

    @Test
    fun perfectYesterdayWithoutToday_currentStreakIsOne() {
        val progress = listOf(
            day(today, goalsCompleted = 1, goalsTotal = 2),
            day(today.minusDays(1), goalsCompleted = 2, goalsTotal = 2),
        )

        val result = useCase(progress, today)

        assertEquals(1, result.currentStreak)
        assertEquals(1, result.longestStreak)
        assertFalse(result.isTodayPerfect)
    }

    @Test
    fun twoSeparatePerfectSequences_longestStreakIsThree() {
        val progress = listOf(
            day(LocalDate(2026, 5, 1), goalsCompleted = 1, goalsTotal = 1),
            day(LocalDate(2026, 5, 2), goalsCompleted = 1, goalsTotal = 1),
            day(LocalDate(2026, 5, 3), goalsCompleted = 1, goalsTotal = 1),
            day(LocalDate(2026, 5, 20), goalsCompleted = 1, goalsTotal = 1),
            day(LocalDate(2026, 5, 21), goalsCompleted = 1, goalsTotal = 1),
        )

        val result = useCase(progress, today)

        assertEquals(0, result.currentStreak)
        assertEquals(3, result.longestStreak)
    }

    private fun day(
        date: LocalDate,
        goalsCompleted: Int,
        goalsTotal: Int,
    ): DayProgress {
        val ratio = if (goalsTotal == 0) 0f else goalsCompleted.toFloat() / goalsTotal
        return DayProgress(
            date = date,
            completionRatio = ratio,
            goalsCompleted = goalsCompleted,
            goalsTotal = goalsTotal,
        )
    }

    private fun LocalDate.minusDays(days: Int): LocalDate {
        var result = this
        repeat(days) {
            result = result.minus(1, DateTimeUnit.DAY)
        }
        return result
    }
}
