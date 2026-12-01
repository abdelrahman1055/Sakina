package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.MoodEntry
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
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
    val topTags: String
)

object ReportExporter {

    fun computeWeeklySummary(
        moods: List<MoodEntry>,
        sleepEntries: List<SleepEntry>
    ): WeeklyReportSummary {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 86_400_000L
        val recentMoods = moods.filter { it.timestamp >= sevenDaysAgo }
        val recentSleep = sleepEntries.filter { it.timestamp >= sevenDaysAgo }

        val avgMood = if (recentMoods.isEmpty()) "—"
        else "%.1f".format(recentMoods.map { it.moodScore }.average())

        val avgAnxiety = if (recentMoods.isEmpty()) "—"
        else "%.1f".format(recentMoods.map { it.anxietyLevel }.average())

        val avgSleep = if (recentSleep.isEmpty()) "—"
        else "%.1f".format(recentSleep.map { it.durationHours.toDouble() }.average())

        val avgQuality = if (recentSleep.isEmpty()) "—"
        else "%.1f".format(recentSleep.map { it.quality }.average())

        val tagCounts = recentMoods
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

        return WeeklyReportSummary(
            dateLabel = SakinaRepository.todayIso(),
            moodCount = recentMoods.size,
            sleepCount = recentSleep.size,
            avgMood = avgMood,
            avgAnxiety = avgAnxiety,
            avgSleepHours = avgSleep,
            avgSleepQuality = avgQuality,
            topTags = tagCounts
        )
    }

    fun generateAndSharePdf(context: Context, summary: WeeklyReportSummary, strings: SakinaStrings): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(dir, "sakina-weekly-report-${summary.dateLabel}.pdf")

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            drawReportCanvas(canvas, 595f, 842f, summary, strings, lightBackground = true)

            doc.finishPage(page)
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()

            shareFile(context, file, "application/pdf", strings.reportTitle)
            true
        }.getOrDefault(false)
    }

    fun generateAndSharePng(context: Context, summary: WeeklyReportSummary, strings: SakinaStrings): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(dir, "sakina-weekly-report-${summary.dateLabel}.png")

            val bmp = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawReportCanvas(canvas, 1080f, 1350f, summary, strings, lightBackground = false)

            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bmp.recycle()

            shareFile(context, file, "image/png", strings.reportTitle)
            true
        }.getOrDefault(false)
    }

    private fun drawReportCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        summary: WeeklyReportSummary,
        strings: SakinaStrings,
        lightBackground: Boolean
    ) {
        val bgColor = if (lightBackground) Color.WHITE else Color.parseColor("#0A0F1E")
        val cardColor = if (lightBackground) Color.parseColor("#F3F4F9") else Color.parseColor("#131A33")
        val primaryText = if (lightBackground) Color.parseColor("#181C32") else Color.parseColor("#EEF2FF")
        val accentColor = if (lightBackground) Color.parseColor("#5B4BDB") else Color.parseColor("#9B8AFB")
        val secondaryColor = if (lightBackground) Color.parseColor("#0D9488") else Color.parseColor("#5EEAD4")
        val mutedColor = if (lightBackground) Color.parseColor("#586085") else Color.parseColor("#A5B4FC")

        canvas.drawColor(bgColor)
        val scale = width / 595f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 24f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 13f * scale
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 14f * scale
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryText
            textSize = 22f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardColor
        }

        val pad = 36f * scale
        var y = 64f * scale

        canvas.drawText("${strings.appName} — ${strings.reportTitle}", pad, y, titlePaint)
        y += 26f * scale
        canvas.drawText("${summary.dateLabel}  |  ${strings.reportSubtitle}", pad, y, subtitlePaint)
        y += 32f * scale

        val metrics = listOf(
            strings.avgMood to "${summary.avgMood} / 5 (${summary.moodCount})",
            strings.avgAnxiety to "${summary.avgAnxiety} / 10",
            strings.avgSleep to "${summary.avgSleepHours} ${strings.hoursUnit} (${summary.sleepCount})",
            strings.avgQuality to "${summary.avgSleepQuality} / 5",
            strings.topTags to summary.topTags
        )

        val boxH = 68f * scale
        metrics.forEach { (label, value) ->
            canvas.drawRoundRect(pad, y, width - pad, y + boxH, 14f * scale, 14f * scale, boxPaint)
            canvas.drawText(label, pad + 18f * scale, y + 25f * scale, labelPaint)
            val valPaintCopy = Paint(valuePaint).apply { color = secondaryColor }
            canvas.drawText(value, pad + 18f * scale, y + 52f * scale, valPaintCopy)
            y += boxH + 14f * scale
        }

        y += 18f * scale
        val noticePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 11.5f * scale
        }
        canvas.drawText(strings.reportNotice, pad, minOf(y, height - 30f * scale), noticePaint)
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
