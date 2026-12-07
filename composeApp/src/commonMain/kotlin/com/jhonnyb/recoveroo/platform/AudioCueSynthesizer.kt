package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

object AudioCueSynthesizer {
    const val SAMPLE_RATE_HZ: Int = 44_100
    const val CHANNEL_COUNT: Int = 1
    const val BITS_PER_SAMPLE: Int = 16
    const val WAV_HEADER_SIZE_BYTES: Int = 44
    const val AMBIENT_LOOP_DURATION_SECONDS: Int = 28

    private const val PEAK_AMPLITUDE_RATIO: Double = 0.48
    private const val COUNTDOWN_TICK_PEAK_RATIO: Double = 0.60
    private const val COUNTDOWN_GO_PEAK_RATIO: Double = 0.40
    private const val REP_COMPLETE_PEAK_RATIO: Double = 0.34
    private const val REP_COMPLETE_DURATION_MILLISECONDS: Int = 95
    private const val SECOND_HARMONIC_WEIGHT: Double = 0.18
    private const val ENVELOPE_EDGE_RATIO: Double = 0.22
    private const val MAX_PCM_16_VALUE: Double = 32_767.0

    // Standard recovery chime notes
    private const val NOTE_C5_HZ: Double = 523.25
    private const val NOTE_D5_HZ: Double = 587.33
    private const val NOTE_E5_HZ: Double = 659.25
    private const val NOTE_G5_HZ: Double = 783.99

    // Preset C — Soft Pluck Octave (3-2-1 -> Go)
    private const val NOTE_G4_HZ: Double = 392.00
    private const val COUNTDOWN_TICK_DURATION_MILLISECONDS: Int = 150
    private const val COUNTDOWN_GO_DURATION_MILLISECONDS: Int = 480
    private const val PLUCK_SECOND_HARMONIC_WEIGHT: Double = 0.35
    private const val PLUCK_THIRD_HARMONIC_WEIGHT: Double = 0.12

    // Track L — Rainy Window Lo-Fi (68 BPM-feel, 28s seamless 8-bar loop: Dmaj7 -> Bm7 -> Gmaj7 -> A6)
    // Kept at ~42% full scale (~-7.5 dBFS) so mixing with TTS/chimes never clips on emulators or low-end DACs.
    private const val AMBIENT_PEAK_AMPLITUDE_RATIO: Double = 0.42
    private const val AMBIENT_LOW_PASS_ALPHA: Double = 0.30

    private data class ToneSegment(
        val frequencyHz: Double,
        val durationMilliseconds: Int,
    )

    fun synthesizePcm16(cueKey: String): ShortArray {
        val normalizedKey = cueKey.trim()
        if (normalizedKey.isEmpty()) return ShortArray(0)

        return when (normalizedKey) {
            AudioCueKeys.COUNTDOWN_TICK -> synthesizeSoftPluckTone(
                frequencyHz = NOTE_G4_HZ,
                durationMilliseconds = COUNTDOWN_TICK_DURATION_MILLISECONDS,
                isSustainedGo = false,
            )

            AudioCueKeys.COUNTDOWN_GO -> synthesizeSoftPluckTone(
                frequencyHz = NOTE_G5_HZ,
                durationMilliseconds = COUNTDOWN_GO_DURATION_MILLISECONDS,
                isSustainedGo = true,
            )

            AudioCueKeys.REP_COMPLETE -> synthesizeSubtleRepPulse()

            AudioCueKeys.AMBIENT_CALM -> synthesizeAmbientLoopPcm16()

            else -> {
                val segments = segmentsForCue(normalizedKey)
                val totalSamples = segments.sumOf { sampleCountForMilliseconds(it.durationMilliseconds) }
                val output = ShortArray(totalSamples)

                var writeOffset = 0
                for (segment in segments) {
                    val segmentSamples = sampleCountForMilliseconds(segment.durationMilliseconds)
                    if (segment.frequencyHz > 0.0) {
                        writeWarmTone(
                            target = output,
                            offset = writeOffset,
                            length = segmentSamples,
                            frequencyHz = segment.frequencyHz,
                        )
                    }
                    writeOffset += segmentSamples
                }
                output
            }
        }
    }

    fun synthesizeWavBytes(cueKey: String): ByteArray {
        val pcmSamples = synthesizePcm16(cueKey)
        return encodeWav(pcmSamples)
    }

    fun synthesizeAmbientLoopPcm16(): ShortArray {
        val totalSamples = SAMPLE_RATE_HZ * AMBIENT_LOOP_DURATION_SECONDS
        val rawSamples = DoubleArray(totalSamples)
        val beatSeconds = AMBIENT_LOOP_DURATION_SECONDS.toDouble() / 32.0 // 8 bars * 4 beats = 32 beats (~68.6 BPM)
        val barSeconds = beatSeconds * 4.0

        var rngSeed = 4242L
        fun nextRandom(): Double {
            rngSeed = (rngSeed * 16807L) % 2_147_483_647L
            return (rngSeed.toDouble() / 1_073_741_823.5) - 1.0
        }

        addCircularSoftRain(target = rawSamples, amplitude = 0.035, nextRandom = ::nextRandom)

        val bars = listOf(
            Pair(
                doubleArrayOf(146.83, 220.00, 277.18, 369.99), // Dmaj7
                listOf(0.5 to 554.37, 2.0 to 587.33, 3.25 to 493.88),
            ),
            Pair(
                doubleArrayOf(123.47, 220.00, 293.66, 369.99), // Bm7
                listOf(0.5 to 440.00, 2.5 to 369.99),
            ),
            Pair(
                doubleArrayOf(196.00, 246.94, 293.66, 369.99), // Gmaj7
                listOf(0.5 to 493.88, 1.75 to 554.37, 3.0 to 587.33),
            ),
            Pair(
                doubleArrayOf(220.00, 277.18, 329.63, 369.99), // A6
                listOf(0.5 to 554.37, 2.25 to 440.00),
            ),
            Pair(
                doubleArrayOf(146.83, 220.00, 277.18, 369.99), // Dmaj7 (variation)
                listOf(0.5 to 659.25, 2.0 to 587.33, 3.0 to 554.37),
            ),
            Pair(
                doubleArrayOf(123.47, 220.00, 293.66, 369.99), // Bm7
                listOf(0.5 to 493.88, 2.0 to 440.00),
            ),
            Pair(
                doubleArrayOf(196.00, 246.94, 293.66, 369.99), // Gmaj7
                listOf(0.5 to 369.99, 1.75 to 440.00, 3.0 to 493.88),
            ),
            Pair(
                doubleArrayOf(220.00, 277.18, 329.63, 369.99), // A6
                listOf(0.5 to 440.00, 2.5 to 369.99),
            ),
        )

        bars.forEachIndexed { barIndex, (chordNotes, melodyNotes) ->
            val barStartSeconds = barIndex * barSeconds
            addCircularSoftPulse(target = rawSamples, startSeconds = barStartSeconds, amplitude = 0.085)
            addCircularBrushSnare(
                target = rawSamples,
                startSeconds = barStartSeconds + 2.0 * beatSeconds,
                amplitude = 0.085,
                nextRandom = ::nextRandom,
            )
            chordNotes.forEachIndexed { noteIndex, frequencyHz ->
                addCircularSoftChordNote(
                    target = rawSamples,
                    startSeconds = barStartSeconds + noteIndex * 0.05,
                    durationSeconds = 3.6 * beatSeconds,
                    frequencyHz = frequencyHz,
                    amplitude = 0.14,
                    h2Weight = 0.12,
                    h3Weight = 0.02,
                    decayTauSeconds = 1.8,
                )
            }
            for ((beatOffset, frequencyHz) in melodyNotes) {
                addCircularSoftChordNote(
                    target = rawSamples,
                    startSeconds = barStartSeconds + beatOffset * beatSeconds,
                    durationSeconds = 2.0 * beatSeconds,
                    frequencyHz = frequencyHz,
                    amplitude = 0.12,
                    h2Weight = 0.10,
                    h3Weight = 0.01,
                    decayTauSeconds = 1.5,
                )
            }
        }

        // Circular warm room reflections + low-pass polish for a 100% seamless loop
        val delay1 = sampleCountForMilliseconds(48)
        val delay2 = sampleCountForMilliseconds(105)
        var filteredState = 0.0
        val warmupCount = minOf(totalSamples, 3_000)
        for (index in (totalSamples - warmupCount) until totalSamples) {
            filteredState += AMBIENT_LOW_PASS_ALPHA * (rawSamples[index] - filteredState)
        }

        var maxObserved = 0.0
        val polished = DoubleArray(totalSamples)
        for (index in 0 until totalSamples) {
            val wet = rawSamples[(index - delay1 + totalSamples) % totalSamples] * 0.13 +
                rawSamples[(index - delay2 + totalSamples) % totalSamples] * 0.08
            val mixed = rawSamples[index] * 0.83 + wet
            filteredState += AMBIENT_LOW_PASS_ALPHA * (mixed - filteredState)
            polished[index] = filteredState
            val magnitude = abs(filteredState)
            if (magnitude > maxObserved) maxObserved = magnitude
        }

        val scale = if (maxObserved > 0.0) {
            (AMBIENT_PEAK_AMPLITUDE_RATIO * MAX_PCM_16_VALUE) / maxObserved
        } else {
            0.0
        }

        return ShortArray(totalSamples) { index ->
            (polished[index] * scale)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun addCircularSoftRain(
        target: DoubleArray,
        amplitude: Double,
        nextRandom: () -> Double,
    ) {
        val totalSamples = target.size
        val rain = DoubleArray(totalSamples)
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0
        var lowPass = 0.0
        for (index in 0 until totalSamples) {
            val white = nextRandom()
            b0 = 0.997 * b0 + white * 0.029
            b1 = 0.985 * b1 + white * 0.032
            b2 = 0.950 * b2 + white * 0.048
            lowPass += 0.12 * ((b0 + b1 + b2 + white * 0.015) - lowPass)
            rain[index] = lowPass
        }
        val crossfadeSamples = sampleCountForMilliseconds(500).coerceAtMost(totalSamples / 4)
        for (index in 0 until crossfadeSamples) {
            val factor = index.toDouble() / crossfadeSamples.toDouble()
            rain[index] = rain[index] * factor + rain[totalSamples - crossfadeSamples + index] * (1.0 - factor)
        }
        var peak = 0.0
        for (sample in rain) {
            val magnitude = abs(sample)
            if (magnitude > peak) peak = magnitude
        }
        val scale = if (peak > 0.0) amplitude / peak else 0.0
        for (index in 0 until totalSamples) {
            target[index] += rain[index] * scale
        }
    }

    private fun addCircularBrushSnare(
        target: DoubleArray,
        startSeconds: Double,
        amplitude: Double,
        nextRandom: () -> Double,
    ) {
        val totalSamples = target.size
        val startIndex = (startSeconds * SAMPLE_RATE_HZ).toInt()
        val length = sampleCountForMilliseconds(110)
        var lowPass = 0.0
        var highPass = 0.0
        var previous = 0.0
        for (i in 0 until length) {
            val timeSeconds = i.toDouble() / SAMPLE_RATE_HZ.toDouble()
            val noise = nextRandom()
            highPass = 0.85 * (highPass + noise - previous)
            previous = noise
            lowPass += 0.22 * (highPass - lowPass)
            val body = sin(2.0 * PI * 195.0 * timeSeconds) * exp(-timeSeconds / 0.022) * 0.35
            val envelope = exp(-timeSeconds / 0.032)
            target[(startIndex + i) % totalSamples] += (lowPass * envelope + body) * amplitude
        }
    }

    private fun addCircularSoftChordNote(
        target: DoubleArray,
        startSeconds: Double,
        durationSeconds: Double,
        frequencyHz: Double,
        amplitude: Double,
        h2Weight: Double,
        h3Weight: Double,
        decayTauSeconds: Double,
    ) {
        val totalSamples = target.size
        val startIndex = (startSeconds * SAMPLE_RATE_HZ).toInt()
        val length = (durationSeconds * SAMPLE_RATE_HZ).toInt()
        val attackSamples = (0.02 * SAMPLE_RATE_HZ).toInt().coerceAtLeast(1)
        val releaseSamples = (minOf(durationSeconds * 0.3, 0.25) * SAMPLE_RATE_HZ).toInt().coerceAtLeast(1)
        val normalization = 1.0 / (1.0 + h2Weight + h3Weight)

        for (i in 0 until length) {
            val timeSeconds = i.toDouble() / SAMPLE_RATE_HZ.toDouble()
            var envelope = exp(-timeSeconds / decayTauSeconds)
            if (i < attackSamples) {
                envelope *= 0.5 * (1.0 - cos(PI * i.toDouble() / attackSamples.toDouble()))
            }
            if (i >= length - releaseSamples) {
                val remaining = (length - 1 - i).coerceAtLeast(0)
                envelope *= 0.5 * (1.0 - cos(PI * remaining.toDouble() / releaseSamples.toDouble()))
            }
            val wave = (
                sin(2.0 * PI * frequencyHz * timeSeconds) +
                    h2Weight * exp(-timeSeconds / (decayTauSeconds * 0.35)) *
                    sin(2.0 * PI * frequencyHz * 2.0 * timeSeconds) +
                    h3Weight * exp(-timeSeconds / (decayTauSeconds * 0.18)) *
                    sin(2.0 * PI * frequencyHz * 3.0 * timeSeconds)
                ) * normalization
            target[(startIndex + i) % totalSamples] += wave * envelope * amplitude
        }
    }

    private fun addCircularSoftPulse(
        target: DoubleArray,
        startSeconds: Double,
        amplitude: Double,
    ) {
        val totalSamples = target.size
        val startIndex = (startSeconds * SAMPLE_RATE_HZ).toInt()
        val length = (0.14 * SAMPLE_RATE_HZ).toInt()
        var phase = 0.0
        for (i in 0 until length) {
            val timeSeconds = i.toDouble() / SAMPLE_RATE_HZ.toDouble()
            val frequencyHz = 76.0 + 42.0 * exp(-timeSeconds / 0.035)
            phase += 2.0 * PI * frequencyHz / SAMPLE_RATE_HZ.toDouble()
            val attack = if (i < 300) i.toDouble() / 300.0 else 1.0
            val envelope = attack * exp(-timeSeconds / 0.045)
            target[(startIndex + i) % totalSamples] += sin(phase) * envelope * amplitude
        }
    }

    fun synthesizeAmbientLoopWavBytes(): ByteArray = encodeWav(synthesizeAmbientLoopPcm16())

    fun encodeWav(pcmSamples: ShortArray): ByteArray {
        if (pcmSamples.isEmpty()) return ByteArray(0)

        val dataSizeBytes = pcmSamples.size * (BITS_PER_SAMPLE / 8)
        val byteRate = SAMPLE_RATE_HZ * CHANNEL_COUNT * (BITS_PER_SAMPLE / 8)
        val blockAlign = CHANNEL_COUNT * (BITS_PER_SAMPLE / 8)
        val riffChunkSize = 36 + dataSizeBytes

        val wavBytes = ByteArray(WAV_HEADER_SIZE_BYTES + dataSizeBytes)
        writeAscii(wavBytes, 0, "RIFF")
        writeIntLittleEndian(wavBytes, 4, riffChunkSize)
        writeAscii(wavBytes, 8, "WAVE")
        writeAscii(wavBytes, 12, "fmt ")
        writeIntLittleEndian(wavBytes, 16, 16)
        writeShortLittleEndian(wavBytes, 20, 1)
        writeShortLittleEndian(wavBytes, 22, CHANNEL_COUNT)
        writeIntLittleEndian(wavBytes, 24, SAMPLE_RATE_HZ)
        writeIntLittleEndian(wavBytes, 28, byteRate)
        writeShortLittleEndian(wavBytes, 32, blockAlign)
        writeShortLittleEndian(wavBytes, 34, BITS_PER_SAMPLE)
        writeAscii(wavBytes, 36, "data")
        writeIntLittleEndian(wavBytes, 40, dataSizeBytes)

        var byteIndex = WAV_HEADER_SIZE_BYTES
        for (sample in pcmSamples) {
            val value = sample.toInt()
            wavBytes[byteIndex++] = (value and 0xFF).toByte()
            wavBytes[byteIndex++] = ((value shr 8) and 0xFF).toByte()
        }
        return wavBytes
    }

    private fun synthesizeSoftPluckTone(
        frequencyHz: Double,
        durationMilliseconds: Int,
        isSustainedGo: Boolean,
    ): ShortArray {
        val drySamples = sampleCountForMilliseconds(durationMilliseconds)
        val tailSamples = sampleCountForMilliseconds(if (isSustainedGo) 160 else 110)
        val totalSamples = drySamples + tailSamples
        if (drySamples <= 0) return ShortArray(0)

        val attackSamples = sampleCountForMilliseconds(6).coerceAtLeast(1)
        val dryReleaseSamples = sampleCountForMilliseconds(if (isSustainedGo) 95 else 32)
            .coerceAtMost(drySamples / 2)
            .coerceAtLeast(1)
        val h2DecaySeconds = if (isSustainedGo) 0.14 else 0.050
        val h3DecaySeconds = if (isSustainedGo) 0.045 else 0.024
        val normalization = 1.0 / (1.0 + PLUCK_SECOND_HARMONIC_WEIGHT + PLUCK_THIRD_HARMONIC_WEIGHT)

        val dry = DoubleArray(totalSamples)
        for (index in 0 until drySamples) {
            val timeSeconds = index.toDouble() / SAMPLE_RATE_HZ.toDouble()
            val fundamental = sin(2.0 * PI * frequencyHz * timeSeconds)
            val secondHarmonic = sin(2.0 * PI * frequencyHz * 2.0 * timeSeconds) *
                PLUCK_SECOND_HARMONIC_WEIGHT * exp(-timeSeconds / h2DecaySeconds)
            val thirdHarmonic = sin(2.0 * PI * frequencyHz * 3.0 * timeSeconds) *
                PLUCK_THIRD_HARMONIC_WEIGHT * exp(-timeSeconds / h3DecaySeconds)

            val attackEnvelope = if (index < attackSamples) {
                0.5 * (1.0 - cos(PI * index.toDouble() / attackSamples.toDouble()))
            } else {
                1.0
            }

            val bodyEnvelope = if (isSustainedGo) {
                0.76 + 0.24 * exp(-timeSeconds / 0.20)
            } else {
                exp(-timeSeconds / 0.115)
            }

            val releaseEnvelope = if (index >= drySamples - dryReleaseSamples) {
                val remaining = (drySamples - 1 - index).coerceAtLeast(0)
                0.5 * (1.0 - cos(PI * remaining.toDouble() / dryReleaseSamples.toDouble()))
            } else {
                1.0
            }

            dry[index] = (fundamental + secondHarmonic + thirdHarmonic) *
                normalization * attackEnvelope * bodyEnvelope * releaseEnvelope
        }

        // Warm low-pass filter (~1800 Hz feel) + subtle studio room early reflections
        val lowPassAlpha = 0.22
        val filtered = DoubleArray(totalSamples)
        var state = 0.0
        for (index in 0 until totalSamples) {
            state += lowPassAlpha * (dry[index] - state)
            filtered[index] = state
        }

        val tap1Delay = sampleCountForMilliseconds(24)
        val tap2Delay = sampleCountForMilliseconds(51)
        val tap3Delay = sampleCountForMilliseconds(83)
        val endFadeSamples = sampleCountForMilliseconds(24).coerceAtMost(totalSamples / 4).coerceAtLeast(1)

        val mixed = DoubleArray(totalSamples)
        var maxObserved = 0.0
        for (index in 0 until totalSamples) {
            var sample = filtered[index] * 0.82
            if (index >= tap1Delay) sample += filtered[index - tap1Delay] * 0.14
            if (index >= tap2Delay) sample += filtered[index - tap2Delay] * 0.09
            if (index >= tap3Delay) sample += filtered[index - tap3Delay] * 0.05

            if (index >= totalSamples - endFadeSamples) {
                val remaining = (totalSamples - 1 - index).coerceAtLeast(0)
                sample *= 0.5 * (1.0 - cos(PI * remaining.toDouble() / endFadeSamples.toDouble()))
            }
            mixed[index] = sample
            val magnitude = abs(sample)
            if (magnitude > maxObserved) maxObserved = magnitude
        }

        val targetPeakRatio = if (isSustainedGo) COUNTDOWN_GO_PEAK_RATIO else COUNTDOWN_TICK_PEAK_RATIO
        val scale = if (maxObserved > 0.0) {
            (targetPeakRatio * MAX_PCM_16_VALUE) / maxObserved
        } else {
            0.0
        }

        return ShortArray(totalSamples) { index ->
            (mixed[index] * scale)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun synthesizeSubtleRepPulse(): ShortArray {
        val drySamples = sampleCountForMilliseconds(REP_COMPLETE_DURATION_MILLISECONDS)
        val tailSamples = sampleCountForMilliseconds(65)
        val totalSamples = drySamples + tailSamples
        if (drySamples <= 0) return ShortArray(0)

        val attackSamples = sampleCountForMilliseconds(8).coerceAtLeast(1)
        val endFadeSamples = sampleCountForMilliseconds(22).coerceAtMost(totalSamples / 4).coerceAtLeast(1)
        val harmonicWeight = 0.24
        val normalization = 1.0 / (1.0 + harmonicWeight)

        val raw = DoubleArray(totalSamples)
        var maxObserved = 0.0
        for (index in 0 until totalSamples) {
            val timeSeconds = index.toDouble() / SAMPLE_RATE_HZ.toDouble()
            val fundamental = sin(2.0 * PI * NOTE_C5_HZ * timeSeconds)
            val harmonic = sin(2.0 * PI * NOTE_C5_HZ * 2.0 * timeSeconds) *
                harmonicWeight * exp(-timeSeconds / 0.032)

            val attack = if (index < attackSamples) {
                0.5 * (1.0 - cos(PI * index.toDouble() / attackSamples.toDouble()))
            } else {
                1.0
            }
            val decay = exp(-timeSeconds / 0.055)
            val endFade = if (index >= totalSamples - endFadeSamples) {
                val remaining = (totalSamples - 1 - index).coerceAtLeast(0)
                0.5 * (1.0 - cos(PI * remaining.toDouble() / endFadeSamples.toDouble()))
            } else {
                1.0
            }

            val sample = (fundamental + harmonic) * normalization * attack * decay * endFade
            raw[index] = sample
            val magnitude = abs(sample)
            if (magnitude > maxObserved) maxObserved = magnitude
        }

        val scale = if (maxObserved > 0.0) {
            (REP_COMPLETE_PEAK_RATIO * MAX_PCM_16_VALUE) / maxObserved
        } else {
            0.0
        }

        return ShortArray(totalSamples) { index ->
            (raw[index] * scale)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun segmentsForCue(normalizedKey: String): List<ToneSegment> = when (normalizedKey) {
        AudioCueKeys.READY,
        AudioCueKeys.SESSION_START,
        -> listOf(
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 25),
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 170),
        )

        AudioCueKeys.UP_NEXT -> listOf(
            ToneSegment(frequencyHz = NOTE_D5_HZ, durationMilliseconds = 110),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 20),
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 150),
        )

        AudioCueKeys.EXERCISE_START_SKIP -> listOf(
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 160),
        )

        AudioCueKeys.SWITCH_SIDES -> listOf(
            ToneSegment(frequencyHz = NOTE_D5_HZ, durationMilliseconds = 110),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 60),
            ToneSegment(frequencyHz = NOTE_D5_HZ, durationMilliseconds = 110),
        )

        AudioCueKeys.BREAK_START,
        AudioCueKeys.BETWEEN_SETS_REST,
        -> listOf(
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 25),
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 180),
        )

        AudioCueKeys.SESSION_COMPLETE -> listOf(
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 20),
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 20),
            ToneSegment(frequencyHz = NOTE_G5_HZ, durationMilliseconds = 220),
        )

        else -> listOf(
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 140),
        )
    }

    private fun writeWarmTone(
        target: ShortArray,
        offset: Int,
        length: Int,
        frequencyHz: Double,
    ) {
        if (length <= 0) return
        val fadeSamples = (length * ENVELOPE_EDGE_RATIO).roundToInt().coerceAtLeast(1)
        val normalization = 1.0 / (1.0 + SECOND_HARMONIC_WEIGHT)

        for (index in 0 until length) {
            val timeSeconds = index.toDouble() / SAMPLE_RATE_HZ.toDouble()
            val fundamental = sin(2.0 * PI * frequencyHz * timeSeconds)
            val harmonic = sin(2.0 * PI * frequencyHz * 2.0 * timeSeconds)
            val blendedWave = (fundamental + SECOND_HARMONIC_WEIGHT * harmonic) * normalization

            val envelope = when {
                index < fadeSamples -> 0.5 * (1.0 - cos(PI * index.toDouble() / fadeSamples.toDouble()))
                index >= length - fadeSamples -> {
                    val remaining = (length - 1 - index).coerceAtLeast(0)
                    0.5 * (1.0 - cos(PI * remaining.toDouble() / fadeSamples.toDouble()))
                }
                else -> 1.0
            }

            val scaledSample = (blendedWave * envelope * PEAK_AMPLITUDE_RATIO * MAX_PCM_16_VALUE)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            target[offset + index] = scaledSample.toShort()
        }
    }

    private fun sampleCountForMilliseconds(durationMilliseconds: Int): Int =
        ((SAMPLE_RATE_HZ.toLong() * durationMilliseconds.coerceAtLeast(0).toLong()) / 1_000L).toInt()

    private fun writeAscii(buffer: ByteArray, offset: Int, text: String) {
        for (index in text.indices) {
            buffer[offset + index] = text[index].code.toByte()
        }
    }

    private fun writeIntLittleEndian(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value and 0xFF).toByte()
        buffer[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buffer[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buffer[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLittleEndian(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value and 0xFF).toByte()
        buffer[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }

    internal fun peakAbsoluteAmplitude(samples: ShortArray): Int {
        var peak = 0
        for (sample in samples) {
            val magnitude = abs(sample.toInt())
            if (magnitude > peak) peak = magnitude
        }
        return peak
    }
}
