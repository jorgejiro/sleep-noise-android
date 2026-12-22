package com.jjrapps.sleepnoise.audio

import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Steady rain, synthesised like everything else: no recording, so no loop (ADR 001).
 *
 * Three layers, and it takes all three to be heard as rain and not as one more colour:
 *
 * 1. **The bed**, thousands of distant drops nobody can tell apart. That is noise, a
 *    little darker than white: about -2 dB per octave.
 * 2. **The drops** close enough to be heard one by one: short decaying tones, at
 *    random moments, pitches and strengths.
 * 3. **The drift**: the level wanders by up to [GUST_DEPTH] over several seconds.
 *
 * What it does not have is events. A sound someone falls asleep to cannot surprise
 * them, so the drift is slow and shallow, and there is no thunder.
 *
 * Nothing is allocated while playing: the ringing drops live in fixed arrays.
 */
class RainGenerator(
    private val seed: Long = WhiteNoiseGenerator.DEFAULT_SEED,
    sampleRate: Int = SAMPLE_RATE,
    targetRms: Float = TARGET_RMS
) : FilteredNoiseGenerator(seed, sampleRate, targetRms) {

    // Bed. Spreading pole-zero pairs evenly over the octaves gives a slope gentler
    // than the 6 dB a single filter falls by.
    private val rumbleCut = onePole(BED_LOW_HZ, sampleRate)
    private val hissCut = onePole(BED_HIGH_HZ, sampleRate)
    private val poles = FloatArray(SLOPE_POLES_HZ.size) {
        exp(-TWO_PI * SLOPE_POLES_HZ[it] / sampleRate).toFloat()
    }
    private val zeros = FloatArray(SLOPE_POLES_HZ.size) {
        exp(-TWO_PI * SLOPE_POLES_HZ[it] * SLOPE_ZERO_RATIO / sampleRate).toFloat()
    }
    private val slopeIn = FloatArray(SLOPE_POLES_HZ.size)
    private val slopeOut = FloatArray(SLOPE_POLES_HZ.size)
    private var rumble = 0f
    private var bed = 0f

    // Drops. Each one is a vector that turns and shrinks: its height is the sample.
    private var random = Xoshiro256PlusPlus(seed xor DROP_SEED)
    private val dropX = FloatArray(MAX_DROPS)
    private val dropY = FloatArray(MAX_DROPS)
    private val turnX = FloatArray(MAX_DROPS)
    private val turnY = FloatArray(MAX_DROPS)
    private val dropLeft = IntArray(MAX_DROPS)
    private var ringing = 0
    private var untilNextDrop = 0

    // Drift.
    private val gustSamples = GUST_SECONDS * sampleRate
    private var gust = 1f
    private var gustStep = 0f
    private var gustLeft = 0

    init {
        calibrate()
    }

    override fun filter(sample: Float): Float =
        (nextBed(sample) + nextDrops() * DROP_LEVEL) * nextGust()

    private fun nextBed(sample: Float): Float {
        rumble += rumbleCut * (sample - rumble)
        var value = sample - rumble
        for (i in poles.indices) {
            val out = value - zeros[i] * slopeIn[i] + poles[i] * slopeOut[i]
            slopeIn[i] = value
            slopeOut[i] = out
            value = out
        }
        bed += hissCut * (value - bed)
        return bed
    }

    private fun nextDrops(): Float {
        if (untilNextDrop-- <= 0) {
            startDrop()
            // Exponential gaps are what "at random, so many a second" means.
            untilNextDrop = (-ln(1.0 - random.nextDouble()) * sampleRate / DROPS_PER_SECOND).toInt()
        }
        var sum = 0f
        var i = 0
        while (i < ringing) {
            sum += dropY[i]
            val x = dropX[i] * turnX[i] - dropY[i] * turnY[i]
            dropY[i] = dropX[i] * turnY[i] + dropY[i] * turnX[i]
            dropX[i] = x
            if (--dropLeft[i] <= 0) removeDrop(i) else i++
        }
        return sum
    }

    private fun startDrop() {
        // Under two ring at once on average, so a full house practically never
        // happens, and one drop fewer among sixteen is not something to hear.
        if (ringing == MAX_DROPS) return
        val seconds = between(0.004, 0.020)
        val angle = TWO_PI * between(700.0, 4_500.0) / sampleRate
        val shrink = exp(-between(250.0, 700.0) / sampleRate)
        val gaussian = sqrt(-2.0 * ln(1.0 - random.nextDouble())) * cos(TWO_PI * random.nextDouble())
        val i = ringing++
        // Log-normal: most drops are small and a few are not, as in real rain. Bounded,
        // because the tail has no end and one enormous drop is exactly a sudden sound.
        val strength = exp(DROP_SPREAD * gaussian.coerceIn(-MAX_DEVIATIONS, MAX_DEVIATIONS))
        // Either way up, at random. All starting upwards would add up to a DC offset.
        val sign = if (random.nextLong() < 0) -1.0 else 1.0
        dropX[i] = (strength * sign).toFloat()
        dropY[i] = 0f
        turnX[i] = (shrink * cos(angle)).toFloat()
        turnY[i] = (shrink * sin(angle)).toFloat()
        dropLeft[i] = (seconds * sampleRate).toInt()
    }

    private fun removeDrop(i: Int) {
        val last = --ringing
        dropX[i] = dropX[last]
        dropY[i] = dropY[last]
        turnX[i] = turnX[last]
        turnY[i] = turnY[last]
        dropLeft[i] = dropLeft[last]
    }

    private fun nextGust(): Float {
        if (gustLeft-- <= 0) {
            val target = between(1.0 - GUST_DEPTH, 1.0 + GUST_DEPTH).toFloat()
            gustStep = (target - gust) / gustSamples
            gustLeft = gustSamples - 1
        }
        gust += gustStep
        return gust
    }

    private fun between(from: Double, to: Double) = from + (to - from) * random.nextDouble()

    override fun resetFilter() {
        rumble = 0f
        bed = 0f
        slopeIn.fill(0f)
        slopeOut.fill(0f)
        random = Xoshiro256PlusPlus(seed xor DROP_SEED)
        ringing = 0
        untilNextDrop = 0
        gust = 1f
        gustStep = 0f
        gustLeft = 0
    }

    private companion object {
        const val BED_LOW_HZ = 150.0
        const val BED_HIGH_HZ = 5_500.0
        val SLOPE_POLES_HZ = doubleArrayOf(80.0, 320.0, 1_280.0, 5_120.0)

        /** Poles two octaves apart and zeros this far above them: -2,1 dB per octave. */
        val SLOPE_ZERO_RATIO = 4.0.pow(0.35)

        const val DROPS_PER_SECOND = 140.0
        const val DROP_SPREAD = 0.6
        const val MAX_DEVIATIONS = 2.0
        const val MAX_DROPS = 16

        /** Puts the drops 9 dB under the bed, the balance that was approved by ear. */
        const val DROP_LEVEL = 0.68f

        /** Up to one decibel either way, taking [GUST_SECONDS] to get there. */
        const val GUST_DEPTH = 0.12
        const val GUST_SECONDS = 7

        /** Keeps the drops from drawing the same numbers as the bed. */
        const val DROP_SEED = 0x7A1D_0D20_0000_0001L
    }
}
