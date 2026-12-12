package com.cubora.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cubora.app.data.entity.SolveEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SolveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(solve: SolveEntity): Long

    @Update
    suspend fun update(solve: SolveEntity)

    @Delete
    suspend fun delete(solve: SolveEntity)

    @Query("SELECT * FROM solves WHERE sessionId = :sessionId ORDER BY timestamp DESC")
    fun getSolvesForSession(sessionId: Long): Flow<List<SolveEntity>>

    @Query("SELECT * FROM solves WHERE sessionId = :sessionId ORDER BY timestamp DESC")
    suspend fun getSolvesForSessionOnce(sessionId: Long): List<SolveEntity>

    @Query("SELECT * FROM solves ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSolves(limit: Int = 100): Flow<List<SolveEntity>>

    @Query("SELECT COUNT(*) FROM solves")
    fun getTotalSolveCount(): Flow<Int>

    @Query("SELECT * FROM solves WHERE finalDurationMs > 0 ORDER BY finalDurationMs ASC LIMIT 1")
    suspend fun getBestSolve(): SolveEntity?

    @Query("DELETE FROM solves WHERE id = :id")
    suspend fun deleteById(id: Long)
}
