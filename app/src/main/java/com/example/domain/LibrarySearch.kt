package com.example.domain

/** One search result across the short articles and both long guides. */
data class LibraryHit(
    val kind: String,
    val sectionId: String?,
    val readId: String,
    val titleAr: String,
    val titleEn: String,
    val snippetAr: String,
    val snippetEn: String,
    val minutes: Int
)

/**
 * Plain search over everything he can read. Arabic is matched loosely: diacritics are dropped
 * and the common letter variants are unified, so searching ادارة finds إدارة.
 */
object LibrarySearch {

    private val tashkeel = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

    fun normalize(input: String): String {
        var s = input.lowercase()
        s = tashkeel.replace(s, "")
        s = s.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        s = s.replace('ى', 'ي').replace('ئ', 'ي').replace('ؤ', 'و')
        s = s.replace('ة', 'ه')
        s = s.replace('ـ', ' ')
        return s.trim()
    }

    private fun snippet(paragraphs: List<String>, needle: String): String {
        if (needle.isEmpty()) return paragraphs.firstOrNull().orEmpty()
        val hit = paragraphs.firstOrNull { normalize(it).contains(needle) }
            ?: paragraphs.firstOrNull().orEmpty()
        return if (hit.length <= 160) hit else hit.take(157) + "..."
    }

    /** One searchable entry with its already-normalised text. */
    private class Indexed(
        val hit: LibraryHit,
        val haystack: String,
        val bodyAr: List<String>,
        val bodyEn: List<String>
    )

    /**
     * Normalising every article and every guide read is the expensive part of a search, and the
     * catalogue is bundled with the app, so the index is built once per process and kept in
     * memory for as long as the app runs. It is not a stale-data risk: nothing can change it
     * while the process lives.
     */
    private val index: List<Indexed> by lazy { buildIndex() }

    private fun buildIndex(): List<Indexed> {
        val entries = mutableListOf<Indexed>()
        ArticlesCatalog.all.forEach { article ->
            entries += Indexed(
                hit = LibraryHit(
                    kind = "article",
                    sectionId = null,
                    readId = article.id,
                    titleAr = article.titleAr,
                    titleEn = article.titleEn,
                    snippetAr = "",
                    snippetEn = "",
                    minutes = article.minutes
                ),
                haystack = normalize(
                    article.titleAr + " " + article.titleEn + " " +
                        article.bodyAr.joinToString(" ") + " " + article.bodyEn.joinToString(" ")
                ),
                bodyAr = article.bodyAr,
                bodyEn = article.bodyEn
            )
        }
        GuidesCatalog.all.forEach { section ->
            section.reads.forEach { read ->
                entries += Indexed(
                    hit = LibraryHit(
                        kind = "guide",
                        sectionId = section.id,
                        readId = read.id,
                        titleAr = read.titleAr,
                        titleEn = read.titleEn,
                        snippetAr = "",
                        snippetEn = "",
                        minutes = read.minutes
                    ),
                    haystack = normalize(
                        read.titleAr + " " + read.titleEn + " " +
                            read.bodyAr.joinToString(" ") + " " + read.bodyEn.joinToString(" ")
                    ),
                    bodyAr = read.bodyAr,
                    bodyEn = read.bodyEn
                )
            }
        }
        return entries
    }

    fun search(rawQuery: String, limit: Int = 40): List<LibraryHit> {
        val q = normalize(rawQuery)
        if (q.length < 2) return emptyList()
        return index.asSequence()
            .filter { it.haystack.contains(q) }
            .map {
                it.hit.copy(
                    snippetAr = snippet(it.bodyAr, q),
                    snippetEn = snippet(it.bodyEn, q)
                )
            }
            .sortedWith(compareBy({ it.minutes }, { it.readId }))
            .take(limit)
            .toList()
    }
}
