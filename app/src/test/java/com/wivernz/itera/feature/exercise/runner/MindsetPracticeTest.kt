@file:Suppress("ktlint:standard:max-line-length")

package com.wivernz.itera.feature.exercise.runner

import com.wivernz.itera.domain.EngineHarness
import com.wivernz.itera.domain.model.ActivityResult
import com.wivernz.itera.domain.model.ActivitySource
import com.wivernz.itera.domain.model.ActivityState
import com.wivernz.itera.domain.model.BlockValue
import com.wivernz.itera.domain.model.ExerciseBlock
import com.wivernz.itera.domain.model.ExerciseType
import com.wivernz.itera.domain.model.Skill
import com.wivernz.itera.domain.model.TechniqueId
import com.wivernz.itera.feature.MainDispatcherRule
import com.wivernz.itera.feature.await
import com.wivernz.itera.feature.awaitFirst
import com.wivernz.itera.feature.eventually
import com.wivernz.itera.feature.exercise.template.CompletionGate
import com.wivernz.itera.feature.plant
import com.wivernz.itera.feature.progress.resultText
import com.wivernz.itera.feature.reflectionViewModel
import com.wivernz.itera.feature.runnerViewModel
import java.time.Duration
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MindsetPracticeTest {
    @get:Rule val main = MainDispatcherRule()
    private val h = EngineHarness()

    @After fun close() {
        main.clearViewModels()
        h.close()
    }

    private fun add(vm: ExerciseRunnerViewModel, text: String) {
        val block = vm.state.value.blocks.filterIsInstance<ExerciseBlock.Checklist>().single()
        vm.setPendingItem("tasks", text)
        vm.addItem("tasks", block)
    }

    @Test fun preparationCanBeEditedRemovedAndRestoredWithoutStarting() {
        val id = h.plant("two_minute_rule", ExerciseType.TEMPLATE)
        val vm = h.runnerViewModel(id)
        vm.state.await { !it.loading }
        vm.enterRun()
        add(vm, "First")
        add(vm, "Remove me")
        vm.editTask("tasks", "1", "Edited")
        vm.removeTask("tasks", "2")
        vm.setPendingItem("tasks", "Unfinished typing")
        h.clock.advance(Duration.ofMinutes(10))
        vm.startTask() // only one task: preparation stays open
        assertTrue(vm.state.value.elapsed.isEmpty())
        vm.flushDraft()
        eventually { runBlocking { h.plans.draft(id) } }
        val restored = h.runnerViewModel(id).state.await { !it.loading }
        assertEquals("Unfinished typing", restored.pendingItems["tasks"])
        val item = (restored.values["tasks"] as BlockValue.Items).items.single()
        assertEquals("Edited", item.label)
        assertNull(item.elapsedSeconds)
        assertFalse(item.done)
        assertEquals(CompletionGate.FillBlocks, restored.gate)
    }

    @Test fun backgroundDeadlineSurvivesRecreationAndExpiryIsNotTaskCompletion() {
        val id = h.plant("two_minute_rule", ExerciseType.TEMPLATE)
        val vm = h.runnerViewModel(id)
        vm.state.await { !it.loading }
        vm.enterRun()
        add(vm, "First")
        add(vm, "Second")
        vm.startTask()
        eventually {
            (
                runBlocking {
                    h.plans.draft(id)
                } as? ActivityResult.Template
                )?.values?.get("__task_active")
        }
        h.clock.advance(Duration.ofSeconds(75))
        val restored = h.runnerViewModel(id)
        assertEquals(75, restored.state.await { !it.loading }.elapsed["1"])
        restored.editTask("tasks", "1", "Cannot change a running task")
        h.clock.advance(Duration.ofSeconds(60))
        restored.continueTask()
        val first = (restored.state.value.values["tasks"] as BlockValue.Items).items.first()
        assertFalse(first.done)
        assertEquals("First", first.label)
        assertEquals(120, first.elapsedSeconds)
        assertEquals(CompletionGate.Ready, restored.state.value.gate)
        restored.startTask()
        assertEquals(0, restored.state.value.elapsed["2"])
        h.clock.advance(Duration.ofSeconds(12))
        restored.toggleItem("tasks", "2")
        restored.finish()
        restored.effects.awaitFirst()
        val result = runBlocking { h.plans.activity(id) }!!.result as ActivityResult.Template
        assertEquals(
            listOf(false, true),
            (result.values.getValue("tasks") as BlockValue.Items).items.map {
                it.done
            }
        )
        assertTrue(result.values.keys.none { it.startsWith("__") })
    }

    @Test fun fourFlowsPersistAnswersCompleteAndAppearInHistory() = runBlocking {
        listOf(
            "morning_intention",
            "evening_visualization",
            "positive_moments",
            "reframing_reaction"
        ).forEach { technique ->
            val id = h.plant(technique, ExerciseType.TEMPLATE)
            val vm = h.runnerViewModel(id)
            val state = vm.state.await { !it.loading }
            assertEquals(Skill.MINDSET, state.skill)
            assertEquals(CompletionGate.FillBlocks, state.gate)
            vm.enterRun()
            state.blocks.filterIsInstance<ExerciseBlock.TextInput>().forEach {
                vm.setText(
                    it.key,
                    if (it.key ==
                        "moments"
                    ) {
                        "A kind conversation\nA colleague helped"
                    } else {
                        "My ${it.key}"
                    }
                )
            }
            vm.flushDraft()
            eventually { runBlocking { h.plans.draft(id) } }
            val restored = h.runnerViewModel(id)
            assertEquals(
                vm.state.value.values,
                restored.state.await {
                    !it.loading
                }.values.filterKeys { !it.startsWith("__pending_") }
            )
            assertEquals(CompletionGate.Ready, restored.state.value.gate)
            restored.finish()
            restored.effects.awaitFirst()
            val activity = h.plans.activity(id)!!
            assertEquals(ActivityState.COMPLETED, activity.state)
            assertTrue(
                resultText(activity.result).any {
                    it.contains(
                        if (technique ==
                            "positive_moments"
                        ) {
                            "A kind conversation"
                        } else {
                            "My "
                        }
                    )
                }
            )
            assertTrue(
                h.progress.techniqueFacts().any {
                    it.techniqueId.value == technique &&
                        it.totalUses == 1
                }
            )
        }
    }

    @Test fun optionalFieldsAreOptionalAndJournalHasNoFixedQuota() {
        listOf(
            "morning_intention" to "intention",
            "positive_moments" to "moments"
        ).forEach { (technique, key) ->
            val vm = h.runnerViewModel(h.plant(technique, ExerciseType.TEMPLATE))
            vm.state.await { !it.loading }
            vm.setText(key, "Just one thing")
            assertEquals(CompletionGate.Ready, vm.state.value.gate)
        }
    }

    @Test fun skippingEachExerciseDoesNotGrantPractice() = runBlocking {
        listOf(
            "two_minute_rule",
            "morning_intention",
            "evening_visualization",
            "positive_moments",
            "reframing_reaction"
        ).forEach { technique ->
            val id = h.plant(technique, ExerciseType.TEMPLATE)
            val vm = h.runnerViewModel(id)
            vm.state.await { !it.loading }
            vm.skipExercise()
            assertEquals(ExerciseRunnerEffect.Skipped, vm.effects.awaitFirst())
            assertEquals(ActivityState.SKIPPED, h.plans.activity(id)!!.state)
            assertTrue(
                h.progress.techniqueFacts().none {
                    it.techniqueId.value == technique &&
                        it.totalUses > 0
                }
            )
        }
    }

    @Test fun visualizationOnlyStartsExplicitlyAndRestoresItsDeadline() {
        val id = h.plant("evening_visualization", ExerciseType.TEMPLATE)
        val vm = h.runnerViewModel(id)
        assertNull(vm.state.await { !it.loading }.values["__visual_end"])
        vm.enterRun()
        vm.visualization(true)
        val expected = vm.state.value.values["__visual_end"]
        eventually {
            (
                runBlocking {
                    h.plans.draft(id)
                } as? ActivityResult.Template
                )?.values?.get("__visual_end")
        }
        h.clock.advance(Duration.ofMinutes(2))
        val restored = h.runnerViewModel(id)
        assertEquals(expected, restored.state.await { !it.loading }.values["__visual_end"])
        restored.visualization(false)
        assertEquals(BlockValue.Text(""), restored.state.value.values["__visual_end"])
        assertEquals(CompletionGate.FillBlocks, restored.state.value.gate)
    }

    @Test fun libraryResumesDraftAcrossDaysWithoutResettingProgramOrReplayingCompletedEntry() =
        runBlocking {
            val id = h.plant("morning_intention", ExerciseType.TEMPLATE)
            val draft = ActivityResult.Template(
                mapOf("intention" to BlockValue.Text("One small step"))
            )
            h.plans.saveDraft(id, draft)
            assertEquals(id, h.addManual(TechniqueId("morning_intention")).getOrThrow())
            h.nextMorning()
            val resumed = h.addManual(TechniqueId("morning_intention")).getOrThrow()
            assertTrue(resumed != id)
            assertEquals(draft, h.plans.draft(resumed))
            h.complete(resumed, draft).getOrThrow()
            val fresh = h.addManual(TechniqueId("morning_intention")).getOrThrow()
            assertNull(h.plans.draft(fresh))
            assertEquals(1, h.programDay())
        }

    @Test fun todaysMorningIntentionIsShownInReflectionWithoutAnExtraStep() = runBlocking {
        val reflection = h.ensureToday().activities.single {
            it.source == ActivitySource.REFLECTION
        }.id
        assertNull(h.reflectionViewModel(reflection).state.await { !it.loading }.morningIntention)
        val id = h.plant("morning_intention", ExerciseType.TEMPLATE)
        h.complete(
            id,
            ActivityResult.Template(
                mapOf("intention" to BlockValue.Text("Focus on what I can influence"))
            )
        ).getOrThrow()
        val state = h.reflectionViewModel(reflection).state.await { !it.loading }
        assertEquals("Focus on what I can influence", state.morningIntention)
        assertEquals(0, state.step)
        // the next day's reflection does not carry yesterday's intention
        h.nextMorning()
        val tomorrow = h.ensureToday().activities.single {
            it.source == ActivitySource.REFLECTION
        }.id
        assertNull(h.reflectionViewModel(tomorrow).state.await { !it.loading }.morningIntention)
    }
}
