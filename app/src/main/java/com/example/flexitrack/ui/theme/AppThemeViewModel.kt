package com.example.flexitrack.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.domain.model.ThemeMode
import com.example.flexitrack.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppThemeUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
)

@HiltViewModel
class AppThemeViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppThemeUiState())
    val uiState: StateFlow<AppThemeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.observeThemeMode(),
                settingsRepository.observeDynamicColor(),
            ) { themeMode, dynamicColor ->
                AppThemeUiState(themeMode = themeMode, dynamicColor = dynamicColor)
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
