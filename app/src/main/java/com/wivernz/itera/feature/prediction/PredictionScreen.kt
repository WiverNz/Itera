@file:Suppress("ktlint:standard:max-line-length")

package com.wivernz.itera.feature.prediction

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wivernz.itera.R
import com.wivernz.itera.core.common.ObserveEffects
import com.wivernz.itera.core.common.currentLocale
import com.wivernz.itera.core.designsystem.component.ButtonKind
import com.wivernz.itera.core.designsystem.component.ChoiceChip
import com.wivernz.itera.core.designsystem.component.IteraButton
import com.wivernz.itera.core.designsystem.component.IteraCard
import com.wivernz.itera.core.designsystem.component.NoteField
import com.wivernz.itera.core.designsystem.component.ScreenColumn
import com.wivernz.itera.core.designsystem.component.TopBar
import com.wivernz.itera.core.designsystem.theme.Itera
import com.wivernz.itera.domain.model.PredictionExperiment
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun PredictionRoute(vm: PredictionViewModel, onClose: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    ObserveEffects(vm.close) { onClose() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.save() }
    PredictionScreen(
        state,
        vm::edit,
        vm::prepare,
        vm::review,
        vm::finish,
        vm::end,
        { if (state.loading) onClose() else vm.save(close = true) },
        vm::reload
    )
}

/** Four states replace seven prototype pages: prepare, ready, compare, read-only record. */
@Composable
fun PredictionScreen(
    state: PredictionUiState,
    onEdit: (PredictionExperiment) -> Unit,
    onPrepare: () -> Unit,
    onReview: () -> Unit,
    onFinish: () -> Unit,
    onEnd: () -> Unit,
    onClose: () -> Unit,
    onRetry: () -> Unit
) {
    val r = state.record
    var endDialog by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onClose)
    if (endDialog) {
        AlertDialog(
            onDismissRequest = { endDialog = false },
            title = { Text(stringResource(R.string.pt_end)) },
            text = { Text(stringResource(R.string.pt_end_body)) },
            confirmButton = {
                TextButton(onClick = {
                    endDialog = false
                    onEnd()
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    endDialog = false
                }) { Text(stringResource(R.string.pt_cancel)) }
            }
        )
    }
    androidx.compose.runtime.key(r.frozen, r.finished, state.reviewing) {
        ScreenColumn(gap = 22.dp, bottom = {
            if (!state.loading && !r.finished) {
                IteraButton(
                    stringResource(
                        when {
                            !r.frozen -> R.string.pt_save_try
                            !state.reviewing -> R.string.pt_record
                            else -> R.string.prediction_finish
                        }
                    ),
                    when {
                        !r.frozen -> onPrepare
                        !state.reviewing -> onReview
                        else -> onFinish
                    },
                    enabled = !state.busy && when {
                        !r.frozen -> r.canPrepare
                        !state.reviewing -> true
                        else -> r.canComplete
                    }
                )
            }
            IteraButton(
                stringResource(R.string.pt_save_leave),
                onClose,
                kind = ButtonKind.Ghost,
                enabled = !state.busy
            )
        }) {
            TopBar("", onClose)
            Text(
                stringResource(R.string.t_prediction_name),
                style = Itera.type.bodySmall,
                color = Itera.colors.ink2
            )
            if (state.failed) {
                Text(
                    stringResource(R.string.pt_save_failed),
                    style = Itera.type.body,
                    color = Itera.colors.ink
                )
                if (state.loading) IteraButton(stringResource(R.string.pt_retry), onRetry)
            }
            if (!state.loading) {
                Text(
                    stringResource(
                        when {
                            r.closed -> R.string.pt_closed
                            r.finished -> R.string.pt_reviewed
                            !r.frozen -> R.string.pt_plan
                            state.reviewing -> R.string.pt_compare
                            else -> R.string.pt_ready
                        }
                    ),
                    style = Itera.type.display,
                    color = Itera.colors.ink,
                    modifier = Modifier.semantics {
                        heading()
                    }
                )
                if (!r.frozen && !r.finished) {
                    Text(
                        stringResource(R.string.pt_intro),
                        style = Itera.type.body,
                        color = Itera.colors.ink2
                    )
                    PredictionField(R.string.pt_prediction, r.prediction) {
                        onEdit(r.copy(prediction = it))
                    }
                    Confidence(R.string.pt_before, r.confidenceBefore) {
                        onEdit(r.copy(confidenceBefore = it))
                    }
                    Text(
                        stringResource(R.string.pt_safe),
                        style = Itera.type.bodySmall,
                        color = Itera.colors.ink2
                    )
                    PredictionField(R.string.pt_action, r.action) { onEdit(r.copy(action = it)) }
                    PredictionField(R.string.pt_evidence, r.evidence) {
                        onEdit(r.copy(evidence = it))
                    }
                } else {
                    PredictionSummary(r)
                    when {
                        r.finished -> {
                            if (r.outcome.isNotBlank()) {
                                PredictionAnswer(
                                    R.string.pt_actual,
                                    r.outcome
                                )
                            }
                            if (r.comparison in
                                0..3
                            ) {
                                PredictionAnswer(
                                    R.string.pt_compare,
                                    stringResource(outcomes[r.comparison])
                                )
                            }
                            if (r.confidenceAfter >=
                                0
                            ) {
                                PredictionAnswer(
                                    R.string.pt_after,
                                    stringResource(confidences[r.confidenceAfter])
                                )
                            }
                            if (r.lesson.isNotBlank()) {
                                PredictionAnswer(
                                    R.string.pt_lesson,
                                    r.lesson
                                )
                            }
                        }
                        state.reviewing -> {
                            PredictionField(R.string.pt_outcome, r.outcome) {
                                onEdit(r.copy(outcome = it))
                            }
                            Text(
                                stringResource(R.string.pt_neutral),
                                style = Itera.type.body,
                                color = Itera.colors.ink2
                            )
                            PredictionChoices(outcomes, r.comparison) {
                                onEdit(r.copy(comparison = it))
                            }
                            Confidence(R.string.pt_after, r.confidenceAfter) {
                                onEdit(r.copy(confidenceAfter = it))
                            }
                            PredictionField(R.string.pt_lesson, r.lesson) {
                                onEdit(r.copy(lesson = it))
                            }
                        }
                        else -> {
                            Text(
                                stringResource(R.string.prediction_return),
                                style = Itera.type.body,
                                color = Itera.colors.ink2
                            )
                            IteraButton(stringResource(R.string.pt_end), {
                                endDialog = true
                            }, kind = ButtonKind.Ghost)
                        }
                    }
                }
                Text(
                    stringResource(R.string.prediction_credit),
                    style = Itera.type.bodySmall,
                    color = Itera.colors.ink2
                )
            }
        }
    }
}

private val confidences =
    listOf(R.string.pt_c0, R.string.pt_c1, R.string.pt_c2, R.string.pt_c3, R.string.pt_c4)
internal val outcomes =
    listOf(
        R.string.pt_supported,
        R.string.pt_contradicted,
        R.string.pt_mixed,
        R.string.pt_inconclusive
    )

@Composable
private fun PredictionField(label: Int, value: String, onChange: (String) -> Unit) {
    val text = stringResource(label)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text, style = Itera.type.label, color = Itera.colors.ink)
        NoteField(
            value,
            onChange,
            text,
            modifier = Modifier.semantics {
                contentDescription = text
            }
        )
    }
}

@Composable
private fun PredictionAnswer(label: Int, value: String) {
    IteraCard(gap = 8.dp) {
        Text(stringResource(label), style = Itera.type.bodySmall, color = Itera.colors.ink2)
        Text(value, style = Itera.type.userText, color = Itera.colors.ink)
    }
}

@Composable
private fun Confidence(label: Int, value: Int, onChange: (Int) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(value >= 0) }
    IteraButton(stringResource(label), { expanded = !expanded }, kind = ButtonKind.Ghost)
    if (expanded) {
        PredictionChoices(
            confidences + R.string.pt_not_rated,
            if (value <
                0
            ) {
                5
            } else {
                value
            }
        ) {
            onChange(if (it == 5) -1 else it)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PredictionChoices(labels: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { index, label ->
            ChoiceChip(stringResource(label), selected == index, {
                onSelect(index)
            }, singleSelect = true)
        }
    }
}

@Composable
private fun PredictionSummary(r: PredictionExperiment) {
    r.preparedAt?.let {
        val date = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
            .format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(currentLocale())
            )
        Text(
            stringResource(R.string.pt_prepared_on, date),
            style = Itera.type.bodySmall,
            color = Itera.colors.ink2
        )
    }
    PredictionAnswer(R.string.pt_prediction, r.prediction)
    if (r.confidenceBefore >=
        0
    ) {
        PredictionAnswer(R.string.pt_before, stringResource(confidences[r.confidenceBefore]))
    }
    PredictionAnswer(R.string.pt_action, r.action)
    PredictionAnswer(R.string.pt_evidence, r.evidence)
}
