package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MoodEntry::class,
        SleepEntry::class,
        CbtRecord::class,
        WorryEntry::class,
        GratitudeEntry::class,
        BehavioralTask::class,
        AssessmentResult::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SakinaDatabase : RoomDatabase() {
    abstract fun sakinaDao(): SakinaDao

    companion object {
        @Volatile
        private var INSTANCE: SakinaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assessment_results` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `type` TEXT NOT NULL,
                        `score` INTEGER NOT NULL,
                        `maxScore` INTEGER NOT NULL,
                        `levelKey` TEXT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): SakinaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SakinaDatabase::class.java,
                    "sakina_local_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
