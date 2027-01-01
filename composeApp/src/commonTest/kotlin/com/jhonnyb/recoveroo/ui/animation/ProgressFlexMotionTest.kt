package com.jhonnyb.recoveroo.ui.animation

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProgressFlexMotionTest {

    @Test
    fun flexNeverSnapsBetweenConsecutiveFramesAcrossTheWholeLoop() {
        val samples = 3_600
        val maximumFrameDelta = 0.01f
        var previousFlex = evaluateProgressFlexAmount(0f)
        for (sampleIndex in 1..samples) {
            val phase = PROGRESS_FLEX_FULL_CYCLE_RADIANS * sampleIndex / samples
            val flex = evaluateProgressFlexAmount(phase)
            val delta = abs(flex - previousFlex)
            assertTrue(
                delta < maximumFrameDelta,
                "Flex jumped by $delta at sample $sampleIndex",
            )
            previousFlex = flex
        }
    }

    @Test
    fun flexRestsAtZeroPeaksAtOneAndReturnsSeamlessly() {
        assertEquals(0f, evaluateProgressFlexAmount(0f), absoluteTolerance = 0.0001f)
        assertEquals(0f, evaluateProgressBicepPop(0f), absoluteTolerance = 0.0001f)
        assertEquals(
            1f,
            evaluateProgressFlexAmount(PROGRESS_FLEX_FULL_CYCLE_RADIANS * 0.58f),
            absoluteTolerance = 0.0001f,
        )
        assertEquals(
            1f,
            evaluateProgressBicepPop(1f),
            absoluteTolerance = 0.0001f,
        )
        assertEquals(
            evaluateProgressFlexAmount(0f),
            evaluateProgressFlexAmount(PROGRESS_FLEX_FULL_CYCLE_RADIANS),
            absoluteTolerance = 0.0001f,
        )
    }

    @Test
    fun happyEyesOnlyActivateDuringFlexHoldAndNeverWhileResting() {
        assertFalse(isProgressFlexHappyEyes(0f))
        assertTrue(isProgressFlexHappyEyes(1f))
    }
}
