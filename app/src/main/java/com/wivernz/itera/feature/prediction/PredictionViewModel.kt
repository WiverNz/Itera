package com.wivernz.itera.feature.prediction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wivernz.itera.domain.model.PredictionExperiment
import com.wivernz.itera.domain.repository.PredictionRepository
import com.wivernz.itera.domain.training.PredictionExperiments
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class PredictionUiState(
    val record: PredictionExperiment = PredictionExperiment(),
    val loading: Boolean = true,
    val failed: Boolean = false,
    val busy: Boolean = false,
    val reviewing: Boolean = false
)

@HiltViewModel
class PredictionViewModel @Inject constructor(
    private val saved: SavedStateHandle,
    private val repository: PredictionRepository,
    private val experiments: PredictionExperiments
) : ViewModel() {
    private val mutable = MutableStateFlow(PredictionUiState())
    val state = mutable.asStateFlow()
    private val channel = Channel<Unit>(Channel.BUFFERED)
    val close = channel.receiveAsFlow()
    private val writes = Mutex()

    init {
        reload()
    }

    fun reload() = launchWrite {
        val recordId = saved.get<Long>("recordId") ?: 0L
        val record = if (recordId > 0) {
            checkNotNull(repository.get(recordId))
        } else {
            experiments.open(saved.get<Long>("activityId")?.takeIf { it > 0 })
        }
        saved["recordId"] = record.id
        mutable.value = PredictionUiState(
            record,
            loading = false,
            reviewing = saved["reviewing"] ?: record.outcome.isNotBlank()
        )
    }

    fun edit(record: PredictionExperiment) {
        if (mutable.value.loading || mutable.value.busy) return
        val next = mutable.value.record.edited(record)
        mutable.value = mutable.value.copy(record = next)
        launchWrite { experiments.save(next) }
    }

    fun review() {
        saved["reviewing"] = true
        mutable.value = mutable.value.copy(reviewing = true)
    }

    fun prepare() = action { experiments.save(it, prepare = true) }
    fun finish() = action { experiments.finish(it) }
    fun end() = action { experiments.close(it.id) }

    fun save(close: Boolean = false) {
        if (mutable.value.loading) return
        val draft = mutable.value.record
        launchWrite {
            experiments.save(draft)
            if (close) channel.send(Unit)
        }
    }

    private fun action(block: suspend (PredictionExperiment) -> PredictionExperiment) {
        if (mutable.value.loading || mutable.value.busy) return
        val draft = mutable.value.record
        mutable.value = mutable.value.copy(busy = true)
        launchWrite {
            val next = block(draft)
            mutable.value = mutable.value.copy(record = next, busy = false)
        }
    }

    private fun launchWrite(block: suspend () -> Unit) {
        viewModelScope.launch {
            writes.withLock {
                try {
                    block()
                    mutable.value = mutable.value.copy(failed = false)
                } catch (e: CancellationException) {
                    throw e
                } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                    mutable.value = mutable.value.copy(failed = true, busy = false)
                }
            }
        }
    }
}
