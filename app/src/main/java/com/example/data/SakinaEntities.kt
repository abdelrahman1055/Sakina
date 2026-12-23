package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mood_entries",
    indices = [Index(value = ["dateIso", "timestamp"])]
)
data class MoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val moodScore: Int,      // 1..5
    val anxietyLevel: Int,   // 1..10
    val energyLevel: Int,    // 1..10
    val note: String = "",
    val tagsCsv: String = "" // e.g. "work,sleep"
)

@Entity(
    tableName = "sleep_entries",
    indices = [Index(value = ["dateIso", "timestamp"])]
)
data class SleepEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val bedTime: String,       // "23:00"
    val wakeTime: String,      // "07:00"
    val durationHours: Float,  // calculated hours
    val awakenings: Int,
    val quality: Int,          // 1..5
    val hadCaffeine: Boolean,
    val usedPhone: Boolean
)

@Entity(
    tableName = "cbt_records",
    indices = [Index(value = ["timestamp"])]
)
data class CbtRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val situation: String,
    val automaticThought: String,
    val feeling: String,
    val balancedThought: String,
    val distortionsCsv: String = "",
    val distressBefore: Int? = null,
    val distressAfter: Int? = null
)

@Entity(
    tableName = "worry_entries",
    indices = [Index(value = ["text", "dateIso", "timestamp"])]
)
data class WorryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val text: String,
    val isControllable: Boolean
)

@Entity(
    tableName = "gratitude_entries",
    indices = [Index(value = ["timestamp"])]
)
data class GratitudeEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val item1: String,
    val item2: String,
    val item3: String
)

@Entity(tableName = "behavioral_tasks")
data class BehavioralTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val isCustom: Boolean = false,
    val lastCompletedDateIso: String? = null,
    val taskKey: String = ""
)

@Entity(
    tableName = "assessment_results",
    indices = [Index(value = ["timestamp"])]
)
data class AssessmentResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,          // DEPRESSION, ANXIETY, INSOMNIA, ADHD, PSS10, WHO5, CBI_PERSONAL, MINISPIN
    val score: Int,
    val maxScore: Int,
    val levelKey: String,      // MINIMAL, MILD, MODERATE, HIGH, NON_RESPONDER, etc.
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val answersJson: String = "",
    val isProvisional: Boolean = false
)

@Entity(tableName = "sound_presets")
data class SoundPreset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val tracksEncoded: String, // e.g. "freq_432=0.45;nat_rain=0.60"
    val createdAt: Long = System.currentTimeMillis()
)

/** One medication slot of one day: did he take it or not. Keyed by day + time so re-tapping replaces. */
@Entity(
    tableName = "medication_doses",
    indices = [Index(value = ["dateIso", "timeLabel"], unique = true)]
)
data class MedicationDose(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timeLabel: String,
    val taken: Boolean,
    val recordedAt: Long = System.currentTimeMillis()
)

/** One run of one exercise, with how he felt before and after. Delta = before - after. */
@Entity(
    tableName = "exercise_sessions",
    indices = [Index(value = ["startedAt"])]
)
data class ExerciseSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val startedAt: Long = System.currentTimeMillis(),
    val beforeScore: Int,
    val afterScore: Int? = null,
    val finishedAt: Long? = null
)
