package com.example.flexitrack.data.mapper

import com.example.flexitrack.data.local.entity.GoalEntryEntity
import com.example.flexitrack.domain.model.GoalEntry

object GoalEntryMapper {

    fun toDomain(entity: GoalEntryEntity): GoalEntry = GoalEntry(
        id        = entity.id,
        goalId    = entity.goalId,
        date      = entity.date,
        value     = entity.value,
        completed = entity.completed,
        updatedAt = entity.updatedAt,
    )

    fun toEntity(domain: GoalEntry): GoalEntryEntity = GoalEntryEntity(
        id        = domain.id,
        goalId    = domain.goalId,
        date      = domain.date,
        value     = domain.value,
        completed = domain.completed,
        updatedAt = domain.updatedAt,
    )

    fun toDomainList(entities: List<GoalEntryEntity>): List<GoalEntry> =
        entities.map(::toDomain)
}
