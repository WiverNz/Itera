package com.wivernz.itera.domain.repository

import com.wivernz.itera.domain.model.PredictionExperiment
import kotlinx.coroutines.flow.Flow

interface PredictionRepository {
    fun observe(): Flow<List<PredictionExperiment>>
    suspend fun get(id: Long): PredictionExperiment?
    suspend fun save(record: PredictionExperiment): Long
}
