package com.wivernz.itera.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.wivernz.itera.data.database.entity.PredictionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PredictionDao {
    @Query("SELECT * FROM prediction_experiment ORDER BY id DESC")
    fun observe(): Flow<List<PredictionEntity>>

    @Query("SELECT * FROM prediction_experiment WHERE id = :id")
    suspend fun get(id: Long): PredictionEntity?

    @Upsert
    suspend fun save(record: PredictionEntity): Long
}
