package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.jhonnyb.recoveroo.domain.model.BodyPose
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StagePropAnchor
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.hypot

private val PropOutlineStroke = Stroke(width = 1.1f)
private val StepOutlineStroke = Stroke(width = 1.1f)
private val StepCornerRadius = CornerRadius(4f, 4f)
private val StepTreadCornerRadius = CornerRadius(3.5f, 3.5f)

internal fun DrawScope.drawEquipmentPropsBehindFigure(
    props: List<StageEquipmentProp>,
    pose: BodyPose,
    isLimbSwapped: Boolean,
    reusablePath: Path,
    palette: AppPalette,
) {
    if (props.isEmpty()) return
    val matBaselineY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.StepOrStairs -> {
                drawRehabStepPlatform(
                    leftX = prop.leftX,
                    topY = prop.topY,
                    width = prop.width,
                    matBaselineY = matBaselineY,
                    palette = palette,
                )
            }

            is StageEquipmentProp.FoamRoller -> {
                if (!prop.drawBetweenLimbs) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.centerAnchor, pose, isLimbSwapped)
                    drawFoamRoller(
                        center = center,
                        radius = prop.radius,
                        isLengthwise = prop.isLengthwise,
                        isVertical = prop.isVertical,
                        length = prop.length,
                        palette = palette,
                    )
                }
            }

            is StageEquipmentProp.MobilityBall -> {
                if (!prop.isRolling) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.anchor, pose, isLimbSwapped)
                    drawSageReleaseBall(center = center, radius = prop.radius, palette = palette)
                }
            }

            is StageEquipmentProp.TowelOrStrap -> {
                if (prop.endAnchor == null && prop.startAnchor is StagePropAnchor.FixedPoint) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    if (prop.isRolled) {
                        drawRolledTowelCoil(
                            center = center,
                            kneeY = pose.nearKnee.y,
                            matBaselineY = matBaselineY,
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                    } else {
                        drawFoldedTowelPad(
                            center = center,
                            width = prop.foldedWidth,
                            height = prop.foldedHeight,
                            palette = palette,
                        )
                    }
                }
            }

            is StageEquipmentProp.ResistanceBand,
            is StageEquipmentProp.Dumbbells,
            is StageEquipmentProp.DowelOrCane,
            -> Unit
        }
    }
}

internal fun DrawScope.drawEquipmentPropsBetweenLimbs(
    props: List<StageEquipmentProp>,
    pose: BodyPose,
    isLimbSwapped: Boolean,
    reusablePath: Path,
    palette: AppPalette,
) {
    if (props.isEmpty()) return
    val matBaselineY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.Dumbbells -> {
                if (prop.isSideProfileDisc) {
                    if (prop.showNearWrist) {
                        drawSideProfileDumbbellDisc(
                            elbow = pose.nearElbow,
                            wrist = pose.nearWrist,
                            handTip = pose.nearHand,
                            isFarDisc = true,
                            palette = palette,
                        )
                    }
                } else if (prop.showFarWrist) {
                    drawDumbbellAtWrist(wrist = pose.farWrist, isFar = true, palette = palette)
                }
            }

            is StageEquipmentProp.MobilityBall -> {
                if (prop.isRolling) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.anchor, pose, isLimbSwapped)
                    drawSageReleaseBall(
                        center = center,
                        radius = prop.radius,
                        palette = palette,
                        isRolling = true,
                    )
                }
            }

            is StageEquipmentProp.FoamRoller -> {
                if (prop.drawBetweenLimbs) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.centerAnchor, pose, isLimbSwapped)
                    drawFoamRoller(
                        center = center,
                        radius = prop.radius,
                        isLengthwise = prop.isLengthwise,
                        isVertical = prop.isVertical,
                        length = prop.length,
                        palette = palette,
                    )
                }
            }

            is StageEquipmentProp.TowelOrStrap -> {
                if (prop.endAnchor == null && prop.startAnchor !is StagePropAnchor.FixedPoint) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    if (prop.isRolled) {
                        drawRolledTowelCoil(
                            center = center,
                            kneeY = pose.nearKnee.y,
                            matBaselineY = matBaselineY,
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                    } else {
                        drawFoldedTowelPad(
                            center = center,
                            width = prop.foldedWidth,
                            height = prop.foldedHeight,
                            palette = palette,
                        )
                    }
                }
            }

            else -> Unit
        }
    }
}

internal fun DrawScope.drawEquipmentPropsInFrontOfFigure(
    props: List<StageEquipmentProp>,
    pose: BodyPose,
    isLimbSwapped: Boolean,
    palette: AppPalette,
) {
    if (props.isEmpty()) return
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.Dumbbells -> {
                if (prop.showNearWrist) {
                    if (prop.isSideProfileDisc) {
                        drawSideProfileDumbbellDisc(
                            elbow = pose.nearElbow,
                            wrist = pose.nearWrist,
                            handTip = pose.nearHand,
                            isFarDisc = false,
                            palette = palette,
                        )
                    } else {
                        drawDumbbellAtWrist(wrist = pose.nearWrist, isFar = false, palette = palette)
                    }
                }
            }

            is StageEquipmentProp.ResistanceBand -> {
                drawResistanceBand(
                    prop = prop,
                    start = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped),
                    end = ExercisePoseEvaluator.resolvePropAnchor(prop.endAnchor, pose, isLimbSwapped),
                    palette = palette,
                )
            }

            is StageEquipmentProp.TowelOrStrap -> {
                val endAnchor = prop.endAnchor
                if (endAnchor != null) {
                    val start = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    val end = ExercisePoseEvaluator.resolvePropAnchor(endAnchor, pose, isLimbSwapped)
                    drawHeldStrap(start = start, end = end, palette = palette)
                }
            }

            is StageEquipmentProp.DowelOrCane -> {
                val start = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped)
                val end = ExercisePoseEvaluator.resolvePropAnchor(prop.endAnchor, pose, isLimbSwapped)
                drawDowelOrCane(
                    start = start,
                    end = end,
                    extensionPastEnds = prop.extensionPastEnds,
                    palette = palette,
                )
            }

            is StageEquipmentProp.MobilityBall,
            is StageEquipmentProp.FoamRoller,
            is StageEquipmentProp.StepOrStairs,
            -> Unit
        }
    }
}

internal fun DrawScope.drawFrontalEquipmentPropsBehindFigure(
    props: List<StageEquipmentProp>,
    pose: FrontalBodyPose,
    isLimbSwapped: Boolean,
    palette: AppPalette,
) {
    if (props.isEmpty()) return
    val matBaselineY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.StepOrStairs -> {
                drawRehabStepPlatform(
                    leftX = prop.leftX,
                    topY = prop.topY,
                    width = prop.width,
                    matBaselineY = matBaselineY,
                    palette = palette,
                )
            }

            is StageEquipmentProp.FoamRoller -> {
                val center = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.centerAnchor, pose, isLimbSwapped)
                drawFoamRoller(
                    center = center,
                    radius = prop.radius,
                    isLengthwise = prop.isLengthwise,
                    isVertical = prop.isVertical,
                    length = prop.length,
                    palette = palette,
                )
            }

            is StageEquipmentProp.MobilityBall -> {
                val center = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.anchor, pose, isLimbSwapped)
                drawSageReleaseBall(center = center, radius = prop.radius, palette = palette)
            }

            is StageEquipmentProp.TowelOrStrap -> {
                if (prop.endAnchor == null) {
                    val center = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    drawFoldedTowelPad(
                        center = center,
                        width = prop.foldedWidth,
                        height = prop.foldedHeight,
                        palette = palette,
                    )
                }
            }

            is StageEquipmentProp.ResistanceBand -> {
                if (prop.isLoop && prop.wrapAtMidfoot) {
                    drawMidfootBandStrand(
                        leftAnkle = pose.leftAnkle,
                        leftFoot = pose.leftFoot,
                        rightAnkle = pose.rightAnkle,
                        rightFoot = pose.rightFoot,
                        isBehind = true,
                        palette = palette,
                    )
                }
            }

            is StageEquipmentProp.Dumbbells,
            is StageEquipmentProp.DowelOrCane,
            -> Unit
        }
    }
}

internal fun DrawScope.drawFrontalEquipmentPropsInFrontOfFigure(
    props: List<StageEquipmentProp>,
    pose: FrontalBodyPose,
    isLimbSwapped: Boolean,
    palette: AppPalette,
) {
    if (props.isEmpty()) return
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.Dumbbells -> {
                if (prop.showFarWrist) {
                    drawDumbbellAtWrist(wrist = pose.leftWrist, isFar = false, palette = palette)
                }
                if (prop.showNearWrist) {
                    drawDumbbellAtWrist(wrist = pose.rightWrist, isFar = false, palette = palette)
                }
            }

            is StageEquipmentProp.ResistanceBand -> {
                if (prop.isLoop && prop.wrapAtMidfoot) {
                    drawMidfootBandStrand(
                        leftAnkle = pose.leftAnkle,
                        leftFoot = pose.leftFoot,
                        rightAnkle = pose.rightAnkle,
                        rightFoot = pose.rightFoot,
                        isBehind = false,
                        palette = palette,
                    )
                } else {
                    drawResistanceBand(
                        prop = prop,
                        start = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.startAnchor, pose, isLimbSwapped),
                        end = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.endAnchor, pose, isLimbSwapped),
                        palette = palette,
                    )
                }
            }

            is StageEquipmentProp.TowelOrStrap -> {
                val endAnchor = prop.endAnchor
                if (endAnchor != null) {
                    val start = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    val end = ExercisePoseEvaluator.resolveFrontalPropAnchor(endAnchor, pose, isLimbSwapped)
                    drawHeldStrap(start = start, end = end, palette = palette)
                }
            }

            is StageEquipmentProp.DowelOrCane -> {
                val start = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.startAnchor, pose, isLimbSwapped)
                val end = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.endAnchor, pose, isLimbSwapped)
                drawDowelOrCane(
                    start = start,
                    end = end,
                    extensionPastEnds = prop.extensionPastEnds,
                    palette = palette,
                )
            }

            is StageEquipmentProp.MobilityBall,
            is StageEquipmentProp.FoamRoller,
            is StageEquipmentProp.StepOrStairs,
            -> Unit
        }
    }
}

internal fun DrawScope.drawRehabStepPlatform(
    leftX: Float,
    topY: Float,
    width: Float,
    matBaselineY: Float,
    palette: AppPalette,
) {
    val safeWidth = width.coerceAtLeast(24f)
    val height = (matBaselineY - topY).coerceAtLeast(10f)
    val treadHeight = 5.0f.coerceAtMost(height * 0.4f)

    drawRoundRect(
        color = palette.matFill,
        topLeft = Offset(leftX, topY),
        size = Size(safeWidth, height),
        cornerRadius = StepCornerRadius,
    )
    drawRoundRect(
        color = palette.primary,
        topLeft = Offset(leftX, topY),
        size = Size(safeWidth, treadHeight),
        cornerRadius = StepTreadCornerRadius,
    )
    drawRoundRect(
        color = palette.figureOutline,
        topLeft = Offset(leftX, topY),
        size = Size(safeWidth, height),
        cornerRadius = StepCornerRadius,
        style = StepOutlineStroke,
    )
}

private fun DrawScope.drawResistanceBand(
    prop: StageEquipmentProp.ResistanceBand,
    start: JointPoint,
    end: JointPoint,
    palette: AppPalette,
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val length = hypot(dx, dy)

    if (prop.isLoop && length > 0.5f) {
        val normalX = (-dy / length) * 3.0f
        val normalY = (dx / length) * 3.0f
        drawLine(
            color = palette.primary,
            start = Offset(start.x + normalX, start.y + normalY),
            end = Offset(end.x + normalX, end.y + normalY),
            strokeWidth = 3.0f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = palette.primary,
            start = Offset(start.x - normalX, start.y - normalY),
            end = Offset(end.x - normalX, end.y - normalY),
            strokeWidth = 3.0f,
            cap = StrokeCap.Round,
        )
        return
    }

    if (prop.startAnchor is StagePropAnchor.FixedPoint) {
        drawCircle(color = palette.primary, radius = 4.0f, center = Offset(start.x, start.y))
        drawCircle(
            color = palette.figureOutline,
            radius = 4.0f,
            center = Offset(start.x, start.y),
            style = PropOutlineStroke,
        )
    }
    if (prop.endAnchor is StagePropAnchor.FixedPoint) {
        drawCircle(color = palette.primary, radius = 4.0f, center = Offset(end.x, end.y))
        drawCircle(
            color = palette.figureOutline,
            radius = 4.0f,
            center = Offset(end.x, end.y),
            style = PropOutlineStroke,
        )
    }
    drawLine(
        color = palette.primary,
        start = Offset(start.x, start.y),
        end = Offset(end.x, end.y),
        strokeWidth = 3.6f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.canvas.copy(alpha = 0.45f),
        start = Offset(start.x, start.y),
        end = Offset(end.x, end.y),
        strokeWidth = 0.9f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawMidfootBandStrand(
    leftAnkle: JointPoint,
    leftFoot: JointPoint,
    rightAnkle: JointPoint,
    rightFoot: JointPoint,
    isBehind: Boolean,
    palette: AppPalette,
) {
    val startX = leftAnkle.x + (leftFoot.x - leftAnkle.x) * 0.55f
    val startY = leftAnkle.y + (leftFoot.y - leftAnkle.y) * 0.55f
    val endX = rightAnkle.x + (rightFoot.x - rightAnkle.x) * 0.55f
    val endY = rightAnkle.y + (rightFoot.y - rightAnkle.y) * 0.55f
    val dx = endX - startX
    val dy = endY - startY
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = (-dy / len) * 1.4f
    val ny = (dx / len) * 1.4f
    if (isBehind) {
        drawLine(
            color = palette.primary.copy(alpha = 0.62f),
            start = Offset(startX - nx, startY - ny - 1.4f),
            end = Offset(endX - nx, endY - ny - 1.4f),
            strokeWidth = 2.0f,
            cap = StrokeCap.Round,
        )
    } else {
        drawLine(
            color = palette.figureOutline,
            start = Offset(startX, startY - 0.6f),
            end = Offset(endX, endY - 0.6f),
            strokeWidth = 3.0f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = palette.primary,
            start = Offset(startX, startY - 0.6f),
            end = Offset(endX, endY - 0.6f),
            strokeWidth = 2.1f,
            cap = StrokeCap.Round,
        )
    }
}

private fun StageEquipmentProp.ResistanceBand.hasFixedAnchor(): Boolean =
    startAnchor is StagePropAnchor.FixedPoint || endAnchor is StagePropAnchor.FixedPoint
