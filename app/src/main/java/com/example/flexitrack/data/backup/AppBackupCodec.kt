package com.example.flexitrack.data.backup

import com.example.flexitrack.domain.model.AppBackup
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.model.GoalType
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

object AppBackupCodec {

    const val CURRENT_VERSION = 1

    fun toJson(backup: AppBackup): String = buildString {
        append('{')
        append("\"version\":").append(backup.version).append(',')
        append("\"goals\":[")
        backup.goals.forEachIndexed { index, goal ->
            append(goalToJson(goal))
            if (index < backup.goals.lastIndex) append(',')
        }
        append("],\"entries\":[")
        backup.entries.forEachIndexed { index, entry ->
            append(entryToJson(entry))
            if (index < backup.entries.lastIndex) append(',')
        }
        append("]}")
    }

    fun fromJson(json: String): AppBackup {
        val trimmed = json.trim()
        val version = readIntField(trimmed, "version")
            ?: error("Brak pola version w kopii zapasowej")
        require(version == CURRENT_VERSION || version == AppFullBackupCodec.FULL_BACKUP_VERSION) {
            "Nieobsługiwana wersja kopii zapasowej: $version"
        }
        val goals = readObjectArray(trimmed, "goals").map(::goalFromJson)
        val entries = readObjectArray(trimmed, "entries").map(::entryFromJson)
        return AppBackup(version = version, goals = goals, entries = entries)
    }

    fun toCsv(backup: AppBackup): String = buildString {
        appendLine("section,id,goalId,name,type,unit,targetValue,icon,colorHex,createdAt,archived,sortOrder,date,value,completed,updatedAt")
        backup.goals.forEach { goal ->
            appendLine(
                listOf(
                    "goal",
                    goal.id,
                    "",
                    csvEscape(goal.name),
                    goal.type.name,
                    csvEscape(goal.unit.orEmpty()),
                    goal.targetValue?.toString().orEmpty(),
                    csvEscape(goal.icon.orEmpty()),
                    csvEscape(goal.colorHex.orEmpty()),
                    goal.createdAt,
                    goal.archived,
                    goal.sortOrder,
                    "",
                    "",
                    "",
                    "",
                ).joinToString(","),
            )
        }
        backup.entries.forEach { entry ->
            appendLine(
                listOf(
                    "entry",
                    entry.id,
                    entry.goalId,
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    "",
                    entry.date,
                    entry.value,
                    entry.completed,
                    entry.updatedAt,
                ).joinToString(","),
            )
        }
    }

    fun fromCsv(csv: String): AppBackup {
        val lines = csv.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("section,") }
            .toList()

        val goals = mutableListOf<Goal>()
        val entries = mutableListOf<GoalEntry>()

        lines.forEach { line ->
            val columns = parseCsvLine(line)
            when (columns.firstOrNull()) {
                "goal" -> goals.add(parseGoalRow(columns))
                "entry" -> entries.add(parseEntryRow(columns))
            }
        }

        require(goals.isNotEmpty() || entries.isEmpty()) {
            "Plik CSV musi zawierać co najmniej jeden cel"
        }

        return AppBackup(version = CURRENT_VERSION, goals = goals, entries = entries)
    }

    private fun goalToJson(goal: Goal): String = buildString {
        append('{')
        append("\"id\":").append(goal.id).append(',')
        append("\"name\":").append(escapeJson(goal.name)).append(',')
        append("\"type\":").append(escapeJson(goal.type.name)).append(',')
        appendNullableString("unit", goal.unit)
        appendNullableDouble("targetValue", goal.targetValue)
        appendNullableString("icon", goal.icon)
        appendNullableString("colorHex", goal.colorHex)
        append("\"createdAt\":").append(escapeJson(goal.createdAt.toString())).append(',')
        append("\"archived\":").append(goal.archived).append(',')
        append("\"sortOrder\":").append(goal.sortOrder)
        append('}')
    }

    private fun entryToJson(entry: GoalEntry): String = buildString {
        append('{')
        append("\"id\":").append(entry.id).append(',')
        append("\"goalId\":").append(entry.goalId).append(',')
        append("\"date\":").append(escapeJson(entry.date.toString())).append(',')
        append("\"value\":").append(entry.value).append(',')
        append("\"completed\":").append(entry.completed).append(',')
        append("\"updatedAt\":").append(escapeJson(entry.updatedAt.toString()))
        append('}')
    }

    private fun goalFromJson(json: String): Goal {
        val fields = readFields(json)
        return Goal(
            id = fields.getValue("id").toLong(),
            name = fields.getValue("name").unescapeJson(),
            type = GoalType.valueOf(fields.getValue("type").unescapeJson()),
            unit = fields["unit"]?.nullIfJsonNull()?.unescapeJson(),
            targetValue = fields["targetValue"]?.nullIfJsonNull()?.toDoubleOrNull(),
            icon = fields["icon"]?.nullIfJsonNull()?.unescapeJson(),
            colorHex = fields["colorHex"]?.nullIfJsonNull()?.unescapeJson(),
            createdAt = LocalDate.parse(fields.getValue("createdAt").unescapeJson()),
            archived = fields.getValue("archived").toBooleanStrict(),
            sortOrder = fields.getValue("sortOrder").toInt(),
        )
    }

    private fun entryFromJson(json: String): GoalEntry {
        val fields = readFields(json)
        return GoalEntry(
            id = fields.getValue("id").toLong(),
            goalId = fields.getValue("goalId").toLong(),
            date = LocalDate.parse(fields.getValue("date").unescapeJson()),
            value = fields.getValue("value").toDouble(),
            completed = fields.getValue("completed").toBooleanStrict(),
            updatedAt = Instant.parse(fields.getValue("updatedAt").unescapeJson()),
        )
    }

    private fun StringBuilder.appendNullableString(key: String, value: String?) {
        append('\"').append(key).append("\":")
        if (value == null) append("null,") else append(escapeJson(value)).append(',')
    }

    private fun StringBuilder.appendNullableDouble(key: String, value: Double?) {
        append('\"').append(key).append("\":")
        if (value == null) append("null,") else append(value).append(',')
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

    private fun String.nullIfJsonNull(): String? =
        if (this == "null") null else this

    private fun readIntField(json: String, field: String): Int? =
        Regex(""""$field"\s*:\s*(\d+)""").find(json)?.groupValues?.get(1)?.toInt()

    private fun readObjectArray(json: String, field: String): List<String> {
        val arrayBody = findTopLevelArray(json, field)
        if (arrayBody.isBlank()) return emptyList()
        return splitTopLevelObjects(arrayBody)
    }

    private fun findTopLevelArray(json: String, field: String): String {
        val key = "\"$field\""
        val start = json.indexOf(key)
        require(start >= 0) { "Brak pola $field" }
        val bracketStart = json.indexOf('[', start)
        require(bracketStart >= 0) { "Brak tablicy $field" }
        var depth = 0
        for (index in bracketStart until json.length) {
            when (json[index]) {
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) {
                        return json.substring(bracketStart + 1, index)
                    }
                }
            }
        }
        error("Nieprawidłowa tablica $field")
    }

    private fun splitTopLevelObjects(arrayBody: String): List<String> {
        val objects = mutableListOf<String>()
        var depth = 0
        var start = -1
        arrayBody.forEachIndexed { index, char ->
            when (char) {
                '{' -> {
                    if (depth == 0) start = index
                    depth++
                }
                '}' -> {
                    depth--
                    if (depth == 0 && start >= 0) {
                        objects.add(arrayBody.substring(start, index + 1))
                        start = -1
                    }
                }
            }
        }
        return objects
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
            else -> {
                while (index < body.length && body[index] != ',') index++
            }
        }
        return index
    }

    private fun parseGoalRow(columns: List<String>): Goal = Goal(
        id = columns[1].toLong(),
        name = csvUnescape(columns[3]),
        type = GoalType.valueOf(columns[4]),
        unit = columns[5].takeIf { it.isNotEmpty() },
        targetValue = columns[6].toDoubleOrNull(),
        icon = columns[7].takeIf { it.isNotEmpty() },
        colorHex = columns[8].takeIf { it.isNotEmpty() },
        createdAt = LocalDate.parse(columns[9]),
        archived = columns[10].toBooleanStrict(),
        sortOrder = columns[11].toInt(),
    )

    private fun parseEntryRow(columns: List<String>): GoalEntry = GoalEntry(
        id = columns[1].toLong(),
        goalId = columns[2].toLong(),
        date = LocalDate.parse(columns[11]),
        value = columns[12].toDouble(),
        completed = columns[13].toBooleanStrict(),
        updatedAt = Instant.parse(columns[14]),
    )

    private fun csvEscape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }

    private fun csvUnescape(value: String): String {
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length - 1).replace("\"\"", "\"")
        }
        return value
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var index = 0
        while (index < line.length) {
            val char = line[index]
            when {
                char == '"' && inQuotes && index + 1 < line.length && line[index + 1] == '"' -> {
                    current.append('"')
                    index += 2
                    continue
                }
                char == '"' -> {
                    inQuotes = !inQuotes
                }
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(char)
            }
            index++
        }
        result.add(current.toString())
        return result
    }
}
