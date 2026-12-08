package com.wivernz.itera.feature.prediction

import androidx.lifecycle.SavedStateHandle
import com.wivernz.itera.data.repository.RoomPredictionRepository
import com.wivernz.itera.domain.EngineHarness
import com.wivernz.itera.domain.model.PredictionExperiment
import com.wivernz.itera.domain.model.UserPreferences
import com.wivernz.itera.domain.repository.PredictionRepository
import com.wivernz.itera.domain.training.PredictionExperiments
import com.wivernz.itera.feature.MainDispatcherRule
import com.wivernz.itera.feature.await
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PredictionViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun queuedEditsFreezeThenResumeAfterLoadFailureWithoutLosingEvidence() = runBlocking {
        val h = EngineHarness(initialPreferences = UserPreferences(currentProgramDay = 16))
        try {
            h.ensureToday()
            val records = RoomPredictionRepository(h.db.predictionDao())
            val experiments = PredictionExperiments(
                records,
                h.plans,
                h.states,
                h.ensureToday,
                h.complete,
                h.tx,
                h.clock,
                h.prefs
            )
            val saved = SavedStateHandle()
            val vm = main.track(PredictionViewModel(saved, records, experiments))
            val initial = vm.state.await { !it.loading }.record
            vm.edit(initial.copy(prediction = "Starting may be hard"))
            vm.edit(vm.state.value.record.copy(action = "Try a heading"))
            vm.edit(vm.state.value.record.copy(evidence = "Whether a heading is written"))
            vm.prepare()
            val frozen = vm.state.await { it.record.frozen }.record
            assertEquals("Starting may be hard", records.get(frozen.id)!!.prediction)
            main.clearViewModels()
            h.nextMorning()
            var fail = true
            val flaky = object : PredictionRepository by records {
                override suspend fun get(id: Long): PredictionExperiment? {
                    check(!fail)
                    return records.get(id)
                }
            }
            val restored = main.track(PredictionViewModel(saved, flaky, experiments))
            assertTrue(restored.state.await { it.failed }.loading)
            fail = false
            restored.reload()
            assertEquals(frozen, restored.state.await { !it.loading }.record)
            restored.review()
            restored.edit(frozen.copy(outcome = "One heading written", comparison = 1))
            restored.finish()
            val completed = restored.state.await { it.record.finished }.record
            assertFalse(completed.closed)
            assertEquals("One heading written", records.get(frozen.id)!!.outcome)
            restored.edit(completed.copy(prediction = "Changed after completion"))
            assertEquals(frozen.prediction, restored.state.value.record.prediction)
        } finally {
            main.clearViewModels()
            h.close()
        }
    }
}
