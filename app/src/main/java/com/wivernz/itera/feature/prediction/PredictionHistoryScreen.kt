package com.wivernz.itera.feature.prediction

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.wivernz.itera.R
import com.wivernz.itera.core.designsystem.component.ButtonKind
import com.wivernz.itera.core.designsystem.component.IteraButton
import com.wivernz.itera.core.designsystem.component.IteraCard
import com.wivernz.itera.core.designsystem.component.ScreenColumn
import com.wivernz.itera.core.designsystem.component.TopBar
import com.wivernz.itera.core.designsystem.theme.Itera
import com.wivernz.itera.domain.repository.PredictionRepository
import com.wivernz.itera.domain.repository.TechniqueStateRepository
import com.wivernz.itera.domain.training.PredictionExperiments
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class PredictionHistoryViewModel @Inject constructor(
    repository: PredictionRepository,
    states: TechniqueStateRepository,
    preferences: com.wivernz.itera.domain.repository.PreferencesRepository
) : ViewModel() {
    val records = repository.observe().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )
    val unlocked = combine(states.observeAll(), preferences.preferences) { rows, prefs ->
        prefs.unlockAllTechniques || rows.any {
            it.techniqueId ==
                PredictionExperiments.TECHNIQUE &&
                it.unlocked
        }
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
}

@Composable
fun PredictionHistoryRoute(
    vm: PredictionHistoryViewModel,
    onClose: () -> Unit,
    onOpen: (Long) -> Unit
) {
    val records by vm.records.collectAsStateWithLifecycle()
    val unlocked by vm.unlocked.collectAsStateWithLifecycle()
    ScreenColumn {
        TopBar("", onClose)
        Text(
            stringResource(R.string.prediction_history),
            style = Itera.type.display,
            color = Itera.colors.ink
        )
        if (unlocked) {
            IteraButton(
                stringResource(
                    if (records.any {
                            !it.finished
                        }
                    ) {
                        R.string.prediction_resume
                    } else {
                        R.string.prediction_new
                    }
                ),
                { onOpen(0) }
            )
        }
        records.forEach { r ->
            IteraCard {
                Text(r.prediction, style = Itera.type.userText, color = Itera.colors.ink)
                IteraButton(
                    stringResource(
                        when {
                            r.closed -> R.string.pt_closed
                            r.completedAt != null -> R.string.pt_reviewed
                            else -> R.string.prediction_resume
                        }
                    ),
                    { onOpen(r.id) },
                    kind = ButtonKind.Ghost
                )
            }
        }
    }
}
