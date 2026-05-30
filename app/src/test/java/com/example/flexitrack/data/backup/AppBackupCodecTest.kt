package com.example.flexitrack.data.backup

import com.example.flexitrack.domain.model.AppBackup
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.model.GoalType
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class AppBackupCodecTest {

    private val sampleBackup = AppBackup(
        version = AppBackupCodec.CURRENT_VERSION,
        goals = listOf(
            Goal(
                id = 1L,
                name = "Woda",
                type = GoalType.NUMERIC,
                unit = "ml",
                targetValue = 2000.0,
                icon = "💧",
                colorHex = "#4FC3F7",
                createdAt = LocalDate(2026, 1, 1),
                archived = false,
                sortOrder = 0,
            ),
        ),
        entries = listOf(
            GoalEntry(
                id = 10L,
                goalId = 1L,
                date = LocalDate(2026, 5, 28),
                value = 500.0,
                completed = false,
                updatedAt = Instant.parse("2026-05-28T08:00:00Z"),
            ),
        ),
    )

    @Test
    fun `json round trip preserves backup`() {
        val json = AppBackupCodec.toJson(sampleBackup)
        val restored = AppBackupCodec.fromJson(json)
        assertEquals(sampleBackup, restored)
    }

    @Test
    fun `csv round trip preserves backup`() {
        val csv = AppBackupCodec.toCsv(sampleBackup)
        val restored = AppBackupCodec.fromCsv(csv)
        assertEquals(sampleBackup, restored)
    }
}
