package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.ui.theme.PracticeStudioPalette
import com.jhonnyb.recoveroo.ui.theme.SkyTimeOfDay

private const val HALF_FACTOR = 0.5f
private const val MIN_VISIBLE_ALPHA = 0.01f
private const val ROOM_FADE_SPEED = 1.85f
private const val SUNBEAM_SLOPE_X = -0.58f
private const val ARCH_TANGENT_NORMAL_X = 0.865f
private const val ARCH_TANGENT_NORMAL_Y = 0.502f
private const val BEAM_MID_STOP = 0.62f
private const val WINDOW_ARCH_START_DEGREES = 180f
private const val WINDOW_ARCH_SWEEP_DEGREES = 180f
private const val WINDOW_CROSSBAR_HEIGHT_RATIO = 0.56f
private const val WINDOW_CELESTIAL_GLOW_FACTOR = 1.85f
private const val MORNING_SUN_X_RATIO = 0.34f
private const val MORNING_SUN_Y_RATIO = 0.42f
private const val MORNING_SUN_RADIUS_RATIO = 0.20f
private const val AFTERNOON_SUN_X_RATIO = 0.68f
private const val AFTERNOON_SUN_Y_RATIO = 0.24f
private const val AFTERNOON_SUN_RADIUS_RATIO = 0.17f
private const val EVENING_MOON_X_RATIO = 0.66f
private const val EVENING_MOON_Y_RATIO = 0.25f
private const val EVENING_MOON_RADIUS_RATIO = 0.16f

private val WindowStarPositions = listOf(
    Offset(0.26f, 0.24f),
    Offset(0.40f, 0.38f),
    Offset(0.24f, 0.46f),
)

internal class PracticeStudioScratchPaths {
    val archClip = Path()
    val archSeam = Path()
    val floorFill = Path()
    val floorLine = Path()
    val sunbeam = Path()
    val windowShape = Path()
    val windowMoon = Path()
}

@Immutable
internal data class PracticeWindowGeometry(
    val leftPx: Float,
    val topPx: Float,
    val widthPx: Float,
    val heightPx: Float,
    val floorTopYPx: Float,
    val floorBowPx: Float,
)

@Immutable
internal data class PracticeStudioBackdropSpec(
    val borderColor: Color,
    val timeOfDay: SkyTimeOfDay,
    val skyBottomY: Float,
    val expandedSkyPx: Float,
    val archDepthPx: Float,
    val collapse: Float,
    val windowGeometry: PracticeWindowGeometry,
)

internal fun DrawScope.drawPracticeStudioBackdrop(
    studio: PracticeStudioPalette,
    spec: PracticeStudioBackdropSpec,
    paths: PracticeStudioScratchPaths,
) {
    if (size.width <= 0f || spec.skyBottomY <= 0f) return

    val width = size.width
    val edgeY = (spec.skyBottomY - spec.archDepthPx).coerceAtLeast(0f)
    val controlY = spec.skyBottomY + spec.archDepthPx

    paths.archClip.reset()
    paths.archClip.moveTo(0f, 0f)
    paths.archClip.lineTo(width, 0f)
    paths.archClip.lineTo(width, edgeY)
    paths.archClip.quadraticTo(width * HALF_FACTOR, controlY, 0f, edgeY)
    paths.archClip.close()

    clipPath(path = paths.archClip) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(studio.wallTop, studio.wallBottom),
                startY = 0f,
                endY = spec.expandedSkyPx.coerceAtLeast(spec.skyBottomY),
            ),
            size = Size(width, spec.skyBottomY),
        )

        val roomAlpha = (1f - spec.collapse * ROOM_FADE_SPEED).coerceIn(0f, 1f)
        if (roomAlpha > MIN_VISIBLE_ALPHA) {
            drawStudioFloor(
                studio = studio,
                spec = spec,
                alpha = roomAlpha,
                paths = paths,
            )
            drawStudioSunbeam(
                studio = studio,
                windowGeometry = spec.windowGeometry,
                alpha = roomAlpha,
                paths = paths,
            )
            drawStudioArchedWindow(
                studio = studio,
                timeOfDay = spec.timeOfDay,
                windowGeometry = spec.windowGeometry,
                alpha = roomAlpha,
                paths = paths,
            )
        }
    }

    paths.archSeam.reset()
    paths.archSeam.moveTo(width, edgeY)
    paths.archSeam.quadraticTo(width * HALF_FACTOR, controlY, 0f, edgeY)
    drawPath(
        path = paths.archSeam,
        color = spec.borderColor,
        style = Stroke(width = 1.5.dp.toPx()),
    )
}

private fun DrawScope.drawStudioFloor(
    studio: PracticeStudioPalette,
    spec: PracticeStudioBackdropSpec,
    alpha: Float,
    paths: PracticeStudioScratchPaths,
) {
    val width = size.width
    val floorTopY = spec.windowGeometry.floorTopYPx
    val floorControlY = floorTopY + spec.windowGeometry.floorBowPx
    val bottomY = spec.skyBottomY + spec.archDepthPx

    paths.floorFill.reset()
    paths.floorFill.moveTo(0f, floorTopY)
    paths.floorFill.quadraticTo(width * HALF_FACTOR, floorControlY, width, floorTopY)
    paths.floorFill.lineTo(width, bottomY)
    paths.floorFill.lineTo(0f, bottomY)
    paths.floorFill.close()
    drawPath(path = paths.floorFill, color = studio.floorFill.copy(alpha = alpha), style = Fill)

    paths.floorLine.reset()
    paths.floorLine.moveTo(0f, floorTopY)
    paths.floorLine.quadraticTo(width * HALF_FACTOR, floorControlY, width, floorTopY)
    drawPath(
        path = paths.floorLine,
        color = studio.baseboardStroke.copy(alpha = alpha),
        style = Stroke(width = 1.8.dp.toPx()),
    )
}

private fun DrawScope.drawStudioSunbeam(
    studio: PracticeStudioPalette,
    windowGeometry: PracticeWindowGeometry,
    alpha: Float,
    paths: PracticeStudioScratchPaths,
) {
    val winLeft = windowGeometry.leftPx
    val winTop = windowGeometry.topPx
    val winWidth = windowGeometry.widthPx
    val radius = winWidth * HALF_FACTOR
    val centerX = winLeft + radius
    val archCenterY = winTop + radius
    val sillY = winTop + windowGeometry.heightPx

    val tangentLeftX = centerX - ARCH_TANGENT_NORMAL_X * radius
    val tangentLeftY = archCenterY - ARCH_TANGENT_NORMAL_Y * radius
    val bottomRightX = winLeft + winWidth
    val beamEndY = windowGeometry.floorTopYPx + 22.dp.toPx()
    val floorLeftX = tangentLeftX + SUNBEAM_SLOPE_X * (beamEndY - tangentLeftY)
    val floorRightX = bottomRightX + SUNBEAM_SLOPE_X * (beamEndY - sillY)
    val floorMidX = (floorLeftX + floorRightX) * HALF_FACTOR
    val beamApexY = beamEndY + 7.dp.toPx()

    paths.sunbeam.reset()
    paths.sunbeam.moveTo(tangentLeftX, tangentLeftY)
    paths.sunbeam.lineTo(floorLeftX, beamEndY)
    paths.sunbeam.quadraticTo(floorMidX, beamApexY, floorRightX, beamEndY)
    paths.sunbeam.lineTo(bottomRightX, sillY)
    paths.sunbeam.lineTo(bottomRightX - 2.dp.toPx(), archCenterY)
    paths.sunbeam.lineTo(centerX, winTop + 3.dp.toPx())
    paths.sunbeam.close()

    drawPath(
        path = paths.sunbeam,
        brush = Brush.linearGradient(
            0.0f to studio.beamStart.copy(alpha = studio.beamStart.alpha * alpha),
            BEAM_MID_STOP to studio.beamMid.copy(alpha = studio.beamMid.alpha * alpha),
            1.0f to studio.beamEnd,
            start = Offset(centerX, archCenterY),
            end = Offset(floorMidX, beamApexY),
        ),
    )
}

private fun DrawScope.drawStudioArchedWindow(
    studio: PracticeStudioPalette,
    timeOfDay: SkyTimeOfDay,
    windowGeometry: PracticeWindowGeometry,
    alpha: Float,
    paths: PracticeStudioScratchPaths,
) {
    val winLeft = windowGeometry.leftPx
    val winTop = windowGeometry.topPx
    val winWidth = windowGeometry.widthPx
    val winHeight = windowGeometry.heightPx
    val radius = winWidth * HALF_FACTOR
    val centerX = winLeft + radius
    val archCenterY = winTop + radius
    val sillY = winTop + winHeight

    paths.windowShape.reset()
    paths.windowShape.moveTo(winLeft, sillY)
    paths.windowShape.lineTo(winLeft, archCenterY)
    paths.windowShape.arcTo(
        rect = Rect(left = winLeft, top = winTop, right = winLeft + winWidth, bottom = winTop + winWidth),
        startAngleDegrees = WINDOW_ARCH_START_DEGREES,
        sweepAngleDegrees = WINDOW_ARCH_SWEEP_DEGREES,
        forceMoveTo = false,
    )
    paths.windowShape.lineTo(winLeft + winWidth, sillY)
    paths.windowShape.close()

    clipPath(path = paths.windowShape) {
        drawPath(
            path = paths.windowShape,
            brush = Brush.verticalGradient(
                colors = listOf(
                    studio.windowSkyTop.copy(alpha = alpha),
                    studio.windowSkyBottom.copy(alpha = alpha),
                ),
                startY = winTop,
                endY = sillY,
            ),
        )
        drawWindowTimeOfDayCelestials(
            studio = studio,
            timeOfDay = timeOfDay,
            windowGeometry = windowGeometry,
            alpha = alpha,
            paths = paths,
        )
    }
    val frameColor = studio.windowFrame.copy(alpha = alpha)
    drawPath(
        path = paths.windowShape,
        color = frameColor,
        style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round),
    )

    val inset = 1.dp.toPx()
    val muntinStroke = 1.4.dp.toPx()
    val crossbarY = winTop + winHeight * WINDOW_CROSSBAR_HEIGHT_RATIO
    val overhang = 2.5.dp.toPx()
    drawLine(frameColor, Offset(centerX, winTop + inset), Offset(centerX, sillY - inset), muntinStroke)
    drawLine(
        color = frameColor,
        start = Offset(winLeft + inset, crossbarY),
        end = Offset(winLeft + winWidth - inset, crossbarY),
        strokeWidth = muntinStroke,
    )
    drawLine(
        color = frameColor,
        start = Offset(winLeft - overhang, sillY),
        end = Offset(winLeft + winWidth + overhang, sillY),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawWindowTimeOfDayCelestials(
    studio: PracticeStudioPalette,
    timeOfDay: SkyTimeOfDay,
    windowGeometry: PracticeWindowGeometry,
    alpha: Float,
    paths: PracticeStudioScratchPaths,
) {
    val winLeft = windowGeometry.leftPx
    val winTop = windowGeometry.topPx
    val winWidth = windowGeometry.widthPx
    val winHeight = windowGeometry.heightPx
    val glowColor = studio.windowCelestialGlow.copy(alpha = studio.windowCelestialGlow.alpha * alpha)
    val bodyColor = studio.windowCelestialFill.copy(alpha = studio.windowCelestialFill.alpha * alpha)

    when (timeOfDay) {
        SkyTimeOfDay.MORNING -> {
            val sunCenter = Offset(winLeft + winWidth * MORNING_SUN_X_RATIO, winTop + winHeight * MORNING_SUN_Y_RATIO)
            val sunRadius = winWidth * MORNING_SUN_RADIUS_RATIO
            drawCircle(color = glowColor, radius = sunRadius * WINDOW_CELESTIAL_GLOW_FACTOR, center = sunCenter)
            drawCircle(color = bodyColor, radius = sunRadius, center = sunCenter)
        }

        SkyTimeOfDay.AFTERNOON -> {
            val sunCenter = Offset(
                winLeft + winWidth * AFTERNOON_SUN_X_RATIO,
                winTop + winHeight * AFTERNOON_SUN_Y_RATIO,
            )
            val sunRadius = winWidth * AFTERNOON_SUN_RADIUS_RATIO
            drawCircle(color = glowColor, radius = sunRadius * WINDOW_CELESTIAL_GLOW_FACTOR, center = sunCenter)
            drawCircle(color = bodyColor, radius = sunRadius, center = sunCenter)
        }

        SkyTimeOfDay.EVENING -> {
            val starColor = studio.windowStarColor.copy(alpha = studio.windowStarColor.alpha * alpha)
            val starRadius = 1.15.dp.toPx()
            WindowStarPositions.forEach { star ->
                drawCircle(
                    color = starColor,
                    radius = starRadius,
                    center = Offset(winLeft + winWidth * star.x, winTop + winHeight * star.y),
                )
            }
            val moonCenter = Offset(
                winLeft + winWidth * EVENING_MOON_X_RATIO,
                winTop + winHeight * EVENING_MOON_Y_RATIO,
            )
            val r = winWidth * EVENING_MOON_RADIUS_RATIO
            drawCircle(color = glowColor, radius = r * WINDOW_CELESTIAL_GLOW_FACTOR, center = moonCenter)
            paths.windowMoon.reset()
            paths.windowMoon.moveTo(moonCenter.x + r * 0.25f, moonCenter.y - r * 0.92f)
            paths.windowMoon.cubicTo(
                moonCenter.x - r * 0.98f, moonCenter.y - r * 0.85f,
                moonCenter.x - r * 0.98f, moonCenter.y + r * 0.85f,
                moonCenter.x + r * 0.28f, moonCenter.y + r * 0.92f,
            )
            paths.windowMoon.cubicTo(
                moonCenter.x - r * 0.35f, moonCenter.y + r * 0.52f,
                moonCenter.x - r * 0.35f, moonCenter.y - r * 0.52f,
                moonCenter.x + r * 0.25f, moonCenter.y - r * 0.92f,
            )
            paths.windowMoon.close()
            drawPath(path = paths.windowMoon, color = bodyColor, style = Fill)
        }
    }
}
