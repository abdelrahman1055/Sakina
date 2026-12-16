package com.example.domain

import android.content.Context
import com.example.i18n.AppLanguage
import com.example.util.SimpleJson
import kotlin.math.roundToInt

enum class AssessmentType(val jsonId: String) {
    DEPRESSION("phq9"),
    ANXIETY("gad7"),
    INSOMNIA("isi"),
    ADHD("asrs"),
    PSS10("pss10"),
    WHO5("who5"),
    CBI_PERSONAL("cbi_personal"),
    MINISPIN("minispin")
}

data class AssessmentOption(
    val value: Int,
    val label: String
)

data class AssessmentQuestion(
    val number: Int,
    val text: String,
    val options: List<AssessmentOption>,
    val reverseScored: Boolean = false
)

data class AssessmentSourceRef(
    val url: String,
    val what: String
)

data class AssessmentDefinition(
    val type: AssessmentType,
    val title: String,
    val subtitle: String,
    val construct: String = "",
    val timeFrame: String = "",
    val exampleText: String? = null,
    val maxScore: Int,
    val scoreUnit: String = "",
    val allowSkip: Boolean = false,
    val isProvisionalInstruction: Boolean = false,
    val provisionalInstructionNote: String? = null,
    val isInAppArabicTranslation: Boolean = false,
    val translationNote: String? = null,
    val citation: String = "",
    val licenseNote: String? = null,
    val globalJsonDisclaimer: String? = null,
    val sources: List<AssessmentSourceRef> = emptyList(),
    val questions: List<AssessmentQuestion>
)

data class AssessmentEvaluation(
    val totalScore: Int,
    val rawScore: Int? = null,
    val maxScore: Int,
    val scoreSuffix: String = "",
    val levelKey: String,
    val levelLabel: String,
    val guidance: String,
    val extraNotes: List<String> = emptyList(),
    val unofficialNote: String? = null,
    val showSupportBanner: Boolean,
    val immediateItem9Alert: Boolean = false
)

private data class JsonBand(
    val min: Int,
    val max: Int,
    val labelEn: String,
    val labelAr: String
)

private data class JsonScreenerData(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val constructEn: String,
    val constructAr: String,
    val timeFrameEn: String,
    val timeFrameAr: String,
    val instructionEn: String,
    val instructionAr: String,
    val exampleEn: String?,
    val exampleAr: String?,
    val instructionVerified: Boolean,
    val instructionSource: String?,
    val options: List<Triple<Int, String, String>>, // value, labelEn, labelAr
    val items: List<Triple<Int, String, String>>,   // number, en, ar
    val reverseItems: Set<Int>,
    val scoringType: String,
    val scoreMin: Int,
    val scoreMax: Int,
    val formulaEn: String,
    val formulaAr: String,
    val authorStatementEn: String?,
    val authorStatementAr: String?,
    val thirdPartyBands: List<JsonBand>,
    val thirdPartyNoteEn: String?,
    val thirdPartyNoteAr: String?,
    val publishedBands: List<JsonBand>,
    val bandsNoteEn: String?,
    val bandsNoteAr: String?,
    val cutoffValue: Int?,
    val cutoffMeaningEn: String?,
    val cutoffMeaningAr: String?,
    val missingRuleEn: String?,
    val missingRuleAr: String?,
    val arabicStatus: String,
    val arabicNoteEn: String?,
    val arabicNoteAr: String?,
    val citation: String,
    val licenseNote: String?,
    val sources: List<AssessmentSourceRef>
)

object SelfAssessmentsCatalog {

    @Volatile
    private var globalDisclaimerEn: String? = null

    @Volatile
    private var globalDisclaimerAr: String? = null

    @Volatile
    private var loadedJsonScreeners: Map<String, JsonScreenerData> = emptyMap()

    fun ensureLoaded(context: Context) {
        if (loadedJsonScreeners.isNotEmpty()) return
        runCatching {
            context.assets.open("assessments.json").bufferedReader(Charsets.UTF_8).use { reader ->
                loadAdditionalFromJson(reader.readText())
            }
        }
    }

    fun loadAdditionalFromJson(jsonContent: String) {
        val root = SimpleJson.parseObject(jsonContent)
        val disc = root.optObj("disclaimer")
        globalDisclaimerEn = disc?.optStr("en")?.takeIf { it.isNotBlank() }
        globalDisclaimerAr = disc?.optStr("ar")?.takeIf { it.isNotBlank() }

        val screenersArr = root.optArr("screeners")
        val parsed = LinkedHashMap<String, JsonScreenerData>()
        val screenersCount = screenersArr?.length ?: 0
        for (i in 0 until screenersCount) {
            val s = screenersArr!!.obj(i)
            val id = s.str("id")
            val name = s.obj("name")
            val construct = s.obj("construct")
            val tf = s.obj("time_frame")
            val inst = s.obj("instruction")
            val scoring = s.obj("scoring")

            val opts = mutableListOf<Triple<Int, String, String>>()
            val optArr = s.arr("response_options")
            for (j in 0 until optArr.length) {
                val o = optArr.obj(j)
                opts += Triple(o.int("value"), o.str("label_en"), o.str("label_ar"))
            }

            val reverseSet = mutableSetOf<Int>()
            val revArr = scoring.optArr("reverse_scored_items")
            if (revArr != null) {
                for (j in 0 until revArr.length) reverseSet += revArr.int(j)
            }

            val itemsList = mutableListOf<Triple<Int, String, String>>()
            val itemArr = s.arr("items")
            for (j in 0 until itemArr.length) {
                val it = itemArr.obj(j)
                val num = it.int("number")
                if (it.optBool("reverse_scored", false)) reverseSet += num
                itemsList += Triple(num, it.str("en"), it.str("ar"))
            }

            fun parseBands(arr: SimpleJson.JsonArr?): List<JsonBand> {
                if (arr == null) return emptyList()
                val res = mutableListOf<JsonBand>()
                for (j in 0 until arr.length) {
                    val b = arr.obj(j)
                    res += JsonBand(
                        min = b.int("min"),
                        max = b.int("max"),
                        labelEn = b.str("label_en"),
                        labelAr = b.str("label_ar")
                    )
                }
                return res
            }

            val rangeArr = scoring.optArr("score_range")
            val sMin = rangeArr?.optInt(0, 0) ?: 0
            val sMax = rangeArr?.optInt(1, 100) ?: 100

            val cutoffObj = scoring.optObj("published_cutoff")
            val cutoffVal = cutoffObj?.let {
                when {
                    it.has("value_percentage") -> it.int("value_percentage")
                    it.has("value") -> it.int("value")
                    else -> null
                }
            }

            val arTrans = s.optObj("arabic_translation")
            val srcs = mutableListOf<AssessmentSourceRef>()
            val srcArr = s.optArr("sources")
            if (srcArr != null) {
                for (j in 0 until srcArr.length) {
                    val srcObj = srcArr.obj(j)
                    srcs += AssessmentSourceRef(srcObj.str("url"), srcObj.str("what"))
                }
            }

            parsed[id] = JsonScreenerData(
                id = id,
                nameEn = name.str("en"),
                nameAr = name.str("ar"),
                constructEn = construct.str("en"),
                constructAr = construct.str("ar"),
                timeFrameEn = tf.str("en"),
                timeFrameAr = tf.str("ar"),
                instructionEn = inst.str("en"),
                instructionAr = inst.str("ar"),
                exampleEn = inst.optStr("example_en").takeIf { it.isNotBlank() },
                exampleAr = inst.optStr("example_ar").takeIf { it.isNotBlank() },
                instructionVerified = inst.optBool("verified", true),
                instructionSource = inst.optStr("source").takeIf { it.isNotBlank() },
                options = opts,
                items = itemsList,
                reverseItems = reverseSet,
                scoringType = scoring.str("type"),
                scoreMin = sMin,
                scoreMax = sMax,
                formulaEn = scoring.optStr("formula_en", scoring.optStr("reverse_rule_en", "")),
                formulaAr = scoring.optStr("formula_ar", scoring.optStr("reverse_rule_ar", "")),
                authorStatementEn = scoring.optStr("author_statement_en").takeIf { it.isNotBlank() },
                authorStatementAr = scoring.optStr("author_statement_ar").takeIf { it.isNotBlank() },
                thirdPartyBands = parseBands(scoring.optArr("third_party_bands")),
                thirdPartyNoteEn = scoring.optStr("third_party_bands_note_en").takeIf { it.isNotBlank() },
                thirdPartyNoteAr = scoring.optStr("third_party_bands_note_ar").takeIf { it.isNotBlank() },
                publishedBands = parseBands(scoring.optArr("published_bands")),
                bandsNoteEn = scoring.optStr("bands_note_en").takeIf { it.isNotBlank() },
                bandsNoteAr = scoring.optStr("bands_note_ar").takeIf { it.isNotBlank() },
                cutoffValue = cutoffVal,
                cutoffMeaningEn = cutoffObj?.optStr("meaning_en")?.takeIf { it.isNotBlank() },
                cutoffMeaningAr = cutoffObj?.optStr("meaning_ar")?.takeIf { it.isNotBlank() },
                missingRuleEn = scoring.optStr("missing_data_rule_en").takeIf { it.isNotBlank() },
                missingRuleAr = scoring.optStr("missing_data_rule_ar").takeIf { it.isNotBlank() },
                arabicStatus = arTrans?.optStr("status", "published") ?: "published",
                arabicNoteEn = arTrans?.optStr("note_en")?.takeIf { it.isNotBlank() },
                arabicNoteAr = arTrans?.optStr("note_ar")?.takeIf { it.isNotBlank() },
                citation = s.optStr("citation", ""),
                licenseNote = s.optStr("license_note").takeIf { it.isNotBlank() },
                sources = srcs
            )
        }
        loadedJsonScreeners = parsed
    }

    fun getGlobalJsonDisclaimer(lang: AppLanguage): String? =
        if (lang == AppLanguage.AR) globalDisclaimerAr else globalDisclaimerEn

    fun getAll(lang: AppLanguage, context: Context? = null): List<AssessmentDefinition> {
        context?.let { ensureLoaded(it) }
        return AssessmentType.entries.mapNotNull { type ->
            val def = runCatching { getDefinition(type, lang, context) }.getOrNull()
            if (def != null && def.questions.isNotEmpty()) def else null
        }
    }

    fun getDefinition(
        type: AssessmentType,
        lang: AppLanguage,
        context: Context? = null
    ): AssessmentDefinition {
        context?.let { ensureLoaded(it) }
        val isAr = lang == AppLanguage.AR
        return when (type) {
            AssessmentType.DEPRESSION -> {
                val opts = if (isAr) {
                    listOf("ولا مرة", "كام يوم", "أكتر من نص الأيام", "كل يوم تقريباً")
                } else {
                    listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
                }.mapIndexed { idx, label -> AssessmentOption(idx, label) }
                val qs = if (isAr) {
                    listOf(
                        "قلة الحماس أو المتعة في الحاجات اللي كنت بتحبها؟",
                        "حاسس بضيق أو اكتئاب أو يأس؟",
                        "صعوبة في النوم، نوم متقطع، أو نوم زيادة عن اللزوم؟",
                        "حاسس بتعب أو إن طاقتك خلصانة؟",
                        "قلة شهية أو أكل زيادة عن العادي؟",
                        "زعلان من نفسك أو حاسس إنك مقصّر أو خيبت ظن حد؟",
                        "صعوبة في التركيز وانت بتقرأ أو بتتفرج أو بتشتغل؟",
                        "بطء واضح في الحركة والكلام، أو على العكس توتر ومش عارف تقعد على بعضك؟",
                        "أفكار إنك مش فارقلك أو نفسك تأذي نفسك بأي شكل؟"
                    )
                } else {
                    listOf(
                        "Little interest or pleasure in doing things?",
                        "Feeling down, depressed, or hopeless?",
                        "Trouble falling or staying asleep, or sleeping too much?",
                        "Feeling tired or having little energy?",
                        "Poor appetite or overeating?",
                        "Feeling bad about yourself or feeling like a failure?",
                        "Trouble concentrating on things like reading or watching TV?",
                        "Moving or speaking noticeably slowly, or being fidgety/restless?",
                        "Thoughts that you would be better off dead or hurting yourself?"
                    )
                }
                AssessmentDefinition(
                    type = AssessmentType.DEPRESSION,
                    title = if (isAr) "اختبار الاكتئاب (PHQ-9)" else "Depression Screener (PHQ-9)",
                    subtitle = if (isAr) "على مدار آخر أسبوعين، كام مرة حصل معاك الحاجات دي؟" else "Over the last 2 weeks, how often have you been bothered by:",
                    maxScore = 27,
                    citation = "Kroenke K, Spitzer RL, Williams JB. The PHQ-9. J Gen Intern Med. 2001.",
                    questions = qs.mapIndexed { idx, q -> AssessmentQuestion(idx + 1, q, opts) }
                )
            }

            AssessmentType.ANXIETY -> {
                val opts = if (isAr) {
                    listOf("ولا مرة", "كام يوم", "أكتر من نص الأيام", "كل يوم تقريباً")
                } else {
                    listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
                }.mapIndexed { idx, label -> AssessmentOption(idx, label) }
                val qs = if (isAr) {
                    listOf(
                        "حاسس بتوتر أو عصبية أو إنك على أعصابك؟",
                        "مش قادر توقف القلق أو تسيطر على التفكير؟",
                        "بتقلق زيادة عن اللزوم على حاجات كتير مختلفة؟",
                        "صعوبة إنك ترتاح وتفصل دماغك؟",
                        "قلقان ومتوتر لدرجة إنك مش عارف تقعد ثابت؟",
                        "بتتنرفز أو بتتضايق بسرعة؟",
                        "حاسس بخوف كأن فيه حاجة وحشة هتحصل؟"
                    )
                } else {
                    listOf(
                        "Feeling nervous, anxious, or on edge?",
                        "Not being able to stop or control worrying?",
                        "Worrying too much about different things?",
                        "Trouble relaxing?",
                        "Being so restless that it is hard to sit still?",
                        "Becoming easily annoyed or irritable?",
                        "Feeling afraid, as if something awful might happen?"
                    )
                }
                AssessmentDefinition(
                    type = AssessmentType.ANXIETY,
                    title = if (isAr) "اختبار القلق (GAD-7)" else "Anxiety Screener (GAD-7)",
                    subtitle = if (isAr) "على مدار آخر أسبوعين، كام مرة حسيت بكده؟" else "Over the last 2 weeks, how often have you felt:",
                    maxScore = 21,
                    citation = "Spitzer RL, Kroenke K, Williams JB, Löwe B. A brief measure for assessing generalized anxiety disorder: the GAD-7. Arch Intern Med. 2006.",
                    questions = qs.mapIndexed { idx, q -> AssessmentQuestion(idx + 1, q, opts) }
                )
            }

            AssessmentType.INSOMNIA -> {
                val qs = if (isAr) {
                    val sScale = listOf("مفيش", "خفيفة", "متوسطة", "شديدة", "شديدة جداً").mapIndexed { i, l -> AssessmentOption(i, l) }
                    listOf(
                        AssessmentQuestion(1, "صعوبة إنك تدخل في النوم بالليل؟", sScale),
                        AssessmentQuestion(2, "صعوبة إنك تكمل نومك من غير ما تصحى؟", sScale),
                        AssessmentQuestion(3, "بتصحى بدري أوي ومش عارف ترجع تنام؟", sScale),
                        AssessmentQuestion(4, "قد إيه راضي عن نومك الفترة دي؟", listOf("راضي جداً", "راضي", "نص نص", "مش راضي", "مش راضي خالص").mapIndexed { i, l -> AssessmentOption(i, l) }),
                        AssessmentQuestion(5, "مشكلة النوم مأثرة على يومك وطاقتك قد إيه؟", listOf("مش مأثرة", "بسيطة", "إلى حد ما", "كتير", "كتير جداً").mapIndexed { i, l -> AssessmentOption(i, l) }),
                        AssessmentQuestion(6, "الناس حواليك ملاحظين إن قلة النوم مأثرة عليك؟", listOf("خالص", "قليل", "إلى حد ما", "كتير", "كتير جداً").mapIndexed { i, l -> AssessmentOption(i, l) }),
                        AssessmentQuestion(7, "قد إيه متوتر أو قلقان بسبب موضوع النوم؟", listOf("خالص", "قليل", "إلى حد ما", "كتير", "كتير جداً").mapIndexed { i, l -> AssessmentOption(i, l) })
                    )
                } else {
                    val scale = listOf("None", "Mild", "Moderate", "Severe", "Very severe").mapIndexed { i, l -> AssessmentOption(i, l) }
                    val sat = listOf("Very satisfied", "Satisfied", "Neutral", "Dissatisfied", "Very dissatisfied").mapIndexed { i, l -> AssessmentOption(i, l) }
                    val impact = listOf("Not at all", "A little", "Somewhat", "Much", "Very much").mapIndexed { i, l -> AssessmentOption(i, l) }
                    listOf(
                        AssessmentQuestion(1, "Difficulty falling asleep?", scale),
                        AssessmentQuestion(2, "Difficulty staying asleep?", scale),
                        AssessmentQuestion(3, "Problems waking up too early?", scale),
                        AssessmentQuestion(4, "How dissatisfied are you with your current sleep?", sat),
                        AssessmentQuestion(5, "How much does your sleep problem interfere with your daily functioning?", impact),
                        AssessmentQuestion(6, "How noticeable to others is your sleep problem?", impact),
                        AssessmentQuestion(7, "How worried/distressed are you about your current sleep?", impact)
                    )
                }
                AssessmentDefinition(
                    type = AssessmentType.INSOMNIA,
                    title = if (isAr) "اختبار الأرق والنوم (ISI)" else "Insomnia Screener (ISI)",
                    subtitle = if (isAr) "قيّم جودة نومك في آخر أسبوعين:" else "Rate your sleep over the past 2 weeks:",
                    maxScore = 28,
                    citation = "Bastien CH, Vallières A, Morin CM. Validation of the Insomnia Severity Index. Sleep Med. 2001.",
                    questions = qs
                )
            }

            AssessmentType.ADHD -> {
                val opts = if (isAr) {
                    listOf("أبداً", "نادراً", "أحياناً", "غالباً", "كتير جداً")
                } else {
                    listOf("Never", "Rarely", "Sometimes", "Often", "Very Often")
                }.mapIndexed { idx, label -> AssessmentOption(idx, label) }
                val qs = if (isAr) {
                    listOf(
                        "بتلاقي صعوبة تخلص التفاصيل الأخيرة في أي شغل بعد ما الأجزاء الصعبة تخلص؟",
                        "بتستصعب تنظم حاجاتك لما يكون عندك مهمة محتاجة ترتيب؟",
                        "بتنسى مواعيد أو التزامات مهمة؟",
                        "لما يكون عندك مهمة محتاجة تفكير كتير، بتأجلها أو تهرب منها؟",
                        "بتحرك إيديك أو رجليك كتير لما تضطر تقعد فترة طويلة؟",
                        "بتحس إن جواك طاقة زيادة ومضطر تتحرك طول الوقت كأنك شغال بموتور؟"
                    )
                } else {
                    listOf(
                        "How often do you have trouble wrapping up final details of a project once the challenging parts are done?",
                        "How often do you have difficulty getting things in order when a task requires organization?",
                        "How often do you have problems remembering appointments or obligations?",
                        "When you have a task that requires a lot of thought, how often do you avoid or delay getting started?",
                        "How often do you fidget or squirm with your hands or feet when sitting for a long time?",
                        "How often do you feel overly active and compelled to do things, like you were driven by a motor?"
                    )
                }
                AssessmentDefinition(
                    type = AssessmentType.ADHD,
                    title = if (isAr) "اختبار تشتت الانتباه وفرط الحركة (ADHD)" else "ADHD Screener (ASRS-v1.1)",
                    subtitle = if (isAr) "جاوب حسب اللي بيحصل معاك في آخر 6 شهور:" else "Answer based on how you have felt over the past 6 months:",
                    maxScore = 24,
                    citation = "Kessler RC et al. The World Health Organization Adult ADHD Self-Report Scale (ASRS). Psychol Med. 2005.",
                    questions = qs.mapIndexed { idx, q -> AssessmentQuestion(idx + 1, q, opts) }
                )
            }

            AssessmentType.PSS10,
            AssessmentType.WHO5,
            AssessmentType.CBI_PERSONAL,
            AssessmentType.MINISPIN -> {
                val data = loadedJsonScreeners[type.jsonId]
                    ?: return AssessmentDefinition(
                        type = type,
                        title = type.name,
                        subtitle = "",
                        maxScore = 100,
                        questions = emptyList()
                    )
                val opts = data.options.map { (v, enLabel, arLabel) ->
                    AssessmentOption(value = v, label = if (isAr) arLabel else enLabel)
                }
                AssessmentDefinition(
                    type = type,
                    title = if (isAr) data.nameAr else data.nameEn,
                    subtitle = if (isAr) data.instructionAr else data.instructionEn,
                    construct = if (isAr) data.constructAr else data.constructEn,
                    timeFrame = if (isAr) data.timeFrameAr else data.timeFrameEn,
                    exampleText = if (isAr) data.exampleAr else data.exampleEn,
                    maxScore = data.scoreMax,
                    scoreUnit = if (type == AssessmentType.WHO5) "%" else "",
                    allowSkip = type == AssessmentType.CBI_PERSONAL,
                    isProvisionalInstruction = !data.instructionVerified,
                    provisionalInstructionNote = if (!data.instructionVerified) data.instructionSource else null,
                    isInAppArabicTranslation = isAr && data.arabicStatus == "ours",
                    translationNote = if (isAr) data.arabicNoteAr else data.arabicNoteEn,
                    citation = data.citation,
                    licenseNote = data.licenseNote,
                    globalJsonDisclaimer = getGlobalJsonDisclaimer(lang),
                    sources = data.sources,
                    questions = data.items.map { (num, enText, arText) ->
                        AssessmentQuestion(
                            number = num,
                            text = if (isAr) arText else enText,
                            options = opts,
                            reverseScored = num in data.reverseItems
                        )
                    }
                )
            }
        }
    }

    /**
     * Evaluates either standard 0-based legacy screeners or verbatim JSON screeners.
     * For [AssessmentType.CBI_PERSONAL], `null` values in [answers] indicate skipped questions.
     */
    fun evaluateNullable(
        type: AssessmentType,
        answers: List<Int?>,
        lang: AppLanguage,
        context: Context? = null
    ): AssessmentEvaluation {
        context?.let { ensureLoaded(it) }
        val isAr = lang == AppLanguage.AR

        if (type in setOf(AssessmentType.PSS10, AssessmentType.WHO5, AssessmentType.CBI_PERSONAL, AssessmentType.MINISPIN)) {
            val data = loadedJsonScreeners[type.jsonId]
            if (data != null) {
                return evaluateJsonScreener(type, data, answers, isAr)
            }
        }

        val nonNull = answers.map { it ?: 0 }
        return evaluate(type, nonNull, lang)
    }

    fun evaluate(type: AssessmentType, answers: List<Int>, lang: AppLanguage): AssessmentEvaluation {
        val isAr = lang == AppLanguage.AR

        if (type in setOf(AssessmentType.PSS10, AssessmentType.WHO5, AssessmentType.CBI_PERSONAL, AssessmentType.MINISPIN)) {
            val data = loadedJsonScreeners[type.jsonId]
            if (data != null) {
                return evaluateJsonScreener(type, data, answers.map { it as Int? }, isAr)
            }
        }

        val total = answers.sum()

        return when (type) {
            AssessmentType.DEPRESSION -> {
                val item9Positive = (answers.getOrNull(8) ?: 0) > 0
                val (key, label, guidance) = when {
                    total <= 4 -> Triple(
                        "MINIMAL",
                        if (isAr) "مؤشرات بسيطة / طبيعية" else "Minimal signs",
                        if (isAr) "درجتك في النطاق البسيط. كمل في روتينك الهادئ ومتابعة نومك ومزاجك." else "Your score is in the minimal range. Keep nurturing your daily habits."
                    )
                    total <= 9 -> Triple(
                        "MILD",
                        if (isAr) "مؤشرات خفيفة" else "Mild signs",
                        if (isAr) "فيه شوية إرهاق أو ضيق بسيط. جرب التنشيط السلوكي، الامتنان، وأصوات الاسترخاء." else "Mild signs noticed. Behavioral activation, gratitude, and calm sounds may help."
                    )
                    total <= 14 -> Triple(
                        "MODERATE",
                        if (isAr) "مؤشرات متوسطة" else "Moderate signs",
                        if (isAr) "المؤشرات متوسطة. كويس لو تشارك التقرير مع دكتور أو مختص نفسي يساعدك." else "Moderate signs. Consider sharing your weekly report with a doctor or therapist."
                    )
                    else -> Triple(
                        "HIGH",
                        if (isAr) "مؤشرات ملحوظة / عالية" else "Notable / Elevated signs",
                        if (isAr) "النتيجة عالية ومحتاجة اهتمام. يفضل تتواصل مع دكتور أو مختص أو تتكلم مع حد قريب منك." else "Elevated score. Please reach out to a qualified healthcare professional or someone you trust."
                    )
                }
                AssessmentEvaluation(
                    totalScore = total,
                    maxScore = 27,
                    levelKey = key,
                    levelLabel = label,
                    guidance = guidance,
                    showSupportBanner = item9Positive || total >= 15,
                    immediateItem9Alert = item9Positive
                )
            }

            AssessmentType.ANXIETY -> {
                val (key, label, guidance) = when {
                    total <= 4 -> Triple(
                        "MINIMAL",
                        if (isAr) "قلق بسيط / طبيعي" else "Minimal anxiety signs",
                        if (isAr) "مستوى القلق في النطاق الطبيعي. تمارين التنفس بتحافظ على هدوئك." else "Your score is in the minimal range."
                    )
                    total <= 9 -> Triple(
                        "MILD",
                        if (isAr) "قلق خفيف" else "Mild anxiety signs",
                        if (isAr) "جرب تمرين التنفس 4-6 أو تفريغ القلق 10 دقايق عشان تفضي دماغك." else "Try 4-6 breathing or 10-minute worry time to unwind."
                    )
                    total <= 14 -> Triple(
                        "MODERATE",
                        if (isAr) "قلق متوسط" else "Moderate anxiety signs",
                        if (isAr) "جرب تنفس 4-7-8 وسجل الأفكار (CBT)، ويفضل تسأل مختص لو القلق مأثر على يومك." else "Try 4-7-8 breathing and CBT thought records; consider consulting a professional."
                    )
                    else -> Triple(
                        "HIGH",
                        if (isAr) "قلق عالي" else "High anxiety signs",
                        if (isAr) "مستوى القلق عالي. يفضل تشارك النتيجة مع دكتور أو مختص نفسي يدعمك." else "Elevated anxiety signs. Reaching out to a doctor or therapist is recommended."
                    )
                }
                AssessmentEvaluation(totalScore = total, maxScore = 21, levelKey = key, levelLabel = label, guidance = guidance, showSupportBanner = total >= 15)
            }

            AssessmentType.INSOMNIA -> {
                val (key, label, guidance) = when {
                    total <= 7 -> Triple(
                        "MINIMAL",
                        if (isAr) "مفيش أرق ملحوظ" else "No significant insomnia",
                        if (isAr) "نومك في النطاق الكويس. حافظ على معاد نوم ثابت." else "Sleep looks steady. Keep a consistent bedtime routine."
                    )
                    total <= 14 -> Triple(
                        "MILD",
                        if (isAr) "أرق بسيط" else "Mild sleep difficulty",
                        if (isAr) "جرب وضع النوم بالصوت الخافت وقلل الموبايل والكافيين قبل النوم." else "Try Sleep Mode with fade-out audio and limit screens/caffeine before bed."
                    )
                    total <= 21 -> Triple(
                        "MODERATE",
                        if (isAr) "أرق متوسط" else "Moderate insomnia signs",
                        if (isAr) "الأرق مأثر على راحتك. تابع نومك أسبوعياً ويفضل تستشير دكتور." else "Moderate sleep disruption. Track your sleep weekly and consider medical advice."
                    )
                    else -> Triple(
                        "HIGH",
                        if (isAr) "أرق شديد" else "High insomnia signs",
                        if (isAr) "قلة النوم مأثرة جداً. ننصحك توري تقرير النوم لدكتور مختص." else "Significant sleep difficulty. Sharing your sleep report with a doctor is recommended."
                    )
                }
                AssessmentEvaluation(totalScore = total, maxScore = 28, levelKey = key, levelLabel = label, guidance = guidance, showSupportBanner = false)
            }

            AssessmentType.ADHD -> {
                var flagged = 0
                answers.forEachIndexed { idx, v ->
                    val threshold = if (idx < 3) 2 else 3
                    if (v >= threshold) flagged++
                }
                val (key, label, guidance) = if (flagged >= 4) {
                    Triple(
                        "HIGH",
                        if (isAr) "مؤشرات ملحوظة لتشتت الانتباه ($flagged/6)" else "Notable ADHD indicators ($flagged/6)",
                        if (isAr) "إجاباتك فيها مؤشرات تستحق تقييم متخصص عند دكتور نفسية أو أعصاب. الاختبار ده استرشادي ومش تشخيص." else "Responses meet screening threshold for specialist evaluation. This screener is not a diagnosis."
                    )
                } else if (flagged >= 2) {
                    Triple(
                        "MODERATE",
                        if (isAr) "مؤشرات متوسطة لتشتت الانتباه ($flagged/6)" else "Moderate indicators ($flagged/6)",
                        if (isAr) "ممكن تقسم المهام لخطوات صغيرة في التنشيط السلوكي، ولو مأثرة عليك استشر مختص." else "Try breaking tasks into tiny steps; consult a specialist if it affects daily life."
                    )
                } else {
                    Triple(
                        "MINIMAL",
                        if (isAr) "مؤشرات بسيطة ($flagged/6)" else "Low indicators ($flagged/6)",
                        if (isAr) "المؤشرات في النطاق البسيط." else "Indicators are in the low range."
                    )
                }
                AssessmentEvaluation(totalScore = total, maxScore = 24, levelKey = key, levelLabel = label, guidance = guidance, showSupportBanner = false)
            }

            AssessmentType.PSS10,
            AssessmentType.WHO5,
            AssessmentType.CBI_PERSONAL,
            AssessmentType.MINISPIN -> AssessmentEvaluation(
                totalScore = total,
                maxScore = 100,
                levelKey = "UNKNOWN",
                levelLabel = "—",
                guidance = "",
                showSupportBanner = false
            )
        }
    }

    private fun evaluateJsonScreener(
        type: AssessmentType,
        data: JsonScreenerData,
        answers: List<Int?>,
        isAr: Boolean
    ): AssessmentEvaluation {
        return when (type) {
            AssessmentType.PSS10 -> {
                var sum = 0
                data.items.forEachIndexed { idx, (itemNum, _, _) ->
                    val v = (answers.getOrNull(idx) ?: 0).coerceIn(0, 4)
                    sum += if (itemNum in data.reverseItems) (4 - v) else v
                }
                val band = data.thirdPartyBands.firstOrNull { sum in it.min..it.max }
                val bandLabel = band?.let { if (isAr) it.labelAr else it.labelEn } ?: ""
                val levelKey = when {
                    sum <= 13 -> "LOW_UNOFFICIAL"
                    sum <= 26 -> "MODERATE_UNOFFICIAL"
                    else -> "HIGH_UNOFFICIAL"
                }
                val notes = buildList {
                    val auth = if (isAr) data.authorStatementAr else data.authorStatementEn
                    if (!auth.isNullOrBlank()) add(auth)
                    val formula = if (isAr) data.formulaAr else data.formulaEn
                    if (formula.isNotBlank()) add(formula)
                }
                AssessmentEvaluation(
                    totalScore = sum,
                    maxScore = data.scoreMax,
                    levelKey = levelKey,
                    levelLabel = bandLabel,
                    guidance = (if (isAr) data.authorStatementAr else data.authorStatementEn).orEmpty(),
                    extraNotes = notes,
                    unofficialNote = if (isAr) data.thirdPartyNoteAr else data.thirdPartyNoteEn,
                    showSupportBanner = false
                )
            }

            AssessmentType.WHO5 -> {
                val vals = data.items.mapIndexed { idx, _ -> (answers.getOrNull(idx) ?: 0).coerceIn(0, 5) }
                val raw = vals.sum()
                val pct = raw * 4
                val hasZeroOrOne = vals.any { it == 0 || it == 1 }
                val band = data.publishedBands.firstOrNull { pct in it.min..it.max }
                val levelLabel = band?.let { if (isAr) it.labelAr else it.labelEn } ?: ""
                val cutoffVal = data.cutoffValue ?: 50
                val belowCutoff = pct < cutoffVal || raw < 13
                val notes = buildList {
                    val f = if (isAr) data.formulaAr else data.formulaEn
                    if (f.isNotBlank()) add(f)
                    val bn = if (isAr) data.bandsNoteAr else data.bandsNoteEn
                    if (!bn.isNullOrBlank()) add(bn)
                    val arNote = if (isAr) data.arabicNoteAr else null
                    if (!arNote.isNullOrBlank()) add(arNote)
                }
                AssessmentEvaluation(
                    totalScore = pct,
                    rawScore = raw,
                    maxScore = data.scoreMax,
                    scoreSuffix = "%",
                    levelKey = if (belowCutoff) "BELOW_CUTOFF" else "AT_OR_ABOVE_CUTOFF",
                    levelLabel = levelLabel,
                    guidance = (if (isAr) data.cutoffMeaningAr else data.cutoffMeaningEn).orEmpty(),
                    extraNotes = notes,
                    showSupportBanner = belowCutoff || hasZeroOrOne
                )
            }

            AssessmentType.CBI_PERSONAL -> {
                val answered = data.items.indices.mapNotNull { idx -> answers.getOrNull(idx) }
                if (answered.size < 3) {
                    val missingMsg = (if (isAr) data.missingRuleAr else data.missingRuleEn).orEmpty()
                    return AssessmentEvaluation(
                        totalScore = 0,
                        maxScore = data.scoreMax,
                        levelKey = "NON_RESPONDER",
                        levelLabel = missingMsg,
                        guidance = missingMsg,
                        extraNotes = listOfNotNull(if (isAr) data.bandsNoteAr else data.bandsNoteEn),
                        showSupportBanner = false
                    )
                }
                val mean = answered.average().roundToInt().coerceIn(0, 100)
                val band = data.publishedBands.firstOrNull { mean in it.min..it.max }
                val levelLabel = band?.let { if (isAr) it.labelAr else it.labelEn } ?: ""
                val cutoffVal = data.cutoffValue ?: 50
                val isHigh = mean >= cutoffVal
                val notes = buildList {
                    val f = if (isAr) data.formulaAr else data.formulaEn
                    if (f.isNotBlank()) add(f)
                    val bn = if (isAr) data.bandsNoteAr else data.bandsNoteEn
                    if (!bn.isNullOrBlank()) add(bn)
                    val mr = if (isAr) data.missingRuleAr else data.missingRuleEn
                    if (!mr.isNullOrBlank()) add(mr)
                }
                AssessmentEvaluation(
                    totalScore = mean,
                    maxScore = data.scoreMax,
                    levelKey = if (isHigh) "HIGH_BURNOUT" else "BELOW_50",
                    levelLabel = levelLabel,
                    guidance = (if (isAr) data.cutoffMeaningAr else data.cutoffMeaningEn).orEmpty(),
                    extraNotes = notes,
                    showSupportBanner = isHigh
                )
            }

            AssessmentType.MINISPIN -> {
                val sum = data.items.indices.sumOf { idx -> (answers.getOrNull(idx) ?: 0).coerceIn(0, 4) }
                val band = data.publishedBands.firstOrNull { sum in it.min..it.max }
                val levelLabel = band?.let { if (isAr) it.labelAr else it.labelEn } ?: ""
                val cutoffVal = data.cutoffValue ?: 6
                val isPositive = sum >= cutoffVal
                val notes = buildList {
                    val f = if (isAr) data.formulaAr else data.formulaEn
                    if (f.isNotBlank()) add(f)
                    val bn = if (isAr) data.bandsNoteAr else data.bandsNoteEn
                    if (!bn.isNullOrBlank()) add(bn)
                }
                AssessmentEvaluation(
                    totalScore = sum,
                    maxScore = data.scoreMax,
                    levelKey = if (isPositive) "POSITIVE_SCREEN" else "NEGATIVE_SCREEN",
                    levelLabel = levelLabel,
                    guidance = (if (isAr) data.cutoffMeaningAr else data.cutoffMeaningEn).orEmpty(),
                    extraNotes = notes,
                    showSupportBanner = isPositive
                )
            }

            else -> evaluate(type, answers.map { it ?: 0 }, if (isAr) AppLanguage.AR else AppLanguage.EN)
        }
    }
}
