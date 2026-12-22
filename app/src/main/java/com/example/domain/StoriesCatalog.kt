package com.example.domain

/**
 * Bedtime stories: calm, slow, nothing happens on purpose, and every one settles.
 * They are meant to be listened to, so the audio slot is here and stays empty until his own
 * recordings arrive; the text is readable in the meantime.
 */
data class SakinaStory(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val minutes: Int,
    val bodyAr: List<String>,
    val summaryEn: String,
    val audioAsset: String? = null
)

object StoriesCatalog {

    /**
     * The five recordings are his own voice and are not in the app yet, so the reader says the
     * audio is coming. When his files land in assets/guided with these exact names, flip this to
     * true and every story gets its play button with nothing else to change.
     */
    const val AUDIO_READY: Boolean = false

    val all: List<SakinaStory> = listOf(
        SakinaStory(
            id = "slow_train",
            titleAr = "قطر بطيء",
            titleEn = "The slow train",
            minutes = 3,
            bodyAr = listOf(
                "في مرة، ركب راجل قطر بطيء جداً، قطر بيمشي على راحته ومحدش مستعجل فيه.",
                "قعد جنب الشباك، وحط شنطته الصغيرة تحت الكرسي، وسند دماغه على الزجاج.",
                "القطر قام، والزجاج بقى ساقع شوية، وده كان حلو.",
                "بره، الأرض بتعدي بهدوء: حقول، وقصب، وبيوت صغيرة، ونور أصفر في شباك بعيد.",
                "محدش بيتكلم. فيه واحد بينده عالراجل اللي بيمشي على الرصيف، وفيه صوت كاوتش بعيد.",
                "بعد شوية، القطر دخل محطة صغيرة، وقف، وبعدين قام تاني من غير عجلة.",
                "الراجل قفل عينه، وكان سامع صوت القطر: تك، تك، تك. منتظم، ومريح.",
                "لما فتح عينه، لقى البلد اللي هو رايحها بتقرّب، والقمر طالع فوق البيوت.",
                "نزل من القطر، ومشى شوية في الشارع الهادي، دخل بيته، وشرب ميّة، وغسل وشه.",
                "نام على سريره، وحط إيده تحت خده، وقال لنفسه: كفاية كده النهاردة.",
                "والقطر فضل ماشي في مكان تاني، بطيء زي ما هو، وشايل ناس نايمة.",
                "وإنت هنا، في مكانك، مفيش حاجة مستعجلة."
            ),
            audioAsset = "guided/story_slow_train.m4a",
            summaryEn = "A man takes a slow night train home, watches the fields go by, and arrives to a quiet street and his own bed."
        ),
        SakinaStory(
            id = "sea_bench",
            titleAr = "قعدة على البحر",
            titleEn = "A bench by the sea",
            minutes = 3,
            bodyAr = listOf(
                "في وقت الفجر، قبل ما الناس تصحى، فيه واحد قعد على كرسي خشب قدام البحر.",
                "الهوا كان لطيف، ومش بارد، وكان بيجي كل شوية ويقعد تاني.",
                "البحر بيعمل صوت واحد ثابت: هسسس… وبعدها يسكت شوية… وبعدها يرجع.",
                "الشمس لسه مستخبية، والدنيا لونها رمادي فاتح، وفي نور بيبيّن خط الأفق.",
                "فيه مركب صغيرة بعيدة، ثابتة تقريباً، وصياد بيلف حاجة على ضهره.",
                "الراجل فتح ترمسه، وشرب شوية، وحط إيده في جيبه، ومد رجله.",
                "مفيش حد بيسأله حاجة، ومفيش حاجة مستنية منه.",
                "البحر فضل يعمل صوته، والهوا فضل ييجي ويروح، والشمس طلعت شوية بشوية من غير صوت.",
                "بعد نص ساعة، قام، ومشى على الرملة، ورجع بيته، وفطر، ونام تاني شوية.",
                "والبحر فضل هناك، بيعمل نفس الصوت، ومستني بكرة.",
                "خد نفس بطيء… وطلّعه على راحة."
            ),
            audioAsset = "guided/story_sea_bench.m4a",
            summaryEn = "Someone sits on a wooden bench at dawn watching the sea breathe, then goes home, eats, and sleeps again."
        ),
        SakinaStory(
            id = "grandma_room",
            titleAr = "أوضة تيتة",
            titleEn = "Grandmother's room",
            minutes = 3,
            bodyAr = listOf(
                "أوضة تيتة كانت دايماً أبرد شوية من باقي البيت، وريحتها نعناع وخشب.",
                "كان فيه مروحة سقف قديمة بتلف على راحتها: كتك، كتك، كتك.",
                "والشيش بتاع الشباك كان فيه زرار صغير، ولما الهوا ييجي، الشيش يتحرك ويطلع صوت خفيف.",
                "فيه سجادة صغيرة، وكرسي خشب، ومرايا كبيرة على الحيطة.",
                "وأحسن حاجة كانت السرير: بطانية قطن تقيلة، بتقع على الجسم وتخليه دافي.",
                "كنا نقعد على الأرض، ونسمع المروحة، ومحدش بيتكلم كتير.",
                "لو حد قال حاجة، يقولها بصوت واطي، زي ما يكون الكلام هنا مش مستعجل.",
                "بعد شوية، تيتة تقول: خلاص، ناموا.",
                "ونقفل النور، ونفضل نسمع المروحة: كتك… كتك… كتك… لحد ما الصوت يبقى بعيد.",
                "وهنا، في المكان ده، مفيش حاجة مطلوبة منك.",
                "خد نفس… وسيبه يطلع… وإنت ساكت."
            ),
            audioAsset = "guided/story_grandma_room.m4a",
            summaryEn = "A memory of a grandmother's cool room, a slow ceiling fan, and a heavy cotton blanket that settles everything."
        ),
        SakinaStory(
            id = "rooftop_cat",
            titleAr = "قطة على السطوح",
            titleEn = "A cat on the rooftops",
            minutes = 3,
            bodyAr = listOf(
                "في الليل، لما الشارع يفضى، فيه قطة بتطلع على السطوح.",
                "بتمشي على الحيطة اللي على حرف السطح، خطوة… خطوة… وبتقف تشوف.",
                "تحت، الشارع فاضي، ونور عمود واحد بس شغال.",
                "القطة بتقعد جنب حيطة صغيرة، وبتلف نفسها، وبتنام.",
                "فيه واحد في البلكونة اللي قصادها بيرش شوية ميّة على الزرع، وبعدين دخل.",
                "وفيه نور تلفزيون في شباك بعيد، وبعد شوية اتقفل هو كمان.",
                "البيوت بتقفل واحدة واحدة، زي عينين بتتعب وتنام.",
                "والقطة، على السطح، مفيش حاجة مضيّقاها، وبتسمع صوت المدينة وهي بتوطى.",
                "الهوا بييجي من فوق السطوح، مش لاقي حاجة يخبط فيها.",
                "كله بقى ساكت، إلا صوت تكييف بعيد، وصوت عربية بتمشي على راحتها.",
                "خد نفس… وطلّعه… خلي جسمك تقيل زي القطة دي."
            ),
            audioAsset = "guided/story_rooftop_cat.m4a",
            summaryEn = "A cat crosses the rooftops, sits down, and the whole neighbourhood switches off one window at a time."
        ),
        SakinaStory(
            id = "night_bakery",
            titleAr = "الفرن اللي فاتح بالليل",
            titleEn = "The bakery that stays open",
            minutes = 4,
            bodyAr = listOf(
                "فيه فرن صغير في آخر الشارع، بيفتح قبل الفجر، وبيقفل بعد ما الناس تصحى.",
                "الراجل اللي شغال فيه بيوصل بدري، بيفتح الباب، ويقفل وراه، وبيبدأ يجهز العجين.",
                "صوت العجين وهو بيتقلب على الرخامة صوت هادي: سح… سح…",
                "الفرن بيسخن، والريحة تطلع في الشارع، والدنيا لسه نايمة.",
                "محدش مستعجل. العجين محتاج وقته، ومفيش طريقة تخلّيه يخلص بدري.",
                "الراجل بيسيب العجين يرتاح، ويقعد على كرسي صغير، ويشرب شاي، ويستنى.",
                "بره، الشارع فاضي، وفيه واحد بيمشي على راحته، ومش شايل حاجة.",
                "أول عربية تعدي، والعجين يبقى جاهز، والأول بيتشال من الفرن.",
                "الراجل يرص العيش، والريحة تبقى أقوى، والدنيا تبدأ تصحى واحدة واحدة.",
                "لما الشمس تطلع، الباب يبقى مفتوح، والناس تيجي وتاخد وتدفع وتقول صباح الخير.",
                "والراجل يقفل الفرن، ويمسح إيده، ويقول: خلاص، أنا خلصت.",
                "كل حاجة ليها وقتها، ومفيش حاجة لازم تتعمل دلوقتي.",
                "خد نفس… وسيبه يطلع… وخلّي جسمك يرتاح."
            ),
            audioAsset = "guided/story_night_bakery.m4a",
            summaryEn = "A small bakery opens before dawn, dough rests, bread comes out, the street wakes, and the baker closes up."
        )
    )

    fun byId(id: String?): SakinaStory? = all.firstOrNull { it.id == id }
}
