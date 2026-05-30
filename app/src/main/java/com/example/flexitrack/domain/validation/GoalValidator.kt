package com.example.flexitrack.domain.validation

import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType

data class GoalFormInput(
    val name: String,
    val type: GoalType,
    val targetValueInput: String,
)

data class GoalValidationErrors(
    val nameError: String? = null,
    val targetError: String? = null,
) {
    val isValid: Boolean get() = nameError == null && targetError == null

    val firstMessage: String? get() = nameError ?: targetError
}

data class GoalValidationResult(
    val errors: GoalValidationErrors,
    val trimmedName: String,
    val targetValue: Double?,
    val unit: String?,
) {
    val isValid: Boolean get() = errors.isValid
}

object GoalValidator {

    fun validateForm(input: GoalFormInput, unit: String = ""): GoalValidationResult {
        val trimmedName = input.name.trim()
        val errors = buildErrors(
            trimmedName = trimmedName,
            type = input.type,
            targetValueInput = input.targetValueInput,
        )

        if (!errors.isValid) {
            return GoalValidationResult(
                errors = errors,
                trimmedName = trimmedName,
                targetValue = null,
                unit = null,
            )
        }

        val (targetValue, resolvedUnit) = resolveTarget(
            type = input.type,
            targetValueInput = input.targetValueInput,
            unit = unit,
        )

        return GoalValidationResult(
            errors = errors,
            trimmedName = trimmedName,
            targetValue = targetValue,
            unit = resolvedUnit,
        )
    }

    fun validateGoal(goal: Goal): GoalValidationErrors {
        val targetInput = when (goal.type) {
            GoalType.BINARY  -> ""
            GoalType.NUMERIC -> goal.targetValue?.toString().orEmpty()
            GoalType.TIMER   -> goal.targetValue?.let { value -> value / 60.0 }?.toString().orEmpty()
        }
        return buildErrors(
            trimmedName = goal.name.trim(),
            type = goal.type,
            targetValueInput = targetInput,
        )
    }

    private fun buildErrors(
        trimmedName: String,
        type: GoalType,
        targetValueInput: String,
    ): GoalValidationErrors {
        val nameError = if (trimmedName.isEmpty()) {
            "Nazwa jest wymagana"
        } else {
            null
        }

        val targetError = when (type) {
            GoalType.BINARY -> null
            GoalType.NUMERIC -> validatePositiveNumber(
                value = targetValueInput,
                invalidMessage = "Wartość musi być większa od 0",
            )
            GoalType.TIMER -> validatePositiveNumber(
                value = targetValueInput,
                invalidMessage = "Minuty muszą być większe od 0",
            )
        }

        return GoalValidationErrors(
            nameError = nameError,
            targetError = targetError,
        )
    }

    private fun validatePositiveNumber(value: String, invalidMessage: String): String? {
        val parsed = value.trim().toDoubleOrNull()
        return if (parsed == null || parsed <= 0.0) invalidMessage else null
    }

    private fun resolveTarget(
        type: GoalType,
        targetValueInput: String,
        unit: String,
    ): Pair<Double?, String?> = when (type) {
        GoalType.BINARY -> null to null
        GoalType.NUMERIC -> {
            val parsed = targetValueInput.trim().toDouble()
            parsed to unit.trim().ifEmpty { null }
        }
        GoalType.TIMER -> {
            val minutes = targetValueInput.trim().toDouble()
            (minutes * 60.0) to "min"
        }
    }
}
