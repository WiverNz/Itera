package com.itera.app.ui.expansion

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.unit.dp
import com.itera.app.R
import com.itera.app.model.Technique
import com.itera.app.ui.components.*
import com.itera.app.ui.theme.Itera
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay

@Composable
fun MindsetScreen(technique: Technique, onClose: () -> Unit, onFinish: (List<String>) -> Unit, onSkip: () -> Unit = onClose) {
    val labels = when (technique) {
        Technique.MorningIntention -> listOf(R.string.exercise_morning_intention_intention_label, R.string.exercise_morning_intention_action_label)
        Technique.EveningVisualization -> listOf(R.string.exercise_evening_visualization_goal_label, R.string.exercise_evening_visualization_scene_label, R.string.exercise_evening_visualization_process_label, R.string.exercise_evening_visualization_obstacle_label, R.string.exercise_evening_visualization_action_label, R.string.exercise_evening_visualization_reflection_label)
        Technique.PositiveMoments -> listOf(R.string.exercise_positive_moments_moments_label, R.string.exercise_positive_moments_contribution_label)
        Technique.ReframingReaction -> listOf(R.string.exercise_reframing_reaction_situation_label, R.string.exercise_reframing_reaction_reaction_label, R.string.exercise_reframing_reaction_perspective_label, R.string.exercise_reframing_reaction_control_label, R.string.exercise_reframing_reaction_lesson_label, R.string.exercise_reframing_reaction_action_label)
        else -> emptyList()
    }
    var answers by rememberSaveable(technique) { mutableStateOf(List(labels.size) { "" }) }
    var end by rememberSaveable(technique) { mutableStateOf(0L) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(end) { while (end > 0 && now < end) { now = System.currentTimeMillis(); delay(1000) } }
    val required = when (technique) {
        Technique.MorningIntention, Technique.PositiveMoments -> listOf(0)
        Technique.EveningVisualization -> listOf(0, 4, 5)
        else -> listOf(0, 1, 2, 3, 5)
    }
    ScreenColumn(gap = 22.dp, bottom = {
        IteraButton(stringResource(R.string.two_finish), { onFinish(answers) }, enabled = required.all { answers[it].isNotBlank() })
        IteraButton(stringResource(R.string.practice_skip), onSkip, kind = ButtonKind.Ghost)
    }) {
        TopBar(stringResource(technique.title), onClose)
        VoiceCommandPill(androidx.compose.ui.Modifier.align(androidx.compose.ui.Alignment.End))
        Text(stringResource(R.string.mindset_optional), style = Itera.type.bodySmall, color = Itera.colors.ink2)
        if (technique == Technique.MorningIntention) {
            Text(stringResource(R.string.intention_read), style = Itera.type.body, color = Itera.colors.ink2)
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                stringArrayResource(R.array.morning_intentions).forEach { suggestion ->
                    ChoiceChip(suggestion, answers[0] == suggestion, { answers = answers.toMutableList().also { it[0] = suggestion } }, singleSelect = true)
                }
            }
        }
        if (technique == Technique.EveningVisualization) {
            Text(stringResource(R.string.visualization_guidance), style = Itera.type.body, color = Itera.colors.ink2)
            val left = if (end > 0) ((end - now + 999) / 1000).coerceIn(0, 300).toInt() else 0
            if (end > 0 && left > 0) {
                Text("%d:%02d".format(left / 60, left % 60), style = Itera.type.title, color = Itera.colors.ink)
                IteraButton(stringResource(R.string.visualization_stop), { end = 0 }, kind = ButtonKind.Secondary)
            } else {
                // Expiry is neutral: say so once and offer another round.
                if (end > 0) Text(stringResource(R.string.visualization_done), style = Itera.type.body, color = Itera.colors.ink2,
                    modifier = androidx.compose.ui.Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                IteraButton(stringResource(R.string.visualization_start), { end = System.currentTimeMillis() + 300_000 }, kind = ButtonKind.Secondary)
            }
        }
        if (technique == Technique.PositiveMoments) Text(stringResource(R.string.exercise_positive_moments_how_label), style = Itera.type.body, color = Itera.colors.ink2)
        if (technique == Technique.ReframingReaction) Text(stringResource(R.string.exercise_reframing_reaction_how_label), style = Itera.type.body, color = Itera.colors.ink2)
        labels.forEachIndexed { index, label ->
            Text(stringResource(label), style = Itera.type.title, color = Itera.colors.ink)
            NoteField(answers[index], { text -> answers = answers.mapIndexed { i, old -> if (i == index) text.take(4000) else old } }, stringResource(label), minLines = 2, dictation = true)
        }
    }
}
