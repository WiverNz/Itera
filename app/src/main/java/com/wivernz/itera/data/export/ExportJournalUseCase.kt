package com.wivernz.itera.data.export

import android.content.Context
import android.content.res.Configuration
import com.wivernz.itera.R
import com.wivernz.itera.analytics.Analytics
import com.wivernz.itera.analytics.Event
import com.wivernz.itera.analytics.ExportRange
import com.wivernz.itera.core.common.dispatchers.IoDispatcher
import com.wivernz.itera.core.designsystem.component.title
import com.wivernz.itera.data.database.dao.TrainingDayDao
import com.wivernz.itera.domain.model.Difficulty
import com.wivernz.itera.domain.model.RecallGrade
import com.wivernz.itera.domain.model.Skill
import com.wivernz.itera.domain.progress.ObserveTechniqueProgressUseCase
import com.wivernz.itera.domain.repository.JournalExporter
import com.wivernz.itera.domain.repository.PreferencesRepository
import com.wivernz.itera.domain.repository.ProgressRepository
import com.wivernz.itera.domain.repository.TechniqueCatalogRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

fun exportStart(range: ExportRange, today: LocalDate, started: LocalDate?): LocalDate? =
    started?.let {
        maxOf(
            it,
            when (range) {
                ExportRange.MONTH -> today.minusDays(29)
                ExportRange.YEAR -> today.minusYears(1).plusDays(1)
                ExportRange.ALL -> it
            }
        )
    }

class ExportJournalUseCase @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val preferences: PreferencesRepository,
    private val progress: ProgressRepository,
    private val days: TrainingDayDao,
    private val catalog: TechniqueCatalogRepository,
    private val mastery: ObserveTechniqueProgressUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    @param:IoDispatcher private val io: CoroutineDispatcher,
    private val predictions: com.wivernz.itera.domain.repository.PredictionRepository
) : JournalExporter {
    override suspend fun export(range: ExportRange, locale: Locale): File = withContext(io) {
        val today = LocalDate.now(clock)
        val start = exportStart(range, today, preferences.preferences.first().programStartedOn)
        val directory = File(context.cacheDir, "export").apply { mkdirs() }
        directory.listFiles()?.filter {
            it.lastModified() < clock.millis() - 86_400_000
        }?.forEach { it.delete() }
        val output = File(directory, "itera-journal-$today.md")
        val localized = context.createConfigurationContext(
            Configuration(context.resources.configuration).apply {
                setLocale(locale)
            }
        )
        val copy = ResourceJournalCopy(localized)
        val techniques = catalog.catalog()
        val facts = mastery().first()
        val writer = MarkdownJournalWriter(copy, techniques.associate { it.id to it.skill })
        // Only compact header facts are retained; activity payloads are read one month at a time.
        val headers = start?.let { first ->
            days.journalHeaders(first.toEpochDay(), today.toEpochDay())
        }.orEmpty()
        val dayNumbers = headers.associate { LocalDate.ofEpochDay(it.date) to it.programDay }
        val programDays = headers.filter { it.activityCount > 0 }.map { it.programDay }
        val count = headers.sumOf { it.activityCount }
        var dayCount = 0
        try {
            output.bufferedWriter().use { stream ->
                writer.header(stream, today, programDays, count)
                if (start != null) {
                    var month = YearMonth.from(today)
                    while (month >= YearMonth.from(start)) {
                        val rows = progress.observeHistory(month).first().groupBy { it.date }
                        var date = minOf(today, month.atEndOfMonth())
                        val first = maxOf(start, month.atDay(1))
                        while (date >= first) {
                            writer.day(
                                stream,
                                JournalDay(
                                    date,
                                    dayNumbers[date],
                                    rows[date].orEmpty().map {
                                        it.activity
                                    }
                                ),
                                locale
                            )
                            dayCount++
                            date = date.minusDays(1)
                        }
                        month = month.minusMonths(1)
                    }
                }
                val confidenceLabels =
                    listOf(
                        R.string.pt_c0,
                        R.string.pt_c1,
                        R.string.pt_c2,
                        R.string.pt_c3,
                        R.string.pt_c4
                    )
                val comparisons =
                    listOf(
                        R.string.pt_supported,
                        R.string.pt_contradicted,
                        R.string.pt_mixed,
                        R.string.pt_inconclusive
                    )
                predictions.observe().first().filter { r ->
                    range == ExportRange.ALL ||
                        listOfNotNull(r.preparedAt, r.completedAt).any { millis ->
                            val date = java.time.Instant.ofEpochMilli(
                                millis
                            ).atZone(clock.zone).toLocalDate()
                            start != null && date in start..today
                        }
                }.forEach { r ->
                    fun date(millis: Long?) = millis?.let {
                        java.time.Instant.ofEpochMilli(
                            it
                        ).atZone(clock.zone).toLocalDate().toString()
                    }.orEmpty()
                    writer.prediction(
                        stream,
                        localized.getString(R.string.t_prediction_name),
                        listOf(
                            localized.getString(R.string.pt_prepared_on, date(r.preparedAt)) to
                                localized.getString(
                                    when {
                                        r.closed -> R.string.pt_closed
                                        r.completedAt != null -> R.string.pt_reviewed
                                        else -> R.string.prediction_resume
                                    }
                                ),
                            localized.getString(R.string.pt_prediction) to r.prediction,
                            localized.getString(R.string.pt_before) to
                                localized.getString(
                                    confidenceLabels.getOrElse(r.confidenceBefore) {
                                        R.string.pt_not_rated
                                    }
                                ),
                            localized.getString(R.string.pt_action) to r.action,
                            localized.getString(R.string.pt_evidence) to r.evidence,
                            localized.getString(R.string.pt_reviewed) to date(r.completedAt),
                            localized.getString(R.string.pt_actual) to r.outcome,
                            localized.getString(R.string.pt_compare) to
                                (
                                    comparisons.getOrNull(r.comparison)?.let {
                                        localized.getString(it)
                                    }.orEmpty()
                                    ),
                            localized.getString(R.string.pt_after) to
                                localized.getString(
                                    confidenceLabels.getOrElse(r.confidenceAfter) {
                                        R.string.pt_not_rated
                                    }
                                ),
                            localized.getString(R.string.pt_lesson) to r.lesson
                        )
                    )
                }
                writer.techniques(
                    stream,
                    (
                        if (start ==
                            null
                        ) {
                            emptyList()
                        } else {
                            facts
                        }
                        ).mapNotNull { fact ->
                        techniques.firstOrNull {
                            it.id ==
                                fact.techniqueId
                        }?.let {
                            JournalTechnique(
                                it.name,
                                copy.skill(it.skill),
                                localized.getString(fact.level.title),
                                fact
                            )
                        }
                    }
                )
            }
            analytics.track(Event.JournalExported(range, dayCount, output.length()))
            output
        } catch (e: Exception) {
            output.delete()
            throw e
        }
    }
    override suspend fun cleanup(file: File) {
        withContext(io) {
            if (file.parentFile?.canonicalFile ==
                File(context.cacheDir, "export").canonicalFile
            ) {
                file.delete()
            }
        }
        Unit
    }
}

class ResourceJournalCopy(private val context: Context) : JournalCopy {
    // One export owns this bounded cache. Only resource labels and numeric format arguments enter it.
    private val labels = object : LinkedHashMap<Pair<String, List<Any>>, String>() {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<Pair<String, List<Any>>, String>?
        ) = size > 64
    }
    private val skills = Skill.entries.associateWith { context.getString(it.title) }
    override fun text(key: String, vararg args: Any): String =
        labels.getOrPut(key to args.toList()) {
            if (key == "header") {
                return@getOrPut context.resources.getQuantityString(
                    R.plurals.export_header,
                    args[2] as Int,
                    *args
                )
            }
            context.getString(
                when (key) {
                    "title" -> R.string.export_title
                    "rest" -> R.string.export_rest
                    "day" -> R.string.export_day
                    "skipped" -> R.string.history_skipped
                    "focus" -> R.string.export_focus
                    "minutes" -> R.string.export_minutes
                    "recall" -> R.string.export_recall
                    "felt" -> R.string.export_felt
                    "well" -> R.string.export_well
                    "not_well" -> R.string.export_not_well
                    "tomorrow" -> R.string.export_tomorrow
                    "techniques" -> R.string.export_techniques
                    "columns" -> R.string.export_columns
                    else -> error("Unknown journal label")
                },
                *args
            )
        }
    override fun skill(skill: Skill) = skills.getValue(skill)
    override fun difficulty(value: Difficulty) = context.getString(
        when (value) {
            Difficulty.EASY -> R.string.feel_easy
            Difficulty.OKAY -> R.string.feel_okay
            Difficulty.HARD -> R.string.feel_hard
        }
    )
    override fun recall(value: RecallGrade) = context.getString(
        when (value) {
            RecallGrade.FORGOT -> R.string.review_forgot
            RecallGrade.PARTIAL -> R.string.review_partial
            RecallGrade.SOLID -> R.string.review_solid
        }
    )
}
