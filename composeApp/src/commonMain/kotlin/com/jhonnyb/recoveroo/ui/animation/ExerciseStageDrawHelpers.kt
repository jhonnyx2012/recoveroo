package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.jhonnyb.recoveroo.domain.model.BodyPose
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.ExerciseBodyPart
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageBoundingBox
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal const val STAGE_FLOOR_MAT_STROKE_WIDTH: Float = 5.5f
private const val STAGE_WALL_FACE_X: Float = 116.25f
private val PerspectiveMatStroke = Stroke(width = 1.4f)
private val BenchTopStroke = Stroke(width = 1.4f)
private val DumbbellOutlineStroke = Stroke(width = 1.0f)
private val BallOutlineStroke = Stroke(width = 1.1f)
private val TorsoJoinStroke = Stroke(width = 9.5f, join = StrokeJoin.Round, cap = StrokeCap.Round)
private val PullArrowStroke = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)

internal fun DrawScope.drawStageSurfaceBackground(
    spec: ExerciseAnimationSpec,
    bounds: StageBoundingBox,
    visibleLeft: Float,
    visibleRight: Float,
    visibleTop: Float,
    reusablePath: Path,
    palette: AppPalette,
) {
    val matBaselineY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    when (spec.stageSurface) {
        StageSurface.NONE -> Unit

        StageSurface.PERSPECTIVE_MAT -> {
            drawPerspectiveMat(bounds = bounds, reusablePath = reusablePath, palette = palette)
        }

        StageSurface.ISOMETRIC_CORNER_MAT -> {
            reusablePath.reset()
            reusablePath.moveTo(96f, 86f)
            reusablePath.lineTo(268f, 120f)
            reusablePath.lineTo(222f, 178f)
            reusablePath.lineTo(50f, 140f)
            reusablePath.close()
            drawPath(path = reusablePath, color = palette.matFill)
        }

        StageSurface.OVERHEAD_MAT -> {
            drawOverheadMat(palette = palette)
        }

        StageSurface.FLOOR_MAT -> {
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
        }

        StageSurface.WALL_LEFT -> {
            drawArchitecturalWall(
                visibleLeft = visibleLeft,
                visibleTop = visibleTop,
                matBaselineY = matBaselineY,
                palette = palette,
            )
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
        }

        StageSurface.WALL_BACK -> {
            drawBackArchitecturalWall(
                visibleLeft = visibleLeft,
                visibleRight = visibleRight,
                visibleTop = visibleTop,
                matBaselineY = matBaselineY,
                palette = palette,
            )
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
        }

        StageSurface.BENCH_SEATED -> {
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
            if (spec.isFrontalRig) {
                drawFrontalSeatedChair(matBaselineY = matBaselineY, palette = palette)
            } else {
                drawUnifiedBench(
                    leftX = 118f,
                    topY = 120f,
                    width = 40f,
                    matBaselineY = matBaselineY,
                    palette = palette,
                )
            }
        }

        StageSurface.BENCH_REAR -> {
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
            drawUnifiedBench(
                leftX = 74f,
                topY = 118f,
                width = 40f,
                matBaselineY = matBaselineY,
                palette = palette,
            )
        }

        StageSurface.BENCH_LONG -> {
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
            drawUnifiedBench(
                leftX = 46f,
                topY = 118f,
                width = 128f,
                matBaselineY = matBaselineY,
                palette = palette,
            )
        }

        StageSurface.STEP_LOW -> {
            drawFloorMatLine(visibleLeft, visibleRight, matBaselineY, palette)
            drawRehabStepPlatform(
                leftX = StageEquipmentProp.StepOrStairs.DEFAULT_STEP_LEFT_X,
                topY = StageEquipmentProp.StepOrStairs.DEFAULT_STEP_TOP_Y,
                width = StageEquipmentProp.StepOrStairs.DEFAULT_STEP_WIDTH,
                matBaselineY = matBaselineY,
                palette = palette,
            )
        }
    }
}

private fun DrawScope.drawPerspectiveMat(
    bounds: StageBoundingBox,
    reusablePath: Path,
    palette: AppPalette,
) {
    reusablePath.reset()
    reusablePath.moveTo(bounds.left + 22f, 98f)
    reusablePath.lineTo(bounds.left + bounds.width - 4f, 98f)
    reusablePath.lineTo(bounds.left + bounds.width, 166f)
    reusablePath.lineTo(bounds.left, 166f)
    reusablePath.close()
    drawPath(path = reusablePath, color = palette.matFill)
    drawPath(path = reusablePath, color = palette.matFill, style = PerspectiveMatStroke)
}

private fun DrawScope.drawArchitecturalWall(
    visibleLeft: Float,
    visibleTop: Float,
    matBaselineY: Float,
    palette: AppPalette,
) {
    val wallFill = if (palette.isDark) {
        palette.surface.copy(alpha = 0.78f)
    } else {
        palette.surface.copy(alpha = 0.92f)
    }
    val wallLeft = visibleLeft.coerceAtMost(STAGE_WALL_FACE_X - 42f)
    val wallWidth = (STAGE_WALL_FACE_X - wallLeft).coerceAtLeast(36f)
    val wallHeight = (matBaselineY - visibleTop).coerceAtLeast(40f)

    drawRect(
        color = wallFill,
        topLeft = Offset(wallLeft, visibleTop),
        size = Size(wallWidth, wallHeight),
    )
    drawRect(
        color = palette.matFill,
        topLeft = Offset(wallLeft, matBaselineY - 8f),
        size = Size(wallWidth, 8f),
    )
    drawLine(
        color = palette.matFill,
        start = Offset(STAGE_WALL_FACE_X, visibleTop),
        end = Offset(STAGE_WALL_FACE_X, matBaselineY),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawBackArchitecturalWall(
    visibleLeft: Float,
    visibleRight: Float,
    visibleTop: Float,
    matBaselineY: Float,
    palette: AppPalette,
) {
    // Full-width subtle architectural back wall with delicate panel seams and baseboard
    // (avoids the dark-box "hole in wall" look on Standing Wall Angels).
    val wallFill = if (palette.isDark) {
        Color(0x28FFFFFF)
    } else {
        palette.surface.copy(alpha = 0.90f)
    }
    val seamColor = if (palette.isDark) {
        Color(0x16FFFFFF)
    } else {
        palette.figureOutline.copy(alpha = 0.12f)
    }
    val wallLeft = visibleLeft - 16f
    val wallWidth = (visibleRight - visibleLeft + 32f).coerceAtLeast(180f)
    val wallHeight = (matBaselineY - visibleTop + 4f).coerceAtLeast(40f)
    drawRect(
        color = wallFill,
        topLeft = Offset(wallLeft, visibleTop - 4f),
        size = Size(wallWidth, wallHeight),
    )
    // Subtle vertical architectural wall seams
    val seamOffsets = floatArrayOf(84f, 160f, 236f)
    for (seamX in seamOffsets) {
        drawLine(
            color = seamColor,
            start = Offset(seamX, visibleTop - 4f),
            end = Offset(seamX, matBaselineY - 8f),
            strokeWidth = 1.0f,
        )
    }
    // Full-width architectural baseboard right above floor mat
    drawRect(
        color = palette.matFill.copy(alpha = 0.62f),
        topLeft = Offset(wallLeft, matBaselineY - 8f),
        size = Size(wallWidth, 8f),
    )
    drawLine(
        color = seamColor,
        start = Offset(wallLeft, matBaselineY - 8f),
        end = Offset(wallLeft + wallWidth, matBaselineY - 8f),
        strokeWidth = 1.1f,
    )
}

internal fun DrawScope.drawSageReleaseBall(
    center: JointPoint,
    radius: Float,
    palette: AppPalette,
    isRolling: Boolean = false,
) {
    val offset = Offset(center.x, center.y)
    drawCircle(color = palette.primary, radius = radius, center = offset)
    drawCircle(color = palette.figureOutline, radius = radius, center = offset, style = BallOutlineStroke)
    drawCircle(
        color = palette.canvas.copy(alpha = 0.42f),
        radius = (radius * 0.24f).coerceAtLeast(1.4f),
        center = Offset(offset.x - radius * 0.29f, offset.y - radius * 0.29f),
    )
    if (isRolling) {
        val theta = (center.x / radius.coerceAtLeast(1f)).toDouble()
        val markerOffset = Offset(
            x = offset.x + (cos(theta) * radius * 0.54).toFloat(),
            y = offset.y + (sin(theta) * radius * 0.54).toFloat(),
        )
        drawCircle(
            color = palette.figureOutline.copy(alpha = 0.88f),
            radius = (radius * 0.24f).coerceAtLeast(1.1f),
            center = markerOffset,
        )
    }
}

internal fun DrawScope.drawFloorMatLine(
    leftX: Float,
    rightX: Float,
    matBaselineY: Float,
    palette: AppPalette,
) {
    drawLine(
        color = palette.matFill,
        start = Offset(leftX, matBaselineY + 3f),
        end = Offset(rightX, matBaselineY + 3f),
        strokeWidth = STAGE_FLOOR_MAT_STROKE_WIDTH,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawOverheadMat(palette: AppPalette) {
    val matCorner = CornerRadius(8f, 8f)
    drawRoundRect(
        color = palette.matFill.copy(alpha = 0.56f),
        topLeft = Offset(119f, 14f),
        size = Size(82f, 170f),
        cornerRadius = matCorner,
    )
    drawRoundRect(
        color = palette.matFill,
        topLeft = Offset(119f, 14f),
        size = Size(82f, 170f),
        cornerRadius = matCorner,
        style = PerspectiveMatStroke,
    )
}

private fun DrawScope.drawFrontalSeatedChair(
    matBaselineY: Float,
    palette: AppPalette,
) {
    val chairStroke = Stroke(width = 1.1f)
    // Proportional backrest behind seated torso
    drawRoundRect(
        color = palette.matFill.copy(alpha = 0.38f),
        topLeft = Offset(142f, 93f),
        size = Size(36f, 30f),
        cornerRadius = CornerRadius(4.5f, 4.5f),
    )
    drawRoundRect(
        color = palette.matFill,
        topLeft = Offset(142f, 93f),
        size = Size(36f, 30f),
        cornerRadius = CornerRadius(4.5f, 4.5f),
        style = chairStroke,
    )
    // Proportional lower seat cushion (y = 123..129) so both soles sit flush on floor
    drawRoundRect(
        color = palette.matFill,
        topLeft = Offset(136f, 123f),
        size = Size(48f, 6.0f),
        cornerRadius = CornerRadius(3f, 3f),
    )
    drawRoundRect(
        color = palette.primary.copy(alpha = 0.38f),
        topLeft = Offset(136f, 123f),
        size = Size(48f, 6.0f),
        cornerRadius = CornerRadius(3f, 3f),
        style = chairStroke,
    )
    drawRoundRect(
        color = palette.figureShadow,
        topLeft = Offset(140f, 129f),
        size = Size(40f, 4.0f),
        cornerRadius = CornerRadius(2f, 2f),
    )
    // Chair legs cleanly outside shins down to floor mat
    drawLine(
        color = palette.matFill,
        start = Offset(141f, 129f),
        end = Offset(141f, matBaselineY),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.matFill,
        start = Offset(179f, 129f),
        end = Offset(179f, matBaselineY),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.matFill.copy(alpha = 0.52f),
        start = Offset(141f, 146f),
        end = Offset(179f, 146f),
        strokeWidth = 2.0f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawUnifiedBench(
    leftX: Float,
    topY: Float,
    width: Float,
    matBaselineY: Float,
    palette: AppPalette,
) {
    val seatHeight = 10f
    drawRoundRect(
        color = palette.matFill,
        topLeft = Offset(leftX, topY),
        size = Size(width, seatHeight),
        cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
        color = palette.matFill,
        topLeft = Offset(leftX, topY),
        size = Size(width, seatHeight),
        cornerRadius = CornerRadius(4f, 4f),
        style = BenchTopStroke,
    )
    val legTopY = topY + seatHeight
    drawLine(
        color = palette.matFill,
        start = Offset(leftX + 8f, legTopY),
        end = Offset(leftX + 8f, matBaselineY),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.matFill,
        start = Offset(leftX + width - 8f, legTopY),
        end = Offset(leftX + width - 8f, matBaselineY),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round,
    )
}

internal fun DrawScope.drawDumbbellAtWrist(
    wrist: JointPoint,
    isFar: Boolean,
    palette: AppPalette,
) {
    val centerY = wrist.y
    val plateWidth = if (isFar) 4.4f else 5.2f
    val plateHeight = if (isFar) 10.8f else 12.2f
    val barSpan = if (isFar) 7.0f else 8.0f
    val plateFill = if (palette.isDark) palette.canvas else palette.textPrimary.copy(alpha = 0.80f)
    val barFill = palette.figureOutline
    val plateBorder = if (palette.isDark) palette.figureBack else palette.textPrimary

    drawLine(
        color = barFill,
        start = Offset(wrist.x - barSpan, centerY),
        end = Offset(wrist.x + barSpan, centerY),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )
    val leftPlateX = wrist.x - barSpan - plateWidth * 0.5f
    val rightPlateX = wrist.x + barSpan - plateWidth * 0.5f
    val plateTop = centerY - plateHeight * 0.5f
    val plateSize = Size(plateWidth, plateHeight)
    val plateCorner = CornerRadius(2.2f, 2.2f)
    drawRoundRect(
        color = plateFill,
        topLeft = Offset(leftPlateX, plateTop),
        size = plateSize,
        cornerRadius = plateCorner,
    )
    drawRoundRect(
        color = plateBorder,
        topLeft = Offset(leftPlateX, plateTop),
        size = plateSize,
        cornerRadius = plateCorner,
        style = DumbbellOutlineStroke,
    )
    drawRoundRect(
        color = plateFill,
        topLeft = Offset(rightPlateX, plateTop),
        size = plateSize,
        cornerRadius = plateCorner,
    )
    drawRoundRect(
        color = plateBorder,
        topLeft = Offset(rightPlateX, plateTop),
        size = plateSize,
        cornerRadius = plateCorner,
        style = DumbbellOutlineStroke,
    )
}

internal fun DrawScope.drawBalancedAnatomicalFoot(
    ankle: JointPoint,
    rawFoot: JointPoint,
    heelRadius: Float,
    toeRadius: Float,
    color: Color,
    reusablePath: Path,
) {
    val rawDx = rawFoot.x - ankle.x
    val rawDy = rawFoot.y - ankle.y
    val rawDistance = hypot(rawDx, rawDy)
    if (rawDistance < 0.001f) {
        drawCircle(color = color, radius = heelRadius, center = Offset(ankle.x, ankle.y))
        return
    }
    val footLength = rawDistance.coerceAtMost(13.5f)
    val footX = ankle.x + (rawDx / rawDistance) * footLength
    val footY = ankle.y + (rawDy / rawDistance) * footLength

    val angle = atan2(rawDy.toDouble(), rawDx.toDouble())
    val cosAlpha = ((heelRadius - toeRadius) / footLength).coerceIn(-0.99f, 0.99f).toDouble()
    val alpha = acos(cosAlpha)

    val topAngle = angle + alpha
    val bottomAngle = angle - alpha

    val p1x = ankle.x + (cos(topAngle) * heelRadius).toFloat()
    val p1y = ankle.y + (sin(topAngle) * heelRadius).toFloat()
    val p2x = footX + (cos(topAngle) * toeRadius).toFloat()
    val p2y = footY + (sin(topAngle) * toeRadius).toFloat()
    val p3x = footX + (cos(bottomAngle) * toeRadius).toFloat()
    val p3y = footY + (sin(bottomAngle) * toeRadius).toFloat()
    val p4x = ankle.x + (cos(bottomAngle) * heelRadius).toFloat()
    val p4y = ankle.y + (sin(bottomAngle) * heelRadius).toFloat()

    reusablePath.reset()
    reusablePath.moveTo(p1x, p1y)
    reusablePath.lineTo(p2x, p2y)
    reusablePath.lineTo(p3x, p3y)
    reusablePath.lineTo(p4x, p4y)
    reusablePath.close()

    drawPath(path = reusablePath, color = color)
    drawCircle(color = color, radius = heelRadius, center = Offset(ankle.x, ankle.y))
    drawCircle(color = color, radius = toeRadius, center = Offset(footX, footY))
}

internal fun DrawScope.drawIsometricCornerFigure(
    pose: BodyPose,
    activeBodyParts: Set<ExerciseBodyPart>,
    isShadow: Boolean,
    outlineBoost: Float,
    reusablePath: Path,
    palette: AppPalette,
) {
    val bodyColor = if (isShadow) palette.figureShadow else palette.figureBody
    val backColor = if (isShadow) palette.figureShadow else palette.figureBack
    val activeColor = if (isShadow) palette.figureShadow else palette.secondary
    val farShoulder = JointPoint(pose.shoulder.x + 7f, pose.shoulder.y - 11f)
    val nearShoulder = JointPoint(pose.shoulder.x - 7f, pose.shoulder.y + 11f)
    val farHip = JointPoint(pose.hip.x + 6f, pose.hip.y - 10f)
    val nearHip = JointPoint(pose.hip.x - 6f, pose.hip.y + 10f)

    // Straight resting far leg
    drawTaperedCapsule(farHip, pose.farKnee, 5.4f, 4.1f, backColor, reusablePath)
    drawSculptedCalf(pose.farKnee, pose.farAnkle, pose.farFoot, 4.0f, 4.6f, 2.85f, backColor, false, reusablePath)
    drawAnatomicalHeelFoot(pose.farAnkle, pose.farFoot, 2.85f, 1.85f, 1.4f, backColor, reusablePath)

    // Neck + Separated-Shoulder Quad Torso + Head
    drawLineSegment(pose.shoulder, pose.head, 8.5f, bodyColor)
    reusablePath.reset()
    reusablePath.moveTo(farShoulder.x, farShoulder.y)
    reusablePath.lineTo(nearShoulder.x, nearShoulder.y)
    reusablePath.lineTo(nearHip.x, nearHip.y)
    reusablePath.lineTo(farHip.x, farHip.y)
    reusablePath.close()
    drawPath(path = reusablePath, color = bodyColor)
    drawPath(path = reusablePath, color = bodyColor, style = TorsoJoinStroke)
    drawCircle(color = bodyColor, radius = 11.2f, center = Offset(pose.head.x, pose.head.y))

    // Resting near arm in foreground bright tone with tapered forearm & Option 1 hand
    val nearHandTip = pose.nearHand ?: deriveDefaultHandTip(pose.nearElbow, pose.nearWrist, 6.8f)
    if (!isShadow) {
        drawLineSegment(nearShoulder, pose.nearElbow, 9.2f + outlineBoost, palette.figureOutline)
        drawTaperedCapsule(
            pose.nearElbow,
            pose.nearWrist,
            4.1f + outlineBoost * 0.5f,
            2.5f + outlineBoost * 0.5f,
            palette.figureOutline,
            reusablePath,
        )
        drawOptionOneHand(
            wrist = pose.nearWrist,
            handTip = nearHandTip,
            posture = com.jhonnyb.recoveroo.domain.model.HandPosture.OPEN_PALM_UP,
            wristRadius = 2.5f,
            handLength = 6.8f,
            palmSign = 1f,
            fillColor = palette.figureOutline,
            contourCueColor = null,
            outlineBoost = outlineBoost,
            reusablePath = reusablePath,
        )
    }
    drawLineSegment(nearShoulder, pose.nearElbow, 9.2f, bodyColor)
    drawTaperedCapsule(pose.nearElbow, pose.nearWrist, 4.1f, 2.5f, bodyColor, reusablePath)
    drawOptionOneHand(
        wrist = pose.nearWrist,
        handTip = nearHandTip,
        posture = com.jhonnyb.recoveroo.domain.model.HandPosture.OPEN_PALM_UP,
        wristRadius = 2.5f,
        handLength = 6.8f,
        palmSign = 1f,
        fillColor = bodyColor,
        contourCueColor = palmContourColorFor(false, isShadow, palette),
        outlineBoost = 0f,
        reusablePath = reusablePath,
    )

    // Projected soft shadow onto torso/mat below the lifted working leg
    if (!isShadow) {
        val projectedKnee = JointPoint(pose.nearKnee.x + 2f, pose.nearKnee.y + 26f)
        val projectedAnkle = JointPoint(pose.nearAnkle.x + 2f, pose.nearAnkle.y + 22f)
        drawLineSegment(nearHip, projectedKnee, 13.0f, palette.figureShadow.copy(alpha = 0.24f))
        drawLineSegment(projectedKnee, projectedAnkle, 11.0f, palette.figureShadow.copy(alpha = 0.24f))
    }

    // Lifted working leg crossing over the torso
    val workingLegColor = if (ExerciseBodyPart.NEAR_THIGH in activeBodyParts) activeColor else bodyColor
    val pad = outlineBoost * 0.5f
    if (!isShadow) {
        drawTaperedCapsule(nearHip, pose.nearKnee, 5.8f + pad, 4.4f + pad, palette.figureOutline, reusablePath)
        drawSculptedCalf(pose.nearKnee, pose.nearAnkle, pose.nearFoot, 4.3f + pad, 4.95f + pad, 3.0f + pad, palette.figureOutline, false, reusablePath)
        drawAnatomicalHeelFoot(pose.nearAnkle, pose.nearFoot, 3.0f + pad, 1.95f + pad, 1.5f, palette.figureOutline, reusablePath)
    }
    drawTaperedCapsule(nearHip, pose.nearKnee, 5.8f, 4.4f, workingLegColor, reusablePath)
    drawSculptedCalf(pose.nearKnee, pose.nearAnkle, pose.nearFoot, 4.3f, 4.95f, 3.0f, workingLegColor, false, reusablePath)
    drawAnatomicalHeelFoot(pose.nearAnkle, pose.nearFoot, 3.0f, 1.95f, 1.5f, workingLegColor, reusablePath)

    // Opposite (far) pulling arm in muted tone gripping the knee with tapered forearm & Option 1 hand
    val farHandTip = pose.farHand ?: deriveDefaultHandTip(pose.farElbow, pose.farWrist, 6.6f)
    if (!isShadow) {
        drawLineSegment(farShoulder, pose.farElbow, 9.2f + outlineBoost, palette.figureOutline)
        drawTaperedCapsule(
            pose.farElbow,
            pose.farWrist,
            4.0f + outlineBoost * 0.5f,
            2.4f + outlineBoost * 0.5f,
            palette.figureOutline,
            reusablePath,
        )
        drawOptionOneHand(
            wrist = pose.farWrist,
            handTip = farHandTip,
            posture = com.jhonnyb.recoveroo.domain.model.HandPosture.OPEN_PALM_DOWN,
            wristRadius = 2.4f,
            handLength = 6.6f,
            palmSign = 1f,
            fillColor = palette.figureOutline,
            contourCueColor = null,
            outlineBoost = outlineBoost,
            reusablePath = reusablePath,
        )
    }
    drawLineSegment(farShoulder, pose.farElbow, 9.2f, backColor)
    drawTaperedCapsule(pose.farElbow, pose.farWrist, 4.0f, 2.4f, backColor, reusablePath)
    drawOptionOneHand(
        wrist = pose.farWrist,
        handTip = farHandTip,
        posture = com.jhonnyb.recoveroo.domain.model.HandPosture.OPEN_PALM_DOWN,
        wristRadius = 2.4f,
        handLength = 6.6f,
        palmSign = 1f,
        fillColor = backColor,
        contourCueColor = palmContourColorFor(false, isShadow, palette),
        outlineBoost = 0f,
        reusablePath = reusablePath,
    )
}

internal fun DrawScope.drawIsometricPullArrow(
    reusablePath: Path,
    palette: AppPalette,
) {
    val startX = 144f
    val startY = 84f
    val controlX = 166f
    val controlY = 74f
    val endX = 186f
    val endY = 82f
    val arrowColor = palette.primary.copy(alpha = 0.78f)

    reusablePath.reset()
    reusablePath.moveTo(startX, startY)
    reusablePath.quadraticTo(controlX, controlY, endX, endY)
    drawPath(path = reusablePath, color = arrowColor, style = PullArrowStroke)

    val angle = atan2((endY - controlY).toDouble(), (endX - controlX).toDouble())
    val headLength = 6.2
    reusablePath.reset()
    reusablePath.moveTo(
        endX - (headLength * cos(angle - 0.52)).toFloat(),
        endY - (headLength * sin(angle - 0.52)).toFloat(),
    )
    reusablePath.lineTo(endX, endY)
    reusablePath.lineTo(
        endX - (headLength * cos(angle + 0.52)).toFloat(),
        endY - (headLength * sin(angle + 0.52)).toFloat(),
    )
    drawPath(path = reusablePath, color = arrowColor, style = PullArrowStroke)
}

private fun DrawScope.drawLineSegment(
    start: JointPoint,
    end: JointPoint,
    strokeWidth: Float,
    color: Color,
) {
    drawLine(
        color = color,
        start = Offset(start.x, start.y),
        end = Offset(end.x, end.y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
}
