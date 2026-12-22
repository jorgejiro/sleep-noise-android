package com.jjrapps.sleepnoise.audio

/**
 * Green noise: a hump centred around 500 Hz, falling 12 dB per octave on both sides.
 *
 * No standard defines it. White, pink and brown are slopes; "green" is a name people
 * use for noise with its energy in the middle of the spectrum, so the shape here is a
 * choice, and it was approved by ear (ADR 009). What it has to be is *different* from
 * what was already in the app: no rumble, unlike brown, and no hiss, unlike the
 * masking noise.
 *
 * It puts more of its energy in the speech band than [MaskingNoiseGenerator] does,
 * and is still the worse masker: less of it lands in 1–4 kHz, the part that decides
 * whether the words can be understood.
 */
class GreenNoiseGenerator(
    seed: Long = WhiteNoiseGenerator.DEFAULT_SEED,
    sampleRate: Int = SAMPLE_RATE,
    targetRms: Float = TARGET_RMS
) : FilteredNoiseGenerator(seed, sampleRate, targetRms) {

    private val low = onePole(HIGH_PASS_HZ, sampleRate)
    private val high = onePole(LOW_PASS_HZ, sampleRate)

    private var highPass1 = 0f
    private var highPass2 = 0f
    private var lowPass1 = 0f
    private var lowPass2 = 0f

    init {
        calibrate()
    }

    override fun filter(sample: Float): Float {
        // A high-pass is whatever the low-pass leaves behind.
        highPass1 += low * (sample - highPass1)
        val once = sample - highPass1
        highPass2 += low * (once - highPass2)
        val twice = once - highPass2
        lowPass1 += high * (twice - lowPass1)
        lowPass2 += high * (lowPass1 - lowPass2)
        return lowPass2
    }

    override fun resetFilter() {
        highPass1 = 0f
        highPass2 = 0f
        lowPass1 = 0f
        lowPass2 = 0f
    }

    private companion object {
        const val HIGH_PASS_HZ = 350.0
        const val LOW_PASS_HZ = 700.0
    }
}
