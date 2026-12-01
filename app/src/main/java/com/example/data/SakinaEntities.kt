package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_entries")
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

@Entity(tableName = "sleep_entries")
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

@Entity(tableName = "cbt_records")
data class CbtRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val situation: String,
    val automaticThought: String,
    val feeling: String,
    val balancedThought: String
)

@Entity(tableName = "worry_entries")
data class WorryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val text: String,
    val isControllable: Boolean
)

@Entity(tableName = "gratitude_entries")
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
    val lastCompletedDateIso: String? = null
)

@Entity(tableName = "assessment_results")
data class AssessmentResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,          // DEPRESSION, ANXIETY, INSOMNIA, ADHD
    val score: Int,
    val maxScore: Int,
    val levelKey: String,      // MINIMAL, MILD, MODERATE, HIGH
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis()
)
