package com.example.flexitrack.data.backup

import com.example.flexitrack.domain.model.AppFullBackup
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.HomeWidgetCatalog
import com.example.flexitrack.domain.model.SettingsBackupSnapshot
import com.example.flexitrack.domain.model.ThemeMode
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

object AppFullBackupCodec {

    const val FULL_BACKUP_VERSION = 2

    fun toJson(backup: AppFullBackup): String {
        val dataPayload = AppBackupCodec.toJson(
            com.example.flexitrack.domain.model.AppBackup(
                version = AppBackupCodec.CURRENT_VERSION,
                goals = backup.goals,
                entries = backup.entries,
            ),
        ).removePrefix("{\"version\":${AppBackupCodec.CURRENT_VERSION},")
            .removeSuffix("}")

        return buildString {
            append('{')
            append("\"version\":").append(FULL_BACKUP_VERSION)
            backup.settings?.let { settings ->
                append(",\"settings\":").append(settingsToJson(settings))
            }
            append(',')
            append(dataPayload)
            append('}')
        }
    }

    fun fromJson(json: String): AppFullBackup {
        val trimmed = json.trim()
        val version = readIntField(trimmed, "version")
            ?: error("Brak pola version w kopii zapasowej")

        val settings = readObjectField(trimmed, "settings")?.let(::settingsFromJson)
        val dataBackup = AppBackupCodec.fromJson(trimmed)

        return AppFullBackup(
            version = version,
            settings = settings,
            goals = dataBackup.goals,
            entries = dataBackup.entries,
        )
    }

    private fun settingsToJson(settings: SettingsBackupSnapshot): String = buildString {
        append('{')
        append("\"themeMode\":").append(escapeJson(settings.themeMode.name)).append(',')
        append("\"dynamicColor\":").append(settings.dynamicColor).append(',')
        append("\"weekStart\":").append(escapeJson(settings.weekStart.name)).append(',')
        append("\"reminderEnabled\":").append(settings.reminderEnabled).append(',')
        append("\"reminderTime\":").append(escapeJson(formatTime(settings.reminderTime))).append(',')
        append("\"homeLayout\":").append(escapeJson(settings.homeLayout.name)).append(',')
        append("\"widgetOrder\":")
            .append(escapeJson(HomeWidgetCatalog.toStorageString(settings.widgetOrder)))
            .append(',')
        append("\"heatmapMonthsBack\":").append(settings.heatmapMonthsBack)
        append('}')
    }

    private fun settingsFromJson(json: String): SettingsBackupSnapshot {
        val fields = readFields(json)
        return SettingsBackupSnapshot(
            themeMode = ThemeMode.valueOf(fields.getValue("themeMode").unescapeJson()),
            dynamicColor = fields.getValue("dynamicColor").toBooleanStrict(),
            weekStart = DayOfWeek.valueOf(fields.getValue("weekStart").unescapeJson()),
            reminderEnabled = fields.getValue("reminderEnabled").toBooleanStrict(),
            reminderTime = parseTime(fields.getValue("reminderTime").unescapeJson()),
            homeLayout = HomeLayout.valueOf(fields.getValue("homeLayout").unescapeJson()),
            widgetOrder = HomeWidget.parseOrderFromStorage(
                fields.getValue("widgetOrder").unescapeJson(),
            ),
            heatmapMonthsBack = fields.getValue("heatmapMonthsBack").toInt(),
        )
    }

    private fun formatTime(time: LocalTime): String =
        "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"

    private fun parseTime(value: String): LocalTime {
        val parts = value.split(':')
        require(parts.size == 2) { "Nieprawidłowy format godziny: $value" }
        return LocalTime(
            hour = parts[0].toInt(),
            minute = parts[1].toInt(),
        )
    }

    private fun readIntField(json: String, field: String): Int? =
        Regex(""""$field"\s*:\s*(\d+)""").find(json)?.groupValues?.get(1)?.toInt()

    private fun readObjectField(json: String, field: String): String? {
        val key = "\"$field\""
        val start = json.indexOf(key)
        if (start < 0) return null
        val objectStart = json.indexOf('{', start)
        if (objectStart < 0) return null
        var depth = 0
        for (index in objectStart until json.length) {
            when (json[index]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return json.substring(objectStart, index + 1)
                }
            }
        }
        return null
    }

    private fun readFields(json: String): Map<String, String> {
        val fields = mutableMapOf<String, String>()
        val body = json.trim().removePrefix("{").removeSuffix("}")
        var index = 0
        while (index < body.length) {
            while (index < body.length && (body[index] == ',' || body[index].isWhitespace())) index++
            if (index >= body.length) break
            require(body[index] == '"') { "Oczekiwano klucza JSON" }
            val keyStart = index + 1
            index = keyStart
            while (index < body.length && body[index] != '"') {
                if (body[index] == '\\') index++
                index++
            }
            val key = body.substring(keyStart, index)
            index++
            while (index < body.length && body[index] != ':') index++
            index++
            while (index < body.length && body[index].isWhitespace()) index++
            val valueStart = index
            index = consumeJsonValueEnd(body, index)
            fields[key] = body.substring(valueStart, index).trim()
            if (index < body.length && body[index] == ',') index++
        }
        return fields
    }

    private fun consumeJsonValueEnd(body: String, start: Int): Int {
        var index = start
        when (body[index]) {
            '"' -> {
                index++
                while (index < body.length) {
                    if (body[index] == '\\') {
                        index += 2
                        continue
                    }
                    if (body[index] == '"') return index + 1
                    index++
                }
            }
            '{' -> {
                var depth = 0
                while (index < body.length) {
                    if (body[index] == '{') depth++
                    if (body[index] == '}') {
                        depth--
                        if (depth == 0) return index + 1
                    }
                    index++
                }
            }
            '[' -> {
                var depth = 0
                while (index < body.length) {
                    if (body[index] == '[') depth++
                    if (body[index] == ']') {
                        depth--
                        if (depth == 0) return index + 1
                    }
                    index++
                }
            }
            else -> while (index < body.length && body[index] != ',') index++
        }
        return index
    }

    private fun escapeJson(value: String): String =
        buildString {
            append('\"')
            value.forEach { char ->
                when (char) {
                    '\\' -> append("\\\\")
                    '"'  -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(char)
                }
            }
            append('\"')
        }

    private fun String.unescapeJson(): String {
        if (!startsWith('\"') || !endsWith('\"')) return this
        val inner = substring(1, length - 1)
        val result = StringBuilder()
        var index = 0
        while (index < inner.length) {
            if (inner[index] == '\\' && index + 1 < inner.length) {
                when (inner[index + 1]) {
                    '\\' -> result.append('\\')
                    '"'  -> result.append('"')
                    'n'  -> result.append('\n')
                    'r'  -> result.append('\r')
                    't'  -> result.append('\t')
                    else -> result.append(inner[index + 1])
                }
                index += 2
            } else {
                result.append(inner[index])
                index++
            }
        }
        return result.toString()
    }
}
