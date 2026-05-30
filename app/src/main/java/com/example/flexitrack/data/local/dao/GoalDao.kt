package com.example.flexitrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.flexitrack.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    @Query(
        """
        SELECT * FROM goals
        WHERE archived = 0
        ORDER BY sortOrder ASC, id ASC
        """,
    )
    fun observeActiveGoals(): Flow<List<GoalEntity>>

    @Query(
        """
        SELECT * FROM goals
        ORDER BY archived ASC, sortOrder ASC, id ASC
        """,
    )
    fun observeAllGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): GoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Update
    suspend fun update(goal: GoalEntity)

    @Query("UPDATE goals SET archived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM goals ORDER BY archived ASC, sortOrder ASC, id ASC")
    suspend fun getAllGoals(): List<GoalEntity>

    @Query("DELETE FROM goals")
    suspend fun deleteAll()

    @Query("UPDATE goals SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: Long, sortOrder: Int)

    @Transaction
    suspend fun reorder(ids: List<Long>) {
        ids.forEachIndexed { index, id ->
            updateSortOrder(id = id, sortOrder = index)
        }
    }
}
