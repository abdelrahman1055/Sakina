package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class SakinaRepository(
    private val dao: SakinaDao,
    private val prefs: SettingsPreferences
) {
    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
    val moodsFlow: Flow<List<MoodEntry>> = dao.observeMoods()
    val sleepFlow: Flow<List<SleepEntry>> = dao.observeSleep()
    val cbtFlow: Flow<List<CbtRecord>> = dao.observeCbtRecords()
    val worriesFlow: Flow<List<WorryEntry>> = dao.observeWorries()
    val gratitudeFlow: Flow<List<GratitudeEntry>> = dao.observeGratitude()
    val tasksFlow: Flow<List<BehavioralTask>> = dao.observeTasks()
    val assessmentsFlow: Flow<List<AssessmentResult>> = dao.observeAssessments()

    suspend fun setLanguage(lang: com.example.i18n.AppLanguage) = prefs.setLanguage(lang)
    suspend fun setTheme(mode: com.example.ui.theme.SakinaThemeMode) = prefs.setTheme(mode)
    suspend fun setDisclaimerAccepted(accepted: Boolean) = prefs.setDisclaimerAccepted(accepted)
    suspend fun setCountryCode(code: String) = prefs.setCountryCode(code)
    suspend fun setPin(rawPin: String?) = prefs.setPinHash(rawPin?.let { sha256(it) })
    suspend fun setBiometricEnabled(enabled: Boolean) = prefs.setBiometricEnabled(enabled)
    suspend fun saveReminders(
        bedEnabled: Boolean, bedTime: String,
        moodEnabled: Boolean, moodTime: String,
        medsEnabled: Boolean, medsTime: String
    ) = prefs.saveReminders(bedEnabled, bedTime, moodEnabled, moodTime, medsEnabled, medsTime)

    suspend fun addMood(
        moodScore: Int,
        anxietyLevel: Int,
        energyLevel: Int,
        note: String,
        tags: List<String>,
        dateIso: String = todayIso()
    ) {
        dao.insertMood(
            MoodEntry(
                dateIso = dateIso,
                moodScore = moodScore.coerceIn(1, 5),
                anxietyLevel = anxietyLevel.coerceIn(1, 10),
                energyLevel = energyLevel.coerceIn(1, 10),
                note = note.trim(),
                tagsCsv = tags.joinToString(",")
            )
        )
    }

    suspend fun addSleep(
        bedTime: String,
        wakeTime: String,
        awakenings: Int,
        quality: Int,
        hadCaffeine: Boolean,
        usedPhone: Boolean,
        dateIso: String = todayIso()
    ) {
        dao.insertSleep(
            SleepEntry(
                dateIso = dateIso,
                bedTime = bedTime,
                wakeTime = wakeTime,
                durationHours = calculateSleepHours(bedTime, wakeTime),
                awakenings = awakenings.coerceAtLeast(0),
                quality = quality.coerceIn(1, 5),
                hadCaffeine = hadCaffeine,
                usedPhone = usedPhone
            )
        )
    }

    suspend fun addCbtRecord(situation: String, thought: String, feeling: String, balanced: String) {
        dao.insertCbt(
            CbtRecord(
                dateIso = todayIso(),
                situation = situation.trim(),
                automaticThought = thought.trim(),
                feeling = feeling.trim(),
                balancedThought = balanced.trim()
            )
        )
    }

    suspend fun addWorry(text: String, isControllable: Boolean) {
        dao.insertWorry(
            WorryEntry(
                dateIso = todayIso(),
                text = text.trim(),
                isControllable = isControllable
            )
        )
    }

    suspend fun addGratitude(item1: String, item2: String, item3: String) {
        dao.insertGratitude(
            GratitudeEntry(
                dateIso = todayIso(),
                item1 = item1.trim(),
                item2 = item2.trim(),
                item3 = item3.trim()
            )
        )
    }

    suspend fun addAssessment(type: String, score: Int, maxScore: Int, levelKey: String) {
        dao.insertAssessment(
            AssessmentResult(
                type = type,
                score = score,
                maxScore = maxScore,
                levelKey = levelKey,
                dateIso = todayIso()
            )
        )
    }

    suspend fun ensureDefaultTasks(defaultTitles: List<String>) {
        val existing = dao.getAllTasksOnce()
        if (existing.isEmpty()) {
            defaultTitles.forEach { title ->
                dao.insertTask(BehavioralTask(title = title, isCustom = false))
            }
        }
    }

    suspend fun addCustomTask(title: String) {
        if (title.isBlank()) return
        dao.insertTask(BehavioralTask(title = title.trim(), isCustom = true))
    }

    suspend fun toggleTaskCompletion(task: BehavioralTask, currentStreak: Int, lastDateIso: String?) {
        val today = todayIso()
        val alreadyDoneToday = task.lastCompletedDateIso == today
        val updated = task.copy(lastCompletedDateIso = if (alreadyDoneToday) null else today)
        dao.updateTask(updated)

        if (!alreadyDoneToday && lastDateIso != today) {
            val newStreak = if (lastDateIso != null && daysBetweenIso(lastDateIso, today) == 1) {
                currentStreak + 1
            } else {
                1
            }
            prefs.updateStreak(newStreak, today)
        }
    }

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val moodsArr = JSONArray()
        dao.getAllMoodsOnce().forEach { m ->
            moodsArr.put(JSONObject().apply {
                put("dateIso", m.dateIso)
                put("timestamp", m.timestamp)
                put("moodScore", m.moodScore)
                put("anxietyLevel", m.anxietyLevel)
                put("energyLevel", m.energyLevel)
                put("note", m.note)
                put("tagsCsv", m.tagsCsv)
            })
        }
        root.put("moods", moodsArr)

        val sleepArr = JSONArray()
        dao.getAllSleepOnce().forEach { s ->
            sleepArr.put(JSONObject().apply {
                put("dateIso", s.dateIso)
                put("timestamp", s.timestamp)
                put("bedTime", s.bedTime)
                put("wakeTime", s.wakeTime)
                put("durationHours", s.durationHours.toDouble())
                put("awakenings", s.awakenings)
                put("quality", s.quality)
                put("hadCaffeine", s.hadCaffeine)
                put("usedPhone", s.usedPhone)
            })
        }
        root.put("sleep", sleepArr)

        val cbtArr = JSONArray()
        dao.getAllCbtOnce().forEach { c ->
            cbtArr.put(JSONObject().apply {
                put("dateIso", c.dateIso)
                put("timestamp", c.timestamp)
                put("situation", c.situation)
                put("automaticThought", c.automaticThought)
                put("feeling", c.feeling)
                put("balancedThought", c.balancedThought)
            })
        }
        root.put("cbt", cbtArr)

        val worriesArr = JSONArray()
        dao.getAllWorriesOnce().forEach { w ->
            worriesArr.put(JSONObject().apply {
                put("dateIso", w.dateIso)
                put("timestamp", w.timestamp)
                put("text", w.text)
                put("isControllable", w.isControllable)
            })
        }
        root.put("worries", worriesArr)

        val gratArr = JSONArray()
        dao.getAllGratitudeOnce().forEach { g ->
            gratArr.put(JSONObject().apply {
                put("dateIso", g.dateIso)
                put("timestamp", g.timestamp)
                put("item1", g.item1)
                put("item2", g.item2)
                put("item3", g.item3)
            })
        }
        root.put("gratitude", gratArr)

        val assessArr = JSONArray()
        dao.getAllAssessmentsOnce().forEach { a ->
            assessArr.put(JSONObject().apply {
                put("type", a.type)
                put("score", a.score)
                put("maxScore", a.maxScore)
                put("levelKey", a.levelKey)
                put("dateIso", a.dateIso)
                put("timestamp", a.timestamp)
            })
        }
        root.put("assessments", assessArr)

        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Boolean {
        return runCatching {
            val root = JSONObject(jsonString)
            val moodsArr = root.optJSONArray("moods")
            if (moodsArr != null) {
                for (i in 0 until moodsArr.length()) {
                    val o = moodsArr.getJSONObject(i)
                    dao.insertMood(
                        MoodEntry(
                            dateIso = o.getString("dateIso"),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                            moodScore = o.getInt("moodScore"),
                            anxietyLevel = o.getInt("anxietyLevel"),
                            energyLevel = o.getInt("energyLevel"),
                            note = o.optString("note", ""),
                            tagsCsv = o.optString("tagsCsv", "")
                        )
                    )
                }
            }
            val sleepArr = root.optJSONArray("sleep")
            if (sleepArr != null) {
                for (i in 0 until sleepArr.length()) {
                    val o = sleepArr.getJSONObject(i)
                    dao.insertSleep(
                        SleepEntry(
                            dateIso = o.getString("dateIso"),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                            bedTime = o.getString("bedTime"),
                            wakeTime = o.getString("wakeTime"),
                            durationHours = o.getDouble("durationHours").toFloat(),
                            awakenings = o.optInt("awakenings", 0),
                            quality = o.optInt("quality", 3),
                            hadCaffeine = o.optBoolean("hadCaffeine", false),
                            usedPhone = o.optBoolean("usedPhone", false)
                        )
                    )
                }
            }
            val cbtArr = root.optJSONArray("cbt")
            if (cbtArr != null) {
                for (i in 0 until cbtArr.length()) {
                    val o = cbtArr.getJSONObject(i)
                    dao.insertCbt(
                        CbtRecord(
                            dateIso = o.getString("dateIso"),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                            situation = o.optString("situation", ""),
                            automaticThought = o.optString("automaticThought", ""),
                            feeling = o.optString("feeling", ""),
                            balancedThought = o.optString("balancedThought", "")
                        )
                    )
                }
            }
            val worriesArr = root.optJSONArray("worries")
            if (worriesArr != null) {
                for (i in 0 until worriesArr.length()) {
                    val o = worriesArr.getJSONObject(i)
                    dao.insertWorry(
                        WorryEntry(
                            dateIso = o.getString("dateIso"),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                            text = o.optString("text", ""),
                            isControllable = o.optBoolean("isControllable", false)
                        )
                    )
                }
            }
            val gratArr = root.optJSONArray("gratitude")
            if (gratArr != null) {
                for (i in 0 until gratArr.length()) {
                    val o = gratArr.getJSONObject(i)
                    dao.insertGratitude(
                        GratitudeEntry(
                            dateIso = o.getString("dateIso"),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                            item1 = o.optString("item1", ""),
                            item2 = o.optString("item2", ""),
                            item3 = o.optString("item3", "")
                        )
                    )
                }
            }
            val assessArr = root.optJSONArray("assessments")
            if (assessArr != null) {
                for (i in 0 until assessArr.length()) {
                    val o = assessArr.getJSONObject(i)
                    dao.insertAssessment(
                        AssessmentResult(
                            type = o.getString("type"),
                            score = o.getInt("score"),
                            maxScore = o.getInt("maxScore"),
                            levelKey = o.getString("levelKey"),
                            dateIso = o.getString("dateIso"),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
            true
        }.getOrDefault(false)
    }

    suspend fun wipeAllData() {
        dao.clearMoods()
        dao.clearSleep()
        dao.clearCbt()
        dao.clearWorries()
        dao.clearGratitude()
        dao.clearTasks()
        dao.clearAssessments()
        prefs.clearAll()
    }

    companion object {
        fun sha256(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun todayIso(timeMs: Long = System.currentTimeMillis()): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Date(timeMs))
        }

        fun calculateSleepHours(bedTime: String, wakeTime: String): Float {
            val bParts = bedTime.split(":").mapNotNull { it.toIntOrNull() }
            val wParts = wakeTime.split(":").mapNotNull { it.toIntOrNull() }
            if (bParts.size != 2 || wParts.size != 2) return 0f
            val bedMin = bParts[0] * 60 + bParts[1]
            val wakeMin = wParts[0] * 60 + wParts[1]
            var diff = wakeMin - bedMin
            if (diff <= 0) diff += 1440
            return ((diff / 60f) * 10f).roundToInt() / 10f
        }

        fun daysBetweenIso(startIso: String, endIso: String): Int {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d1 = fmt.parse(startIso) ?: return 0
            val d2 = fmt.parse(endIso) ?: return 0
            val diffMs = d2.time - d1.time
            return (diffMs / 86_400_000L).toInt()
        }

        fun hasConsecutiveLowMood(moods: List<MoodEntry>, thresholdDays: Int = 3): Boolean {
            if (moods.isEmpty()) return false
            val latestByDay = linkedMapOf<String, MoodEntry>()
            moods.sortedByDescending { it.timestamp }.forEach { entry ->
                if (!latestByDay.containsKey(entry.dateIso)) {
                    latestByDay[entry.dateIso] = entry
                }
            }
            val sortedDays = latestByDay.keys.sortedDescending()
            if (sortedDays.size < thresholdDays) return false

            var consecutive = 0
            var prevDay: String? = null
            for (day in sortedDays) {
                val entry = latestByDay[day] ?: continue
                if (entry.moodScore > 2) break
                if (prevDay != null && daysBetweenIso(day, prevDay) != 1) break
                consecutive++
                prevDay = day
                if (consecutive >= thresholdDays) return true
            }
            return false
        }

        fun dateDaysAgoIso(daysAgo: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(cal.time)
        }
    }
}
