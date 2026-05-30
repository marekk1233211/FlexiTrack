package com.example.flexitrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverters
import com.example.flexitrack.data.local.converter.InstantConverter
import com.example.flexitrack.data.local.converter.LocalDateConverter
import com.example.flexitrack.data.local.dao.GoalDao
import com.example.flexitrack.data.local.dao.GoalEntryDao
import com.example.flexitrack.data.local.entity.GoalEntity
import com.example.flexitrack.data.local.entity.GoalEntryEntity

@Database(
    entities = [
        GoalEntity::class,
        GoalEntryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(
    LocalDateConverter::class,
    InstantConverter::class,
)
abstract class FlexiTrackDatabase : RoomDatabase() {

    abstract fun goalDao(): GoalDao

    abstract fun goalEntryDao(): GoalEntryDao

    @Transaction
    suspend fun replaceAllData(
        goals: List<GoalEntity>,
        entries: List<GoalEntryEntity>,
    ) {
        goalEntryDao().deleteAll()
        goalDao().deleteAll()
        val goalIdMap = mutableMapOf<Long, Long>()
        goals.forEach { goal ->
            val previousId = goal.id
            val newId = goalDao().insert(goal.copy(id = 0L))
            goalIdMap[previousId] = newId
        }
        entries.forEach { entry ->
            val mappedGoalId = goalIdMap[entry.goalId] ?: return@forEach
            goalEntryDao().insert(
                entry.copy(
                    id = 0L,
                    goalId = mappedGoalId,
                ),
            )
        }
    }

    @Transaction
    suspend fun clearAllGoalData() {
        goalEntryDao().deleteAll()
        goalDao().deleteAll()
    }

    companion object {
        const val DATABASE_NAME = "flexitrack.db"
    }
}
