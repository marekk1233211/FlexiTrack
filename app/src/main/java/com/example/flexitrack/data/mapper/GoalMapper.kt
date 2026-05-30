package com.example.flexitrack.data.mapper

import com.example.flexitrack.data.local.entity.GoalEntity
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType

object GoalMapper {

    fun toDomain(entity: GoalEntity): Goal = Goal(
        id          = entity.id,
        name        = entity.name,
        type        = GoalType.valueOf(entity.type),
        unit        = entity.unit,
        targetValue = entity.targetValue,
        icon        = entity.icon,
        colorHex    = entity.colorHex,
        createdAt   = entity.createdAt,
        archived    = entity.archived,
        sortOrder   = entity.sortOrder,
    )

    fun toEntity(domain: Goal): GoalEntity = GoalEntity(
        id          = domain.id,
        name        = domain.name,
        type        = domain.type.name,
        unit        = domain.unit,
        targetValue = domain.targetValue,
        icon        = domain.icon,
        colorHex    = domain.colorHex,
        createdAt   = domain.createdAt,
        archived    = domain.archived,
        sortOrder   = domain.sortOrder,
    )

    fun toDomainList(entities: List<GoalEntity>): List<Goal> =
        entities.map(::toDomain)
}
