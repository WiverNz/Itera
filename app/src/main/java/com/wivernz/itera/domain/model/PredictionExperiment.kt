package com.wivernz.itera.domain.model

/** A prospective record, independent of daily-plan expiry. Confidence is optional, ordinal 0..4. */
data class PredictionExperiment(
    val id: Long = 0,
    val prediction: String = "",
    val confidenceBefore: Int = -1,
    val action: String = "",
    val evidence: String = "",
    val outcome: String = "",
    val comparison: Int = -1,
    val confidenceAfter: Int = -1,
    val lesson: String = "",
    val preparedAt: Long? = null,
    val completedAt: Long? = null,
    val closed: Boolean = false,
    val activityId: Long? = null
) {
    val frozen: Boolean get() = preparedAt != null
    val finished: Boolean get() = completedAt != null || closed
    val canPrepare: Boolean get() = prediction.isNotBlank() && action.isNotBlank() &&
        evidence.isNotBlank()
    val canComplete: Boolean get() = frozen && outcome.isNotBlank() && comparison in 0..3 && !closed

    /** Only the mutable half can change after preparation; a completed record is read-only. */
    fun edited(next: PredictionExperiment): PredictionExperiment = when {
        finished -> this
        frozen -> copy(
            outcome = next.outcome.take(4000),
            comparison = next.comparison.coerceIn(-1, 3),
            confidenceAfter = next.confidenceAfter.coerceIn(-1, 4),
            lesson = next.lesson.take(4000)
        )
        else -> copy(
            prediction = next.prediction.take(4000),
            action = next.action.take(4000),
            evidence = next.evidence.take(4000),
            confidenceBefore = next.confidenceBefore.coerceIn(-1, 4)
        )
    }
}
