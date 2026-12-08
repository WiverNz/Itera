package com.wivernz.itera.feature.focus

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.wivernz.itera.R
import com.wivernz.itera.core.designsystem.component.ButtonKind
import com.wivernz.itera.core.designsystem.component.ChoiceChip
import com.wivernz.itera.core.designsystem.component.IteraButton
import com.wivernz.itera.core.designsystem.component.ScreenColumn
import com.wivernz.itera.core.designsystem.component.TopBar
import com.wivernz.itera.core.designsystem.theme.Itera
import com.wivernz.itera.core.designsystem.theme.LocalReduceMotion
import com.wivernz.itera.domain.focus.BreathingMode
import com.wivernz.itera.domain.focus.BreathingPause
import com.wivernz.itera.domain.focus.BreathingPhase
import kotlinx.coroutines.delay

@Composable
fun BreathingPauseRoute(onClose: () -> Unit) {
    var pause by remember { mutableStateOf(BreathingPause()) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var stopped by remember { mutableStateOf(false) }
    fun stop() {
        pause = pause.stop()
        stopped = true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { stop() }
    BackHandler {
        stop()
        onClose()
    }
    LaunchedEffect(pause.startedAt) {
        while (pause.startedAt != null) {
            now = SystemClock.elapsedRealtime()
            if (pause.ended(now)) {
                stop()
                break
            }
            delay(100)
        }
    }
    BreathingPauseScreen(pause, now, stopped, { pause = pause.copy(durationSeconds = it) }, {
        now = SystemClock.elapsedRealtime()
        stopped = false
        pause = pause.start(now)
    }, ::stop, {
        stop()
        onClose()
    }, onMode = { pause = pause.copy(mode = it) })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreathingPauseScreen(
    pause: BreathingPause,
    now: Long,
    stopped: Boolean,
    onDuration: (Int) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onClose: () -> Unit,
    onMode: (BreathingMode) -> Unit = {}
) {
    val c = Itera.colors
    val running = pause.startedAt != null
    val reduced = LocalReduceMotion.current
    ScreenColumn(gap = 22.dp, bottom = {
        IteraButton(
            stringResource(if (running) R.string.breath_stop else R.string.breath_start),
            if (running) onStop else onStart
        )
        IteraButton(stringResource(R.string.action_back), onClose, kind = ButtonKind.Ghost)
    }) {
        TopBar("", onClose)
        Text(
            stringResource(R.string.breath_title),
            style = Itera.type.display,
            color = c.ink,
            modifier = Modifier.semantics {
                heading()
            }
        )
        Text(stringResource(R.string.breath_safety), style = Itera.type.bodySmall, color = c.ink2)
        if (!running) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BreathingMode.entries.forEach { mode ->
                    ChoiceChip(
                        stringResource(
                            if (mode ==
                                BreathingMode.BOX
                            ) {
                                R.string.breath_box
                            } else {
                                R.string.breath_gentle
                            }
                        ),
                        pause.mode == mode,
                        { onMode(mode) },
                        singleSelect = true
                    )
                }
            }
            Text(
                stringResource(
                    if (pause.mode ==
                        BreathingMode.BOX
                    ) {
                        R.string.breath_box_how
                    } else {
                        R.string.breath_gentle_how
                    }
                ),
                style = Itera.type.body,
                color = c.ink2
            )

            FlowRow(
                Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(R.string.breath_1, R.string.breath_2, R.string.breath_3).forEachIndexed {
                        index,
                        label
                    ->
                    ChoiceChip(stringResource(label), pause.durationSeconds == (index + 1) * 60, {
                        onDuration((index + 1) * 60)
                    }, singleSelect = true)
                }
            }
        }
        Text(
            stringResource(
                when {
                    running -> when (pause.phase(now)) {
                        BreathingPhase.INHALE -> R.string.breath_in
                        BreathingPhase.HOLD_IN -> R.string.breath_hold_in
                        BreathingPhase.EXHALE -> R.string.breath_out
                        BreathingPhase.HOLD_OUT -> R.string.breath_hold_out
                    }
                    stopped -> R.string.breath_done
                    else -> R.string.breath_sub
                }
            ),
            style = Itera.type.title,
            color = c.ink,
            modifier = Modifier.semantics {
                liveRegion =
                    LiveRegionMode.Polite
            }
        )
        Canvas(Modifier.fillMaxWidth().height(144.dp).clearAndSetSemantics {}) {
            val expansion = if (!running || reduced) 0.5f else pause.expansion(now)
            drawCircle(
                c.ink2.copy(alpha = 0.18f),
                radius =
                size.minDimension * (0.25f + expansion * 0.2f)
            )
        }
    }
}
