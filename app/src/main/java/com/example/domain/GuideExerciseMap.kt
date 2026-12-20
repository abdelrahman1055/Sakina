package com.example.domain

/**
 * Which exercise belongs at the end of each read. Reading about anger should end with the tool
 * for it, not with a dead page. Null means the read has no matching tool yet.
 */
object GuideExerciseMap {

    private val byReadId: Map<String, String> = mapOf(
        // Anger
        "anger_signal" to "ANGER_LOG",
        "anger_body" to "BREATHING",
        "anger_vs_aggression" to "TIMEOUT_PLAN",
        "anger_triggers" to "ANGER_LOG",
        "anger_fuel" to "MOOD",
        "anger_timeout" to "TIMEOUT_PLAN",
        "anger_calm_tools" to "BREATHING",
        "anger_after" to "ANGER_LOG",
        "anger_help" to "TIMEOUT_PLAN",
        "anger_cant_leave" to "BREATHING",
        "anger_with_kids" to "TIMEOUT_PLAN",
        "anger_closest" to "ANGER_LOG",
        "anger_abuse_line" to "ANGER_LOG",
        "anger_at_work" to "ANGER_LOG",
        "anger_boss" to "ANGER_LOG",
        // Stress
        "stress_what" to "BREATHING",
        "stress_body" to "PMR",
        "stress_vs_anxiety" to "MOOD",
        "stress_sources" to "WORRY_TIME",
        "stress_self" to "GRATITUDE",
        "stress_fast_relief" to "BREATHING",
        "stress_one_step" to "ACTIVATION",
        "stress_basics" to "PMR",
        "stress_talk_help" to "WORRY_TIME",
        "stress_acute_chronic" to "MOOD",
        "stress_work" to "WORRY_TIME",
        "stress_home" to "PMR",
        "stress_helping_someone" to "BREATHING",
        "stress_pain" to "PMR",
        "stress_substances" to "MOOD",
        // Short articles
        "anxiety" to "BREATHING",
        "panic" to "BREATHING",
        "rumination" to "WORRY_TIME",
        "sleep" to "PMR",
        "low_mood" to "ACTIVATION"
    )

    fun forRead(readId: String?): String? = byReadId[readId]

    /** Only the keys the app actually has a screen for. */
    val knownKeys: Set<String> = setOf(
        "TIMEOUT_PLAN", "ANGER_LOG", "BREATHING", "PMR",
        "WORRY_TIME", "ACTIVATION", "GRATITUDE", "MOOD"
    )
}
