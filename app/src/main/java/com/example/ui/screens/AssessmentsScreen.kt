package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AssessmentResult
import com.example.domain.AssessmentDefinition
import com.example.domain.AssessmentResponse
import com.example.domain.AssessmentEvaluation
import com.example.domain.AssessmentResponses
import com.example.domain.AssessmentType
import com.example.domain.SelfAssessmentsCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.SakinaStrings
import com.example.ui.components.AssessmentTrendChart
import org.json.JSONArray
import com.example.ui.theme.SakinaRadius

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssessmentsScreen(
    strings: SakinaStrings,
    lang: AppLanguage,
    history: List<AssessmentResult>,
    onSaveAssessment: (
        type: String,
        score: Int,
        maxScore: Int,
        levelKey: String,
        answersJson: String,
        isProvisional: Boolean
    ) -> Unit,
    noticeAcknowledged: Boolean = true,
    onAcknowledgeNotice: () -> Unit = {},
    onOpenEmergency: () -> Unit,
    onBack: () -> Unit,
    onOpenRead: (sectionId: String, readId: String) -> Unit = { _, _ -> },
    onOpenExercise: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var activeType by remember { mutableStateOf<AssessmentType?>(null) }
    var questionIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateListOf<Int?>() }
    var evaluation by remember { mutableStateOf<AssessmentEvaluation?>(null) }
    var selectedFilterType by remember { mutableStateOf<String?>(null) }
    var showNotice by remember { mutableStateOf(!noticeAcknowledged) }

    BackHandler {
        when {
            evaluation != null -> {
                evaluation = null
                activeType = null
            }
            activeType != null -> {
                activeType = null
            }
            else -> onBack()
        }
    }

    val allTests = remember(lang, context) { SelfAssessmentsCatalog.getAll(lang, context) }
    val globalJsonDisclaimer = remember(lang, context) {
        SelfAssessmentsCatalog.ensureLoaded(context)
        SelfAssessmentsCatalog.getGlobalJsonDisclaimer(lang)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.HealthAndSafety,
                contentDescription = strings.disclaimerBadge,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = strings.assessmentsSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = { showNotice = true },
                modifier = Modifier.testTag("assessment_notice_reopen")
            ) {
                Text(strings.assessmentNoticeReopen)
            }
        }

        if (showNotice) {
            AlertDialog(
                onDismissRequest = { },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                },
                title = { Text(strings.assessmentDisclaimerTitle) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.assessmentDisclaimer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.testTag("assessment_disclaimer_text")
                        )
                        if (!globalJsonDisclaimer.isNullOrBlank()) {
                            Text(
                                text = globalJsonDisclaimer,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showNotice = false
                            onAcknowledgeNotice()
                        },
                        modifier = Modifier.testTag("assessment_notice_ack")
                    ) {
                        Text(strings.assessmentNoticeAck)
                    }
                }
            )
        }

        val currentType = activeType
        val currentEval = evaluation

        when {
            currentType != null && currentEval != null -> {
                val def = SelfAssessmentsCatalog.getDefinition(currentType, lang, context)
                AssessmentResultCard(
                    strings = strings,
                    definition = def,
                    eval = currentEval,
                    lang = lang,
                    onOpenEmergency = onOpenEmergency,
                    onOpenRead = onOpenRead,
                    onOpenExercise = onOpenExercise,
                    onRetake = {
                        evaluation = null
                        questionIndex = 0
                        answers.clear()
                    },
                    onDone = {
                        evaluation = null
                        activeType = null
                    }
                )
            }

            currentType != null -> {
                val def = SelfAssessmentsCatalog.getDefinition(currentType, lang, context)
                val q = def.questions[questionIndex]
                val progress = (questionIndex + 1).toFloat() / def.questions.size.toFloat()

                fun submitAnswer(value: Int?) {
                    if (answers.size > questionIndex) {
                        answers[questionIndex] = value
                    } else {
                        answers.add(value)
                    }
                    if (questionIndex < def.questions.lastIndex) {
                        questionIndex++
                    } else {
                        val res = SelfAssessmentsCatalog.evaluateNullable(currentType, answers.toList(), lang, context)
                        evaluation = res
                        val ansJson = JSONArray(answers.toList()).toString()
                        onSaveAssessment(
                            currentType.name,
                            res.totalScore,
                            res.maxScore,
                            res.levelKey,
                            ansJson,
                            def.isProvisionalInstruction || def.isInAppArabicTranslation
                        )
                    }
                }

                Card(
                    shape = SakinaRadius.card,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(def.title, style = MaterialTheme.typography.titleLarge)
                        if (def.timeFrame.isNotBlank()) {
                            Text(
                                text = def.timeFrame,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (def.isProvisionalInstruction) {
                            Surface(
                                shape = SakinaRadius.innerCard,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = strings.assessmentProvisionalBadge,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (def.isInAppArabicTranslation) {
                            Text(
                                text = strings.assessmentTranslationOursBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                        )
                        Text(
                            text = "${questionIndex + 1} / ${def.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(def.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!def.exampleText.isNullOrBlank() && questionIndex == 0) {
                            Text(def.exampleText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(q.text, style = MaterialTheme.typography.titleMedium)

                        q.options.forEachIndexed { optIdx, opt ->
                            FilledTonalButton(
                                onClick = { submitAnswer(opt.value) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("assessment_option_$optIdx")
                            ) {
                                Text(opt.label)
                            }
                        }

                        if (def.allowSkip) {
                            OutlinedButton(
                                onClick = { submitAnswer(null) },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("assessment_skip_btn")
                            ) {
                                Text(strings.assessmentSkip)
                            }
                        }

                        if (questionIndex > 0) {
                            OutlinedButton(
                                onClick = { questionIndex-- },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(strings.backLabel)
                            }
                        }
                    }
                }
            }

            else -> {
                Text(strings.assessmentsTitle, style = MaterialTheme.typography.titleLarge)
                Text(strings.assessmentsSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                allTests.forEach { def ->
                    Card(
                        shape = SakinaRadius.innerCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeType = def.type
                                questionIndex = 0
                                answers.clear()
                                evaluation = null
                            }
                            .testTag("assessment_card_${def.type.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Assignment,
                                    contentDescription = def.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(def.title, style = MaterialTheme.typography.titleMedium)
                                    val sub = buildString {
                                        append("${def.questions.size} Q")
                                        if (def.construct.isNotBlank()) append(" • ${def.construct}")
                                    }
                                    Text(
                                        sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = {
                                    activeType = def.type
                                    questionIndex = 0
                                    answers.clear()
                                    evaluation = null
                                },
                                modifier = Modifier.height(48.dp).testTag("assessment_start_${def.type.name}")
                            ) {
                                Text(strings.assessmentStart)
                            }
                        }
                    }
                }

                if (history.isNotEmpty()) {
                    val filteredHistory = if (selectedFilterType == null) history
                    else history.filter { it.type == selectedFilterType }

                    Card(
                        shape = SakinaRadius.card,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(strings.assessmentTrendsTitle, style = MaterialTheme.typography.titleMedium)
                            val availableTypes = remember(history) { history.map { it.type }.distinct() }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedFilterType == null,
                                    onClick = { selectedFilterType = null },
                                    label = { Text(strings.assessmentFilterAll) },
                                    modifier = Modifier.testTag("assessment_filter_ALL")
                                )
                                availableTypes.forEach { tName ->
                                    val label = runCatching {
                                        SelfAssessmentsCatalog.getDefinition(AssessmentType.valueOf(tName), lang, context).title
                                    }.getOrDefault(tName)
                                    FilterChip(
                                        selected = selectedFilterType == tName,
                                        onClick = { selectedFilterType = tName },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("assessment_filter_$tName")
                                    )
                                }
                            }

                            AssessmentTrendChart(
                                results = filteredHistory,
                                emptyText = strings.emptyChartMood,
                                tapHint = strings.tapPointHint
                            )

                            Text(strings.assessmentHistoryTitle, style = MaterialTheme.typography.titleMedium)
                            filteredHistory.take(12).forEach { item ->
                                val title = runCatching {
                                    SelfAssessmentsCatalog.getDefinition(AssessmentType.valueOf(item.type), lang, context).title
                                }.getOrDefault(item.type)
                                Surface(
                                    shape = SakinaRadius.innerCard,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.bodyLarge)
                                            Text(item.dateIso, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(
                                            text = "${item.score} / ${item.maxScore}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssessmentResultCard(
    strings: SakinaStrings,
    definition: AssessmentDefinition,
    eval: AssessmentEvaluation,
    lang: AppLanguage,
    onOpenEmergency: () -> Unit,
    onOpenRead: (sectionId: String, readId: String) -> Unit,
    onOpenExercise: (String) -> Unit,
    onRetake: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val isAr = lang == AppLanguage.AR
    val response = remember(eval.levelKey, definition.type, lang, eval.immediateItem9Alert) {
        AssessmentResponses.forResult(
            definition.type.name,
            eval.levelKey,
            lang,
            urgent = eval.immediateItem9Alert
        )
    }
    // The screen shows the language it is in, never the one that happened to build the response.
    val responseLines = if (isAr) response.linesAr else response.linesEn
    var showCitation by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AssessmentResponses.blockOrder(eval.immediateItem9Alert).forEach { block ->
            when (block) {
                AssessmentResponses.ResultBlock.URGENT_SUPPORT ->
                    UrgentSupportCard(strings = strings, onOpenEmergency = onOpenEmergency)

                AssessmentResponses.ResultBlock.SCORE ->
                    ResultScoreCard(definition = definition, eval = eval)

                AssessmentResponses.ResultBlock.RESPONSE ->
                    ResultResponseCard(
                        strings = strings,
                        response = response,
                        lines = responseLines,
                        isAr = isAr,
                        onOpenRead = onOpenRead,
                        onOpenExercise = onOpenExercise
                    )

                AssessmentResponses.ResultBlock.HELPLINES -> {
                    if (eval.showSupportBanner || response.seeProfessional) {
                        ResultHelplinesButton(strings = strings, onOpenEmergency = onOpenEmergency)
                    }
                }
            }
        }

        if (definition.citation.isNotBlank()) {
            TextButton(
                onClick = { showCitation = !showCitation },
                modifier = Modifier.testTag("assessment_citation_toggle")
            ) {
                Text(strings.assessmentCitationLabel, style = MaterialTheme.typography.labelSmall)
            }
            if (showCitation) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(definition.citation, style = MaterialTheme.typography.labelSmall)
                    definition.licenseNote?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    definition.sources.forEach { src ->
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url)))
                                }
                            }
                        ) {
                            Text("${src.what} →", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Text(
            strings.assessmentNotDiagnosis,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetake,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(strings.assessmentRetake)
            }
            Button(
                onClick = onDone,
                modifier = Modifier.weight(1f).height(48.dp).testTag("assessment_done_btn")
            ) {
                Text(strings.close)
            }
        }
    }
}

/** Safety first: the urgent block when the ninth PHQ-9 item is non-zero, with its action inside it. */
@Composable
private fun UrgentSupportCard(strings: SakinaStrings, onOpenEmergency: () -> Unit) {
    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth().testTag("phq9_item9_support_banner")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.phq9ImmediateSupport,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Button(
                onClick = onOpenEmergency,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("phq9_item9_action")
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(strings.viewHelplines)
            }
        }
    }
}

@Composable
private fun ResultScoreCard(definition: AssessmentDefinition, eval: AssessmentEvaluation) {
    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().testTag("assessment_result_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                definition.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${eval.totalScore} / ${eval.maxScore}",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(eval.levelLabel, style = MaterialTheme.typography.titleMedium)
            Text(
                eval.guidance,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!eval.unofficialNote.isNullOrBlank()) {
                Text(
                    eval.unofficialNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            eval.extraNotes.forEach { note ->
                Text(
                    note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ResultResponseCard(
    strings: SakinaStrings,
    response: AssessmentResponse,
    lines: List<String>,
    isAr: Boolean,
    onOpenRead: (sectionId: String, readId: String) -> Unit,
    onOpenExercise: (String) -> Unit
) {
    Card(
        shape = SakinaRadius.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().testTag("assessment_response_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (isAr) response.headlineAr else response.headlineEn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            lines.forEach { line ->
                Text(
                    "• $line",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (response.reads.isNotEmpty()) {
                Text(
                    strings.responseReadsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                response.reads.forEach { link ->
                    TextButton(
                        onClick = { onOpenRead(link.sectionId, link.readId) },
                        modifier = Modifier.testTag("response_read_${link.readId}")
                    ) {
                        Text(if (isAr) link.titleAr else link.titleEn)
                    }
                }
            }

            if (response.exercises.isNotEmpty()) {
                Text(
                    strings.responseExercisesLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                response.exercises.forEach { link ->
                    OutlinedButton(
                        onClick = { onOpenExercise(link.key) },
                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("response_exercise_${link.key}")
                    ) {
                        Text(if (isAr) link.titleAr else link.titleEn)
                    }
                }
            }

            if (response.seeProfessional) {
                Text(
                    if (isAr) {
                        "النتيجة دي مستوى يستحق إنك تعرضها على دكتور أو مختص، وده مش تهويل. التطبيق مش بيعالج، بس بيديك أول خطوة."
                    } else {
                        "This level deserves showing to a doctor or a professional. That is not alarm; the app does not treat anything, it offers the first step."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun ResultHelplinesButton(strings: SakinaStrings, onOpenEmergency: () -> Unit) {
    Button(
        onClick = onOpenEmergency,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("assessment_helplines_btn")
    ) {
        Icon(Icons.Rounded.Call, contentDescription = null)
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.viewHelplines)
    }
}
