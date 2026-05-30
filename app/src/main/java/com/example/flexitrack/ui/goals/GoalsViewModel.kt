package com.example.flexitrack.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.validation.GoalValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val goalRepository: GoalRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    init {
        observeGoals()
    }

    fun onSave(goal: Goal, onSuccess: () -> Unit = {}) {
        val validationErrors = GoalValidator.validateGoal(goal)
        if (!validationErrors.isValid) {
            _uiState.update {
                it.copy(errorMessage = validationErrors.firstMessage)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching { goalRepository.upsert(goal) }
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.message ?: "Nie udało się zapisać celu",
                        )
                    }
                }
        }
    }

    fun onDelete(id: Long) {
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

    fun onArchive(id: Long) {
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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onReorderActiveGoals(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        val active = _uiState.value.activeGoals.toMutableList()
        if (fromIndex !in active.indices || toIndex !in active.indices) return

        val moved = active.removeAt(fromIndex)
        active.add(toIndex, moved)

        _uiState.update {
            it.copy(
                activeGoals = active,
                goals = active + it.archivedGoals,
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null) }
            runCatching { goalRepository.reorder(active.map { goal -> goal.id }) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            errorMessage = error.message ?: "Nie udało się zmienić kolejności",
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
                            isLoading = false,
                            errorMessage = error.message ?: "Nie udało się wczytać celów",
                        )
                    }
                }
                .collect { goals ->
                    _uiState.update {
                        it.copy(
                            goals = goals,
                            activeGoals = goals.filter { goal -> !goal.archived },
                            archivedGoals = goals.filter { goal -> goal.archived },
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
        }
    }
}
