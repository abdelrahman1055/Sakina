package com.example.domain

import com.example.i18n.AppLanguage

enum class AssessmentType {
    DEPRESSION,
    ANXIETY,
    INSOMNIA,
    ADHD
}

data class AssessmentQuestion(
    val text: String,
    val options: List<String>
)

data class AssessmentDefinition(
    val type: AssessmentType,
    val title: String,
    val subtitle: String,
    val maxScore: Int,
    val questions: List<AssessmentQuestion>
)

data class AssessmentEvaluation(
    val totalScore: Int,
    val maxScore: Int,
    val levelKey: String,
    val levelLabel: String,
    val guidance: String,
    val showSupportBanner: Boolean
)

object SelfAssessmentsCatalog {

    fun getAll(lang: AppLanguage): List<AssessmentDefinition> =
        AssessmentType.entries.map { getDefinition(it, lang) }

    fun getDefinition(type: AssessmentType, lang: AppLanguage): AssessmentDefinition {
        val isAr = lang == AppLanguage.AR || lang == AppLanguage.UR
        return when (type) {
            AssessmentType.DEPRESSION -> {
                val opts = if (isAr) {
                    listOf("ولا مرة", "كام يوم", "أكتر من نص الأيام", "كل يوم تقريباً")
                } else {
                    listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
                }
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
                    questions = qs.map { AssessmentQuestion(it, opts) }
                )
            }

            AssessmentType.ANXIETY -> {
                val opts = if (isAr) {
                    listOf("ولا مرة", "كام يوم", "أكتر من نص الأيام", "كل يوم تقريباً")
                } else {
                    listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
                }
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
                    questions = qs.map { AssessmentQuestion(it, opts) }
                )
            }

            AssessmentType.INSOMNIA -> {
                val qs = if (isAr) {
                    listOf(
                        AssessmentQuestion("صعوبة إنك تدخل في النوم بالليل؟", listOf("مفيش", "خفيفة", "متوسطة", "شديدة", "شديدة جداً")),
                        AssessmentQuestion("صعوبة إنك تكمل نومك من غير ما تصحى؟", listOf("مفيش", "خفيفة", "متوسطة", "شديدة", "شديدة جداً")),
                        AssessmentQuestion("بتصحى بدري أوي ومش عارف ترجع تنام؟", listOf("مفيش", "خفيفة", "متوسطة", "شديدة", "شديدة جداً")),
                        AssessmentQuestion("قد إيه راضي عن نومك الفترة دي؟", listOf("راضي جداً", "راضي", "نص نص", "مش راضي", "مش راضي خالص")),
                        AssessmentQuestion("مشكلة النوم مأثرة على يومك وطاقتك قد إيه؟", listOf("مش مأثرة", "بسيطة", "إلى حد ما", "كتير", "كتير جداً")),
                        AssessmentQuestion("الناس حواليك ملاحظين إن قلة النوم مأثرة عليك؟", listOf("خالص", "قليل", "إلى حد ما", "كتير", "كتير جداً")),
                        AssessmentQuestion("قد إيه متوتر أو قلقان بسبب موضوع النوم؟", listOf("خالص", "قليل", "إلى حد ما", "كتير", "كتير جداً"))
                    )
                } else {
                    val scale = listOf("None", "Mild", "Moderate", "Severe", "Very severe")
                    listOf(
                        AssessmentQuestion("Difficulty falling asleep?", scale),
                        AssessmentQuestion("Difficulty staying asleep?", scale),
                        AssessmentQuestion("Problems waking up too early?", scale),
                        AssessmentQuestion("How dissatisfied are you with your current sleep?", listOf("Very satisfied", "Satisfied", "Neutral", "Dissatisfied", "Very dissatisfied")),
                        AssessmentQuestion("How much does your sleep problem interfere with your daily functioning?", listOf("Not at all", "A little", "Somewhat", "Much", "Very much")),
                        AssessmentQuestion("How noticeable to others is your sleep problem?", listOf("Not at all", "A little", "Somewhat", "Much", "Very much")),
                        AssessmentQuestion("How worried/distressed are you about your current sleep?", listOf("Not at all", "A little", "Somewhat", "Much", "Very much"))
                    )
                }
                AssessmentDefinition(
                    type = AssessmentType.INSOMNIA,
                    title = if (isAr) "اختبار الأرق والنوم (ISI)" else "Insomnia Screener (ISI)",
                    subtitle = if (isAr) "قيّم جودة نومك في آخر أسبوعين:" else "Rate your sleep over the past 2 weeks:",
                    maxScore = 28,
                    questions = qs
                )
            }

            AssessmentType.ADHD -> {
                val opts = if (isAr) {
                    listOf("أبداً", "نادراً", "أحياناً", "غالباً", "كتير جداً")
                } else {
                    listOf("Never", "Rarely", "Sometimes", "Often", "Very Often")
                }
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
                    questions = qs.map { AssessmentQuestion(it, opts) }
                )
            }
        }
    }

    fun evaluate(type: AssessmentType, answers: List<Int>, lang: AppLanguage): AssessmentEvaluation {
        val isAr = lang == AppLanguage.AR || lang == AppLanguage.UR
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
                    showSupportBanner = item9Positive || total >= 15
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
                AssessmentEvaluation(total, 21, key, label, guidance, showSupportBanner = total >= 15)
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
                AssessmentEvaluation(total, 28, key, label, guidance, showSupportBanner = false)
            }

            AssessmentType.ADHD -> {
                // WHO ASRS-v1.1 Part A threshold scoring: Q1..Q3 >= 2, Q4..Q6 >= 3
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
                AssessmentEvaluation(total, 24, key, label, guidance, showSupportBanner = false)
            }
        }
    }
}
