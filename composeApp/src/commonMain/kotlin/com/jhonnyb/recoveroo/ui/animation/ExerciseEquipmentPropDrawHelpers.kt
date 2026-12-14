package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
private val StrapLoopStroke = Stroke(width = 2.4f, cap = StrokeCap.Round)
private val StepCornerRadius = CornerRadius(4f, 4f)
private val StepTreadCornerRadius = CornerRadius(3.5f, 3.5f)
private val RollerCornerRadius = CornerRadius(8f, 8f)
private val FoldedTowelCornerRadius = CornerRadius(3f, 3f)

internal fun DrawScope.drawEquipmentPropsBehindFigure(
    props: List<StageEquipmentProp>,
    pose: BodyPose,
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

            is StageEquipmentProp.MobilityBall -> {
                val center = ExercisePoseEvaluator.resolvePropAnchor(prop.anchor, pose, isLimbSwapped)
                drawSageReleaseBall(center = center, radius = prop.radius, palette = palette)
            }

            is StageEquipmentProp.TowelOrStrap -> {
                if (prop.endAnchor == null && prop.startAnchor is StagePropAnchor.FixedPoint) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    drawFoldedTowelPad(
                        center = center,
                        width = prop.foldedWidth,
                        height = prop.foldedHeight,
                        palette = palette,
                    )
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
    palette: AppPalette,
) {
    if (props.isEmpty()) return
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.Dumbbells -> {
                if (prop.showFarWrist) {
                    drawDumbbellAtWrist(wrist = pose.farWrist, isFar = true, palette = palette)
                }
            }

            is StageEquipmentProp.TowelOrStrap -> {
                if (prop.endAnchor == null && prop.startAnchor !is StagePropAnchor.FixedPoint) {
                    val center = ExercisePoseEvaluator.resolvePropAnchor(prop.startAnchor, pose, isLimbSwapped)
                    drawFoldedTowelPad(
                        center = center,
                        width = prop.foldedWidth,
                        height = prop.foldedHeight,
                        palette = palette,
                    )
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
                    drawDumbbellAtWrist(wrist = pose.nearWrist, isFar = false, palette = palette)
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

            is StageEquipmentProp.ResistanceBand,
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
                drawResistanceBand(
                    prop = prop,
                    start = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.startAnchor, pose, isLimbSwapped),
                    end = ExercisePoseEvaluator.resolveFrontalPropAnchor(prop.endAnchor, pose, isLimbSwapped),
                    palette = palette,
                )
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

private fun DrawScope.drawFoamRoller(
    center: JointPoint,
    radius: Float,
    isLengthwise: Boolean,
    isVertical: Boolean,
    length: Float,
    palette: AppPalette,
) {
    val safeRadius = radius.coerceAtLeast(4f)
    if (isLengthwise && isVertical) {
        val safeLength = length.coerceAtLeast(safeRadius * 2f)
        val diameter = safeRadius * 2f
        val left = center.x - safeRadius
        val top = center.y - safeLength * 0.5f
        drawRoundRect(
            color = palette.primary,
            topLeft = Offset(left, top),
            size = Size(diameter, safeLength),
            cornerRadius = RollerCornerRadius,
        )
        drawRoundRect(
            color = palette.figureOutline,
            topLeft = Offset(left, top),
            size = Size(diameter, safeLength),
            cornerRadius = RollerCornerRadius,
            style = PropOutlineStroke,
        )
        drawLine(
            color = palette.canvas.copy(alpha = 0.34f),
            start = Offset(center.x - safeRadius * 0.38f, top + safeRadius),
            end = Offset(center.x - safeRadius * 0.38f, top + safeLength - safeRadius),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
        return
    }
    if (isLengthwise) {
        val safeLength = length.coerceAtLeast(safeRadius * 2f)
        val left = center.x - safeLength * 0.5f
        val top = center.y - safeRadius
        val diameter = safeRadius * 2f
        drawRoundRect(
            color = palette.primary,
            topLeft = Offset(left, top),
            size = Size(safeLength, diameter),
            cornerRadius = RollerCornerRadius,
        )
        drawRoundRect(
            color = palette.figureOutline,
            topLeft = Offset(left, top),
            size = Size(safeLength, diameter),
            cornerRadius = RollerCornerRadius,
            style = PropOutlineStroke,
        )
        drawLine(
            color = palette.canvas.copy(alpha = 0.32f),
            start = Offset(left + safeRadius, center.y - safeRadius * 0.42f),
            end = Offset(left + safeLength - safeRadius, center.y - safeRadius * 0.42f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
        return
    }

    val centerOffset = Offset(center.x, center.y)
    drawCircle(color = palette.primary, radius = safeRadius, center = centerOffset)
    drawCircle(
        color = palette.figureOutline,
        radius = safeRadius,
        center = centerOffset,
        style = PropOutlineStroke,
    )
    drawCircle(color = palette.surfaceVariant, radius = safeRadius * 0.42f, center = centerOffset)
    drawCircle(
        color = palette.figureOutline.copy(alpha = 0.55f),
        radius = safeRadius * 0.42f,
        center = centerOffset,
        style = PropOutlineStroke,
    )
}

private fun DrawScope.drawFoldedTowelPad(
    center: JointPoint,
    width: Float,
    height: Float,
    palette: AppPalette,
) {
    val safeWidth = width.coerceAtLeast(10f)
    val safeHeight = height.coerceAtLeast(4f)
    val topLeft = Offset(center.x - safeWidth * 0.5f, center.y - safeHeight * 0.5f)
    val padSize = Size(safeWidth, safeHeight)
    drawRoundRect(
        color = palette.primarySoft,
        topLeft = topLeft,
        size = padSize,
        cornerRadius = FoldedTowelCornerRadius,
    )
    drawRoundRect(
        color = palette.primary,
        topLeft = topLeft,
        size = padSize,
        cornerRadius = FoldedTowelCornerRadius,
        style = PropOutlineStroke,
    )
    drawLine(
        color = palette.primary.copy(alpha = 0.72f),
        start = Offset(center.x - safeWidth * 0.34f, center.y),
        end = Offset(center.x + safeWidth * 0.34f, center.y),
        strokeWidth = 1.0f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawHeldStrap(
    start: JointPoint,
    end: JointPoint,
    palette: AppPalette,
) {
    val startOffset = Offset(start.x, start.y)
    val endOffset = Offset(end.x, end.y)
    drawLine(
        color = palette.figureOutline,
        start = startOffset,
        end = endOffset,
        strokeWidth = 4.4f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.primary,
        start = startOffset,
        end = endOffset,
        strokeWidth = 2.8f,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = palette.primary,
        radius = 4.5f,
        center = endOffset,
        style = StrapLoopStroke,
    )
}

private fun DrawScope.drawDowelOrCane(
    start: JointPoint,
    end: JointPoint,
    extensionPastEnds: Float,
    palette: AppPalette,
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val length = hypot(dx, dy)
    val ext = extensionPastEnds.coerceAtLeast(0f)
    val startOffset: Offset
    val endOffset: Offset
    if (length > 0.001f) {
        val ux = dx / length
        val uy = dy / length
        startOffset = Offset(start.x - ux * ext, start.y - uy * ext)
        endOffset = Offset(end.x + ux * ext, end.y + uy * ext)
    } else {
        startOffset = Offset(start.x - ext, start.y)
        endOffset = Offset(end.x + ext, end.y)
    }

    drawLine(
        color = palette.figureOutline,
        start = startOffset,
        end = endOffset,
        strokeWidth = 6.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.primary,
        start = startOffset,
        end = endOffset,
        strokeWidth = 4.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = palette.canvas.copy(alpha = 0.35f),
        start = startOffset,
        end = endOffset,
        strokeWidth = 1.0f,
        cap = StrokeCap.Round,
    )
}

private fun StageEquipmentProp.ResistanceBand.hasFixedAnchor(): Boolean =
    startAnchor is StagePropAnchor.FixedPoint || endAnchor is StagePropAnchor.FixedPoint
