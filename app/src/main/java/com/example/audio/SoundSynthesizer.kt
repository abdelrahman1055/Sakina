package com.example.audio

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Pure Kotlin real-time stereo PCM 16-bit synthesizer.
 */
class SoundSynthesizer(
    private val sampleRate: Int = 44100,
    private val random: Random = Random(System.nanoTime())
) {
    private val twoPi = 2.0 * PI

    private val phaseLeft = HashMap<String, Double>()
    private val phaseRight = HashMap<String, Double>()
    private val gains = HashMap<String, Double>()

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

    // Wind gust LFO & filter state
    private var windGustPhase = 0.0
    private var windLp = 0.0

    // Fireplace hearth rumble + wood crackle impulses
    private var fireLp = 0.0
    private var crackleEnv = 0.0
    private var crackleBand = 0.0
    private var cracklePan = 0.5

    private val smoothStep: Double = 1.0 / (0.045 * sampleRate.coerceAtLeast(8000).toDouble())

    val currentSampleRate: Int get() = sampleRate

    fun hasFadingTracks(): Boolean = gains.values.any { it > 0.0005 }

    fun renderStereoFrames(
        frameCount: Int,
        activeVolumes: Map<String, Float>,
        masterGain: Float
    ): ShortArray {
        val output = ShortArray(frameCount * 2)
        if (frameCount <= 0) return output

        val specs = ArrayList<SoundTrackSpec>(activeVolumes.size + 4)
        val targets = ArrayList<Double>(activeVolumes.size + 4)

        activeVolumes.forEach { (id, vol) ->
            val spec = SoundCatalog.byId(id)
            if (spec != null) {
                specs.add(spec)
                targets.add(vol.toDouble().coerceIn(0.0, 1.0))
            }
        }
        if (gains.isNotEmpty()) {
            for (id in gains.keys.toList()) {
                if (!activeVolumes.containsKey(id)) {
                    val spec = SoundCatalog.byId(id)
                    if (spec != null) {
                        specs.add(spec)
                        targets.add(0.0)
                    }
                }
            }
        }

        if (specs.isEmpty()) return output
        val master = masterGain.toDouble().coerceIn(0.0, 1.0)
        if (master <= 0.0001) return output

        val invSr = 1.0 / sampleRate

        for (i in 0 until frameCount) {
            var mixL = 0.0
            var mixR = 0.0

            val white = random.nextDouble(-1.0, 1.0)
            val pink = nextPink(white)
            val brown = nextBrown(white)

            for (idx in specs.indices) {
                val spec = specs[idx]
                val target = targets[idx]
                val previous = gains[spec.id] ?: 0.0
                val g = previous + (target - previous) * smoothStep
                gains[spec.id] = g
                if (g <= 0.0002) continue

                when (spec.type) {
                    SoundSynthesisType.PURE_SINE -> {
                        val p = phaseLeft.getOrDefault(spec.id, 0.0)
                        val sample = sin(p) * 0.32 * g
                        var nextP = p + twoPi * spec.freqLeftHz * invSr
                        if (nextP >= twoPi) nextP -= twoPi
                        phaseLeft[spec.id] = nextP
                        mixL += sample
                        mixR += sample
                    }

                    SoundSynthesisType.BINAURAL -> {
                        val pL = phaseLeft.getOrDefault(spec.id, 0.0)
                        val pR = phaseRight.getOrDefault(spec.id, 0.0)
                        mixL += sin(pL) * 0.32 * g
                        mixR += sin(pR) * 0.32 * g
                        var nextL = pL + twoPi * spec.freqLeftHz * invSr
                        var nextR = pR + twoPi * spec.freqRightHz * invSr
                        if (nextL >= twoPi) nextL -= twoPi
                        if (nextR >= twoPi) nextR -= twoPi
                        phaseLeft[spec.id] = nextL
                        phaseRight[spec.id] = nextR
                    }

                    SoundSynthesisType.WHITE_NOISE -> {
                        val s = white * 0.22 * g
                        mixL += s
                        mixR += s
                    }

                    SoundSynthesisType.PINK_NOISE -> {
                        val s = pink * 0.40 * g
                        mixL += s
                        mixR += s
                    }

                    SoundSynthesisType.BROWN_NOISE -> {
                        val s = brown * 0.50 * g
                        mixL += s
                        mixR += s
                    }

                    SoundSynthesisType.RAIN -> {
                        rainLp = rainLp * 0.82 + pink * 0.18
                        if (random.nextDouble() < 0.0007) {
                            rainDropEnv = 0.25
                        }
                        rainDropEnv *= 0.992
                        val drop = white * rainDropEnv
                        val s = (rainLp * 0.55 + drop * 0.30) * g
                        mixL += s
                        mixR += s * 0.96
                    }

                    SoundSynthesisType.OCEAN_WAVES -> {
                        waveLfoPhase += twoPi * 0.11 * invSr
                        if (waveLfoPhase >= twoPi) waveLfoPhase -= twoPi
                        val swell = 0.30 + 0.70 * ((sin(waveLfoPhase) + 1.0) * 0.5)
                        val cutoff = 0.04 + 0.16 * swell
                        val src = brown * 0.75 + pink * 0.25
                        waveLpLeft += cutoff * (src - waveLpLeft)
                        waveLpRight += cutoff * (src * 0.98 - waveLpRight)
                        mixL += waveLpLeft * swell * 0.85 * g
                        mixR += waveLpRight * swell * 0.85 * g
                    }

                    SoundSynthesisType.WIND -> {
                        windGustPhase += twoPi * 0.07 * invSr
                        if (windGustPhase >= twoPi) windGustPhase -= twoPi
                        val gust = 0.40 + 0.60 * ((sin(windGustPhase) + 1.0) * 0.5)
                        val cutoff = 0.015 + 0.05 * gust
                        windLp += cutoff * (brown - windLp)
                        val s = windLp * 1.7 * gust * g
                        mixL += s
                        mixR += s * 0.90
                    }

                    SoundSynthesisType.FIREPLACE -> {
                        // Warm low hearth rumble + occasional crisp wood crackles with subtle stereo pan
                        fireLp = fireLp * 0.91 + brown * 0.09
                        if (random.nextDouble() < 0.0014) {
                            crackleEnv = 0.22 + random.nextDouble() * 0.48
                            cracklePan = 0.25 + random.nextDouble() * 0.50
                        }
                        crackleEnv *= 0.965
                        crackleBand = (white - crackleBand * 0.45) * crackleEnv
                        val baseHearth = fireLp * 0.65
                        mixL += (baseHearth + crackleBand * (1.1 - cracklePan)) * g
                        mixR += (baseHearth * 0.96 + crackleBand * (0.1 + cracklePan)) * g
                    }
                }
            }

            val finalL = tanh(mixL * 1.6 * master) * 32767.0
            val finalR = tanh(mixR * 1.6 * master) * 32767.0
            output[i * 2] = finalL.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            output[i * 2 + 1] = finalR.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        if (gains.isNotEmpty()) {
            val finished = gains.filterValues { it <= 0.0005 }.keys.filter { !activeVolumes.containsKey(it) }
            if (finished.isNotEmpty()) {
                finished.forEach {
                    gains.remove(it)
                    phaseLeft.remove(it)
                    phaseRight.remove(it)
                }
            }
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
        gains.clear()
    }
}
