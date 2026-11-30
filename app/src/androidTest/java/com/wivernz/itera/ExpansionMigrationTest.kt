@file:Suppress("ktlint:standard:max-line-length")

package com.wivernz.itera

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wivernz.itera.data.database.IteraDatabase
import com.wivernz.itera.data.database.entity.PredictionEntity
import com.wivernz.itera.data.database.migration.IteraMigrations
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpansionMigrationTest {
    @get:Rule val helper =
        MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), IteraDatabase::class.java)

    @Test fun populatedVersionOneUpgradeAndExperimentSurvivesDatabaseReopen() = runBlocking {
        val name = "expansion-migration-test"
        helper.createDatabase(name, 1).apply {
            execSQL(
                "INSERT INTO training_day (id, programDay, date, status, carryOverIntent, generatorVersion, createdAt, completedAt) VALUES (1, 30, 20000, 'COMPLETE', 'Synthetic next step', 1, 100, 200)"
            )
            execSQL(
                "INSERT INTO technique_state (techniqueId, unlockedAt, unlockedOnProgramDay, introCompletedAt) VALUES ('pomodoro', 100, 2, 150)"
            )
            execSQL(
                "INSERT INTO plan_activity (id, trainingDayId, techniqueId, exerciseType, source, orderIndex, dayPart, copyKey, copyArgs, estimatedMinutes, optional, state, note, resultPayload, practiceDate) VALUES (9, 1, 'two_minute_rule', 'TEMPLATE', 'PROGRAM', 0, 'MORNING', 'activity_program', '{}', 2, 0, 'COMPLETED', 'Synthetic preserved note', ?, 20000)",
                arrayOf("{\"type\":\"template\",\"values\":{}}")
            )
            close()
        }
        helper.runMigrationsAndValidate(name, 2, true, *IteraMigrations.ALL).apply {
            query(
                "SELECT programDay, carryOverIntent, generatorVersion FROM training_day WHERE id = 1"
            ).use {
                assertTrue(it.moveToFirst())
                assertEquals(30, it.getInt(0))
                assertEquals("Synthetic next step", it.getString(1))
                assertEquals(1, it.getInt(2))
            }
            query(
                "SELECT introCompletedAt FROM technique_state WHERE techniqueId = 'pomodoro'"
            ).use {
                assertTrue(it.moveToFirst())
                assertEquals(150, it.getInt(0))
            }
            query("SELECT state, note, resultPayload FROM plan_activity WHERE id = 9").use {
                assertTrue(it.moveToFirst())
                assertEquals("COMPLETED", it.getString(0))
                assertEquals("Synthetic preserved note", it.getString(1))
                assertEquals("{\"type\":\"template\",\"values\":{}}", it.getString(2))
            }
            close()
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        fun open() = Room.databaseBuilder(
            context,
            IteraDatabase::class.java,
            name
        ).addMigrations(*IteraMigrations.ALL).build()
        val record =
            PredictionEntity(
                prediction = "A draft will take ten minutes", confidenceBefore = -1,
                action = "Try for two minutes", evidence = "Observe how far I get", outcome = "", comparison = -1,
                confidenceAfter = -1, lesson = "", preparedAt = 1000, completedAt = null, closed = false, activityId = null
            )
        val db = open()
        val id = db.predictionDao().save(record)
        db.close()
        val restored = open()
        try {
            assertEquals(record.copy(id = id), restored.predictionDao().get(id))
        } finally {
            restored.close()
        }
    }
}
