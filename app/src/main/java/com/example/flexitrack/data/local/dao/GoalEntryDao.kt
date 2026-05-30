package com.example.flexitrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.flexitrack.data.local.entity.GoalEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface GoalEntryDao {

    @Query(
        """
        SELECT * FROM goal_entries
        WHERE date = :date
        ORDER BY goalId ASC
        """,
    )
    fun observeByDate(date: LocalDate): Flow<List<GoalEntryEntity>>

    @Query(
        """
        SELECT * FROM goal_entries
        WHERE goalId = :goalId
          AND date >= :startDate
          AND date <= :endDate
        ORDER BY date ASC
        """,
    )
    fun observeByGoalAndRange(
        goalId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<GoalEntryEntity>>

    @Query(
        """
        SELECT * FROM goal_entries
        WHERE goalId = :goalId AND date = :date
        LIMIT 1
        """,
    )
    suspend fun getByGoalAndDate(goalId: Long, date: LocalDate): GoalEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GoalEntryEntity): Long

    @Update
    suspend fun update(entry: GoalEntryEntity)

    @Query("DELETE FROM goal_entries WHERE goalId = :goalId")
    suspend fun deleteByGoalId(goalId: Long)

    @Query("SELECT * FROM goal_entries ORDER BY date ASC, goalId ASC")
    suspend fun getAllEntries(): List<GoalEntryEntity>

    @Query("DELETE FROM goal_entries")
    suspend fun deleteAll()

    @Query(
        """
        SELECT date AS date, AVG(completed) AS avgCompleted
        FROM goal_entries
        WHERE date >= :startDate AND date <= :endDate
        GROUP BY date
        ORDER BY date ASC
        """,
    )
    fun observeHeatmapAggregates(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Flow<List<HeatmapDayAggregate>>
}
