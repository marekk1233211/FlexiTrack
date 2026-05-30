package com.example.flexitrack.ui.goals

import com.example.flexitrack.domain.model.Goal

data class GoalsUiState(
    val goals: List<Goal> = emptyList(),
    val activeGoals: List<Goal> = emptyList(),
    val archivedGoals: List<Goal> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)
