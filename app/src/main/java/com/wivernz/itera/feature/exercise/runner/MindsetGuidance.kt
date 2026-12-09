@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.wivernz.itera.feature.exercise.runner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wivernz.itera.R
import com.wivernz.itera.core.designsystem.component.ButtonKind
import com.wivernz.itera.core.designsystem.component.ChoiceChip
import com.wivernz.itera.core.designsystem.component.IteraButton
import com.wivernz.itera.core.designsystem.theme.Itera
import com.wivernz.itera.domain.model.BlockValue
import com.wivernz.itera.domain.model.Skill
import com.wivernz.itera.feature.exercise.template.TemplateActions
import com.wivernz.itera.feature.exercise.template.formatStopwatch

@Composable
fun MindsetGuidance(state: ExerciseRunnerUiState, actions: TemplateActions) {
    if (state.skill != Skill.MINDSET) return
    Text(
        stringResource(R.string.mindset_optional),
        style = Itera.type.bodySmall,
        color = Itera.colors.ink2
    )
    if (state.techniqueId == "morning_intention") {
        Text(
            stringResource(R.string.intention_read),
            style = Itera.type.body,
            color = Itera.colors.ink2
        )
        val current = (state.values["intention"] as? BlockValue.Text)?.text
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            stringArrayResource(R.array.morning_intentions).forEach { suggestion ->
                ChoiceChip(
                    suggestion,
                    selected = current == suggestion,
                    onClick = { actions.onText("intention", suggestion) },
                    singleSelect = true
                )
            }
        }
    }
    if (state.techniqueId == "evening_visualization") {
        Text(
            stringResource(R.string.visualization_guidance),
            style = Itera.type.body,
            color = Itera.colors.ink2
        )
        val end = (state.values["__visual_end"] as? BlockValue.Text)?.text?.toLongOrNull()
        val seconds = end?.let { ((it - state.nowMillis + 999) / 1000).coerceIn(0, 300).toInt() }
        if (seconds != null && seconds > 0) {
            Text(formatStopwatch(seconds), style = Itera.type.title, color = Itera.colors.ink)
            IteraButton(stringResource(R.string.visualization_stop), {
                actions.onVisualization(false)
            }, kind = ButtonKind.Secondary)
        } else {
            // Expiry, also while the app was closed, is neutral: say so and offer another round.
            if (seconds != null) {
                Text(
                    stringResource(R.string.visualization_done),
                    style = Itera.type.body,
                    color = Itera.colors.ink2,
                    modifier = Modifier
                        .semantics { liveRegion = LiveRegionMode.Polite }
                        .testTag("VisualizationDone")
                )
            }
            IteraButton(stringResource(R.string.visualization_start), {
                actions.onVisualization(true)
            }, kind = ButtonKind.Secondary)
        }
    }
}
