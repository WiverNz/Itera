package com.wivernz.itera.feature.exercise.runner

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.wivernz.itera.R
import com.wivernz.itera.core.designsystem.component.ButtonKind
import com.wivernz.itera.core.designsystem.component.Eyebrow
import com.wivernz.itera.core.designsystem.component.IteraButton
import com.wivernz.itera.core.designsystem.theme.Itera
import com.wivernz.itera.domain.model.BlockValue
import com.wivernz.itera.domain.model.ExerciseBlock
import com.wivernz.itera.feature.exercise.template.TemplateActions
import com.wivernz.itera.feature.exercise.template.formatStopwatch

@Composable
fun PreparedTasks(state: ExerciseRunnerUiState, actions: TemplateActions) {
    val items = (state.values["tasks"] as? BlockValue.Items)?.items.orEmpty()
    val started =
        (state.values["__task_started"] as? BlockValue.Text)?.text ==
            ExerciseRunnerViewModel.TASK_STARTED
    val active = (state.values["__task_active"] as? BlockValue.Text)?.text.orEmpty()
    if (!started) {
        Text(
            stringResource(R.string.task_prepare),
            style = Itera.type.body,
            color = Itera.colors.ink2
        )
        items.forEachIndexed { index, item ->
            // Each row is named by its position so TalkBack does not read "add another task" or
            // several identical "Remove task" buttons.
            val position = stringResource(R.string.task_progress, index + 1, items.size)
            val removeNamed = stringResource(R.string.task_remove_named, position)
            CappedNoteField(
                item.label,
                { actions.onEditTask("tasks", item.id, it) },
                position,
                minLines = 1,
                modifier = Modifier.testTag("Task_${item.id}")
            )
            IteraButton(
                stringResource(R.string.task_remove),
                {
                    actions.onRemoveTask("tasks", item.id)
                },
                kind = ButtonKind.Ghost,
                modifier = Modifier.semantics { contentDescription = removeNamed }
            )
        }
        val block = state.blocks.filterIsInstance<ExerciseBlock.Checklist>().single()
        if (items.size < block.maxItems) {
            CappedNoteField(
                state.pendingItems["tasks"].orEmpty(),
                {
                    actions.onPendingItem("tasks", it)
                },
                block.addItemLabel,
                minLines = 1,
                modifier = Modifier.testTag("AddItem_tasks"),
                onAdd = { actions.onAddItem(block) },
                onDone = { actions.onAddItem(block) }
            )
        }
    }
    val next = items.firstOrNull { !it.done && it.elapsedSeconds == null }
    val current = items.firstOrNull { it.id == active } ?: next.takeIf { started }
    if (current != null) {
        Eyebrow(
            stringResource(R.string.task_progress, items.indexOf(current) + 1, items.size),
            modifier = Modifier.testTag("TaskProgress")
        )
        Text(current.label, style = Itera.type.title, color = Itera.colors.ink)
    }
    if (active.isNotBlank()) {
        val remaining = (TASK_SECONDS - (state.elapsed[active] ?: 0)).coerceIn(0, TASK_SECONDS)
        Text(
            formatStopwatch(remaining),
            style = Itera.type.title,
            color = Itera.colors.ink,
            modifier = Modifier.testTag("TaskCountdown")
        )
        if (remaining == 0) {
            // Announced once by TalkBack; expiry is neutral, not a failure.
            Text(
                stringResource(R.string.task_expired),
                style = Itera.type.body,
                color = Itera.colors.ink2,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        IteraButton(stringResource(R.string.task_done), { actions.onToggleItem("tasks", active) })
        if (remaining == 0) {
            IteraButton(
                stringResource(R.string.task_next),
                actions::onContinueTask,
                kind = ButtonKind.Secondary
            )
        }
    } else if (next != null) {
        IteraButton(
            stringResource(R.string.task_start),
            actions::onStartTask,
            enabled = items.size >= 2 && items.all { it.label.isNotBlank() },
            modifier = Modifier.testTag("TaskStart")
        )
    } else if (started) {
        Text(
            stringResource(R.string.task_all_handled),
            style = Itera.type.body,
            color = Itera.colors.ink2
        )
    }
}

private const val TASK_SECONDS = 120
