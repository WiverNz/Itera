package com.wivernz.itera.data.database.migration

import androidx.room.migration.Migration

/**
 * Every schema migration, one per version step, so none can be forgotten
 * (docs/data/05-migrations-and-content-versioning.md section 1). Version 1 is the first shipped schema, so the
 * list is empty; `SchemaMigrationGuardTest` fails when a schema version is added without its step here.
 */
object IteraMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `prediction_experiment` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `prediction` TEXT NOT NULL, `confidenceBefore` INTEGER NOT NULL, `action` TEXT NOT NULL, `evidence` TEXT NOT NULL, `outcome` TEXT NOT NULL, `comparison` INTEGER NOT NULL, `confidenceAfter` INTEGER NOT NULL, `lesson` TEXT NOT NULL, `preparedAt` INTEGER, `completedAt` INTEGER, `closed` INTEGER NOT NULL, `activityId` INTEGER)"
            )
        }
    }
    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
