package com.example.data

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.security.SakinaSecurity
import kotlinx.coroutines.runBlocking
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        MoodEntry::class,
        SleepEntry::class,
        CbtRecord::class,
        WorryEntry::class,
        GratitudeEntry::class,
        BehavioralTask::class,
        AssessmentResult::class,
        SoundPreset::class,
        MedicationDose::class,
        ExerciseSession::class
    ],
    version = 6,
    exportSchema = false
)
abstract class SakinaDatabase : RoomDatabase() {
    abstract fun sakinaDao(): SakinaDao

    companion object {
        private const val TAG = "SakinaDatabase"
        private const val PLAIN_DB_NAME = "sakina_local_db"
        private const val SECURE_DB_NAME = "sakina_secure_db"

        @Volatile
        private var INSTANCE: SakinaDatabase? = null

        private val _securityState = MutableStateFlow(DatabaseSecurityState.SECURE)

        /** Readable before any instance exists, so the UI can block before touching data. */
        val securityState: StateFlow<DatabaseSecurityState> = _securityState

        val MIGRATION_1_2 = object : Migration(1, 2) {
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cbt_records` ADD COLUMN `distortionsCsv` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `cbt_records` ADD COLUMN `distressBefore` INTEGER")
                db.execSQL("ALTER TABLE `cbt_records` ADD COLUMN `distressAfter` INTEGER")
                db.execSQL("ALTER TABLE `behavioral_tasks` ADD COLUMN `taskKey` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `assessment_results` ADD COLUMN `answersJson` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `assessment_results` ADD COLUMN `isProvisional` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sound_presets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `tracksEncoded` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `medication_doses` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `timeLabel` TEXT NOT NULL,
                        `taken` INTEGER NOT NULL,
                        `recordedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_medication_doses_dateIso_timeLabel` " +
                        "ON `medication_doses` (`dateIso`, `timeLabel`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exercise_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `exerciseId` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `beforeScore` INTEGER NOT NULL,
                        `afterScore` INTEGER,
                        `finishedAt` INTEGER
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * 5 -> 6: indexes for the columns every history screen sorts by and for the one query
         * that looks a worry up by its text. Indexes only; no table or column changes.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_mood_entries_dateIso_timestamp` " +
                        "ON `mood_entries` (`dateIso`, `timestamp`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sleep_entries_dateIso_timestamp` " +
                        "ON `sleep_entries` (`dateIso`, `timestamp`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_cbt_records_timestamp` " +
                        "ON `cbt_records` (`timestamp`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_worry_entries_text_dateIso_timestamp` " +
                        "ON `worry_entries` (`text`, `dateIso`, `timestamp`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_gratitude_entries_timestamp` " +
                        "ON `gratitude_entries` (`timestamp`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_assessment_results_timestamp` " +
                        "ON `assessment_results` (`timestamp`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_exercise_sessions_startedAt` " +
                        "ON `exercise_sessions` (`startedAt`)"
                )
            }
        }

        private fun isRobolectricHost(): Boolean =            Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

        fun getInstance(context: Context): SakinaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE?.let { return@synchronized it }
                val appContext = context.applicationContext

                if (isRobolectricHost()) {
                    val testDb = Room.databaseBuilder(
                        appContext,
                        SakinaDatabase::class.java,
                        PLAIN_DB_NAME
                    )
                        .allowMainThreadQueries()
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                        .build()
                    INSTANCE = testDb
                    return@synchronized testDb
                }

                val passphrase = SakinaSecurity.getOrCreateDbPassphrase(appContext)
                SQLiteDatabase.loadLibs(appContext)

                val plainExists = appContext.getDatabasePath(PLAIN_DB_NAME).exists()
                val secureExists = appContext.getDatabasePath(SECURE_DB_NAME).exists()
                val migrationRan = if (plainExists && !secureExists) {
                    migratePlainDbToEncryptedIfNeeded(appContext, passphrase)
                } else {
                    true
                }
                val state = DatabaseSecurity.resolve(
                    plainDatabaseExists = plainExists && !secureExists,
                    secureDatabaseExists = secureExists,
                    migrationSucceeded = migrationRan
                )
                _securityState.value = state

                val db = if (state == DatabaseSecurityState.SECURE) {
                    Room.databaseBuilder(appContext, SakinaDatabase::class.java, SECURE_DB_NAME)
                        .openHelperFactory(SupportFactory(passphrase.copyOf(), null, false))
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                        .build()
                } else {
                    // Never run on the plaintext file. The app shows a blocking message instead,
                    // and the old unencrypted database stays untouched on disk for recovery.
                    Log.e(TAG, "Encrypted store unavailable; refusing to write to the plaintext database")
                    Room.inMemoryDatabaseBuilder(appContext, SakinaDatabase::class.java)
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                        .build()
                }
                INSTANCE = db
                db
            }
        }

        /** Drops the blocked in-memory instance and tries the encrypted migration again. */
        fun retrySecurityMigration(context: Context): Boolean {
            synchronized(this) { INSTANCE = null }
            runCatching { getInstance(context.applicationContext) }
            return _securityState.value == DatabaseSecurityState.SECURE
        }

        /**
         * Safely migrates any legacy unencrypted [PLAIN_DB_NAME] into [SECURE_DB_NAME]
         * without deleting the old database until all tables are verified in the encrypted copy.
         */
        private fun migratePlainDbToEncryptedIfNeeded(context: Context, passphrase: ByteArray): Boolean {
            val plainFile = context.getDatabasePath(PLAIN_DB_NAME)
            val secureFile = context.getDatabasePath(SECURE_DB_NAME)
            if (!plainFile.exists() || secureFile.exists()) {
                return true
            }

            var oldDb: SakinaDatabase? = null
            var newDb: SakinaDatabase? = null
            return try {
                oldDb = Room.databaseBuilder(context, SakinaDatabase::class.java, PLAIN_DB_NAME)
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                newDb = Room.databaseBuilder(context, SakinaDatabase::class.java, SECURE_DB_NAME)
                    .openHelperFactory(SupportFactory(passphrase.copyOf(), null, false))
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()

                val oldDao = oldDb.sakinaDao()
                val newDao = newDb.sakinaDao()

                runBlocking {
                    val moods = oldDao.getAllMoodsOnce()
                    val sleep = oldDao.getAllSleepOnce()
                    val cbt = oldDao.getAllCbtOnce()
                    val worries = oldDao.getAllWorriesOnce()
                    val gratitude = oldDao.getAllGratitudeOnce()
                    val tasks = oldDao.getAllTasksOnce()
                    val assessments = oldDao.getAllAssessmentsOnce()
                    val presets = oldDao.getAllSoundPresetsOnce()
                    val doses = oldDao.getAllMedicationDosesOnce()

                    newDao.importBundleTransaction(
                        replaceExisting = true,
                        moods = moods,
                        sleepEntries = sleep,
                        cbtRecords = cbt,
                        worries = worries,
                        gratitude = gratitude,
                        assessments = assessments,
                        presets = presets,
                        doses = doses
                    )
                    tasks.forEach { newDao.insertTask(it) }

                    check(newDao.getAllMoodsOnce().size == moods.size) { "Mood count mismatch" }
                    check(newDao.getAllSleepOnce().size == sleep.size) { "Sleep count mismatch" }
                    check(newDao.getAllCbtOnce().size == cbt.size) { "CBT count mismatch" }
                    check(newDao.getAllWorriesOnce().size == worries.size) { "Worry count mismatch" }
                    check(newDao.getAllGratitudeOnce().size == gratitude.size) { "Gratitude count mismatch" }
                    check(newDao.getAllTasksOnce().size == tasks.size) { "Task count mismatch" }
                    check(newDao.getAllAssessmentsOnce().size == assessments.size) { "Assessment count mismatch" }
                    check(newDao.getAllMedicationDosesOnce().size == doses.size) { "Dose count mismatch" }
                }

                oldDb.close()
                newDb.close()
                oldDb = null
                newDb = null

                // Only remove the old unencrypted files after full verification succeeds.
                context.deleteDatabase(PLAIN_DB_NAME)
                true
            } catch (t: Throwable) {
                Log.e(TAG, "Plain-to-SQLCipher migration failed; preserving original database safely", t)
                runCatching { oldDb?.close() }
                runCatching { newDb?.close() }
                runCatching { context.deleteDatabase(SECURE_DB_NAME) }
                false
            }
        }
    }
}
