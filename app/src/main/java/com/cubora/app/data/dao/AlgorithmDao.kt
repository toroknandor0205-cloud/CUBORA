package com.cubora.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.cubora.app.data.entity.AlgorithmEntity
import com.cubora.app.data.entity.AlgorithmProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlgorithmDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(algorithms: List<AlgorithmEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: AlgorithmProgressEntity)

    @Update
    suspend fun updateProgress(progress: AlgorithmProgressEntity)

    @Query("SELECT * FROM algorithms ORDER BY category, name")
    fun getAllAlgorithms(): Flow<List<AlgorithmEntity>>

    @Query("SELECT * FROM algorithms WHERE category = :category ORDER BY name")
    fun getByCategory(category: String): Flow<List<AlgorithmEntity>>

    @Query("SELECT * FROM algorithm_progress WHERE algorithmId = :id")
    suspend fun getProgress(id: String): AlgorithmProgressEntity?

    @Query("SELECT * FROM algorithm_progress")
    fun getAllProgress(): Flow<List<AlgorithmProgressEntity>>

    @Query("SELECT COUNT(*) FROM algorithms")
    suspend fun getAlgorithmCount(): Int
}
