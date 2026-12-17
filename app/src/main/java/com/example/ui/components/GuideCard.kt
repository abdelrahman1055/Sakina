package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.ui.viewmodel.BreathingPattern

/** Screens that carry a short, plain-language explanation of what the exercise is for. */
enum class GuideTopic {
    TOOLS,
    ASSESSMENTS,
    BREATHING,
    CBT,
    WORRY,
    ACTIVATION,
    GRATITUDE,
    PMR,
    SOS
}

data class GuideContent(
    val title: String,
    val intro: String,
    val steps: List<String>,
    val moreLabel: String,
    val lessLabel: String
)

object Guides {

    fun of(topic: GuideTopic, lang: AppLanguage): GuideContent =
        if (lang == AppLanguage.AR) arabic(topic) else english(topic)

    /** Short line under the breathing chips so the name of the exercise says what it does. */
    fun breathingGoal(pattern: BreathingPattern, lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> when (pattern) {
            BreathingPattern.PATTERN_4_6 -> "لما تكون قلقان أو متوتر: شهيق 4 ثواني وزفير 6 ثواني."
            BreathingPattern.BOX_4_4_4_4 -> "لما تحس إن نفسك مش مظبوط: شهيق وحبس وزفير وحبس، كل واحد 4 ثواني."
            BreathingPattern.PATTERN_4_7_8 -> "قبل النوم أو بعد يوم طويل: شهيق 4، حبس 7، زفير 8."
        }
        AppLanguage.EN -> when (pattern) {
            BreathingPattern.PATTERN_4_6 -> "When you feel anxious or tense: in for 4 seconds, out for 6."
            BreathingPattern.BOX_4_4_4_4 -> "When your breathing feels off: in, hold, out, hold, 4 seconds each."
            BreathingPattern.PATTERN_4_7_8 -> "Before sleep or after a long day: in 4, hold 7, out 8."
        }
    }

    private fun arabic(topic: GuideTopic): GuideContent = when (topic) {
        GuideTopic.TOOLS -> GuideContent(
            title = "إيه اللي هنا؟",
            intro = "دي التمارين اللي بتعملها بنفسك. مش لازم تعملها كلها، اختار اللي يناسب حالتك دلوقتي.",
            steps = listOf(
                "لو قلقان أو متوتر، ابدأ بـ تنفّس استرخاء.",
                "لو دماغك مليانة أفكار، جرّب تمارين تغيير الأفكار.",
                "لو مزاجك واطي، ابدأ بخطوة صغيرة واحدة من خطوات صغيرة كل يوم.",
                "لو حاسس إنك مش قادر، افتح تهدئة سريعة (SOS) الأول.",
                "الاختبارات والتقييمات بقت في تاب لوحدها تحت."
            ),
            moreLabel = "إزاي أختار؟",
            lessLabel = "اقفل"
        )
        GuideTopic.ASSESSMENTS -> GuideContent(
            title = "الاختبارات دي إيه؟",
            intro = "أسئلة بسيطة بتوريك وضعك الحالي، زي ما الميزان بيوريك وزنك. مش تشخيص ومش بديل عن دكتور.",
            steps = listOf(
                "الاختبار بياخد 5 دقايق تقريباً.",
                "جاوب على حسب آخر أسبوعين، مش يوم واحد.",
                "النتيجة مؤشر يساعدك تلاحظ التغيير مع الوقت.",
                "لو النتيجة عالية أو حاسس إن الموضوع كبير، كلم دكتور."
            ),
            moreLabel = "إزاي أجاوب؟",
            lessLabel = "اقفل"
        )
        GuideTopic.BREATHING -> GuideContent(
            title = "قبل ما تبدأ",
            intro = "التنفس البطيء بيهدي ضربات القلب ويهدي الجسم في دقيقتين تقريباً.",
            steps = listOf(
                "اقعد في وضع مرتاح وفكّ كتفك.",
                "خد نفس من الأنف بهدوء من غير ما تشد.",
                "سيب النفس من البق شوية أطول من الشهيق.",
                "لو حسيت بدوخة، ارجع للتنفس العادي وكمّل بعد شوية."
            ),
            moreLabel = "إزاي أتنفس صح؟",
            lessLabel = "اقفل"
        )
        GuideTopic.CBT -> GuideContent(
            title = "الفكرة هي اللي بتتعبك، مش الموقف",
            intro = "التمرين ده بيساعدك تلاحظ الفكرة اللي جت في دماغك، وتشوفها من زاوية تانية.",
            steps = listOf(
                "اكتب الموقف: إيه اللي حصل بالظبط؟",
                "اكتب الفكرة اللي جت في دماغك على طول.",
                "اسأل نفسك: إيه الدليل إن الفكرة دي صح؟ وإيه اللي يقول العكس؟",
                "اكتب فكرة أهدى وأقرب للحقيقة.",
                "مش لازم تحل كل حاجة من أول مرة، مجرد ما تكتبها بتخف."
            ),
            moreLabel = "إزاي أعملها خطوة خطوة؟",
            lessLabel = "اقفل"
        )
        GuideTopic.WORRY -> GuideContent(
            title = "نفرّغ القلق بدل ما يلف في دماغك",
            intro = "القلق لما يفضل في دماغك بيكبر. لما تكتبه، بيبقى حاجة قدامك تقدر تشوفها.",
            steps = listOf(
                "اكتب اللي مقلقك بكلامك العادي.",
                "هنسألك سؤالين بسيطين: تقدر تعمل حاجة فيه؟ وحصل إيه قبل كده في موقف زي ده؟",
                "لو تقدر تعمل حاجة، اكتب أصغر خطوة.",
                "لو مش في إيدك، سيبها مكتوبة هنا وارجع لها في وقت تحدد."
            ),
            moreLabel = "إزاي أستخدمها؟",
            lessLabel = "اقفل"
        )
        GuideTopic.ACTIVATION -> GuideContent(
            title = "خطوة صغيرة أحسن من صفر",
            intro = "لما المزاج واطي، البداية هي أصعب حاجة. خطوة صغيرة بتكسر الحلقة.",
            steps = listOf(
                "اختار خطوة واحدة بس من القايمة.",
                "اعملها في أي وقت النهارده، مش لازم دلوقتي.",
                "علّم عليها لما تخلص، ومش لازم تكون متقنة.",
                "لو مش قادر، صغّرها للنص."
            ),
            moreLabel = "إزاي أبدأ؟",
            lessLabel = "اقفل"
        )
        GuideTopic.GRATITUDE -> GuideContent(
            title = "حاجة حلوة واحدة كفاية",
            intro = "مش لازم تكون حاجة كبيرة. الحاجات الصغيرة هي اللي بتفرق.",
            steps = listOf(
                "اكتب حاجة واحدة على الأقل، مش لازم تلاتة.",
                "ممكن تكون حاجة حصلت النهارده أو حاجة حد قالها لك.",
                "اللي بتكتبه بيرجعلك في الإشعارات بعدين."
            ),
            moreLabel = "إزاي أكتبها؟",
            lessLabel = "اقفل"
        )
        GuideTopic.PMR -> GuideContent(
            title = "هشدّ وأسيب، عضلة عضلة",
            intro = "لما تشد عضلة وتسيها، الجسم بيفهم الفرق بين التوتر والراحة.",
            steps = listOf(
                "اقعد أو ارتاح في مكان هادي.",
                "هشدّ العضلة 5 ثواني خفيف، وبعدها سيبها 10 ثواني.",
                "ركّز على الفرق بين الشد والراحة.",
                "لو عضلة وجعاك، سيبها من غير شد."
            ),
            moreLabel = "إزاي أعملها؟",
            lessLabel = "اقفل"
        )
        GuideTopic.SOS -> GuideContent(
            title = "إنت في أمان، وهنهدي مع بعض",
            intro = "نوبة القلق أو الضيق مؤقتة وبتعدي. مش محتاج تعمل حاجة كبيرة، بس خطوة صغيرة.",
            steps = listOf(
                "اتنفس ببطء: شهيق 4 وزفير 6، خمس مرات.",
                "بص حواليك وسمّي 5 حاجات شايفها.",
                "لمس حاجة قريبة منك وحسّ بشكلها.",
                "لو لسه مضغوط، كلم حد تحبه أو استخدم أرقام الطوارئ."
            ),
            moreLabel = "إزاي أهدي نفسي؟",
            lessLabel = "اقفل"
        )
    }

    private fun english(topic: GuideTopic): GuideContent = when (topic) {
        GuideTopic.TOOLS -> GuideContent(
            title = "What is here",
            intro = "These are the exercises you do yourself. You do not need all of them, pick what fits how you feel now.",
            steps = listOf(
                "Anxious or tense: start with Calming breath.",
                "Head full of thoughts: try Changing your thoughts.",
                "Low mood: start with one small step in Small steps every day.",
                "Feeling overwhelmed: open the quick calmer (SOS) first.",
                "Tests and check-ins now have their own tab below."
            ),
            moreLabel = "How do I choose?",
            lessLabel = "Close"
        )
        GuideTopic.ASSESSMENTS -> GuideContent(
            title = "What these are",
            intro = "Simple questions that show where you are, like a scale shows your weight. Not a diagnosis.",
            steps = listOf(
                "Each test takes about 5 minutes.",
                "Answer for the last two weeks, not one day.",
                "The score is an indicator you can follow over time.",
                "If the score is high or it feels heavy, talk to a doctor."
            ),
            moreLabel = "How do I answer?",
            lessLabel = "Close"
        )
        GuideTopic.BREATHING -> GuideContent(
            title = "Before you start",
            intro = "Slow breathing settles your heart rate and calms your body in about two minutes.",
            steps = listOf(
                "Sit comfortably and drop your shoulders.",
                "Breathe in through your nose, gently.",
                "Let the out-breath be a little longer than the in-breath.",
                "If you feel dizzy, return to normal breathing and continue later."
            ),
            moreLabel = "How do I breathe?",
            lessLabel = "Close"
        )
        GuideTopic.CBT -> GuideContent(
            title = "The thought tires you, not the situation",
            intro = "This exercise helps you catch the thought that showed up and look at it from another side.",
            steps = listOf(
                "Write the situation: what actually happened?",
                "Write the thought that came first.",
                "Ask: what is the evidence for it? What is the evidence against it?",
                "Write a calmer thought that is closer to the facts.",
                "You do not have to fix everything at once."
            ),
            moreLabel = "Walk me through it",
            lessLabel = "Close"
        )
        GuideTopic.WORRY -> GuideContent(
            title = "Empty the worry instead of carrying it",
            intro = "A worry grows while it stays in your head. Written down, it becomes something you can look at.",
            steps = listOf(
                "Write what is worrying you in your own words.",
                "Two simple questions follow: can you do something about it, and what happened last time?",
                "If you can act, write the smallest next step.",
                "If you cannot, leave it written here for a set time."
            ),
            moreLabel = "How do I use this?",
            lessLabel = "Close"
        )
        GuideTopic.ACTIVATION -> GuideContent(
            title = "A small step beats zero",
            intro = "When mood is low, starting is the hardest part. A small step breaks the loop.",
            steps = listOf(
                "Pick one step only.",
                "Do it any time today, not right now.",
                "Tick it when done, it does not need to be perfect.",
                "If you cannot, make it half."
            ),
            moreLabel = "How do I start?",
            lessLabel = "Close"
        )
        GuideTopic.GRATITUDE -> GuideContent(
            title = "One good thing is enough",
            intro = "It does not need to be big. Small things are what count.",
            steps = listOf(
                "Write at least one thing, three are not required.",
                "It can be something today or something someone said.",
                "What you write comes back to you in notifications later."
            ),
            moreLabel = "How do I write it?",
            lessLabel = "Close"
        )
        GuideTopic.PMR -> GuideContent(
            title = "Tense, then let go",
            intro = "Tensing a muscle and releasing it teaches your body the difference between tension and rest.",
            steps = listOf(
                "Sit or lie somewhere quiet.",
                "Tense one muscle for 5 seconds gently, then let go for 10.",
                "Notice the difference between tense and relaxed.",
                "If a muscle hurts, release it without tensing."
            ),
            moreLabel = "How do I do it?",
            lessLabel = "Close"
        )
        GuideTopic.SOS -> GuideContent(
            title = "You are safe, let us settle together",
            intro = "A wave of anxiety or distress is temporary and it passes. You only need one small step.",
            steps = listOf(
                "Breathe slowly: in for 4, out for 6, five times.",
                "Look around and name 5 things you can see.",
                "Touch something near you and notice its shape.",
                "If it is still heavy, call someone you trust or use the emergency numbers."
            ),
            moreLabel = "How do I settle?",
            lessLabel = "Close"
        )
    }
}

@Composable
fun GuideCard(
    topic: GuideTopic,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val content = remember(topic, lang) { Guides.of(topic, lang) }
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(content.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        content.intro,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    content.steps.forEachIndexed { index, step ->
                        Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.testTag("guide_toggle_${topic.name}")
            ) {
                Text(if (expanded) content.lessLabel else content.moreLabel)
            }
        }
    }
}
