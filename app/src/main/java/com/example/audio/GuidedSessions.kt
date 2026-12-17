package com.example.audio

import com.example.i18n.AppLanguage

/**
 * Recorded guided sessions with a real human voice.
 * Every track is the same format (44.1 kHz mono AAC, -16 LUFS) so nothing clicks or jumps in volume.
 */
data class GuidedSession(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val noteAr: String,
    val noteEn: String,
    val asset: String,
    val durationSec: Int
)

object GuidedSessions {

    val all: List<GuidedSession> = listOf(
        GuidedSession(
            id = "quick_calm",
            titleAr = "تهدئة سريعة",
            titleEn = "Quick calm",
            noteAr = "دقيقة واحدة لما تكون مضغوط",
            noteEn = "One minute when you feel tense",
            asset = "guided/quick_calm.m4a",
            durationSec = 65
        ),
        GuidedSession(
            id = "relax_breath",
            titleAr = "تنفّس استرخاء",
            titleEn = "Calming breath",
            noteAr = "دقيقة ونص تنفس موجّه خطوة خطوة",
            noteEn = "90 seconds of guided breathing",
            asset = "guided/relax_breath.m4a",
            durationSec = 92
        ),
        GuidedSession(
            id = "body_relax",
            titleAr = "إرخاء الجسم",
            titleEn = "Body relaxation",
            noteAr = "إرخاء عضلة عضلة بصوت هادي",
            noteEn = "Muscle by muscle, in a calm voice",
            asset = "guided/body_relax.m4a",
            durationSec = 80
        ),
        GuidedSession(
            id = "sleep",
            titleAr = "قبل النوم",
            titleEn = "Before sleep",
            noteAr = "لما تحس إن النوم لسه بعيد",
            noteEn = "When sleep still feels far",
            asset = "guided/sleep.m4a",
            durationSec = 71
        )
    )

    fun byId(id: String?): GuidedSession? = all.firstOrNull { it.id == id }

    fun title(session: GuidedSession, lang: AppLanguage): String =
        if (lang == AppLanguage.AR) session.titleAr else session.titleEn

    fun note(session: GuidedSession, lang: AppLanguage): String =
        if (lang == AppLanguage.AR) session.noteAr else session.noteEn
}
