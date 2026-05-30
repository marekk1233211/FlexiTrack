package com.example.flexitrack.data.repository

import com.example.flexitrack.data.local.dao.GoalDao
import com.example.flexitrack.data.local.dao.GoalEntryDao
import com.example.flexitrack.data.mapper.GoalEntryMapper
import com.example.flexitrack.data.mapper.GoalMapper
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalEntry
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.repository.GoalEntryRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import javax.inject.Inject

class GoalEntryRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao,
    private val goalEntryDao: GoalEntryDao,
) : GoalEntryRepository {

    override fun observeEntriesForDate(date: LocalDate): Flow<List<GoalEntry>> =
        goalEntryDao.observeByDate(date).map(GoalEntryMapper::toDomainList)

    override fun observeEntriesForGoal(
        goalId: Long,
        range: ClosedRange<LocalDate>,
    ): Flow<List<GoalEntry>> =
        goalEntryDao
            .observeByGoalAndRange(
                goalId    = goalId,
                startDate = range.start,
                endDate   = range.endInclusive,
            )
            .map(GoalEntryMapper::toDomainList)

    override suspend fun upsertEntry(entry: GoalEntry) {
        val goal = goalDao.getById(entry.goalId)?.let(GoalMapper::toDomain) ?: return
        val existing = goalEntryDao.getByGoalAndDate(goalId = entry.goalId, date = entry.date)
        val resolvedId = when {
            entry.id != 0L -> entry.id
            existing != null -> existing.id
            else -> 0L
        }
        val completed = resolveCompleted(goal = goal, value = entry.value)
        val entity = GoalEntryMapper.toEntity(
            entry.copy(
                id        = resolvedId,
                completed = completed,
                updatedAt = Clock.System.now(),
            ),
        )
        if (resolvedId == 0L) {
            goalEntryDao.insert(entity)
        } else {
            goalEntryDao.update(entity)
        }
    }

    override suspend fun incrementValue(goalId: Long, date: LocalDate, delta: Double) {
        val goal = goalDao.getById(goalId)?.let(GoalMapper::toDomain) ?: return
        val existing = goalEntryDao.getByGoalAndDate(goalId = goalId, date = date)
        val newValue = (existing?.value ?: 0.0) + delta
        val entry = GoalEntry(
            id        = existing?.id ?: 0L,
            goalId    = goalId,
            date      = date,
            value     = newValue,
            completed = resolveCompleted(goal = goal, value = newValue),
            updatedAt = Clock.System.now(),
        )
        upsertEntry(entry)
    }

    private fun resolveCompleted(goal: Goal, value: Double): Boolean = when (goal.type) {
        GoalType.BINARY  -> value >= 1.0
        GoalType.NUMERIC,
        GoalType.TIMER   -> {
            val target = goal.targetValue ?: return false
            value >= target
        }
    }
}
