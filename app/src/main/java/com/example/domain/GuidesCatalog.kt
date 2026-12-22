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
    val summaryAr: List<String> = emptyList(),
    val summaryEn: List<String> = emptyList(),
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
                        minutes = 3,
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
                            "فيه تمرين بسيط بيساعدك تعرف إحساسك قبل ما يتحول لفعل: في آخر كل يوم، اكتب موقف واحد ولّعك، وكام كانت شدته من ١٠، واللي عملته. مش مطلوب تحليل ولا حكم، مطلوب بس تسجيل. بعد أسبوع هتلاقي إن أغلب المواقف بتقع في نفس التوقيت أو مع نفس النوع من الناس، وده أول ما تحتاج تعرفه.",
                            "وخد بالك من الفرق بين الغضب والإحباط. الإحباط بييجي لما حاجة تتعطل، وغالبًا بيخف لما تتحل. الغضب بييجي لما تحس إن في ظلم أو إهانة، وده بيقعد أطول لأنه بيلمس قيمتك. لو عرفت أي واحد فيهم، تعرف تتعامل إزاي: الإحباط محتاج حل عملي، والغضب محتاج كلام عن الحد اللي اتعدى.",
                            "ولو حد قالك إنك عصبي، ده مش تشخيص ولا حكم على شخصيتك. ده وصف لسلوك ظاهر، والسلوك بيتغير. اللي مش بيتغير هو إنك تحتاج تعرف إشاراتك، وده شغل تقدر تبدأه النهاردة.",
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
                            "A simple exercise helps you know the feeling before it becomes an act: at the end of each day, write one situation that set you off, how intense it was out of ten, and what you did. No analysis and no judgement, just recording. After a week you will see that most incidents fall at the same time or with the same kind of person, and that is the first thing to know.",
                            "Note the difference between anger and frustration. Frustration comes when something is blocked, and usually eases when it is solved. Anger comes when you feel wronged or humiliated, and it stays longer because it touches your worth. Knowing which one you have tells you what to do: frustration needs a practical fix, anger needs a conversation about the line that was crossed.",
                            "And if someone calls you short-tempered, that is not a diagnosis or a verdict on your character. It is a description of visible behaviour, and behaviour changes. What does not change is that you need to know your own signals, and that work can start today.",
                            "If anger is hurting someone with words or actions, or frightening the people around you, that is not a self-improvement moment, that is a moment for professional help. The end of this section covers that."
                        ),
                        summaryAr = listOf(
                            "الغضب إحساس طبيعي بيقولك في حاجة محتاجة تتغير.",
                            "المشكلة في الشدة والتكرار والأذى، مش في الإحساس نفسه.",
                            "الإحساس مش باختيارك، واللي بتعمله بعده فيه اختيار."
                        ),
                        summaryEn = listOf(
                            "Anger is a normal feeling telling you something needs to change.",
                            "The problem is intensity, frequency and harm, not the feeling.",
                            "The feeling is not chosen; what you do next is."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Understanding anger على موقع Mind.",
                        sourceEn = "Sources: NHS, Get help with anger; Mind, Understanding anger."
                    ),
                    GuideRead(
                        id = "anger_body",
                        titleAr = "إيه اللي بيحصل في جسمك وقت الغضب",
                        titleEn = "What happens in your body when you get angry",
                        minutes = 3,
                        bodyAr = listOf(
                            "في ثواني، جسمك بيعمل حاجات كتير مرة واحدة: القلب يدق أسرع، ضغط الدم يطلع، العضلات تتشد، النفس يبقى أسرع وأقصر، وإيدك ممكن تتقفل من غير ما تقرر. ده مش ضعف، ده نظام قديم في الجسم شغال من غير استئذان.",
                            "ده رد فعل اسمه القتال أو الهروب. جسمك بيطلع هرمونات زي الأدرينالين والنورأدرينالين، وبيحوّل الدم والعزم على العضلات، وبيبطّأ الهضم. ده كان مفيد جدًا وقت ما الخطر كان حيوان في الشارع، لكنه مش مفيد في خناقة على رسالة واتساب.",
                            "خلينا نشوف مثال. حد قاطعك في اجتماع. في ثانية، وشك سخن، فكك اتقفل، وصوتك على قبل ما تفكر. لو مش عارف العلامات دي، هتلاقي نفسك بتزعق وبعدها مش فاكر إزاي بدأت. لو عارفها، هتلاقي فرصة تانية: تقف ثانية، تتنفس، وتختار.",
                            "العلامات البدري عند ناس كتير: الفك بيتقفل، الإيدين بتتقفل، إحساس سخونة في الوش، الصوت بيعلى، النفس بيتحشر، وإحساس إن الأوضة ضاقت وإنك مش سامع غير نفسك. في ناس بتحس كمان بغثيان أو رجفة في الإيد أو شد في الرقبة.",
                            "وفيه تفصيلة عملية بتفرق: مدة الهجمة. الإحساس القوي مش بيفضل ساعة، غالبًا بيوصل لقمة في أول دقيقة أو دقيقتين وبعدها ينزل. لو عرفت ده، بتقدر تقول لنفسك وإنت في القمة: دي القمة، وهتنزل. الجملة دي لوحدها بتقلل الخوف من الإحساس، والخوف هو اللي بيطوّل الهجمة.",
                            "وفيه حاجة تانية: الجسم بيتعلم من التكرار. لو كل مرة بتغضب فيها بتعمل نفس الحاجة (زعيق، خروج، تكسير)، دماغك بيسجل إن ده هو الحل. ولو كل مرة عملت حاجة تانية (نفس، مسافة، جملة)، بتبدأ تسجل مسار جديد. المسار الجديد مش بيمسح القديم، لكنه بيبقى متاح أكتر مع الوقت.",
                            "مهم تعرف إن الجسم بيرجع لطبيعته بعد الغضب، لكن ببطء. بعد ما الموقف يخلص، ممكن تفضل مشدود ساعة، وممكن تحس بتعب أو رجفة أو صداع. ده طبيعي ومش علامة مرض، لكنه تفسير إنك بعد الخناقة بتحس إنك مستنزف.",
                            "وفيه حاجة اسمها الاستنفار المتراكم: لو بتغضب كتير في اليوم، جسمك بيبقى شبه دايمًا في نص الحالة دي، فبتنام وحش، وبتتعب بسرعة، وبتلاقي نفسك متوتر من غير سبب واضح. الناس ساعتها بتقول عليك عصبي، والحقيقة إن جسمك مش لاقي وقت ينزل فيه.",
                            "عشان كده تمارين التهدئة مش رفاهية. هي بتعلّم جسمك يرجع بسرعة أكبر من الحالة دي، وكل مرة تعملها وإنت غضبان بتقوّي المسار ده زي أي عضلة. والأفضل إنك تتعلمها وإنت هادي، لأن أول مرة تجربها في نص خناقة مش هتنجح.",
                            "وخد بالك من حاجة تستحق الانتباه: مش كل تسارع قلب أو ألم صدر سببه غضب. لو عندك ألم في الصدر، أو ضيق نفس شديد، أو دوخة مع عرق، أو ضربات قلب غير منتظمة، دي علامات محتاجة دكتور فورًا، مش تمارين تهدئة. الفرق بين الاتنين مهم، وحدود الجسم مش مكان للتجربة.",
                            "ولو علامات الغضب في جسمك بتحصل كتير وبتبقى شديدة لدرجة إنك بتخاف منها، اكلم دكتور أو مختص. ممكن يكون جزء من قلق أو من حالة تانية ليها علاج، ومش لازم تعيش مستني المرة الجاية.",
                            "وأخيرًا: علاماتك البدري هي أهم معلومة في الموضوع كله. اكتبها في خطة الوقت المستقطع، ولما تحس بواحدة منها، اعتبرها جرس إنذار مش إشارة ترد. الجرس بيقولك قف، مش بيقولك كمّل."
                        ),
                        bodyEn = listOf(
                            "In seconds your body does many things at once: the heart speeds up, blood pressure rises, muscles tighten, breathing gets faster and shallower, and your hands may clench before you decide anything. That is not weakness, it is an old system running without asking permission.",
                            "This is the fight-or-flight response. Your body releases adrenaline and noradrenaline, shifts blood and oxygen to the muscles and slows digestion. That was useful when the danger was an animal in the street; it is not useful in an argument over a message.",
                            "An example: someone cuts you off in a meeting. In a second your face is hot, your jaw is set and your voice is up before you think. Without knowing the signs you find yourself shouting and then not remembering how it started. Knowing them gives you a second chance: stop for a second, breathe, choose.",
                            "Common early signs: a clenched jaw, clenched hands, heat in the face, a rising voice, tight breathing, the room feeling smaller and hearing only yourself. Some people also feel nausea, shaky hands or a tight neck.",
                            "A practical detail matters: duration. The strong feeling does not last an hour; it usually peaks in the first minute or two and then falls. Knowing that lets you say at the peak: this is the peak, it is coming down. That sentence alone reduces the fear of the sensation, and fear is what stretches the episode.",
                            "The body also learns by repetition. If every time you get angry you do the same thing (shouting, leaving, breaking), your brain records that as the solution. If each time you do something else (breathing, distance, a sentence), you start recording a new path. The new path does not erase the old one, but it becomes more available with time.",
                            "Your body does return to normal afterwards, but slowly. You may stay tense for an hour and feel tired, shaky or headachy. That is normal rather than illness, and it explains why you feel drained after an argument.",
                            "There is also accumulated arousal: if you get angry many times a day, your body sits half in that state, so you sleep badly, tire quickly and feel tense for no clear reason. People call you irritable; the truth is your body never gets time to come down.",
                            "Which is why calming exercises are not a luxury. They teach your body to come down faster, and every time you use one while angry you strengthen that path like a muscle. Learn them while calm, because the first attempt mid-argument will not work.",
                            "One thing deserves attention: not every racing heart or chest pain is anger. Chest pain, severe shortness of breath, dizziness with sweating, or an irregular heartbeat need a doctor immediately, not a calming exercise. The difference matters, and the body is not a place for experiments.",
                            "And if these body signs come often and frighten you, speak to a doctor or a professional. They can be part of anxiety or another condition that has treatment, and you do not have to wait for the next time.",
                            "Finally: your early signs are the most important information here. Write them into the time-out plan, and when you feel one, treat it as an alarm rather than an instruction. The alarm says stop, not continue."
                        ),
                        summaryAr = listOf(
                            "جسمك بيستنفر في ثواني: قلب أسرع، عضلات مشدودة، نفس قصير.",
                            "ده رد فعل قديم للخطر، وبيحصل قبل ما دماغك تقرر.",
                            "أول ما تلاحظ العلامات دي، دي إشارة تقف مش إشارة ترد."
                        ),
                        summaryEn = listOf(
                            "Your body goes on alert in seconds: faster heart, tight muscles, short breath.",
                            "That is an old danger response, and it fires before you decide.",
                            "Noticing those signs is a signal to stop, not a signal to answer."
                        ),
                        sourceAr = "المصدر: صفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA)، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: American Psychological Association, Control anger before it controls you; NHS, Get help with anger."
                    ),
                    GuideRead(
                        id = "anger_vs_aggression",
                        titleAr = "الغضب والعدوان: الفرق اللي بيغيّر كل حاجة",
                        titleEn = "Anger and aggression are not the same thing",
                        minutes = 3,
                        bodyAr = listOf(
                            "الغضب إحساس. العدوان سلوك. الفرق بينهم هو المساحة اللي بيتعلم فيها التحكم، والخلط بينهم هو اللي بيخلي ناس كتير تحس إنها مش قادرة تعمل حاجة.",
                            "يعني إيه؟ يعني ممكن تغضب غضب شديد ومتعملش حاجة مؤذية. وممكن واحد يهين حد بهدوء وهو مش غضبان أصلًا. الحالة الداخلية لوحدها مش حكم على السلوك، والسلوك هو اللي بيتحاسب عليه وبيتغير.",
                            "فيه فكرة منتشرة بتقول إنك لو طلّعت اللي جواك بالزعيق والخناق هتبقى مرتاح. الأبحاث اللي جمعتها الجمعية الأمريكية لعلم النفس مش بتدعم الفكرة دي: التفريغ العدواني بيمرّن دماغك على الاستجابة دي، فتبقى أسهل في المرة الجاية، والغضب بيرجع أسرع مش أبطأ.",
                            "خلينا نشوف مثال. حد أخد حقك في موقف. لو ردك كان زعيق وكلام جارح، ممكن تحس بارتياح دقيقتين، وبعدها هتلاقي نفسك مشدود أكتر، والموضوع الأصلي لسه مكانه، وزاد عليه مشكلة جديدة مع الشخص. لو ردك كان جملة واضحة عن اللي حصل، من غير إهانة، المشكلة الأصلية بتتحرك للأمام وإنت محافظ على موقفك.",
                            "اللي بيهدي فعلاً تلات حاجات: تهدئة الجسم (نفس بطيء، حركة، مسافة)، وإعادة النظر في الفكرة اللي ولّعت الموقف، وتعلّم مهارة تتعامل بيها بدل ما تنفجر. التلاتة محتاجين تدريب، ومحدش بيتولد عارفهم.",
                            "وفيه سؤال بيتكرر: يعني أكتّم غضبي؟ لأ، الكتمان مش هو الحل التاني. الكتمان هو إنك تسيب الإحساس جوّاك من غير ما تعبّر عنه، وده بيطلع بعدين في الجسم أو في نومك أو في انفجار على حاجة صغيرة. الحل التالت هو التعبير الحازم: تقول اللي حصل، وإيه اللي محتاجه، من غير إهانة ولا تهديد.",
                            "مثال على الفرق: بدل ما تقول إنت دايمًا بتأخر عليا ومش محترم، قول: استنيت نص ساعة امبارح، وده صعب عليا. لو الموضوع يتكرر، محتاج نتفق على موعد. الأولى هجوم، والتانية معلومة وطلب. الاتنين فيهم غضب، بس واحدة بتوصل وواحدة بتخرب.",
                            "وفيه كمان شكل خفي للعدوان: إنك تعاقب بالسكوت، أو تتجاهل، أو تعمل الحاجة متأخرة عن عمد، أو تقول كلام بيجرح في صورة هزار. ده بيحصل بعد ما يخلص الموقف، لكنه بيكسره هو كمان، وأحيانًا أكتر من الزعيق، لأن الطرف التاني مش فاهم إيه اللي حصل.",
                            "قاعدة عملية: الإحساس مش بيدخل النار. السلوك هو اللي بيدخل. لو قدرت تفصل بينهم، بتقدر تختار، والاختيار هو اللي بيبني الثقة تاني مع الناس.",
                            "ولو إنت اللي بتستقبل غضب حد تاني، فمش مطلوب منك تتحمل. تقدر تحدد حد: أنا مش هكمل الكلام وإنت بتزعق، ولما تهدى نتكلم. ده مش تقليل من حد، ده حماية للعلاقة، وكمان بيعلّم الطرف التاني إن فيه طريقة تانية.",
                            "ولو حصل إنك آذيت حد بالفعل، أو كسرت حاجة، أو خفت من نفسك، ده مش وقت لوم ولا كلام كبير. ده وقت مساعدة مختص، وده مش حكم عليك، ده حماية ليك وللناس اللي حواليك. الاعتراف باللي حصل هو أول خطوة حقيقية، مش ضعف.",
                            "ولو لقيت نفسك بتقول أنا كده وخلاص، فده مش وصف، ده قرار إنك تسيب الموضوع. الغضب بيتغير، ومعدل التغيير بيتقاس بالأسابيع مش بالأيام. اللي محتاجه منك إنك تلاحظ، وتجرب، وترجع تاني بعد كل مرة بتغلط فيها.",
                            "وافتكر إن التغيير مش هيحصل مرة واحدة. هتغلط، وهترجع لنفس الرد القديم في يوم تعبان. المهم إنك ترجع للطريق، مش إنك تبقى مثالي من أول أسبوع."
                        ),
                        bodyEn = listOf(
                            "Anger is a feeling. Aggression is a behaviour. The gap between them is where control is learned, and confusing them is what makes many people feel helpless.",
                            "Which means you can be furious and do nothing harmful, and someone can humiliate another person calmly without being angry at all. The inner state alone does not decide the behaviour, and behaviour is what can be changed.",
                            "A popular idea says that letting it out by shouting and fighting brings relief. The research summarised by the American Psychological Association does not support it: aggressive venting rehearses that response, makes it easier next time, and anger returns faster rather than slower.",
                            "An example: someone takes what is yours. If your response is shouting and cutting words, you may feel relief for two minutes, then find yourself more tense, with the original problem untouched and a new one with that person. If your response is a clear sentence about what happened, without insult, the original problem moves forward and you keep your position.",
                            "Three things do calm anger: settling the body, re-examining the thought that lit the fuse, and learning a skill to use instead of exploding. All three take practice, and nobody is born knowing them.",
                            "A question repeats: so should I bottle it up? No, bottling is not the other option. Bottling means keeping the feeling inside without expressing it, and it comes out later in the body, in sleep, or in an explosion over something small. The third option is assertive expression: say what happened, say what you need, without insult or threat.",
                            "An example of the difference: instead of you are always late and you do not respect me, say: I waited half an hour yesterday and that was hard for me; if it keeps happening, we need to agree a time. The first is an attack, the second is information plus a request. Both contain anger; one lands, the other destroys.",
                            "There is also a quiet form of aggression: punishing with silence, ignoring someone, doing things late on purpose, or saying something that cuts while pretending it is a joke. It comes after the moment but damages just as much, sometimes more, because the other person cannot see what happened.",
                            "A practical rule: the feeling is not the harm, the behaviour is. If you can separate them, you can choose, and choosing is what rebuilds trust with people.",
                            "If you are on the receiving end of someone else's anger, you are not required to absorb it. You can set a limit: I will not continue while you are shouting; we can talk when you are calmer. That is not disrespect, it protects the relationship and shows the other person there is another way.",
                            "If you have already hurt someone, broken something, or been frightened of yourself, this is not the moment for blame or big speeches. It is the moment for professional help, and that is protection for you and the people around you. Admitting what happened is the first real step, not weakness.",
                            "If you catch yourself saying this is just how I am, that is not a description, it is a decision to leave it alone. Anger changes, and the rate of change is measured in weeks rather than days. What it needs from you is noticing, trying, and coming back after every slip.",
                            "And remember that change does not happen at once. You will slip and return to the old response on a tired day. What matters is getting back on the path, not being perfect from the first week."
                        ),
                        summaryAr = listOf(
                            "الغضب إحساس، والعدوان سلوك، والفرق بينهم هو المساحة اللي بتتعلم فيها.",
                            "تفريغ الغضب بالخناق مش بيهدي على المدى الطويل.",
                            "اللي بيهدي: تهدئة الجسم، ومراجعة الفكرة، وتعلّم مهارة."
                        ),
                        summaryEn = listOf(
                            "Anger is a feeling, aggression is a behaviour, and the gap is where control is learned.",
                            "Venting through conflict does not calm you in the long run.",
                            "What calms is settling the body, re-reading the thought, and learning a skill."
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
                        minutes = 3,
                        bodyAr = listOf(
                            "الغضب نادرًا بييجي من الهوا. بييجي من موقف برّه، ومعاه كلام في دماغك جوّه. الاتنين مع بعض هم اللي بيحددوا الشدة، والفرق بين موقف بيعدي وموقف بيولّع هو الكلام اللي بتقوله لنفسك في التانية الأولى.",
                            "خلينا نشوف مثال كامل. ابنك رجع من المدرسة وقال إنه نسى الشنطة. الموقف بسيط، لكن في دماغك بيمشي كده: هو مش بيهتم. أنا اللي هصلّح كل حاجة في البيت. لو مش هحاسبه دلوقتي مش هيتعلم. أنا تعبان ومحدش شايف ده. كل جملة من دول بتزوّد النار، ولما توصل للرابعة بقيت غضبان من حياتك كلها مش من الشنطة.",
                            "لاحظ حاجة مهمة: الأفكار دي مش كذب بالضرورة. ممكن يكون مش مهتم، وممكن تكون تعبان فعلاً. لكنها قراءة واحدة من قراءات كتير، والقراءة اللي بتختارها بتحدد اللي هيحصل بعدها.",
                            "نفس الموقف بقراءة تانية: هو طفل نسى حاجة، وده بيحصل. أنا تعبان، وده حقيقي، بس مش سببه. مش لازم أحل ده دلوقتي وأنا مشدود. الجمل دي مش بتضحك عليك، هي بس بتفتح مساحة تختار منها.",
                            "فيه أفكار بتشتغل زي الزيت على النار وبتخلي الغضب يوصل للحد الأقصى بسرعة. أشهرها: لازم كل حاجة تبقى عادلة على طول. الناس المفروض يفهموا إني مضايق من نفسي. لو أنا كنت مكانه كنت عملت كذا. لازم محدش يعدّي حدوده معايا ولا مرة. لاحظ إن كلها فيها كلمة لازم أو المفروض، والكلمات دي بتحوّل الموقف لقاعدة أخلاقية، والقاعدة اللي بتتكسر بتوجع أكتر من موقف عادي.",
                            "تمرين عملي: خد ورقة وقسمها خمس خانات. الأولى: الموقف زي ما حصل بالحرف، من غير تفسير. التانية: الفكرة اللي عدّت في دماغك في أول ثانيتين. التالتة: إحساس جسمك وقتها. الرابعة: اللي عملته. الخامسة: إيه اللي كان ينفع تعمله أو تقوله. اكتب موقف واحد كل يوم لمدة أسبوع، ولو مش فاكر، اكتب آخر موقف قبل ما تنام.",
                            "بعد أسبوع، اقرا الخانات كلها مع بعض. هتلاقي نمط: نفس الوقت من اليوم، نفس الشخص، نفس نوع الكلام، نفس الفكرة. النمط ده هو اللي تقدر تخطط له، لأنك بتبقى عارف إنه جاي. الغضب نفسه مش قابل للتخطيط، لأنك بتلاقيه حصل.",
                            "وبعد ما تعرف النمط، جرب تجربة صغيرة على نفسك: في الموقف الجاي، لما تحس بالعلامة البدري، قول الفكرة بصوت واطي في دماغك: دي فكرة لازم، مش حقيقة. مش مطلوب تقتنع، مطلوب تلاحظ. الملاحظة لوحدها بتقلل الشدة لأنك بتخرج من الفكرة للحظة.",
                            "وفيه محفزات بتخص الوقت والمكان والجسم: آخر اليوم، وإنت جعان، وفي الزحمة، ولو نايم قليل، ولو في مكان مش مسموح فيه تتكلم. لو عرفت إن الساعة دي خطر، رتب يومك إنك متاخدش قرارات كبيرة فيها، ومتفتحش موضوع كبير وإنت جعان أو تعبان.",
                            "جرب كمان تستبدل فكرة واحدة بس، مش كل الأفكار. اختار الفكرة اللي بتتكرر أكتر، واكتب قصادها فكرة بديلة تقدر تصدقها فعلاً. مثال: هو قاصد يهيني ← أنا مش عارف نيته، وهسأله قبل ما أحكم. جربها أسبوع، وشوف الشدة اتغيرت ولا لأ. تغيير فكرة واحدة بيفرق أكتر من محاولة تغيير كل حاجة مرة واحدة.",
                            "وخد بالك من الوقود: قلة النوم والجوع والكافيين بيقللوا المسافة بين الموقف والانفجار. نفس الموقف اللي بيعدي وإنت نايم كويس بيبقى كارثة وإنت مش نايم. لو عايز تشوف فرق حقيقي، ابدأ بالأساسيات قبل ما تشتغل على الأفكار، لأن الدماغ المتعبة مش بتقدر تعيد قراءة الموقف.",
                            "ولو لقيت إن النمط كله بيرجع لشخص واحد أو موقف واحد في البيت أو الشغل، ده مش غضب عابر، ده موقف محتاج تغيير أو مساعدة. اكتب اللي بيحصل بالتواريخ، واتكلم مع حد برّه الموقف أو مع مختص. الغضب اللي بيطلع من نفس المكان كل مرة بيحتاج تغيير في المكان، مش صبر أكتر."
                        ),
                        bodyEn = listOf(
                            "Anger rarely comes from nowhere. It comes from a situation outside and a sentence inside your head, and the gap between an incident that passes and one that explodes is what you tell yourself in the first second.",
                            "A full example: your child comes home and says he forgot his bag. The event is small, but in your head it runs like this: he does not care. I am the one who fixes everything in this house. If I do not hold him to account now he will never learn. I am exhausted and nobody sees it. Each sentence adds fuel, and by the fourth you are angry at your whole life, not the bag.",
                            "Note something important: those thoughts are not necessarily false. He may not care, and you may well be exhausted. But it is one reading among several, and the reading you pick decides what happens next.",
                            "The same event with another reading: he is a child who forgot something, and that happens. I am tired, that is real, but it is not the cause. I do not have to solve this now while I am wound up. Those sentences are not lying to you, they simply open a space to choose from.",
                            "Some thoughts act like oil on fire: everything must be fair immediately; people should know I am upset without being told; if I were him I would have done differently; nobody crosses my limits even once. Notice the words must and should. They turn an event into a moral rule, and a broken rule hurts more than a plain event.",
                            "A practical exercise: take a page and make five columns. The event exactly as it happened, with no interpretation. The thought that went through your head in the first two seconds. What your body did. What you did. What would have helped instead. Write one incident a day for a week, or the last incident before bed if you forget during the day.",
                            "After a week, read the columns together. A pattern appears: the same time of day, the same person, the same kind of words, the same thought. That pattern is what you can plan for, because you can see it coming. Anger itself cannot be planned for, because you find it already there.",
                            "With the pattern known, try a small experiment: next time you feel the early sign, name the thought quietly in your head, this is a must thought, not a fact. You are not required to believe it, only to notice it. Noticing alone lowers the intensity, because it takes you out of the thought for a second.",
                            "Some triggers are about time, place and body: end of day, hunger, traffic, little sleep, and places where you are not allowed to speak. If you know that hour is dangerous, arrange the day so you are not making big decisions in it, and do not open a big topic while hungry or exhausted.",
                            "Try replacing one thought, not all of them. Pick the one that repeats most, and write an alternative you can actually believe next to it. For example: he meant to humiliate me becomes I do not know his intention, and I will ask before I decide. Run it for a week and see whether the intensity changed. Changing one thought does more than trying to change everything at once.",
                            "Watch the fuel too: poor sleep, hunger and caffeine shorten the distance between an event and an explosion. The same incident that passes when you slept well is a disaster when you did not. If you want a real difference, start with the basics before working on the thoughts, because a tired brain cannot re-read a situation.",
                            "If the whole pattern points to one person or one situation at home or work, that is not passing anger, it is a situation that needs change or help. Write down what happens with dates, and talk to someone outside it or to a professional. Anger that comes from the same place every time needs a change in the place, not more patience."
                        ),
                        summaryAr = listOf(
                            "الغضب بييجي من موقف برّه ومن كلام جوّه دماغك.",
                            "أفكار زي لازم وهو قاصد هي اللي بتحوّل الموقف لانفجار.",
                            "اكتب آخر تلات مواقف وهتلاقي نمط، والنمط هو اللي بيتغير."
                        ),
                        summaryEn = listOf(
                            "Anger comes from a situation outside and a sentence inside your head.",
                            "Thoughts like he meant it turn an event into an explosion.",
                            "Write the last three incidents and a pattern appears; the pattern is what changes."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: Mind, Understanding anger; American Psychological Association, Control anger before it controls you."
                    ),
                    GuideRead(
                        id = "anger_fuel",
                        titleAr = "النوم والجوع والكافيين: الوقود الخفي",
                        titleEn = "Sleep, hunger and caffeine: the hidden fuel",
                        minutes = 3,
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
                            "فيه تفصيلة بتتنسي: الأدوية. بعض الأدوية بتأثر على المزاج والانفعال، ولو حسيت إن عصبيتك زادت بعد ما بدأت دوا جديد، ده سؤال يستحق تسأله للدكتور. ومتوقفش دوا من نفسك، لأن ده ممكن يعمل مشكلة أكبر من العصبية.",
                            "وفيه حاجة اسمها الألم المزمن. لو عندك وجع مستمر في الضهر أو المعدة أو صداع متكرر، صبرك بيقل من غير ما تلاحظ، وأي موقف بيبقى أثقل. ساعتها لازم تعالج الوجع، مش بس تتحكم في الغضب.",
                            "جرب تجربة أسبوع: نوم في وقت ثابت، أكل قبل ما تجوع، وقهوة واحدة قبل الظهر بس. اكتب في آخر كل يوم شدة غضبك من ١٠. مش مطلوب تبقى مثالي، مطلوب تشوف إذا كان الجسم بيفرق فعلًا في رد فعلك ولا لأ.",
                            "مثال من يوم عادي: نمت خمس ساعات، فطرت قهوة بس، ودخلت اجتماع الساعة حداشر. حد قال جملة عادية زي ده مش وقته، وإنت رديت بحدّة. المشكلة مكانتش الجملة، المشكلة كانت الحساب اللي اتراكم من الصبح. لو نمت سبع ساعات وأكلت قبل الاجتماع، نفس الجملة كانت هتعدي. ده مش تبرير للرد، ده شرح للسبب، وده اللي بيخليك تعرف تتدخل فين.",
                            "وعشان كده أي خطة للغضب بتبدأ من الأساسيات قبل أي تمرين ذهني: وقت نوم شبه ثابت، أكل قبل ما تجوع، وقهوة متتعداش فنجانين وقبل العصر. جرب أسبوع واحد بس، واكتب شدة غضبك كل يوم من عشرة. مش هتبقى مثالي، بس هتشوف فرق حقيقي في عدد المواقف اللي بتولّع.",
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
                            "There is also chronic pain. With ongoing back, stomach or headache pain, your patience drops without you noticing and every situation gets heavier. Then treat the pain, not only the anger.",
                            "Try a one-week experiment: a fixed bedtime, eating before you are starving, and one coffee before midday only. Write your anger intensity out of ten at the end of each day. You do not have to be perfect, you need to see whether the body really changes your reaction.",
                            "An ordinary example: you slept five hours, had only coffee, and walked into an eleven o'clock meeting. Someone said a normal sentence, something like this is not the time, and you answered sharply. The sentence was not the problem, the balance built up since morning was. With seven hours of sleep and food before the meeting, the same sentence would have passed. That is not an excuse for the reply, it explains the cause, which is what tells you where to intervene.",
                            "Any anger plan therefore starts with the basics before any mental exercise: a roughly fixed bedtime, eating before you are starving, and no more than two coffees, none after mid-afternoon. Try it for one week and rate your anger out of ten each day. You will not be perfect, but you will see a real difference in how many situations ignite.",
                            "If your sleep is bad three nights a week or more for months, or it is affecting your work and mood, see a doctor. Insomnia has well-known treatment and it is not necessarily medication."
                        ),
                        summaryAr = listOf(
                            "قلة النوم والجوع والكافيين بيقللوا صبرك وبيزوّدوا سرعة انفعالك.",
                            "الضغط المزمن بيخليك على الحافة، فأي حاجة صغيرة تولّع.",
                            "الكحول والتدخين بيدّوا هدوء دقايق وبعدها بيزوّدوا التوتر."
                        ),
                        summaryEn = listOf(
                            "Poor sleep, hunger and caffeine lower patience and raise reactivity.",
                            "Chronic stress keeps you on edge, so small things ignite.",
                            "Alcohol and smoking buy minutes of calm and then raise tension."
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
                        minutes = 3,
                        bodyAr = listOf(
                            "الوقت المستقطع مش عقاب للي قدامك، ومش هروب من الكلام. هو مساحة مقصودة تدي جسمك فرصة ينزل من حالة الاستنفار، وبعدها ترجع تكمل وإنت قادر تسمع. الفرق بين اللي بيحصل في الجسم وبين اللي بتقوله، إن الجسم محتاج وقت حقيقي مش قرار.",
                            "خلينا نشوف مثال. أخوك بيقول كلمة بتضايقك قدام الناس. جسمك بيسخن في ثانية، وصوتك بيبقى أعلى. لو كملت، هتقول حاجة تجرح، وهو هيرد، والموضوع هيبقى أكبر من الكلمة الأولى. لو قلت: أنا محتاج خمس دقايق أرجع بعدها، وخرجت، إنت مش سايب الموقف، إنت موقفه مؤقتًا قبل ما يتحول لخناقة.",
                            "الجملة اللي تقولها لازم تكون قصيرة وواضحة ومن غير اتهام. جرب واحدة من دول: أنا محتاج خمس دقايق وأرجع. أو: مش هقدر أكمل دلوقتي، هرجع أتكلم بعد ربع ساعة. أو: أنا مش هقدر أسمع وإنت بتزعق، فهدي شوية وأنا أرجع. بلاش جمل زي إنت بتستفزني أو إنت دايمًا كده، لأنها بتفتح خناقة جديدة وإنت أصلًا خارج.",
                            "المدة مهمة. الإثارة في الجسم بتقل بعد ١٠ لـ ٢٠ دقيقة، مش في دقيقة. عشان كده لو خرجت ورجعت بعد دقيقة، هترجع بنفس الشحنة، ونفس المشهد هيتكرر بنفس النهاية. خد ١٥ دقيقة على الأقل، وأطول لو الموقف كبير.",
                            "تخرج فين؟ مكان هادي، أو مشي قصير في الشارع، أو تغسل وشك بماي بارد، أو تقعد لوحدك وتتنفس. المهم تسيب المكان اللي فيه الموقف. لو في شغل ومش قادر تخرج، استخدم نسخة صغيرة: تنفس بطيء من غير ما حد يلاحظ، وجملة تأجيل محترمة، وارجع للموضوع بعدين لما تبقى لوحدك.",
                            "وإنت بره، أهم حاجة متفضلش تعيد المشهد في دماغك وترد على الكلام في خيالك. ده بيولّع الغضب تاني أكتر من الموقف نفسه. اشغل جسمك: امشي، اشرب ماية، رتب حاجة بسيطة، أو اسمع حاجة بتريحك. لو حسيت إنك بترجع تفكر، عد من ١٠ لـ ١ وسمّي حاجات بتشوفها حواليك.",
                            "ولما ترجع، ابدأ بجملة تهدي الموقف مش بجملة تفتحه. مثال: شكرًا إنك استنيت. أنا عايز أفهم إيه اللي حصل من وجهة نظرك. أو: أنا اتضايقت من الكلمة اللي اتقالت، وعايز أقولها من غير ما نعلّي صوتنا. الجمل دي بتخلي الكلام عن الموضوع مش عن الخناقة.",
                            "فيه موقف بيتكرر: حد بيمشي وراك وإنت خارج، أو بيكلمك على الموبايل وإنت مش قادر. ساعتها قول مرة واحدة وبهدوء: أنا خارج دلوقتي وهكلمك بعد ربع ساعة. وبعدها متردش. مش لازم تشرح ولا تبرر، ولو كرر الاتصال متردش، لأن الرد وإنت في القمة بيرجعك لنفس النقطة.",
                            "اتفق مع الناس القريبين منك على الجملة دي قبل ما تحتاجها. قول لهم مرة وإنت هادي: أنا لما بغضب باخد وقت وبعدها برجع، ده مش ضدكم، ده طريقتي إني أهدى. لما يعرفوا إن ده نظام مش انسحاب، بيسيبوك تاخد وقتك بدل ما يمشوا وراك.",
                            "جرب التمرين ده وإنت هادي الأول، عشان تعرف تعمله وإنت غضبان. امشي الخطوات في دماغك: أنا هحس بجسمي بيسخن، هقول الجملة، هخرج، همشي خمس دقايق، هرجع أتكلم. لما تكون جربتها وإنت هادي، تنفيذها وقت الغضب بيبقى أسهل بكتير.",
                            "ولو الطرف التاني زعلان إنك خرجت، اشرح بعدين وإنت هادي: أنا لما بزعق مبقدرش أسمع، فباخد وقت وأرجع. ده مش عقاب ليك، ده عشان أقدر أكمل معاك. الشرح ده بيحصل بعد الموقف، مش في نصوصه، وبيهدي أكتر من أي تبرير في اللحظة.",
                            "ولو الوقت المستقطع مش كافي، وبتحس إنك قريب من إنك تأذي حد أو تأذي نفسك، ده مش وقت تجربة. ابعد عن الموقف، وابعد عن أي حاجة ممكن تستخدمها في الأذى، واتصل بحد تثق فيه أو بالطوارئ، واعمل خطة سلامة مع مختص."
                        ),
                        bodyEn = listOf(
                            "A time-out is not a punishment for the other person and not an escape from the conversation. It is a deliberate pause that lets your body come down from alert, so you can come back able to listen.",
                            "An example: your brother says something that stings in front of people. Your body heats up in a second and your voice rises. If you continue, you will say something that cuts, he will answer, and it will grow beyond the first sentence. If you say: I need five minutes and then I will come back, and step out, you are not abandoning it, you are stopping it before it becomes a fight.",
                            "Keep the sentence short, clear and free of blame. Try one of these: I need five minutes and I will come back. Or: I cannot continue now, I will come back in fifteen minutes. Or: I cannot listen while you are shouting, so let us calm down and I will return. Avoid lines like you are provoking me, which open a new fight while you are already leaving.",
                            "Time matters. Arousal drops after about 10 to 20 minutes, not one. If you leave and return after a minute, you come back with the same charge and replay the same scene with the same ending. Take at least fifteen minutes, longer for a big incident.",
                            "Where to go: somewhere quiet, a short walk, cold water on your face, or sitting alone and breathing. The point is leaving the place where the situation is happening. If you are at work and cannot leave, use the small version: slow breathing nobody notices, a respectful delay line, and come back to it later when you are alone.",
                            "And while you are out, do not replay the scene and answer the argument in your head; that relights the anger more than the event did. Use your body: walk, drink water, tidy something, listen to something calming. If you notice the loop starting, count from ten to one and name what you can see around you.",
                            "When you return, open with a sentence that lowers the temperature rather than raising it: thank you for waiting; I want to hear how you saw it. Or: what was said bothered me and I want to say it without us raising our voices.",
                            "One situation repeats: someone follows you out, or keeps calling while you cannot talk. Say once, calmly: I am stepping out and will call you in fifteen minutes. Then do not answer. You do not owe an explanation, and answering at the peak puts you back at the start.",
                            "Agree the sentence with the people close to you before you need it. Tell them once while calm: when I get angry I take time and then come back; it is not against you, it is how I calm down. When they know it is a system rather than a withdrawal, they give you the time instead of following.",
                            "Practise the drill while calm first, so you can run it while angry. Walk the steps in your head: I will feel my body heat up, I will say the sentence, I will step out, I will walk for five minutes, I will come back and talk. Once you have rehearsed it calm, running it angry is much easier.",
                            "And if the other person is upset that you left, explain later while calm: when I am shouting I cannot hear, so I take time and come back. It is not a punishment, it is so I can stay with you. That explanation belongs after the moment, not inside it, and it settles more than any justification in the moment.",
                            "If a time-out is not enough and you feel close to hurting someone or yourself, this is not the moment for experiments. Leave the situation, put distance between you and anything that could cause harm, call someone you trust or emergency services, and build a safety plan with a professional."
                        ),
                        summaryAr = listOf(
                            "الوقت المستقطع مساحة مقصودة، مش عقاب ولا هروب.",
                            "الجملة تكون قصيرة وواضحة: محتاج خمس دقايق وأرجع.",
                            "الجسم محتاج ١٠ لـ ٢٠ دقيقة، والرجوع بدري بيرجّع نفس المشهد."
                        ),
                        summaryEn = listOf(
                            "A time-out is a deliberate pause, not punishment or escape.",
                            "Keep the sentence short: I need five minutes and I will come back.",
                            "The body needs 10 to 20 minutes; returning early replays the scene."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: NHS, Get help with anger; American Psychological Association, Control anger before it controls you."
                    ),
                    GuideRead(
                        id = "anger_calm_tools",
                        titleAr = "التنفس والكلام اللي بتقوله لنفسك",
                        titleEn = "Breathing and the words you use on yourself",
                        minutes = 3,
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
                            "فيه تمرين تاني بيساعد وإنت في نص الموقف: سمّي اللي حاسس بيه. جملة زي أنا دلوقتي غضبان ومحتقن، بتقلل الشدة لأن التسمية بترجّع الجزء اللي بيفكر في دماغك للشغل. ده مش كلام فلسفة، ده حاجة بتحصل في الدماغ فعلًا، وبتفرق أكتر لما تقولها بصوت واطي لنفسك.",
                            "ولو إنت في مكان عام، جرب تثبيت النظر على حاجة واحدة بعيدة لمدة ٢٠ ثانية. ده بيوسّع مجال النظر، ومجال النظر الضيق مرتبط بحالة الاستنفار. الحاجة البسيطة دي بتعمل فرق في ثواني.",
                            "وأهم من كل ده: اتعلم التمارين دي وإنت هادي، وجربها ٣ مرات في مواقف صغيرة قبل ما تعتمد عليها في موقف كبير. المهارة اللي بتتعلمها وإنت مشدود مش بتثبت.",
                            "مثال: إنت في طابور طويل والموظف بيقولك لازم ترجع تاني بكرة. جسمك بيسخن، وصوتك هيطلع. النسخة اللي بتشتغل: زفير طويل مرة واحدة، وجملة في سرك أنا مش هحل ده بالصوت، وسؤال عملي واحد: إيه البديل المتاح دلوقتي؟ مش هتحس براحة فورية، بس هتكسب عشر ثواني، والعشرة دول هما الفرق بين كلمة هتندم عليها وكلمة هتوصلك لحل.",
                            "وفيه خطأ شائع: ناس بتستخدم التهدئة عشان تمنع الإحساس، وبتتفاجئ إن الغضب رجع أقوى بعدها. التهدئة الصح إنك تعترف بالإحساس الأول: أنا غضبان جدًا دلوقتي، وبعدين تهدّي الجسم. الاعتراف مش بيزوّد الغضب، الاعتراف بيوقف المعركة الداخلية اللي بتاكل طاقتك.",
                            "وقيّم نفسك بعد كل موقف بجملة واحدة: قدرت أهدّي ولا لأ، وإيه اللي ساعد. السجل ده أهم من أي نصيحة، لأنه بيوريك إيه اللي بيشتغل معاك إنت، مش مع حد تاني.",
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
                            "Another tool works mid-situation: name what you feel. A sentence like I am angry and heated right now lowers the intensity, because naming brings the thinking part of your brain back online. That is not philosophy, it happens in the brain, and it works better said quietly to yourself.",
                            "If you are in public, try fixing your gaze on one distant object for twenty seconds. That widens your visual field, and a narrow field is linked to the alert state. A small thing that changes in seconds.",
                            "Most of all: learn these tools while calm, and use them three times in small situations before relying on them in a big one. A skill learned while braced does not stick.",
                            "An example: you are in a long queue and the clerk says you have to come back tomorrow. Your body heats up and your voice is about to rise. The version that works: one long exhale, a line to yourself that I am not solving this with volume, and one practical question: what is available right now? You will not feel instant relief, but you buy ten seconds, and those ten seconds separate a sentence you regret from a sentence that gets you somewhere.",
                            "A common mistake: people use calming to block the feeling, then are surprised when the anger returns stronger. Proper calming starts with naming the feeling: I am very angry right now, and then settling the body. Naming does not increase anger, it stops the internal fight that drains you.",
                            "Rate yourself after each incident in one line: did I manage to settle or not, and what helped. That log matters more than any advice, because it shows what works for you, not for someone else.",
                            "If, while angry, your thoughts turn to hurting yourself or someone else, speak to a professional immediately. That is not weakness, it is protection."
                        ),
                        summaryAr = listOf(
                            "تنزيل سرعة الجسم بيسبق أي كلام منطقي وإنت غضبان.",
                            "زفير أطول من الشهيق، وعد للحاضر، وحركة سريعة بتصرف الإثارة.",
                            "جرب التمارين وإنت هادي الأول، مش أول مرة وإنت في خناقة."
                        ),
                        summaryEn = listOf(
                            "Slowing the body comes before any reasoning while angry.",
                            "A longer exhale, coming back to the present, and quick movement burn the arousal.",
                            "Practise the tools while calm, not for the first time mid-argument."
                        ),
                        sourceAr = "المصدر: صفحة Get help with anger على موقع NHS، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: NHS, Get help with anger; American Psychological Association, Control anger before it controls you."
                    ),
                    GuideRead(
                        id = "anger_cant_leave",
                        titleAr = "لما مفيش خروج: الغضب في مكان مقفول",
                        titleEn = "When you cannot leave: anger in a closed room",
                        minutes = 2,
                        bodyAr = listOf(
                            "أصعب مواقف الغضب هي اللي مش تقدر تخرج منها: اجتماع، عربية في زحمة، مطعم، أو مكان شغل قدام ناس.",
                            "في الحالات دي الوقت المستقطع مش متاح بشكل كامل، فتحتاج نسخة مصغّرة منه: تهدي جسمك وإنت في مكانك، وتأجل الرد بدل ما تمنعه.",
                            "أول حاجة: تنزّل النفس. شهيق قصير من الأنف وزفير طويل، من غير ما حد يلاحظ. جرب ٦ مرات. الزفير الأطول بيهدي أسرع من أي حاجة تانية.",
                            "تاني حاجة: تمسك حاجة بسيطة بإيدك، أو تحط رجليك على الأرض وتشد شوية، أو تشرب ماية ببطء. الإحساس الجسمي بيرجعك للحاضر.",
                            "تالت حاجة: جملة داخلية قصيرة: مش دلوقتي. هرد بعدين. الكلام ده مش ضعف، ده تنظيم. الرد وإنت في القمة غالبًا بيخسرك أكتر مما بيكسبك.",
                            "رابع حاجة: لو حد بيسألك رأيك على طول، استخدم جملة تأجيل محترمة: خليني أفكر فيها وأرد عليك. أو: عايز أقرا التفاصيل قبل ما أقول رأيي.",
                            "وبعد ما تخرج، اكتب الموقف في سجل الغضب. المرة الجاية هتعرف العلامات بدري أكتر، وتقدر تختار مكان وزمان أحسن للكلام.",
                            "فيه موقف صعب: حد بيستفزك وإنت في مكان مقفول وإنت مش قادر تخرج، ومش قادر ترد. الحل مش إنك تتحمل لحد ما تنفجر بعدين في البيت. الحل إنك تستخدم حاجة صغيرة في اللحظة: نفس بطيء، وتثبيت نظر، وجملة واحدة قصيرة توقف الكلام من غير خناقة، زي خلينا نكمل ده بعدين.",
                            "وفيه حاجة تانية بتفرق: إنك تحدد وقت للخروج. لو عارف إن الاجتماع هيخلص الساعة ٢، فإنت محتاج تقول لنفسك: هخرج الساعة ٢، وهاخد ١٠ دقايق لوحدي. المعرفة دي بتقلل الإحساس بأنك محبوس.",
                            "مثال: اجتماع عمل وفيه حد بيقاطعك كل مرة. إنت مش قادر تخرج، والغضب بيزيد. النسخة المصغّرة: زفير طويل، شد رجليك على الأرض، وجملة واحدة: خليني أكمل الفكرة وبعدين خد وقتك. الجملة دي بتحط حد من غير ما تعلّي الصوت، وبتخفف الإحساس بأنك مسلوب.",
                            "مثال تاني: عربية في زحمة وحد بيكسر عليك. مفيش حد ترد عليه، بس الجسم في حالة استنفار كاملة. هنا التصريف بيكون فيزيائي: افتح الشباك شوية، شد وإرخا إيدك على العجلة، وسمّي اللي حاصل: أنا محتقن من الزحمة مش من حد. بعد دقيقة الجسم بينزل لوحده.",
                            "وبعد الموقف، متسيبش اللي حصل من غير مراجعة: إيه اللي خلاني أحس إني محبوس؟ الوقت؟ إن مفيش حد سمعني؟ الإجابة دي بتوريك إيه اللي تعدّله المرة الجاية: تقعد قريب من الباب، تطلب استراحة، أو تتكلم قبل الاجتماع بدل جوّاه.",
                            "ولو بقيت بتتجنب اجتماعات أو مواقف خوفًا من انفجارك، ده مش حل. الحل إنك تتعلم تتعامل، وده بيحتاج تدريب أو مختص."
                        ),
                        bodyEn = listOf(
                            "The hardest anger situations are the ones you cannot leave: a meeting, traffic, a restaurant, or the workplace in front of people.",
                            "There a full time-out is not available, so you need a smaller version: settle your body where you are and postpone the response instead of blocking it.",
                            "First: slow the breath. A short inhale through the nose and a long exhale, without anyone noticing. Six times. The longer exhale settles you faster than anything else.",
                            "Second: hold something small, press your feet into the floor, or drink water slowly. Physical sensation brings you back to the present.",
                            "Third: a short internal line: not now. I will answer later. That is not weakness, it is organisation. Answering at the peak usually costs you more than it wins.",
                            "Fourth: if someone asks for your opinion immediately, use a respectful delay: let me think about it and come back to you. Or: I want to read the details before I say.",
                            "Afterwards, write the situation in the log. Next time you will spot the signs earlier and can choose a better place and time for the conversation.",
                            "A hard situation: someone provokes you in a closed room, you cannot leave, and you cannot answer back. The answer is not to hold it until you explode at home later. The answer is something small in the moment: slow breathing, fixing your gaze, and one short sentence that stops the exchange without a fight, such as let us finish this later.",
                            "Another thing helps: knowing when you get out. If you know the meeting ends at two, tell yourself: I leave at two and take ten minutes alone. Knowing the exit lowers the feeling of being trapped.",
                            "An example: a work meeting where one person interrupts you every time. You cannot leave and the anger climbs. The compact version: a long exhale, press your feet into the floor, and one sentence: let me finish the thought and then take your time. It sets a boundary without raising your voice and eases the sense of being overridden.",
                            "Another example: traffic and someone cuts you off. There is nobody to answer, but the body is fully alert. Here the discharge is physical: open the window a little, tense and release your grip on the wheel, and name it: I am wound up by the traffic, not by a person. A minute later the body settles on its own.",
                            "Afterwards, do not leave the incident unreviewed: what made me feel trapped? The timing? That nobody heard me? The answer shows what to adjust next time: sit near the door, ask for a break, or raise it before the meeting instead of inside it.",
                            "If you have started avoiding meetings or situations for fear of your own reaction, that is not a solution. The solution is learning to handle it, and that takes practice or a professional."
                        ),
                        summaryAr = listOf(
                            "لما مش تقدر تخرج، تحتاج نسخة مصغّرة من الوقت المستقطع.",
                            "نفس بطيء وإحساس جسمي وجملة تأجيل محترمة.",
                            "وبعدها اكتب الموقف عشان تختار مكان وزمان أحسن للكلام."
                        ),
                        summaryEn = listOf(
                            "When you cannot leave, you need a smaller time-out.",
                            "Slow breathing, a physical anchor, and a respectful delay line.",
                            "Then log it, so next time you pick a better place and time."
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
                            "مثال لمكالمة إصلاح بعد خناقة مع حد قريب: النهاردة الصبح زعقت عليك، وده مش أول مرة. اللي عملته مش مقبول، وأنا آسف. أنا كنت متضايق من حاجة تانية، وده مش عذر. عايز أعرف إيه اللي محتاجه مني دلوقتي، وإيه اللي يخليك تحس إن ده مش هيتكرر. أربع جمل، من غير شرح طويل، وبتفتح باب حقيقي.",
                            "وفيه حاجة بعد الاعتذار: التغيير المحدد. مش هبقى أهدى، لكن هخرج من الأوضة لما أحس إن صوتي بيطلع، وهقولك. الوعد المحدد بيتبني عليه ثقة، والوعد العام بيتنسى بعد أسبوع.",
                            "ولو الطرف التاني بيخاف منك، الاعتذار لوحده مش كفاية. الخوف مش بيتصلح بكلام، بيتصلح بسلوك متكرر وآمن. ولو في خوف، اطلب مساعدة مختص، ومتطلبش من اللي خايف إنه يثق بسرعة.",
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
                            "An example of a repair conversation after a fight with someone close: this morning I shouted at you, and it is not the first time. What I did was not acceptable, and I am sorry. I was upset about something else, and that is not an excuse. I want to know what you need from me now, and what would help you feel this will not repeat. Four sentences, no long explanation, and they open a real door.",
                            "After the apology comes the specific change. Not I will be calmer, but I will leave the room when I feel my voice rising, and I will tell you. Trust is built on specific promises, and general promises are forgotten within a week.",
                            "If the other person is afraid of you, an apology alone is not enough. Fear is not repaired with words, it is repaired with repeated, safe behaviour. Where there is fear, get professional help, and do not ask the frightened person to trust quickly.",
                            "If the same situation returns every week, that is not bad luck and it is not your nature. It is a pattern that needs work, and work with a professional is faster and safer than trying alone."
                        ),
                        summaryAr = listOf(
                            "أهم جزء في إدارة الغضب بيحصل بعد ما يخلص.",
                            "سجل بسيط بيوريك النمط: الوقت، الشخص، نوع الكلام.",
                            "الاعتذار المفيد بيتكلم عن الفعل، ومن غير بس."
                        ),
                        summaryEn = listOf(
                            "The most important part of managing anger happens afterwards.",
                            "A simple log shows the pattern: the time, the person, the kind of words.",
                            "A useful apology is about the action, with no but attached."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: Mind, Understanding anger; NHS, Get help with anger."
                    ),
                    GuideRead(
                        id = "anger_with_kids",
                        titleAr = "لما تغضب قدام ولادك",
                        titleEn = "When you get angry in front of your kids",
                        minutes = 2,
                        bodyAr = listOf(
                            "الأطفال بيتعلموا من اللي بيشوفوه مش من اللي بنقوله. لما يشوفوك بتغضب وتزعق، بيتعلموا إن ده شكل التعامل مع الضغط، حتى لو عمرهم سنين قليلة.",
                            "ده مش حكم عليك. كل أب وأم بيغضب. اللي بيفرق هو اللي بيحصل بعد الغضب، وهل الطفل بيفهم إنه مش السبب.",
                            "أول حاجة: افصل. الطفل مش طرف في خناقة الكبار. لو الغضب بينك وبين حد تاني، خلي الطفل برّه المشهد.",
                            "تاني حاجة: لو زعقت على الطفل، اعتذر بكلام يفهمه: أنا زعقت عليك بصوت عالي، وده مش صح، وأنا آسف. مش أنت السبب. أنا كنت متضايق من حاجة تانية وطلّعتها عليك.",
                            "تالت حاجة: قول له إيه اللي هيحصل بعدين: هنقعد نتكلم لما أهدى. الطفل محتاج يعرف إن الدنيا هترجع طبيعية.",
                            "رابع حاجة: اشرحله الإحساس مش الفعل: أنا بغضب ساعات، وبحاول أهدى. لو شفتني باخد نفس عميق وبخرج شوية، ده أنا بحدّي الغضب، مش أنا زعلان منك.",
                            "خامس حاجة: لو حصل إنك خضّفت طفل أو آذيته، ده مش وقت لوم نفسك لوحدك. اطلب مساعدة مختص. حماية الطفل أهم من صورة الأب المثالي.",
                            "مثال واقعي: ابنك كب اللبن على اللابتوب وإنت في مكالمة شغل، وصوتك طلع قبل ما تفكر. المهم مش إن الصوت طلع، المهم اللي حصل بعده. لو كمّلت زعيق وتهديد، هو بيتعلم إن الغلط بيجيب صوت عالي، ومش بيتعلم إيه اللي يعمله تاني مرة. لو وقفت، خدت نفس، وقلت أنا متضايق جدًا وهاخد دقيقة وأرجع، هو بيتعلم إن الغضب ممكن يتأجل من غير ما يتحول لصوت عالي. الدرس بيوصل بالفعل، مش بالكلام.",
                            "وطريقة عملية لليلة صعبة: أول ما تحس إن صوتك بيطلع، عد تلاتة في سرك واخرج من الأوضة لو ينفع. لما ترجع، اقعد على مستوى عينه وقول تلات حاجات بس: اللي حصل، وإحساسك، والاتفاق الجديد. مثال: اللبن وقع على اللابتوب، وأنا اتضايقت جدًا. المرة الجاية الكوباية تتشرب بعيد عن الترابيزة. جمل قصيرة من غير محاضرة بتوصل أسرع من ساعة كلام.",
                            "وحاجة صغيرة بتفرق كتير: متوعدش بحاجة مش هتعملها. لو قلت هاخد دقيقة، خدها فعلًا وارجع. الطفل بيكشف الكلام الفاضي أسرع مما نتخيل، والثبات هو اللي بيعلمه إن البيت مكان آمن، مش الاعتذار لوحده.",
                            "ولو الغضب في البيت بيتكرر بشكل مرعب للولاد، ده نمط مش موقف. اطلب مساعدة، ومتسيبش الموضوع يتكرر."
                        ),
                        bodyEn = listOf(
                            "Children learn from what they see, not what they are told. Watching you get angry and shout teaches them that this is how pressure is handled, even at a very young age.",
                            "That is not a verdict on you. Every parent gets angry. What matters is what happens afterwards, and whether the child understands it was not their fault.",
                            "First: separate. A child is not a party to an argument between adults. If the anger is between you and someone else, keep the child out of the scene.",
                            "Second: if you shouted at the child, apologise in words they understand: I shouted at you loudly, that was not right, and I am sorry. It is not your fault. I was upset about something else and I brought it to you.",
                            "Third: tell them what happens next: we will talk when I am calm. A child needs to know the world returns to normal.",
                            "Fourth: explain the feeling, not the act: I get angry sometimes and I am trying to calm down. If you see me taking a deep breath and stepping out, that is me handling it, not me being upset with you.",
                            "Fifth: if you frightened or hurt a child, this is not the moment to sit alone with the guilt. Get professional help. Protecting the child matters more than the picture of a perfect parent.",
                            "A real example: your child knocks over a glass on the laptop while you are on a work call, and your voice rises before you think. What matters is not that the voice rose, it is what came next. If you carry on shouting and threatening, the child learns that mistakes bring noise, and does not learn what to do next time. If you stop, breathe, and say I am very upset and I need a minute and then I am back, the child learns that anger can be delayed without becoming noise. The lesson arrives through what you do, not what you say.",
                            "A practical way through a hard evening: the moment you feel your voice rising, count to three silently and leave the room if you can. When you come back, sit at eye level and say three things only: what happened, how you feel, and the new agreement. For example: the glass fell on the laptop and I was very upset. Next time we drink away from the table. Short sentences with no lecture land faster than an hour of talking.",
                            "One small thing matters a lot: do not promise what you will not do. If you said you need a minute, take it and come back. Children spot empty words faster than we think, and consistency is what teaches them the home is safe, not the apology alone.",
                            "And if the anger at home is repeated in a way that frightens the children, that is a pattern, not an incident. Get help and do not let it keep repeating."
                        ),
                        summaryAr = listOf(
                            "الولاد بيتعلموا من اللي بيشوفوه، مش من اللي بنقوله.",
                            "لو زعقت، اعتذر عن الفعل وقول للطفل إنه مش السبب.",
                            "الإساءة أو التخويف المتكرر محتاج مساعدة مختص، مش صبر."
                        ),
                        summaryEn = listOf(
                            "Children learn from what they see, not what they are told.",
                            "If you shouted, apologise for the act and say it was not their fault.",
                            "Repeated frightening or abusive anger needs professional help, not patience."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: Mind, Understanding anger; NHS, Get help with anger."
                    )
                )
            ),
            GuideTopic(
                id = "anger_relationships",
                titleAr = "الغضب في العلاقات",
                titleEn = "Anger in relationships",
                reads = listOf(
                    GuideRead(
                        id = "anger_closest",
                        titleAr = "الغضب مع أقرب الناس",
                        titleEn = "Anger with the people closest to you",
                        minutes = 2,
                        bodyAr = listOf(
                            "أكتر حد بنغضب عليه هو اللي بنحبه أكتر: الأم، الأب، الشريك، الأخ. وده مش تناقض غريب، وله تفسير.",
                            "البيت هو المكان اللي بنقل فيه التعب. لو اليوم كله كنت متحامل على نفسك في الشغل، أول مكان بتسيبه فيه هو البيت، وأول حد بيشوفك متعب هو أقرب الناس.",
                            "وفيه سبب تاني: التوقعات. بنتوقع من القريب إنه يفهم من غير ما نقول، ولما ميفهمش بنغضب. التوقع ده مش عادل، لأن محدش بيقرا الأفكار.",
                            "وفيه سبب تالت: الكلام القديم. خناقة صغيرة بتفتح ملف سنين، والرد بيبقى على الملف مش على الموقف. ده اللي بيخلي نفس الخناقة تتكرر بنفس الجمل.",
                            "اللي بيساعد: تتكلم عن نفسك مش عن الطرف التاني. جملة أنا بحس إني مش مسموع لما بشرح وأنا بتقاطع، غير جملة إنت عمرك ما بتسمعني. الأولى بتفتح باب، والتانية بتقفله.",
                            "وحاول تختار وقت مناسب. الكلام عن مشكلة كبيرة وإنت تعبان أو جعان أو داخل البيت لسه متعصب مش هيطلع منه حاجة. اتفقوا على وقت تهدوا فيه قبل ما تتكلموا.",
                            "مثال بيتكرر في بيوت كتير: حد قريب منك سأل سؤال بسيط عن الأكل، وإنت رديت بضيق. السؤال مكانش المشكلة، إنت كنت لسه جاي من يوم طويل. المشكلة إن اللي قدامك شاف الوش المتعصب، مش اليوم الطويل. وبعدها بيبدأ رد على الرد، والاتنين بيتكلموا عن الخناقة مش عن السبب.",
                            "وحل بسيط بيشتغل: أول ربع ساعة بعد ما تدخل البيت، متفتحش أي موضوع تقيل. اغسل إيدك، اشرب ماية، اقعد شوية لوحدك، وبعدها ادخل. وقبل ما تدخل قول جملة واحدة: أنا جاي تعبان، محتاج ربع ساعة وبعدها أنا معاك. الجملة دي بتمنع نص الخناقات لأنها بتشرح الحالة قبل ما حد يفسرها غلط.",
                            "وفيه حاجة اسمها الخناقة اللي بتتكرر: نفس الموضوع، نفس الجمل، نفس النهاية. لو لقيت نفسك بتعيد خناقة عمرها سنين، المشكلة مش في الموضوع، المشكلة في حاجة متحلتش. اسأل نفسك: إيه اللي محتاج أسمعه عشان أحس إن الموضوع خلص؟ ولو مش عارف الإجابة، ده سؤال يستحق جلسة مع مختص، مش خناقة رقم عشرين.",
                            "ولو لقيت نفسك بتستخدم الغضب عشان تسيطر أو تخلي الطرف التاني يخاف يقول رأيه، ده مش خلاف، ده نمط مؤذي. اطلب مساعدة مختص، وده مش وقت تجميل الصورة."
                        ),
                        bodyEn = listOf(
                            "The people we get angriest with are the ones we love most: a parent, a partner, a sibling. That is not a strange contradiction, and it has an explanation.",
                            "Home is where we unload. If you spent the day holding yourself together at work, home is where you put it down, and the first person to see you tired is the person closest to you.",
                            "There is a second cause: expectations. We expect the person close to us to understand without being told, and get angry when they do not. That expectation is unfair, because nobody reads minds.",
                            "A third cause: old words. A small argument opens a file of years, and the reply is aimed at the file, not the moment. That is why the same fight returns with the same sentences.",
                            "What helps is talking about yourself, not about them: I feel unheard when I am explaining and being cut off, is not the same as you never listen to me. The first opens a door, the second closes it.",
                            "Pick the time too. Discussing something big while you are tired, hungry or just home and wound up will not produce anything. Agree on a calmer time before you talk.",
                            "An example that repeats in many homes: someone close asks a simple question about dinner and you answer sharply. The question was not the problem, you had just come back from a long day. The problem is that the person in front of you saw the tense face, not the long day. Then reply meets reply, and both of you argue about the argument instead of the cause.",
                            "A simple fix works: for the first fifteen minutes after you get home, do not open anything heavy. Wash your hands, drink water, sit alone for a bit, then arrive. Before you walk in, say one sentence: I am tired, I need fifteen minutes and then I am with you. That sentence prevents half the fights because it explains the state before anyone misreads it.",
                            "There is also the fight that repeats: same topic, same lines, same ending. If you are replaying an argument that is years old, the topic is not the problem, something unresolved is. Ask yourself what you would need to hear to feel it is finished. If you do not know, that is a question for a session with a professional, not for fight number twenty.",
                            "And if you find you use anger to control, to make the other person afraid to say what they think, that is not a disagreement, that is a harmful pattern. Get professional help, and this is not the moment to protect your image."
                        ),
                        summaryAr = listOf(
                            "أكتر حد بنغضب عليه هو أقرب الناس، لأن البيت مكان تفريغ التعب.",
                            "التوقعات غير المعلنة والملفات القديمة بتكبّر الخناقة الصغيرة.",
                            "اتكلم عن نفسك مش عن الطرف التاني، واختار وقت هادي."
                        ),
                        summaryEn = listOf(
                            "We get angriest with the closest people because home is where we unload.",
                            "Unspoken expectations and old files enlarge small arguments.",
                            "Talk about yourself, not about them, and choose a calm time."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA).",
                        sourceEn = "Sources: Mind, Understanding anger; American Psychological Association, Control anger before it controls you."
                    ),
                    GuideRead(
                        id = "anger_abuse_line",
                        titleAr = "الخناق ولا الإساءة: الفرق اللي لازم تعرفه",
                        titleEn = "Conflict or abuse: the line you need to know",
                        minutes = 3,
                        bodyAr = listOf(
                            "كل العلاقات فيها خلاف. لكن مش كل خلاف إساءة، والفرق بينهم مش في الصوت العالي بس، الفرق في التوازن والخوف.",
                            "خلاف عادي: الاتنين بيقولوا رأيهم، وممكن يزعقوا، وبعدين يهدوا ويتكلموا. كل واحد بيقدر يقول لأ. مفيش حد بيخاف من التاني.",
                            "إساءة: طرف بيستخدم الغضب أو التهديد عشان يسيطر. علاماتها: تخويف، تهديد، إهانة متكررة، منع الفلوس، التحكم في الخروج والموبايل، إيذاء بدني، أو تهديد بإيذاء نفسه لو سابته.",
                            "وفيه علامة مهمة: الخوف. لو بتعدّل كلامك عشان متولّعش رد فعل، أو بتخبي حاجات صغيرة، أو بتحس إنك ماشي على قشر بيض، ده مش حساسية، ده مؤشر.",
                            "ولو إنت اللي بتعمل الحاجات دي، الاعتراف بيها أول خطوة. الغضب اللي بيتحول لسيطرة مش بيخف بالوقت، وبيأذي اللي حواليك حتى لو كنت بتحبهم.",
                            "في الحالة دي المساعدة مش كلام تحفيزي. محتاج مختص، وممكن تحتاج خطة سلامة للطرف التاني، ومكان آمن لو في خطر.",
                            "مثال يوضح الفرق: اتنين بيتخانقوا على الفلوس. صوتهم عالي، وبعدين واحد قال خلاص نتفق بكرة، والاتنين هديوا. ده خلاف. في حالة تانية واحد بيقول للتاني إنت مش هتخرج من البيت غير بإذني، وبيفتش موبايله كل يوم. ده مش خلاف على الفلوس، ده سيطرة، والفلوس مجرد الأداة.",
                            "ولو مش متأكد إنت في أنهي حالة، اسأل نفسك تلات أسئلة: هل أقدر أقول لأ من غير خوف؟ هل أقدر أتكلم مع حد برّه العلاقة عن اللي بيحصل؟ هل بقيت بعدّل كلامي عشان أمنع رد فعل؟ لو واحد من التلاتة إجابته بتخوّفك، ده مؤشر محتاج وقفة جدية، مش استنكار.",
                            "ولو إنت اللي بتعمل الحاجات دي، فيه خبر مهم: الغضب اللي بيتحول لسيطرة مش بيخف لوحده، وبيزيد كل مرة حد يسكت. الاعتراف مش نهاية الموضوع، ده بدايته، ومحتاج مختص مش نية طيبة بس. ولو في خطر دلوقتي، الأمان الأول: مكان آمن، وحد يعرف، ورقم طوارئ.",
                            "ولو لقيت نفسك في علاقة فيها إساءة، أول حاجة مش قرار كبير، أول حاجة معلومة: اكتب في مكان آمن أرقام مهمة، وحد تثق فيه يعرف اللي بيحصل. الخطة الصغيرة دي بتفرق وقت الأزمة، لأن وقت الخطر الواحد مش بيفكر بوضوح.",
                            "وتاني حاجة: متوعدش نفسك إنك هتسيبه بكرة وخلاص. القرارات الكبيرة في العلاقات المؤذية بتاخد وقت، واللي بيساعد إنك تحدد خطوة واحدة صغيرة النهاردة: مكالمة، أو زيارة، أو كلام مع جهة مختصة.",
                            "وتالت حاجة، وده للطرف اللي بيسيطر: التوقف مش بيحصل بالإرادة لوحدها. محتاج برنامج مختص للتعامل مع الغضب والسيطرة. والاعتذار مش بديل عن التغيير، خصوصًا لو الطرف التاني خايف.",
                            "ولو إنت في علاقة فيها إساءة، متحاولش تصلّحها لوحدك. اتكلم مع حد برّه العلاقة أو مع جهة مختصة، ولو في خطر فوري اتصل بالطوارئ."
                        ),
                        bodyEn = listOf(
                            "Every relationship has conflict. But not every conflict is abuse, and the difference is not volume, it is balance and fear.",
                            "Ordinary conflict: both people say what they think, voices may rise, then it settles and they talk. Each can say no. Nobody is afraid of the other.",
                            "Abuse: one person uses anger or threats to control. Signs include intimidation, threats, repeated humiliation, controlling money, controlling who you see and your phone, physical harm, or threatening to hurt themselves if you leave.",
                            "One sign matters most: fear. If you edit what you say to avoid a reaction, hide small things, or feel you are walking on eggshells, that is not sensitivity, it is a signal.",
                            "If you are the one doing these things, admitting it is the first step. Anger that turns into control does not fade with time, and it hurts the people around you even when you love them.",
                            "In that case help is not motivational talk. It needs a professional, and the other person may need a safety plan and a safe place if there is danger.",
                            "An example shows the difference: two people argue about money. Voices rise, then one says let us agree tomorrow, and both calm down. That is conflict. In another home, one says you do not leave this house without my permission and searches the other's phone daily. That is not an argument about money, it is control, and money is only the tool.",
                            "If you are unsure which one you are in, ask three questions: can I say no without fear? can I talk to someone outside the relationship about what happens? have I started editing my words to prevent a reaction? If any answer frightens you, that is a signal worth a serious pause, not dismissal.",
                            "And if you are the one doing these things, here is the important part: anger that turns into control does not fade on its own, it grows each time someone goes quiet. Admitting it is not the end of the matter, it is the start, and it needs a professional rather than good intentions alone. If there is danger right now, safety first: a safe place, someone who knows, and an emergency number.",
                            "If you find yourself in a relationship with abuse, the first thing is not a big decision, it is information: keep important numbers somewhere safe, and make sure one person you trust knows what is happening. That small plan matters in a crisis, because in danger nobody thinks clearly.",
                            "Second: do not promise yourself you will leave tomorrow and be done. Big decisions in harmful relationships take time, and what helps is naming one small step today: a call, a visit, or a conversation with a specialist service.",
                            "Third, for the person doing the controlling: stopping does not happen through willpower alone. It needs a professional programme for anger and control. An apology is not a substitute for change, especially when the other person is afraid.",
                            "If you are in a relationship with abuse, do not try to repair it alone. Talk to someone outside it or to a specialised service, and if there is immediate danger call emergency services."
                        ),
                        summaryAr = listOf(
                            "الخلاف العادي فيه رأيين وخوف صفر، والإساءة فيها سيطرة وخوف.",
                            "العلامة الأهم إنك بتعدّل كلامك خوفًا من رد الفعل.",
                            "الإساءة محتاجة مختص وخطة سلامة، مش محاولة إصلاح لوحدك."
                        ),
                        summaryEn = listOf(
                            "Ordinary conflict has two opinions and no fear; abuse has control and fear.",
                            "The clearest sign is editing what you say to avoid a reaction.",
                            "Abuse needs a professional and a safety plan, not a solo repair attempt."
                        ),
                        sourceAr = "المصدر: صفحة Understanding anger على موقع Mind، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: Mind, Understanding anger; NHS, Get help with anger."
                    )
                )
            ),
            GuideTopic(
                id = "anger_work",
                titleAr = "الغضب في الشغل",
                titleEn = "Anger at work",
                reads = listOf(
                    GuideRead(
                        id = "anger_at_work",
                        titleAr = "الغضب في الشغل",
                        titleEn = "Anger at work",
                        minutes = 2,
                        bodyAr = listOf(
                            "الشغل مكان خطر للغضب: ضغط، تعامل مع ناس، وقواعد مش من عندك. والفرق إن الغضب في الشغل بيكلّفك حاجة ملموسة: سمعتك، وعلاقاتك، وممكن شغلك نفسه.",
                            "أول حاجة: مفيش رد في اللحظة. أي رسالة أو إيميل بتكتبه وإنت غضبان، اكتبه وسيبه Draft. راجع بعد ساعة. أغلب اللي هتحذفه كان هيكلفك كتير.",
                            "تاني حاجة: حوّل الشكوى لحاجة قابلة للتنفيذ. بدل ما تقول ده مش معقول، قول: عايز أفهم إيه المطلوب بالظبط وإيه الموعد. الجملة التانية بتوصلك لحل، والأولى بتوصلك لخناقة.",
                            "تالت حاجة: اختار المعركة. مش كل تعليق يستحق رد. اسأل نفسك: هل ده هيأثر على شغلي بعد شهر؟ لو لأ، سيبه.",
                            "رابع حاجة: خد مساحة صغيرة. خمس دقايق مشي، أو طلعة سلم، أو ماية. الجسم لما يهدى، القرار بيتحسن.",
                            "خامس حاجة: لو المشكلة متكررة مع نفس الشخص أو نفس النوع من المواقف، اتعامل معاها كنمط: اتكلم مع المسؤول، أو اطلب تغيير في التوزيع، أو وثّق اللي بيحصل.",
                            "مثال: مديرك كتب في شات الفريق إن الشغل اللي عملته متأخر، وإنت عارف إن التأخير سببه بيانات جت متأخر. أول رد بييجي في دماغك حاد. لو كتبته وبعتّه، خسرت المعركة قبل ما تبدأ، لأن اللي هيوصل هو أسلوبك مش حقيقتك. لو كتبته في المسودة وسبته ساعة، هتلاقي نفسك بتكتب نسخة أقصر وأقوى: الشغل كان جاهز يوم كذا، والبيانات وصلت يوم كذا، وأقدر أظبط المواعيد لو التوريد اتحسن.",
                            "وخد قاعدة عملية: في الشغل الغضب بيتقيّم بنتيجته مش بشدته. قبل أي رد اسأل نفسك سؤال واحد: إيه اللي عايز أوصله بعد ما أتكلم؟ لو الجواب واضح، اكتب الجملة اللي توصله. ولو مش واضح، اسكت وارجع بعد شوية. الصمت المؤقت أرخص بكتير من كلمة بتفضل في ملفك.",
                            "ولو لقيت نفسك بتغضب من نفس النوع من المواقف كل أسبوع، ده مش غضب، ده نمط محتاج حل هيكلي: وضوح في المهام، أو حدود في المواعيد، أو كلام مع المسؤول. الغضب المتكرر بيبقى إشارة إن في حاجة في النظام محتاجة تتغير، مش إنك محتاج تتحمل أكتر.",
                            "وسادس حاجة: لو الشغل نفسه بقى مؤذي — تنمّر، إهانة، ساعات مستحيلة، تهديد مستمر — ده مش موضوع غضب، ده موضوع شغل محتاج قرار. اطلب مساعدة، ومتخليش الغضب يبقى العَرَض اللي بتتعامل معاه بدل السبب."
                        ),
                        bodyEn = listOf(
                            "Work is dangerous ground for anger: pressure, people, and rules you did not write. The difference is that anger at work costs something concrete: your reputation, your relationships, and possibly the job.",
                            "First: no replies in the moment. Any message or email written while angry should sit in drafts. Review it in an hour. Most of what you would have deleted would have cost you.",
                            "Second: turn the complaint into something actionable. Instead of this is absurd, say: I want to understand exactly what is needed and by when. The second sentence gets you a solution, the first gets you a fight.",
                            "Third: choose your battles. Not every comment deserves a reply. Ask whether it will matter to your work in a month. If not, let it go.",
                            "Fourth: take a small break. Five minutes walking, a flight of stairs, water. When the body settles, decisions improve.",
                            "Fifth: if the problem repeats with the same person or the same kind of situation, treat it as a pattern: talk to whoever is responsible, ask for a change in the setup, or document what is happening.",
                            "An example: your manager writes in the team chat that your work was late, and you know the delay came from data that arrived late. The first reply in your head is sharp. If you send it, you lose before you start, because what arrives is your tone, not your facts. If you write it and leave it an hour, you will write a shorter, stronger version: the work was ready on this date, the data arrived on that date, and I can protect the dates if the supply improves.",
                            "Take a practical rule: at work, anger is judged by its result, not its intensity. Before any reply ask one question: what do I want to land after I speak? If the answer is clear, write the sentence that lands it. If it is not clear, wait. A short silence costs far less than a line that stays in your file.",
                            "If the same kind of situation sets you off every week, that is not anger, it is a pattern that needs a structural fix: clear tasks, protected hours, or a conversation with the person in charge. Repeated anger is a signal that something in the setup needs to change, not that you need to endure more.",
                            "Sixth: if the job itself has become harmful, with bullying, humiliation, impossible hours or constant threats, that is not an anger problem, that is a job decision. Get help, and do not let anger become the symptom you treat instead of the cause."
                        ),
                        summaryAr = listOf(
                            "الغضب في الشغل بيكلّف سمعتك وعلاقاتك، فالقرار فيه أهم من الرد.",
                            "اكتب الرد وسيبه Draft، وحوّل الشكوى لحاجة قابلة للتنفيذ.",
                            "لو المشكلة نمط متكرر، تعامل معاها كنمط مش كموقف."
                        ),
                        summaryEn = listOf(
                            "Anger at work costs your reputation and relationships, so the decision matters more than the reply.",
                            "Write the reply and leave it in drafts; turn the complaint into something actionable.",
                            "If the problem repeats, treat it as a pattern, not an incident."
                        ),
                        sourceAr = "المصدر: صفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA)، وصفحة Get help with anger على موقع NHS.",
                        sourceEn = "Sources: American Psychological Association, Control anger before it controls you; NHS, Get help with anger."
                    ),
                    GuideRead(
                        id = "anger_boss",
                        titleAr = "لما مديرك هو اللي بيولّعك",
                        titleEn = "When your manager is the trigger",
                        minutes = 2,
                        bodyAr = listOf(
                            "فيه نوع غضب خاص بالشغل: الغضب من اللي فوقك. لأنه مش متاح لك ترد، ومش متاح لك تخرج، ومش متاح لك تتكلم بحرية.",
                            "الغضب في الحالة دي بياخد شكل تاني: جسمك بيتوتر قبل الاجتماعات، وبتصحى بتفكر في الشغل، وبتلاقي نفسك بتتكلم عنه مع نفسك في العربية.",
                            "أول خطوة إنك تفرّق بين أسلوب مزعج وإساءة. مدير صوته عالي ومش منظم ده مزعج. مدير بيهينك قدام الناس، أو بيخوفك، أو بيستخدم سلطته عشان يذلك، ده إساءة ومحتاجة تصعيد أو تغيير مكان.",
                            "تاني خطوة: وثّق. اكتب التاريخ واللي حصل واللي اتقال، بنفسك، من غير تعليق. التوثيق بيديك حقيقة بدل إحساس، وده بيقلل الغضب لأنه بيرجع لك التحكم.",
                            "تالت خطوة: حدد طلبك. هل عايز تغيير أسلوب؟ تغيير توزيع؟ نقل؟ خروج؟ لما تكون عارف اللي عايزه، الكلام بيبقى أوضح وأهدى.",
                            "رابع خطوة: اختار الطريق الصح. الكلام المباشر مع المدير لو ده ممكن، أو مع قسم الموارد البشرية، أو مع اللي فوقه. ولو مفيش طريق جوّه الشركة، فده معلومة عن الشركة، مش عنك.",
                            "خامس خطوة: اهتم بصحتك. الغضب المزمن من الشغل بيأثر على النوم والضغط، وده مش رفاهية. ولو بقى بيأثر على صحتك، القرار بيبقى اسمه حماية نفسك.",
                            "مثال: مديرك بيصحح شغلك قدام الفريق بأسلوب ساخر. إنت مش قادر ترد، ومش قادر تسكت من غير ما تحس بالذل. الرد في اللحظة غالبًا مش في صالحك، لكن الصمت الكامل برضه بيكلّفك. اللي بينفع إنك تجهز جملة واحدة هادية تستخدمها في اللحظة، زي: أقدر أراجع ده وأرد عليك بعد الاجتماع. الجملة دي بتوقف الموقف من غير خناقة، وبتديك وقت.",
                            "وبعدين فيه شغل بعد الموقف: اكتب في ملف عندك التاريخ واللي اتقال بالحرف، من غير تعليق. مش للشكوى، للوضوح. لما يبقى عندك عشر ملاحظات مكتوبة، الكلام مع الموارد البشرية أو مع اللي فوقه بيبقى مختلف تمامًا، لأنك بتتكلم بحقائق مش بإحساس. وبعدها اطلب حاجة محددة: تغيير طريقة التقييم، أو اجتماع أسبوعي واضح، أو نقل فريق.",
                            "وحاجة لازم تتقال: لو المدير بيهينك أو بيخوفك أو بيستخدم سلطته عشان يذلك، ده مش أسلوب إدارة وحش، ده تنمّر، ومش مسؤوليتك تصلّحه لوحدك. ولو جسمك بقى بيعمل أعراض قبل الشغل، زي صداع أو مغص أو أرق، ده مش خوف عادي، ده إشارة إن التكلفة بقت صحية مش مهنية.",
                            "ولو بقيت بتخاف تروح الشغل، أو بتفكر في الشغل طول الوقت، أو حسيت إنك مش قادر تكمل، اكلم مختص. ده مش ضعف، ده إدارة ضرر."
                        ),
                        bodyEn = listOf(
                            "There is a specific work anger: anger at the person above you. Because you cannot answer back, cannot leave, cannot speak freely.",
                            "It takes a different shape: your body tightens before meetings, you wake up thinking about work, and you argue with them in your head in the car.",
                            "First, separate an annoying style from abuse. A loud, disorganised manager is annoying. A manager who humiliates you in front of others, frightens you, or uses power to degrade you is abuse, and that needs escalation or a change of place.",
                            "Second, document. Write the date, what happened and what was said, in your own words, without commentary. Documentation gives you facts instead of feelings, and that reduces anger because it returns control to you.",
                            "Third, define your request. Do you want a change of style, a change of allocation, a transfer, an exit? When you know what you want, the conversation is clearer and calmer.",
                            "Fourth, choose the right route: direct conversation if possible, human resources, or the person above them. And if there is no route inside the company, that is information about the company, not about you.",
                            "Fifth, look after your health. Chronic work anger affects sleep and blood pressure, and that is not a luxury. If it is affecting your health, the decision is called protecting yourself.",
                            "An example: your manager corrects your work in front of the team with a sarcastic edge. You cannot answer back, and you cannot stay quiet without feeling humiliated. Replying in the moment usually costs you, but total silence costs you too. What helps is preparing one calm sentence to use in the moment, such as: I can review that and come back to you after the meeting. It stops the moment without a fight and buys you time.",
                            "Then there is the work after the moment: keep a private note with the date and the exact words, no commentary. Not for a complaint, for clarity. Once you have ten written notes, the conversation with HR or with your manager's manager is completely different, because you are speaking in facts rather than feelings. Then ask for something specific: a change in how reviews are done, a clear weekly meeting, or a team move.",
                            "One thing has to be said: if a manager humiliates you, frightens you, or uses authority to degrade you, that is not poor management style, it is bullying, and fixing it is not your job alone. And if your body has started producing symptoms before work, such as headaches, stomach pain or insomnia, that is not ordinary nerves, it is a signal that the cost has become health, not career.",
                            "If you have started dreading going to work, thinking about it constantly, or feeling you cannot continue, speak to a professional. That is not weakness, that is harm reduction."
                        ),
                        summaryAr = listOf(
                            "الغضب من اللي فوقك بياخد شكل توتر جسمي وتفكير دايم.",
                            "فرّق بين أسلوب مزعج وإساءة، ووثّق اللي بيحصل بتاريخه.",
                            "حدد طلبك، واختار الطريق: كلام مباشر أو تصعيد أو تغيير مكان."
                        ),
                        summaryEn = listOf(
                            "Anger at the person above you shows up as body tension and constant thinking.",
                            "Separate an annoying style from abuse, and document what happens with dates.",
                            "Define your request and choose the route: direct talk, escalation, or moving."
                        ),
                        sourceAr = "المصدر: صفحة Control anger before it controls you على موقع الجمعية الأمريكية لعلم النفس (APA)، وصفحة Understanding anger على موقع Mind.",
                        sourceEn = "Sources: American Psychological Association, Control anger before it controls you; Mind, Understanding anger."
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
                        minutes = 3,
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
                            "مثال لأول جلسة: مش لازم تجهز مقدمة. تقدر تبدأ بـ أنا بعصب بسرعة وده بيأثر على بيتي، وعايز أعرف أتعامل إزاي. المختص بيسأل بعدها عن المدة والمواقف والأثر، ومش بيحكم. الجلسة الأولى غالبًا تعريف وتقييم، مش علاج، ومش لازم تخرج منها بخطة كاملة.",
                            "وفيه أسئلة عملية بتوقف ناس كتير عن الخطوة: التكلفة، والسرية، وهل الكلام هيطلع برّه. في مصر وعدد من الدول القانون بيمنع إفشاء سر المهنة إلا في حالات خطر محددة. اسأل عن السرية في أول دقيقة، السؤال ده حقك ومش عيب.",
                            "ولو مش قادر على جلسة خاصة دلوقتي، فيه بدائل: دكتور الأسرة، أو خدمة استشارات في الجامعة لو إنت طالب، أو خط دعم نفسي. المهم إنك متسيبش الموضوع مستني لحد ما يحصل موقف كبير.",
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
                            "An example of a first session: you do not need a prepared speech. You can start with I get angry fast and it affects my home, and I want to know how to handle it. The professional then asks about duration, incidents and impact, without judgement. The first session is usually an introduction and assessment, not treatment, and you do not have to leave with a full plan.",
                            "Practical questions stop many people from taking the step: cost, confidentiality, and whether what you say leaves the room. In Egypt and many countries the law protects professional confidentiality except in defined cases of risk. Ask about confidentiality in the first minute, that question is your right.",
                            "If private sessions are out of reach right now, there are alternatives: your family doctor, a university counselling service if you are a student, or a mental health helpline. The point is not to leave it waiting until a big incident happens.",
                            "If you fear you will hurt someone right now: leave the situation, put distance between you and anything that could cause harm, and call someone you trust or your local emergency number. If a child or anyone else is at risk, do not leave them alone."
                        ),
                        summaryAr = listOf(
                            "اطلب مساعدة لو الغضب بيأذي حد أو بيخوّف اللي حواليك.",
                            "اطلبها كمان لو بقيت بتتجنب مواقف أو بتشرب عشان تهدى.",
                            "العلاج بيتعلّم مهارات، ومفيش دوا للغضب بيتاخد لوحده."
                        ),
                        summaryEn = listOf(
                            "Ask for help if anger is hurting someone or frightening people around you.",
                            "Also ask if you are avoiding situations or drinking to calm down.",
                            "Treatment teaches skills, and there is no stand-alone anger pill."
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
                        minutes = 3,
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
                            "مثال يوضح الفرق: واحد عنده تسليم شغل بكرة، جسمه مشدود، بينام متأخر، وبعد التسليم بيرجع طبيعي في يوم. ده ضغط حاد، وبينتهي. واحد تاني عنده نفس الشد من تمان شهور، بقى بيفكر في الشغل في كل وقت، ونومه بقى خفيف، ومزاجه بقى واطي. دي مش نفس الحاجة، والطريقة مختلفة: الأول محتاج ترتيب مؤقت، والتاني محتاج تغيير في الأساس.",
                            "وأول أداة عملية: اكتب أسبوع. في آخر كل يوم حدد أعلى لحظة ضغط، وإيه اللي حصل قبلها بساعة، وإيه اللي عملته. مش مطلوب تحليل، مطلوب رصد. بعد أسبوع هتلاقي نمط: وقت معين، شخص معين، نوع مهمة معين. النمط ده هو أول حاجة تقدر تغيرها، وهو أصعب حاجة تلاحظها وإنت في النص.",
                            "تخيل إن جسمك عنده إنذار. الإنذار بيدق لما في خطر، وده مفيد. المشكلة إن الإنذار عند كتير من الناس بيدق على حاجات مش خطر حقيقي: إيميل، رسالة، اجتماع. الجسم مش بيفرق كتير بين تهديد حقيقي وضغط يومي، فبيرد بنفس الطريقة: قلب أسرع، تنفس أسرع، وعضلات مشدودة. لما ده يتكرر كل يوم، الجسم بيبقى شغال على الإنذار طول الوقت، وده اللي بيتعب.",
                            "والفرق بين الضغط والقلق إن الضغط ليه سبب خارجي واضح، والقلق ممكن ييجي من غير سبب ظاهر. الاتنين بيتداخلوا، ومش مطلوب منك تفرق بينهم لوحدك، المهم توصف اللي بيحصل بدقة لو احتجت مختص.",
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
                            "An example shows the difference: one person has a deadline tomorrow, their body braces, they sleep late, and a day after the deadline they are back to normal. That is acute stress, and it ends. Another person has had the same tension for eight months, thinks about work constantly, sleeps lightly, and their mood has dropped. That is not the same thing, and the response differs: the first needs temporary order, the second needs a change at the base.",
                            "The first practical tool is to write down one week. At the end of each day, mark the highest stress moment, what happened in the hour before it, and what you did. No analysis needed, just tracking. After a week you will find a pattern: a certain hour, a certain person, a certain kind of task. That pattern is the first thing you can change, and the hardest thing to notice while you are inside it.",
                            "Think of your body as having an alarm. It sounds when there is danger, and that is useful. The problem is that for many people the alarm goes off at things that are not real danger: an email, a message, a meeting. The body does not tell the difference well between a real threat and daily pressure, so it responds the same way: faster heart, faster breathing, tense muscles. When that repeats daily, the body runs on the alarm all the time, and that is what wears you down.",
                            "Stress has a clear external cause; anxiety can arrive without an obvious one. They overlap, and you are not required to sort them out alone. What matters is describing what happens accurately if you see a professional.",
                            "If stress is constant enough to block sleep, work or being around people, this is not a moment for more patience. It is a moment to speak to a doctor or a professional."
                        ),
                        summaryAr = listOf(
                            "الضغط رد فعل طبيعي على موقف صعب، مش ضعف فيك.",
                            "شوية منه بيفيد وبيخلّيك منجز، والكتر منه بيستنزف.",
                            "شكله بيختلف من واحد للتاني، فاعرف شكله عندك إنت."
                        ),
                        summaryEn = listOf(
                            "Stress is a natural response to a hard situation, not weakness.",
                            "A little helps you perform; too much drains you.",
                            "It looks different in each person, so learn its shape in you."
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
                        summaryAr = listOf(
                            "الجسم بيطلع أدرينالين وكورتيزول فبيبقى في حالة استنفار.",
                            "العلامات: صداع، شد عضلي، مشاكل هضم، نوم متلخبط، وتركيز ضعيف.",
                            "الضغط المزمن بيأثر على المناعة والقلب والمزاج، مش إحساس بس."
                        ),
                        summaryEn = listOf(
                            "The body releases adrenaline and cortisol and stays on alert.",
                            "Signs: headaches, muscle tension, digestion trouble, broken sleep, poor focus.",
                            "Chronic stress affects immunity, the heart and mood; it is not just a feeling."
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
                        summaryAr = listOf(
                            "الضغط بيرجع لسبب برّه وبيخف لما الموقف يتحل.",
                            "القلق من جوه وبيقعد حتى لو مفيش خطر حالي.",
                            "لو الإحساس مستمر من غير سبب واضح، ده أقرب للقلق ومحتاج تقييم."
                        ),
                        summaryEn = listOf(
                            "Stress points to an outside cause and eases when it resolves.",
                            "Anxiety is internal and stays even with no current threat.",
                            "If it persists with no clear cause, it looks more like anxiety and deserves assessment."
                        ),
                        sourceAr = "المصدر: صفحة I'm So Stressed Out على موقع NIMH، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: NIMH, I am So Stressed Out; World Health Organization, Stress."
                    ),
                    GuideRead(
                        id = "stress_acute_chronic",
                        titleAr = "الضغط الحاد والضغط المزمن",
                        titleEn = "Acute stress and chronic stress",
                        minutes = 2,
                        bodyAr = listOf(
                            "الضغط مش نوع واحد. فيه ضغط قصير بيخلص، وضغط طويل بيفضل، والفرق بينهم هو اللي بيحدد تأثيره على صحتك.",
                            "الضغط الحاد هو اللي بييجي في موقف: مقابلة، امتحان، خناقة، حادثة. الجسم بيستنفر، وبعد ما الموقف يخلص بيرجع لطبيعته. ده مفيد في موضعه، وبينتهي.",
                            "الضغط المزمن هو اللي بيفضل أسابيع أو شهور: شغل مرهق، فلوس، مرض، علاقة متعبة، أو رعاية حد. الجسم بيفضل في حالة استنفار نصّية، ومفيش وقت للرجوع.",
                            "الضغط المزمن هو اللي بيرتبط بالأمراض: ضغط الدم، مشاكل القلب، السكر، ضعف المناعة، واضطرابات النوم والمزاج. منظمة الصحة العالمية بتقول إنه ممكن يزوّد استخدام التدخين والكحول، ويسوّء حالات صحية موجودة.",
                            "وفيه نوع تالت بيسموه الضغط الصدمي: حدث كبير مرة واحدة، زي فقد أو حادثة. ده ممكن يفضل في الجسم سنين على شكل ذكريات واستنفار، ومحتاج علاج متخصص.",
                            "عشان كده السؤال المهم مش هل عندي ضغط، السؤال: الضغط ده بيخلص ولا بيفضل؟ لو بيفضل من شهور، فالتعامل معاه بيبقى مختلف عن إدارة يوم صعب.",
                            "ولو الضغط المزمن معاه أعراض جسمية مستمرة أو مزاج واطي أو أرق، اكلم دكتور. ده مش ضعف، ده جسمك بيقولك إن الحِمل زاد عن طاقته."
                        ),
                        bodyEn = listOf(
                            "Stress is not one thing. There is short stress that ends, and long stress that stays, and the difference decides what it does to your health.",
                            "Acute stress arrives with a situation: an interview, an exam, an argument, an accident. The body goes on alert, and when the situation ends it returns to normal. It is useful in its place and it ends.",
                            "Chronic stress stays for weeks or months: exhausting work, money, illness, a draining relationship, caring for someone. The body sits half on alert with no time to come down.",
                            "Chronic stress is the one linked to disease: blood pressure, heart problems, diabetes, weaker immunity, sleep and mood disorders. The World Health Organization notes it can increase smoking and alcohol use and worsen existing conditions.",
                            "There is a third kind, traumatic stress: one large event such as a loss or an accident. It can stay in the body for years as memories and alertness, and it needs specialised treatment.",
                            "So the important question is not whether you have stress, it is whether this stress ends or stays. If it has been there for months, handling it is different from managing one hard day.",
                            "If chronic stress comes with ongoing physical symptoms, low mood or insomnia, see a doctor. That is not weakness, your body is telling you the load is beyond its capacity."
                        ),
                        summaryAr = listOf(
                            "فيه ضغط بيخلص مع الموقف، وضغط بيفضل شهور.",
                            "المزمن هو اللي بيرتبط بضغط الدم والقلب والمناعة والنوم.",
                            "السؤال المهم: الضغط ده بيخلص ولا بيفضل؟"
                        ),
                        summaryEn = listOf(
                            "Some stress ends with the situation; some stays for months.",
                            "The chronic kind is linked to blood pressure, the heart, immunity and sleep.",
                            "The key question: does this stress end or stay?"
                        ),
                        sourceAr = "المصدر: صفحة Stress على موقع منظمة الصحة العالمية، وصفحة I'm So Stressed Out على موقع NIMH.",
                        sourceEn = "Sources: World Health Organization, Stress; NIMH, I am So Stressed Out."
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
                        summaryAr = listOf(
                            "الضغط نادرًا مصدر واحد، غالبًا كذا حاجة شغالة في نفس الوقت.",
                            "اكتب المصادر واسأل عن كل واحد: في إيدي أغيرها ولا لأ؟",
                            "اللي مش في إيدك محتاج تغيّر تعاملك معاه، مش تحاول تغيره."
                        ),
                        summaryEn = listOf(
                            "Stress is rarely one source; usually several are running at once.",
                            "Write them down and ask of each: can I change this or not?",
                            "What you cannot change needs a different way of carrying it."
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
                        summaryAr = listOf(
                            "جزء من الضغط بيتولد من معاييرك ومن قولك أيوه لكل حاجة.",
                            "المقارنة بالناس على الشاشة بتخليك متأخر دايمًا.",
                            "حدد أهم ٣ حاجات في اليوم، والباقي كماليات."
                        ),
                        summaryEn = listOf(
                            "Part of stress comes from your own standards and saying yes to everything.",
                            "Comparing yourself to people on a screen keeps you permanently behind.",
                            "Name the three things that matter today; the rest is optional."
                        ),
                        sourceAr = "المصدر: صفحة Managing stress and building resilience على موقع Mind، وصفحة Stress symptoms على موقع Mayo Clinic.",
                        sourceEn = "Sources: Mind, Managing stress and building resilience; Mayo Clinic, Stress symptoms."
                    ),
                    GuideRead(
                        id = "stress_work",
                        titleAr = "لما الشغل يبقى دايم",
                        titleEn = "When work never stops",
                        minutes = 2,
                        bodyAr = listOf(
                            "فيه نوع شغل مش بينتهي: الموبايل فيه رسايل، والإيميلات بتوصل بالليل، ومفيش حد بيقفل. المشكلة إن الجسم مش بيعرف يفرّق بين شغل وشغل، فبيفضل مستنفر.",
                            "أول أثر بيبان في النوم: بتنام متأخر لأن دماغك لسه شغال، وبتصحى بدري لأن أول حاجة في دماغك حاجة متأخرة في الشغل.",
                            "تاني أثر: الإنهاك. لما الشغل يبقى مستمر، الإنتاجية بتنزل مش بتزيد، والأخطاء بتزيد، والتركيز بيقل. ده مش كلام تحفيزي، ده اللي بيحصل في الجسم.",
                            "اللي بيساعد: حدود واضحة، مش نوايا. وقت معين بعد كده مفيش شغل، ولو مش ممكن كل يوم، خليه ٣ أيام في الأسبوع. وحدد إشعارات الشغل في الموبايل بدل ما تسيبها مفتوحة.",
                            "وفيه حاجة اسمها إغلاق اليوم: ٥ دقايق تكتب فيها اللي خلص، واللي باقي، وأول حاجة هتعملها بكرة. الكتابة دي بتقفل الدايرة، وبتقلل التفكير الليلي.",
                            "ولو الشغل بيطلب منك أكتر من طاقتك بشكل مستمر، ده مش مشكلة تنظيم وقت، ده مشكلة حمل عمل. اطلب تغيير، أو اتكلم مع المسؤول، أو فكر في بديل. صحتك مش قابلة للتعويض.",
                            "ولو لقيت نفسك بتشتغل عشان تتجنب إحساس تاني، أو مش قادر تبطّل حتى في الأجازة، ده نمط محتاج وقفة. اكلم مختص أو حد قريب يسمعك."
                        ),
                        bodyEn = listOf(
                            "Some work never ends: messages on the phone, emails at night, nobody shutting it down. The body cannot tell one work from another, so it stays on alert.",
                            "The first effect shows in sleep: you go to bed late because your mind is still running, and wake early because the first thing in your head is something overdue.",
                            "Second: exhaustion. When work is constant, productivity falls rather than rises, mistakes increase and focus drops. That is not motivational talk, it is what happens in the body.",
                            "What helps is boundaries, not intentions. A time after which there is no work, and if not every day, then three days a week. Turn work notifications off rather than leaving them open.",
                            "There is also a closing ritual: five minutes writing what got done, what is left, and the first thing tomorrow. That closes the loop and cuts the night-time thinking.",
                            "If work consistently demands more than your capacity, that is not a time-management problem, it is a workload problem. Ask for a change, talk to whoever is responsible, or consider an alternative. Your health has no replacement.",
                            "If you notice you work to avoid another feeling, or you cannot stop even on holiday, that is a pattern that needs a pause. Speak to a professional or to someone close who will listen."
                        ),
                        summaryAr = listOf(
                            "لما الشغل مبيخلصش، الجسم بيفضل مستنفر والنوم بيتلخبط.",
                            "حدود واضحة أحسن من نوايا: وقت معين بعد كده مفيش شغل.",
                            "لو الحمل أكبر من طاقتك بشكل مستمر، دي مشكلة شغل مش تنظيم وقت."
                        ),
                        summaryEn = listOf(
                            "When work never ends, the body stays on alert and sleep breaks.",
                            "Clear boundaries beat intentions: a time after which work stops.",
                            "If the load consistently exceeds your capacity, that is a work problem, not time management."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Managing stress and building resilience على موقع Mind.",
                        sourceEn = "Sources: NHS, Get help with stress; Mind, Managing stress and building resilience."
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
                        minutes = 3,
                        bodyAr = listOf(
                            "لما الضغط يعلّي، الجسم بيدخل حالة استنفار: قلب أسرع، نفس قصير، عضلات مشدودة، ودماغ مشغولة. أسرع طريقة تنزّل الحالة دي مش التفكير ولا الكلام مع نفسك، لكن الجسم نفسه. عشان كده التهدئة السريعة بتشتغل في دقايق، مش في نص ساعة.",
                            "خلينا نشوف مثال. عندك مقابلة بعد عشر دقايق، وإيدك بترتجف وفمك ناشف ودماغك فاضية. لو قعدت تقول لنفسك اهدى، مش هيحصل حاجة، لأن الجسم لسه في حالة إنذار. اللي بيفرق إنك تعمل حاجة في الجسم نفسه: نفس أطول، وحركة، وتغيير في درجة الحرارة.",
                            "الخطوة الأولى: النفس. شهيق من الأنف ٤ ثواني، وزفير من الفم ٦ ثواني، ٦ مرات. الزفير الأطول هو اللي بيهدي الجهاز العصبي، مش الشهيق. لو ٦ ثواني طويلة عليك، خليها ٤ و٥، المهم إن الزفير يبقى أطول من الشهيق. اعملها وإنت في مكانك من غير ما حد يلاحظ.",
                            "الخطوة التانية: الحركة. المشي السريع ١٠ لـ ٢٠ دقيقة بيصرف طاقة التوتر وبيحسّن المزاج. مش لازم جيم ولا لبس رياضي: طلوع سلم، أو مشي في الشارع، أو ترتيب البيت بحركة مستمرة. لو مش قادر تخرج، شد عضلاتك ٥ ثواني وارتخي، من الرجلين للكتفين، مرتين.",
                            "الخطوة التالتة: تغيير بسيط في الجسم. ماية باردة على الوش، أو دش، أو غسل الإيدين بماي بارد. تغيير الحرارة بيرجّع الجهاز العصبي لمستوى أهدى، وده مش كلام نظري، دي حاجة بتعملها المستشفيات مع الناس المشدودة.",
                            "وفيه قاعدة بتساعد في التمرين: دقيقتين. أي حاجة هادية بتعملها لمدة دقيقتين بتبدأ تغيّر حالة الجسم، حتى لو مش حاسس بفرق في أول ٣٠ ثانية. المشكلة إننا بنستنى الإحساس الحلو قبل ما نكمل، فبنوقف بدري وبنقول إن مفيش فايدة.",
                            "وفيه حاجات بتضحك وبتفرق: اسمع أغنية، أو اتكلم مع حد بيضحكك، أو اخرج ١٠ دقايق من المكان اللي فيه الضغط. الضحك مش تفاهة، هو بيقلل شد الجسم بسرعة، وبيقطع دايرة التفكير.",
                            "واحترس من الحاجات اللي بتحس إنها مريحة وهي بتزوّد المشكلة: ساعات على الموبايل، تدخين، شرب، أو أكل كتير. Mayo Clinic بتفرّق بين حاجة بتخليك تتحرك وحاجة بتخليك تقعد، والتانية بترفع الضغط على المدى الطويل حتى لو حسيت براحة في اللحظة.",
                            "وفيه استخدام تاني مفيد: استخدم التهدئة قبل الموقف مش بعده. لو عندك اجتماع صعب أو مكالمة بتخاف منها، اعمل دقيقتين نفس وحركة قبلها بعشر دقايق. الجسم بيدخل الموقف أهدى، والكلام بيطلع أهدى، والقرار بيبقى أحسن. الوقاية أسهل من الإطفاء.",
                            "وفيه حاجة مهمة عن التوقيت: التهدئة بتنفع أكتر لما تبدأ بدري. لو استنيت لحد ما الغضب أو الضغط يوصل لقمتهم، الجسم بقى في حالة كاملة والتمرين بيبقى أصعب. أول ما تحس بالعلامة البدري، ابدأ. الدقيقة اللي بتكسبها بدري بتوفر عليك عشر دقايق بعدين.",
                            "ولو إنت في مكان فيه ناس ومش قادر تخرج، فيه حاجات مش باينة: نفس بطيء من الأنف، شد وإرخاء عضلات اليد تحت المكتب، أو عد تنازلي من ١٠ لـ ١. كلها بتشتغل من غير ما حد يعرف إنك بتعمل حاجة.",
                            "ولو جربت التهدئة مرة وملقتش فرق، متستسلمش من أول مرة. الجسم بيتعلم بالتكرار، زي أي مهارة. جربها ٣ مرات في مواقف صغيرة وإنت مش متضايق، وبعدها استخدمها في موقف كبير. اللي بيتعلم وإنت هادي بيتنفذ وإنت مشدود.",
                            "ولو حتى بعد التهدئة جسمك فاضل مشدود ومش قادر يرتاح، وده مستمر لأسابيع، اكلم دكتور. ممكن يكون في سبب طبي زي مشكلة في الغدة أو الأنيميا أو ألم مزمن، أو حالة قلق محتاجة علاج. التهدئة مش بديل عن التشخيص.",
                            "وخد بالك إن التهدئة السريعة بتوقف النزيف مش بتحل السبب. لو نفس الضغط بيرجع كل يوم في نفس الوقت، فمحتاج كمان تغيير في التنظيم أو في الحمل نفسه، مش تمرين تنفس بس."
                        ),
                        bodyEn = listOf(
                            "When stress rises, the body goes into alert: faster heart, short breath, tight muscles, a busy mind. The fastest way down is not thinking or talking to yourself, it is the body itself, which is why quick calming works in minutes rather than half an hour.",
                            "An example: you have an interview in ten minutes, your hands are shaking, your mouth is dry and your mind is empty. Telling yourself to calm down does nothing, because the body is still on alert. What changes it is doing something to the body: a longer exhale, movement, and a change in temperature.",
                            "Step one: breathing. In through the nose for four seconds, out through the mouth for six, six times. The longer exhale settles the nervous system, not the inhale. If six is too long, use four and five, as long as the out-breath is longer. Do it where you are, without anyone noticing.",
                            "Step two: movement. A brisk 10 to 20 minute walk burns the tension and lifts mood. No gym or kit needed: stairs, a walk outside, even active tidying. If you cannot leave, tense your muscles for five seconds and release, from legs to shoulders, twice.",
                            "Step three: a small physical change. Cold water on the face, a shower, cold water on the hands. Changing temperature brings the nervous system down a level, which is why hospitals use it with people who are highly agitated.",
                            "One rule makes this stick: two minutes. Any calming action done for two minutes starts changing your body state, even if the first thirty seconds feel like nothing. The trap is waiting to feel good before continuing, then stopping early and deciding it does not work.",
                            "Things that make you laugh work too: music, a call with someone funny, ten minutes out of the place where the pressure is. Laughter is not trivial; it lowers body tension quickly and breaks the thinking loop.",
                            "Watch out for what feels soothing and makes it worse: hours on the phone, smoking, drinking, overeating. Mayo Clinic draws the line between active coping and idle coping, and the idle kind raises stress over time even when the moment feels easier.",
                            "If your body stays braced and unable to settle even after calming, for weeks, see a doctor. There may be a medical cause such as a thyroid problem, anaemia or chronic pain, or an anxiety condition that needs treatment. Calming is not a substitute for assessment.",
                            "Use it before the event too, not only after. If you have a hard meeting or a call you dread, do two minutes of breathing and movement ten minutes before it. You enter calmer, you speak calmer, and your decisions improve. Prevention is easier than firefighting.",
                            "Timing matters: calming works far better when you start early. If you wait until the stress or anger peaks, the body is fully engaged and the exercise is harder. Start at the first early sign. The minute you save early buys you ten minutes later.",
                            "If you are in a room full of people and cannot leave, there are invisible options: slow nasal breathing, clenching and releasing your hands under the desk, or counting down from ten to one. All of them work without anyone knowing you are doing anything.",
                            "And if you tried calming once and felt nothing, do not give up on the first attempt. The body learns by repetition like any skill. Use it three times in small situations when you are not upset, then use it in a big one. What you learn calm is what runs when you are braced.",
                            "And remember that fast calming stops the bleeding, it does not solve the cause. If the same pressure returns at the same time every day, that also needs a change in how the day is organised or in the load itself, not only a breathing exercise."
                        ),
                        summaryAr = listOf(
                            "أسرع تهدئة بتيجي من الجسم: نفس بطيء وحركة.",
                            "زفير أطول من الشهيق، وماية باردة، ومشي ١٠ دقايق.",
                            "ابعد عن اللي بيقعّدك ساعات، لأنه بيرفع الضغط على المدى الطويل."
                        ),
                        summaryEn = listOf(
                            "The fastest calm comes from the body: slow breathing and movement.",
                            "A longer exhale, cold water, a ten-minute walk.",
                            "Avoid what keeps you sitting for hours; it raises stress over time."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Stress symptoms على موقع Mayo Clinic.",
                        sourceEn = "Sources: NHS, Get help with stress; Mayo Clinic, Stress symptoms."
                    ),
                    GuideRead(
                        id = "stress_one_step",
                        titleAr = "خطوة واحدة: لما كل حاجة بتبان كتير",
                        titleEn = "One step: when everything feels like too much",
                        minutes = 3,
                        bodyAr = listOf(
                            "إحساس إن كل حاجة فوق طاقتك مش دايمًا معناه إن الشغل كتير فعلاً. ساعات معناه إنك شايفه كله مرة واحدة، من غير ترتيب، وده اللي بيخلي الجسم يتجمّد بدل ما يبدأ.",
                            "خلينا نشوف مثال. عندك في دماغك: فاتورة، مكالمة للدكتور، شغل متأخر، حاجة في البيت، حد زعلان منك، وحاجة محتاجة قرار. لو قعدت تفكر فيهم كلهم، هتحس إنك مش قادر تبدأ حاجة، وتقعد ساعة على الموبايل، وبعدها تلوم نفسك. الدايرة دي مش كسل، دي حمل ذهني زايد.",
                            "أول خطوة: اكتب كل حاجة في دماغك على ورق. مش عشان تخلصها، عشان تخرجها من راسك وتشوفها. الدماغ بيحتفظ بالحاجات المفتوحة وبيعيدها كل شوية من غير ما تحلها، والورق بيقفل الدايرة دي وبيحرر مساحة.",
                            "تاني خطوة: اختار حاجة واحدة بس للدلوقتي. مش أهم حاجة في الدنيا، أهم حاجة تقدر تعملها في النص ساعة الجاية. لو محتار، اختار الأسهل اللي بياخد ١٠ دقايق، لأن البدء نفسه هو اللي بيكسر الجمود.",
                            "تالت خطوة: فكّكها. لو المهمة اسمها رتب البيت، حوّلها لـ افتح الدولاب واطلع الهدوم اللي مش بلبسها. لو اسمها كلم الدكتور، حوّلها لـ افتح الموبايل وادور على رقم العيادة. المهمة الكبيرة بتوقف لأنها مش واضحة، والمهمة الصغيرة بتبدأ لأنها واضحة.",
                            "رابع خطوة: وقت محدد. ٢٠ دقيقة شغل وبعدها ٥ دقايق راحة. الجسم بيتحمل أحسن لما يعرف إن فيه نهاية قريبة، والراحة مش مكافأة، هي جزء من الشغل.",
                            "خامس خطوة: متحاولش تعمل كل حاجة في نفس الوقت. ده كلام NHS حرفيًا: متحاولش تعمل كل حاجة مرة واحدة، حط أهداف صغيرة تقدر تحققها. اللي بيحصل عكس ده: بتفتح كل الملفات، وبتقفل اليوم وإنت حاسس إنك عملت حاجات كتير وخلصت ولا حاجة.",
                            "سادس خطوة: اقفل اليوم. ٥ دقايق تكتب فيها اللي خلص، واللي باقي، وأول حاجة هتعملها بكرة. الكتابة دي بتقلل التفكير الليلي، وبتخلي الصبح يبدأ بخطوة واضحة بدل ما يبدأ بحمل.",
                            "وفيه قاعدة بتفك الجمود: ابدأ خمس دقايق بس. مش لازم تلتزم بالمهمة كلها، التزم بخمس دقايق، وبعدها قرر تكمل ولا لأ. أغلب الوقت هتكمل، لأن أصعب جزء هو الأول. المزاج مش بييجي قبل الشغل، بييجي بعد أول خمس دقايق شغل.",
                            "وفيه تفصيلة بتوقف ناس كتير: إنهم بيستنوا يكون عندهم مزاج. المزاج مش شرط للبدء، والبدء هو اللي بيجيب المزاج. جرب تقول لنفسك: مش لازم أحب ده دلوقتي، محتاج بس أبدأ خمس دقايق. الجملة دي بتشيل الحمل النفسي اللي بيمنعك.",
                            "ولو المهمة مخيفاك لأنها كبيرة أو لأنها مش واضحة، اكتب أول خطوة على ورقة قبل ما تقوم. مجرد إنك تكتب افتح اللابتوب وافتح الملف ده بيخلي الخطوة واقعية، والواقعي أسهل من المتخيل.",
                            "واحمي خطتك من المقاطعات. لو كل رسالة على الموبايل بتقطعك، حوّل الإشعارات لصامت في العشرين دقيقة دي، أو اشتغل في مكان مش فيه حد. المقاطعة مش بس بتاخد دقيقة، هي بتاخد تركيزك وترجّعك للبداية، وده اللي بيخلي اليوم يخلص من غير إنجاز.",
                            "ولو حتى الخطوة الصغيرة بتبان مستحيلة، وده مستمر مع إحساس بإن مفيش فايدة، ده ممكن يكون مزاج واطي أو قلق محتاج مساعدة. اكلم مختص بدل ما تلوم نفسك على إنك مش منجز، لأن المشكلة مش في إرادتك، المشكلة في حمل أكبر من الأدوات اللي معاك.",
                            "وفيه حاجة مهمة: لو الحِمل كله حقيقي وكبير، التنظيم بيساعد بس مش بيشيل الحاجة. ساعتها محتاج كمان تقلل الحمل نفسه: تقول لأ لحاجة، أو تطلب مساعدة، أو تأجل حاجة مش ضرورية. التنظيم مش بديل عن التخفيف."
                        ),
                        bodyEn = listOf(
                            "Feeling that everything is too much does not always mean there is too much work. Often it means you are looking at all of it at once, unsorted, and that is what freezes the body instead of starting it.",
                            "An example: in your head there is a bill, a call to the doctor, work that is late, something at home, someone upset with you, and a decision waiting. If you hold them all at once you feel unable to start anything, spend an hour on the phone, then blame yourself. That loop is not laziness, it is mental load.",
                            "First step: write everything in your head on paper. Not to finish it, but to get it out of your head and look at it. The mind keeps open loops and replays them without solving them; paper closes the loop and frees space.",
                            "Second: choose one thing for now. Not the most important thing in the world, the most doable thing in the next half hour. If unsure, pick the easiest one that takes ten minutes, because starting is what breaks the freeze.",
                            "Third: break it down. If the task is tidy the house, turn it into open the cupboard and take out the clothes I do not wear. If it is call the doctor, turn it into open the phone and find the clinic number. Big tasks stall because they are unclear; small tasks start because they are clear.",
                            "Fourth: set a limit. Twenty minutes of work, then five minutes off. The body copes better when it knows an end is near, and the break is not a reward, it is part of the work.",
                            "Fifth: do not try to do everything at once. That is the NHS wording: do not try to do everything at once, set small targets you can achieve. What usually happens is the opposite: every file open, the day over, and nothing finished.",
                            "Sixth: close the day. Five minutes writing what got done, what is left, and the first thing tomorrow. That cuts night-time thinking and lets the morning start with a clear step instead of a load.",
                            "If even the small step feels impossible, and it lasts while you feel there is no point, that can be low mood or anxiety that needs help. Speak to a professional instead of blaming yourself for not finishing, because the problem is not your willpower, it is a load bigger than the tools you have.",
                            "One rule breaks the freeze: start for five minutes only. You do not have to commit to the whole task, commit to five minutes, then decide whether to continue. Most of the time you will continue, because the hardest part is the first. The mood does not come before the work, it comes after the first five minutes of it.",
                            "One detail stops many people: waiting to be in the mood. Mood is not a requirement for starting; starting is what produces the mood. Try telling yourself: I do not have to like this now, I only have to start for five minutes. That sentence removes the weight that stops you.",
                            "If the task frightens you because it is big or unclear, write the first step on paper before you get up. Just writing open the laptop and open that file makes the step real, and real is easier than imagined.",
                            "Protect the plan from interruptions. If every message breaks you, silence notifications for those twenty minutes or work somewhere nobody can reach you. An interruption does not cost a minute, it costs your focus and returns you to the start, which is how a day ends with nothing done.",
                            "One more thing: if the load really is big, organising helps but does not remove it. Then you also need to reduce the load itself: say no to something, ask for help, or postpone what is not necessary. Organisation is not a substitute for lightening."
                        ),
                        summaryAr = listOf(
                            "إحساس إن كل حاجة كتير غالبًا معناه إنك شايفها كلها مرة واحدة.",
                            "اكتبها، اختار حاجة واحدة، فكّكها، وحدد لها ٢٠ دقيقة.",
                            "المهمة الصغيرة بتبدأ، والكبيرة بتوقف."
                        ),
                        summaryEn = listOf(
                            "Feeling that everything is too much often means seeing it all at once.",
                            "Write it down, pick one thing, break it down, give it twenty minutes.",
                            "Small tasks start; big tasks stall."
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
                        summaryAr = listOf(
                            "الأساس اللي بيتنسي: نوم منتظم، حركة، وأكل في وقته.",
                            "قلة النوم بترفع الكورتيزول وبتقلل التحكم في الانفعال.",
                            "نص ساعة مشي في اليوم بتفرق أكتر من أي حاجة سحرية."
                        ),
                        summaryEn = listOf(
                            "The basics people skip: steady sleep, movement, regular food.",
                            "Poor sleep raises cortisol and lowers emotional control.",
                            "A half-hour walk daily does more than any magic fix."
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
                        summaryAr = listOf(
                            "الكلام مع حد بيسمع بينزّل الضغط وبيغيّر الزاوية.",
                            "مش لازم مشكلة كبيرة عشان تقول: أنا مشدود ومحتاج أتكلم.",
                            "لو الضغط مستمر أسابيع أو بيمنع النوم والشغل، اكلم مختص."
                        ),
                        summaryEn = listOf(
                            "Talking to someone who listens lowers stress and changes the angle.",
                            "You do not need a big problem to say: I am wound up and need to talk.",
                            "If it lasts weeks or blocks sleep and work, speak to a professional."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Managing stress and building resilience على موقع Mind، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: NHS, Get help with stress; Mind, Managing stress and building resilience; World Health Organization, Stress."
                    )
                )
            ),
            GuideTopic(
                id = "stress_home",
                titleAr = "الضغط في البيت والناس",
                titleEn = "Stress at home and with people",
                reads = listOf(
                    GuideRead(
                        id = "stress_home",
                        titleAr = "لما البيت يبقى مصدر شد",
                        titleEn = "When home is the pressure",
                        minutes = 2,
                        bodyAr = listOf(
                            "فيه ضغط بنشيله معانا للبيت، وفيه ضغط بيستقبلنا في البيت. النوع التاني أصعب، لأن البيت هو المكان اللي المفروض ترتاح فيه.",
                            "مصادر ضغط البيت: خلافات متكررة، مسؤوليات مش متقسمة، فلوس، أطفال، أو حد كبير محتاج رعاية. وأحيانًا سبب واحد صغير بيتكرر كل يوم وبيبقى أثقل من مشكلة كبيرة بتحصل مرة.",
                            "أول حاجة تنتبه لها: الحِمل غير المتساوي. لو طرف واحد شايل كل حاجة تنظيمية في البيت، ده بيخلق غضب مستمر مش مفهوم. اكتبوا قائمة واقسموها، مش بالكلام العام، بالأسماء.",
                            "تاني حاجة: الخلافات المتكررة. لو نفس الخناقة بتتكرر، غالبًا مش على الموضوع، على حاجة تحته: إحساس بعدم التقدير، أو خوف، أو تعب. الكلام عن الحاجة اللي تحت بيحل أكتر من الكلام عن الموضوع.",
                            "تالت حاجة: مساحة شخصية. حتى لو نص متر، محتاج مكان ووقت محدش يكلمك فيه. من غير المساحة دي، الضغط بيتراكم.",
                            "رابع حاجة: اطلبوا مساعدة خارجية لو محتاجين: حد يساعد في البيت، أو رعاية نهارية، أو مختص للعلاقة. طلب المساعدة مش فشل، هو توزيع للحمل.",
                            "ولو في البيت خوف أو عنف أو تهديد، ده مش ضغط، ده خطر. اطلب مساعدة مختصة، ولو في خطر فوري اتصل بالطوارئ."
                        ),
                        bodyEn = listOf(
                            "Some stress we bring home, and some meets us there. The second is harder, because home is where you are supposed to rest.",
                            "Sources of pressure at home: repeated arguments, uneven responsibilities, money, children, or an older relative needing care. Sometimes one small thing that repeats daily is heavier than a large problem that happens once.",
                            "First thing to watch: an uneven load. If one person carries all the organising at home, that creates constant, unexplained anger. Write a list and split it by name, not in general terms.",
                            "Second: repeated arguments. If the same fight returns, it is usually not about the topic but something underneath: feeling unappreciated, fear, or exhaustion. Talking about what is underneath solves more than talking about the topic.",
                            "Third: personal space. Even half a metre, you need a place and a time when nobody talks to you. Without it, pressure accumulates.",
                            "Fourth: get outside help if you need it: someone to help at home, daytime care, or a professional for the relationship. Asking for help is not failure, it is redistributing the load.",
                            "And if there is fear, violence or threats at home, that is not stress, it is danger. Get specialised help, and if there is immediate danger call emergency services."
                        ),
                        summaryAr = listOf(
                            "البيت ساعات بيبقى مصدر الشد مش مكان الراحة.",
                            "الحمل غير المتساوي والخلافات المتكررة بيسحبوا طاقة كل يوم.",
                            "المساحة الشخصية والحدود بيقللوا التراكم، والمساعدة الخارجية مش فشل."
                        ),
                        summaryEn = listOf(
                            "Home can be the source of pressure rather than the place of rest.",
                            "An uneven load and repeated arguments drain energy daily.",
                            "Personal space and boundaries reduce the buildup, and outside help is not failure."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Managing stress and building resilience على موقع Mind.",
                        sourceEn = "Sources: NHS, Get help with stress; Mind, Managing stress and building resilience."
                    ),
                    GuideRead(
                        id = "stress_helping_someone",
                        titleAr = "لما حد قريب متضايق ومش عارف تساعده",
                        titleEn = "When someone close is struggling",
                        minutes = 2,
                        bodyAr = listOf(
                            "الضغط مش بيتولد من اللي بيحصلك بس. اللي بيحصل لحد قريب منك بيسحب منك كمان، وده ضغط حقيقي حتى لو مفيش مشكلة في حياتك إنت.",
                            "أول حاجة: اسمع بدل ما تحل. أغلب الناس وقت الضغط مش عايزين حلول، عايزين حد يسمع من غير ما يحكم. جملة زي: قولي إيه اللي حصل، وأنا سامع، بتعمل أكتر من عشرة حلول.",
                            "تاني حاجة: متقولش أنا عارف إحساسك. حتى لو مريت بحاجة شبهها، تجربتك مش تجربته. قول: مش عارف إحساسك بالظبط، بس أنا معاك.",
                            "تالت حاجة: اسأل عن الحاجة العملية. محتاج حد يقف معاك في حاجة؟ محتاج مساحة؟ محتاج حد يسمع بس؟ السؤال ده بيدي الطرف التاني تحكم، وده بيهدي.",
                            "رابع حاجة: خد بالك من نفسك. لو بقيت الحاوية الوحيدة لمشاكل حد تاني، هتتعب. حدد حدود: أنا موجود، بس مش قادر أتكلم كل يوم في الموضوع ده.",
                            "خامس حاجة: لو حسيت إن في خطر — كلام عن إيذاء النفس، أو يأس شديد، أو تهديد — متسيبش الموضوع. اسأل مباشرة، واتصل بالطوارئ أو بمختص، ولو في خطر فوري خلي حد معاه.",
                            "ولو إنت نفسك بدأت تحس بأعراض الضغط بسبب مساعدة حد تاني، ده طبيعي ومش عيب. اطلب دعم لنفسك، وده مش تخلي عن حد."
                        ),
                        bodyEn = listOf(
                            "Stress is not only produced by what happens to you. What happens to someone close drains you too, and that is real stress even when nothing is wrong in your own life.",
                            "First: listen instead of solving. Most people under pressure do not want solutions, they want someone to listen without judging. A line like tell me what happened, I am listening does more than ten solutions.",
                            "Second: do not say I know how you feel. Even if you went through something similar, your experience is not theirs. Say: I do not know exactly how this feels, but I am with you.",
                            "Third: ask about the practical thing. Do you need someone to stand with you on something? Do you need space? Do you just need someone to listen? That question gives the other person control, and that calms.",
                            "Fourth: watch yourself. If you become the only container for someone else's problems, you will wear down. Set limits: I am here, but I cannot talk about this every day.",
                            "Fifth: if you sense danger, such as talk of self-harm, deep hopelessness or threats, do not let it pass. Ask directly, call emergency services or a professional, and if there is immediate risk stay with them.",
                            "And if you start feeling stress symptoms from supporting someone else, that is normal and not shameful. Get support for yourself; it is not abandoning them."
                        ),
                        summaryAr = listOf(
                            "ضغط حد قريب منك بيسحب منك إنت كمان، وده ضغط حقيقي.",
                            "اسمع بدل ما تحل، واسأل: محتاج مساحة ولا كلام ولا حاجة عملية؟",
                            "حدد حدودك، ولو في خطر متسيبش الموضوع."
                        ),
                        summaryEn = listOf(
                            "A close person's stress drains you too, and that is real stress.",
                            "Listen instead of solving, and ask: space, talk, or something practical?",
                            "Set your limits, and if there is danger do not let it pass."
                        ),
                        sourceAr = "المصدر: صفحة Managing stress and building resilience على موقع Mind، وصفحة Get help with stress على موقع NHS.",
                        sourceEn = "Sources: Mind, Managing stress and building resilience; NHS, Get help with stress."
                    )
                )
            ),
            GuideTopic(
                id = "stress_body",
                titleAr = "الضغط والجسم",
                titleEn = "Stress and the body",
                reads = listOf(
                    GuideRead(
                        id = "stress_pain",
                        titleAr = "الضغط والألم اللي ملوش سبب واضح",
                        titleEn = "Stress and pain with no clear cause",
                        minutes = 2,
                        bodyAr = listOf(
                            "ناس كتير بتوصل لدكتور بوجع في المعدة أو صداع أو شد في الرقبة، والفحوصات بتطلع سليمة. ده مش معناه إن الوجع في دماغك، معناه إن الجسم بيعبّر عن الضغط بطريقته.",
                            "الضغط بيغيّر حساسية الجسم للألم، وبيشد العضلات، وبيأثر على الهضم، وبيقلل جودة النوم. النتيجة وجع حقيقي من غير سبب ظاهر في الأشعة.",
                            "أول خطوة دايمًا: اكشف. متفترضش إنه ضغط من غير ما تستبعد سبب طبي. الدكتور هو اللي يقولك إن الفحوصات سليمة.",
                            "تاني خطوة: لاحظ التوقيت. الوجع بيزيد إمتى؟ قبل الشغل؟ بعد خناقة؟ في الويك إند؟ النمط ده معلومة مهمة بتوفر وقت.",
                            "تالت خطوة: اشتغل على الجسم والضغط مع بعض. حركة يومية، نوم منتظم، وتنفس بطيء وقت الشد. دي مش بتشيل الوجع فورًا، لكنها بتقلل شدته على مدى أسابيع.",
                            "رابع خطوة: متستخدمش مسكنات بكثرة من غير متابعة. المسكن المتكرر ممكن يعمل صداع من نوع تاني، والموضوع بيبقى دايرة.",
                            "ولو الوجع معاه مزاج واطي أو قلق مستمر أو نوم متلخبط، اكلم مختص. التعامل مع الضغط والقلق بيقلل الأعراض الجسمية بشكل ملموس عند ناس كتير."
                        ),
                        bodyEn = listOf(
                            "Many people see a doctor with stomach pain, headaches or a tight neck, and the tests come back normal. That does not mean the pain is in your head, it means the body is expressing stress in its own way.",
                            "Stress changes pain sensitivity, tightens muscles, affects digestion and lowers sleep quality. The result is real pain with no visible cause on a scan.",
                            "First step, always: get examined. Do not assume it is stress without ruling out a medical cause. It is the doctor who tells you the tests are clear.",
                            "Second: notice the timing. When does the pain rise? Before work? After an argument? At the weekend? That pattern is useful information.",
                            "Third: work on the body and the stress together. Daily movement, steady sleep and slow breathing during tension. They do not remove the pain immediately, but they reduce its intensity over weeks.",
                            "Fourth: do not take painkillers repeatedly without follow-up. Frequent use can cause a different kind of headache, and you end up in a loop.",
                            "If the pain comes with low mood, constant anxiety or broken sleep, speak to a professional. Treating stress and anxiety measurably reduces physical symptoms for many people."
                        ),
                        summaryAr = listOf(
                            "وجع حقيقي من غير سبب ظاهر في الفحوصات مش معناه إنه في دماغك.",
                            "الضغط بيغيّر حساسية الجسم للألم وبيشد العضلات وبيأثر على الهضم.",
                            "اكشف الأول، وبعدها اشتغل على الحركة والنوم والتنفس."
                        ),
                        summaryEn = listOf(
                            "Real pain with normal tests does not mean it is in your head.",
                            "Stress changes pain sensitivity, tightens muscles and affects digestion.",
                            "Get examined first, then work on movement, sleep and breathing."
                        ),
                        sourceAr = "المصدر: صفحة Stress symptoms على موقع Mayo Clinic، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: Mayo Clinic, Stress symptoms; World Health Organization, Stress."
                    ),
                    GuideRead(
                        id = "stress_substances",
                        titleAr = "الضغط والكافيين والتدخين",
                        titleEn = "Stress, caffeine and smoking",
                        minutes = 2,
                        bodyAr = listOf(
                            "لما الضغط يزيد، بنزيد الحاجات اللي بتهدّي بسرعة: قهوة، سجاير، وأحيانًا حاجات أكبر. المشكلة إنها بتقلل الضغط لدقايق وبتزوّده بعدها.",
                            "الكافيين بيزوّد اليقظة وسرعة القلب. لو بتشرب ٤ لـ ٥ فناجين في اليوم، ممكن تعيش في حالة شبه استنفار، وده بيتلخبط مع الضغط نفسه. ولو بتشرب بعد العصر، النوم بيتأثر، والنوم هو أهم أداة عندك.",
                            "التدخين: النيكوتين بيدّي إحساس استرخاء قصير، لكنه بيرفع معدل ضربات القلب والضغط. وناس كتير بتدخن أكتر وقت الضغط، والنتيجة إحساس دايم بالتوتر.",
                            "الكحول: بيساعد على النوم في أول ساعة، لكنه بيقلل جودة النوم وبيصحّيك في نص الليل. منظمة الصحة العالمية وصفحات NHS بتذكر إنه بيزوّد التوتر وسوء النوم على المدى الطويل.",
                            "اللي بيساعد إنك تجرب تجربة صغيرة: أسبوع واحد تقلل فيه الكافيين بعد الظهر، وتشوف النوم والقلق اتحسنوا ولا لأ. التجربة بتحسم أكتر من الجدل.",
                            "ولو بتستخدم أي حاجة عشان تهدى بشكل منتظم، أو حاسس إنك مش قادر تقلل، ده موضوع يستحق مساعدة مختص، ومش موضوع إرادة.",
                            "ولو الضغط معاه خفقان أو أرق أو توتر مستمر، اكلم دكتور. فيه بدائل وحلول عملية، ومش لازم تعيش في الحالة دي."
                        ),
                        bodyEn = listOf(
                            "When stress rises we increase whatever calms fastest: coffee, cigarettes, sometimes more. The trouble is they lower stress for minutes and raise it afterwards.",
                            "Caffeine increases alertness and heart rate. At four or five cups a day you may live in a state close to alert, which mixes with stress itself. And if you drink it after the afternoon, sleep suffers, and sleep is your most important tool.",
                            "Smoking: nicotine gives a brief sense of relaxation but raises heart rate and blood pressure. Many people smoke more under stress, and the result is a permanent sense of tension.",
                            "Alcohol helps you fall asleep in the first hour, then reduces sleep quality and wakes you in the night. Both the World Health Organization and NHS note that it raises tension and worsens sleep over time.",
                            "What helps is a small experiment: one week with less caffeine after midday, then look at sleep and anxiety. An experiment settles more than an argument.",
                            "If you use something regularly to calm down, or feel you cannot cut down, that deserves professional help and is not a matter of willpower.",
                            "If stress comes with a racing heart, insomnia or constant tension, see a doctor. There are practical options, and you do not have to live in that state."
                        ),
                        summaryAr = listOf(
                            "القهوة والسجاير بيدّوا هدوء دقايق وبعدها بيزوّدوا التوتر.",
                            "الكافيين بعد العصر بيسرق النوم، والنوم أهم أداة عندك.",
                            "جرب أسبوع تقليل وشوف الفرق، ولو مش قادر اطلب مساعدة."
                        ),
                        summaryEn = listOf(
                            "Coffee and cigarettes buy minutes of calm, then raise tension.",
                            "Caffeine after the afternoon steals sleep, and sleep is your best tool.",
                            "Try a week of cutting down and see; if you cannot, ask for help."
                        ),
                        sourceAr = "المصدر: صفحة Get help with stress على موقع NHS، وصفحة Stress على موقع منظمة الصحة العالمية.",
                        sourceEn = "Sources: NHS, Get help with stress; World Health Organization, Stress."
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
