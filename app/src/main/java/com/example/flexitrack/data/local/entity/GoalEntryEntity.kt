package com.example.flexitrack.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "goal_entries",
    indices = [Index(value = ["goalId", "date"], unique = true)],
)
data class GoalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val goalId: Long,
    val date: LocalDate,
    val value: Double,
    val completed: Boolean,
    val updatedAt: Instant,
)
