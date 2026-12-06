package com.jhonnyb.recoveroo.ui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RecoverooModalBottomSheetDismissPolicyTest {

    @Test
    fun zeroOrNegativeDragNeverDismisses() {
        assertFalse(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 0f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = 2000f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
    }

    @Test
    fun shortDragWithLowVelocitySnapsBackInsteadOfDismissing() {
        assertFalse(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 90f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = 300f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
    }

    @Test
    fun tinyAccidentalFlingBelowMinimumFlingDistanceDoesNotDismiss() {
        assertFalse(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 20f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = 2500f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
    }

    @Test
    fun deliberateDragPastProportionalThresholdDismissesOnRelease() {
        // 28% of 600f = 168f (> minDismissDistancePx 120f)
        assertFalse(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 150f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = 0f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
        assertTrue(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 170f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = 0f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
    }

    @Test
    fun deliberateDownwardFlingPastMinFlingDistanceDismisses() {
        assertTrue(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 50f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = 1400f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
    }

    @Test
    fun upwardFlickCancelsDismissalEvenPastDistanceThreshold() {
        assertFalse(
            shouldDismissBottomSheetOnRelease(
                dragOffsetPx = 220f,
                sheetHeightPx = 600f,
                minDismissDistancePx = 120f,
                minFlingDistancePx = 40f,
                flingVelocityPxPerSec = -700f,
                dismissVelocityThresholdPxPerSec = 1200f,
                cancelUpwardVelocityThresholdPxPerSec = 600f,
            ),
        )
    }
}
