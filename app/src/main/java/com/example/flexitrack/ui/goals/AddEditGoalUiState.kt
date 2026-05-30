package com.example.flexitrack.ui.goals

import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.validation.GoalFormInput
import com.example.flexitrack.domain.validation.GoalValidator

data class AddEditGoalUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val goalId: Long? = null,
    val name: String = "",
    val type: GoalType = GoalType.BINARY,
    val targetValueInput: String = "",
    val unit: String = "",
    val selectedIcon: String = DEFAULT_ICON,
    val selectedColorHex: String = DEFAULT_COLOR_HEX,
    val nameError: String? = null,
    val targetError: String? = null,
) {
    val isEditMode: Boolean get() = goalId != null

    val isFormValid: Boolean
        get() = GoalValidator.validateForm(
            input = GoalFormInput(
                name = name,
                type = type,
                targetValueInput = targetValueInput,
            ),
            unit = unit,
        ).isValid

    companion object {
        const val DEFAULT_ICON = "🎯"
        const val DEFAULT_COLOR_HEX = "#6366F1"

        val presetIcons = listOf("🎯", "💧", "🏃", "📚", "🧘", "✅", "💪", "🍎")
        val presetColors = listOf(
            "#6366F1",
            "#3B82F6",
            "#10B981",
            "#8B5CF6",
            "#F59E0B",
            "#EF4444",
            "#EC4899",
            "#14B8A6",
        )
        val presetUnits = listOf("ml", "steps", "pages", "kcal", "km")
    }
}
