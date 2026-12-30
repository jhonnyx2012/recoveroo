package com.jhonnyb.recoveroo.ui.animation

import kotlin.math.PI
import kotlin.math.cos

internal const val PRACTICE_STRETCH_FULL_CYCLE_RADIANS = (PI * 2.0).toFloat()

private const val HAPPY_REACH_THRESHOLD = 0.62f
private const val CENTER_BLINK_START = 0.468f
private const val CENTER_BLINK_END = 0.490f
private const val LEFT_REACH_END = 0.15f
private const val LEFT_HOLD_END = 0.31f
private const val HOLD_SPAN = 0.16f
private const val REACH_SPAN = 0.15f
private const val LEFT_RETURN_END = 0.45f
private const val RETURN_SPAN = 0.14f
private const val CENTER_PAUSE_END = 0.50f
private const val RIGHT_REACH_END = 0.65f
private const val RIGHT_HOLD_END = 0.81f
private const val RIGHT_RETURN_END = 0.95f
private const val HOLD_BREATH_DEPTH = 0.04f
private const val HALF = 0.5f
private const val SMOOTH_STEP_CUBIC_BASE = 3f

/** Normalizes any phase (radians) into the `[0, 1)` loop fraction of the practice-stretch cycle. */
internal fun practiceStretchCycleFraction(phaseRadians: Float): Float =
    (((phaseRadians % PRACTICE_STRETCH_FULL_CYCLE_RADIANS) + PRACTICE_STRETCH_FULL_CYCLE_RADIANS) %
        PRACTICE_STRETCH_FULL_CYCLE_RADIANS) / PRACTICE_STRETCH_FULL_CYCLE_RADIANS

/**
 * Signed lateral reach in `[-1, 1]` (negative = left side, positive = right side).
 *
 * Every segment boundary (reach → hold → return → center pause) meets at the same value with zero
 * velocity, so the stretch never snaps at its peak or when it settles back to center.
 */
internal fun evaluatePracticeStretchReach(phaseRadians: Float): Float {
    val cycle = practiceStretchCycleFraction(phaseRadians)
    return when {
        cycle < LEFT_REACH_END -> -smoothStretchStep(cycle / REACH_SPAN)
        cycle < LEFT_HOLD_END -> -evaluateHoldBreath((cycle - LEFT_REACH_END) / HOLD_SPAN)
        cycle < LEFT_RETURN_END -> -(1f - smoothStretchStep((cycle - LEFT_HOLD_END) / RETURN_SPAN))
        cycle < CENTER_PAUSE_END -> 0f
        cycle < RIGHT_REACH_END -> smoothStretchStep((cycle - CENTER_PAUSE_END) / REACH_SPAN)
        cycle < RIGHT_HOLD_END -> evaluateHoldBreath((cycle - RIGHT_REACH_END) / HOLD_SPAN)
        cycle < RIGHT_RETURN_END -> 1f - smoothStretchStep((cycle - RIGHT_HOLD_END) / RETURN_SPAN)
        else -> 0f
    }
}

internal fun isPracticeStretchHappyEyes(
    phaseRadians: Float,
    absReach: Float,
): Boolean {
    val cycle = practiceStretchCycleFraction(phaseRadians)
    val isCenterBlink = cycle > CENTER_BLINK_START && cycle < CENTER_BLINK_END
    return absReach > HAPPY_REACH_THRESHOLD || isCenterBlink
}

/** In-hold breathing pulse that starts and ends exactly at full reach (`1f`) with zero velocity. */
private fun evaluateHoldBreath(fraction: Float): Float {
    val clamped = fraction.coerceIn(0f, 1f)
    val easedDip = (1f - cos(clamped * PRACTICE_STRETCH_FULL_CYCLE_RADIANS)) * HALF
    return 1f - HOLD_BREATH_DEPTH * easedDip
}

private fun smoothStretchStep(fraction: Float): Float {
    val clamped = fraction.coerceIn(0f, 1f)
    return clamped * clamped * (SMOOTH_STEP_CUBIC_BASE - 2f * clamped)
}
