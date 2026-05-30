package com.example.flexitrack.data.backup

import com.example.flexitrack.domain.model.AppFullBackup
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.SettingsBackupSnapshot
import com.example.flexitrack.domain.model.ThemeMode
import kotlin.time.Instant
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class AppFullBackupCodecTest {

    private val sampleFullBackup = AppFullBackup(
        version = AppFullBackupCodec.FULL_BACKUP_VERSION,
        settings = SettingsBackupSnapshot(
            themeMode = ThemeMode.DARK,
            dynamicColor = false,
            weekStart = DayOfWeek.SUNDAY,
            reminderEnabled = true,
            reminderTime = LocalTime(hour = 21, minute = 30),
            homeLayout = HomeLayout.HEATMAP_FOCUSED,
            widgetOrder = listOf(HomeWidget.Heatmap, HomeWidget.TodayList),
            heatmapMonthsBack = 6,
        ),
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
    fun `full backup json round trip preserves data and settings`() {
        val json = AppFullBackupCodec.toJson(sampleFullBackup)
        val restored = AppFullBackupCodec.fromJson(json)
        assertEquals(sampleFullBackup, restored)
    }
}
