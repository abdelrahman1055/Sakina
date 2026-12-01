package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SakinaDao {
    // Mood
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    fun observeMoods(): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    suspend fun getAllMoodsOnce(): List<MoodEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMood(entry: MoodEntry)

    @Query("DELETE FROM mood_entries")
    suspend fun clearMoods()

    // Sleep
    @Query("SELECT * FROM sleep_entries ORDER BY timestamp DESC")
    fun observeSleep(): Flow<List<SleepEntry>>

    @Query("SELECT * FROM sleep_entries ORDER BY timestamp DESC")
    suspend fun getAllSleepOnce(): List<SleepEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleep(entry: SleepEntry)

    @Query("DELETE FROM sleep_entries")
    suspend fun clearSleep()

    // CBT
    @Query("SELECT * FROM cbt_records ORDER BY timestamp DESC")
    fun observeCbtRecords(): Flow<List<CbtRecord>>

    @Query("SELECT * FROM cbt_records ORDER BY timestamp DESC")
    suspend fun getAllCbtOnce(): List<CbtRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCbt(record: CbtRecord)

    @Query("DELETE FROM cbt_records")
    suspend fun clearCbt()

    // Worry Time
    @Query("SELECT * FROM worry_entries ORDER BY timestamp DESC")
    fun observeWorries(): Flow<List<WorryEntry>>

    @Query("SELECT * FROM worry_entries ORDER BY timestamp DESC")
    suspend fun getAllWorriesOnce(): List<WorryEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorry(entry: WorryEntry)

    @Query("DELETE FROM worry_entries")
    suspend fun clearWorries()

    // Gratitude
    @Query("SELECT * FROM gratitude_entries ORDER BY timestamp DESC")
    fun observeGratitude(): Flow<List<GratitudeEntry>>

    @Query("SELECT * FROM gratitude_entries ORDER BY timestamp DESC")
    suspend fun getAllGratitudeOnce(): List<GratitudeEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitude(entry: GratitudeEntry)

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

    @Query("DELETE FROM behavioral_tasks")
    suspend fun clearTasks()

    // Self-Assessments
    @Query("SELECT * FROM assessment_results ORDER BY timestamp DESC")
    fun observeAssessments(): Flow<List<AssessmentResult>>

    @Query("SELECT * FROM assessment_results ORDER BY timestamp DESC")
    suspend fun getAllAssessmentsOnce(): List<AssessmentResult>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(result: AssessmentResult)

    @Query("DELETE FROM assessment_results")
    suspend fun clearAssessments()
}
