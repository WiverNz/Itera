package com.wivernz.itera.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** No foreign key to a daily plan: the record survives daily rollover. Reset owns both explicitly. */
@Entity(tableName = "prediction_experiment")
data class PredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prediction: String,
    val confidenceBefore: Int,
    val action: String,
    val evidence: String,
    val outcome: String,
    val comparison: Int,
    val confidenceAfter: Int,
    val lesson: String,
    val preparedAt: Long?,
    val completedAt: Long?,
    val closed: Boolean,
    val activityId: Long?
)
