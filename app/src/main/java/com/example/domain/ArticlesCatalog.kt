package com.example.domain

/**
 * Short reads: what actually happens in the body and mind, in plain Egyptian.
 *
 * Content rules: nothing here diagnoses, nothing claims the app treats anything, and every
 * article ends by naming when to take it to a professional. The facts are taken from
 * recognised clinical sources, listed per article, not written from memory.
 */
data class SakinaArticle(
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

object ArticlesCatalog {

    val all: List<SakinaArticle> = listOf(
        SakinaArticle(
            id = "anxiety",
            summaryAr = listOf("القلق نظام إنذار طبيعي في جسمك، مش عيب فيك.", "بيطلع هرمونات بتسرّع القلب والنفس وتشد العضلات.", "بيبقى مشكلة لما يفضل شغال معظم الوقت على حاجات مش خطرة."),
            summaryEn = listOf("Anxiety is a normal alarm system, not a personal flaw.", "It releases hormones that speed the heart and tighten the body.", "It becomes a problem when it stays on for things that are not dangerous."),
            titleAr = "القلق: جسمك وهو بيحاول يحميك",
            titleEn = "Anxiety: your body trying to protect you",
            minutes = 2,
            bodyAr = listOf(
                "القلق مش عيب فيك ومش ضعف. ده نظام إنذار قديم جوّه جسمك، شغال زي جهاز إنذار في بيت: بيشم ريحة خطر ويصحّي الدنيا كلها.",
                "لما دماغك تحس بخطر، حتى لو الخطر مجرد فكرة، بتطلع هرمونات زي الأدرينالين والكورتيزول. النتيجة إن قلبك يدق أسرع، ونفسك يبقى سريع، وعضلاتك تتشد، وهضمك يهدى عشان الجسم يوفّر طاقته للهروب. وده اللي بتحسه: دقة قلب، تعرق، رجفة، ومعدة مقفولة.",
                "المشكلة مش في الإنذار نفسه، المشكلة لما يفضل شغال طول اليوم على حاجات مش خطرة. وقتها بتحس بتوتر معظم الوقت، وصعب تركز، وبتتعب بسرعة، وبتنام وحش. ده اللي بيتسمى قلق معمّم.",
                "من علاماته كمان: إرهاق سريع، شد في الجسم، مشاكل في المعدة، إحساس بالدوخة، ومزاج واطي. وممكن ييجي معاه أنواع قلق تانية في نفس الوقت.",
                "اللي بيساعد إنك تفهم إن الإحساس ده موجة: بيطلع، بيوصل قمته، وبعدها بينزل لوحده. مش محتاج تحاربه ولا تهرب منه، محتاج تسيبه يعدي وإنت بتتنفس.",
                "لو القلق معاك معظم الوقت وبيلخبط يومك وشغلك ونومك، ومش بيخف مهما جربت، ده وقت الكلام مع دكتور أو مختص نفسي. ده مش تهويل، ده نفس الكلام اللي أي دكتور هيقوله."
            ),
            bodyEn = listOf(
                "Anxiety is not a flaw. It is an old alarm system in your body that fires when it senses danger, even when the danger is only a thought.",
                "Your body releases adrenaline and cortisol: heart beats faster, breathing speeds up, muscles tighten, digestion slows. That is what you feel as a racing heart, sweating, shaking and a churning stomach.",
                "The alarm is not the problem. It becomes a problem when it stays on all day for things that are not dangerous: constant tension, poor concentration, tiredness and bad sleep.",
                "It behaves like a wave: it rises, peaks and comes down on its own. You do not have to fight it or run from it.",
                "If anxiety is with you most of the time and it is disrupting your day, your work and your sleep, that is the point to speak to a doctor or a mental health professional."
            ),
            sourceAr = "المصدر: صفحة القلق المعمّم على موقع NHS، وصفحة اضطرابات القلق على موقع NIMH.",
            sourceEn = "Sources: NHS page on generalised anxiety disorder; NIMH anxiety disorders page."
        ),
        SakinaArticle(
            id = "panic",
            summaryAr = listOf("نوبة الهلع مرعبة لكنها مش خطرة، وبتعدي في دقايق.", "أعراضها جسمية: خفقان، نفس متقطع، دوخة، إحساس بالاختناق.", "التجنب بعدها هو اللي بيكبّر الخوف، والعلاج معروف."),
            summaryEn = listOf("A panic attack is terrifying but not dangerous, and it passes in minutes.", "The symptoms are physical: racing heart, short breath, dizziness, choking.", "Avoidance afterwards is what grows the fear, and it is treatable."),
            titleAr = "نوبة الهلع: دقايق صعبة وبتعدي",
            titleEn = "A panic attack: hard minutes that pass",
            minutes = 2,
            bodyAr = listOf(
                "نوبة الهلع بتيجي فجأة، من غير سبب واضح، وبتحس إن جسمك كله ولّع في لحظة.",
                "من علاماتها: قلبك بيدق بسرعة، إحساس إنك هتغشى، تعرق، غثيان، وجع في الصدر، نفسك بيتقطع، رجفة، سخونة أو برد، إحساس بالاختناق، دوخة، خدر أو نمنمة، جفاف في بقك، وإحساس إنك مش في جسمك. وممكن ييجي معاها إحساس بالرعب أو إنك هتموت.",
                "أغلب النوبات بتاخد من ٥ لـ ٢٠ دقيقة، وفيه حالات وصلت لساعة. ومع إنها مرعبة، هي مش خطرة: مش هتأذيك في جسمك.",
                "اللي بيحصل بعد كده هو الأهم. لو خفت من إنها تيجي تاني، بتبدأ تتجنب أماكن ومواقف، والتجنب بيكبّر الخوف. الدايرة دي اسمها الخوف من الخوف.",
                "أول حاجة تعملها وإنت جوّاها: متحاولش تمنعها. سيبهل تعدي، وخفف نفسك: شهيق بطيء وزفير أطول. وبعد ما تعدي، اكتب حصل إيه وإنت فين، عشان تشوف النمط.",
                "لو النوبات بتتكرر أو بقيت متضايق من الخوف إنها تيجي، اكلم مختص. ده حاجة معروفة وليها علاج، ومش محتاج تعيش مستني النوبة الجاية."
            ),
            bodyEn = listOf(
                "A panic attack arrives suddenly, with no clear trigger, and it feels like your whole body lit up at once.",
                "Racing heart, feeling faint, sweating, nausea, chest pain, shortness of breath, trembling, hot flushes, choking, dizziness, numbness, dry mouth, a feeling of dread.",
                "Most attacks last between 5 and 20 minutes. Frightening as they are, they are not dangerous and will not physically harm you.",
                "The trap is what comes after: avoiding places because you fear another attack, which grows the fear. That loop is called fear of fear.",
                "Inside the attack, do not fight it. Let it pass and slow your breathing: a slow in-breath, a longer out-breath.",
                "If attacks repeat or you are living in dread of the next one, speak to a professional. This is well understood and treatable."
            ),
            sourceAr = "المصدر: صفحة اضطراب الهلع على موقع NHS.",
            sourceEn = "Source: NHS panic disorder page."
        ),
        SakinaArticle(
            id = "rumination",
            summaryAr = listOf("التفكير الدائري بيلف في نفس المكان من غير ما يوصل لحل.", "بيخلي جهاز الإنذار شغال، فبتفضل متوتر وبتنام وحش.", "السؤال الفاصل: الفكرة دي بتوصّل لحاجة أعملها؟"),
            summaryEn = listOf("Rumination circles the same thought without reaching a solution.", "It keeps the alarm on, so you stay tense and sleep badly.", "The separating question: does this thought lead to something I can do?"),
            titleAr = "التفكير الدائري: لما دماغك تلف في نفس المكان",
            titleEn = "Rumination: when your mind circles the same spot",
            minutes = 2,
            bodyAr = listOf(
                "التفكير الدائري إنك ترجع لنفس الفكرة، وتقلّبها، وتوصل لنفس النتيجة، وترجع تبدأ من الأول. بتحس إنك بتفكر وبتحل، بس في الحقيقة مفيش حاجة بتتحرك.",
                "دماغك بيعمل كده لأنه بيعتبر الموضوع خطر لسه محتاج حل. فبيفضل شغال عليه، وده اللي بيخلي جهاز الإنذار شغال، فبتفضل متوتر ومش قادر تنام.",
                "الفرق بين التفكير المفيد والتفكير الدائري سؤال واحد: هل الفكرة دي بتوصل لحاجة أعملها؟ لو الإجابة لأ، أو لو بتلف في نفس المكان، فهي دوران مش تفكير.",
                "حاجات بتساعد: تكتب الفكرة على ورق عشان تخرج من دماغك، وتحدد وقت ثابت للتفكير فيها بدل ما تيجي في نص الليل، وتسميها باسمها لما تبدأ «دي الفكرة القديمة بترجع تاني».",
                "ولو الفكرة عن حاجة حصلت خلاص، مفيش حل لها. كل اللي تقدر تعمله إنك تسيبها تعدي زي عربية في الشارع، من غير ما تركبلها.",
                "لو الدوران ده واخد معظم يومك، وبيمنعك تنام أو تشتغل، أو معاه مزاج واطي، اكلم مختص. فيه طرق متعروفة بتعلّم الدماغ يخرج من الدايرة دي."
            ),
            bodyEn = listOf(
                "Rumination is returning to the same thought, turning it over, reaching the same place, and starting again. It feels like thinking; nothing actually moves.",
                "Your mind keeps at it because it treats the topic as unfinished danger, which keeps the alarm on and makes sleep harder.",
                "One question separates useful thinking from rumination: does this thought lead to something I can do? If not, it is circling.",
                "Writing it down, giving it a fixed time of day instead of midnight, and naming it when it starts all help.",
                "If it takes up most of your day, blocks sleep or work, or comes with low mood, speak to a professional."
            ),
            sourceAr = "المصدر: صفحة القلق المعمّم على موقع NHS، وصفحة اضطرابات القلق على موقع NIMH.",
            sourceEn = "Sources: NHS generalised anxiety disorder page; NIMH anxiety disorders page."
        ),
        SakinaArticle(
            id = "sleep",
            summaryAr = listOf("الأرق مش بس سهر، هو صعوبة نوم أو صحو متكرر أو صحو بدري.", "فيه دايرة: مش بتنام فبتقلق، والقلق بيسهرك أكتر.", "العلاج السلوكي للأرق فعّال ومش دوا."),
            summaryEn = listOf("Insomnia is not only staying up: it is trouble falling or staying asleep.", "There is a loop: you do not sleep, you worry, the worry keeps you awake.", "Cognitive behavioural therapy for insomnia works and is not medication."),
            titleAr = "لما النوم يبقى صعب",
            titleEn = "When sleep gets hard",
            minutes = 2,
            bodyAr = listOf(
                "الأرق مش بس إنك تسهر. هو إنك تلاقي صعوبة تنام، أو تصحى في نص الليل ومش ترجع، أو تصحى بدري ومش قادر تكمل، والنتيجة إنك طول النهار تعبان ومش مركز.",
                "فيه دايرة بتحصل كتير: مش بتنام، فتقلق إنك مش هتنام، فالقلق بيسهرك أكتر. أول ما تفهم الدايرة دي، تبدأ تكسرها.",
                "الجسم محتاج إشارات ثابتة: تصحى وتنام في نفس المواعيد تقريبًا، وتقلل الكافيين بعد العصر، وتخلّي الأوضة مظلمة وهادية، وتسيب الموبايل بره السرير، ومتخليش السرير مكان للشغل أو القلق.",
                "ولو مش قادر تنام بعد ٢٠ دقيقة، اقوم من السرير واقعد في مكان هادي بضو واطي لحد ما تحس بالنعاس، وبعدها ارجع.",
                "فيه حاجات كتير بتأثر على النوم: التوتر، المزاج الواطي، بعض الأدوية، والكافيين والتدخين. عشان كده الأرق المستمر بيحتاج نظرة أوسع مش بس «نم بدري».",
                "لو المشكلة معاك ٣ ليالي في الأسبوع لمدة ٣ شهور أو أكتر، أو بقيت تعبان في يومك بسببها، اكلم دكتور. فيه علاج للنوم اسمه العلاج السلوكي للأرق، ومش دوا، وفعّال."
            ),
            bodyEn = listOf(
                "Insomnia is not only staying up late. It is trouble falling asleep, waking in the night and not returning, or waking too early, leaving you tired and unfocused all day.",
                "A common loop: you do not sleep, you worry about not sleeping, and the worry keeps you awake. Understanding the loop is the first step out.",
                "Your body needs steady signals: regular times, less caffeine after the afternoon, a dark quiet room, the phone outside the bed, and the bed not used for work or worry.",
                "If you are still awake after about 20 minutes, get up, sit somewhere calm in low light until sleepy, then go back.",
                "If it happens three nights a week for three months or more, or it is wrecking your days, see a doctor. Cognitive behavioural therapy for insomnia is not medication and it works."
            ),
            sourceAr = "المصدر: صفحة الأرق على موقع NHS.",
            sourceEn = "Source: NHS insomnia page."
        ),
        SakinaArticle(
            id = "low_mood",
            summaryAr = listOf("المزاج الواطي مش كسل ولا ضعف إرادة.", "بيفرق عن اليوم الوحش لما يفضل أسبوعين أو أكتر معظم الأيام.", "قابل للعلاج، والكلام مع مختص أول خطوة."),
            summaryEn = listOf("Low mood is not laziness or weak willpower.", "It differs from a bad day when it lasts two weeks or more, most days.", "It is treatable, and talking to a professional is the first step."),
            titleAr = "المزاج الواطي: مش كسل ومش ضعف",
            titleEn = "Low mood is not laziness",
            minutes = 2,
            bodyAr = listOf(
                "كلنا بنبقى واطيين أيام. الفرق بين يوم وحش وحاجة أكبر إن الحالة تفضل معظم اليوم، معظم الأيام، لمدة أسبوعين أو أكتر.",
                "من علاماتها: حزن مستمر، وفقدان الاهتمام بالحاجات اللي كانت بتفرحك، وتعب من غير مجهود، ونوم مضطرب، وتغيير في الأكل، وصعوبة في التركيز، وإحساس بالذنب أو إنك مش نافع.",
                "الحالة دي مش ضعف إرادة. دي حاجة ليها أسباب في الجسم والدماغ والظروف حواليك، ومش حاجة تقدر تخرج منها بالعزيمة لوحدها.",
                "وأهم حاجة تعرفها: هي حالة قابلة للعلاج. الكلام مع مختص، وبعض أنواع العلاج النفسي، ولو الطبيب شاف دوا، كل ده بيساعد ناس كتير ترجع لحياتها.",
                "لو عندك أفكار إنك تأذي نفسك، أو حسيت إن مفيش أمل خالص، ده مش وقت الاستنى. اتصل بحد قريب منك أو برقم الطوارئ في بلدك على طول.",
                "ولو الحالة بقالها أسبوعين أو أكتر، اكلم دكتور أو مختص نفسي. مش محتاج تكون في أسوأ حالة عشان تطلب مساعدة."
            ),
            bodyEn = listOf(
                "Everyone has bad days. The difference between a bad day and something bigger is a low mood that lasts most of the day, most days, for two weeks or more.",
                "Signs: lasting sadness, losing interest in what used to matter, tiredness without effort, disturbed sleep, changed appetite, poor concentration, guilt or feeling worthless.",
                "This is not weak willpower. It has causes in the body, the brain and your circumstances, and it is not something you can push through alone.",
                "Most important: it is treatable. Talking to a professional, certain kinds of therapy, and medication when a doctor recommends it help many people get their life back.",
                "If you have thoughts of harming yourself, or feel there is no hope at all, do not wait: call someone close to you or your local emergency number now.",
                "If it has lasted two weeks or more, speak to a doctor or a mental health professional. You do not have to be at your worst to ask for help."
            ),
            sourceAr = "المصدر: صفحة الاضطراب الاكتئابي على موقع منظمة الصحة العالمية، وصفحة القلق المعمّم على موقع NHS.",
            sourceEn = "Sources: WHO depressive disorder fact sheet; NHS generalised anxiety disorder page."
        )
    )

    fun byId(id: String?): SakinaArticle? = all.firstOrNull { it.id == id }
}
