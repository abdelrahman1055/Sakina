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

    fun search(rawQuery: String, limit: Int = 40): List<LibraryHit> {
        val q = normalize(rawQuery)
        if (q.length < 2) return emptyList()
        val hits = mutableListOf<LibraryHit>()

        ArticlesCatalog.all.forEach { article ->
            val haystack = normalize(
                article.titleAr + " " + article.titleEn + " " +
                    article.bodyAr.joinToString(" ") + " " + article.bodyEn.joinToString(" ")
            )
            if (haystack.contains(q)) {
                hits += LibraryHit(
                    kind = "article",
                    sectionId = null,
                    readId = article.id,
                    titleAr = article.titleAr,
                    titleEn = article.titleEn,
                    snippetAr = snippet(article.bodyAr, q),
                    snippetEn = snippet(article.bodyEn, q),
                    minutes = article.minutes
                )
            }
        }

        GuidesCatalog.all.forEach { section ->
            section.reads.forEach { read ->
                val haystack = normalize(
                    read.titleAr + " " + read.titleEn + " " +
                        read.bodyAr.joinToString(" ") + " " + read.bodyEn.joinToString(" ")
                )
                if (haystack.contains(q)) {
                    hits += LibraryHit(
                        kind = "guide",
                        sectionId = section.id,
                        readId = read.id,
                        titleAr = read.titleAr,
                        titleEn = read.titleEn,
                        snippetAr = snippet(read.bodyAr, q),
                        snippetEn = snippet(read.bodyEn, q),
                        minutes = read.minutes
                    )
                }
            }
        }

        return hits
            .sortedWith(compareBy({ it.minutes }, { it.readId }))
            .take(limit)
    }
}
