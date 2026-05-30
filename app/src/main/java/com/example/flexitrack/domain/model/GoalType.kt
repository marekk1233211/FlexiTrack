package com.example.flexitrack.domain.model

enum class GoalType {
    /** Achieved or not — simple yes/no completion. */
    BINARY,

    /** Numeric target, e.g. "drink at least 2500 ml". */
    NUMERIC,

    /** Time-based target tracked with a timer, e.g. "meditate 15 minutes". */
    TIMER,
}
