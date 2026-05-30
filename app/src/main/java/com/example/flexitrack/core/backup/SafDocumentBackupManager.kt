package com.example.flexitrack.core.backup

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SafDocumentBackupManager @Inject constructor() {

    suspend fun writeText(
        resolver: ContentResolver,
        uri: Uri,
        content: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            resolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
            } ?: error("Nie udało się otworzyć pliku do zapisu")
        }
    }

    suspend fun readText(
        resolver: ContentResolver,
        uri: Uri,
    ): Result<BackupDocumentContent> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolver.query(uri, null, null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
            }
            val text = resolver.openInputStream(uri)?.use { stream ->
                stream.readBytes().toString(Charsets.UTF_8)
            } ?: error("Nie udało się odczytać pliku")
            BackupDocumentContent(
                displayName = displayName,
                text = text,
            )
        }
    }
}

data class BackupDocumentContent(
    val displayName: String?,
    val text: String,
)
