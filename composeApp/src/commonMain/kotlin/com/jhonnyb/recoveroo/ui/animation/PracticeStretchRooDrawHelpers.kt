package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.CornerRadius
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

internal const val PRACTICE_STRETCH_ROO_VIEWPORT_WIDTH = 216f
internal const val PRACTICE_STRETCH_ROO_VIEWPORT_HEIGHT = 106f

private const val DEGREES_TO_RADIANS = (PI / 180.0).toFloat()
private const val MIN_VISIBLE_ALPHA = 0.01f
private const val ROO_CENTER_X = 96f
private const val BACK_DUMBBELL_SCALE_THRESHOLD = 0.95f
private const val BACK_DUMBBELL_BASE_ALPHA = 0.86f
private const val BACK_DUMBBELL_SHADOW_ALPHA = 0.09f
private const val FRONT_DUMBBELL_SHADOW_ALPHA = 0.12f
private const val INNER_PLATE_ALPHA_FACTOR = 0.90f
private const val BREATH_CYCLES_PER_LOOP = 4f
private const val BREATH_MAX_LIFT = 1.4f
private const val BREATH_REACH_DAMPING = 0.5f
private const val TORSO_MAX_TILT_DEGREES = 26.5f
private const val NECK_BASE_Y = 55.5f
private const val NECK_REACH_DROP_Y = 8.8f
private const val NECK_HEAD_LENGTH = 14.5f
private const val HEAD_SCALE = 1.16f

private val PracticeMatStroke = Stroke(width = 1f)
private val PracticeCollarStroke = Stroke(width = 3.6f, cap = StrokeCap.Butt, join = StrokeJoin.Round)
private val PracticeArmStroke = Stroke(width = 8.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)

internal fun DrawScope.drawPracticeStretchRoo(
    frame: CompanionFrame,
    floorPropsAlpha: Float,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val clampedPropsAlpha = floorPropsAlpha.coerceIn(0f, 1f)
    if (clampedPropsAlpha > MIN_VISIBLE_ALPHA) {
        drawPracticeFloorProps(alpha = clampedPropsAlpha, colors = colors)
    }
    drawWideStraddleLegsAndFeet(paths = paths, colors = colors)

    val cycle = practiceStretchCycleFraction(frame.phaseRadians)
    val reach = evaluatePracticeStretchReach(frame.phaseRadians)
    val absReach = abs(reach)
    val breath = (1f - cos(cycle * PI.toFloat() * BREATH_CYCLES_PER_LOOP)) * BREATH_REACH_DAMPING
    val breathLift = breath * BREATH_MAX_LIFT * (1f - absReach * BREATH_REACH_DAMPING)

    drawCurvingStretchTorsoAndCollar(
        reach = reach,
        breathLift = breathLift,
        paths = paths,
        colors = colors,
    )
    drawLateralStretchArms(
        reach = reach,
        breathLift = breathLift,
        paths = paths,
        colors = colors,
    )

    val neckX = ROO_CENTER_X + reach * TORSO_MAX_TILT_DEGREES
    val neckY = (NECK_BASE_Y - breathLift) + absReach * NECK_REACH_DROP_Y
    val headTiltRadians = frame.headTiltDegrees * DEGREES_TO_RADIANS
    val headX = neckX + sin(headTiltRadians) * NECK_HEAD_LENGTH
    val headY = neckY - cos(headTiltRadians) * NECK_HEAD_LENGTH

    translate(left = headX, top = headY) {
        rotate(degrees = frame.headTiltDegrees, pivot = Offset.Zero) {
            scale(scaleX = HEAD_SCALE, scaleY = HEAD_SCALE, pivot = Offset.Zero) {
                drawHeadGeometry(
                    pose = CompanionPose.PracticeStretch,
                    frame = frame,
                    paths = paths,
                    colors = colors,
                )
            }
        }
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawPracticeFloorProps(
    alpha: Float,
    colors: CompanionColorSet,
) {
    val matCorner = CornerRadius(4.6f, 4.6f)
    val matTopLeft = Offset(24f, 92f)
    val matSize = Size(144f, 9.2f)
    drawRoundRect(
        color = colors.matFill.copy(alpha = colors.matFill.alpha * alpha),
        topLeft = matTopLeft,
        size = matSize,
        cornerRadius = matCorner,
    )
    drawRoundRect(
        color = colors.matStroke.copy(alpha = colors.matStroke.alpha * alpha),
        topLeft = matTopLeft,
        size = matSize,
        cornerRadius = matCorner,
        style = PracticeMatStroke,
    )

    drawStudioDumbbell(
        center = Offset(185f, 89.5f),
        angleDegrees = -5f,
        scaleFactor = 0.90f,
        alpha = alpha * BACK_DUMBBELL_BASE_ALPHA,
        colors = colors,
    )
    drawStudioDumbbell(
        center = Offset(195.5f, 96.5f),
        angleDegrees = 3f,
        scaleFactor = 1.0f,
        alpha = alpha,
        colors = colors,
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawStudioDumbbell(
    center: Offset,
    angleDegrees: Float,
    scaleFactor: Float,
    alpha: Float,
    colors: CompanionColorSet,
) {
    val shadowAlpha = if (scaleFactor < BACK_DUMBBELL_SCALE_THRESHOLD) {
        BACK_DUMBBELL_SHADOW_ALPHA
    } else {
        FRONT_DUMBBELL_SHADOW_ALPHA
    }
    val barColor = colors.dumbbellBar.copy(alpha = alpha)
    val outerPlateColor = colors.dumbbellPlate.copy(alpha = alpha)
    val innerPlateColor = colors.dumbbellPlate.copy(alpha = alpha * INNER_PLATE_ALPHA_FACTOR)

    translate(left = center.x, top = center.y) {
        rotate(degrees = angleDegrees, pivot = Offset.Zero) {
            scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
                drawOval(
                    color = Color.Black.copy(alpha = shadowAlpha * alpha),
                    topLeft = Offset(-13.2f, 2.2f),
                    size = Size(26.4f, 4.0f),
                )
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(-8.0f, -1.7f),
                    size = Size(16.0f, 3.4f),
                    cornerRadius = CornerRadius(1.4f, 1.4f),
                )
                drawRoundRect(
                    color = outerPlateColor,
                    topLeft = Offset(-12.4f, -5.1f),
                    size = Size(4.8f, 10.2f),
                    cornerRadius = CornerRadius(2.2f, 2.2f),
                )
                drawRoundRect(
                    color = innerPlateColor,
                    topLeft = Offset(-8.2f, -3.9f),
                    size = Size(2.4f, 7.8f),
                    cornerRadius = CornerRadius(1.1f, 1.1f),
                )
                drawRoundRect(
                    color = outerPlateColor,
                    topLeft = Offset(7.6f, -5.1f),
                    size = Size(4.8f, 10.2f),
                    cornerRadius = CornerRadius(2.2f, 2.2f),
                )
                drawRoundRect(
                    color = innerPlateColor,
                    topLeft = Offset(5.8f, -3.9f),
                    size = Size(2.4f, 7.8f),
                    cornerRadius = CornerRadius(1.1f, 1.1f),
                )
            }
        }
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawWideStraddleLegsAndFeet(
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    paths.leftLeg.reset()
    paths.leftLeg.moveTo(87f, 82f)
    paths.leftLeg.cubicTo(72f, 82f, 57f, 84.3f, 43f, 87.2f)
    paths.leftLeg.lineTo(43f, 93.8f)
    paths.leftLeg.cubicTo(58f, 94.0f, 74f, 93.8f, 89f, 93.4f)
    paths.leftLeg.close()
    drawPath(path = paths.leftLeg, color = colors.furFill, style = Fill)

    paths.rightLeg.reset()
    paths.rightLeg.moveTo(105f, 82f)
    paths.rightLeg.cubicTo(120f, 82f, 135f, 84.3f, 149f, 87.2f)
    paths.rightLeg.lineTo(149f, 93.8f)
    paths.rightLeg.cubicTo(134f, 94.0f, 118f, 93.8f, 103f, 93.4f)
    paths.rightLeg.close()
    drawPath(path = paths.rightLeg, color = colors.furFill, style = Fill)

    drawUpturnedFoot(center = Offset(41.5f, 88.4f), angleDegrees = -24f, padShiftX = -1.1f, colors = colors)
    drawUpturnedFoot(center = Offset(150.5f, 88.4f), angleDegrees = 24f, padShiftX = 1.1f, colors = colors)
}

@Suppress("MagicNumber")
private fun DrawScope.drawUpturnedFoot(
    center: Offset,
    angleDegrees: Float,
    padShiftX: Float,
    colors: CompanionColorSet,
) {
    translate(left = center.x, top = center.y) {
        rotate(degrees = angleDegrees, pivot = Offset.Zero) {
            drawOval(
                color = colors.furFill,
                topLeft = Offset(-5.0f, -7.8f),
                size = Size(10.0f, 15.6f),
            )
            drawOval(
                color = colors.creamFill,
                topLeft = Offset(padShiftX - 2.7f, -5.4f),
                size = Size(5.4f, 9.6f),
            )
        }
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawCurvingStretchTorsoAndCollar(
    reach: Float,
    breathLift: Float,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val absReach = abs(reach)
    val leftWeight = max(0f, -reach)
    val rightWeight = max(0f, reach)
    val neckX = ROO_CENTER_X + reach * TORSO_MAX_TILT_DEGREES
    val neckY = (NECK_BASE_Y - breathLift) + absReach * NECK_REACH_DROP_Y
    val torsoAngleRadians = (reach * TORSO_MAX_TILT_DEGREES) * DEGREES_TO_RADIANS
    val cosTorso = cos(torsoAngleRadians)
    val sinTorso = sin(torsoAngleRadians)
    val shoulderSpan = 12.5f

    paths.torso.reset()
    paths.torso.moveTo(79.5f, 93.5f)
    paths.torso.cubicTo(
        77.5f + rightWeight * 4.0f - leftWeight * 2.0f, 73.5f - rightWeight * 2.0f + leftWeight * 8.0f,
        neckX - shoulderSpan * cosTorso, neckY - shoulderSpan * sinTorso,
        neckX, neckY,
    )
    paths.torso.cubicTo(
        neckX + shoulderSpan * cosTorso, neckY + shoulderSpan * sinTorso,
        114.5f + rightWeight * 8.0f - leftWeight * 4.0f, 73.5f + rightWeight * 8.0f - leftWeight * 2.0f,
        112.5f, 93.5f,
    )
    paths.torso.quadraticTo(ROO_CENTER_X, 94.8f, 79.5f, 93.5f)
    paths.torso.close()
    drawPath(path = paths.torso, color = colors.furFill, style = Fill)

    val bellyTopX = ROO_CENTER_X + reach * 19.5f
    val bellyTopY = (66.5f - breathLift * 0.6f) + absReach * 6.5f
    val bellyMidShift = reach * 9.8f * 0.55f
    paths.chest.reset()
    paths.chest.moveTo(85.6f, 93.5f)
    paths.chest.cubicTo(
        85.2f + bellyMidShift, 79.5f,
        bellyTopX - 7.8f * cosTorso, bellyTopY - 7.8f * sinTorso,
        bellyTopX, bellyTopY,
    )
    paths.chest.cubicTo(
        bellyTopX + 7.8f * cosTorso, bellyTopY + 7.8f * sinTorso,
        106.8f + bellyMidShift, 79.5f,
        106.4f, 93.5f,
    )
    paths.chest.quadraticTo(ROO_CENTER_X, 94.4f, 85.6f, 93.5f)
    paths.chest.close()
    drawPath(path = paths.chest, color = colors.creamFill, style = Fill)

    paths.collar.reset()
    paths.collar.moveTo(neckX - 13.5f * cosTorso - 5.4f * sinTorso, neckY - 13.5f * sinTorso + 5.4f * cosTorso)
    paths.collar.quadraticTo(
        neckX - 11.4f * sinTorso, neckY + 11.4f * cosTorso,
        neckX + 13.5f * cosTorso - 5.4f * sinTorso, neckY + 13.5f * sinTorso + 5.4f * cosTorso,
    )
    clipPath(path = paths.torso) {
        drawPath(path = paths.collar, color = colors.collarAccent, style = PracticeCollarStroke)
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawLateralStretchArms(
    reach: Float,
    breathLift: Float,
    paths: CompanionScratchPaths,
    colors: CompanionColorSet,
) {
    val neutralShoulderY = 65.0f - breathLift * 0.6f
    val leftWeight = max(0f, -reach)
    val rightWeight = max(0f, reach)

    paths.leftArm.reset()
    if (reach >= 0f) {
        paths.leftArm.moveTo(
            84.0f + (109.5f - 84.0f) * rightWeight,
            neutralShoulderY + (59.5f - neutralShoulderY) * rightWeight,
        )
        paths.leftArm.quadraticTo(
            72.5f + (99.5f - 72.5f) * rightWeight,
            76.5f + (33.5f - 76.5f) * rightWeight,
            66.5f + (118.0f - 66.5f) * rightWeight,
            85.5f + (14.5f - 85.5f) * rightWeight,
        )
    } else {
        paths.leftArm.moveTo(
            84.0f + (60.5f - 84.0f) * leftWeight,
            neutralShoulderY + (71.0f - neutralShoulderY) * leftWeight,
        )
        paths.leftArm.quadraticTo(
            72.5f + (52.5f - 72.5f) * leftWeight,
            76.5f + (80.0f - 76.5f) * leftWeight,
            66.5f + (44.5f - 66.5f) * leftWeight,
            85.5f + (86.0f - 85.5f) * leftWeight,
        )
    }
    drawPath(path = paths.leftArm, color = colors.furFill, style = PracticeArmStroke)

    paths.rightArm.reset()
    if (reach <= 0f) {
        paths.rightArm.moveTo(
            108.0f + (82.5f - 108.0f) * leftWeight,
            neutralShoulderY + (59.5f - neutralShoulderY) * leftWeight,
        )
        paths.rightArm.quadraticTo(
            119.5f + (92.5f - 119.5f) * leftWeight,
            76.5f + (33.5f - 76.5f) * leftWeight,
            125.5f + (74.0f - 125.5f) * leftWeight,
            85.5f + (14.5f - 85.5f) * leftWeight,
        )
    } else {
        paths.rightArm.moveTo(
            108.0f + (131.5f - 108.0f) * rightWeight,
            neutralShoulderY + (71.0f - neutralShoulderY) * rightWeight,
        )
        paths.rightArm.quadraticTo(
            119.5f + (139.5f - 119.5f) * rightWeight,
            76.5f + (80.0f - 76.5f) * rightWeight,
            125.5f + (147.5f - 125.5f) * rightWeight,
            85.5f + (86.0f - 85.5f) * rightWeight,
        )
    }
    drawPath(path = paths.rightArm, color = colors.furFill, style = PracticeArmStroke)
}
