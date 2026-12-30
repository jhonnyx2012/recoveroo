package com.jhonnyb.recoveroo.ui.animation

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeStretchMotionTest {

    @Test
    fun reachNeverSnapsBetweenConsecutiveFramesAcrossTheWholeLoop() {
        val samples = 3_600
        val maximumFrameDelta = 0.01f
        var previousReach = evaluatePracticeStretchReach(0f)
        for (sampleIndex in 1..samples) {
            val phase = PRACTICE_STRETCH_FULL_CYCLE_RADIANS * sampleIndex / samples
            val reach = evaluatePracticeStretchReach(phase)
            val delta = abs(reach - previousReach)
            assertTrue(
                delta < maximumFrameDelta,
                "Reach jumped by $delta at sample $sampleIndex (peak-stretch snap regression)",
            )
            previousReach = reach
        }
    }

    @Test
    fun reachTouchesBothFullSidesAndStaysWithinUnitRange() {
        val reaches = (0 until 1_000).map { sampleIndex ->
            evaluatePracticeStretchReach(PRACTICE_STRETCH_FULL_CYCLE_RADIANS * sampleIndex / 1_000)
        }
        assertTrue(reaches.all { it in -1f..1f })
        assertEquals(-1f, reaches.min(), absoluteTolerance = 0.001f)
        assertEquals(1f, reaches.max(), absoluteTolerance = 0.001f)
    }

    @Test
    fun loopStartsAndEndsCenteredSoRepeatsAreSeamless() {
        assertEquals(0f, evaluatePracticeStretchReach(0f), absoluteTolerance = 0.0001f)
        assertEquals(
            evaluatePracticeStretchReach(0f),
            evaluatePracticeStretchReach(PRACTICE_STRETCH_FULL_CYCLE_RADIANS),
            absoluteTolerance = 0.0001f,
        )
    }
}
