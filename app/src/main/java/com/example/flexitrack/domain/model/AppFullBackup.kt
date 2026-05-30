package com.example.flexitrack.domain.model

data class AppFullBackup(
    val version: Int,
    val settings: SettingsBackupSnapshot?,
    val goals: List<Goal>,
    val entries: List<GoalEntry>,
)
