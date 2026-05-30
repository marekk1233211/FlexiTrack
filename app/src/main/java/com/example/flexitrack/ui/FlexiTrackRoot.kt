package com.example.flexitrack.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.core.theme.FlexiTrackTheme
import com.example.flexitrack.ui.navigation.FlexiNavHost
import com.example.flexitrack.ui.theme.AppThemeViewModel

@Composable
fun FlexiTrackRoot(
    themeViewModel: AppThemeViewModel = hiltViewModel(),
) {
    val themeState by themeViewModel.uiState.collectAsStateWithLifecycle()

    FlexiTrackTheme(
        themeMode = themeState.themeMode,
        dynamicColor = themeState.dynamicColor,
    ) {
        FlexiNavHost()
    }
}
