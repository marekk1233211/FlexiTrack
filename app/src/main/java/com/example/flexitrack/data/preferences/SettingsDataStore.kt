package com.example.flexitrack.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.flexitrack.domain.model.HeatmapMonthsOption
import androidx.datastore.preferences.preferencesDataStore
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.HomeWidget.Companion.toStorageString
import com.example.flexitrack.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flexitrack_settings",
)

class SettingsDataStore(
    private val dataStore: DataStore<Preferences>,
) {

    constructor(context: Context) : this(context.settingsDataStore)

    fun observeHomeLayout(): Flow<HomeLayout> =
        dataStore.data.map { prefs ->
            prefs[Keys.HOME_LAYOUT]?.toHomeLayout() ?: HomeLayout.TODAY_LIST
        }

    suspend fun setHomeLayout(layout: HomeLayout) {
        dataStore.edit { prefs ->
            prefs[Keys.HOME_LAYOUT] = layout.name
        }
    }

    fun observeWidgetOrder(): Flow<List<HomeWidget>> =
        dataStore.data.map { prefs ->
            HomeWidget.parseOrderFromStorage(prefs[Keys.WIDGET_ORDER])
        }

    suspend fun setWidgetOrder(order: List<HomeWidget>) {
        dataStore.edit { prefs ->
            prefs[Keys.WIDGET_ORDER] = HomeWidget.deduplicatePreservingOrder(order).toStorageString()
        }
    }

    fun observeHeatmapMonthsBack(): Flow<Int> =
        dataStore.data.map { prefs ->
            val months = prefs[Keys.HEATMAP_MONTHS_BACK] ?: DefaultValues.heatmapMonthsBack
            HeatmapMonthsOption.fromMonths(months).months
        }

    suspend fun setHeatmapMonthsBack(months: Int) {
        val resolved = HeatmapMonthsOption.fromMonths(months).months
        dataStore.edit { prefs ->
            prefs[Keys.HEATMAP_MONTHS_BACK] = resolved
        }
    }

    fun observeThemeMode(): Flow<ThemeMode> =
        dataStore.data.map { prefs ->
            prefs[Keys.THEME_MODE]?.toThemeMode() ?: ThemeMode.SYSTEM
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    fun observeDynamicColor(): Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] ?: DefaultValues.useDynamicColor
        }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    fun observeWeekStart(): Flow<DayOfWeek> =
        dataStore.data.map { prefs ->
            prefs[Keys.WEEK_START]?.toDayOfWeek() ?: DefaultValues.weekStart
        }

    suspend fun setWeekStart(day: DayOfWeek) {
        dataStore.edit { prefs ->
            prefs[Keys.WEEK_START] = day.name
        }
    }

    fun observeReminderEnabled(): Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[Keys.REMINDER_ENABLED] ?: DefaultValues.reminderEnabled
        }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
        }
    }

    fun observeReminderTime(): Flow<LocalTime> =
        dataStore.data.map { prefs ->
            prefs[Keys.REMINDER_TIME]?.toLocalTime() ?: DefaultValues.reminderTime
        }

    suspend fun setReminderTime(time: LocalTime) {
        dataStore.edit { prefs ->
            prefs[Keys.REMINDER_TIME] = time.toStorageString()
        }
    }

    suspend fun resetToDefaults() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private object Keys {
        val HOME_LAYOUT       = stringPreferencesKey("home_layout")
        val WIDGET_ORDER          = stringPreferencesKey("widget_order")
        val HEATMAP_MONTHS_BACK   = intPreferencesKey("heatmap_months_back")
        val THEME_MODE        = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val WEEK_START        = stringPreferencesKey("week_start")
        val REMINDER_ENABLED  = booleanPreferencesKey("reminder_enabled")
        val REMINDER_TIME     = stringPreferencesKey("reminder_time")
    }

    private object DefaultValues {
        const val useDynamicColor = true
        val heatmapMonthsBack: Int = HeatmapMonthsOption.THREE.months
        val weekStart: DayOfWeek = DayOfWeek.MONDAY
        const val reminderEnabled = true
        val reminderTime: LocalTime = LocalTime(hour = 20, minute = 0)
    }

    private companion object {
        fun String.toHomeLayout(): HomeLayout =
            HomeLayout.fromStorageKey(this)

        fun String.toThemeMode(): ThemeMode? =
            runCatching { ThemeMode.valueOf(this) }.getOrNull()

        fun String.toDayOfWeek(): DayOfWeek? =
            runCatching { DayOfWeek.valueOf(this) }.getOrNull()

        fun String.toLocalTime(): LocalTime? {
            val parts = split(":")
            if (parts.size != 2) return null
            val hour   = parts[0].toIntOrNull() ?: return null
            val minute = parts[1].toIntOrNull() ?: return null
            return runCatching { LocalTime(hour = hour, minute = minute) }.getOrNull()
        }

        fun LocalTime.toStorageString(): String =
            "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }
}
