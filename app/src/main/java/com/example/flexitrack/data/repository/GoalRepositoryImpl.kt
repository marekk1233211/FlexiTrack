package com.example.flexitrack.data.repository

import com.example.flexitrack.data.local.dao.GoalDao
import com.example.flexitrack.data.local.dao.GoalEntryDao
import com.example.flexitrack.data.mapper.GoalMapper
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GoalRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao,
    private val goalEntryDao: GoalEntryDao,
) : GoalRepository {

    override fun observeActiveGoals(): Flow<List<Goal>> =
        goalDao.observeActiveGoals().map(GoalMapper::toDomainList)

    override fun observeAllGoals(): Flow<List<Goal>> =
        goalDao.observeAllGoals().map(GoalMapper::toDomainList)

    override suspend fun getGoal(id: Long): Goal? =
        goalDao.getById(id)?.let(GoalMapper::toDomain)

    override suspend fun upsert(goal: Goal): Long {
        val entity = GoalMapper.toEntity(goal)
        return if (goal.id == 0L) {
            goalDao.insert(entity)
        } else {
            goalDao.update(entity)
            goal.id
        }
    }

    override suspend fun archive(id: Long) {
        goalDao.archive(id)
    }

    override suspend fun delete(id: Long) {
        goalEntryDao.deleteByGoalId(goalId = id)
        goalDao.deleteById(id)
    }

    override suspend fun reorder(ids: List<Long>) {
        goalDao.reorder(ids)
    }
}
