package com.example.flexitrack.domain.usecase

import com.example.flexitrack.domain.model.GoalEntry
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculateStreakUseCaseTest {

    private val useCase = CalculateStreakUseCase()
    private val goalId = 42L
    private val today = LocalDate(2026, 5, 28)

    @Test
    fun emptyHistory_returnsZeroStreaks() {
        val result = useCase(goalId = goalId, entries = emptyList(), today = today)

        assertEquals(0, result.currentStreak)
        assertEquals(0, result.longestStreak)
        assertNull(result.lastCompletedDate)
    }

    @Test
    fun onlyIncompleteEntries_returnsZeroStreaks() {
        val entries = listOf(
            entry(date = today, completed = false),
            entry(date = today.minusDays(1), completed = false),
        )

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(0, result.currentStreak)
        assertEquals(0, result.longestStreak)
        assertNull(result.lastCompletedDate)
    }

    @Test
    fun completedTodayOnly_currentStreakIsOne() {
        val entries = listOf(entry(date = today, completed = true))

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(1, result.currentStreak)
        assertEquals(1, result.longestStreak)
        assertEquals(today, result.lastCompletedDate)
    }

    @Test
    fun consecutiveThreeDaysEndingToday_currentStreakIsThree() {
        val entries = listOf(
            entry(date = today, completed = true),
            entry(date = today.minusDays(1), completed = true),
            entry(date = today.minusDays(2), completed = true),
        )

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(3, result.currentStreak)
        assertEquals(3, result.longestStreak)
    }

    @Test
    fun consecutiveEndingYesterdayWithoutToday_currentStreakIsTwo() {
        val entries = listOf(
            entry(date = today.minusDays(1), completed = true),
            entry(date = today.minusDays(2), completed = true),
        )

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(2, result.currentStreak)
        assertEquals(2, result.longestStreak)
    }

    @Test
    fun gapYesterdayBreaksActiveStreak_currentStreakIsZero() {
        val entries = listOf(
            entry(date = today.minusDays(2), completed = true),
            entry(date = today.minusDays(3), completed = true),
        )

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(0, result.currentStreak)
        assertEquals(2, result.longestStreak)
    }

    @Test
    fun twoSeparateSequences_longestStreakUsesMaximum() {
        val entries = listOf(
            entry(date = LocalDate(2026, 5, 1), completed = true),
            entry(date = LocalDate(2026, 5, 2), completed = true),
            entry(date = LocalDate(2026, 5, 3), completed = true),
            entry(date = LocalDate(2026, 5, 4), completed = true),
            entry(date = LocalDate(2026, 5, 20), completed = true),
            entry(date = LocalDate(2026, 5, 21), completed = true),
        )

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(0, result.currentStreak)
        assertEquals(4, result.longestStreak)
        assertEquals(LocalDate(2026, 5, 21), result.lastCompletedDate)
    }

    @Test
    fun duplicateEntriesOnSameDay_countedOnceForStreak() {
        val entries = listOf(
            entry(date = today, completed = true),
            entry(date = today, completed = true, id = 2L),
        )

        val result = useCase(goalId = goalId, entries = entries, today = today)

        assertEquals(1, result.currentStreak)
        assertEquals(1, result.longestStreak)
    }

    private fun entry(
        date: LocalDate,
        completed: Boolean,
        id: Long = 1L,
    ): GoalEntry = GoalEntry(
        id = id,
        goalId = goalId,
        date = date,
        value = if (completed) 1.0 else 0.0,
        completed = completed,
        updatedAt = Instant.fromEpochMilliseconds(0),
    )

    private fun LocalDate.minusDays(days: Int): LocalDate {
        var result = this
        repeat(days) {
            result = result.minus(DateTimeUnit.DAY)
        }
        return result
    }
}
