package com.example.flexitrack.ui.today

import com.example.flexitrack.domain.model.Goal

fun defaultNumericStep(goal: Goal): Double {
    val target = goal.targetValue ?: 1.0
    return when {
        goal.unit?.equals("ml", ignoreCase = true) == true -> 250.0
        target >= 100 -> (target / 10).coerceAtLeast(1.0)
        else -> 1.0
    }
}
