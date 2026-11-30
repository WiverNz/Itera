@file:Suppress("ktlint:standard:max-line-length")

package com.wivernz.itera.data.repository

import com.wivernz.itera.data.database.dao.PredictionDao
import com.wivernz.itera.data.database.entity.PredictionEntity
import com.wivernz.itera.domain.model.PredictionExperiment
import com.wivernz.itera.domain.repository.PredictionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.map

class RoomPredictionRepository @Inject constructor(private val dao: PredictionDao) :
    PredictionRepository {
    override fun observe() = dao.observe().map { rows -> rows.map { it.domain() } }
    override suspend fun get(id: Long) = dao.get(id)?.domain()
    override suspend fun save(record: PredictionExperiment): Long {
        val r = record
        val inserted = dao.save(
            PredictionEntity(
                r.id, r.prediction, r.confidenceBefore, r.action, r.evidence,
                r.outcome, r.comparison, r.confidenceAfter, r.lesson, r.preparedAt, r.completedAt, r.closed, r.activityId
            )
        )
        return if (r.id == 0L) inserted else r.id
    }
}

private fun PredictionEntity.domain() = PredictionExperiment(
    id, prediction, confidenceBefore, action,
    evidence, outcome, comparison, confidenceAfter, lesson, preparedAt, completedAt, closed, activityId
)
