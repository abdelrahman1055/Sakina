package com.example.data

import android.content.Context
import com.example.i18n.AppLanguage
import com.example.security.SakinaSecurity
import com.example.ui.theme.SakinaThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class BackupPreview(
    val totalRecords: Int,
    val dosesCount: Int = 0,
    val hasSafetyPlan: Boolean = false,
    val moodsCount: Int,
    val sleepCount: Int,
    val cbtCount: Int,
    val worriesCount: Int,
    val gratitudeCount: Int,
    val assessmentsCount: Int,
    val presetsCount: Int
)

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
    val soundPresetsFlow: Flow<List<SoundPreset>> = dao.observeSoundPresets()
    val medicationDosesFlow: Flow<List<MedicationDose>> = dao.observeMedicationDoses()

    suspend fun setLanguage(lang: AppLanguage) = prefs.setLanguage(lang)
    suspend fun setTheme(mode: SakinaThemeMode) = prefs.setTheme(mode)
    suspend fun setDisclaimerAccepted(accepted: Boolean) = prefs.setDisclaimerAccepted(accepted)
    suspend fun setOnboardingGoals(goals: Set<OnboardingGoal>) = prefs.setOnboardingGoals(goals)
    suspend fun setAssessmentNoticeAcknowledged(acknowledged: Boolean) =
        prefs.setAssessmentNoticeAcknowledged(acknowledged)
    suspend fun setCountryCode(code: String) = prefs.setCountryCode(code)

    suspend fun saveTimeoutPlan(plan: TimeoutPlan) = prefs.saveTimeoutPlan(plan)

    suspend fun exerciseSessionsOnce(): List<ExerciseSession> = dao.getAllExerciseSessionsOnce()

    suspend fun setReadingScale(scale: Float) = prefs.setReadingScale(scale)

    suspend fun setComfortableReading(enabled: Boolean) = prefs.setComfortableReading(enabled)

    /** Adds one anger log entry at the top of the stored list. */
    suspend fun addAngerLogEntry(entry: AngerLogEntry) {
        val current = AngerLogCodec.decode(prefs.settingsFlow.first().angerLogRaw)
        prefs.saveAngerLog(AngerLogCodec.add(current, entry))
    }

    suspend fun clearAngerLog() = prefs.saveAngerLog(emptyList())

    suspend fun saveSafetyPlan(
        warningSigns: String,
        whatHelps: String,
        contacts: String,
        professionals: String
    ) = prefs.saveSafetyPlan(warningSigns, whatHelps, contacts, professionals)

    /** Records one medication slot of one day. Tapping again overwrites the same slot. */
    suspend fun logDose(dateIso: String, timeLabel: String, taken: Boolean) {
        dao.insertMedicationDose(
            MedicationDose(dateIso = dateIso, timeLabel = timeLabel, taken = taken)
        )
    }

    suspend fun setPin(context: Context, rawPin: String?) {
        if (rawPin != null) {
            SakinaSecurity.savePin(context, rawPin)
            prefs.setPinHash("PBKDF2_SECURE")
        } else {
            SakinaSecurity.clearPin(context)
            prefs.setPinHash(null)
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) = prefs.setBiometricEnabled(enabled)
    suspend fun setBlockScreenshots(enabled: Boolean) = prefs.setBlockScreenshots(enabled)
    suspend fun setPrivacyNotificationMode(enabled: Boolean) = prefs.setPrivacyNotificationMode(enabled)

    suspend fun saveReminders(reminders: ReminderSettings) = prefs.saveReminders(reminders)

    /** Replaces the built-in daily steps with ones that match the goals the user picked. */
    suspend fun syncGoalTasks(desired: List<Pair<String, String>>) {
        if (desired.isEmpty()) return
        val existing = dao.getAllTasksOnce().filter { !it.isCustom }
        val desiredKeys = desired.map { "goal:" + it.first }.toSet()
        val staleIds = existing.filter { it.taskKey !in desiredKeys }.map { it.id }
        if (staleIds.isNotEmpty()) dao.deleteCustomTaskIds(staleIds)
        val existingKeys = existing.map { it.taskKey }.toSet()
        val missing = desired
            .filter { ("goal:" + it.first) !in existingKeys }
            .map { task -> BehavioralTask(title = task.second, isCustom = false, taskKey = "goal:" + task.first) }
        if (missing.isNotEmpty()) dao.insertTasks(missing)
    }

    // Mood CRUD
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

    suspend fun updateMood(entry: MoodEntry) = dao.updateMood(entry)
    suspend fun deleteMood(id: Long) = dao.deleteMoodById(id)

    // Sleep CRUD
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

    suspend fun updateSleep(entry: SleepEntry) {
        dao.updateSleep(entry.copy(durationHours = calculateSleepHours(entry.bedTime, entry.wakeTime)))
    }

    suspend fun deleteSleep(id: Long) = dao.deleteSleepById(id)

    // CBT CRUD
    suspend fun addCbtRecord(
        situation: String,
        thought: String,
        feeling: String,
        balanced: String,
        distortionsCsv: String = "",
        distressBefore: Int? = null,
        distressAfter: Int? = null
    ) {
        dao.insertCbt(
            CbtRecord(
                dateIso = todayIso(),
                situation = situation.trim(),
                automaticThought = thought.trim(),
                feeling = feeling.trim(),
                balancedThought = balanced.trim(),
                distortionsCsv = distortionsCsv,
                distressBefore = distressBefore,
                distressAfter = distressAfter
            )
        )
    }

    suspend fun updateCbtRecord(record: CbtRecord) = dao.updateCbt(record)
    suspend fun deleteCbtRecord(id: Long) = dao.deleteCbtById(id)

    // Worry Time CRUD
    suspend fun addWorry(text: String, isControllable: Boolean) {
        dao.insertWorry(
            WorryEntry(
                dateIso = todayIso(),
                text = text.trim(),
                isControllable = isControllable
            )
        )
    }

    suspend fun deleteWorry(id: Long) = dao.deleteWorryById(id)

    /** Records the optional follow-up answer on a worry he already dropped. */
    suspend fun answerWorry(text: String, isControllable: Boolean) {
        if (text.isBlank()) return
        dao.answerWorry(text, todayIso(), isControllable)
    }

    // Gratitude CRUD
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

    suspend fun deleteGratitude(id: Long) = dao.deleteGratitudeById(id)

    // Assessments
    suspend fun addAssessment(
        type: String,
        score: Int,
        maxScore: Int,
        levelKey: String,
        answersJson: String = "",
        isProvisional: Boolean = false
    ) {
        dao.insertAssessment(
            AssessmentResult(
                type = type,
                score = score,
                maxScore = maxScore,
                levelKey = levelKey,
                dateIso = todayIso(),
                answersJson = answersJson,
                isProvisional = isProvisional
            )
        )
    }

    // Sound presets
    suspend fun saveSoundPreset(name: String, tracks: Map<String, Float>) {
        if (name.isBlank() || tracks.isEmpty()) return
        val encoded = tracks.entries.joinToString(";") { "${it.key}=${it.value}" }
        dao.insertSoundPreset(SoundPreset(name = name.trim(), tracksEncoded = encoded))
    }

    suspend fun deleteSoundPreset(id: Long) = dao.deleteSoundPresetById(id)

    // Behavioral Activation
    suspend fun ensureDefaultTasks(defaultTaskPairs: List<Pair<String, String>>) {
        val existing = dao.getAllTasksOnce()
        if (existing.isEmpty()) {
            val seeds = defaultTaskPairs.map { (key, title) ->
                BehavioralTask(title = title, isCustom = false, taskKey = key)
            }
            if (seeds.isNotEmpty()) dao.insertTasks(seeds)
        } else {
            // Backfill taskKey for existing non-custom tasks migrated from older DB versions
            val backfilled = existing.filter { !it.isCustom && it.taskKey.isBlank() }
                .mapIndexedNotNull { index, task ->
                    val inferredKey = defaultTaskPairs.getOrNull(index)?.first ?: return@mapIndexedNotNull null
                    task.copy(taskKey = inferredKey)
                }
            if (backfilled.isNotEmpty()) dao.updateTasks(backfilled)
        }
    }

    suspend fun addCustomTask(title: String) {
        if (title.isBlank()) return
        dao.insertTask(BehavioralTask(title = title.trim(), isCustom = true, taskKey = ""))
    }

    suspend fun deleteCustomTask(id: Long) = dao.deleteCustomTaskById(id)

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

    suspend fun exportBackupJson(password: String? = null): String {
        val root = JSONObject()
        root.put("version", 3)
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
                put("distortionsCsv", c.distortionsCsv)
                c.distressBefore?.let { put("distressBefore", it) }
                c.distressAfter?.let { put("distressAfter", it) }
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
                put("answersJson", a.answersJson)
                put("isProvisional", a.isProvisional)
            })
        }
        root.put("assessments", assessArr)

        val presetsArr = JSONArray()
        dao.getAllSoundPresetsOnce().forEach { p ->
            presetsArr.put(JSONObject().apply {
                put("name", p.name)
                put("tracksEncoded", p.tracksEncoded)
                put("createdAt", p.createdAt)
            })
        }
        root.put("presets", presetsArr)

        // Everything that is not a log row: the safety plan and the medication doses.
        val dosesArr = JSONArray()
        dao.getAllMedicationDosesOnce().forEach { d ->
            dosesArr.put(JSONObject().apply {
                put("dateIso", d.dateIso)
                put("timeLabel", d.timeLabel)
                put("taken", d.taken)
                put("recordedAt", d.recordedAt)
            })
        }
        root.put("medicationDoses", dosesArr)

        val safety = prefs.settingsFlow.first()
        root.put("safetyPlan", JSONObject().apply {
            put("warningSigns", safety.safetyWarningSigns)
            put("whatHelps", safety.safetyWhatHelps)
            put("contacts", safety.safetyContacts)
            put("professionals", safety.safetyProfessionals)
        })

        root.put("timeoutPlan", JSONObject().apply {
            put("signs", safety.timeoutSigns)
            put("line", safety.timeoutLine)
            put("place", safety.timeoutPlace)
            put("minutes", safety.timeoutMinutes)
            put("calmDown", safety.timeoutCalm)
            put("returnLine", safety.timeoutReturn)
        })

        val angerArr = JSONArray()
        AngerLogCodec.decode(safety.angerLogRaw).forEach { e ->
            angerArr.put(JSONObject().apply {
                put("id", e.id)
                put("date", e.dateIso)
                put("situation", e.situation)
                put("intensity", e.intensity)
                put("thoughts", e.thoughts)
                put("body", e.body)
                put("action", e.action)
                put("better", e.betterNextTime)
            })
        }
        root.put("angerLog", angerArr)

        val plainJson = root.toString(2)
        return if (!password.isNullOrBlank()) {
            SakinaSecurity.encryptBackupWithPassword(plainJson, password)
        } else {
            plainJson
        }
    }

    suspend fun importBackupJson(
        rawContent: String,
        password: String? = null,
        replaceExisting: Boolean = false
    ): Boolean {
        val plainJson = if (SakinaSecurity.isEncryptedBackupEnvelope(rawContent)) {
            if (password.isNullOrBlank()) return false
            SakinaSecurity.decryptBackupWithPassword(rawContent, password) ?: return false
        } else {
            rawContent
        }

        val parsed = parseBackupBundle(plainJson) ?: return false
        return runCatching {
            dao.importBundleTransaction(
                replaceExisting = replaceExisting,
                moods = parsed.moods,
                sleepEntries = parsed.sleep,
                cbtRecords = parsed.cbt,
                worries = parsed.worries,
                gratitude = parsed.gratitude,
                assessments = parsed.assessments,
                presets = parsed.presets,
                doses = parsed.doses
            )
            parsed.timeoutPlan?.let { prefs.saveTimeoutPlan(it) }
            parsed.angerLog?.let { prefs.saveAngerLog(it) }
            parsed.safety?.let { plan ->
                prefs.saveSafetyPlan(
                    warningSigns = plan.warningSigns,
                    whatHelps = plan.whatHelps,
                    contacts = plan.contacts,
                    professionals = plan.professionals
                )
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
        dao.clearSoundPresets()
        prefs.clearAll()
    }

    companion object {
        private data class SafetyPlanBackup(
            val warningSigns: String,
            val whatHelps: String,
            val contacts: String,
            val professionals: String
        )

        private data class ParsedBundle(
            val doses: List<MedicationDose>,
            val safety: SafetyPlanBackup?,
            val timeoutPlan: TimeoutPlan? = null,
            val angerLog: List<AngerLogEntry>? = null,
            val moods: List<MoodEntry>,
            val sleep: List<SleepEntry>,
            val cbt: List<CbtRecord>,
            val worries: List<WorryEntry>,
            val gratitude: List<GratitudeEntry>,
            val assessments: List<AssessmentResult>,
            val presets: List<SoundPreset>
        )

        fun previewPlainBackup(plainJson: String): BackupPreview? {
            val bundle = parseBackupBundle(plainJson) ?: return null
            return BackupPreview(
                totalRecords = bundle.moods.size + bundle.sleep.size + bundle.cbt.size +
                    bundle.worries.size + bundle.gratitude.size + bundle.assessments.size +
                    bundle.presets.size + bundle.doses.size,
                dosesCount = bundle.doses.size,
                hasSafetyPlan = bundle.safety != null,
                moodsCount = bundle.moods.size,
                sleepCount = bundle.sleep.size,
                cbtCount = bundle.cbt.size,
                worriesCount = bundle.worries.size,
                gratitudeCount = bundle.gratitude.size,
                assessmentsCount = bundle.assessments.size,
                presetsCount = bundle.presets.size
            )
        }

        private fun parseBackupBundle(jsonString: String): ParsedBundle? {
            return runCatching {
                val root = JSONObject(jsonString)
                val version = root.optInt("version", -1)
                val hasKnownSection = root.has("moods") || root.has("sleep") ||
                    root.has("cbt") || root.has("worries") ||
                    root.has("gratitude") || root.has("assessments")
                if (version <= 0 && !hasKnownSection) return null

                val moods = buildList {
                    val arr = root.optJSONArray("moods") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            MoodEntry(
                                dateIso = o.getString("dateIso"),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                                moodScore = o.getInt("moodScore").coerceIn(1, 5),
                                anxietyLevel = o.getInt("anxietyLevel").coerceIn(1, 10),
                                energyLevel = o.getInt("energyLevel").coerceIn(1, 10),
                                note = o.optString("note", ""),
                                tagsCsv = o.optString("tagsCsv", "")
                            )
                        )
                    }
                }

                val sleep = buildList {
                    val arr = root.optJSONArray("sleep") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            SleepEntry(
                                dateIso = o.getString("dateIso"),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                                bedTime = o.getString("bedTime"),
                                wakeTime = o.getString("wakeTime"),
                                durationHours = o.getDouble("durationHours").toFloat(),
                                awakenings = o.optInt("awakenings", 0).coerceAtLeast(0),
                                quality = o.optInt("quality", 3).coerceIn(1, 5),
                                hadCaffeine = o.optBoolean("hadCaffeine", false),
                                usedPhone = o.optBoolean("usedPhone", false)
                            )
                        )
                    }
                }

                val cbt = buildList {
                    val arr = root.optJSONArray("cbt") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            CbtRecord(
                                dateIso = o.getString("dateIso"),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                                situation = o.optString("situation", ""),
                                automaticThought = o.optString("automaticThought", ""),
                                feeling = o.optString("feeling", ""),
                                balancedThought = o.optString("balancedThought", ""),
                                distortionsCsv = o.optString("distortionsCsv", ""),
                                distressBefore = if (o.has("distressBefore")) o.optInt("distressBefore") else null,
                                distressAfter = if (o.has("distressAfter")) o.optInt("distressAfter") else null
                            )
                        )
                    }
                }

                val worries = buildList {
                    val arr = root.optJSONArray("worries") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            WorryEntry(
                                dateIso = o.getString("dateIso"),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                                text = o.optString("text", ""),
                                isControllable = o.optBoolean("isControllable", false)
                            )
                        )
                    }
                }

                val gratitude = buildList {
                    val arr = root.optJSONArray("gratitude") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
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

                val assessments = buildList {
                    val arr = root.optJSONArray("assessments") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            AssessmentResult(
                                type = o.getString("type"),
                                score = o.getInt("score"),
                                maxScore = o.getInt("maxScore"),
                                levelKey = o.getString("levelKey"),
                                dateIso = o.getString("dateIso"),
                                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                                answersJson = o.optString("answersJson", ""),
                                isProvisional = o.optBoolean("isProvisional", false)
                            )
                        )
                    }
                }

                val presets = buildList {
                    val arr = root.optJSONArray("presets") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            SoundPreset(
                                name = o.getString("name"),
                                tracksEncoded = o.getString("tracksEncoded"),
                                createdAt = o.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                    }
                }

                val doses = buildList {
                    val arr = root.optJSONArray("medicationDoses") ?: return@buildList
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val time = o.optString("timeLabel", "")
                        val date = o.optString("dateIso", "")
                        if (date.isBlank() || time.isBlank()) continue
                        add(
                            MedicationDose(
                                dateIso = date,
                                timeLabel = time,
                                taken = o.optBoolean("taken", false),
                                recordedAt = o.optLong("recordedAt", System.currentTimeMillis())
                            )
                        )
                    }
                }

                val safety = root.optJSONObject("safetyPlan")?.let { o ->
                    SafetyPlanBackup(
                        warningSigns = o.optString("warningSigns", ""),
                        whatHelps = o.optString("whatHelps", ""),
                        contacts = o.optString("contacts", ""),
                        professionals = o.optString("professionals", "")
                    )
                }

                val timeoutPlan = root.optJSONObject("timeoutPlan")?.let { o ->
                    TimeoutPlan(
                        signs = o.optString("signs", ""),
                        line = o.optString("line", ""),
                        place = o.optString("place", ""),
                        minutes = o.optInt("minutes", 15),
                        calmDown = o.optString("calmDown", ""),
                        returnLine = o.optString("returnLine", "")
                    )
                }

                val angerLog = root.optJSONArray("angerLog")?.let { arr ->
                    (0 until arr.length()).mapNotNull { i ->
                        val o = arr.optJSONObject(i) ?: return@mapNotNull null
                        AngerLogEntry(
                            id = o.optString("id"),
                            dateIso = o.optString("date"),
                            situation = o.optString("situation"),
                            intensity = o.optInt("intensity", 0),
                            thoughts = o.optString("thoughts"),
                            body = o.optString("body"),
                            action = o.optString("action"),
                            betterNextTime = o.optString("better")
                        )
                    }
                }

                ParsedBundle(
                    doses = doses,
                    safety = safety,
                    timeoutPlan = timeoutPlan,
                    angerLog = angerLog,
                    moods = moods,
                    sleep = sleep,
                    cbt = cbt,
                    worries = worries,
                    gratitude = gratitude,
                    assessments = assessments,
                    presets = presets
                )
            }.getOrNull()
        }

        fun sha256(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun todayIso(timeMs: Long = System.currentTimeMillis()): String {
            val cal = Calendar.getInstance().apply { timeInMillis = timeMs }
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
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

        /**
         * Exact proleptic Gregorian day number (Howard Hinnant algorithm) so DST transitions
         * or clock jumps never cause +/-1 day drift.
         */
        private fun parseIsoToEpochDays(iso: String): Long? {
            val parts = iso.trim().split("-")
            if (parts.size != 3) return null
            val yOrig = parts[0].toIntOrNull() ?: return null
            val mOrig = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (mOrig !in 1..12 || d !in 1..31) return null

            val y = yOrig - if (mOrig <= 2) 1 else 0
            val era = (if (y >= 0) y else y - 399) / 400
            val yoe = y - era * 400
            val doy = (153 * (mOrig + if (mOrig > 2) -3 else 9) + 2) / 5 + d - 1
            val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
            return era * 146097L + doe - 719468L
        }

        fun daysBetweenIso(startIso: String, endIso: String): Int {
            val startDays = parseIsoToEpochDays(startIso) ?: return 0
            val endDays = parseIsoToEpochDays(endIso) ?: return 0
            return (endDays - startDays).toInt()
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

        fun dateDaysAgoIso(daysAgo: Int, referenceDateIso: String = todayIso()): String {
            val parts = referenceDateIso.split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null) {
                    val cal = Calendar.getInstance().apply {
                        set(y, m - 1, d, 12, 0, 0)
                        add(Calendar.DAY_OF_YEAR, -daysAgo)
                    }
                    return String.format(
                        Locale.US,
                        "%04d-%02d-%02d",
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH) + 1,
                        cal.get(Calendar.DAY_OF_MONTH)
                    )
                }
            }
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            return todayIso(cal.timeInMillis)
        }
    }
}
