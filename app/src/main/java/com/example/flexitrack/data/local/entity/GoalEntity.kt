package com.example.flexitrack.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    /** Stored as [com.example.flexitrack.domain.model.GoalType.name]. */
    val type: String,
    val unit: String?,
    val targetValue: Double?,
    val icon: String?,
    val colorHex: String?,
    val createdAt: LocalDate,
    val archived: Boolean,
    val sortOrder: Int,
)
