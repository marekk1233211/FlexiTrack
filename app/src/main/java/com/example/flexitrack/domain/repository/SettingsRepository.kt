package com.example.flexitrack.domain.repository

import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.SettingsBackupSnapshot
import com.example.flexitrack.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

interface SettingsRepository {

    fun observeHomeLayout(): Flow<HomeLayout>
    suspend fun setHomeLayout(layout: HomeLayout)

    fun observeWidgetOrder(): Flow<List<HomeWidget>>
    suspend fun setWidgetOrder(order: List<HomeWidget>)

    fun observeHeatmapMonthsBack(): Flow<Int>
    suspend fun setHeatmapMonthsBack(months: Int)

    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    fun observeDynamicColor(): Flow<Boolean>
    suspend fun setDynamicColor(enabled: Boolean)

    fun observeWeekStart(): Flow<DayOfWeek>
    suspend fun setWeekStart(day: DayOfWeek)

    fun observeReminderEnabled(): Flow<Boolean>
    suspend fun setReminderEnabled(enabled: Boolean)

    fun observeReminderTime(): Flow<LocalTime>
    suspend fun setReminderTime(time: LocalTime)

    suspend fun resetToDefaults()

    suspend fun applyBackupSnapshot(snapshot: SettingsBackupSnapshot)
}
