package com.example.flexitrack.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.example.flexitrack.core.backup.SafDocumentBackupManager
import com.example.flexitrack.core.notifications.MotivationNotificationScheduler
import com.example.flexitrack.data.backup.AppBackupCodec
import com.example.flexitrack.data.backup.AppFullBackupCodec
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.ThemeMode
import com.example.flexitrack.domain.repository.DataBackupRepository
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val goalRepository: GoalRepository,
    private val dataBackupRepository: DataBackupRepository,
    private val motivationNotificationScheduler: MotivationNotificationScheduler,
    private val safDocumentBackupManager: SafDocumentBackupManager,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        observeGoals()
    }

    fun onThemeModeSelected(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun onDynamicColorChanged(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColor(enabled)
        }
    }

    fun onWeekStartSelected(day: DayOfWeek) {
        viewModelScope.launch {
            settingsRepository.setWeekStart(day)
        }
    }

    fun onReminderEnabledChanged(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setReminderEnabled(enabled)
            if (enabled) {
                motivationNotificationScheduler.schedule(appContext)
            } else {
                motivationNotificationScheduler.cancel(appContext)
            }
        }
    }

    fun onReminderTimeSelected(time: LocalTime) {
        viewModelScope.launch {
            settingsRepository.setReminderTime(time)
            if (_uiState.value.reminderEnabled) {
                motivationNotificationScheduler.schedule(appContext)
            }
        }
    }

    fun onDeleteGoal(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            runCatching { goalRepository.delete(id) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Nie udało się usunąć celu")
                    }
                }
        }
    }

    fun onArchiveGoal(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            runCatching { goalRepository.archive(id) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Nie udało się zarchiwizować celu")
                    }
                }
        }
    }

    suspend fun loadExportJson(): Result<String> =
        runCatching { dataBackupRepository.exportJson() }

    suspend fun loadExportCsv(): Result<String> =
        runCatching { dataBackupRepository.exportCsv() }

    suspend fun loadFullBackupJson(): Result<String> =
        runCatching { dataBackupRepository.exportFullBackupJson() }

    suspend fun writeBackupToUri(uri: Uri, content: String): Result<Unit> =
        safDocumentBackupManager.writeText(appContext.contentResolver, uri, content)

    suspend fun readBackupFromUri(uri: Uri) =
        safDocumentBackupManager.readText(appContext.contentResolver, uri)

    fun restoreFullBackup(fileName: String?, content: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingData = true,
                    errorMessage = null,
                    successMessage = null,
                )
            }
            runCatching {
                if (fileName?.endsWith(".csv", ignoreCase = true) == true) {
                    error("Przywracanie kopii zapasowej wymaga pliku JSON")
                }
                val backup = AppFullBackupCodec.fromJson(content)
                dataBackupRepository.restoreFullBackup(backup)
                if (backup.settings?.reminderEnabled == true) {
                    motivationNotificationScheduler.schedule(appContext)
                } else {
                    motivationNotificationScheduler.cancel(appContext)
                }
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isProcessingData = false,
                        successMessage = "Kopia zapasowa została przywrócona",
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isProcessingData = false,
                        errorMessage = error.message ?: "Nie udało się przywrócić kopii zapasowej",
                    )
                }
            }
        }
    }

    fun importFromFile(fileName: String?, content: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingData = true,
                    errorMessage = null,
                    successMessage = null,
                )
            }
            runCatching {
                val backup = if (fileName?.endsWith(".csv", ignoreCase = true) == true) {
                    AppBackupCodec.fromCsv(content)
                } else {
                    runCatching { AppBackupCodec.fromJson(content) }
                        .getOrElse { AppBackupCodec.fromCsv(content) }
                }
                dataBackupRepository.importBackup(backup)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isProcessingData = false,
                        successMessage = "Dane zostały zaimportowane",
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isProcessingData = false,
                        errorMessage = error.message ?: "Nie udało się zaimportować danych",
                    )
                }
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingData = true,
                    errorMessage = null,
                    successMessage = null,
                )
            }
            runCatching {
                dataBackupRepository.resetAllData()
                if (settingsRepository.observeReminderEnabled().first()) {
                    motivationNotificationScheduler.schedule(appContext)
                } else {
                    motivationNotificationScheduler.cancel(appContext)
                }
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isProcessingData = false,
                        successMessage = "Wszystkie dane zostały zresetowane",
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isProcessingData = false,
                        errorMessage = error.message ?: "Nie udało się zresetować danych",
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }

    fun reportExportError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                settingsRepository.observeThemeMode(),
                settingsRepository.observeDynamicColor(),
                settingsRepository.observeWeekStart(),
                settingsRepository.observeReminderEnabled(),
                settingsRepository.observeReminderTime(),
            ) { themeMode, dynamicColor, weekStart, reminderEnabled, reminderTime ->
                SettingsPreferenceSnapshot(
                    themeMode = themeMode,
                    dynamicColor = dynamicColor,
                    weekStart = weekStart,
                    reminderEnabled = reminderEnabled,
                    reminderTime = reminderTime,
                )
            }.collect { snapshot ->
                _uiState.update { state ->
                    state.copy(
                        themeMode = snapshot.themeMode,
                        dynamicColor = snapshot.dynamicColor,
                        weekStart = snapshot.weekStart,
                        reminderEnabled = snapshot.reminderEnabled,
                        reminderTime = snapshot.reminderTime,
                    )
                }
            }
        }
    }

    private fun observeGoals() {
        viewModelScope.launch {
            goalRepository.observeAllGoals()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingGoals = false,
                            errorMessage = error.message ?: "Nie udało się wczytać celów",
                        )
                    }
                }
                .collect { goals ->
                    _uiState.update {
                        it.copy(
                            activeGoals = goals.filter { goal -> !goal.archived },
                            archivedGoals = goals.filter { goal -> goal.archived },
                            isLoadingGoals = false,
                        )
                    }
                }
        }
    }

    private data class SettingsPreferenceSnapshot(
        val themeMode: ThemeMode,
        val dynamicColor: Boolean,
        val weekStart: DayOfWeek,
        val reminderEnabled: Boolean,
        val reminderTime: LocalTime,
    )
}
