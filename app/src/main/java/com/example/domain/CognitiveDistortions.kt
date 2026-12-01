package com.example.domain

import com.example.i18n.AppLanguage

data class CognitiveDistortion(
    val title: String,
    val description: String
)

object CognitiveDistortions {
    fun listFor(lang: AppLanguage): List<CognitiveDistortion> = when (lang) {
        AppLanguage.AR -> listOf(
            CognitiveDistortion("تفكير يا أبيض يا أسود", "إنك تشوف الحاجة يا نجاح كامل يا فشل كامل ومفيش نص نص (زي: لو ما ظبطتش 100% يبقى أنا فاشل)."),
            CognitiveDistortion("التهويل وتضخيم الأمور", "إن دماغك دايماً تتوقع أسوأ سيناريو ممكن وتكبره أوي."),
            CognitiveDistortion("قراءة أفكار الناس", "إنك تفترض إنك عارف اللي قدامك بيفكر فيك إزاي بالسلب من غير ما يكون فيه دليل."),
            CognitiveDistortion("التركيز على الوحش بس", "إنك تركز على غلطة أو تفصيلة وحشة وتنسى كل الحاجات الكويسة اللي حصلت في يومك."),
            CognitiveDistortion("التعميم على طول", "إنك تاخد موقف واحد عابر وتخليه قاعدة ثابتة (زي: أنا دايماً بيحصلي كده)."),
            CognitiveDistortion("لوم النفس زيادة عن اللزوم", "إنك تشيل نفسك ذنب حاجات أصلاً مش في إيدك ولا تحت سيطرتك.")
        )
        AppLanguage.UR -> listOf(
            CognitiveDistortion("سب کچھ یا کچھ بھی نہیں", "ہر چیز کو صرف اچھا یا برا سمجھنا اور درمیانی راستہ نہ دیکھنا۔"),
            CognitiveDistortion("بات کو بڑھا چڑھا کر سوچنا", "ہمیشہ بدترین نتیجے کی توقع رکھنا۔"),
            CognitiveDistortion("دوسروں کے ذہن پڑھنا", "بغیر ثبوت کے یہ فرض کر لینا کہ لوگ آپ کے بارے میں منفی سوچ رہے ہیں۔"),
            CognitiveDistortion("منفی فلٹرنگ", "صرف ایک منفی بات پر توجہ دینا اور تمام مثبت پہلوؤں کو نظر انداز کرنا۔"),
            CognitiveDistortion("حد سے زیادہ عمومیت", "ایک واقعے سے ہمیشہ کے لیے منفی نتیجہ اخذ کر لینا۔"),
            CognitiveDistortion("خود کو ضرورت سے زیادہ قصوروار ٹھہرانا", "ایسے حالات کی ذمہ داری اپنے سر لینا جو آپ کے اختیار میں نہ ہوں۔")
        )
        AppLanguage.FR -> listOf(
            CognitiveDistortion("Pensée tout ou rien", "Voir les choses en noir ou blanc sans nuances."),
            CognitiveDistortion("Catastrophisme", "Imaginer systématiquement le pire scénario possible."),
            CognitiveDistortion("Lecture des pensées", "Supposer ce que les autres pensent négativement sans preuve."),
            CognitiveDistortion("Filtre mental", "Se concentrer uniquement sur un détail négatif."),
            CognitiveDistortion("Surgénéralisation", "Tirer une règle générale d'un seul événement."),
            CognitiveDistortion("Personnalisation", "Se blâmer pour des événements hors de son contrôle.")
        )
        AppLanguage.ES -> listOf(
            CognitiveDistortion("Pensamiento todo o nada", "Ver las situaciones en blanco o negro sin matices."),
            CognitiveDistortion("Catastrofismo", "Anticipar siempre el peor escenario posible."),
            CognitiveDistortion("Lectura de mente", "Asumir lo que otros piensan negativamente sin evidencia."),
            CognitiveDistortion("Filtro negativo", "Fijarse solo en un detalle negativo e ignorar lo positivo."),
            CognitiveDistortion("Sobregeneralización", "Sacar una conclusión permanente de un hecho aislado."),
            CognitiveDistortion("Autoculpa excesiva", "Culparse por eventos fuera de tu control.")
        )
        AppLanguage.TR -> listOf(
            CognitiveDistortion("Ya Hep Ya Hiç Düşüncesi", "Durumları ara tonlar olmadan sadece siyah veya beyaz görmek."),
            CognitiveDistortion("Felaketleştirme", "Her zaman mümkün olan en kötü senaryoyu beklemek."),
            CognitiveDistortion("Zihin Okuma", "Kanıt olmadan başkalarının hakkınızda olumsuz düşündüğünü varsaymak."),
            CognitiveDistortion("Olumsuz Filtreleme", "Tüm olumlu yanları görmezden gelip tek bir olumsuzluğa odaklanmak."),
            CognitiveDistortion("Aşırı Genelleme", "Tek bir olaydan kalıcı bir kural çıkarmak."),
            CognitiveDistortion("Aşırı Kendini Suçlama", "Kontrolünüz dışındaki olayların sorumluluğunu tamamen üstlenmek.")
        )
        AppLanguage.EN -> listOf(
            CognitiveDistortion("All-or-Nothing Thinking", "Seeing things in black-and-white categories with no middle ground."),
            CognitiveDistortion("Catastrophizing", "Expecting the worst possible outcome and magnifying its likelihood."),
            CognitiveDistortion("Mind Reading", "Assuming others are thinking negatively about you without real evidence."),
            CognitiveDistortion("Mental Filter", "Focusing on one negative detail while ignoring all positives."),
            CognitiveDistortion("Overgeneralization", "Turning one isolated setback into a permanent rule ('always' / 'never')."),
            CognitiveDistortion("Excessive Self-Blame", "Holding yourself responsible for events outside your control.")
        )
    }
}
