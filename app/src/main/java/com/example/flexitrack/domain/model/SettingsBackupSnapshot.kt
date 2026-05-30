package com.example.flexitrack.domain.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

data class SettingsBackupSnapshot(
    val themeMode: ThemeMode,
    val dynamicColor: Boolean,
    val weekStart: DayOfWeek,
    val reminderEnabled: Boolean,
    val reminderTime: LocalTime,
    val homeLayout: HomeLayout,
    val widgetOrder: List<HomeWidget>,
    val heatmapMonthsBack: Int,
)
