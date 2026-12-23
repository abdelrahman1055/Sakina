package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SakinaDao {
    // Mood
    @Query("SELECT * FROM mood_entries ORDER BY dateIso DESC, timestamp DESC")
    fun observeMoods(): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries ORDER BY dateIso DESC, timestamp DESC")
    suspend fun getAllMoodsOnce(): List<MoodEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMood(entry: MoodEntry)

    @Update
    suspend fun updateMood(entry: MoodEntry)

    @Query("DELETE FROM mood_entries WHERE id = :id")
    suspend fun deleteMoodById(id: Long)

    @Query("DELETE FROM mood_entries")
    suspend fun clearMoods()

    // Sleep
    @Query("SELECT * FROM sleep_entries ORDER BY dateIso DESC, timestamp DESC")
    fun observeSleep(): Flow<List<SleepEntry>>

    @Query("SELECT * FROM sleep_entries ORDER BY dateIso DESC, timestamp DESC")
    suspend fun getAllSleepOnce(): List<SleepEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleep(entry: SleepEntry)

    @Update
    suspend fun updateSleep(entry: SleepEntry)

    @Query("DELETE FROM sleep_entries WHERE id = :id")
    suspend fun deleteSleepById(id: Long)

    @Query("DELETE FROM sleep_entries")
    suspend fun clearSleep()

    // CBT
    @Query("SELECT * FROM cbt_records ORDER BY timestamp DESC")
    fun observeCbtRecords(): Flow<List<CbtRecord>>

    @Query("SELECT * FROM cbt_records ORDER BY timestamp DESC")
    suspend fun getAllCbtOnce(): List<CbtRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCbt(record: CbtRecord)

    @Update
    suspend fun updateCbt(record: CbtRecord)

    @Query("DELETE FROM cbt_records WHERE id = :id")
    suspend fun deleteCbtById(id: Long)

    @Query("DELETE FROM cbt_records")
    suspend fun clearCbt()

    // Worry Time
    @Query("SELECT * FROM worry_entries ORDER BY timestamp DESC")
    fun observeWorries(): Flow<List<WorryEntry>>

    @Query("SELECT * FROM worry_entries ORDER BY timestamp DESC")
    suspend fun getAllWorriesOnce(): List<WorryEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorry(entry: WorryEntry)

    @Query("DELETE FROM worry_entries WHERE id = :id")
    suspend fun deleteWorryById(id: Long)

    /** Sets the follow-up answer on the newest worry with this exact text today. */
    @Query(
        "UPDATE worry_entries SET isControllable = :isControllable WHERE id = (" +
            "SELECT id FROM worry_entries WHERE text = :text AND dateIso = :dateIso " +
            "ORDER BY timestamp DESC LIMIT 1)"
    )
    suspend fun answerWorry(text: String, dateIso: String, isControllable: Boolean)

    @Query("DELETE FROM worry_entries")
    suspend fun clearWorries()

    // Gratitude
    @Query("SELECT * FROM gratitude_entries ORDER BY timestamp DESC")
    fun observeGratitude(): Flow<List<GratitudeEntry>>

    @Query("SELECT * FROM gratitude_entries ORDER BY timestamp DESC")
    suspend fun getAllGratitudeOnce(): List<GratitudeEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitude(entry: GratitudeEntry)

    @Query("DELETE FROM gratitude_entries WHERE id = :id")
    suspend fun deleteGratitudeById(id: Long)

    @Query("DELETE FROM gratitude_entries")
    suspend fun clearGratitude()

    // Behavioral Activation
    @Query("SELECT * FROM behavioral_tasks ORDER BY id ASC")
    fun observeTasks(): Flow<List<BehavioralTask>>

    @Query("SELECT * FROM behavioral_tasks ORDER BY id ASC")
    suspend fun getAllTasksOnce(): List<BehavioralTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: BehavioralTask)

    @Update
    suspend fun updateTask(task: BehavioralTask)

    @Query("DELETE FROM behavioral_tasks WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomTaskById(id: Long)

    @Query("DELETE FROM behavioral_tasks")
    suspend fun clearTasks()

    // Self-Assessments
    @Query("SELECT * FROM assessment_results ORDER BY timestamp DESC")
    fun observeAssessments(): Flow<List<AssessmentResult>>

    @Query("SELECT * FROM assessment_results ORDER BY timestamp DESC")
    suspend fun getAllAssessmentsOnce(): List<AssessmentResult>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(result: AssessmentResult)

    @Query("DELETE FROM assessment_results WHERE id = :id")
    suspend fun deleteAssessmentById(id: Long)

    @Query("DELETE FROM assessment_results")
    suspend fun clearAssessments()

    // Custom Sound Presets
    @Query("SELECT * FROM sound_presets ORDER BY createdAt DESC")
    fun observeSoundPresets(): Flow<List<SoundPreset>>

    @Query("SELECT * FROM sound_presets ORDER BY createdAt DESC")
    suspend fun getAllSoundPresetsOnce(): List<SoundPreset>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoundPreset(preset: SoundPreset)

    @Query("DELETE FROM sound_presets WHERE id = :id")
    suspend fun deleteSoundPresetById(id: Long)

    @Query("DELETE FROM sound_presets")
    suspend fun clearSoundPresets()

    // Medication log
    @Query("SELECT * FROM medication_doses ORDER BY dateIso DESC, timeLabel ASC")
    fun observeMedicationDoses(): Flow<List<MedicationDose>>

    @Query("SELECT * FROM medication_doses ORDER BY dateIso DESC, timeLabel ASC")
    suspend fun getAllMedicationDosesOnce(): List<MedicationDose>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicationDose(dose: MedicationDose)

    @Query("DELETE FROM medication_doses")
    suspend fun clearMedicationDoses()

    // Exercise effect (before / after mood)
    @Query("SELECT * FROM exercise_sessions ORDER BY startedAt DESC")
    fun observeExerciseSessions(): Flow<List<ExerciseSession>>

    @Query("SELECT * FROM exercise_sessions ORDER BY startedAt DESC")
    suspend fun getAllExerciseSessionsOnce(): List<ExerciseSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseSession(session: ExerciseSession): Long

    @Update
    suspend fun updateExerciseSession(session: ExerciseSession)

    @Query("DELETE FROM exercise_sessions")
    suspend fun clearExerciseSessions()

    // Batch statements. One call per list instead of one call per row.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoods(items: List<MoodEntry>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepEntries(items: List<SleepEntry>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCbtRecords(items: List<CbtRecord>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorries(items: List<WorryEntry>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitudeEntries(items: List<GratitudeEntry>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessments(items: List<AssessmentResult>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoundPresets(items: List<SoundPreset>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicationDoses(items: List<MedicationDose>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(items: List<BehavioralTask>)

    @Update
    suspend fun updateTasks(items: List<BehavioralTask>)

    @Query("DELETE FROM behavioral_tasks WHERE id IN (:ids) AND isCustom = 1")
    suspend fun deleteCustomTaskIds(ids: List<Long>)

    @Transaction
    suspend fun importBundleTransaction(
        replaceExisting: Boolean,
        moods: List<MoodEntry>,
        sleepEntries: List<SleepEntry>,
        cbtRecords: List<CbtRecord>,
        worries: List<WorryEntry>,
        gratitude: List<GratitudeEntry>,
        assessments: List<AssessmentResult>,
        presets: List<SoundPreset>,
        doses: List<MedicationDose> = emptyList()
    ) {
        if (replaceExisting) {
            clearMoods()
            clearSleep()
            clearCbt()
            clearWorries()
            clearGratitude()
            clearAssessments()
            clearSoundPresets()
            clearMedicationDoses()
        }
        // Every table is written with one statement per list: the de-duplication is done in
        // memory, so an import of 500 rows is a handful of statements instead of one per row.
        val existingMoodKeys = if (replaceExisting) emptySet() else getAllMoodsOnce().map { "${it.dateIso}|${it.timestamp}|${it.moodScore}" }.toSet()
        val newMoods = moods.filter { "${it.dateIso}|${it.timestamp}|${it.moodScore}" !in existingMoodKeys }
        if (newMoods.isNotEmpty()) insertMoods(newMoods)

        if (doses.isNotEmpty()) insertMedicationDoses(doses)

        val existingSleepKeys = if (replaceExisting) emptySet() else getAllSleepOnce().map { "${it.dateIso}|${it.timestamp}|${it.bedTime}" }.toSet()
        val newSleep = sleepEntries.filter { "${it.dateIso}|${it.timestamp}|${it.bedTime}" !in existingSleepKeys }
        if (newSleep.isNotEmpty()) insertSleepEntries(newSleep)

        val existingCbtKeys = if (replaceExisting) emptySet() else getAllCbtOnce().map { "${it.dateIso}|${it.timestamp}|${it.automaticThought}" }.toSet()
        val newCbt = cbtRecords.filter { "${it.dateIso}|${it.timestamp}|${it.automaticThought}" !in existingCbtKeys }
        if (newCbt.isNotEmpty()) insertCbtRecords(newCbt)

        val existingWorryKeys = if (replaceExisting) emptySet() else getAllWorriesOnce().map { "${it.dateIso}|${it.timestamp}|${it.text}" }.toSet()
        val newWorries = worries.filter { "${it.dateIso}|${it.timestamp}|${it.text}" !in existingWorryKeys }
        if (newWorries.isNotEmpty()) insertWorries(newWorries)

        val existingGratKeys = if (replaceExisting) emptySet() else getAllGratitudeOnce().map { "${it.dateIso}|${it.timestamp}|${it.item1}" }.toSet()
        val newGratitude = gratitude.filter { "${it.dateIso}|${it.timestamp}|${it.item1}" !in existingGratKeys }
        if (newGratitude.isNotEmpty()) insertGratitudeEntries(newGratitude)

        val existingAssessKeys = if (replaceExisting) emptySet() else getAllAssessmentsOnce().map { "${it.type}|${it.timestamp}|${it.score}" }.toSet()
        val newAssessments = assessments.filter { "${it.type}|${it.timestamp}|${it.score}" !in existingAssessKeys }
        if (newAssessments.isNotEmpty()) insertAssessments(newAssessments)

        val existingPresetKeys = if (replaceExisting) emptySet() else getAllSoundPresetsOnce().map { "${it.name}|${it.tracksEncoded}" }.toSet()
        val newPresets = presets.filter { "${it.name}|${it.tracksEncoded}" !in existingPresetKeys }
        if (newPresets.isNotEmpty()) insertSoundPresets(newPresets)
    }
}
