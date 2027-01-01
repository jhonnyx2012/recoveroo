package com.jhonnyb.recoveroo.ui.animation

import kotlin.math.PI

internal const val PROGRESS_FLEX_FULL_CYCLE_RADIANS = (PI * 2.0).toFloat()

private const val REST_END = 0.24f
private const val RAISE_END = 0.44f
private const val RAISE_SPAN = 0.20f
private const val HOLD_END = 0.72f
private const val LOWER_END = 0.90f
private const val LOWER_SPAN = 0.18f
private const val BICEP_START = 0.50f
private const val BICEP_SPAN = 0.50f
private const val SPARKLE_START = 0.72f
private const val SPARKLE_SPAN = 0.28f
private const val HAPPY_EYES_THRESHOLD = 0.66f
private const val REST_BLINK_CENTER = 0.12f
private const val REST_BLINK_HALF_WINDOW = 0.025f
private const val SMOOTH_STEP_CUBIC_BASE = 3f

/** Normalizes any phase (radians) into the `[0, 1)` loop fraction of the progress-flex cycle. */
internal fun progressFlexCycleFraction(phaseRadians: Float): Float =
    (((phaseRadians % PROGRESS_FLEX_FULL_CYCLE_RADIANS) + PROGRESS_FLEX_FULL_CYCLE_RADIANS) %
        PROGRESS_FLEX_FULL_CYCLE_RADIANS) / PROGRESS_FLEX_FULL_CYCLE_RADIANS

/**
 * Arm flex progress in `[0, 1]` (`0f` = relaxed tucked arms at rest, `1f` = arms raised in flex).
 *
 * Every segment boundary (rest -> raise -> hold -> lower -> rest) meets at the same value with
 * zero velocity so the flex transitions smoothly without snapping.
 */
internal fun evaluateProgressFlexAmount(phaseRadians: Float): Float {
    val cycle = progressFlexCycleFraction(phaseRadians)
    return when {
        cycle < REST_END -> 0f
        cycle < RAISE_END -> smoothFlexStep((cycle - REST_END) / RAISE_SPAN)
        cycle < HOLD_END -> 1f
        cycle < LOWER_END -> 1f - smoothFlexStep((cycle - HOLD_END) / LOWER_SPAN)
        else -> 0f
    }
}

/** Subtle bicep contour growth in `[0, 1]`, appearing only in the top half of the curl. */
internal fun evaluateProgressBicepPop(flexAmount: Float): Float =
    smoothFlexStep((flexAmount - BICEP_START) / BICEP_SPAN)

/** Subtle sparkle alpha in `[0, 1]`, appearing only near peak flex. */
internal fun evaluateProgressSparkleAlpha(flexAmount: Float): Float =
    smoothFlexStep((flexAmount - SPARKLE_START) / SPARKLE_SPAN)

internal fun isProgressFlexHappyEyes(flexAmount: Float): Boolean =
    flexAmount > HAPPY_EYES_THRESHOLD

internal fun isProgressFlexRestBlink(phaseRadians: Float, flexAmount: Float): Boolean {
    if (isProgressFlexHappyEyes(flexAmount)) return false
    val cycle = progressFlexCycleFraction(phaseRadians)
    return kotlin.math.abs(cycle - REST_BLINK_CENTER) < REST_BLINK_HALF_WINDOW
}

private fun smoothFlexStep(fraction: Float): Float {
    val clamped = fraction.coerceIn(0f, 1f)
    return clamped * clamped * (SMOOTH_STEP_CUBIC_BASE - 2f * clamped)
}
