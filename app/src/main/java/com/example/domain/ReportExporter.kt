package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AssessmentResult
import com.example.data.MoodEntry
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import java.io.File
import java.io.FileOutputStream

data class WeeklyReportSummary(
    val dateLabel: String,
    val moodCount: Int,
    val sleepCount: Int,
    val avgMood: String,
    val avgAnxiety: String,
    val avgSleepHours: String,
    val avgSleepQuality: String,
    val topTags: String,
    val isMonthly: Boolean = false,
    val assessmentLines: List<String> = emptyList(),
    val insightLines: List<String> = emptyList()
)

object ReportExporter {

    fun computeWeeklySummary(
        moods: List<MoodEntry>,
        sleepEntries: List<SleepEntry>
    ): WeeklyReportSummary = computeReportSummary(
        moods = moods,
        sleepEntries = sleepEntries,
        assessments = emptyList(),
        insights = emptyList(),
        isMonthly = false,
        lang = AppLanguage.AR,
        privacyRedacted = false
    )

    fun computeReportSummary(
        moods: List<MoodEntry>,
        sleepEntries: List<SleepEntry>,
        assessments: List<AssessmentResult> = emptyList(),
        insights: List<WellnessInsight> = emptyList(),
        isMonthly: Boolean = false,
        lang: AppLanguage = AppLanguage.AR,
        privacyRedacted: Boolean = false
    ): WeeklyReportSummary {
        val windowDays = if (isMonthly) 30L else 7L
        val cutoffMs = System.currentTimeMillis() - windowDays * 86_400_000L
        val recentMoods = moods.filter { it.timestamp >= cutoffMs }
        val recentSleep = sleepEntries.filter { it.timestamp >= cutoffMs }

        val avgMood = if (recentMoods.isEmpty()) "—"
        else "%.1f".format(recentMoods.map { it.moodScore }.average())

        val avgAnxiety = if (recentMoods.isEmpty()) "—"
        else "%.1f".format(recentMoods.map { it.anxietyLevel }.average())

        val avgSleep = if (recentSleep.isEmpty()) "—"
        else "%.1f".format(recentSleep.map { it.durationHours.toDouble() }.average())

        val avgQuality = if (recentSleep.isEmpty()) "—"
        else "%.1f".format(recentSleep.map { it.quality }.average())

        val tagCounts = if (privacyRedacted) {
            if (lang == AppLanguage.AR) "مخفية للخصوصية" else "Hidden for privacy"
        } else {
            recentMoods
                .flatMap { it.tagsCsv.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(3)
                .joinToString(", ") { "${it.key} (${it.value})" }
                .ifEmpty { "—" }
        }

        val assessLines = if (privacyRedacted) {
            emptyList()
        } else {
            assessments.take(4).map { res ->
                val title = runCatching {
                    SelfAssessmentsCatalog.getDefinition(AssessmentType.valueOf(res.type), lang).title
                }.getOrDefault(res.type)
                "$title: ${res.score}/${res.maxScore} (${res.dateIso})"
            }
        }

        val insLines = if (privacyRedacted) emptyList() else insights.take(3).map { "${it.title}: ${it.detail}" }

        return WeeklyReportSummary(
            dateLabel = SakinaRepository.todayIso(),
            moodCount = recentMoods.size,
            sleepCount = recentSleep.size,
            avgMood = avgMood,
            avgAnxiety = avgAnxiety,
            avgSleepHours = avgSleep,
            avgSleepQuality = avgQuality,
            topTags = tagCounts,
            isMonthly = isMonthly,
            assessmentLines = assessLines,
            insightLines = insLines
        )
    }

    fun generateAndSharePdf(
        context: Context,
        summary: WeeklyReportSummary,
        strings: SakinaStrings,
        lang: AppLanguage = AppLanguage.AR
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val prefix = if (summary.isMonthly) "monthly" else "weekly"
            val file = File(dir, "sakina-$prefix-report-${summary.dateLabel}.pdf")

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            drawReportCanvas(context, canvas, 595f, 842f, summary, strings, lang, lightBackground = true)

            doc.finishPage(page)
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()

            val title = if (summary.isMonthly) strings.reportMonthlyTitle else strings.reportTitle
            shareFile(context, file, "application/pdf", title)
            true
        }.getOrDefault(false)
    }

    /** The doctor report: plain sections of his own numbers, shared as a PDF. */
    fun generateAndShareDoctorPdf(
        context: Context,
        report: DoctorReport,
        strings: SakinaStrings,
        lang: AppLanguage = AppLanguage.AR
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(dir, "sakina-doctor-${SakinaRepository.todayIso()}.pdf")
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            drawDoctorCanvas(context, page.canvas, 595f, 842f, report, strings, lang)
            doc.finishPage(page)
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            shareFile(context, file, "application/pdf", report.title)
            true
        }.getOrDefault(false)
    }

    private fun drawDoctorCanvas(
        context: Context,
        canvas: Canvas,
        width: Float,
        height: Float,
        report: DoctorReport,
        strings: SakinaStrings,
        lang: AppLanguage
    ) {
        val isAr = lang == AppLanguage.AR
        val margin = 40f
        val baseTypeface = loadTypeface(context, lang)
        canvas.drawColor(Color.WHITE)

        val titlePaint = TextPaint().apply {
            isAntiAlias = true
            typeface = Typeface.create(baseTypeface, Typeface.BOLD)
            textSize = 20f
            color = Color.rgb(24, 28, 50)
            textAlign = if (isAr) Paint.Align.RIGHT else Paint.Align.LEFT
        }
        val bodyPaint = TextPaint().apply {
            isAntiAlias = true
            typeface = baseTypeface
            textSize = 12f
            color = Color.rgb(40, 44, 60)
            textAlign = if (isAr) Paint.Align.RIGHT else Paint.Align.LEFT
        }
        val headingPaint = TextPaint().apply {
            isAntiAlias = true
            typeface = Typeface.create(baseTypeface, Typeface.BOLD)
            textSize = 14f
            color = Color.rgb(70, 60, 140)
            textAlign = if (isAr) Paint.Align.RIGHT else Paint.Align.LEFT
        }

        val textX = if (isAr) width - margin else margin
        var y = margin + 20f
        val textWidth = (width - margin * 2).toInt()

        y = drawWrappedText(canvas, report.title, textX, y, textWidth, titlePaint) + 8f
        y = drawWrappedText(canvas, report.periodLabel, textX, y, textWidth, bodyPaint) + 16f

        fun section(heading: String, lines: List<String>) {
            if (lines.isEmpty()) return
            y = drawWrappedText(canvas, heading, textX, y, textWidth, headingPaint) + 6f
            lines.forEach { line ->
                y = drawWrappedText(canvas, "\u2022 " + line, textX, y, textWidth, bodyPaint) + 4f
            }
            y += 12f
        }

        section(if (isAr) "\u0627\u0644\u0645\u0632\u0627\u062c" else "Mood", report.moodLines)
        section(if (isAr) "\u0627\u0644\u0646\u0648\u0645" else "Sleep", report.sleepLines)
        section(if (isAr) "\u0627\u0644\u0627\u0633\u062a\u0628\u064a\u0627\u0646\u0627\u062a" else "Questionnaires", report.assessmentLines)
        section(if (isAr) "\u0645\u0627 \u062a\u0645 \u062a\u0633\u062c\u064a\u0644\u0647" else "As recorded", report.safetyLines)
        section(if (isAr) "\u0627\u0644\u062f\u0648\u0627" else "Medication", report.medicationLines)
        section(if (isAr) "\u0627\u0644\u062a\u0645\u0627\u0631\u064a\u0646" else "Exercises", report.exerciseLines)
        section(if (isAr) "\u0645\u0644\u0627\u062d\u0638\u0627\u062a" else "Notes", report.insightLines)

        y += 8f
        drawWrappedText(canvas, report.disclaimer, textX, y, textWidth, bodyPaint)
    }

    fun generateAndSharePng(
        context: Context,
        summary: WeeklyReportSummary,
        strings: SakinaStrings,
        lang: AppLanguage = AppLanguage.AR
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val prefix = if (summary.isMonthly) "monthly" else "weekly"
            val file = File(dir, "sakina-$prefix-report-${summary.dateLabel}.png")

            val bmp = Bitmap.createBitmap(1080, 1480, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawReportCanvas(context, canvas, 1080f, 1480f, summary, strings, lang, lightBackground = false)

            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bmp.recycle()

            val title = if (summary.isMonthly) strings.reportMonthlyTitle else strings.reportTitle
            shareFile(context, file, "image/png", title)
            true
        }.getOrDefault(false)
    }

    private fun loadTypeface(context: Context, lang: AppLanguage): Typeface {
        val fontRes = if (lang == AppLanguage.AR) R.font.cairo else R.font.plus_jakarta_sans
        return runCatching { ResourcesCompat.getFont(context, fontRes) }.getOrNull() ?: Typeface.DEFAULT
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        paint: TextPaint
    ): Float {
        if (text.isBlank()) return y
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth.coerceAtLeast(40))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.05f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun drawReportCanvas(
        context: Context,
        canvas: Canvas,
        width: Float,
        height: Float,
        summary: WeeklyReportSummary,
        strings: SakinaStrings,
        lang: AppLanguage,
        lightBackground: Boolean
    ) {
        val bgColor = if (lightBackground) Color.WHITE else Color.parseColor("#0A0F1E")
        val cardColor = if (lightBackground) Color.parseColor("#F3F4F9") else Color.parseColor("#131A33")
        val accentColor = if (lightBackground) Color.parseColor("#5B4BDB") else Color.parseColor("#9B8AFB")
        val secondaryColor = if (lightBackground) Color.parseColor("#0D9488") else Color.parseColor("#5EEAD4")
        val mutedColor = if (lightBackground) Color.parseColor("#586085") else Color.parseColor("#A5B4FC")

        val baseTypeface = loadTypeface(context, lang)
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        canvas.drawColor(bgColor)
        val scale = width / 595f

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 21f * scale
            typeface = boldTypeface
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 12f * scale
            typeface = baseTypeface
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 12.5f * scale
            typeface = baseTypeface
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            textSize = 18f * scale
            typeface = boldTypeface
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightBackground) Color.parseColor("#181C32") else Color.parseColor("#EEF2FF")
            textSize = 12f * scale
            typeface = baseTypeface
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardColor
        }

        val pad = 34f * scale
        val contentWidth = (width - pad * 2f).toInt()
        val innerWidth = (width - pad * 2f - 28f * scale).toInt()
        var y = 36f * scale

        val headerTitle = if (summary.isMonthly) strings.reportMonthlyTitle else strings.reportTitle
        y = drawWrappedText(canvas, "${strings.appName} — $headerTitle", pad, y, contentWidth, titlePaint)
        y += 4f * scale
        y = drawWrappedText(canvas, "${summary.dateLabel}  •  ${strings.reportSubtitle}", pad, y, contentWidth, subtitlePaint)
        y += 18f * scale

        val metrics = listOf(
            strings.avgMood to "${summary.avgMood} / 5 (${summary.moodCount})",
            strings.avgAnxiety to "${summary.avgAnxiety} / 10",
            strings.avgSleep to "${summary.avgSleepHours} ${strings.hoursUnit} (${summary.sleepCount})",
            strings.avgQuality to "${summary.avgSleepQuality} / 5",
            strings.topTags to summary.topTags
        )

        metrics.forEach { (label, value) ->
            val labelLayout = StaticLayout.Builder.obtain(label, 0, label.length, labelPaint, innerWidth).build()
            val valLayout = StaticLayout.Builder.obtain(value, 0, value.length, valuePaint, innerWidth).build()
            val boxH = (20f * scale + labelLayout.height + 4f * scale + valLayout.height).coerceAtLeast(58f * scale)
            canvas.drawRoundRect(pad, y, width - pad, y + boxH, 14f * scale, 14f * scale, boxPaint)
            val afterLabel = drawWrappedText(canvas, label, pad + 14f * scale, y + 10f * scale, innerWidth, labelPaint)
            drawWrappedText(canvas, value, pad + 14f * scale, afterLabel + 3f * scale, innerWidth, valuePaint)
            y += boxH + 10f * scale
        }

        if (summary.assessmentLines.isNotEmpty() && y < height - 150f * scale) {
            y += 6f * scale
            y = drawWrappedText(canvas, strings.reportAssessmentsTitle, pad, y, contentWidth, labelPaint)
            y += 4f * scale
            summary.assessmentLines.forEach { line ->
                if (y < height - 60f * scale) {
                    y = drawWrappedText(canvas, "• $line", pad + 6f * scale, y, contentWidth - 6, bodyPaint) + 3f * scale
                }
            }
        }

        if (summary.insightLines.isNotEmpty() && y < height - 90f * scale) {
            y += 6f * scale
            y = drawWrappedText(canvas, strings.insightsTitle, pad, y, contentWidth, labelPaint)
            y += 4f * scale
            summary.insightLines.forEach { line ->
                if (y < height - 45f * scale) {
                    y = drawWrappedText(canvas, "• $line", pad + 6f * scale, y, contentWidth - 6, bodyPaint) + 3f * scale
                }
            }
        }

        val noticePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 11f * scale
            typeface = baseTypeface
        }
        drawWrappedText(canvas, strings.reportNotice, pad, (height - 40f * scale).coerceAtLeast(y + 8f * scale), contentWidth, noticePaint)
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
