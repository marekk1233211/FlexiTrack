package com.example.flexitrack.ui.settings

import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.ThemeMode
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val reminderEnabled: Boolean = true,
    val reminderTime: LocalTime = LocalTime(hour = 20, minute = 0),
    val activeGoals: List<Goal> = emptyList(),
    val archivedGoals: List<Goal> = emptyList(),
    val isLoadingGoals: Boolean = true,
    val isProcessingData: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
