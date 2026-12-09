package com.wivernz.itera.quality

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.wivernz.itera.TestLogger
import com.wivernz.itera.core.common.RuntimeChecks
import com.wivernz.itera.data.catalog.AssetTechniqueCatalogRepository
import com.wivernz.itera.data.catalog.ResourceCatalogStrings
import com.wivernz.itera.data.fileAssets
import com.wivernz.itera.domain.MemoryCatalogCache
import com.wivernz.itera.domain.model.BlockValue
import com.wivernz.itera.domain.model.ChecklistItem
import com.wivernz.itera.domain.model.ExerciseBlock
import com.wivernz.itera.domain.model.TechniqueId
import com.wivernz.itera.feature.exercise.runner.ExerciseBody
import com.wivernz.itera.feature.exercise.runner.ExerciseRunScreen
import com.wivernz.itera.feature.exercise.runner.ExerciseRunnerUiState
import com.wivernz.itera.feature.exercise.template.CompletionGate
import com.wivernz.itera.feature.exercise.template.TemplateActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

internal val mindsetScreens =
    listOf(
        "MorningIntention",
        "EveningVisualization",
        "PositiveMoments",
        "ReframingReaction",
        "TaskPreparation",
        "TaskRunning",
        "TaskExpired"
    )

@Composable
internal fun MindsetFixture(name: String) {
    val context = LocalContext.current
    val technique = remember(context, name) {
        val id = when (name) {
            "MorningIntention" -> "morning_intention"
            "EveningVisualization" -> "evening_visualization"
            "PositiveMoments" -> "positive_moments"
            "ReframingReaction" -> "reframing_reaction"
            else -> "two_minute_rule"
        }
        runBlocking {
            AssetTechniqueCatalogRepository(
                fileAssets,
                ResourceCatalogStrings(context),
                MemoryCatalogCache(),
                RuntimeChecks(true),
                TestLogger(),
                Dispatchers.Unconfined
            )
                .technique(TechniqueId(id))!!
        }
    }
    val values = if (name.startsWith("Task")) {
        mapOf(
            "tasks" to
                BlockValue.Items(
                    listOf(
                        ChecklistItem("1", "Send the short reply", false, null),
                        ChecklistItem("2", "Put the book away", false, null)
                    )
                )
        ) +
            if (name !=
                "TaskPreparation"
            ) {
                mapOf(
                    "__task_started" to BlockValue.Text("true"),
                    "__task_active" to BlockValue.Text("1")
                )
            } else {
                emptyMap()
            }
    } else {
        emptyMap()
    }
    ExerciseRunScreen(
        ExerciseRunnerUiState(
            loading = false, techniqueId = technique.id.value,
            name = technique.name, skill = technique.skill, body = ExerciseBody.Template,
            blocks = technique.template!!.blocks, values = values,
            elapsed = if (name == "TaskExpired") mapOf("1" to 120) else mapOf("1" to 45),
            gate = CompletionGate.FillBlocks
        ),
        FixtureActions,
        {},
        {}
    )
}

private object FixtureActions : TemplateActions {
    override fun onText(key: String, text: String) = Unit
    override fun onPendingItem(key: String, text: String) = Unit
    override fun onAddItem(block: ExerciseBlock.Checklist) = Unit
    override fun onToggleItem(key: String, itemId: String) = Unit
    override fun onChoiceOption(key: String, index: Int, text: String) = Unit
    override fun onChoose(key: String, index: Int) = Unit
    override fun onListItem(key: String, primary: Boolean, index: Int, text: String) = Unit
    override fun onToggleChip(key: String, option: String, max: Int) = Unit
    override fun onChipCustom(key: String, text: String) = Unit
}
