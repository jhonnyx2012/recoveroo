package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AudioCueSynthesizerTest {

    @Test
    fun allStandardAndExpandedCueKeysSynthesizeNonEmptyCalmPcmBuffers() {
        val cueKeys = listOf(
            AudioCueKeys.READY,
            AudioCueKeys.SESSION_START,
            AudioCueKeys.UP_NEXT,
            AudioCueKeys.COUNTDOWN_TICK,
            AudioCueKeys.COUNTDOWN_GO,
            AudioCueKeys.EXERCISE_START_SKIP,
            AudioCueKeys.SWITCH_SIDES,
            AudioCueKeys.BREAK_START,
            AudioCueKeys.BETWEEN_SETS_REST,
            AudioCueKeys.SESSION_COMPLETE,
        )

        cueKeys.forEach { cueKey ->
            val pcm = AudioCueSynthesizer.synthesizePcm16(cueKey)
            assertTrue(pcm.isNotEmpty(), "Expected non-empty PCM buffer for $cueKey")

            val peak = AudioCueSynthesizer.peakAbsoluteAmplitude(pcm)
            assertTrue(peak in 10_000..22_000, "Expected calm audible non-clipping peak for $cueKey, got $peak")
            assertTrue(abs(pcm.first().toInt()) <= 2, "Expected zero-click start edge for $cueKey")
            assertTrue(abs(pcm.last().toInt()) <= 2, "Expected zero-click end edge for $cueKey")
        }
    }

    @Test
    fun softPluckOctaveCountdownGoIsSubstantiallyLongerThanCountdownTick() {
        val tickSamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.COUNTDOWN_TICK).size
        val goSamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.COUNTDOWN_GO).size

        assertTrue(goSamples > tickSamples * 2, "Expected Go tone ($goSamples) to sustain longer than Tick ($tickSamples)")
    }

    @Test
    fun sessionCompleteChimeIsLongerThanShortTransitionCues() {
        val readySamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.READY).size
        val switchSidesSamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.SWITCH_SIDES).size
        val completeSamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.SESSION_COMPLETE).size

        assertTrue(completeSamples > readySamples)
        assertTrue(completeSamples > switchSidesSamples)
    }

    @Test
    fun rainyWindowAmbientLoopHasExactTwentyEightSecondLengthSafeHeadroomAndSeamlessLoopEdge() {
        val pcm = AudioCueSynthesizer.synthesizeAmbientLoopPcm16()

        assertEquals(
            AudioCueSynthesizer.SAMPLE_RATE_HZ * AudioCueSynthesizer.AMBIENT_LOOP_DURATION_SECONDS,
            pcm.size,
        )
        val peak = AudioCueSynthesizer.peakAbsoluteAmplitude(pcm)
        assertTrue(peak in 11_000..16_000, "Expected non-clipping ambient headroom peak, got $peak")

        val boundaryDelta = abs(pcm.first().toInt() - pcm.last().toInt())
        assertTrue(
            boundaryDelta <= 1_400,
            "Expected seamless loop boundary without click, got delta=$boundaryDelta",
        )
    }

    @Test
    fun blankCueKeyReturnsEmptyPcmAndEmptyWav() {
        assertEquals(0, AudioCueSynthesizer.synthesizePcm16("").size)
        assertEquals(0, AudioCueSynthesizer.synthesizePcm16("   ").size)
        assertEquals(0, AudioCueSynthesizer.synthesizeWavBytes(" ").size)
    }

    @Test
    fun unknownCueKeyFallsBackToSafeGentleSingleTone() {
        val pcm = AudioCueSynthesizer.synthesizePcm16("custom_future_cue")

        assertTrue(pcm.isNotEmpty())
        assertTrue(AudioCueSynthesizer.peakAbsoluteAmplitude(pcm) in 10_000..22_000)
    }

    @Test
    fun subtleRepCompleteCueSynthesizesGentleZeroClickBufferQuieterThanCountdownTick() {
        val repPcm = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.REP_COMPLETE)
        val tickPcm = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.COUNTDOWN_TICK)

        assertTrue(repPcm.isNotEmpty())
        val repPeak = AudioCueSynthesizer.peakAbsoluteAmplitude(repPcm)
        val tickPeak = AudioCueSynthesizer.peakAbsoluteAmplitude(tickPcm)
        assertTrue(repPeak in 8_000..14_000, "Expected subtle rep cue peak, got $repPeak")
        assertTrue(repPeak < tickPeak, "Expected rep cue ($repPeak) to be gentler than countdown tick ($tickPeak)")
        assertTrue(abs(repPcm.first().toInt()) <= 2)
        assertTrue(abs(repPcm.last().toInt()) <= 2)
    }

    @Test
    fun wavEncodingProducesValidRiffWaveHeaderAndMatchingPayloadLength() {
        val pcm = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.COUNTDOWN_GO)
        val wav = AudioCueSynthesizer.encodeWav(pcm)

        assertEquals(AudioCueSynthesizer.WAV_HEADER_SIZE_BYTES + pcm.size * 2, wav.size)
        assertEquals("RIFF", wav.copyOfRange(0, 4).decodeToString())
        assertEquals("WAVE", wav.copyOfRange(8, 12).decodeToString())
        assertEquals("fmt ", wav.copyOfRange(12, 16).decodeToString())
        assertEquals("data", wav.copyOfRange(36, 40).decodeToString())
        assertEquals(AudioCueSynthesizer.SAMPLE_RATE_HZ, readIntLittleEndian(wav, 24))
        assertEquals(pcm.size * 2, readIntLittleEndian(wav, 40))
    }

    private fun readIntLittleEndian(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)
}
