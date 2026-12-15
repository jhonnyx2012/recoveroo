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
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val PropShapeOutlineStroke = Stroke(width = 1.1f)
private val StrapLoopOutlineStroke = Stroke(width = 2.4f, cap = StrokeCap.Round)
private val TowelSpiralStroke = Stroke(width = 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val RollerShapeCornerRadius = CornerRadius(8f, 8f)
private val FoldedTowelShapeCornerRadius = CornerRadius(3f, 3f)

internal fun DrawScope.drawFoamRoller(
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
            cornerRadius = RollerShapeCornerRadius,
        )
        drawRoundRect(
            color = palette.figureOutline,
            topLeft = Offset(left, top),
            size = Size(diameter, safeLength),
            cornerRadius = RollerShapeCornerRadius,
            style = PropShapeOutlineStroke,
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
            cornerRadius = RollerShapeCornerRadius,
        )
        drawRoundRect(
            color = palette.figureOutline,
            topLeft = Offset(left, top),
            size = Size(safeLength, diameter),
            cornerRadius = RollerShapeCornerRadius,
            style = PropShapeOutlineStroke,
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
        style = PropShapeOutlineStroke,
    )
    drawCircle(color = palette.surfaceVariant, radius = safeRadius * 0.42f, center = centerOffset)
    drawCircle(
        color = palette.figureOutline.copy(alpha = 0.55f),
        radius = safeRadius * 0.42f,
        center = centerOffset,
        style = PropShapeOutlineStroke,
    )
}

internal fun DrawScope.drawRolledTowelCoil(
    center: JointPoint,
    kneeY: Float,
    matBaselineY: Float,
    reusablePath: Path,
    palette: AppPalette,
) {
    // End-on 2-turn Archimedean cotton spiral coil with tucked outer hem lip grounded on mat.
    // Tracks subtle realistic firm cotton compression (~1.4px) under knee pressure (zero jelly bulging).
    val restRadius = 6.2f
    val kneeBottomY = kneeY + 4.8f
    val pressDepth = (kneeBottomY - (matBaselineY - restRadius * 2f)).coerceIn(0f, 1.4f)
    val radiusY = (restRadius - pressDepth * 0.5f).coerceAtLeast(5.2f)
    val radiusX = restRadius + pressDepth * 0.25f
    val centerX = center.x
    val centerY = matBaselineY - radiusY

    val towelFill = if (palette.isDark) Color(0xFFDDE5E3) else Color(0xFFF3F6F5)
    val hemFill = if (palette.isDark) Color(0xFFC2CECB) else Color(0xFFD9E3E0)
    val spiralStrokeColor = if (palette.isDark) Color(0xFF4F6262) else Color(0xFF6B7E7E)

    reusablePath.reset()
    reusablePath.moveTo(centerX + radiusX * 0.15f, matBaselineY - 0.2f)
    reusablePath.lineTo(centerX + radiusX * 1.18f, matBaselineY - 0.2f)
    reusablePath.quadraticTo(
        centerX + radiusX * 1.24f,
        matBaselineY - 2.3f,
        centerX + radiusX * 0.85f,
        centerY + radiusY * 0.30f,
    )
    reusablePath.close()
    drawPath(path = reusablePath, color = hemFill)
    drawPath(path = reusablePath, color = spiralStrokeColor, style = PropShapeOutlineStroke)

    drawOval(
        color = towelFill,
        topLeft = Offset(centerX - radiusX, centerY - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f),
    )
    drawOval(
        color = spiralStrokeColor,
        topLeft = Offset(centerX - radiusX, centerY - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f),
        style = PropShapeOutlineStroke,
    )

    reusablePath.reset()
    val turns = 2.0f
    val steps = 28
    val maxAngle = (turns * 2.0 * PI).toFloat()
    for (step in 0..steps) {
        val fraction = step / steps.toFloat()
        val theta = fraction * maxAngle + 0.45f
        val localR = 0.08f + fraction * 0.78f
        val x = centerX + cos(theta.toDouble()).toFloat() * radiusX * localR
        val y = centerY + sin(theta.toDouble()).toFloat() * radiusY * localR
        if (step == 0) {
            reusablePath.moveTo(x, y)
        } else {
            reusablePath.lineTo(x, y)
        }
    }
    drawPath(path = reusablePath, color = spiralStrokeColor, style = TowelSpiralStroke)
}

internal fun DrawScope.drawFoldedTowelPad(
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
        cornerRadius = FoldedTowelShapeCornerRadius,
    )
    drawRoundRect(
        color = palette.primary,
        topLeft = topLeft,
        size = padSize,
        cornerRadius = FoldedTowelShapeCornerRadius,
        style = PropShapeOutlineStroke,
    )
    drawLine(
        color = palette.primary.copy(alpha = 0.72f),
        start = Offset(center.x - safeWidth * 0.34f, center.y),
        end = Offset(center.x + safeWidth * 0.34f, center.y),
        strokeWidth = 1.0f,
        cap = StrokeCap.Round,
    )
}

internal fun DrawScope.drawHeldStrap(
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
        style = StrapLoopOutlineStroke,
    )
}

internal fun DrawScope.drawDowelOrCane(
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
