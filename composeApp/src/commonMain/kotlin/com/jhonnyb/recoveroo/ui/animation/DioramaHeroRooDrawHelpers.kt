package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import kotlin.math.sin

internal const val DIORAMA_ROO_VIEWPORT_WIDTH = 156f
internal const val DIORAMA_ROO_VIEWPORT_HEIGHT = 91f

private const val DIORAMA_CENTER_X = 78f
private const val DIORAMA_TOP_CROP_Y = 8f
private const val DIORAMA_BOTTOM_Y = 99f

private val DioramaCollarStroke = Stroke(width = 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val DioramaArmStroke = Stroke(width = 9.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)

internal fun evaluateDioramaHeroArms(phaseRadians: Float): ArmOffsets {
    val waveLift = when {
        phaseRadians < 2.1f -> 1f
        phaseRadians < 2.9f -> 1f - smoothStep((phaseRadians - 2.1f) / 0.8f)
        phaseRadians < 4.7f -> 0f
        phaseRadians < 5.5f -> smoothStep((phaseRadians - 4.7f) / 0.8f)
        else -> 1f
    }
    val sway = sin(phaseRadians * 4f) * 4.2f * waveLift
    return ArmOffsets(
        leftShoulder = Offset(58.5f, 77f),
        leftElbow = Offset(49.5f, 87f),
        leftHand = Offset(58.5f, 94.7f),
        rightShoulder = Offset(97.5f, 77f - waveLift * 2f),
        rightElbow = Offset(lerpFloat(106.5f, 114f, waveLift), lerpFloat(87f, 70f, waveLift)),
        rightHand = Offset(
            lerpFloat(97.5f, 116f, waveLift) + sway,
            lerpFloat(94.7f, 47f, waveLift) - sway * 0.35f,
        ),
    )
}

internal fun DrawScope.drawDioramaHeroRoo(
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    translate(top = -DIORAMA_TOP_CROP_Y) {
        paths.leftArm.reset()
        paths.leftArm.moveTo(frame.leftShoulder.x, frame.leftShoulder.y)
        paths.leftArm.quadraticTo(frame.leftElbow.x, frame.leftElbow.y, frame.leftHand.x, frame.leftHand.y)
        drawPath(path = paths.leftArm, color = colors.furFill, style = DioramaArmStroke)

        paths.rightArm.reset()
        paths.rightArm.moveTo(frame.rightShoulder.x, frame.rightShoulder.y)
        paths.rightArm.quadraticTo(frame.rightElbow.x, frame.rightElbow.y, frame.rightHand.x, frame.rightHand.y)
        drawPath(path = paths.rightArm, color = colors.furFill, style = DioramaArmStroke)

        paths.torso.reset()
        paths.torso.moveTo(58.5f, DIORAMA_BOTTOM_Y)
        paths.torso.cubicTo(54.5f, 76f, 63f, 63f, DIORAMA_CENTER_X, 63f)
        paths.torso.cubicTo(93f, 63f, 101.5f, 76f, 97.5f, DIORAMA_BOTTOM_Y)
        paths.torso.close()
        drawPath(path = paths.torso, color = colors.furFill, style = Fill)

        paths.chest.reset()
        paths.chest.moveTo(63.5f, DIORAMA_BOTTOM_Y)
        paths.chest.lineTo(63.5f, 90.5f)
        paths.chest.cubicTo(63.5f, 76.5f, 92.5f, 76.5f, 92.5f, 90.5f)
        paths.chest.lineTo(92.5f, DIORAMA_BOTTOM_Y)
        paths.chest.close()
        drawPath(path = paths.chest, color = colors.creamFill, style = Fill)

        paths.collar.reset()
        paths.collar.moveTo(65f, 68.5f)
        paths.collar.quadraticTo(DIORAMA_CENTER_X, 75.5f, 91f, 68.5f)
        drawPath(path = paths.collar, color = colors.collarAccent, style = DioramaCollarStroke)

        val neckPivot = Offset(DIORAMA_CENTER_X, 63f)
        rotate(degrees = frame.headTiltDegrees, pivot = neckPivot) {
            translate(left = DIORAMA_CENTER_X, top = 49f) {
                scale(scaleX = 1.16f, scaleY = 1.16f, pivot = Offset.Zero) {
                    drawHeadGeometry(pose = CompanionPose.DioramaHero, frame = frame, paths = paths, colors = colors)
                }
            }
        }
    }
}

private fun smoothStep(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

private fun lerpFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction
