package com.example.audio

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Pure Kotlin real-time stereo PCM 16-bit synthesizer (44.1 kHz).
 * Generates all tones, binaural beats, noise colors, rain, and ocean waves without external files.
 */
class SoundSynthesizer(
    private val sampleRate: Int = 44100,
    private val random: Random = Random(42)
) {
    private val twoPi = 2.0 * PI

    // Phase accumulators per track ID
    private val phaseLeft = HashMap<String, Double>()
    private val phaseRight = HashMap<String, Double>()

    // Pink noise Kellet filter state
    private var b0 = 0.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var b3 = 0.0
    private var b4 = 0.0
    private var b5 = 0.0
    private var b6 = 0.0

    // Brown noise integrator state
    private var brownLast = 0.0

    // Rain low-pass & droplet state
    private var rainLp = 0.0
    private var rainDropEnv = 0.0

    // Ocean wave LFO & filter state
    private var waveLfoPhase = 0.0
    private var waveLpLeft = 0.0
    private var waveLpRight = 0.0

    fun renderStereoFrames(
        frameCount: Int,
        activeVolumes: Map<String, Float>,
        masterGain: Float
    ): ShortArray {
        val output = ShortArray(frameCount * 2)
        if (activeVolumes.isEmpty() || masterGain <= 0.0001f) {
            return output
        }

        val activeSpecs = activeVolumes.entries.mapNotNull { (id, vol) ->
            val spec = SoundCatalog.byId(id)
            if (spec != null && vol > 0f) spec to vol else null
        }
        if (activeSpecs.isEmpty()) return output

        val invSr = 1.0 / sampleRate

        for (i in 0 until frameCount) {
            var mixL = 0.0
            var mixR = 0.0

            // Compute shared noise primitives once per sample if needed
            val white = random.nextDouble(-1.0, 1.0)
            val pink = nextPink(white)
            val brown = nextBrown(white)

            for ((spec, vol) in activeSpecs) {
                val v = vol.toDouble()
                when (spec.type) {
                    SoundSynthesisType.PURE_SINE -> {
                        val p = phaseLeft.getOrDefault(spec.id, 0.0)
                        val sample = sin(p) * 0.25 * v
                        var nextP = p + twoPi * spec.freqLeftHz * invSr
                        if (nextP >= twoPi) nextP -= twoPi
                        phaseLeft[spec.id] = nextP
                        mixL += sample
                        mixR += sample
                    }

                    SoundSynthesisType.BINAURAL -> {
                        val pL = phaseLeft.getOrDefault(spec.id, 0.0)
                        val pR = phaseRight.getOrDefault(spec.id, 0.0)
                        mixL += sin(pL) * 0.25 * v
                        mixR += sin(pR) * 0.25 * v
                        var nextL = pL + twoPi * spec.freqLeftHz * invSr
                        var nextR = pR + twoPi * spec.freqRightHz * invSr
                        if (nextL >= twoPi) nextL -= twoPi
                        if (nextR >= twoPi) nextR -= twoPi
                        phaseLeft[spec.id] = nextL
                        phaseRight[spec.id] = nextR
                    }

                    SoundSynthesisType.WHITE_NOISE -> {
                        val s = white * 0.20 * v
                        mixL += s
                        mixR += s
                    }

                    SoundSynthesisType.PINK_NOISE -> {
                        val s = pink * 0.35 * v
                        mixL += s
                        mixR += s
                    }

                    SoundSynthesisType.BROWN_NOISE -> {
                        val s = brown * 0.45 * v
                        mixL += s
                        mixR += s
                    }

                    SoundSynthesisType.RAIN -> {
                        // Soft low-passed pink noise + occasional delicate raindrop sparkle
                        rainLp = rainLp * 0.82 + pink * 0.18
                        if (random.nextDouble() < 0.0007) {
                            rainDropEnv = 0.25
                        }
                        rainDropEnv *= 0.992
                        val drop = white * rainDropEnv
                        val s = (rainLp * 0.50 + drop * 0.28) * v
                        mixL += s
                        mixR += s * 0.96
                    }

                    SoundSynthesisType.OCEAN_WAVES -> {
                        // ~0.11 Hz wave cycle (~9 seconds swell)
                        waveLfoPhase += twoPi * 0.11 * invSr
                        if (waveLfoPhase >= twoPi) waveLfoPhase -= twoPi
                        val swell = 0.30 + 0.70 * ((sin(waveLfoPhase) + 1.0) * 0.5)
                        val cutoff = 0.04 + 0.16 * swell
                        val src = brown * 0.75 + pink * 0.25
                        waveLpLeft += cutoff * (src - waveLpLeft)
                        waveLpRight += cutoff * (src * 0.98 - waveLpRight)
                        mixL += waveLpLeft * swell * 0.65 * v
                        mixR += waveLpRight * swell * 0.65 * v
                    }
                }
            }

            // Soft limiter via tanh to keep multi-track mixing gentle and distortion-free
            val finalL = tanh(mixL * masterGain) * 32767.0
            val finalR = tanh(mixR * masterGain) * 32767.0
            output[i * 2] = finalL.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            output[i * 2 + 1] = finalR.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        return output
    }

    private fun nextPink(white: Double): Double {
        b0 = 0.99886 * b0 + white * 0.0555179
        b1 = 0.99332 * b1 + white * 0.0750759
        b2 = 0.96900 * b2 + white * 0.1538520
        b3 = 0.86650 * b3 + white * 0.3104856
        b4 = 0.55000 * b4 + white * 0.5329522
        b5 = -0.7616 * b5 - white * 0.0168980
        val out = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11
        b6 = white * 0.115926
        return out
    }

    private fun nextBrown(white: Double): Double {
        brownLast = (brownLast + 0.02 * white) / 1.02
        return (brownLast * 3.0).coerceIn(-1.0, 1.0)
    }

    fun resetPhases() {
        phaseLeft.clear()
        phaseRight.clear()
    }
}
