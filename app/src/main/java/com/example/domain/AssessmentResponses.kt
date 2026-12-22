package com.example.domain

import com.example.i18n.AppLanguage

/**
 * What the app offers after a score comes back. The size of the response follows the band of the
 * result: a mild score gets a couple of things to try, a high score gets more plus a plain line
 * about seeing a doctor. Nothing here diagnoses, and nothing promises an outcome.
 */
data class AssessmentResponse(
    val headlineAr: String,
    val headlineEn: String,
    val linesAr: List<String>,
    val linesEn: List<String>,
    val reads: List<GuideReadLink>,
    val exercises: List<ExerciseLink>,
    val seeProfessional: Boolean,
    val urgent: Boolean = false
)

data class GuideReadLink(val sectionId: String, val readId: String, val titleAr: String, val titleEn: String)

data class ExerciseLink(val key: String, val titleAr: String, val titleEn: String)

object AssessmentResponses {

    /** LOW, MID, HIGH. Unknown keys fall into MID so nothing ever comes back empty. */
    fun band(levelKey: String): String = when (levelKey.uppercase()) {
        "MINIMAL", "MILD", "BELOW_CUTOFF", "NEGATIVE_SCREEN", "BELOW_50", "LOW" -> "LOW"
        "HIGH", "HIGH_UNOFFICIAL", "HIGH_BURNOUT", "POSITIVE_SCREEN", "SEVERE" -> "HIGH"
        else -> "MID"
    }

    /**
     * The order the result screen renders in. When the ninth PHQ-9 item is non-zero the urgent
     * support block comes first, ahead of the score and ahead of anything routine, whatever the
     * total says.
     */
    enum class ResultBlock { URGENT_SUPPORT, SCORE, RESPONSE, HELPLINES }

    fun blockOrder(urgent: Boolean): List<ResultBlock> =
        if (urgent) listOf(ResultBlock.URGENT_SUPPORT, ResultBlock.SCORE, ResultBlock.RESPONSE, ResultBlock.HELPLINES)
        else listOf(ResultBlock.SCORE, ResultBlock.RESPONSE, ResultBlock.HELPLINES)

    /**
     * Both languages are filled on every call, so the screen picks by the locale it is showing
     * instead of inheriting whatever language happened to build the response.
     */
    fun forResult(
        type: String,
        levelKey: String,
        lang: AppLanguage,
        urgent: Boolean = false
    ): AssessmentResponse {
        val band = band(levelKey)
        val entry = table[type.uppercase()] ?: generic
        val linesAr = if (urgent) urgentLinesAr + entry.tipsAr else mergeLines(bandLinesAr(entry, band), entry.tipsAr)
        val linesEn = if (urgent) urgentLinesEn + entry.tipsEn else mergeLines(bandLinesEn(entry, band), entry.tipsEn)
        return AssessmentResponse(
            headlineAr = if (urgent) urgentHeadlineAr else entry.headlineAr,
            headlineEn = if (urgent) urgentHeadlineEn else entry.headlineEn,
            linesAr = linesAr,
            linesEn = linesEn,
            reads = entry.reads.mapNotNull { id ->
                readFor(id)?.let { (section, read) ->
                    GuideReadLink(section, read.id, read.titleAr, read.titleEn)
                }
            },
            exercises = entry.exercises.mapNotNull { key -> exerciseFor(key) },
            seeProfessional = urgent || band == "HIGH",
            urgent = urgent
        )
    }

    private fun bandLinesAr(entry: Entry, band: String): List<String> = when (band) {
        "LOW" -> entry.lowAr
        "HIGH" -> entry.highAr
        else -> entry.midAr
    }

    private fun bandLinesEn(entry: Entry, band: String): List<String> = when (band) {
        "LOW" -> entry.lowEn
        "HIGH" -> entry.highEn
        else -> entry.midEn
    }

    private fun mergeLines(band: List<String>, tips: List<String>): List<String> =
        band + tips.filterNot { tip -> band.any { it == tip } }

    private const val urgentHeadlineAr = "أول حاجة دلوقتي: أمانك"
    private const val urgentHeadlineEn = "First thing right now: your safety"

    private val urgentLinesAr = listOf(
        "إجابتك على سؤال إيذاء النفس محتاجة رد فوري، مش انتظار. ده أهم من أي درجة في الاختبار.",
        "اتكلم مع حد قريب منك دلوقتي، ومتسيبش نفسك لوحدك لحد ما تعدي الفكرة.",
        "ابعد أي حاجة ممكن تأذيك، أو ابعد إنت عن المكان اللي فيها.",
        "اتصل بخط دعم نفسي أو بالطوارئ. الأرقام جوه شاشة المساعدة، والزرار تحت."
    )

    private val urgentLinesEn = listOf(
        "Your answer to the self-harm question needs an immediate response, not waiting. It matters more than any score.",
        "Talk to someone close to you now, and do not stay alone until the thought passes.",
        "Move away from anything that could hurt you, or move yourself away from it.",
        "Call a mental health line or emergency services. The numbers are in the help screen, and the button is below."
    )

    private fun readFor(readId: String): Pair<String, GuideRead>? {
        GuidesCatalog.all.forEach { section ->
            section.reads.firstOrNull { it.id == readId }?.let { return section.id to it }
        }
        return null
    }

    private fun exerciseFor(key: String): ExerciseLink? = when (key) {
        "BREATHING" -> ExerciseLink(key, "تنفس بطيء", "Slow breathing")
        "PMR" -> ExerciseLink(key, "إرخاء العضلات", "Muscle relaxation")
        "WORRY_TIME" -> ExerciseLink(key, "وقت التفكير", "Worry time")
        "ACTIVATION" -> ExerciseLink(key, "خطوة صغيرة", "One small step")
        "GRATITUDE" -> ExerciseLink(key, "امتنان", "Gratitude")
        "MOOD" -> ExerciseLink(key, "تسجيل المزاج", "Mood check-in")
        "TIMEOUT_PLAN" -> ExerciseLink(key, "خطة الوقت المستقطع", "Time-out plan")
        "ANGER_LOG" -> ExerciseLink(key, "سجل الغضب", "Anger log")
        else -> null
    }

    private class Entry(
        val headlineAr: String,
        val headlineEn: String,
        val lowAr: List<String>,
        val lowEn: List<String>,
        val tipsAr: List<String>,
        val tipsEn: List<String>,
        val midAr: List<String>,
        val midEn: List<String>,
        val highAr: List<String>,
        val highEn: List<String>,
        val reads: List<String>,
        val exercises: List<String>
    )

    private val table: Map<String, Entry> = mapOf(
        "DEPRESSION" to Entry(
            "اللي بعده مش علاج، ده أول حاجة تجربها النهاردة",
            "What follows is not treatment, it is the first thing to try today",
            listOf("النتيجة خفيفة، وده وقت كويس تبني فيه روتين صغير: نوم منتظم، حركة، وحاجة واحدة بتحبها."),
            listOf("A light score is a good moment to build a small routine: steady sleep, movement, one thing you enjoy."),
            listOf(
                "المزاج الواطي بيتحسن أكتر بحركة صغيرة يوميًا بدل انتظار الحافز.",
                "جرب خطوة واحدة النهاردة، مش خطة كاملة.",
                "اكتب مزاجك كل يوم، عشان تشوف الاتجاه بدل ما تحكم من يوم واحد."
            ),
            listOf(
                "Low mood improves more with small daily movement than with waiting for motivation.",
                "Try one step today, not a full plan.",
                "Log your mood daily so you see a trend instead of judging one day."
            ),
            listOf(
                "النتيجة دي في المدى المتوسط. ابدأ بحاجتين بسيطتين النهاردة، ومتستناش إن مزاجك يتحسن لوحده.",
                "لو الأسبوعين اللي جايين مفيش تحسن، الكلام مع مختص هو الخطوة المنطقية مش آخر الحلول.",
                "الانسحاب من الناس بيزوّد الحالة، فحاول تفضل على تواصل بحد واحد على الأقل."
            ),
            listOf(
                "This score sits in the middle band. Start with two small things today and do not wait for your mood to lift by itself.",
                "If the next two weeks show no change, talking to a professional is the logical step, not the last resort.",
                "Withdrawing from people deepens it, so stay in contact with at least one person."
            ),
            listOf(
                "النتيجة عالية، والصح إنك تعرضها على دكتور أو مختص نفسي. ده مش تهويل، ده الخطوة اللي بتفرق.",
                "متبدأش بأهداف كبيرة النهاردة. اختار حاجة واحدة صغيرة: خروج ١٠ دقايق، أو مكالمة لشخص تثق فيه.",
                "لو جالك أفكار إنك تأذي نفسك، ده طوارئ: اتصل بحد قريب منك أو برقم الطوارئ فورًا، ومتسيبش نفسك لوحدك."
            ),
            listOf(
                "This is a high score, and the right move is to show it to a doctor or a mental health professional. That is not alarm, it is the step that changes things.",
                "Do not start with big goals today. Pick one small thing: a ten-minute walk, or a call with someone you trust.",
                "If you have thoughts of harming yourself, that is an emergency: call someone close or your local emergency number now, and do not stay alone."
            ),
            listOf("low_mood", "stress_talk_help", "stress_one_step"),
            listOf("ACTIVATION", "MOOD", "GRATITUDE")
        ),
        "ANXIETY" to Entry(
            "القلق موجة، وفيه حاجات بتنزّل شدتها",
            "Anxiety is a wave, and some things lower it",
            listOf("النتيجة خفيفة. اتعلم تهدي جسمك بدري، قبل ما الموجة توصل لقيمتها."),
            listOf("A light score. Learn to settle your body early, before the wave peaks."),
            listOf(
                "تمرين النفس البطيء بينفع أكتر لما تبدأه بدري، مش وإنت في القمة.",
                "حدد وقت ثابت للتفكير بدل ما القلق ييجي في نص الليل.",
                "قلل الكافيين بعد العصر لمدة أسبوع وشوف الفرق."
            ),
            listOf(
                "Slow breathing works better started early, not at the peak.",
                "Give worrying a fixed time instead of letting it arrive at midnight.",
                "Cut caffeine after the afternoon for a week and watch the difference."
            ),
            listOf(
                "النتيجة في المدى المتوسط: ابدأ بتمرين يومي وتنظيم وقت للتفكير، ومتتجنبش المواقف اللي بتخوفك.",
                "التجنب بيريّح ساعة وبيكبّر الخوف بعدها، فخد خطوة صغيرة تجاه الحاجة اللي بتتجنبها.",
                "لو الأعراض الجسمية مستمرة، اكشف عند دكتور عشان تستبعد سبب طبي."
            ),
            listOf(
                "Middle band: start a daily exercise and a fixed worry time, and do not avoid what frightens you.",
                "Avoidance gives an hour of relief and grows the fear, so take one small step towards what you avoid.",
                "If the physical symptoms persist, see a doctor to rule out a medical cause."
            ),
            listOf(
                "النتيجة عالية، والقلق في المستوى ده بيستحق تقييم من مختص. الكلام مع مختص مش رفاهية.",
                "لو بقيت بتتجنب الخروج أو الشغل أو الناس، ده مؤشر إن الوقت جه تطلب مساعدة.",
                "لو عندك نوبة هلع أو ضيق نفس شديد متكرر، اكلم دكتور، ومتسيبش الحالة تكبر لوحدها."
            ),
            listOf(
                "High score, and anxiety at this level deserves a professional assessment. Talking to one is not a luxury.",
                "If you have started avoiding going out, work or people, that is a signal to ask for help.",
                "If you have panic attacks or repeated severe shortness of breath, see a doctor rather than letting it grow."
            ),
            listOf("anxiety", "panic", "anger_calm_tools"),
            listOf("BREATHING", "WORRY_TIME", "PMR")
        ),
        "INSOMNIA" to Entry(
            "النوم بيتصلح بإشارات ثابتة، مش بالعزيمة",
            "Sleep improves with steady signals, not willpower",
            listOf("النتيجة خفيفة. ثبّت وقت النوم والصحو، وشيل الموبايل من السرير."),
            listOf("Light score. Fix your sleep and wake times, and get the phone out of bed."),
            listOf(
                "لو مش نايم بعد ٢٠ دقيقة، اقوم من السرير وارجع لما تحس بالنعاس.",
                "قلل الكافيين بعد العصر، وده أبسط تغيير وبيفرق أسرع من أي حاجة.",
                "السرير للنوم بس، مش للشغل ولا للموبايل."
            ),
            listOf(
                "If you are awake after twenty minutes, get up and return when sleepy.",
                "Cut caffeine after the afternoon; it is the simplest change and works fastest.",
                "The bed is for sleep only, not work and not the phone."
            ),
            listOf(
                "النتيجة في المدى المتوسط: ثبّت المواعيد لأسبوعين، وقلل الكافيين، واكتب نومك كل يوم.",
                "لو الأرق معاه قلق أو مزاج واطي، اتعامل مع الاتنين مع بعض مش النوم لوحده.",
                "العلاج السلوكي للأرق فعّال ومش دوا، واسأل عنه لو المشكلة كملت."
            ),
            listOf(
                "Middle band: hold the times for two weeks, cut caffeine, and log your sleep daily.",
                "If insomnia comes with anxiety or low mood, work on both, not sleep alone.",
                "Cognitive behavioural therapy for insomnia works and is not medication; ask about it if this continues."
            ),
            listOf(
                "النتيجة عالية. الأرق الشديد بيأثر على المزاج والجسم، ويستحق تقييم من دكتور.",
                "متستخدمش مسكنات أو حبوب نوم من غير دكتور، لأنها بتعمل دايرة بتصعّب المشكلة.",
                "لو النوم مش بيجي خالص لأسابيع، أو معاه إحساس إنك مش قادر تكمل يومك، اطلب مساعدة بسرعة."
            ),
            listOf(
                "High score. Severe insomnia affects mood and body and deserves a doctor's assessment.",
                "Do not use sleep medication without a doctor; it can create a loop that makes it harder.",
                "If sleep does not come for weeks, or you cannot function in the day, ask for help soon."
            ),
            listOf("sleep", "stress_basics", "stress_fast_relief"),
            listOf("PMR", "BREATHING", "MOOD")
        ),
        "PSS10" to Entry(
            "الضغط بيتقل لما تحمله كله مرة واحدة",
            "Stress gets heavier when you carry it all at once",
            listOf("النتيجة خفيفة. حافظ على الأساسيات: نوم، حركة، ووقت راحة حقيقي."),
            listOf("Light score. Keep the basics: sleep, movement, real rest."),
            listOf(
                "اكتب مصادر الضغط واسأل عن كل واحد: في إيدي أغيرها؟",
                "نص ساعة مشي في اليوم بتفرق أكتر من أي حل سريع.",
                "حدد وقت مش فيه شغل ولا موبايل."
            ),
            listOf(
                "Write the sources and ask of each: can I change it?",
                "A half-hour walk does more than any quick fix.",
                "Set a time with no work and no phone."
            ),
            listOf(
                "النتيجة في المدى المتوسط: قلل الحمل مش بس نظمه، وقول لأ لحاجة واحدة الأسبوع ده.",
                "لو الشغل هو المصدر الأساسي، اتكلم عن توزيع العمل بدل ما تحاول تصبر أكتر.",
                "الضغط المزمن بيأثر على الجسم، فخد الأعراض الجسمية بجدية."
            ),
            listOf(
                "Middle band: reduce the load, not only organise it, and say no to one thing this week.",
                "If work is the main source, talk about distribution instead of trying to be more patient.",
                "Chronic stress affects the body, so take physical symptoms seriously."
            ),
            listOf(
                "النتيجة عالية. الضغط في المستوى ده بيرتبط بأعراض جسمية، ويستحق كلام مع دكتور أو مختص.",
                "ابدأ بتخفيف حقيقي: حاجة تتنازل عنها، أو مساعدة تطلبها، مش تنظيم أكتر.",
                "لو الضغط معاه أرق أو خفقان أو مزاج واطي مستمر، متستناش."
            ),
            listOf(
                "High score. Stress at this level is linked to physical symptoms and deserves a conversation with a doctor or professional.",
                "Start with real reduction: something to drop or help to ask for, not more organisation.",
                "If it comes with insomnia, palpitations or lasting low mood, do not wait."
            ),
            listOf("stress_what", "stress_fast_relief", "stress_sources"),
            listOf("BREATHING", "WORRY_TIME", "PMR")
        ),
        "CBI_PERSONAL" to Entry(
            "الإنهاك مش ضعف، هو مؤشر إن الحِمل زاد",
            "Burnout is not weakness, it is a signal the load has grown",
            listOf("النتيجة خفيفة. خد راحة حقيقية قبل ما توصل للإنهاك الكامل."),
            listOf("Light score. Take real rest before it becomes full burnout."),
            listOf(
                "الراحة مش وقت ميت، هي جزء من الشغل.",
                "حدد وقت بعد كده مفيش شغل، ولو مش كل يوم، ٣ أيام في الأسبوع.",
                "الحركة الخفيفة بتفرق أكتر من القعدة على الموبايل."
            ),
            listOf(
                "Rest is not dead time, it is part of the work.",
                "Set a time after which there is no work, three days a week if not daily.",
                "Light movement does more than hours on the phone."
            ),
            listOf(
                "النتيجة في المدى المتوسط: قلل ساعات الشغل الحقيقية، وحدد حدود واضحة، واطلب تغيير في التوزيع.",
                "الإنهاك مش بيتحسن بإجازة واحدة لو رجعت لنفس الحمل.",
                "لاحظ إيه اللي بيسحب طاقتك أكتر: نوع الشغل ولا العلاقات ولا الساعات."
            ),
            listOf(
                "Middle band: reduce actual work hours, set clear limits, and ask for a change in distribution.",
                "Burnout does not improve with one holiday if you return to the same load.",
                "Notice what drains you most: the kind of work, the relationships, or the hours."
            ),
            listOf(
                "النتيجة عالية. ده مستوى إنهاك يستحق تدخل، ومش هيتحل بالصبر.",
                "اتكلم مع المسؤول عن توزيع العمل، وحدد حاجة واحدة لازم تتغير الشهر ده.",
                "ولو الإنهاك معاه أعراض جسمية أو مزاج واطي، اكلم دكتور أو مختص."
            ),
            listOf(
                "High score. This level of burnout needs action, and it will not resolve with patience.",
                "Talk to whoever controls the workload, and name one thing that must change this month.",
                "If burnout comes with physical symptoms or low mood, speak to a doctor or professional."
            ),
            listOf("stress_work", "stress_self", "stress_basics"),
            listOf("PMR", "GRATITUDE", "ACTIVATION")
        ),
        "WHO5" to Entry(
            "الرفاهية بتبني بحاجات صغيرة متكررة",
            "Wellbeing builds from small repeated things",
            listOf("النتيجة حلوة. حافظ على اللي بتعمله، وزوّد حاجة واحدة بتحبها."),
            listOf("Good score. Keep what you are doing, and add one thing you enjoy."),
            listOf(
                "سجل ٣ حاجات حصلت النهاردة، مهما كانت صغيرة.",
                "حركة يومية بتحسن المزاج حتى لو مش رياضة.",
                "وقت مع حد بتحبه بيفرق أكتر من وقت زيادة على الشاشة."
            ),
            listOf(
                "Write three things from today, however small.",
                "Daily movement lifts mood even if it is not sport.",
                "Time with someone you like does more than extra screen time."
            ),
            listOf(
                "النتيجة في المدى المتوسط. ابدأ بحاجتين بسيطتين، وراجعهم بعد أسبوعين.",
                "لو الإحساس بالرضا نزل مع ضغط أو أرق، اتعامل مع السبب مش مع النتيجة.",
                "لو الحالة كملت أكتر من أسبوعين، اكلم مختص."
            ),
            listOf(
                "Middle band. Start with two simple things and review them in two weeks.",
                "If wellbeing dropped with stress or poor sleep, treat the cause rather than the score.",
                "If it lasts more than two weeks, speak to a professional."
            ),
            listOf(
                "النتيجة واطية. ده مش حكم على حياتك، ده إشارة إن حاجة محتاجة تتغير.",
                "ابدأ بحاجة واحدة صغيرة تقدر تعملها النهاردة، ومتستناش تحس بالحافز.",
                "لو معاه مزاج واطي مستمر، اكلم دكتور أو مختص."
            ),
            listOf(
                "Low score. That is not a verdict on your life, it is a signal something needs to change.",
                "Start with one small thing you can do today, and do not wait to feel motivated.",
                "If it comes with lasting low mood, speak to a doctor or professional."
            ),
            listOf("low_mood", "stress_talk_help"),
            listOf("GRATITUDE", "ACTIVATION", "MOOD")
        )
    )

    private val generic = Entry(
        "اللي بعده حاجات عملية، مش تشخيص",
        "What follows is practical, not a diagnosis",
        listOf("خد النتيجة كمعلومة، ومتخدهاش كحكم على نفسك."),
        listOf("Take the score as information, not a verdict on you."),
        listOf(
            "جرب تمرين تنفس أو مشي قصير النهاردة.",
            "اكتب اللي حاسس بيه، عشان تشوف النمط بعد أسبوع.",
            "لو النتيجة مضايقتك، اتكلم مع حد تثق فيه."
        ),
        listOf(
            "Try breathing or a short walk today.",
            "Write what you feel so you can see a pattern after a week.",
            "If the score bothers you, talk to someone you trust."
        ),
        listOf(
            "النتيجة في المدى المتوسط، والخطوة المنطقية إنك تعيدها بعد فترة وتشوف الاتجاه.",
            "لو حسيت إن الموضوع بيمنعك من يومك، اكلم مختص.",
            "التمرين المنتظم بيفرق أكتر من أي حكم سريع على النتيجة."
        ),
        listOf(
            "Middle band: retake it later and look at the trend.",
            "If it is blocking your days, speak to a professional.",
            "Regular practice does more than a quick judgement of one score."
        ),
        listOf(
            "النتيجة عالية، والصح إنك تعرضها على مختص عشان يقيّمها هو.",
            "خد خطوة صغيرة النهاردة: نفس بطيء، أو مكالمة لحد قريب.",
            "لو في خطر على نفسك، ده طوارئ، اطلب مساعدة فورًا."
        ),
        listOf(
            "High score: show it to a professional so they can assess it.",
            "Take one small step today: slow breathing, or a call to someone close.",
            "If you are at risk, that is an emergency, get help now."
        ),
        listOf("stress_talk_help", "stress_fast_relief"),
        listOf("BREATHING", "MOOD")
    )
}
