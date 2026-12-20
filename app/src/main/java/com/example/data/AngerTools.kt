package com.example.data

import com.example.util.SimpleJson

/**
 * The two anger tools that needed storing: the time-out plan he writes once while calm, and the
 * log of what happened. Both stay on the device, like the safety plan.
 */
data class TimeoutPlan(
    val signs: String = "",
    val line: String = "",
    val place: String = "",
    val minutes: Int = 15,
    val calmDown: String = "",
    val returnLine: String = ""
) {
    val isEmpty: Boolean
        get() = signs.isBlank() && line.isBlank() && place.isBlank() &&
            calmDown.isBlank() && returnLine.isBlank()
}

data class AngerLogEntry(
    val id: String,
    val dateIso: String,
    val situation: String,
    val intensity: Int,
    val thoughts: String,
    val body: String,
    val action: String,
    val betterNextTime: String
)

/**
 * One JSON object with an entries array, written with the project's pure-Kotlin helper so the
 * encoding behaves the same in unit tests as on the phone.
 */
object AngerLogCodec {

    /** Newest first, capped so the preference file cannot grow without limit. */
    const val MAX_ENTRIES = 200

    fun encode(entries: List<AngerLogEntry>): String {
        val objects = entries.take(MAX_ENTRIES).joinToString(",") { e ->
            SimpleJson.stringifyFlatObject(
                listOf(
                    "id" to e.id,
                    "date" to e.dateIso,
                    "situation" to e.situation,
                    "intensity" to e.intensity,
                    "thoughts" to e.thoughts,
                    "body" to e.body,
                    "action" to e.action,
                    "better" to e.betterNextTime
                )
            ).replace("\n", " ")
        }
        return "{\"entries\":[" + objects + "]}"
    }

    fun decode(raw: String?): List<AngerLogEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        val arr = runCatching { SimpleJson.parseObject(raw).optArr("entries") }.getOrNull()
            ?: return emptyList()
        val out = mutableListOf<AngerLogEntry>()
        for (i in 0 until arr.length) {
            runCatching {
                val o = arr.obj(i)
                out += AngerLogEntry(
                    id = o.optStr("id"),
                    dateIso = o.optStr("date"),
                    situation = o.optStr("situation"),
                    intensity = o.optInt("intensity", 0),
                    thoughts = o.optStr("thoughts"),
                    body = o.optStr("body"),
                    action = o.optStr("action"),
                    betterNextTime = o.optStr("better")
                )
            }
        }
        return out.take(MAX_ENTRIES)
    }

    /** Adds one entry at the top and keeps the list bounded. Pure, so it is testable. */
    fun add(entries: List<AngerLogEntry>, entry: AngerLogEntry): List<AngerLogEntry> =
        (listOf(entry) + entries).take(MAX_ENTRIES)
}
