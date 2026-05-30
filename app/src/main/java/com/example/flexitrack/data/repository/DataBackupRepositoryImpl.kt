package com.example.flexitrack.data.repository

import com.example.flexitrack.data.backup.AppBackupCodec
import com.example.flexitrack.data.backup.AppFullBackupCodec
import com.example.flexitrack.data.local.FlexiTrackDatabase
import com.example.flexitrack.data.mapper.GoalEntryMapper
import com.example.flexitrack.data.mapper.GoalMapper
import com.example.flexitrack.domain.model.AppBackup
import com.example.flexitrack.domain.model.AppFullBackup
import com.example.flexitrack.domain.model.SettingsBackupSnapshot
import com.example.flexitrack.domain.repository.DataBackupRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class DataBackupRepositoryImpl @Inject constructor(
    private val database: FlexiTrackDatabase,
    private val settingsRepository: SettingsRepository,
) : DataBackupRepository {

    override suspend fun loadBackup(): AppBackup {
        val goals = GoalMapper.toDomainList(database.goalDao().getAllGoals())
        val entries = GoalEntryMapper.toDomainList(database.goalEntryDao().getAllEntries())
        return AppBackup(
            version = AppBackupCodec.CURRENT_VERSION,
            goals = goals,
            entries = entries,
        )
    }

    override suspend fun loadFullBackup(): AppFullBackup =
        AppFullBackup(
            version = AppFullBackupCodec.FULL_BACKUP_VERSION,
            settings = loadSettingsSnapshot(),
            goals = GoalMapper.toDomainList(database.goalDao().getAllGoals()),
            entries = GoalEntryMapper.toDomainList(database.goalEntryDao().getAllEntries()),
        )

    override suspend fun exportJson(): String =
        AppBackupCodec.toJson(loadBackup())

    override suspend fun exportCsv(): String =
        AppBackupCodec.toCsv(loadBackup())

    override suspend fun exportFullBackupJson(): String =
        AppFullBackupCodec.toJson(loadFullBackup())

    override suspend fun importBackup(backup: AppBackup) {
        val goals = backup.goals.map(GoalMapper::toEntity)
        val entries = backup.entries.map(GoalEntryMapper::toEntity)
        database.replaceAllData(goals = goals, entries = entries)
    }

    override suspend fun restoreFullBackup(backup: AppFullBackup) {
        importBackup(
            AppBackup(
                version = AppBackupCodec.CURRENT_VERSION,
                goals = backup.goals,
                entries = backup.entries,
            ),
        )
        backup.settings?.let { settingsRepository.applyBackupSnapshot(it) }
    }

    override suspend fun resetAllData() {
        database.clearAllGoalData()
        settingsRepository.resetToDefaults()
    }

    private suspend fun loadSettingsSnapshot(): SettingsBackupSnapshot =
        SettingsBackupSnapshot(
            themeMode = settingsRepository.observeThemeMode().first(),
            dynamicColor = settingsRepository.observeDynamicColor().first(),
            weekStart = settingsRepository.observeWeekStart().first(),
            reminderEnabled = settingsRepository.observeReminderEnabled().first(),
            reminderTime = settingsRepository.observeReminderTime().first(),
            homeLayout = settingsRepository.observeHomeLayout().first(),
            widgetOrder = settingsRepository.observeWidgetOrder().first(),
            heatmapMonthsBack = settingsRepository.observeHeatmapMonthsBack().first(),
        )
}
