package com.wivernz.itera.domain

import com.wivernz.itera.data.repository.RoomPredictionRepository
import com.wivernz.itera.domain.focus.BreathingPause
import com.wivernz.itera.domain.model.ActivitySource
import com.wivernz.itera.domain.model.ActivityState
import com.wivernz.itera.domain.model.BlockValue
import com.wivernz.itera.domain.model.MasteryLevel
import com.wivernz.itera.domain.model.Skill
import com.wivernz.itera.domain.model.UserPreferences
import com.wivernz.itera.domain.training.PredictionExperiments
import com.wivernz.itera.feature.exercise.template.CompletionGate
import com.wivernz.itera.feature.exercise.template.CompletionRules
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExpansionTest {
    private fun harness(day: Int = 16) = EngineHarness(
        initialPreferences = UserPreferences(
            onboardingCompleted = true,
            currentProgramDay = day
        )
    )
    private fun service(h: EngineHarness) = PredictionExperiments(
        RoomPredictionRepository(h.db.predictionDao()),
        h.plans,
        h.states,
        h.ensureToday,
        h.complete,
        h.tx,
        h.clock,
        h.prefs
    )

    @Test fun catalogAndAuthoredDaysPreserveOriginalCombination() = runBlocking {
        val h = harness()
        try {
            val catalog = h.catalog.catalog()
            assertEquals(20, catalog.size)
            assertEquals(
                mapOf(
                    Skill.FOCUS to 4,
                    Skill.PLANNING to 3,
                    Skill.LEARNING to 2,
                    Skill.HABITS to 4,
                    Skill.REFLECTION to 3,
                    Skill.MINDSET to 4
                ),
                catalog.groupingBy {
                    it.skill
                }.eachCount()
            )
            assertTrue(h.catalog.curriculum().days.single { it.day == 14 }.combination.isNotEmpty())
            for ((day, technique) in listOf(
                15 to "environment_design",
                16 to "prediction_testing"
            )) {
                h.prefs.update { it.copy(currentProgramDay = day) }
                val plan = h.ensureToday()
                assertEquals(
                    technique,
                    plan.activities.first {
                        it.source == ActivitySource.PROGRAM
                    }.techniqueId.value
                )
                h.nextMorning()
            }
        } finally {
            h.close()
        }
    }

    @Test fun preparationIsFrozenAcrossDaysAndDoesNotGrantCredit() = runBlocking {
        val h = harness()
        try {
            h.ensureToday()
            val service = service(h)
            val open = service.open()
            val ready = service.save(
                open.copy(
                    prediction = "The first paragraph will take ten minutes",
                    action = "Try one paragraph for five minutes",
                    evidence = "Note how far I get"
                ),
                prepare = true
            )
            assertEquals(MasteryLevel.NONE, h.mastery("prediction_testing"))
            h.nextMorning()
            h.ensureToday()
            val restored = service(h).open()
            assertEquals(ready, restored)
            val changed = service.save(
                restored.copy(prediction = "rewrite the past", action = "new", confidenceBefore = 4)
            )
            assertEquals(ready, changed)
            assertEquals(MasteryLevel.NONE, h.mastery("prediction_testing"))
        } finally {
            h.close()
        }
    }

    @Test fun allOutcomesEarnExactlyOneEqualCompletionAndKeepHistory() = runBlocking {
        val h = harness()
        try {
            h.ensureToday()
            val service = service(h)
            for (outcome in 0..3) {
                val open = service.open()
                val ready = service.save(
                    open.copy(
                        prediction = "It may be difficult",
                        action = "Try for two minutes",
                        evidence = "Record what I finish",
                        confidenceBefore = 3
                    ),
                    prepare = true
                )
                h.nextMorning()
                h.ensureToday()
                val draft = ready.copy(
                    outcome = "Observed result",
                    comparison = outcome,
                    confidenceAfter = 3
                )
                val completed =
                    coroutineScope {
                        listOf(
                            async {
                                service.finish(draft)
                            },
                            async { service.finish(draft) }
                        ).map { it.await() }
                    }
                assertEquals(completed[0], completed[1])
                assertEquals(3, completed[0].confidenceAfter)
                assertEquals(outcome, completed[0].comparison)
                assertEquals(
                    outcome + 1,
                    h.observeTechniques().first().single {
                        it.techniqueId.value ==
                            "prediction_testing"
                    }.totalUses
                )
                assertEquals(
                    ActivityState.COMPLETED,
                    h.plans.activity(completed[0].activityId!!)!!.state
                )
            }
            assertEquals(4, RoomPredictionRepository(h.db.predictionDao()).observe().first().size)
            assertEquals(MasteryLevel.PRACTICED, h.mastery("prediction_testing"))
        } finally {
            h.close()
        }
    }

    @Test fun closingAndReopeningNeverInventEvidenceOrCredit() = runBlocking {
        val h = harness()
        try {
            h.ensureToday()
            val service = service(h)
            val first = service.open()
            assertEquals(first.id, service.open().id)
            val closed = service.close(first.id)
            assertTrue(closed.closed)
            assertNull(closed.completedAt)
            assertNotEquals(first.id, service.open().id)
            assertEquals(MasteryLevel.NONE, h.mastery("prediction_testing"))
            h.resetProgram()
            assertTrue(RoomPredictionRepository(h.db.predictionDao()).observe().first().isEmpty())
        } finally {
            h.close()
        }
    }

    @Test fun reconciliationPreservesStoredDaysAndUnlocksCatchupForReturningUsers() = runBlocking {
        for (day in listOf(1, 7, 14, 15, 16, 30)) {
            val h = harness(day)
            try {
                val before = h.ensureToday()
                h.prefs.update { it.copy(contentVersion = 2) }
                h.reconciler.reconcile()
                assertEquals(before, h.ensureToday())
                assertEquals(day, h.programDay())
                val states = h.states.all().associateBy { it.techniqueId.value }
                assertEquals(day >= 15, states.getValue("environment_design").unlocked)
                assertEquals(day >= 16, states.getValue("prediction_testing").unlocked)
                assertEquals(MasteryLevel.NONE, h.mastery("prediction_testing"))
            } finally {
                h.close()
            }
        }
    }

    /** ADR-0025: a content-version-4 user keeps stored days and progress; the four Mindset rows appear. */
    @Test fun mindsetUpgradeFromVersionFourKeepsProgressAndUnlocksReachedDays() = runBlocking {
        val mindset = listOf(
            17 to "morning_intention",
            18 to "evening_visualization",
            19 to "positive_moments",
            20 to "reframing_reaction"
        )
        for (day in listOf(3, 16, 18, 25)) {
            val h = harness(day)
            try {
                val before = h.ensureToday()
                val masteryBefore = h.mastery("two_minute_rule")
                h.prefs.update { it.copy(contentVersion = 4) }
                assertTrue(h.reconciler.reconcile())
                assertEquals(before, h.ensureToday())
                assertEquals(day, h.programDay())
                assertEquals(masteryBefore, h.mastery("two_minute_rule"))
                val states = h.states.all().associateBy { it.techniqueId.value }
                for ((intro, technique) in mindset) {
                    assertEquals(day >= intro, states.getValue(technique).unlocked)
                    assertEquals(MasteryLevel.NONE, h.mastery(technique))
                }
            } finally {
                h.close()
            }
        }
    }

    @Test fun environmentRequiresAppliedChangeNotJustPlanning() = runBlocking {
        val h = harness(15)
        try {
            val template = h.catalog.technique(id("environment_design"))!!.template!!
            val plan = mapOf(
                "behavior" to BlockValue.Text("start"),
                "obstacle" to BlockValue.Text("file"),
                "change" to BlockValue.Text("open file")
            )
            assertEquals(
                CompletionGate.FillBlocks,
                CompletionRules.evaluate(template.completionRule, template.blocks, plan)
            )
            assertEquals(
                CompletionGate.Ready,
                CompletionRules.evaluate(
                    template.completionRule,
                    template.blocks,
                    plan + ("applied" to BlockValue.Text("Opened it"))
                )
            )
        } finally {
            h.close()
        }
    }

    @Test fun breathingUsesMonotonicTimeAndStopsImmediately() {
        for (seconds in listOf(60, 120, 180)) {
            val pause = BreathingPause(seconds).start(1000)
            assertTrue(pause.inhaling(1000))
            assertFalse(pause.inhaling(5000))
            assertTrue(pause.inhaling(9000))
            assertFalse(pause.ended(1000 + seconds * 1000L - 1))
            assertTrue(pause.ended(1000 + seconds * 1000L))
            val stopped = pause.stop()
            assertNull(stopped.startedAt)
            assertFalse(stopped.ended(Long.MAX_VALUE))
        }
    }
}
