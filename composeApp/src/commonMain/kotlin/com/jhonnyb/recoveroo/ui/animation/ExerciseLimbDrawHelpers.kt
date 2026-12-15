package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import kotlin.math.abs
import kotlin.math.hypot

private const val FLOOR_MAT_TOP_Y = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y + 0.25f

internal fun StageSurface.supportsFlatFloorGrounding(): Boolean =
    this != StageSurface.PERSPECTIVE_MAT &&
        this != StageSurface.ISOMETRIC_CORNER_MAT &&
        this != StageSurface.OVERHEAD_MAT &&
        this != StageSurface.STEP_LOW

internal fun resolveGroundedFootPair(
    ankle: JointPoint,
    foot: JointPoint,
    heelRadius: Float,
    toeRadius: Float,
    outlinePad: Float,
    allowFloorGrounding: Boolean,
): Pair<JointPoint, JointPoint> {
    if (!allowFloorGrounding) return ankle to foot
    val isGroundedFlat = ankle.y >= 152.0f && foot.y >= 154.0f && abs(foot.y - ankle.y) <= 3.0f
    if (!isGroundedFlat) return ankle to foot
    val groundedAnkleY = FLOOR_MAT_TOP_Y - heelRadius - outlinePad
    val groundedFootY = FLOOR_MAT_TOP_Y - toeRadius - outlinePad
    return ankle.copy(y = groundedAnkleY) to foot.copy(y = groundedFootY)
}

internal fun DrawScope.drawSculptedCalf(
    knee: JointPoint,
    ankle: JointPoint,
    foot: JointPoint,
    kneeRadius: Float,
    calfBulgeRadius: Float,
    ankleRadius: Float,
    color: Color,
    symmetric: Boolean,
    reusablePath: Path,
) {
    val dx = ankle.x - knee.x
    val dy = ankle.y - knee.y
    val dist = hypot(dx, dy)
    if (dist < 0.1f) {
        drawCircle(color = color, radius = kneeRadius, center = Offset(knee.x, knee.y))
        return
    }
    val ux = dx / dist
    val uy = dy / dist
    val backSign = if (symmetric) {
        1f
    } else {
        val footDx = foot.x - ankle.x
        val footDy = foot.y - ankle.y
        val cross = ux * footDy - uy * footDx
        if (cross >= 0f) -1f else 1f
    }
    val nx = -uy * backSign
    val ny = ux * backSign

    val sideA1x = knee.x + nx * kneeRadius
    val sideA1y = knee.y + ny * kneeRadius
    val sideA2x = ankle.x + nx * ankleRadius
    val sideA2y = ankle.y + ny * ankleRadius
    val sideB1x = knee.x - nx * kneeRadius
    val sideB1y = knee.y - ny * kneeRadius
    val sideB2x = ankle.x - nx * ankleRadius
    val sideB2y = ankle.y - ny * ankleRadius

    val taperMidR = ankleRadius + (calfBulgeRadius - ankleRadius) * 0.32f
    val c1x = knee.x + ux * (dist * 0.26f) + nx * calfBulgeRadius
    val c1y = knee.y + uy * (dist * 0.26f) + ny * calfBulgeRadius
    val c2x = knee.x + ux * (dist * 0.64f) + nx * taperMidR
    val c2y = knee.y + uy * (dist * 0.64f) + ny * taperMidR

    reusablePath.reset()
    reusablePath.moveTo(sideA1x, sideA1y)
    reusablePath.cubicTo(c1x, c1y, c2x, c2y, sideA2x, sideA2y)
    reusablePath.lineTo(sideB2x, sideB2y)
    if (symmetric) {
        val o1x = knee.x + ux * (dist * 0.26f) - nx * calfBulgeRadius
        val o1y = knee.y + uy * (dist * 0.26f) - ny * calfBulgeRadius
        val o2x = knee.x + ux * (dist * 0.64f) - nx * taperMidR
        val o2y = knee.y + uy * (dist * 0.64f) - ny * taperMidR
        reusablePath.cubicTo(o2x, o2y, o1x, o1y, sideB1x, sideB1y)
    } else {
        reusablePath.lineTo(sideB1x, sideB1y)
    }
    reusablePath.close()
    drawPath(path = reusablePath, color = color)
    drawCircle(color = color, radius = kneeRadius, center = Offset(knee.x, knee.y))
    drawCircle(color = color, radius = ankleRadius, center = Offset(ankle.x, ankle.y))
}

internal fun DrawScope.drawAnatomicalHeelFoot(
    ankle: JointPoint,
    rawFoot: JointPoint,
    heelRadius: Float,
    toeRadius: Float,
    heelProjection: Float,
    color: Color,
    reusablePath: Path,
) {
    val dx = rawFoot.x - ankle.x
    val dy = rawFoot.y - ankle.y
    val dist = hypot(dx, dy)
    val heelAnchor = if (dist > 0.5f && heelProjection > 0f) {
        JointPoint(
            x = ankle.x - (dx / dist) * heelProjection,
            y = ankle.y - (dy / dist) * heelProjection * 0.25f,
        )
    } else {
        ankle
    }
    drawBalancedAnatomicalFoot(
        ankle = heelAnchor,
        rawFoot = rawFoot,
        heelRadius = heelRadius,
        toeRadius = toeRadius,
        color = color,
        reusablePath = reusablePath,
    )
}
