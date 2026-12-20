package com.example.domain

/**
 * The two long guides: anger and stress. Each is a section with sub-topics, reads of two to
 * four minutes, and the exercises that belong to it.
 *
 * Content rules, same as the short articles: nothing diagnoses, nothing claims the app treats
 * anything, every read names its source and ends with when to take it to a professional. The
 * text is written fresh in Egyptian Arabic from the facts in those sources, not translated
 * sentence by sentence from them.
 */
data class GuideRead(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val minutes: Int,
    val bodyAr: List<String>,
    val bodyEn: List<String>,
    val sourceAr: String,
    val sourceEn: String
)

data class GuideTopic(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val reads: List<GuideRead>
)

/** key matches a [com.example.ui.viewmodel.SakinaDestination] the app already has, or a new one. */
data class GuideExercise(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val noteAr: String,
    val noteEn: String
)

data class GuideSection(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val introAr: String,
    val introEn: String,
    val topics: List<GuideTopic>,
    val exercises: List<GuideExercise>
) {
    val reads: List<GuideRead> get() = topics.flatMap { it.reads }
}

object AngerGuide {
    val section: GuideSection = GuideSection(
        id = "anger",
        titleAr = "إدارة الغضب",
        titleEn = "Anger management",
        introAr = "قسم كامل عن الغضب: إيه هو، إيه اللي بيولّعه، وإزاي تهدي في اللحظة وبعدها. اقرا اللي يناسبك، وجرب التمارين اللي تحت.",
        introEn = "A full section on anger: what it is, what sets it off, and how to calm down in the moment and afterwards. Read what fits you, then try the exercises below.",
        topics = listOf(
            GuideTopic(
                id = "anger_understand",
                titleAr = "تفهم الغضب",
                titleEn = "Understanding anger",
                reads = listOf(
                    GuideRead(
                        id = "anger_signal",
                        titleAr = "الغضب إشارة، مش عيب فيك",
                        titleEn = "Anger is a signal, not a defect",
                        minutes = 2,
                        bodyAr = listOf(
                            "الغضب إحساس طبيعي. كل الناس بتحس بيه، ومش معناه إنك شخص وحش ولا إن فيك حاجة غلط. اللي بيفرق هو اللي بتعمله بعد ما تحس بيه.",
                            "الغضب بييجي عادة لما نحس إن في حاجة غلط أو ظلم أو خطر، أو لما حد يعدّي حدوده معانا. فبيعمل شغل جهاز الإنذار: بيقولك في حاجة محتاجة تتغير، وبيجهزك تدافع عن نفسك.",
                            "عشان كده مش صح تحاول تمحو الإحساس. الناس اللي بتقول إنها مبتغضبش خالص غالبًا بتخزنه. والغضب المخزون بيطلع في مكان تاني: في جسمك، أو في نومك، أو في انفجار على حاجة صغيرة.",
                            "فيه أكتر من طريقة للتعبير، ومش كلها صوت عالي. في ناس بتطلع الغضب بره: زعيق، كلام جارح، تكسير. وفي ناس بتوجهه لجوّه: لوم نفسها، تعزلها، تأذي نفسها. وفي ناس بتعاقب بالسكوت والتجاهل والتأخير المتعمد. كل دي أشكال لنفس الإحساس.",
                            "المشكلة مش في الإحساس نفسه. المشكلة لما يبقى شديد أكتر من اللازم، أو بييجي كتير، أو بيأذي حد، أو بيخليك تعمل حاجات بتندم عليها بعدين.",
                            "الحلو في الموضوع إن الغضب مهارة قابلة للتعلّم، زي أي حاجة تانية. مش هتبقى شخص مش بيتغضب، لكن تقدر تعرف علاماتك بدري، وتختار ردك بدل ما ردك يختارك.",
                            "فيه فرق مهم بين إنك تحس بالغضب، وإنك تعتبره هويتك. جملة زي أنا عصبي وخلاص بتقفل الباب على أي تغيير. الأدق إنك تقول: أنا بتغضب بسرعة في مواقف معينة، ودي حاجة أقدر أشتغل عليها.",
                            "والغضب ساعات بيغطي إحساس تاني. وراه ممكن يكون خوف، أو إحساس بالإهانة، أو تعب، أو حزن مش عارف تعبّر عنه. لما تسأل نفسك: أنا غضبان، بس إيه اللي ورا الغضب ده؟ بتلاقي إجابة بتفرق كتير في ردك.",
                            "وفيه مواقف بتخلي الغضب طبيعي جدًا: حد بيعدّي حدودك، أو بيظلمك، أو بيكرر إساءة. ساعتها الغضب مشكلة محتاجة تتظبط، الغضب إشارة إن في حاجة لازم تتوقف، وده كلام مختلف تمامًا.",
                            "لو الغضب بقى بيأذي حد بالكلام أو بالفعل، أو بقى بيخوّف اللي حواليك، ده مش وقت تطوير ذات، ده وقت مساعدة مختص. هترجع للموضوع ده في آخر القسم."
                        ),
                        bodyEn = listOf(
                            "Anger is a normal feeling. Everyone has it, and having it does not make you a bad person. What matters is what you do after you feel it.",
                            "Anger usually arrives when we sense that something is wrong, unfair or threatening, or when someone crosses a line with us. It works like an alarm: it tells you something needs to change and gets you ready to defend yourself.",
                            "Trying to erase the feeling does not work. People who say they never get angry are usually storing it, and stored anger comes out somewhere else: in the body, in sleep, or in an explosion over something small.",
                            "There is more than one way to express anger, and not all of them are loud. Some people turn it outward: shouting, harsh words, breaking things. Some turn it inward: blaming themselves, isolating, hurting themselves. Some punish with silence and withdrawal. All of these are the same feeling taking different routes.",
                            "The feeling is not the problem. The problem is when it is too intense, too frequent, hurts someone, or makes you do things you regret.",
                            "The good news is that anger is a skill you can learn. You will not become someone who never gets angry; you will learn to notice your early signs and choose your response instead of letting it choose you.",
                            "There is an important difference between feeling anger and making it your identity. The sentence I am just an angry person closes the door on change. The more accurate one is: I get angry fast in certain situations, and that is something I can work on.",
                            "Anger sometimes covers another feeling: fear, humiliation, exhaustion, or sadness you could not express. Asking yourself what is underneath the anger often changes your response completely.",
                            "And some situations make anger entirely reasonable: someone crossing your limits, treating you unfairly, or repeating abuse. There the anger is not the problem to fix; it is a signal that something has to stop, which is a very different conversation.",
                            "If anger is hurting someone with words or actions, or frightening the people around you, that is not a self-improvement moment, that is a moment for professional help. The end of this section covers that."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Understanding anger على موقع Mind.",
                        sourceEn = "Sources: NHS, Get help with anger; Mind, Understanding anger."
                    ),
                    GuideRead(
                        id = "anger_body",
                        titleAr = "إيه اللي بيحصل في جسمك وقت الغضب",
                        titleEn = "What happens in your body when you get angry",
                        minutes = 2,
                        bodyAr = listOf(
                            "في ثواني، جسمك بيعمل حاجات كتير مرة واحدة: القلب يدق أسرع، ضغط الدم يطلع، العضلات تتشد، النفس يبقى أسرع وأقصر، وإيدك ممكن تتقفل من غير ما تقرر.",
                            "ده رد فعل قديم اسمه القتال أو الهروب. جسمك بيطلع هرمونات زي الأدرينالين والنورأدرينالين، وبيحول الدم والعزم على العضلات، وبيبطّأ الهضم. ده كان مفيد جدًا وقت ما الخطر كان أسد في الشارع، لكنه مش مفيد في خناقة على رسالة واتساب.",
                            "اللي مهم تعرفه إن الجسم بيعمل كل ده قبل ما دماغك تختار. يعني أول ما تحس بالعلامات دي، دي مش سبب تتصرف، دي إشارة تقف.",
                            "العلامات البدري عند ناس كتير: الفك بيتقفل، الإيدين بتتقفل، إحساس سخونة في الوش، الصوت بيعلى، النفس بيتحشر، وإحساس إن الأوضة ضاقت وإنك مش سامع غير نفسك.",
                            "لو عرفت علاماتك البدري، تقدر تستخدمها كجرس إنذار: أول ما الفك يتقفل، تخرج، تتنفس، تاخد دقيقة. إنت مش بتهرب، إنت بتوقف قبل ما القرار الغلط ياخد نفسه.",
                            "فيه حاجة تستحق الانتباه: مش كل تسارع قلب أو ألم صدر سببه غضب. لو عندك ألم في الصدر، أو ضيق نفس شديد، أو دوخة مع عرق، أو ضربات قلب غير منتظمة، دي علامات محتاجة دكتور فورًا، مش تمارين تهدئة.",
                            "مهم تعرف إن الجسم بيرجع لطبيعته بعد الغضب، لكن ببطء. بعد ما الموقف يخلص، ممكن تفضل مشدود ساعة، وممكن تحس بتعب أو رجفة أو صداع. ده طبيعي ومش علامة مرض.",
                            "وفيه حاجة اسمها الاستنفار المتراكم: لو بتغضب كتير في اليوم، جسمك بيبقى شبه دايمًا في نص الحالة دي، فبتنام وحش، وبتتعب بسرعة، وبتلاقي نفسك متوتر من غير سبب واضح.",
                            "عشان كده تمارين التهدئة مش رفاهية. هي بتعلّم جسمك يرجع بسرعة أكبر من الحالة دي، وكل مرة تعملها وإنت غضبان بتقوّي المسار ده زي أي عضلة.",
                            "ولو علامات الغضب في جسمك بتحصل كتير وبتبقى شديدة لدرجة إنك بتخاف منها، اكلم دكتور أو مختص. ممكن يكون جزء من قلق أو من حالة تانية ليها علاج."
                        ),
                        bodyEn = listOf(
                            "In seconds, your body does many things at once: the heart speeds up, blood pressure rises, muscles tighten, breathing gets faster and shallower, and your hands may clench before you decide anything.",
                            "This is an old fight-or-flight response. Your body releases adrenaline and noradrenaline, shifts blood and oxygen toward the muscles and slows digestion. That was useful when the danger was a wild animal in the street; it is not useful in an argument over a message.",
                            "The important part: your body does this before your mind chooses. So the moment you notice these signs is not a reason to act, it is a signal to stop.",
                            "Common early signs: a clenched jaw, clenched hands, heat in the face, a rising voice, tight breathing, and the feeling that the room got smaller and you can no longer hear anyone but yourself.",
                            "If you know your early signs, you can use them as an alarm: the moment your jaw tightens, step out, breathe, take a minute. That is not running away; it is stopping before the wrong decision makes itself.",
                            "One thing worth checking: not every racing heart or chest pain is anger. Chest pain, severe shortness of breath, dizziness with sweating, or an irregular heartbeat need a doctor right away, not a calming exercise.",
                            "Your body does return to normal after anger, but slowly. After the situation ends you may stay tense for an hour and feel tired, shaky or headachy. That is normal, not a sign of illness.",
                            "There is also accumulated arousal: if you get angry many times a day, your body sits half in that state, so you sleep badly, tire quickly and feel tense for no clear reason.",
                            "Which is why calming exercises are not a luxury. They teach your body to come down faster, and every time you use one while angry you strengthen that path like a muscle.",
                            "And if these body signs come often and frighten you, speak to a doctor or a professional. They can be part of anxiety or another condition that has treatment."
                        ),
                        sourceAr = "المصدر: صفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA)، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: American Psychological Association, Control anger before it controls you; NHS, Get help with anger."
                    ),
                    GuideRead(
                        id = "anger_vs_aggression",
                        titleAr = "الغضب والعدوان: الفرق اللي بيغيّر كل حاجة",
                        titleEn = "Anger and aggression are not the same thing",
                        minutes = 2,
                        bodyAr = listOf(
                            "الغضب إحساس. العدوان سلوك. الفرق بينهم هو المساحة اللي بيتعلم فيها التحكم.",
                            "يعني إيه؟ يعني ممكن تغضب غضب شديد ومتعملش حاجة مؤذية. وممكن واحد يهين حد بهدوء وهو مش غضبان أصلًا. الحالة الداخلية لوحدها مش حكم على السلوك.",
                            "فيه فكرة منتشرة بتقول إنك لو طلّعت اللي جواك بالزعيق والخناق هتبقى مرتاح. الأبحاث اللي جمعتها الجمعية الأمريكية لعلم النفس مش بتدعم الفكرة دي: التفريغ العدواني بيمرّن دماغك على الاستجابة دي، فتبقى أسهل في المرة الجاية.",
                            "اللي بيهدي فعلاً تلات حاجات: تهدئة الجسم (نفس بطيء، حركة، مسافة)، وإعادة النظر في الفكرة اللي ولّعت الموقف، وتعلّم مهارة تتعامل بيها بدل ما تنفجر.",
                            "فيه كمان شكل خفي للعدوان: إنك تعاقب بالسكوت، أو تتجاهل، أو تعمل الحاجة متأخرة عن عمد، أو تقول كلام بيجرح في صورة هزار. ده بعد ما يخلص الموقف، لكنه بيكسره هو كمان.",
                            "قاعدة عملية: الإحساس مش بيدخل النار. السلوك هو اللي بيدخل. لو قدرت تفصل بينهم، بتقدر تختار.",
                            "فيه كمان فرق بين إنك تعبّر عن غضبك، وإنك تنفّذه. التعبير إنك تقول: أنا اتضايقت من الكلام ده، ومش عايز حد يقاطعني. ده كلام واضح، ومحدش بيتأذي بيه، والمشكلة بتتحل.",
                            "أما التنفيذ فهو إنك تعاقب: تشتم، أو تكسّر، أو تسكت أسبوع عشان تخلي الطرف التاني يحس. ده مش تعبير، ده انتقام، وبيخلي المشكلة الأصلية تفضل مكانها.",
                            "ولو إنت اللي بتستقبل غضب حد تاني، فمش مطلوب منك تتحمل. تقدر تحدد حد: أنا مش هكمل الكلام وإنت بتزعق، ولما تهدى نتكلم. وده مش تقليل من حد، ده حماية للعلاقة.",
                            "ولو حصل إنك آذيت حد بالفعل، أو كسرت حاجة، أو خفت من نفسك، ده مش وقت لوم ولا كلام كبير. ده وقت مساعدة مختص، وده مش حكم عليك، ده حماية ليك وللناس اللي حواليك."
                        ),
                        bodyEn = listOf(
                            "Anger is a feeling. Aggression is a behaviour. The space between them is where control can be learned.",
                            "Which means you can be furious and do nothing harmful, and someone can humiliate another person calmly without being angry at all. The inner state alone does not decide the behaviour.",
                            "A popular idea says that letting it out by shouting and fighting brings relief. The research summarised by the American Psychological Association does not support it: aggressive venting rehearses that response and makes it easier next time.",
                            "Three things do calm anger: settling the body (slow breathing, movement, distance), re-examining the thought that lit the fuse, and learning a skill to use instead of exploding.",
                            "There is also a quiet form of aggression: punishing with silence, ignoring someone, doing things late on purpose, or saying something that cuts while pretending it is a joke. It comes after the moment, but it still damages.",
                            "A practical rule: the feeling is not the harm, the behaviour is. If you can separate the two, you can choose.",
                            "There is also a difference between expressing anger and enforcing it. Expressing is saying: what you said bothered me and I do not want to be interrupted. That is clear, nobody is hurt, and the problem can be solved.",
                            "Enforcing is punishment: swearing, breaking things, or a week of silence to make the other person feel it. That is not expression, it is retaliation, and it leaves the original problem in place.",
                            "If you are on the receiving end of someone else's anger, you are not required to absorb it. You can set a limit: I will not continue while you are shouting; we can talk when you are calmer. That is not disrespect, it protects the relationship.",
                            "If you have already hurt someone, broken something, or been frightened of yourself, this is not the moment for blame or big speeches. It is the moment for professional help, and that is protection for you and the people around you, not a verdict."
                        ),
                        sourceAr = "المصدر: صفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA)، وصفحة Understanding anger على موقع Mind.",
                        sourceEn = "Sources: American Psychological Association, Control anger before it controls you; Mind, Understanding anger."
                    )
                )
            ),
            GuideTopic(
                id = "anger_fuses",
                titleAr = "اللي بيولّع النار",
                titleEn = "What sets it off",
                reads = listOf(
                    GuideRead(
                        id = "anger_triggers",
                        titleAr = "المواقف والأفكار اللي بتولّع الغضب",
                        titleEn = "The situations and thoughts that light the fuse",
                        minutes = 2,
                        bodyAr = listOf(
                            "الغضب نادرًا بييجي من الهوا. بييجي من موقف برّه، ومعاه كلام في دماغك جوّه. الاتنين مع بعض هم اللي بيحددوا الشدة.",
                            "المواقف اللي بتولّع عند ناس كتير: حد بيقطع عليك الكلام، تأخير، زحمة، فلوس، مشاكل شغل، كلام من أهل، أو إحساس إن مجهودك مش متقدّر.",
                            "وفيه محفزات جوّه: ذكريات موقف قديم، إحساس بالتعب، جوع، أو إحساس إنك مش مسموع. ساعتها ممكن موقف صغير جدًا يفتح ملف كبير.",
                            "الأفكار هي اللي بتحوّل الموقف لانفجار. أمثلة: هو قاصد يهيني. لازم كل حاجة تبقى زي ما أنا عايز. لو سكت يبقى أنا ضعيف. الناس كلها بتحاول تستغلني. الأفكار دي مش كذب بالضرورة، لكنها قراءة واحدة من قراءات كتير.",
                            "جرب قراءة تانية: مش عارف نيته. أنا مش مضطر أرد دلوقتي. أقدر أقول اللي مضايقني من غير ما أعلّي صوتي. لو الموضوع كبير، هرجعله لما أهدى.",
                            "تمرين سريع: افتكر آخر تلات مواقف ولّعتك، واكتب لكل واحد: الموقف، الفكرة اللي عدّت في دماغك، وإحساس جسمك، واللي عملته. هتلاقي نمط متكرر، والنمط هو اللي بيتغير، مش الموقف الواحد.",
                            "فيه أفكار بتشتغل زي الزيت على النار وبتخلي الغضب يوصل للحد الأقصى بسرعة. أشهرها: لازم كل حاجة تبقى عادلة على طول. الناس المفروض يفهموا إني مضايق من نفسي. لو أنا كنت مكانه كنت عملت كذا.",
                            "لاحظ حاجة: الأفكار دي كلها فيها كلمة لازم أو المفروض. الكلمات دي بتخلي الموقف قاعدة أخلاقية، والقاعدة اللي بتتكسر بتوجع أكتر من موقف عادي.",
                            "تمرين تاني مفيد: قبل ما ترد، اسأل نفسك سؤال واحد: هل أنا غضبان من اللي حصل دلوقتي، ولا من تراكم؟ لو الإجابة التانية، فالأفضل تحكي عن التراكم بدل ما تنفجر على الموقف الصغير.",
                            "وفيه محفزات بتخص الوقت والمكان: آخر اليوم، وإنت جعان، وفي الزحمة، ولو نايم قليل. لو عرفت إن الساعة دي خطر، رتب يومك إنك متاخدش قرارات كبيرة فيها.",
                            "ولو النمط ده متعلق بحد قريب منك أو بموقف في الشغل بيأذي حد، متحاولش تحله لوحدك. اكلم مختص، أو على الأقل حد برّه الموقف يسمعك."
                        ),
                        bodyEn = listOf(
                            "Anger rarely comes from nowhere. It comes from a situation outside you and a sentence inside your head. Together they decide how intense it gets.",
                            "Situations that set many people off: being interrupted, delays, traffic, money, work problems, something a family member said, or feeling that your effort is invisible.",
                            "And there are inner triggers: memories of an old situation, tiredness, hunger, or feeling unheard. Then a small event opens a very big file.",
                            "Thoughts turn the situation into an explosion: he meant to humiliate me; everything has to go my way; if I stay quiet I am weak; everyone is trying to use me. Those thoughts are not always false, but they are one reading among several.",
                            "Try another reading: I do not know his intention; I do not have to answer right now; I can say what bothered me without raising my voice; if it is big, I will come back to it when I am calmer.",
                            "A quick exercise: recall the last three times you were set off and write, for each one, the situation, the thought that went through your head, what your body did, and what you did. A pattern will appear, and it is the pattern that changes, not the single event.",
                            "Some thoughts act like oil on fire and drive anger to maximum fast. The most common: everything must be fair immediately; people should know I am upset without me saying it; if I were them I would have done it differently.",
                            "Notice that all of these contain must or should. Those words turn a situation into a moral rule, and a broken rule hurts more than a plain event.",
                            "Another useful exercise: before you respond, ask whether you are angry at what just happened or at an accumulation. If it is the accumulation, talk about the accumulation instead of exploding at the small event.",
                            "Some triggers are about time and place: end of the day, hunger, traffic, little sleep. If you know that hour is dangerous, arrange your day so you are not making big decisions in it.",
                            "If the pattern involves someone close to you, or a work situation that is hurting someone, do not try to solve it alone. Speak to a professional, or at least someone outside the situation."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: Mind, Understanding anger; American Psychological Association, Control anger before it controls you."
                    ),
                    GuideRead(
                        id = "anger_fuel",
                        titleAr = "النوم والجوع والكافيين: الوقود الخفي",
                        titleEn = "Sleep, hunger and caffeine: the hidden fuel",
                        minutes = 2,
                        bodyAr = listOf(
                            "نفس الموقف ممكن يعدي عادي وإنت نايم كويس، ويبقى كارثة وإنت مش نايم. ده مش خيال، ده لأن قلة النوم بتقلل قدرتك على كبح أول رد فعل.",
                            "الجوع بيعمل نفس الحاجة. سكر الدم بينزل، والصبر بيقل، وأي كلمة صغيرة بتتحس كبيرة.",
                            "الكافيين بيزوّد سرعة القلب واليقظة، ولو بتشرب قهوة كتير أو بعد العصر، ممكن تلاقي جسمك شبه مستعد للانفعال طول اليوم، والنوم بيبقى أصعب.",
                            "الضغط المزمن بيحطك على الحافة. لما تكون مشدود من الشغل أو الفلوس أو البيت، أي إضافة صغيرة بتوقع الكوباية.",
                            "والكحول والتدخين والمخدرات مش حلول. ممكن تحس بدقيقتين هدوء، لكن بعدها بيزيد التوتر وسوء النوم، والناس اللي بتستخدمهم عشان الغضب بيلاقوا الغضب بيرجع أقوى.",
                            "حاجات بسيطة بتفرق: وقت نوم ثابت، أكل منتظم، تقليل القهوة بعد العصر، ومشي ٢٠ دقيقة في اليوم. دي مش نصايح عامة، دي بتقلل شحنة الانفعال اللي بتدخل بيها أي موقف.",
                            "فيه حاجة كمان بتتنسي: الألم. لو عندك وجع مزمن أو صداع متكرر أو تعب مستمر، صبرك بيقل من غير ما تلاحظ، وأي موقف بيبقى أثقل. ساعتها لازم تعالج الوجع، مش بس تتحكم في الغضب.",
                            "وبعض الأدوية بتأثر على المزاج والانفعال. لو حسيت إن عصبيتك زادت بعد ما بدأت دوا جديد، ده سؤال يستحق تسأله للدكتور، ومتوقفش دوا من نفسك.",
                            "وفيه حاجة اسمها نوم متأخر ومتقطع: تنام ٧ ساعات بس مقسمين على ٤ مرات، وتحس إنك مش نمت. جودة النوم بتفرق عن عدده، والأرق ده ليه علاج معروف.",
                            "ولو نومك وحش ٣ ليالي في الأسبوع أو أكتر لمدة شهور، أو بقى بيأثر على شغلك ومزاجك، اكلم دكتور. الأرق له علاج معروف ومش بالضرورة دوا."
                        ),
                        bodyEn = listOf(
                            "The same situation can pass easily when you slept well and turn into a disaster when you did not. That is not imagination: poor sleep weakens your ability to hold back the first reaction.",
                            "Hunger does the same thing. Blood sugar drops, patience drops, and a small word feels huge.",
                            "Caffeine raises heart rate and alertness. A lot of coffee, especially after the afternoon, can leave your body half-ready to react all day and make sleep harder.",
                            "Chronic stress puts you on edge. When work, money or home has you braced, any small addition tips the cup.",
                            "Alcohol, tobacco and drugs are not solutions. They may buy two minutes of calm, then raise tension and worsen sleep, and people who use them for anger usually find it comes back stronger.",
                            "Small things matter: a steady bedtime, regular meals, less coffee after the afternoon, and a 20-minute walk. These are not generic advice; they lower the charge you carry into every situation.",
                            "One more thing gets forgotten: pain. Chronic pain, recurring headaches or constant fatigue lower your patience without you noticing, and every situation gets heavier. Then treat the pain, not only the anger.",
                            "Some medications affect mood and reactivity. If your irritability rose after starting something new, that is a fair question for your doctor, and never stop a medicine on your own.",
                            "There is also broken sleep: seven hours split across four wake-ups feels like none. Quality matters as much as hours, and that kind of insomnia has well-known treatment.",
                            "If your sleep is bad three nights a week or more for months, or it is affecting your work and mood, see a doctor. Insomnia has well-known treatment and it is not necessarily medication."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Stress symptoms على موقع Mayo Clinic.",
                        sourceEn = "Sources: NHS, Get help with anger; Mayo Clinic, Stress symptoms."
                    )
                )
            ),
            GuideTopic(
                id = "anger_moment",
                titleAr = "تهدي في اللحظة",
                titleEn = "Calming down in the moment",
                reads = listOf(
                    GuideRead(
                        id = "anger_timeout",
                        titleAr = "الوقت المستقطع: تخرج قبل ما تنفجر",
                        titleEn = "The time-out: step out before you explode",
                        minutes = 2,
                        bodyAr = listOf(
                            "الوقت المستقطع مش عقاب للي قدامك، ومش هروب. هو مساحة مقصودة تدي جسمك فرصة يهدى، وبعدها ترجع تكمل الكلام وإنت قادر تسمع.",
                            "الجملة اللي تقولها لازم تكون قصيرة وواضحة ومن غير اتهام: أنا محتاج خمس دقايق أرجع بعدها وأكمل. أو: أنا مش هقدر أكمل دلوقتي، هرجع أتكلم بعد ربع ساعة. بلاش جمل زي إنت بتستفزني، لأنها بتبدأ خناقة جديدة.",
                            "الجسم محتاج وقت حقيقي. الإثارة بتقل بعد ١٠ لـ ٢٠ دقيقة، مش في دقيقة. عشان كده الرجوع السريع بيخلّي نفس المشهد يتكرر بنفس النتيجة.",
                            "تخرج فين؟ مكان هادي، أو مشي قصير، أو تغسل وشك بماي بارد، أو تقعد لوحدك وتتنفس. اللي مهم إنك تسيب المكان اللي فيه الموقف.",
                            "وإنت بره، أهم حاجة متفضلش تعيد المشهد في دماغك وترد على الكلام في خيالك. ده بيولّع الغضب تاني. اشغل جسمك: امشي، اشرب ماية، رتب حاجة بسيطة.",
                            "اتفق مع الناس القريبين منك على الجملة دي قبل ما تحتاجها. لما يعرفوا إن دي طريقتك إنك تهدى وترجع، مش إنك بتهرب، بيبقى أسهل إنهم يسيبوك تاخد وقتك.",
                            "مهم تفهم إن الوقت المستقطع مش هيحل المشكلة. هو بس بيوقف النزيف. المشكلة نفسها محتاجة كلام بعدين، وإنت هادي، وده اللي بيخلي الحل ممكن.",
                            "وفيه تفصيلة عملية: خد معاك حاجة تشغلك. لو قعدت على الموبايل بتقرا الرسايل القديمة، هترجع أسوأ. امشي، أو اغسل حاجة، أو اسمع حاجة بتريحك.",
                            "ولو الطرف التاني مش فاهم ليه خرجت، اشرحله بعدين وإنت هادي: أنا لما بزعق مبقدرش أسمع، فباخد وقت وأرجع. ده مش ضدك.",
                            "ولما ترجع، ابدأ بجملة تهدي: شكرًا إنك استنيت. أنا عايز أفهم إيه اللي حصل من وجهة نظرك. الجملة دي بتفرق أكتر من أي حجة.",
                            "ولو الوقت المستقطع مش كافي، وبتحس إنك قريب من إنك تأذي حد أو تأذي نفسك، ده مش وقت تجربة. ابعد عن الموقف، واتصل بحد تثق فيه أو بالطوارئ، واعمل خطة سلامة مع مختص."
                        ),
                        bodyEn = listOf(
                            "A time-out is not a punishment for the other person and it is not running away. It is a deliberate pause that gives your body a chance to settle, so you can come back and actually hear each other.",
                            "The sentence you use should be short, clear and free of blame: I need five minutes and then I will come back and finish this. Or: I cannot continue now, I will come back in fifteen minutes. Avoid lines like you are provoking me, which start a new fight.",
                            "Your body needs real time. Arousal drops after about 10 to 20 minutes, not one. That is why a quick return replays the same scene with the same ending.",
                            "Where to go: somewhere quiet, a short walk, cold water on your face, or sitting alone and breathing. What matters is leaving the place where the situation is happening.",
                            "And while you are out, do not replay the scene and answer the argument in your head; that relights the anger. Use your body: walk, drink water, tidy something small.",
                            "Agree the sentence with the people close to you before you need it. When they know it is how you calm down and come back, not an escape, it is easier for them to give you the time.",
                            "Understand that a time-out does not solve the problem. It stops the bleeding. The problem needs a conversation later, when you are calm, which is what makes a solution possible.",
                            "One practical detail: take something to occupy you. If you sit scrolling old messages you come back worse. Walk, wash something, listen to something calming.",
                            "If the other person does not understand why you left, explain later while calm: when I am shouting I cannot hear, so I take time and come back. It is not against you.",
                            "When you return, open with a sentence that settles things: thank you for waiting; I want to understand how you saw it. That does more than any argument.",
                            "If a time-out is not enough and you feel close to hurting someone or yourself, this is not the moment for experiments. Leave the situation, call someone you trust or emergency services, and build a safety plan with a professional."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: NHS, Get help with anger; American Psychological Association, Control anger before it controls you."
                    ),
                    GuideRead(
                        id = "anger_calm_tools",
                        titleAr = "التنفس والكلام اللي بتقوله لنفسك",
                        titleEn = "Breathing and the words you use on yourself",
                        minutes = 2,
                        bodyAr = listOf(
                            "لما الغضب يعلّي، أول حاجة تحتاجها إنك تنزّل سرعة الجسم. مش عشان تبقى هادي فجأة، لكن عشان ترجع تقدر تفكر.",
                            "جرب نفس بطيء: شهيق من الأنف ٤ ثواني، وزفير من الفم ٦ ثواني، كررها ٦ مرات. الزفير الأطول هو اللي بيهدي، مش الشهيق.",
                            "لو النفس البطيء مش سهل وإنت مشدود، اعد لحد ١٠ بصوت واطي، أو سمّي ٥ حاجات بتشوفها و٤ بتسمعها. ده بيرجعك للحاضر بدل ما دماغك تفضل في المشهد.",
                            "الرياضة السريعة بتصرف طاقة الإثارة: طلوع سلم، مشي سريع، أو حتى شد وإرخاء عضلاتك إيد ورا إيد.",
                            "وبعد ما الجسم يهدى شوية، تعال للكلام اللي بتقوله لنفسك. جمل زي: الغضب ده موجة وهتعدي. أنا مش مضطر أحل الموضوع دلوقتي. أنا أقوى لما أختار أرد بعدين. أقدر أقول اللي مضايقني من غير ما أجرح حد.",
                            "وابعد عن الجمل اللي بتقفل الباب: أنا عصبي ومش هتغير، أو الناس كلها كده. الجمل دي بتحسسك إن مفيش أمل، وده مش صحيح. الغضب بيتغير بالتمرين زي أي مهارة.",
                            "لازم تكون جربت الحاجات دي وإنت هادي الأول. مينفعش تتعلم تمرين تنفس أول مرة وإنت في نص خناقة، لأن جسمك مش هيسيبك تركز. جربها في وقت عادي، وبعدين استخدمها لما تحتاجها.",
                            "وخد بالك من حاجة: التهدئة مش معناها إنك بتمنع الإحساس. أنت بتسمح بيه وبتنزّل شدته. الفرق ده بسيط في الكلام لكنه كبير في الإحساس.",
                            "ولو لقيت إن أفكارك وقت الغضب بتتحول لخطط، زي إنك تبعت رسالة طويلة أو تروح تواجه حد دلوقتي، القاعدة الذهبية: متعملش قرار وإنت في القمة. استنى ٢٠ دقيقة، وشوف رأيك بعدها.",
                            "ولو الأفكار وإنت غضبان بتوصل إنك تأذي نفسك أو حد تاني، اكلم مختص على طول، ومتستناش. ده مش ضعف، ده حماية."
                        ),
                        bodyEn = listOf(
                            "When anger rises, the first thing you need is to slow your body down. Not to become calm instantly, but to get back to where you can think.",
                            "Try slow breathing: in through the nose for four seconds, out through the mouth for six, six times. The longer exhale is what settles you, not the inhale.",
                            "If slow breathing is hard while you are braced, count to ten quietly, or name five things you can see and four you can hear. That brings you back to the present instead of the scene.",
                            "Fast movement burns the arousal: stairs, a brisk walk, or even clenching and releasing your muscles.",
                            "Once the body settles a little, work on what you tell yourself: this is a wave and it will pass; I do not have to solve this now; I am stronger when I choose to answer later; I can say what bothered me without cutting anyone.",
                            "Avoid the lines that close the door: I am an angry person and I will never change, or everyone is like this. They make change feel impossible, and that is not true. Anger shifts with practice like any skill.",
                            "Practise these while calm first. You cannot learn a breathing exercise for the first time in the middle of a fight, because your body will not let you focus. Learn it on a normal day, then use it when you need it.",
                            "Note this: calming does not mean blocking the feeling. You are allowing it and lowering its intensity. That sounds like a small distinction and feels like a big one.",
                            "If your angry thoughts turn into plans, such as sending a long message or going to confront someone now, use the golden rule: make no decisions at the peak. Wait twenty minutes and see what you think then.",
                            "If, while angry, your thoughts turn to hurting yourself or someone else, speak to a professional immediately. That is not weakness, it is protection."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: NHS, Get help with anger; American Psychological Association, Control anger before it controls you."
                    )
                )
            ),
            GuideTopic(
                id = "anger_after",
                titleAr = "بعد ما تهدى",
                titleEn = "Afterwards",
                reads = listOf(
                    GuideRead(
                        id = "anger_after",
                        titleAr = "بعد ما تهدى: السجل والإصلاح",
                        titleEn = "Afterwards: the log and the repair",
                        minutes = 2,
                        bodyAr = listOf(
                            "أهم جزء في إدارة الغضب مش بيحصل وقت الغضب، بيحصل بعد ما يخلص. لأن اللي بيفرق في المرة الجاية هو اللي بتتعلمه بعدين.",
                            "ابدأ بسجل بسيط: الموقف، شدة الغضب من ١ لـ ١٠، الأفكار اللي عدّت في دماغك، إحساس جسمك، اللي عملته، واللي كان ينفع تعمله. سطرين لكل حاجة كفاية.",
                            "بعد أسبوعين هتلاقي نمط: نفس الوقت، نفس الشخص، نفس النوع من الكلام. النمط ده هو اللي تقدر تخطط له، مش الغضب نفسه.",
                            "وبعد كده الإصلاح. الاعتذار المفيد بيتكلم عن الفعل مش عن الإحساس: أنا زعقت عليك امبارح، وده مش مقبول، وأنا آسف. مش هحصل تاني، وهشتغل على ده.",
                            "مهم جدًا: متحطش بس بعد الاعتذار. جملة أنا آسف بس أنت اللي بدأت بتمحو الاعتذار كله. لو محتاج تتكلم عن اللي حصل، خليها في وقت تاني وبهدوء.",
                            "واسأل اللي قدامك محتاج إيه: مساحة، أو كلام، أو حاجة عملية زي إنك تصلّح اللي اتكسر. الإصلاح مش كلام بس.",
                            "فيه سؤال مهم بعد كل موقف: إيه اللي كان ناقصني وقتها؟ نوم؟ مساحة؟ إن حد يسمعني؟ حد يساعدني في حاجة؟ الإجابات دي بتبني خطة تمنع التكرار بدل ما تفضل تعتذر.",
                            "والاعتذار مش دليل ضعف. بالعكس، الناس بتثق أكتر في اللي بيعتذر بصدق ويعمل تغيير، وبتثق أقل في اللي بيكابر وينكر.",
                            "ولو اللي قدامك رافض يقبل اعتذارك دلوقتي، ده حقه. سيب له مساحة، وأثبت بالتغيير مش بالكلام. الثقة بترجع بالوقت والسلوك، مش بجملة حلوة.",
                            "ولو حسيت إنك بتعتذر على نفس الغلط كل شهر، ده مؤشر إن المشكلة مش في الموقف، دي في مهارة ناقصة محتاجة حد يساعدك تتعلمها.",
                            "ولو نفس الموقف بيرجع كل أسبوع، ده مش سوء حظ وده مش طبع. ده نمط محتاج شغل، وشغل مع مختص أسرع وأأمن من المحاولة لوحدك."
                        ),
                        bodyEn = listOf(
                            "The most important part of managing anger does not happen during the anger. It happens after, because what changes next time is what you learn afterwards.",
                            "Start a simple log: the situation, intensity from 1 to 10, the thoughts that went through your head, what your body did, what you did, and what would have helped. Two lines each is enough.",
                            "After a couple of weeks a pattern shows up: the same time, the same person, the same kind of words. That pattern is what you can plan for, not anger in general.",
                            "Then the repair. A useful apology talks about the action, not the feeling: I shouted at you yesterday, that is not acceptable, and I am sorry. It will not happen again and I am working on it.",
                            "Important: do not attach a but. I am sorry but you started it erases the whole apology. If you need to discuss what happened, do it later and calmly.",
                            "Ask the other person what they need: space, to talk, or something practical such as fixing what broke. Repair is not only words.",
                            "One question after every incident: what was I missing at that moment? Sleep? Space? Someone to listen? Help with something? The answers build a plan that prevents repeats instead of a lifetime of apologies.",
                            "An apology is not weakness. People trust those who apologise honestly and change, and trust less those who dig in and deny.",
                            "If the other person is not ready to accept your apology today, that is their right. Give them space and prove it with change, not words. Trust returns through time and behaviour.",
                            "If you find yourself apologising for the same thing every month, that is a sign the problem is not the situation but a missing skill that needs help to learn.",
                            "If the same situation returns every week, that is not bad luck and it is not your nature. It is a pattern that needs work, and work with a professional is faster and safer than trying alone."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: Mind, Understanding anger; NHS, Get help with anger."
                    )
                )
            ),
            GuideTopic(
                id = "anger_help",
                titleAr = "لما تحتاج مساعدة",
                titleEn = "When to get help",
                reads = listOf(
                    GuideRead(
                        id = "anger_help",
                        titleAr = "الغضب اللي محتاج مساعدة مختص",
                        titleEn = "When anger needs professional help",
                        minutes = 2,
                        bodyAr = listOf(
                            "فيه علامات واضحة بتقول إن الوقت جه تطلب مساعدة، ومش محتاج توصل لآخر الخط عشان تطلبها.",
                            "اطلب مساعدة لو الغضب بيأذي حد بالكلام أو بالفعل، أو بتكسر حاجات، أو بقى بيخوّف اللي حواليك، أو حسيت إنك قريب من إنك تأذي حد.",
                            "اطلبها كمان لو بقيت بتتجنب مواقف خوفًا من رد فعلك، أو بقت علاقاتك بتتكسر بنفس الطريقة كل مرة، أو بدأت تشرب أو تدخن أو تستخدم حاجة عشان تهدى.",
                            "واطلبها لو الغضب معاه مزاج واطي أو أرق أو قلق أو ذكريات صدمة. ساعتها الغضب غالبًا مش هو المشكلة الأصلية، هو عَرَض لحاجة تانية ليها علاج.",
                            "اللي بيتعمل في العلاج مش وعظ. بيتعلم مهارات: تعرف العلامات البدري، توقف قبل الرد، تعيد قراءة الأفكار، تحل المشكلة بدل ما تتخانق، وتصلّح اللي اتكسر. ده اسمه علاج سلوكي معرفي، وفيه منه برامج فردية ومجموعات دعم.",
                            "ومفيش دوا اسمه دوا للغضب بيتاخد لوحده. لو دكتور وصف دوا، ده بيكون لحالة تانية معاه زي اكتئاب أو قلق، وتحت متابعة.",
                            "فيه سؤال بيسأله ناس كتير: هل ده يعني إني مريض نفسي؟ لأ. مش كل حد بيغضب عنده اضطراب. التشخيص بيعمله مختص، ومش بيعتمد على موقف واحد ولا على كلمة من حد.",
                            "واللي بيحصل في التقييم إن المختص بيسأل عن المدة، وشدة المواقف، وأثرها على الشغل والعلاقات، وهل في أعراض تانية زي أرق أو مزاج واطي أو ذكريات صدمة. ده اللي بيحدد الخطة.",
                            "ولو إنت مش متأكد إذا كان اللي عندك محتاج مساعدة، جرب تكلم دكتور الأسرة الأول. سؤال واحد في العيادة أرخص وأسرع من سنين من إنكار أو خوف من التصنيف.",
                            "وافتكر: طلب المساعدة في الغضب مش بيتغير بيه حاجة في صورتك قدام الناس. اللي بيتغير إن اللي حواليك يبقوا مرتاحين معاك أكتر، وإنت تبقى مرتاح مع نفسك.",
                            "ولو خفت إنك هتأذي حد دلوقتي: ابعد عن الموقف، ابعد عن الحاجة اللي ممكن تستخدمها في الأذى، واتصل بحد تثق فيه أو برقم الطوارئ في بلدك. لو في طفل أو حد في خطر، متسيبهمش لوحدهم."
                        ),
                        bodyEn = listOf(
                            "There are clear signs that it is time to ask for help, and you do not have to reach the end of the line before asking.",
                            "Ask if anger is hurting someone with words or actions, if you are breaking things, if you are frightening the people around you, or if you have felt close to hurting someone.",
                            "Also ask if you are avoiding situations because of your own reactions, if your relationships keep breaking the same way, or if you have started drinking, smoking or using something to calm down.",
                            "And ask if the anger comes with low mood, insomnia, anxiety or trauma memories. Then anger is often not the original problem but a symptom of something treatable.",
                            "Treatment is not a lecture. It teaches skills: spotting early signs, pausing before responding, re-reading thoughts, solving problems instead of fighting, and repairing what broke. That is cognitive behavioural therapy, and it comes as individual programmes and support groups.",
                            "There is no stand-alone anger pill. If a doctor prescribes medication, it is for another condition such as depression or anxiety, and it is monitored.",
                            "Many people ask whether needing help means they are mentally ill. No. Not everyone who gets angry has a disorder. Diagnosis belongs to a professional and never rests on one incident or one person's opinion.",
                            "An assessment asks about duration, how intense the incidents are, their effect on work and relationships, and whether there are other symptoms such as insomnia, low mood or trauma memories. That is what shapes the plan.",
                            "If you are unsure whether you need help, start with your family doctor. One question in a clinic is cheaper and faster than years of denial or fear of a label.",
                            "Remember: getting help with anger does not change how people see you. It changes how comfortable they are around you, and how comfortable you are with yourself.",
                            "If you fear you will hurt someone right now: leave the situation, put distance between you and anything that could cause harm, and call someone you trust or your local emergency number. If a child or anyone else is at risk, do not leave them alone."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Understanding anger على موقع Mind، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: NHS, Get help with anger; Mind, Understanding anger; American Psychological Association, Control anger before it controls you."
                    )
                )
            )
        ),
        exercises = listOf(
            GuideExercise(
                key = "TIMEOUT_PLAN",
                titleAr = "خطة الوقت المستقطع",
                titleEn = "Your time-out plan",
                noteAr = "تكتب فيها علاماتك البدري، الجملة اللي تقولها، وفين تروح.",
                noteEn = "Write your early signs, the sentence you use, and where you go."
            ),
            GuideExercise(
                key = "ANGER_LOG",
                titleAr = "سجل الغضب",
                titleEn = "Anger log",
                noteAr = "موقف واحد في كل مرة، وشدة من ١٠، والأفكار واللي عملته.",
                noteEn = "One situation per entry, intensity out of 10, the thoughts and what you did."
            ),
            GuideExercise(
                key = "BREATHING",
                titleAr = "تنفس بطيء",
                titleEn = "Slow breathing",
                noteAr = "شهيق قصير وزفير أطول، دقيقتين.",
                noteEn = "A short inhale and a longer exhale, for two minutes."
            ),
            GuideExercise(
                key = "PMR",
                titleAr = "إرخاء العضلات",
                titleEn = "Muscle relaxation",
                noteAr = "شد وإرخاء من الرجلين للوش، بيهدي الجسم.",
                noteEn = "Tense and release from the feet up, to settle the body."
            ),
            GuideExercise(
                key = "WORRY_TIME",
                titleAr = "وقت التفكير",
                titleEn = "Worry time",
                noteAr = "تحدد وقت للتفكير بدل ما ييجي في نص الليل.",
                noteEn = "Give the thinking a fixed time instead of midnight."
            ),
            GuideExercise(
                key = "MOOD",
                titleAr = "تسجيل المزاج",
                titleEn = "Mood check-in",
                noteAr = "عشان تشوف الغضب مع المزاج والنوم على مدى أيام.",
                noteEn = "To see anger next to mood and sleep over days."
            )
        )
    )
}

object StressGuide {
    val section: GuideSection = GuideSection(
        id = "stress",
        titleAr = "إدارة الضغط",
        titleEn = "Stress management",
        introAr = "الضغط منين بييجي، وإيه اللي بيحصل في جسمك، وأدوات عملية تنزّله على المدى القصير والطويل. اقرا بالترتيب أو ابدأ من اللي يهمك.",
        introEn = "Where stress comes from, what it does in your body, and practical tools for the short and the long run. Read in order or start where you need.",
        topics = listOf(
            GuideTopic(
                id = "stress_understand",
                titleAr = "تفهم الضغط",
                titleEn = "Understanding stress",
                reads = listOf(
                    GuideRead(
                        id = "stress_what",
                        titleAr = "الضغط مش ضعف",
                        titleEn = "Stress is not weakness",
                        minutes = 2,
                        bodyAr = listOf(
                            "الضغط هو رد فعلك الجسمي والنفسي على موقف صعب. منظمة الصحة العالمية بتعرّفه كحالة قلق أو شد ذهني بسبب موقف صعب، وبتقول إنه رد فعل طبيعي بيدفعنا نواجه التحديات.",
                            "يعني الضغط مش عيب فيك، ومش دليل إنك مش قادر. كل الناس بتحس بيه، واللي بيفرق هو طريقة التعامل معاه.",
                            "ومش كل الضغط وحش. شوية ضغط بيخلّيك مركّز ومنجز: قبل امتحان، قبل تسليم شغل، قبل مقابلة. ده اسمه الضغط المفيد، وبينتهي لما الموقف يخلص.",
                            "المشكلة بتبدأ لما الضغط يبقى كتير أو مستمر. ساعتها الجسم بيفضل في حالة استنفار، وده اللي بيأثر على النوم والتركيز والمزاج والجسم.",
                            "وفيه حاجة مهمة: الضغط مش بيحصل بالنفس الشكل عند الكل. واحد بيتوتر وبيعلى صوته، وواحد بيسكت وبيعزل نفسه، وواحد بياكل كتير، وواحد بياكل قليل. مفيش صورة واحدة.",
                            "وعشان كده أول خطوة مش إنك تحارب الضغط، لكن إنك تعرف شكله عندك إنت. إمتى بيزيد؟ إيه أول علامة بتحس بيها؟ لو عرفت الإجابة، تقدر تتصرف بدري.",
                            "فيه فرق بين إنك تكون مشدود في موقف، وإنك تكون مشدود طول الوقت. الأول طبيعي وبينتهي، والتاني هو اللي بيستنزف.",
                            "وساعات الضغط بييجي من حاجات إيجابية كمان: جواز، مولود جديد، شغل جديد، انتقال بيت أحسن. حتى التغيير الحلو بيكلّف طاقة، وده مش تناقض.",
                            "وفيه ضغط اسمه الضغط اللي مفيش فيه حاجة: شغل قليل جدًا، أو فراغ طويل، أو إحساس إنك مش بتعمل حاجة مفيدة. ده ضغط حقيقي زي التاني، وناس كتير بتتفاجئ بيه.",
                            "واللي بيساعد إنك تسمي اللي بيحصل بدل ما تقول أنا مضغوط وخلاص. الاسم بيديك خريطة: ضغط شغل؟ فلوس؟ علاقة؟ صحة؟ كل واحد ليه طريق مختلف.",
                            "ولو الضغط بقى مستمر لدرجة إنه بيمنعك تنام أو تشتغل أو تتعامل مع الناس، ده مش وقت صبر زيادة، ده وقت كلام مع دكتور أو مختص."
                        ),
                        bodyEn = listOf(
                            "Stress is your body and mind responding to a difficult situation. The World Health Organization defines it as a state of worry or mental tension caused by a hard situation, and describes it as a natural human response that pushes us to face challenges.",
                            "So stress is not a defect and not proof that you cannot cope. Everyone has it, and what differs is how we handle it.",
                            "Not all stress is bad. A little of it sharpens focus and gets things done: before an exam, a deadline, an interview. That kind ends when the situation ends.",
                            "The trouble starts when stress is too much or too long. The body stays on alert, and that affects sleep, concentration, mood and physical health.",
                            "One important thing: stress does not look the same in everyone. Some get tense and loud, some go quiet and withdraw, some eat more, some eat less. There is no single picture.",
                            "That is why the first step is not fighting stress but knowing its shape in you. When does it rise? What is the first sign you feel? Once you can answer that, you can act early.",
                            "There is a difference between being tense in a situation and being tense all the time. The first is normal and ends; the second is what drains you.",
                            "Stress also comes from good things: a marriage, a new baby, a new job, a better move. Even welcome change costs energy, and that is not a contradiction.",
                            "There is stress with nothing in it too: too little work, long empty stretches, a sense of not doing anything useful. That is real stress, and many people are surprised by it.",
                            "What helps is naming what is happening instead of saying I am stressed and stopping there. The name gives you a map: work, money, relationship, health. Each has a different route.",
                            "If stress is constant enough to block sleep, work or being around people, this is not a moment for more patience. It is a moment to speak to a doctor or a professional."
                        ),
                        sourceAr = "المصدر: صفحة Stress على موقع منظمة الصحة العالمية (WHO)، وصفحة Get help with stress على موقع NHS.",
                        sourceEn = "Sources: World Health Organization, Stress; NHS, Get help with stress."
                    ),
                    GuideRead(
                        id = "stress_body",
                        titleAr = "إيه اللي بيحصل في جسمك تحت الضغط",
                        titleEn = "What stress does inside your body",
                        minutes = 2,
                        bodyAr = listOf(
                            "لما دماغك يحس بتحدي، بيطلع هرمونات زي الأدرينالين والكورتيزول. النتيجة إن القلب يدق أسرع، والعضلات تتشد، والنفس يسرع، والدماغ يبقى في حالة تأهب.",
                            "ده مفيد لوقت قصير. المشكلة إن الجسم مش بيفرق كتير بين ضغط حقيقي لمدة ساعة، وضغط شغل وفلوس مستمر لشهور. فبيفضل في نفس الحالة.",
                            "الجسم بيعبّر بطريقته: صداع ودوخة، شد في الرقبة والكتفين، وجع في المعدة أو مشاكل هضم، ألم في الصدر أو تسارع في القلب، ونوم متلخبط.",
                            "والدماغ كمان: صعوبة تركيز، نسيان، صعوبة في اتخاذ القرارات، إحساس إن كل حاجة فوق طاقتك، وتوتر مستمر.",
                            "والسلوك بيتغير: عصبية وسرعة انفعال، أكل كتير أو قليل، تدخين وشرب أكتر، تجنب ناس وأماكن، وابتعاد عن الحاجات اللي كانت بتفرحك.",
                            "الضغط المزمن مش مجرد إحساس. بيأثر على جهاز المناعة والهضم والقلب، وبيزوّد احتمال إن حد يقع في قلق أو اكتئاب، وده كلام المعهد الوطني للصحة النفسية في أمريكا ومنظمة الصحة العالمية.",
                            "فيه أعضاء بتشتكي بصوت واطي: المعدة، الأمعاء، الجلد، ودورة النوم. ناس كتير بتروح لدكتور بطن أو جلد وبيطلع السبب ضغط مستمر، وده مش معناه إن الوجع مش حقيقي. الوجع حقيقي، والسبب مختلف.",
                            "والكورتيزول المرتفع لفترة طويلة بيرفع سكر الدم وضغط الدم، وبيخلي الجسم يخزن دهون في البطن، وبيقلل كفاءة جهاز المناعة، فبتتعب أكتر.",
                            "عشان كده التعامل مع الضغط مش رفاهية. هو جزء من الصحة العامة زي الأكل والنوم والحركة، مش حاجة تعملها لما تبقى فاضي.",
                            "عشان كده مهم تفرّق: لو عندك ألم صدر أو ضيق نفس أو دوخة شديدة، اكشف الأول عند دكتور عشان تستبعد سبب طبي. وبعدها بس تتعامل معاه كضغط."
                        ),
                        bodyEn = listOf(
                            "When your brain senses a challenge, it releases hormones such as adrenaline and cortisol. Your heart beats faster, muscles tighten, breathing speeds up and your mind goes on alert.",
                            "That is useful for a short time. The problem is that the body does not really distinguish between an hour of real pressure and months of work and money stress, so it stays in the same state.",
                            "The body reports it: headaches and dizziness, tension in the neck and shoulders, stomach upset or digestion problems, chest pain or a racing heart, and disrupted sleep.",
                            "The mind reports it too: poor concentration, forgetfulness, hard decisions, a sense that everything is too much, constant worry.",
                            "Behaviour changes: irritability and snapping, eating too much or too little, more smoking and drinking, avoiding people and places, and dropping what used to be enjoyable.",
                            "Chronic stress is not just a feeling. It affects the immune, digestive and cardiovascular systems and raises the risk of anxiety and depression, as both the US National Institute of Mental Health and the World Health Organization describe.",
                            "Some organs complain quietly: the stomach, the gut, the skin, and sleep. Many people see a doctor for stomach or skin problems and find the cause is ongoing stress, which does not make the pain unreal. The pain is real, the cause is different.",
                            "Raised cortisol over a long period raises blood sugar and blood pressure, encourages fat storage around the waist and weakens immune function, so you get sick more often.",
                            "Which is why managing stress is not a luxury. It is part of general health, like food, sleep and movement, not something for when you have spare time.",
                            "Which is why it matters to separate things: chest pain, shortness of breath or severe dizziness deserve a doctor first, to rule out a medical cause. Only then treat it as stress."
                        ),
                        sourceAr = "المصدر: صفحة I'm So Stressed Out على موقع NIMH، وصفحة Stress symptoms على موقع Mayo Clinic، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: NIMH, I am So Stressed Out; Mayo Clinic, Stress symptoms; World Health Organization, Stress."
                    ),
                    GuideRead(
                        id = "stress_vs_anxiety",
                        titleAr = "الضغط ولا القلق؟ الفرق اللي بيفرق",
                        titleEn = "Stress or anxiety: the difference that matters",
                        minutes = 2,
                        bodyAr = listOf(
                            "الناس بتستخدم الكلمتين بالتبادل، لكن الفرق بينهم بيساعدك تعرف إنت محتاج إيه.",
                            "الضغط عادة بيرجع لسبب برّه: شغل كتير، امتحان، مشكلة فلوس، خناقة، مرض. وبيخف أو يروح لما الموقف يتحل أو تتعلم تتعامل معاه.",
                            "القلق أكتر من جوه: إحساس مستمر بالترقب والخوف، وبيقعد حتى لو مفيش خطر حالي. مش مربوط بموقف بذاته، وبيأثر على حياتك اليومية.",
                            "الاتنين بيتشاركوا في أعراض الجسم: توتر، صداع، شد عضلي، ضغط عالي، ونوم متلخبط. عشان كده صعب تفرق بينهم من الأعراض لوحدها.",
                            "الفكرة العملية: اسأل نفسك سؤالين. الأول: في سبب واضح برّه؟ التاني: لو السبب ده اتحل، هل الإحساس هيروح؟ لو الإجابة إن مفيش سبب واضح والإحساس مستمر، ده أقرب للقلق.",
                            "القلق المستمر مش ضعف، وليه علاج معروف. ولو سيبته من غير تعامل، ممكن يأثر على النوم والجسم ويزوّد احتمال الاكتئاب.",
                            "فيه علامة تانية بيفرقوا بيها: الضغط بيتحسن لما تاخد إجازة أو لما المشكلة تخلص. القلق بيستمر حتى وإنت في أجازة، وده اللي بيخلي الإجازة نفسها مش مريحة.",
                            "وممكن الاتنين يكونوا موجودين مع بعض: ضغط شغل مستمر يولّد قلق، والقلق يخليك تشيل همّ شغل أكتر. الدايرة دي بتتكسر لما تتعامل مع الاتنين، مش واحد بس.",
                            "ولو الإحساس بالقلق بقى بيصحى معاك من أول اليوم، أو بيمنعك تنام، أو بقى معاه خفقان وشد عضلي مستمر، ده يستحق تقييم من مختص. مش لازم تنتظر لحد ما يبقى أسوأ.",
                            "لو الإحساس مستمر معظم الأيام لمدة أسابيع، أو بيمنعك تخرج أو تشتغل أو تنام، اكلم دكتور أو مختص. التقييم مش هياخد وقت، وهيوفر عليك شهور من التخمين."
                        ),
                        bodyEn = listOf(
                            "People use the two words interchangeably, but the difference helps you know what you need.",
                            "Stress usually points to an outside cause: too much work, an exam, money trouble, an argument, illness. It eases or goes away when the situation resolves or you learn to handle it.",
                            "Anxiety is more internal: a persistent sense of apprehension and dread that stays even when there is no current threat. It is not tied to one situation and it interferes with daily life.",
                            "Both share body symptoms: tension, headaches, muscle tightness, high blood pressure, disrupted sleep. That is why symptoms alone do not tell them apart.",
                            "A practical approach: ask two questions. Is there a clear outside cause? If that cause were solved, would the feeling go? If there is no clear cause and the feeling persists, it looks more like anxiety.",
                            "Persistent anxiety is not weakness and it has well-known treatment. Left alone, it can affect sleep and the body and raise the risk of depression.",
                            "Another sign separates them: stress eases when you take leave or the problem resolves. Anxiety persists even on holiday, which is why the holiday itself stops feeling restful.",
                            "Both can be present at once: ongoing work stress creates anxiety, and anxiety makes you carry more of the work. The loop breaks when you deal with both, not one.",
                            "If anxiety wakes with you at the start of the day, blocks sleep, or comes with a racing heart and constant muscle tension, that deserves an assessment. Do not wait for it to get worse.",
                            "If the feeling is there most days for weeks, or it stops you going out, working or sleeping, speak to a doctor or a professional. An assessment takes little time and saves months of guessing."
                        ),
                        sourceAr = "المصدر: صفحة I'm So Stressed Out على موقع NIMH، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: NIMH, I am So Stressed Out; World Health Organization, Stress."
                    )
                )
            ),
            GuideTopic(
                id = "stress_sources",
                titleAr = "منين بييجي",
                titleEn = "Where it comes from",
                reads = listOf(
                    GuideRead(
                        id = "stress_sources",
                        titleAr = "مصادر الضغط في يومك",
                        titleEn = "Where your stress comes from",
                        minutes = 2,
                        bodyAr = listOf(
                            "الضغط مش دايمًا واضح. ساعات بتحس إنك مشدود من غير ما تعرف من إيه، والسبب إن في أكتر من مصدر شغال في نفس الوقت.",
                            "اقعد خمس دقايق واكتب. حاجات بتتكرر كل أسبوع وبتقلقك: فاتورة، موعد، زحمة، شغل. حاجات لمرة واحدة بس شغالة في دماغك: انتقال بيت، امتحان، قرار. وحاجات مستمرة: رعاية حد، مشكلة في الشغل، علاقة متعبة.",
                            "وبعد ما تكتب، اسأل عن كل حاجة سؤال واحد: دي في إيدي أغيرها، ولا مش في إيدي؟ لأن اللي في إيدك بيتحل، واللي مش في إيدك محتاج تغير تعاملك معاه بدل ما تحاول تغيره.",
                            "ناس كتير بتتفاجئ لما تكتب، بتلاقي إنها شايلة أكتر من اللي كانت فاكرة. ده في نفسه بيريح، لأنك بتبطل تحس إنك مش قادر من غير سبب واضح.",
                            "فيه كمان حاجات بتزوّد الحساسية: قلة نوم، جوع، كافيين كتير، وضغط متراكم من غير أي راحة. دي مش أسباب لوحدها، لكنها بتخلي أي سبب تاني أثقل.",
                            "ولو لقيت إن المصدر الأساسي حاجة كبيرة زي مشكلة فلوس أو مرض أو عنف في البيت، متحاولش تحملها لوحدك. اطلب مساعدة عملية، من حد قريب أو من جهة مختصة، وده مش ضعف.",
                            "فيه مصدر بيغيب عن الحساب: الأخبار. متابعة أخبار صعبة طول اليوم بتخلي جهاز الإنذار شغال، حتى لو مفيش حاجة جديدة في حياتك إنت.",
                            "وفيه مصدر تاني: الانتظار. انتظار رد، انتظار موافقة، انتظار نتيجة تحليل. الانتظار نفسه بيكلّف طاقة أكتر من كثير من المشاكل الواضحة.",
                            "طريقة عملية: خد ورقة وقسّمها كذا عمود — المصدر، هل في إيدي؟، أصغر خطوة النهاردة، ومين ممكن يساعد. العمود التالت هو اللي بيفرق، لأن اللي مش في إيدك مفيش له خطوة، وده بيفرّغ طاقة كان بيتحرق في التفكير.",
                            "ولو الضغط مستمر من شهور وبيأثر على يومك، اكلم مختص. التحليل مع حد مدرّب أسرع من التحليل لوحدك."
                        ),
                        bodyEn = listOf(
                            "Stress is not always obvious. Sometimes you feel wound up without knowing why, because more than one source is running at the same time.",
                            "Sit for five minutes and write. Things that repeat every week and worry you: a bill, an appointment, traffic, work. One-off things on your mind: moving, an exam, a decision. Ongoing things: caring for someone, a problem at work, a draining relationship.",
                            "Then ask one question about each: can I change this or not? What you can change gets solved; what you cannot needs a different way of carrying it rather than a fight to change it.",
                            "Many people are surprised when they write it down and find they are carrying more than they thought. That in itself helps, because the vague sense of not coping gets a name.",
                            "Some things raise your sensitivity: poor sleep, hunger, a lot of caffeine, and accumulated pressure with no rest. They are not the cause on their own, but they make any other cause heavier.",
                            "If the main source is something big such as money trouble, illness or violence at home, do not carry it alone. Ask for practical help from someone close or from a specialised service. That is not weakness.",
                            "One source goes uncounted: the news. Following hard news all day keeps the alarm on, even when nothing in your own life changed.",
                            "Another is waiting: waiting for a reply, an approval, a test result. Waiting itself costs more energy than many obvious problems.",
                            "A practical method: take a page and make columns for the source, whether it is in your hands, the smallest step today, and who could help. The third column is what matters, because what is not in your hands has no step, and that releases energy that was burning in thinking.",
                            "If stress has been continuous for months and affects your days, speak to a professional. Analysing it with someone trained is faster than doing it alone."
                        ),
                        sourceAr = "المصدر: صفحة Managing stress and building resilience على موقع Mind، وصفحة Get help with stress على موقع NHS.",
                        sourceEn = "Sources: Mind, Managing stress and building resilience; NHS, Get help with stress."
                    ),
                    GuideRead(
                        id = "stress_self",
                        titleAr = "الضغط اللي بتعمله لنفسك",
                        titleEn = "The stress you create for yourself",
                        minutes = 2,
                        bodyAr = listOf(
                            "فيه جزء من الضغط بييجي من بره، وجزء بيتولد من طريقة شغلك مع نفسك. الجزء التاني ده هو اللي تقدر تغيره أسرع.",
                            "أشهر مصدر: إنك تحط معايير مستحيلة. لازم كل حاجة تطلع كاملة، ولازم ترضي كل الناس، ولو حصل خطأ صغير يبقى اليوم اتخرب. المعايير دي بتخلي أي إنجاز يبقى مش كفاية.",
                            "مصدر تاني: إنك تقول أيوه لكل حاجة. كل طلب بياخد وقت، والوقت مش بيتزود. النتيجة إنك بتشتغل طول الوقت وبتحس إنك مش خلّصت حاجة.",
                            "مصدر تالت: المقارنة. إنستجرام والناس اللي بتشوف حياتهم على الشاشة مش حياتهم الحقيقية. المقارنة دي بتخليك تحس إنك متأخر دايمًا، وده ضغط مفيش له نهاية.",
                            "ومصدر رابع: إنك متطلبش مساعدة. ناس كتير بتعتبر طلب المساعدة فشل، فيفضلوا شايلين لوحدهم لحد ما يتعبوا.",
                            "جرب حاجتين: الأولى، حدد أهم ٣ حاجات في يومك، والباقي كماليات لو حصل. التانية، جرب تقول لأ مرة واحدة في الأسبوع على حاجة مش ضرورية، وشوف إن الدنيا مش هتقع.",
                            "فيه صوت داخلي بيلاحق ناس كتير: لازم تبقى أحسن. ده مش طموح، ده ضغط، والفرق إن الطموح بيبني واللازم دي بتفضل تقول إنك مش كفاية.",
                            "ومصدر خفي: إنك تشيل مسؤولية إحساس كل اللي حواليك. لو حد زعلان يبقى أنت السبب، ولو حد متضايق لازم تصلّحه. ده شغل ٢٤ ساعة ومفيش حد يقدر عليه.",
                            "جرب تمرين بسيط: في آخر اليوم، اكتب حاجتين عملتهم وحاجتين مش شغلك. الجزء التاني هو اللي بيفرّغ، لأنه بيرجّعلك الحدود اللي اتلغت من غير ما تلاحظ.",
                            "ولو لقيت إنك بتلوم نفسك على كل حاجة، وإن الإحساس بعدم الكفاية مستمر، ده ممكن يكون جزء من قلق أو مزاج واطي. اكلم مختص، متسيبها سنين."
                        ),
                        bodyEn = listOf(
                            "Part of stress comes from outside and part is generated by how you work with yourself. The second part is what you can change fastest.",
                            "The most common source: impossible standards. Everything must be perfect, everyone must be pleased, and one small mistake ruins the day. Those standards make any achievement feel insufficient.",
                            "Another: saying yes to everything. Every request takes time, and time does not expand. You end up working constantly and feeling you finished nothing.",
                            "Another: comparison. The lives people show on a screen are not their real lives. Comparing makes you permanently behind, and that is stress with no end.",
                            "And another: never asking for help. Many people treat asking as failure, so they carry everything alone until they break.",
                            "Try two things: first, name the three things that matter most today and treat the rest as optional. Second, say no once a week to something unnecessary and watch the world not collapse.",
                            "An inner voice chases many people: you must be better. That is not ambition, it is pressure. Ambition builds; must keeps telling you that you are not enough.",
                            "A hidden source: carrying responsibility for how everyone around you feels. If someone is upset, you must be the cause; if someone is low, you must fix it. That is a 24-hour job nobody can do.",
                            "Try a simple exercise: at the end of the day, write two things you did and two things that are not yours to carry. The second part is what releases you, because it restores boundaries you lost without noticing.",
                            "If you blame yourself for everything and the feeling of not being good enough never leaves, that can be part of anxiety or low mood. Speak to a professional instead of carrying it for years."
                        ),
                        sourceAr = "المصدر: صفحة Managing stress and building resilience على موقع Mind، وصفحة Stress symptoms على موقع Mayo Clinic.",
                        sourceEn = "Sources: Mind, Managing stress and building resilience; Mayo Clinic, Stress symptoms."
                    )
                )
            ),
            GuideTopic(
                id = "stress_tools",
                titleAr = "تهدي وتنظم",
                titleEn = "Calming and organising",
                reads = listOf(
                    GuideRead(
                        id = "stress_fast_relief",
                        titleAr = "أسرع مخرج: نفس وحركة",
                        titleEn = "The fastest way out: breath and movement",
                        minutes = 2,
                        bodyAr = listOf(
                            "لما الضغط يعلّي، الجسم بيدخل حالة استنفار. أسرع طريقة تنزّله مش التفكير، لكن الجسم نفسه.",
                            "النفس أول حاجة: شهيق بطيء من الأنف، وزفير أطول من الفم. جرب ٤ ثواني شهيق و٦ زفير، لمدة دقيقتين. الزفير الأطول هو اللي بيهدي الجهاز العصبي.",
                            "الحركة تاني حاجة: المشي السريع ١٠ لـ ٢٠ دقيقة بيصرف طاقة التوتر، وبيحسّن المزاج. مش لازم جيم. طلوع سلم، أو مشي في الشارع، أو حتى ترتيب البيت بحركة مستمرة.",
                            "وفيه حاجات صغيرة بتفرق في اللحظة: ماية باردة على الوش، أو دش، أو غسل الإيدين بماي بارد. تغيير حرارة الجسم بيرجّع الجهاز العصبي لمستوى أهدى.",
                            "وفيه حاجات بتضحك: سمع أغنية، أو اتكلم مع حد بيضحكك، أو اخرج ١٠ دقايق من المكان اللي فيه الضغط.",
                            "واحترس من الحاجات اللي بتحس إنها مريحة وهي بتزوّد المشكلة: ساعات على الموبايل، تدخين، شرب، أو أكل كتير. مايو كلينك بتفرّق بين حاجة بتخليك تتحرك وحاجة بتخليك تقعد، والتانية بترفع الضغط على المدى الطويل.",
                            "فيه قاعدة اسمها دقيقتين: أي حاجة هادية تعملها لمدة دقيقتين بتبدأ تغيّر حالة الجسم، حتى لو مش حاسس بفرق في أول ٣٠ ثانية. المشكلة إننا بنستنى الإحساس الحلو قبل ما نكمل، وده بيخلي التمرين يتوقف بدري.",
                            "ولو إنت في مكان فيه ناس ومش قادر تخرج، فيه حاجات مش باينة: نفس بطيء من الأنف، شد وإرخاء عضلات اليد تحت المكتب، أو عد تنازلي من ١٠ لـ ١.",
                            "والحركة مش لازم تكون رياضة. أي حاجة بتخلي جسمك يشتغل ١٠ دقايق بتحسّن الحالة: ترتيب، مشي، طلوع سلم، أو حتى وقوف بدل قعدة طويلة.",
                            "ولو حتى بعد التهدئة جسمك فاضل مشدود ومش قادر يرتاح، وده مستمر، اكلم دكتور. ممكن يكون في سبب طبي أو حالة قلق محتاجة علاج."
                        ),
                        bodyEn = listOf(
                            "When stress rises, the body goes into alert. The fastest way down is not thinking, it is the body itself.",
                            "Breathing first: slow in through the nose, longer out through the mouth. Four seconds in, six out, for two minutes. The longer exhale settles the nervous system.",
                            "Movement second: a brisk 10 to 20 minute walk burns the tension and lifts mood. No gym needed. Stairs, a walk outside, even active tidying.",
                            "Small things work in the moment too: cold water on the face, a shower, cold water on the hands. Changing body temperature brings the nervous system down a level.",
                            "And things that make you laugh: music, a call with someone funny, ten minutes out of the place where the pressure is.",
                            "Watch out for what feels soothing and makes it worse: hours on the phone, smoking, drinking, overeating. Mayo Clinic draws the line between active coping and idle coping, and the idle kind raises stress over time.",
                            "There is a two-minute rule: any calming action done for two minutes starts changing your body state, even if the first thirty seconds feel like nothing. The trap is waiting to feel good before continuing, which stops the exercise early.",
                            "If you are in a room full of people and cannot leave, there are invisible options: slow nasal breathing, clenching and releasing your hands under the desk, or counting down from ten to one.",
                            "Movement does not have to be sport. Anything that keeps your body working for ten minutes improves the state: tidying, walking, stairs, or even standing up instead of a long sit.",
                            "If your body stays braced and unable to settle even after calming, and it is ongoing, see a doctor. There may be a medical cause or an anxiety condition that needs treatment."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Stress symptoms على موقع Mayo Clinic.",
                        sourceEn = "Sources: NHS, Get help with stress; Mayo Clinic, Stress symptoms."
                    ),
                    GuideRead(
                        id = "stress_one_step",
                        titleAr = "خطوة واحدة: لما كل حاجة بتبان كتير",
                        titleEn = "One step: when everything feels like too much",
                        minutes = 2,
                        bodyAr = listOf(
                            "إحساس إن كل حاجة فوق طاقتك مش دايمًا معناه إن الشغل كتير فعلاً. ساعات معناه إنك شايفه كله مرة واحدة، من غير ترتيب.",
                            "أول خطوة: اكتب كل حاجة في دماغك على ورق. مش عشان تخلصها، عشان تخرجها من راسك وتشوفها. الدماغ بيحتفظ بالحاجات المفتوحة وبيعيدها كل شوية، والورق بيقفل الدايرة دي.",
                            "تاني خطوة: اختار حاجة واحدة بس للدلوقتي. مش أهم حاجة في الدنيا، أهم حاجة تقدر تعملها في النص ساعة الجاية.",
                            "تالت خطوة: فكّكها. لو المهمة اسمها رتب البيت، حولها لـ افتح الدولاب واطلع الهدوم اللي مش بلبسها. المهمة الكبيرة بتوقف، والمهمة الصغيرة بتبدأ.",
                            "رابع خطوة: وقت محدد. ٢٠ دقيقة شغل وبعدها ٥ دقايق راحة. الجسم بيتحمل أحسن لما يعرف إن فيه نهاية قريبة.",
                            "وخامس خطوة: متحاولش تعمل كل حاجة في نفس الوقت. ده كلام NHS حرفيًا: متحاولش تعمل كل حاجة مرة واحدة، حط أهداف صغيرة تقدر تحققها.",
                            "فيه حاجة بتوقف الناس: إنهم يستنوا المزاج المناسب عشان يبدأوا. المزاج مش بييجي الأول، بييجي بعد أول خمس دقايق شغل. عشان كده القاعدة: ابدأ خمس دقايق بس، وبعدها قرر تكمل ولا لأ.",
                            "وفيه خطأ شائع: إنك تحط خطة كاملة لليوم، وبعد أول تعطيل الخطة كلها تنهار، فتحس إن اليوم اتخرب. أنسب: ثلاث أولويات، والباقي لو حصل. لو خلصت الأولوية التانية خلاص، اليوم ده ناجح.",
                            "ولو المهمة كبيرة ومخيفاك، قسمها لدرجة إنها تبان سخيفة. افتح الملف. اكتب العنوان. أول خطوة صغيرة جدًا هي اللي بتكسر الجمود.",
                            "ولو حتى الخطوة الصغيرة بتبان مستحيلة، وده مستمر مع إحساس بإن مفيش فايدة، ده ممكن يكون مزاج واطي أو قلق محتاج مساعدة. اكلم مختص بدل ما تلوم نفسك على إنك مش منجز."
                        ),
                        bodyEn = listOf(
                            "Feeling that everything is too much does not always mean there is too much work. Sometimes it means you are looking at all of it at once, unsorted.",
                            "First step: write everything in your head on paper. Not to finish it, but to get it out of your head and look at it. The mind keeps open loops and replays them; paper closes the loop.",
                            "Second: choose one thing for now. Not the most important thing in the world, the most doable thing in the next half hour.",
                            "Third: break it down. If the task is tidy the house, turn it into open the cupboard and take out the clothes I do not wear. Big tasks stall, small tasks start.",
                            "Fourth: set a limit. Twenty minutes of work, then five minutes off. The body copes better when it knows an end is near.",
                            "Fifth: do not try to do everything at once. That is the NHS wording: do not try to do everything at once, set small targets you can achieve.",
                            "One thing stops people: waiting for the right mood to start. The mood does not come first, it comes after five minutes of work. So the rule is: start for five minutes, then decide whether to continue.",
                            "A common mistake: planning the whole day, then the first interruption collapses the plan and the day feels ruined. Better: three priorities, the rest if possible. Finish the second and the day was a success.",
                            "If a task is big and frightening, break it until it sounds silly. Open the file. Write the title. A very small first step is what breaks the freeze.",
                            "If even the small step feels impossible, and it lasts while you feel there is no point, that can be low mood or anxiety that needs help. Speak to a professional instead of blaming yourself for not finishing."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Managing stress and building resilience على موقع Mind.",
                        sourceEn = "Sources: NHS, Get help with stress; Mind, Managing stress and building resilience."
                    )
                )
            ),
            GuideTopic(
                id = "stress_long",
                titleAr = "على المدى الطويل",
                titleEn = "The long game",
                reads = listOf(
                    GuideRead(
                        id = "stress_basics",
                        titleAr = "النوم والحركة والأكل: الأساس اللي بيتنسي",
                        titleEn = "Sleep, movement and food: the basics people skip",
                        minutes = 2,
                        bodyAr = listOf(
                            "لما نتكلم عن الضغط، الناس بتدور على تمرين سحري. الحقيقة إن الأساسيات بتعمل أكتر من أي حاجة: نوم، حركة، أكل.",
                            "النوم: وقت ثابت للنوم والصحو، أوضة مظلمة وهادية، وموبايل بره السرير. قلة النوم بتزوّد الكورتيزول وبتقلل التحكم في الانفعال، فبتدخل اليوم أصلاً مشدود.",
                            "الحركة: منظمة الصحة العالمية بتوصي البالغين بـ ١٥٠ لـ ٣٠٠ دقيقة نشاط متوسط في الأسبوع، يعني مشي سريع نص ساعة ٥ أيام. مش لازم رياضة عنيفة. المشي بيفرق في المزاج والضغط والنوم.",
                            "الأكل: وجبات منتظمة، وبروتين وخضار، وتقليل الكافيين بعد العصر، وتقليل السكر السريع اللي بيخلي الطاقة تطلع وتنزل. الجوع نفسه ضغط على الجسم.",
                            "الراحة: حدد وقت مش فيه شغل ولا موبايل. نص ساعة في اليوم كفاية، بشرط تكون فعلًا راحة مش تمرير فيديوهات.",
                            "مايو كلينك بتقول حاجة مهمة: الأنشطة اللي بتحركك بتحسّن الضغط، والأنشطة اللي بتقعّدك ساعات ممكن تحس إنها مريحة لكنها بترفع الضغط على المدى الطويل. يعني اتلفت حواليك واختار حاجة فيها حركة.",
                            "فيه حاجة مهمة عن النوم: السرير للنوم بس. لو بقت تشتغل عليه أو تتفرج على الموبايل ساعات، دماغك بيبطّل يربطه بالنوم، وده بيخلي النوم أصعب.",
                            "ولو بتصحى في نص الليل وتفضل في السرير تحاول، أقوم ١٥ دقيقة واقعد في مكان هادي بضو واطي، وبعدها ارجع. المحاولة المستمرة في السرير بتعلّم جسمك إن السرير مكان للقلق.",
                            "والكافيين بيقعد في الجسم ساعات طويلة. لو بتشرب قهوة بعد العصر وبتصحى في الليل، جرب توقفها بعد الظهر أسبوع وشوف الفرق.",
                            "ولو نومك مش منتظم من شهور، أو بتصحى تعبان كل يوم، اكلم دكتور. الأرق ليه علاج، وعلاجه مش بالضرورة دوا."
                        ),
                        bodyEn = listOf(
                            "When we talk about stress, people look for a magic exercise. The basics do more than anything else: sleep, movement, food.",
                            "Sleep: a steady bedtime and wake time, a dark quiet room, phone out of the bed. Poor sleep raises cortisol and lowers emotional control, so you start the day already braced.",
                            "Movement: the World Health Organization recommends adults get 150 to 300 minutes of moderate activity a week, which is a brisk half-hour walk five days. Nothing extreme is required. Walking changes mood, stress and sleep.",
                            "Food: regular meals, protein and vegetables, less caffeine after the afternoon, less fast sugar that spikes and crashes your energy. Hunger itself is stress on the body.",
                            "Rest: set a time with no work and no phone. Half an hour a day is enough, as long as it is real rest and not scrolling.",
                            "Mayo Clinic makes one point clearly: activities that get you moving improve stress, while activities that keep you sitting may feel relaxing but raise stress over time. So pick something with movement in it.",
                            "One important sleep rule: the bed is for sleep. If you work or scroll there for hours, your brain stops linking it to sleep and sleep gets harder.",
                            "If you wake at night and stay in bed trying, get up for fifteen minutes and sit somewhere calm in low light, then return. Straining in bed teaches your body that the bed is where worry happens.",
                            "Caffeine stays in the body for many hours. If you drink coffee after the afternoon and wake at night, try stopping by midday for a week and see the difference.",
                            "If your sleep has been irregular for months, or you wake up tired every day, see a doctor. Insomnia has treatment and it is not necessarily medication."
                        ),
                        sourceAr = "المصدر: صفحة Stress symptoms على موقع Mayo Clinic، وتوصيات النشاط البدني على موقع منظمة الصحة العالمية، وصفحة Get help with stress على موقع NHS.",
                        sourceEn = "Sources: Mayo Clinic, Stress symptoms; World Health Organization physical activity recommendations; NHS, Get help with stress."
                    ),
                    GuideRead(
                        id = "stress_talk_help",
                        titleAr = "الكلام مع حد وطلب المساعدة",
                        titleEn = "Talking to someone and asking for help",
                        minutes = 2,
                        bodyAr = listOf(
                            "الكلام مش رفاهية. لما تحكي اللي جواك لحد بيسمع، الضغط بينزل، وبتشوف الموضوع من زاوية تانية. NHS بتحط الكلام مع صاحب أو حد من العيلة أو دكتور في أول الحاجات اللي بتساعد.",
                            "مش لازم تكون عندك مشكلة كبيرة عشان تتكلم. ممكن تقول: أنا مشدود الفترة دي ومحتاج أتكلم شوية. جملة بسيطة زي دي بتفتح الباب.",
                            "ولو مش عارف تحكي لمين، فيه بدائل: خط دعم نفسي في بلدك، مجموعات دعم، أو دكتور الأسرة. في مصر فيه الخط الساخن للأمانة العامة للصحة النفسية، وأي مستشفى نفسي بيستقبل حالات.",
                            "وفيه حاجة اسمها دعم الأقران: ناس عدّوا بتجربة مشابهة بيتكلموا مع بعض. مش علاج، لكنه بيكسر الإحساس إنك لوحدك.",
                            "واطلب مساعدة عملية كمان، مش بس كلام: حد يساعدك في مهمة، حد ياخد منك حاجة، أو ترتيب بسيط في البيت بيوفر طاقة.",
                            "متى تروح لمختص؟ لو الضغط مستمر أسابيع، أو بيمنعك تنام أو تشتغل، أو معاه مزاج واطي أو قلق، أو بيدفعك للشرب أو للعزلة. ومتستناش لحد ما توصل لآخر طاقتك.",
                            "وفيه سؤال بيتكرر: أقول لمين؟ لو المشكلة في البيت، متحكيهاش لحد في نفس البيت. اختار حد برّه الموقف، أو مختص. الكلام مع حد برّه بيحفظ العلاقة بدل ما يوسّخها.",
                            "ولو إنت راجل في مجتمع بيقول إن الرجالة مبتشتكيش، اعرف إن الكلام مش شكوى. الكلام تنظيم للي جواك، وطلب مساعدة مش نقص. الأبحاث كلها بتقول إن الدعم الاجتماعي بيقلل الضغط، وده مش كلام تحفيزي.",
                            "ولو خايف تحكي لحد قريب، ابدأ بمختص. مفيش حكم، ومفيش كلام بيطلع بره الغرفة، والمختص سامع مواقف أصعب من اللي إنت فاكره.",
                            "ولو حسيت إن مفيش أمل خالص أو إنك بتفكر تأذي نفسك، ده طوارئ. اتصل بحد قريب منك أو برقم الطوارئ في بلدك على طول، ومتسيبش نفسك لوحدك."
                        ),
                        bodyEn = listOf(
                            "Talking is not a luxury. Saying what you are carrying to someone who listens lowers the stress and shows you the situation from another angle. NHS lists talking to a friend, family member or doctor among the first things that help.",
                            "You do not need a big problem to talk. You can say: I have been wound up lately and I need to talk for a bit. A simple line like that opens the door.",
                            "If you do not know who to tell, there are alternatives: a mental health helpline in your country, support groups, or your family doctor. In Egypt the General Secretariat of Mental Health runs a hotline, and public psychiatric hospitals accept walk-ins.",
                            "There is also peer support: people who have been through something similar talking to each other. It is not treatment, but it breaks the feeling of being alone.",
                            "Ask for practical help too, not only words: someone to help with a task, someone to take something off your plate, or a small change at home that saves energy.",
                            "When to see a professional: if stress lasts for weeks, blocks sleep or work, comes with low mood or anxiety, or pushes you toward drinking or isolation. Do not wait until you are at your last ounce.",
                            "A question repeats: who do I tell? If the problem is at home, do not tell someone in the same house. Choose someone outside the situation, or a professional. Talking outside protects the relationship instead of staining it.",
                            "If you are a man in a culture that says men do not complain, know that talking is not complaining. It is organising what is inside you, and asking for help is not a deficiency. The evidence is consistent that social support lowers stress.",
                            "If you are afraid to tell someone close, start with a professional. There is no judgement, nothing leaves the room, and they have heard harder situations than the one you think is too much.",
                            "If you feel there is no hope at all or you are thinking of harming yourself, that is an emergency. Call someone close or your local emergency number now, and do not stay alone."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Managing stress and building resilience على موقع Mind، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: NHS, Get help with stress; Mind, Managing stress and building resilience; World Health Organization, Stress."
                    )
                )
            )
        ),
        exercises = listOf(
            GuideExercise(
                key = "BREATHING",
                titleAr = "تنفس بطيء",
                titleEn = "Slow breathing",
                noteAr = "أسرع حاجة تنزّل استنفار الجسم.",
                noteEn = "The fastest way to bring the body down."
            ),
            GuideExercise(
                key = "PMR",
                titleAr = "إرخاء العضلات",
                titleEn = "Muscle relaxation",
                noteAr = "لما الجسم يبقى مشدود ومش عارف يرتاح.",
                noteEn = "When the body stays braced and cannot settle."
            ),
            GuideExercise(
                key = "WORRY_TIME",
                titleAr = "وقت التفكير",
                titleEn = "Worry time",
                noteAr = "تفكير منظم بدل ما يلف في دماغك طول اليوم.",
                noteEn = "Structured thinking instead of circling all day."
            ),
            GuideExercise(
                key = "ACTIVATION",
                titleAr = "خطوة صغيرة",
                titleEn = "One small step",
                noteAr = "مهمة بسيطة بتحركك، عشان تكسر الإحساس بالعجز.",
                noteEn = "A small task that moves you, to break the stuck feeling."
            ),
            GuideExercise(
                key = "GRATITUDE",
                titleAr = "امتنان",
                titleEn = "Gratitude",
                noteAr = "تلات حاجات حصلت النهاردة، مهما كانت صغيرة.",
                noteEn = "Three things from today, however small."
            ),
            GuideExercise(
                key = "MOOD",
                titleAr = "تسجيل المزاج",
                titleEn = "Mood check-in",
                noteAr = "عشان تشوف الضغط مع النوم والمزاج.",
                noteEn = "To see stress next to sleep and mood."
            )
        )
    )
}


object GuidesCatalog {

    val all: List<GuideSection> = listOf(AngerGuide.section, StressGuide.section)

    fun section(id: String?): GuideSection? = all.firstOrNull { it.id == id }

    fun read(sectionId: String?, readId: String?): GuideRead? =
        section(sectionId)?.reads?.firstOrNull { it.id == readId }
}
