package com.example.flexitrack.core.backup

object BackupSafContracts {
    const val FULL_BACKUP_MIME_TYPE = "application/json"
    const val FULL_BACKUP_FILE_NAME = "flexitrack-backup.json"
    val OPEN_BACKUP_MIME_TYPES = arrayOf("application/json", "text/plain", "text/*")
}
