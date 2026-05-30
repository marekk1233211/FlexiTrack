package com.example.flexitrack.domain.model

data class AppBackup(
    val version: Int,
    val goals: List<Goal>,
    val entries: List<GoalEntry>,
)
