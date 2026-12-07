package com.jhonnyb.recoveroo.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.hypot
import kotlin.math.min

/**
 * Continuous adaptive sizing tokens for the Guided Session Player derived from the available
 * viewport dimensions. Scales smoothly from landscape phones (~402dp short side) to tablets and
 * iPads (~820dp+ short side) while keeping the exercise animation stage strictly clear of HUD text
 * and countdown timers on every viewport size.
 */
@Immutable
data class PlayerAdaptiveMetrics(
    val scaleFactor: Float,
    val tabletProgress: Float,
    val horizontalPadding: Dp,
    val progressTopPadding: Dp,
    val progressBarHeight: Dp,
    val headerTopPadding: Dp,
    val headerRowHeight: Dp,
    val titleShiftWhenOverlayOpen: Dp,
    val titleFontSize: TextUnit,
    val sessionRemainingFontSize: TextUnit,
    val countdownRingSize: Dp,
    val countdownRingRegularFontSize: TextUnit,
    val countdownRingFinalFontSize: TextUnit,
    val bottomHudPadding: Dp,
    val phaseIndicatorDotSize: Dp,
    val phaseHeadlineFontSize: TextUnit,
    val steadyFormCueFontSize: TextUnit,
    val steadyFormCueLineHeight: TextUnit,
    val pillFontSize: TextUnit,
    val repCounterFontSize: TextUnit,
    val repTargetFontSize: TextUnit,
    val activeStageTopPadding: Dp,
    val activeStageBottomPadding: Dp,
    val activeStageHorizontalPadding: Dp,
    val activeFigureScale: Float,
    // Up Next break panel
    val upNextRingSize: Dp,
    val upNextRingNumberFontSize: TextUnit,
    val upNextRingLabelFontSize: TextUnit,
    val upNextBadgeFontSize: TextUnit,
    val upNextTitleFontSize: TextUnit,
    val upNextMetaFontSize: TextUnit,
    val upNextSetupFontSize: TextUnit,
    val upNextSetupLineHeight: TextUnit,
    val upNextButtonHeight: Dp,
    val upNextButtonFontSize: TextUnit,
    // Bottom transition strips (Between Sets Rest & Switch Sides)
    val bottomStripRingSize: Dp,
    val bottomStripRingFontSize: TextUnit,
    val bottomStripTitleFontSize: TextUnit,
    val bottomStripSubtitleFontSize: TextUnit,
    val bottomStripButtonHeight: Dp,
    val bottomStripButtonFontSize: TextUnit,
    // Info sheet overlay
    val infoSheetMaxWidth: Dp,
    val infoPausedBadgeTopPadding: Dp,
    val infoPausedBadgeFontSize: TextUnit,
    val infoTitleFontSize: TextUnit,
    val infoMetaFontSize: TextUnit,
    val infoCardHeadingFontSize: TextUnit,
    val infoCardBodyFontSize: TextUnit,
    val infoCardBodyLineHeight: TextUnit,
    val infoCloseButtonSize: Dp,
    val infoResumeButtonHeight: Dp,
    val infoResumeButtonFontSize: TextUnit,
) {
    companion object {
        private const val PHONE_SHORT_SIDE_DP = 400f
        private const val TABLET_SHORT_SIDE_SPAN_DP = 420f
        private const val MAX_ADAPTIVE_SCALE_BOOST = 0.44f

        val CompactDefault: PlayerAdaptiveMetrics = compute(
            viewportWidth = 874.dp,
            viewportHeight = 402.dp,
        )

        fun compute(
            viewportWidth: Dp,
            viewportHeight: Dp,
        ): PlayerAdaptiveMetrics {
            val shortSideDp = min(viewportWidth.value, viewportHeight.value)
            val tabletProgress = ((shortSideDp - PHONE_SHORT_SIDE_DP) / TABLET_SHORT_SIDE_SPAN_DP)
                .coerceIn(0f, 1f)
            val scaleFactor = 1f + tabletProgress * MAX_ADAPTIVE_SCALE_BOOST

            val horizontalPadding = lerpDp(24.dp, 32.dp, tabletProgress)
            val progressTopPadding = lerpDp(14.dp, 18.dp, tabletProgress)
            val progressBarHeight = lerpDp(5.dp, 7.dp, tabletProgress)
            val headerTopPadding = lerpDp(26.dp, 36.dp, tabletProgress)
            val headerRowHeight = lerpDp(44.dp, 56.dp, tabletProgress)
            val titleShiftWhenOverlayOpen = headerRowHeight + 12.dp

            val countdownRingSize = lerpDp(60.dp, 88.dp, tabletProgress)
            val bottomHudPadding = lerpDp(20.dp, 32.dp, tabletProgress)

            // Reserve exact top, bottom, and horizontal clearances so the animated figure and mat
            // never overlap the header title, session remaining time, top-right countdown ring,
            // phase headline, 2-line steady form cue, side/set pills, or repetition counter on any
            // screen size.
            val topHeaderClearance = headerTopPadding + headerRowHeight + lerpDp(8.dp, 22.dp, tabletProgress)
            val reservedBottomHudHeight = bottomHudPadding + lerpDp(104.dp, 126.dp, tabletProgress)
            val desiredHorizontalClearance = horizontalPadding + countdownRingSize + lerpDp(8.dp, 12.dp, tabletProgress)
            val maxSafeHorizontalPadding = (viewportWidth * 0.16f).coerceAtLeast(16.dp)
            val stageHorizontalPadding = minOf(desiredHorizontalClearance, maxSafeHorizontalPadding)

            // Keep vertical stage height viable even on very short landscape viewports (< 360dp)
            val maxCombinedVerticalPadding = (viewportHeight * 0.52f).coerceAtLeast(120.dp)
            val combinedVerticalPadding = topHeaderClearance + reservedBottomHudHeight
            val verticalFitRatio = if (combinedVerticalPadding > maxCombinedVerticalPadding && combinedVerticalPadding.value > 0f) {
                maxCombinedVerticalPadding.value / combinedVerticalPadding.value
            } else {
                1f
            }
            val stageTopPadding = (topHeaderClearance.value * verticalFitRatio).dp
            val stageBottomPadding = (reservedBottomHudHeight.value * verticalFitRatio).dp

            return PlayerAdaptiveMetrics(
                scaleFactor = scaleFactor,
                tabletProgress = tabletProgress,
                horizontalPadding = horizontalPadding,
                progressTopPadding = progressTopPadding,
                progressBarHeight = progressBarHeight,
                headerTopPadding = headerTopPadding,
                headerRowHeight = headerRowHeight,
                titleShiftWhenOverlayOpen = titleShiftWhenOverlayOpen,
                titleFontSize = lerpSp(22f, 36f, tabletProgress),
                sessionRemainingFontSize = lerpSp(20f, 28f, tabletProgress),
                countdownRingSize = countdownRingSize,
                countdownRingRegularFontSize = lerpSp(16f, 24f, tabletProgress),
                countdownRingFinalFontSize = lerpSp(23f, 32f, tabletProgress),
                bottomHudPadding = bottomHudPadding,
                phaseIndicatorDotSize = lerpDp(10.dp, 15.dp, tabletProgress),
                phaseHeadlineFontSize = lerpSp(25f, 38f, tabletProgress),
                steadyFormCueFontSize = lerpSp(15.5f, 23f, tabletProgress),
                steadyFormCueLineHeight = lerpSp(20f, 30f, tabletProgress),
                pillFontSize = lerpSp(14f, 19f, tabletProgress),
                repCounterFontSize = lerpSp(52f, 74f, tabletProgress),
                repTargetFontSize = lerpSp(21f, 30f, tabletProgress),
                activeStageTopPadding = stageTopPadding,
                activeStageBottomPadding = stageBottomPadding,
                activeStageHorizontalPadding = stageHorizontalPadding,
                activeFigureScale = 1f - 0.08f * tabletProgress,
                upNextRingSize = lerpDp(86.dp, 124.dp, tabletProgress),
                upNextRingNumberFontSize = lerpSp(22f, 32f, tabletProgress),
                upNextRingLabelFontSize = lerpSp(11f, 15f, tabletProgress),
                upNextBadgeFontSize = lerpSp(14f, 19f, tabletProgress),
                upNextTitleFontSize = lerpSp(24f, 36f, tabletProgress),
                upNextMetaFontSize = lerpSp(15f, 22f, tabletProgress),
                upNextSetupFontSize = lerpSp(16f, 23f, tabletProgress),
                upNextSetupLineHeight = lerpSp(22f, 32f, tabletProgress),
                upNextButtonHeight = lerpDp(48.dp, 58.dp, tabletProgress),
                upNextButtonFontSize = lerpSp(16f, 19f, tabletProgress),
                bottomStripRingSize = lerpDp(60.dp, 84.dp, tabletProgress),
                bottomStripRingFontSize = lerpSp(16f, 22f, tabletProgress),
                bottomStripTitleFontSize = lerpSp(19f, 28f, tabletProgress),
                bottomStripSubtitleFontSize = lerpSp(14.5f, 20f, tabletProgress),
                bottomStripButtonHeight = lerpDp(48.dp, 58.dp, tabletProgress),
                bottomStripButtonFontSize = lerpSp(15f, 19f, tabletProgress),
                infoSheetMaxWidth = lerpDp(440.dp, 600.dp, tabletProgress),
                // Outer Info overlay already applies 14.dp vertical padding; add just enough top
                // padding so the badge clears the top progress segments bar cleanly.
                infoPausedBadgeTopPadding = (progressTopPadding + progressBarHeight + 8.dp - 14.dp)
                    .coerceAtLeast(8.dp),
                infoPausedBadgeFontSize = lerpSp(15f, 20f, tabletProgress),
                infoTitleFontSize = lerpSp(22f, 32f, tabletProgress),
                infoMetaFontSize = lerpSp(14f, 20f, tabletProgress),
                infoCardHeadingFontSize = lerpSp(13f, 17f, tabletProgress),
                infoCardBodyFontSize = lerpSp(15f, 21f, tabletProgress),
                infoCardBodyLineHeight = lerpSp(21f, 29f, tabletProgress),
                infoCloseButtonSize = lerpDp(38.dp, 46.dp, tabletProgress),
                infoResumeButtonHeight = lerpDp(48.dp, 58.dp, tabletProgress),
                infoResumeButtonFontSize = lerpSp(16f, 19f, tabletProgress),
            )
        }

        private fun lerpDp(start: Dp, stop: Dp, fraction: Float): Dp =
            (start.value + (stop.value - start.value) * fraction).dp

        private fun lerpSp(start: Float, stop: Float, fraction: Float): TextUnit =
            (start + (stop - start) * fraction).sp
    }
}

/**
 * Shared radial vignette backdrop used by both the transport controls overlay and the exercise
 * info sheet so transitions feel seamless and dark mode never gets a whiteish scrim.
 */
internal fun Modifier.playerOverlayVignette(palette: AppPalette): Modifier = drawWithCache {
    val vignetteCenterColor = if (palette.isDark) {
        palette.canvas.copy(alpha = 0.30f)
    } else {
        palette.textPrimary.copy(alpha = 0.08f)
    }
    val vignetteMidColor = if (palette.isDark) {
        palette.canvas.copy(alpha = 0.50f)
    } else {
        palette.textPrimary.copy(alpha = 0.18f)
    }
    val vignetteEdgeColor = if (palette.isDark) {
        palette.canvas.copy(alpha = 0.80f)
    } else {
        palette.textPrimary.copy(alpha = 0.34f)
    }
    val diagonalRadius = (hypot(size.width, size.height) * 0.60f).coerceAtLeast(1f)
    val vignetteBrush = Brush.radialGradient(
        0.0f to vignetteCenterColor,
        0.55f to vignetteMidColor,
        1.0f to vignetteEdgeColor,
        center = Offset(size.width / 2f, size.height / 2f),
        radius = diagonalRadius,
    )
    onDrawBehind {
        drawRect(brush = vignetteBrush)
    }
}
