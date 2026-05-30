package com.example.flexitrack.data.repository

import com.example.flexitrack.data.local.dao.GoalDao
import com.example.flexitrack.data.local.dao.GoalEntryDao
import com.example.flexitrack.data.local.dao.HeatmapDayAggregate
import com.example.flexitrack.data.local.entity.GoalEntryEntity
import com.example.flexitrack.data.mapper.GoalEntryMapper
import com.example.flexitrack.data.mapper.GoalMapper
import com.example.flexitrack.domain.model.DayProgress
import com.example.flexitrack.domain.model.GlobalStreakInfo
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.StreakInfo
import com.example.flexitrack.domain.repository.StatsRepository
import com.example.flexitrack.domain.usecase.CalculateGlobalStreakUseCase
import com.example.flexitrack.domain.usecase.CalculateStreakUseCase
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import javax.inject.Inject
import kotlin.math.roundToInt

class StatsRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao,
    private val goalEntryDao: GoalEntryDao,
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val calculateGlobalStreakUseCase: CalculateGlobalStreakUseCase,
) : StatsRepository {

    companion object {
        private const val GLOBAL_STREAK_HISTORY_MONTHS = 60
    }

    override fun observeStreak(goalId: Long): Flow<StreakInfo> =
        goalEntryDao
            .observeByGoalAndRange(
                goalId    = goalId,
                startDate = LocalDate(1970, 1, 1),
                endDate   = LocalDate(9999, 12, 31),
            )
            .map { entities ->
                calculateStreakUseCase(
                    goalId  = goalId,
                    entries = GoalEntryMapper.toDomainList(entities),
                )
            }

    override fun observeGlobalStreak(): Flow<GlobalStreakInfo> {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val start = today.minus(GLOBAL_STREAK_HISTORY_MONTHS, DateTimeUnit.MONTH)
        return observeDailyProgress(start..today).map { dailyProgress ->
            calculateGlobalStreakUseCase(dailyProgress, today)
        }
    }

    override fun observeDailyProgress(range: ClosedRange<LocalDate>): Flow<List<DayProgress>> =
        buildDayProgressFlow(range)

    override fun observeHeatmap(monthsBack: Int, goalId: Long?): Flow<List<DayProgress>> {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val start = today.minus(monthsBack, DateTimeUnit.MONTH)
        val range = start..today
        if (goalId == null) {
            return buildDayProgressFlow(range)
        }
        return combine(
            goalDao.observeAllGoals(),
            goalEntryDao.observeByGoalAndRange(
                goalId    = goalId,
                startDate = range.start,
                endDate   = range.endInclusive,
            ),
        ) { allGoals, entries ->
            val goalEntity = allGoals.find { it.id == goalId }
            if (goalEntity == null) {
                datesInRange(range).map { date ->
                    DayProgress(
                        date            = date,
                        completionRatio = 0f,
                        goalsCompleted  = 0,
                        goalsTotal      = 0,
                    )
                }
            } else {
                val goal = GoalMapper.toDomain(goalEntity)
                val entryByDate = entries.associateBy { it.date }
                datesInRange(range).map { date ->
                    toDayProgressForGoal(
                        date  = date,
                        entry = entryByDate[date],
                        goal  = goal,
                    )
                }
            }
        }
    }

    private fun toDayProgressForGoal(
        date: LocalDate,
        entry: GoalEntryEntity?,
        goal: Goal,
    ): DayProgress {
        val ratio = when {
            entry == null -> 0f
            entry.completed -> 1f
            goal.targetValue != null && goal.targetValue > 0 ->
                (entry.value / goal.targetValue).toFloat().coerceIn(0f, 1f)
            else -> 0f
        }
        return DayProgress(
            date            = date,
            completionRatio = ratio,
            goalsCompleted  = if (entry?.completed == true) 1 else 0,
            goalsTotal      = 1,
        )
    }

    private fun buildDayProgressFlow(range: ClosedRange<LocalDate>): Flow<List<DayProgress>> =
        combine(
            goalDao.observeActiveGoals(),
            goalEntryDao.observeHeatmapAggregates(
                startDate = range.start,
                endDate   = range.endInclusive,
            ),
        ) { activeGoals, aggregates ->
            val goalsTotal = activeGoals.size
            val aggregateByDate = aggregates.associateBy { it.date }
            datesInRange(range).map { date ->
                toDayProgress(
                    date       = date,
                    aggregate  = aggregateByDate[date],
                    goalsTotal = goalsTotal,
                )
            }
        }

    private fun toDayProgress(
        date: LocalDate,
        aggregate: HeatmapDayAggregate?,
        goalsTotal: Int,
    ): DayProgress {
        if (aggregate == null) {
            return DayProgress(
                date             = date,
                completionRatio  = 0f,
                goalsCompleted   = 0,
                goalsTotal       = goalsTotal,
            )
        }
        val ratio = aggregate.avgCompleted.coerceIn(0.0, 1.0).toFloat()
        val goalsCompleted = if (goalsTotal == 0) 0 else (ratio * goalsTotal).roundToInt()
        return DayProgress(
            date            = date,
            completionRatio = ratio,
            goalsCompleted  = goalsCompleted,
            goalsTotal      = goalsTotal,
        )
    }

    private fun datesInRange(range: ClosedRange<LocalDate>): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        var current = range.start
        while (current <= range.endInclusive) {
            dates.add(current)
            current = current.plus(1, DateTimeUnit.DAY)
        }
        return dates
    }
}
