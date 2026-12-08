@file:Suppress("ktlint:standard:max-line-length")

package com.wivernz.itera.domain.training

import com.wivernz.itera.domain.model.ActivityResult
import com.wivernz.itera.domain.model.ActivitySource
import com.wivernz.itera.domain.model.ActivityState
import com.wivernz.itera.domain.model.BlockValue
import com.wivernz.itera.domain.model.DayPart
import com.wivernz.itera.domain.model.ExerciseType
import com.wivernz.itera.domain.model.PredictionExperiment
import com.wivernz.itera.domain.model.TechniqueId
import com.wivernz.itera.domain.repository.PlannedActivity
import com.wivernz.itera.domain.repository.PredictionRepository
import com.wivernz.itera.domain.repository.TechniqueStateRepository
import com.wivernz.itera.domain.repository.TrainingPlanRepository
import com.wivernz.itera.domain.repository.TransactionRunner
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** All record transitions and credit are serialized by the same Room transaction boundary. */
class PredictionExperiments @Inject constructor(
    private val records: PredictionRepository,
    private val plans: TrainingPlanRepository,
    private val states: TechniqueStateRepository,
    private val ensureToday: EnsureTodayPlanUseCase,
    private val complete: CompleteActivityUseCase,
    private val tx: TransactionRunner,
    private val clock: Clock,
    private val preferences: com.wivernz.itera.domain.repository.PreferencesRepository
) {
    suspend fun open(activityId: Long? = null): PredictionExperiment = tx.inTransaction {
        check(
            preferences.preferences.first().unlockAllTechniques ||
                states.all().any { it.techniqueId == TECHNIQUE && it.unlocked }
        )
        records.observe().first().firstOrNull { !it.finished } ?: run {
            val record = PredictionExperiment(activityId = activityId)
            record.copy(id = records.save(record))
        }
    }

    suspend fun save(draft: PredictionExperiment, prepare: Boolean = false): PredictionExperiment =
        tx.inTransaction {
            val old = checkNotNull(records.get(draft.id))
            var edited = old.edited(draft)
            if (prepare && !old.frozen && !old.finished) {
                check(edited.canPrepare)
                edited = edited.copy(preparedAt = clock.millis())
            }
            records.save(edited)
            edited
        }

    suspend fun close(id: Long): PredictionExperiment = tx.inTransaction {
        val old = checkNotNull(records.get(id))
        val next = if (old.finished) old else old.copy(closed = true)
        records.save(next)
        next
    }

    suspend fun finish(draft: PredictionExperiment): PredictionExperiment {
        // Resolve today's plan before entering the credit transaction; old plans are never rewritten.
        val today = ensureToday()
        var completion: CompletionOutcome? = null
        val saved = tx.inTransaction {
            val old = checkNotNull(records.get(draft.id))
            if (old.finished) return@inTransaction old
            val next = old.edited(draft)
            check(next.canComplete)
            val original = old.activityId?.let { plans.activity(it) }
            val activityId = original?.takeIf {
                it.trainingDayId == today.id && it.techniqueId == TECHNIQUE &&
                    it.state !in TERMINAL_STATES && !it.isCombinationStep
            }?.id ?: plans.insertActivity(
                today.id,
                PlannedActivity(
                    techniqueId = TECHNIQUE, exerciseType = ExerciseType.TEMPLATE,
                    source = ActivitySource.MANUAL, dayPart = DayPart.DAYTIME,
                    orderIndex = (today.activities.maxOfOrNull { it.orderIndex } ?: -1) + 1,
                    copyKey = "activity_program",
                    copyArgs = mapOf(
                        "technique" to TECHNIQUE.value,
                        "minutes" to 5
                    ),
                    estimatedMinutes = 5, optional = true, state = ActivityState.AVAILABLE, scheduledAt = null
                )
            )
            // Existing payload family remains compatible. The durable record owns localized evidence metadata.
            val result = ActivityResult.Template(
                linkedMapOf(
                    "prediction" to BlockValue.Text(next.prediction),
                    "action" to BlockValue.Text(next.action),
                    "evidence" to BlockValue.Text(next.evidence),
                    "outcome" to BlockValue.Text(next.outcome),
                    "lesson" to BlockValue.Text(next.lesson)
                )
            )
            completion = complete.completeInTransaction(activityId, result, null, null).getOrThrow()
            next.copy(completedAt = clock.millis(), activityId = activityId).also {
                records.save(it)
            }
        }
        completion?.let { complete.afterCommit(it) }
        return saved
    }

    companion object {
        val TECHNIQUE = TechniqueId("prediction_testing")
    }
}
