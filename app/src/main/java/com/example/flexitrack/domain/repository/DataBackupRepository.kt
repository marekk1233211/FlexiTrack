package com.example.flexitrack.domain.repository

import com.example.flexitrack.domain.model.AppBackup
import com.example.flexitrack.domain.model.AppFullBackup

interface DataBackupRepository {

    suspend fun loadBackup(): AppBackup

    suspend fun loadFullBackup(): AppFullBackup

    suspend fun exportJson(): String

    suspend fun exportCsv(): String

    suspend fun exportFullBackupJson(): String

    suspend fun importBackup(backup: AppBackup)

    suspend fun restoreFullBackup(backup: AppFullBackup)

    suspend fun resetAllData()
}
