package com.example.audio

import com.example.i18n.AppLanguage

enum class SoundGroup {
    NATURE_AND_NOISE,
    PURE_FREQUENCY,
    BINAURAL_BEAT
}

enum class SoundSynthesisType {
    PURE_SINE,
    BINAURAL,
    WHITE_NOISE,
    PINK_NOISE,
    BROWN_NOISE,
    RAIN,
    OCEAN_WAVES
}

data class SoundTrackSpec(
    val id: String,
    val group: SoundGroup,
    val type: SoundSynthesisType,
    val labelAr: String,
    val labelEn: String,
    val freqLeftHz: Double = 0.0,
    val freqRightHz: Double = 0.0
) {
    fun localizedLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.AR || lang == AppLanguage.UR) labelAr else labelEn
}

object SoundCatalog {
    val tracks: List<SoundTrackSpec> = listOf(
        // Pure frequencies
        SoundTrackSpec("freq_174", SoundGroup.PURE_FREQUENCY, SoundSynthesisType.PURE_SINE, "174 هرتز — استرخاء عميق", "174 Hz — Deep Relaxation", 174.0, 174.0),
        SoundTrackSpec("freq_285", SoundGroup.PURE_FREQUENCY, SoundSynthesisType.PURE_SINE, "285 هرتز — توازن وهدوء", "285 Hz — Calm Balance", 285.0, 285.0),
        SoundTrackSpec("freq_396", SoundGroup.PURE_FREQUENCY, SoundSynthesisType.PURE_SINE, "396 هرتز — فك التوتر", "396 Hz — Release Tension", 396.0, 396.0),
        SoundTrackSpec("freq_432", SoundGroup.PURE_FREQUENCY, SoundSynthesisType.PURE_SINE, "432 هرتز — صوت رايق وهادي", "432 Hz — Harmonic Calm", 432.0, 432.0),
        SoundTrackSpec("freq_528", SoundGroup.PURE_FREQUENCY, SoundSynthesisType.PURE_SINE, "528 هرتز — صفاء بال", "528 Hz — Mental Clarity", 528.0, 528.0),

        // Binaural beats (require headphones)
        SoundTrackSpec("bin_delta", SoundGroup.BINAURAL_BEAT, SoundSynthesisType.BINAURAL, "دلتا 2 هرتز (للنوم العميق)", "Delta 2 Hz (Deep Sleep)", 110.0, 112.0),
        SoundTrackSpec("bin_theta", SoundGroup.BINAURAL_BEAT, SoundSynthesisType.BINAURAL, "ثيتا 6 هرتز (للاسترخاء)", "Theta 6 Hz (Relaxation)", 150.0, 156.0),
        SoundTrackSpec("bin_alpha", SoundGroup.BINAURAL_BEAT, SoundSynthesisType.BINAURAL, "ألفا 10 هرتز (هدوء وتركيز)", "Alpha 10 Hz (Calm Focus)", 200.0, 210.0),

        // Synthesized noise & nature
        SoundTrackSpec("noise_white", SoundGroup.NATURE_AND_NOISE, SoundSynthesisType.WHITE_NOISE, "ضوضاء بيضاء", "White Noise"),
        SoundTrackSpec("noise_pink", SoundGroup.NATURE_AND_NOISE, SoundSynthesisType.PINK_NOISE, "ضوضاء وردية ناعمة", "Pink Noise"),
        SoundTrackSpec("noise_brown", SoundGroup.NATURE_AND_NOISE, SoundSynthesisType.BROWN_NOISE, "ضوضاء بنية دافية", "Brown Noise"),
        SoundTrackSpec("nat_rain", SoundGroup.NATURE_AND_NOISE, SoundSynthesisType.RAIN, "صوت مطر هادي", "Gentle Rain"),
        SoundTrackSpec("nat_waves", SoundGroup.NATURE_AND_NOISE, SoundSynthesisType.OCEAN_WAVES, "أمواج البحر", "Ocean Waves")
    )

    fun byId(id: String): SoundTrackSpec? = tracks.firstOrNull { it.id == id }
}
