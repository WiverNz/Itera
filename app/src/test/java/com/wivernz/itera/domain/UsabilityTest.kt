package com.wivernz.itera.domain

import com.wivernz.itera.data.repository.RoomPredictionRepository
import com.wivernz.itera.domain.focus.BreathingMode
import com.wivernz.itera.domain.focus.BreathingPause
import com.wivernz.itera.domain.focus.BreathingPhase
import com.wivernz.itera.domain.model.ActivityResult
import com.wivernz.itera.domain.model.MasteryLevel
import com.wivernz.itera.domain.model.TechniqueId
import com.wivernz.itera.domain.model.UserPreferences
import com.wivernz.itera.domain.training.PredictionExperiments
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UsabilityTest {
    @Test fun accessOverrideDoesNotInventProgressAndCanBeDisabled() = runBlocking {
        for (day in listOf(1, 9)) {
            val h =
                EngineHarness(
                    initialPreferences = UserPreferences(
                        onboardingCompleted = true,
                        currentProgramDay = day
                    )
                )
            try {
                val plan = h.ensureToday()
                val before = h.states.all()
                val progress = h.observeProgress().first()
                h.prefs.update { it.copy(unlockAllTechniques = true) }
                assertTrue(h.observeTechniques().first().all { it.unlocked })
                assertEquals(before, h.states.all())
                assertEquals(progress, h.observeProgress().first())
                assertEquals(plan, h.plans.day(plan.id))
                val id = h.addManual(TechniqueId("environment_design")).getOrThrow()
                val prediction =
                    PredictionExperiments(
                        RoomPredictionRepository(h.db.predictionDao()),
                        h.plans,
                        h.states,
                        h.ensureToday,
                        h.complete,
                        h.tx,
                        h.clock,
                        h.prefs
                    )
                assertTrue(prediction.open().id > 0)
                assertEquals(before, h.states.all())
                h.complete(id, ActivityResult.Template(emptyMap())).getOrThrow()
                val earned = h.observeTechniques().first().first {
                    it.techniqueId.value ==
                        "environment_design"
                }
                assertEquals(MasteryLevel.MET, earned.level)
                assertEquals(1, earned.totalUses)
                h.prefs.update { it.copy(unlockAllTechniques = false) }
                val after = h.observeTechniques().first()
                assertTrue(after.first { it.techniqueId.value == "environment_design" }.unlocked)
                assertFalse(after.first { it.techniqueId.value == "prediction_testing" }.unlocked)
                assertTrue(h.addManual(TechniqueId("prediction_testing")).isFailure)
                assertEquals(day, h.prefs.state.value.currentProgramDay)
            } finally {
                h.close()
            }
        }
    }

    @Test fun boxBreathingHasFourEqualPhasesAndStableHolds() {
        val pause = BreathingPause(mode = BreathingMode.BOX).start(1000)
        val phases =
            listOf(
                BreathingPhase.INHALE,
                BreathingPhase.HOLD_IN,
                BreathingPhase.EXHALE,
                BreathingPhase.HOLD_OUT
            )
        phases.forEachIndexed { index, phase ->
            assertEquals(phase, pause.phase(1000 + index * 4000L))
            assertEquals(phase, pause.phase(4999 + index * 4000L))
        }
        assertEquals(BreathingPhase.INHALE, pause.phase(17000))
        assertEquals(1f, pause.expansion(7000))
        assertEquals(0f, pause.expansion(15000))
        assertFalse(pause.ended(60999))
        assertTrue(pause.ended(61000))
        assertNull(pause.stop().startedAt)
    }
}
