package com.example.flexitrack.data.repository

import com.example.flexitrack.data.preferences.SettingsDataStore
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.SettingsBackupSnapshot
import com.example.flexitrack.domain.model.ThemeMode
import com.example.flexitrack.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : SettingsRepository {

    override fun observeHomeLayout(): Flow<HomeLayout> =
        settingsDataStore.observeHomeLayout()

    override suspend fun setHomeLayout(layout: HomeLayout) {
        settingsDataStore.setHomeLayout(layout)
        if (layout != HomeLayout.CUSTOM) {
            settingsDataStore.setWidgetOrder(layout.defaultWidgetOrder())
        }
    }

    override fun observeWidgetOrder(): Flow<List<HomeWidget>> =
        settingsDataStore.observeWidgetOrder()

    override suspend fun setWidgetOrder(order: List<HomeWidget>) {
        settingsDataStore.setWidgetOrder(order)
    }

    override fun observeHeatmapMonthsBack(): Flow<Int> =
        settingsDataStore.observeHeatmapMonthsBack()

    override suspend fun setHeatmapMonthsBack(months: Int) {
        settingsDataStore.setHeatmapMonthsBack(months)
    }

    override fun observeThemeMode(): Flow<ThemeMode> =
        settingsDataStore.observeThemeMode()

    override suspend fun setThemeMode(mode: ThemeMode) {
        settingsDataStore.setThemeMode(mode)
    }

    override fun observeDynamicColor(): Flow<Boolean> =
        settingsDataStore.observeDynamicColor()

    override suspend fun setDynamicColor(enabled: Boolean) {
        settingsDataStore.setDynamicColor(enabled)
    }

    override fun observeWeekStart(): Flow<DayOfWeek> =
        settingsDataStore.observeWeekStart()

    override suspend fun setWeekStart(day: DayOfWeek) {
        settingsDataStore.setWeekStart(day)
    }

    override fun observeReminderEnabled(): Flow<Boolean> =
        settingsDataStore.observeReminderEnabled()

    override suspend fun setReminderEnabled(enabled: Boolean) {
        settingsDataStore.setReminderEnabled(enabled)
    }

    override fun observeReminderTime(): Flow<LocalTime> =
        settingsDataStore.observeReminderTime()

    override suspend fun setReminderTime(time: LocalTime) {
        settingsDataStore.setReminderTime(time)
    }

    override suspend fun resetToDefaults() {
        settingsDataStore.resetToDefaults()
    }

    override suspend fun applyBackupSnapshot(snapshot: SettingsBackupSnapshot) {
        settingsDataStore.setThemeMode(snapshot.themeMode)
        settingsDataStore.setDynamicColor(snapshot.dynamicColor)
        settingsDataStore.setWeekStart(snapshot.weekStart)
        settingsDataStore.setReminderEnabled(snapshot.reminderEnabled)
        settingsDataStore.setReminderTime(snapshot.reminderTime)
        settingsDataStore.setHomeLayout(snapshot.homeLayout)
        settingsDataStore.setWidgetOrder(snapshot.widgetOrder)
        settingsDataStore.setHeatmapMonthsBack(snapshot.heatmapMonthsBack)
    }
}
