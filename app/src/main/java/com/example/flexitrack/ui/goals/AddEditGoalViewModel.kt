package com.example.flexitrack.ui.goals

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.validation.GoalFormInput
import com.example.flexitrack.domain.validation.GoalValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import javax.inject.Inject

@HiltViewModel
class AddEditGoalViewModel @Inject constructor(
    private val goalRepository: GoalRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val editGoalId: Long? = savedStateHandle.get<Long>(ARG_GOAL_ID)?.takeIf { it > 0L }

    private var loadedGoal: Goal? = null

    private val _uiState = MutableStateFlow(AddEditGoalUiState(goalId = editGoalId))
    val uiState: StateFlow<AddEditGoalUiState> = _uiState.asStateFlow()

    init {
        editGoalId?.let { loadGoal(it) }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun onTypeChange(type: GoalType) {
        _uiState.update {
            it.copy(
                type = type,
                targetError = null,
                targetValueInput = if (type == GoalType.BINARY) "" else it.targetValueInput,
                unit = if (type == GoalType.BINARY) "" else it.unit,
            )
        }
    }

    fun onTargetValueChange(value: String) {
        _uiState.update { it.copy(targetValueInput = value, targetError = null) }
    }

    fun onUnitChange(unit: String) {
        _uiState.update { it.copy(unit = unit) }
    }

    fun onIconSelected(icon: String) {
        _uiState.update { it.copy(selectedIcon = icon) }
    }

    fun onColorSelected(colorHex: String) {
        _uiState.update { it.copy(selectedColorHex = colorHex) }
    }

    fun onSave(onSuccess: () -> Unit) {
        val validated = validate(_uiState.value) ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                goalRepository.upsert(validated)
                onSuccess()
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun loadGoal(goalId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val goal = goalRepository.getGoal(goalId)
            if (goal != null) {
                loadedGoal = goal
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        name = goal.name,
                        type = goal.type,
                        targetValueInput = formatTargetForInput(goal),
                        unit = goal.unit.orEmpty(),
                        selectedIcon = goal.icon ?: AddEditGoalUiState.DEFAULT_ICON,
                        selectedColorHex = goal.colorHex ?: AddEditGoalUiState.DEFAULT_COLOR_HEX,
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun validate(state: AddEditGoalUiState): Goal? {
        val result = GoalValidator.validateForm(
            input = GoalFormInput(
                name = state.name,
                type = state.type,
                targetValueInput = state.targetValueInput,
            ),
            unit = state.unit,
        )

        if (!result.isValid) {
            _uiState.update {
                it.copy(
                    nameError = result.errors.nameError,
                    targetError = result.errors.targetError,
                )
            }
            return null
        }

        val existing = loadedGoal
        return Goal(
            id          = state.goalId ?: 0L,
            name        = result.trimmedName,
            type        = state.type,
            unit        = result.unit,
            targetValue = result.targetValue,
            icon        = state.selectedIcon,
            colorHex    = state.selectedColorHex,
            createdAt   = existing?.createdAt
                ?: Clock.System.todayIn(TimeZone.currentSystemDefault()),
            archived    = existing?.archived ?: false,
            sortOrder   = existing?.sortOrder ?: 0,
        )
    }

    private fun formatTargetForInput(goal: Goal): String = when (goal.type) {
        GoalType.BINARY  -> ""
        GoalType.NUMERIC -> goal.targetValue?.let { formatNumber(it) }.orEmpty()
        GoalType.TIMER   -> goal.targetValue?.let { formatNumber(it / 60.0) }.orEmpty()
    }

    private fun formatNumber(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

    companion object {
        const val ARG_GOAL_ID = "goalId"
    }
}
