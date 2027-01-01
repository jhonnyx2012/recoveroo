package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.jhonnyb.recoveroo.ui.components.CompanionPose
import kotlin.math.sin

internal const val PROGRESS_FLEX_ROO_VIEWPORT_WIDTH = 160f
internal const val PROGRESS_FLEX_ROO_VIEWPORT_HEIGHT = 96f

private const val ROO_CENTER_X = 80f
private const val HEAD_CENTER_Y = 43f
private const val HEAD_SCALE = 1.15f
private const val SHADOW_ALPHA = 0.12f
private const val MIN_VISIBLE_BICEP = 0.02f
private const val MIN_VISIBLE_SPARKLE = 0.02f

private val ProgressFlexArmStroke = Stroke(width = 9.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val ProgressFlexCollarStroke = Stroke(width = 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)

@Suppress("MagicNumber")
internal fun DrawScope.drawProgressFlexRoo(
    frame: CompanionFrame,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val flex = evaluateProgressFlexAmount(frame.phaseRadians)
    val bicepPop = evaluateProgressBicepPop(flex)
    val sparkleAlpha = evaluateProgressSparkleAlpha(flex)
    val breath = sin(frame.phaseRadians)
    val bodyLiftY = -flex * 1.6f - breath * 0.6f

    drawOval(
        color = Color(0xFF141E1A).copy(alpha = SHADOW_ALPHA),
        topLeft = Offset(ROO_CENTER_X - 30f, 86.5f),
        size = Size(60f, 9f),
    )

    translate(top = bodyLiftY) {
        drawFlexArmsAndSubtleBiceps(
            flex = flex,
            bicepPop = bicepPop,
            paths = paths,
            colors = colors,
        )
        drawFlexTorsoAndCollar(paths = paths, colors = colors)

        val neckPivot = Offset(ROO_CENTER_X, 57f)
        rotate(degrees = frame.headTiltDegrees, pivot = neckPivot) {
            translate(left = ROO_CENTER_X, top = HEAD_CENTER_Y) {
                scale(scaleX = HEAD_SCALE, scaleY = HEAD_SCALE, pivot = Offset.Zero) {
                    drawHeadGeometry(
                        pose = CompanionPose.ProgressFlex,
                        frame = frame,
                        paths = paths,
                        colors = colors,
                    )
                }
            }
        }

        if (sparkleAlpha > MIN_VISIBLE_SPARKLE) {
            val sparkleColor = colors.goldAccent.copy(alpha = sparkleAlpha)
            drawProgressSparkle(paths.star, Offset(31f, 43f), radius = 5f, color = sparkleColor)
            drawProgressSparkle(paths.star, Offset(129f, 42f), radius = 5f, color = sparkleColor)
        }
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawFlexArmsAndSubtleBiceps(
    flex: Float,
    bicepPop: Float,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val lCtrl1X = lerpFlex(56.0f, 44.0f, flex)
    val lCtrl1Y = lerpFlex(79.5f, 74.5f, flex)
    val lCtrl2X = lerpFlex(56.0f, 39.0f, flex)
    val lCtrl2Y = lerpFlex(84.5f, 70.0f, flex)
    val lHandX = lerpFlex(61.5f, 45.5f, flex)
    val lHandY = lerpFlex(88.5f, 55.5f, flex)

    paths.leftArm.reset()
    paths.leftArm.moveTo(62.5f, 73.5f)
    paths.leftArm.cubicTo(lCtrl1X, lCtrl1Y, lCtrl2X, lCtrl2Y, lHandX, lHandY)
    drawPath(path = paths.leftArm, color = colors.furFill, style = ProgressFlexArmStroke)

    val rCtrl1X = lerpFlex(104.0f, 116.0f, flex)
    val rCtrl1Y = lerpFlex(79.5f, 74.5f, flex)
    val rCtrl2X = lerpFlex(104.0f, 121.0f, flex)
    val rCtrl2Y = lerpFlex(84.5f, 70.0f, flex)
    val rHandX = lerpFlex(98.5f, 114.5f, flex)
    val rHandY = lerpFlex(88.5f, 55.5f, flex)

    paths.rightArm.reset()
    paths.rightArm.moveTo(97.5f, 73.5f)
    paths.rightArm.cubicTo(rCtrl1X, rCtrl1Y, rCtrl2X, rCtrl2Y, rHandX, rHandY)
    drawPath(path = paths.rightArm, color = colors.furFill, style = ProgressFlexArmStroke)

    if (bicepPop > MIN_VISIBLE_BICEP) {
        val peakY = 68.6f - 5.2f * bicepPop
        paths.leftLeg.reset()
        paths.leftLeg.moveTo(59.5f, 69.4f)
        paths.leftLeg.quadraticTo(52.0f, peakY, 45.5f, 69.4f)
        paths.leftLeg.lineTo(52.0f, 73.2f)
        paths.leftLeg.close()
        drawPath(path = paths.leftLeg, color = colors.furFill, style = Fill)

        paths.rightLeg.reset()
        paths.rightLeg.moveTo(100.5f, 69.4f)
        paths.rightLeg.quadraticTo(108.0f, peakY, 114.5f, 69.4f)
        paths.rightLeg.lineTo(108.0f, 73.2f)
        paths.rightLeg.close()
        drawPath(path = paths.rightLeg, color = colors.furFill, style = Fill)
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawFlexTorsoAndCollar(
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    paths.torso.reset()
    paths.torso.moveTo(60.5f, 91f)
    paths.torso.cubicTo(56.5f, 70f, 65f, 57f, ROO_CENTER_X, 57f)
    paths.torso.cubicTo(95f, 57f, 103.5f, 70f, 99.5f, 91f)
    paths.torso.close()
    drawPath(path = paths.torso, color = colors.furFill, style = Fill)

    paths.chest.reset()
    paths.chest.moveTo(65.5f, 91f)
    paths.chest.lineTo(65.5f, 82.5f)
    paths.chest.cubicTo(65.5f, 69.5f, 94.5f, 69.5f, 94.5f, 82.5f)
    paths.chest.lineTo(94.5f, 91f)
    paths.chest.close()
    drawPath(path = paths.chest, color = colors.creamFill, style = Fill)

    paths.collar.reset()
    paths.collar.moveTo(67f, 62.5f)
    paths.collar.quadraticTo(ROO_CENTER_X, 69.5f, 93f, 62.5f)
    clipPath(path = paths.torso) {
        drawPath(path = paths.collar, color = colors.collarAccent, style = ProgressFlexCollarStroke)
    }
}

private fun DrawScope.drawProgressSparkle(
    path: androidx.compose.ui.graphics.Path,
    center: Offset,
    radius: Float,
    color: Color,
) {
    path.reset()
    path.moveTo(center.x, center.y - radius)
    path.quadraticTo(center.x, center.y, center.x + radius, center.y)
    path.quadraticTo(center.x, center.y, center.x, center.y + radius)
    path.quadraticTo(center.x, center.y, center.x - radius, center.y)
    path.quadraticTo(center.x, center.y, center.x, center.y - radius)
    path.close()
    drawPath(path = path, color = color, style = Fill)
}

private fun lerpFlex(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction
