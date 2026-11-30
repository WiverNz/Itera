package com.itera.app.ui.expansion

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.itera.app.R
import com.itera.app.ui.components.*
import com.itera.app.ui.theme.Itera

@Composable
fun EnvironmentScreen(onClose: () -> Unit, onFinish: () -> Unit) {
    var answers by rememberSaveable { mutableStateOf(List(5) { "" }) }
    val labels = listOf(R.string.exercise_environment_design_behavior_label, R.string.exercise_environment_design_obstacle_label,
        R.string.exercise_environment_design_change_label, R.string.exercise_environment_design_applied_label, R.string.exercise_environment_design_evaluation_label)
    val hints = listOf(R.string.exercise_environment_design_behavior_placeholder, R.string.exercise_environment_design_obstacle_placeholder,
        R.string.exercise_environment_design_change_placeholder, R.string.exercise_environment_design_applied_placeholder, R.string.exercise_environment_design_evaluation_placeholder)
    ScreenColumn(gap = androidx.compose.ui.unit.Dp(22f), bottom = { IteraButton(stringResource(R.string.two_finish), onFinish, enabled = answers.take(4).all { it.isNotBlank() }) }) {
        TopBar(stringResource(R.string.t_environment_name), onClose)
        VoiceCommandPill(androidx.compose.ui.Modifier.align(androidx.compose.ui.Alignment.End))
        labels.forEachIndexed { index, label ->
            Text(stringResource(label), style = Itera.type.title, color = Itera.colors.ink)
            NoteField(answers[index], { text -> answers = answers.mapIndexed { i, old -> if (i == index) text.take(4000) else old } }, stringResource(hints[index]))
        }
    }
}
