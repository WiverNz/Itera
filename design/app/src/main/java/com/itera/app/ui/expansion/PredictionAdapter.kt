package com.itera.app.ui.expansion

import android.app.Application
import android.util.AtomicFile
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import com.itera.app.R
import com.itera.app.ui.components.*
import com.itera.app.ui.theme.Itera
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

data class PredictionUiState(val record: PredictionExperiment = PredictionExperiment(), val loading: Boolean = false,
    val failed: Boolean = false, val busy: Boolean = false, val reviewing: Boolean = false)

/** Prototype-only atomic adapter; production uses Room and transactional practice completion. */
class ExpansionPredictionModel(application: Application) : AndroidViewModel(application) {
    private val file = AtomicFile(File(application.noBackupFilesDir, "prediction-records.json"))
    var records by mutableStateOf<List<PredictionExperiment>>(emptyList()); private set
    var state by mutableStateOf(PredictionUiState()); private set
    var unreadable by mutableStateOf(false); private set
    init { reload() }
    fun reload() {
        try {
            if (file.baseFile.exists()) {
                val array = JSONArray(file.openRead().bufferedReader().use { it.readText() })
                records = (0 until array.length()).map { decode(array.getJSONObject(it)) }
            }
            unreadable = false
        } catch (_: Exception) { unreadable = true }
    }
    fun open(id: Long = 0) {
        if (unreadable) return
        val r = records.firstOrNull { it.id == id } ?: records.firstOrNull { !it.finished }
            ?: PredictionExperiment(id = (records.maxOfOrNull { it.id } ?: 0) + 1)
        state = PredictionUiState(r, reviewing = r.outcome.isNotBlank())
        save()
    }
    fun edit(r: PredictionExperiment) { state = state.copy(record = state.record.edited(r)); save() }
    fun prepare() {
        if (state.record.canPrepare && !state.record.frozen) {
            val old = state
            state = state.copy(record = state.record.copy(preparedAt = System.currentTimeMillis()))
            if (!save()) state = old.copy(failed = true)
        }
    }
    fun review() { state = state.copy(reviewing = true) }
    fun finish(onCredit: () -> Unit) {
        if (!state.record.canComplete || state.record.finished) return
        val old = state
        state = state.copy(record = state.record.copy(completedAt = System.currentTimeMillis()))
        if (save()) onCredit() else state = old.copy(failed = true)
    }
    fun end() {
        val old = state
        state = state.copy(record = state.record.copy(closed = true))
        if (!save()) state = old.copy(failed = true)
    }
    fun save(): Boolean {
        if (unreadable) return false
        val next = (records.filterNot { it.id == state.record.id } + state.record).sortedByDescending { it.id }
        var output: java.io.FileOutputStream? = null
        return try {
            output = file.startWrite()
            val data = JSONArray().also { a -> next.forEach { a.put(encode(it)) } }
            output.write(data.toString().toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
            records = next
            state = state.copy(failed = false)
            true
        } catch (_: Exception) {
            output?.let(file::failWrite)
            state = state.copy(failed = true)
            false
        }
    }
    fun erase() { file.delete(); records = emptyList(); state = PredictionUiState(); unreadable = false }
    private fun encode(r: PredictionExperiment) = JSONObject().apply {
        put("id", r.id); put("prediction", r.prediction); put("confidenceBefore", r.confidenceBefore)
        put("action", r.action); put("evidence", r.evidence); put("outcome", r.outcome)
        put("comparison", r.comparison); put("confidenceAfter", r.confidenceAfter); put("lesson", r.lesson)
        put("preparedAt", r.preparedAt ?: JSONObject.NULL); put("completedAt", r.completedAt ?: JSONObject.NULL); put("closed", r.closed)
    }
    private fun decode(j: JSONObject) = PredictionExperiment(j.getLong("id"), j.getString("prediction"),
        j.getInt("confidenceBefore"), j.getString("action"), j.getString("evidence"), j.getString("outcome"),
        j.getInt("comparison"), j.getInt("confidenceAfter"), j.getString("lesson"),
        if (j.isNull("preparedAt")) null else j.getLong("preparedAt"),
        if (j.isNull("completedAt")) null else j.getLong("completedAt"), j.getBoolean("closed"))
}

@Composable
fun ExpansionPredictionRoute(vm: ExpansionPredictionModel, onClose: () -> Unit, onCredit: () -> Unit) {
    PredictionScreen(vm.state, vm::edit, vm::prepare, vm::review, { vm.finish(onCredit) }, vm::end,
        { if (vm.save()) onClose() }, vm::reload)
}

@Composable
fun ExpansionPredictionHistory(vm: ExpansionPredictionModel, unlocked: Boolean, onClose: () -> Unit, onOpen: () -> Unit) {
    ScreenColumn {
        TopBar("", onClose)
        Text(stringResource(R.string.prediction_history), style = Itera.type.display, color = Itera.colors.ink)
        if (vm.unreadable) {
            Text(stringResource(R.string.pt_load_failed), style = Itera.type.body, color = Itera.colors.ink)
            IteraButton(stringResource(R.string.pt_retry), vm::reload)
        } else {
            if (unlocked) IteraButton(stringResource(if (vm.records.any { !it.finished }) R.string.prediction_resume else R.string.prediction_new), { vm.open(); onOpen() })
            vm.records.forEach { r -> IteraCard {
                Text(r.prediction, style = Itera.type.userText, color = Itera.colors.ink)
                IteraButton(stringResource(when { r.closed -> R.string.pt_closed; r.finished -> R.string.pt_reviewed; else -> R.string.prediction_resume }), { vm.open(r.id); onOpen() }, kind = ButtonKind.Ghost)
            } }
        }
    }
}
