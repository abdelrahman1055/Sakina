package com.example.domain

import com.example.i18n.AppLanguage

data class CognitiveDistortion(
    val id: String,
    val title: String,
    val description: String
)

object CognitiveDistortions {
    fun listFor(lang: AppLanguage): List<CognitiveDistortion> = when (lang) {
        AppLanguage.AR -> listOf(
            CognitiveDistortion("all_or_nothing", "تفكير يا أبيض يا أسود", "إنك تشوف الحاجة يا نجاح كامل يا فشل كامل ومفيش نص نص (زي: لو ما ظبطتش 100% يبقى أنا فاشل)."),
            CognitiveDistortion("catastrophizing", "التهويل وتضخيم الأمور", "إن دماغك دايماً تتوقع أسوأ سيناريو ممكن وتكبره أوي."),
            CognitiveDistortion("mind_reading", "قراءة أفكار الناس", "إنك تفترض إنك عارف اللي قدامك بيفكر فيك إزاي بالسلب من غير ما يكون فيه دليل."),
            CognitiveDistortion("mental_filter", "التركيز على الوحش بس", "إنك تركز على غلطة أو تفصيلة وحشة وتنسى كل الحاجات الكويسة اللي حصلت في يومك."),
            CognitiveDistortion("overgeneralization", "التعميم على طول", "إنك تاخد موقف واحد عابر وتخليه قاعدة ثابتة (زي: أنا دايماً بيحصلي كده)."),
            CognitiveDistortion("self_blame", "لوم النفس زيادة عن اللزوم", "إنك تشيل نفسك ذنب حاجات أصلاً مش في إيدك ولا تحت سيطرتك.")
        )
        AppLanguage.EN -> listOf(
            CognitiveDistortion("all_or_nothing", "All-or-Nothing Thinking", "Seeing things in black-and-white categories with no middle ground."),
            CognitiveDistortion("catastrophizing", "Catastrophizing", "Expecting the worst possible outcome and magnifying its likelihood."),
            CognitiveDistortion("mind_reading", "Mind Reading", "Assuming others are thinking negatively about you without real evidence."),
            CognitiveDistortion("mental_filter", "Mental Filter", "Focusing on one negative detail while ignoring all positives."),
            CognitiveDistortion("overgeneralization", "Overgeneralization", "Turning one isolated setback into a permanent rule ('always' / 'never')."),
            CognitiveDistortion("self_blame", "Excessive Self-Blame", "Holding yourself responsible for events outside your control.")
        )
    }
}
