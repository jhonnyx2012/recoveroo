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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.jhonnyb.recoveroo.domain.model.BodyPose
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.HandPosture
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageAnchorJoint
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StagePropAnchor
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val PalmContourStroke = Stroke(width = 0.82f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val FistCreaseStroke = Stroke(width = 0.78f, cap = StrokeCap.Round)

internal fun deriveDefaultHandTip(
    elbow: JointPoint,
    wrist: JointPoint,
    length: Float = 7.0f,
): JointPoint {
    val dx = wrist.x - elbow.x
    val dy = wrist.y - elbow.y
    val dist = hypot(dx, dy)
    if (dist < 0.01f) return JointPoint(wrist.x + length, wrist.y)
    return JointPoint(
        x = wrist.x + (dx / dist) * length,
        y = wrist.y + (dy / dist) * length,
    )
}

internal fun resolveProfileHandPosture(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    isNear: Boolean,
): HandPosture {
    val explicit = if (isNear) spec.nearHandPosture else spec.farHandPosture
    if (explicit != HandPosture.AUTO) return explicit

    val targetJoint = if (isNear) StageAnchorJoint.NEAR_WRIST else StageAnchorJoint.FAR_WRIST
    if (isJointHoldingProp(spec.equipmentProps, targetJoint, isNear)) {
        return HandPosture.GRIP_FIST
    }

    val wrist = if (isNear) pose.nearWrist else pose.farWrist
    val matBaseline = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    if (spec.stageSurface != StageSurface.NONE && wrist.y >= matBaseline - 5.5f) {
        return HandPosture.FLAT_SURFACE
    }
    if (spec.stageSurface == StageSurface.WALL_LEFT && wrist.x <= 126f) {
        return HandPosture.FLAT_SURFACE
    }
    val isSupine = abs(pose.shoulder.y - pose.hip.y) < 22f &&
        (pose.nearKnee.y < pose.hip.y - 8f || pose.nearFoot.y < pose.nearAnkle.y - 4f) &&
        pose.head.y <= pose.shoulder.y + 8f
    if (isSupine) {
        return HandPosture.OPEN_PALM_UP
    }
    return HandPosture.OPEN_PALM_DOWN
}

internal fun resolveFrontalHandPosture(
    spec: ExerciseAnimationSpec,
    pose: FrontalBodyPose,
    isLeft: Boolean,
): HandPosture {
    val frontalRig = spec.frontalRig
    val explicit = if (isLeft) frontalRig?.leftHandPosture else frontalRig?.rightHandPosture
    if (explicit != null && explicit != HandPosture.AUTO) return explicit

    val targetJoint = if (isLeft) StageAnchorJoint.FAR_WRIST else StageAnchorJoint.NEAR_WRIST
    if (isJointHoldingProp(spec.equipmentProps, targetJoint, isNear = !isLeft)) {
        return HandPosture.GRIP_FIST
    }

    val wrist = if (isLeft) pose.leftWrist else pose.rightWrist
    val matBaseline = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    if (spec.stageSurface != StageSurface.NONE && wrist.y >= matBaseline - 5.5f) {
        return HandPosture.FLAT_SURFACE
    }
    return HandPosture.OPEN_PALM_DOWN
}

private fun isJointHoldingProp(
    props: List<StageEquipmentProp>,
    wristJoint: StageAnchorJoint,
    isNear: Boolean,
): Boolean {
    for (index in props.indices) {
        when (val prop = props[index]) {
            is StageEquipmentProp.Dumbbells -> {
                if ((isNear && prop.showNearWrist) || (!isNear && prop.showFarWrist)) return true
            }

            is StageEquipmentProp.DowelOrCane -> {
                if (prop.startAnchor.matchesJoint(wristJoint) || prop.endAnchor.matchesJoint(wristJoint)) return true
            }

            is StageEquipmentProp.ResistanceBand -> {
                if (prop.startAnchor.matchesJoint(wristJoint) || prop.endAnchor.matchesJoint(wristJoint)) return true
            }

            is StageEquipmentProp.TowelOrStrap -> {
                if (prop.endAnchor != null &&
                    (prop.startAnchor.matchesJoint(wristJoint) || prop.endAnchor!!.matchesJoint(wristJoint))
                ) {
                    return true
                }
            }

            is StageEquipmentProp.MobilityBall,
            is StageEquipmentProp.FoamRoller,
            is StageEquipmentProp.StepOrStairs,
            -> Unit
        }
    }
    return false
}

private fun StagePropAnchor.matchesJoint(target: StageAnchorJoint): Boolean = when (this) {
    is StagePropAnchor.Joint -> joint == target
    is StagePropAnchor.JointWithOffset -> joint == target
    is StagePropAnchor.FixedPoint -> false
}

internal fun DrawScope.drawTaperedCapsule(
    start: JointPoint,
    end: JointPoint,
    startRadius: Float,
    endRadius: Float,
    color: Color,
    reusablePath: Path,
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = hypot(dx, dy)
    if (dist < 0.01f) {
        drawCircle(color = color, radius = startRadius, center = Offset(start.x, start.y))
        return
    }
    val angle = atan2(dy.toDouble(), dx.toDouble())
    val cosAlpha = ((startRadius - endRadius) / dist).coerceIn(-0.99f, 0.99f).toDouble()
    val alpha = acos(cosAlpha)

    val topAngle = angle + alpha
    val bottomAngle = angle - alpha

    reusablePath.reset()
    reusablePath.moveTo(
        start.x + (cos(topAngle) * startRadius).toFloat(),
        start.y + (sin(topAngle) * startRadius).toFloat(),
    )
    reusablePath.lineTo(
        end.x + (cos(topAngle) * endRadius).toFloat(),
        end.y + (sin(topAngle) * endRadius).toFloat(),
    )
    reusablePath.lineTo(
        end.x + (cos(bottomAngle) * endRadius).toFloat(),
        end.y + (sin(bottomAngle) * endRadius).toFloat(),
    )
    reusablePath.lineTo(
        start.x + (cos(bottomAngle) * startRadius).toFloat(),
        start.y + (sin(bottomAngle) * startRadius).toFloat(),
    )
    reusablePath.close()

    drawPath(path = reusablePath, color = color)
    drawCircle(color = color, radius = startRadius, center = Offset(start.x, start.y))
    drawCircle(color = color, radius = endRadius, center = Offset(end.x, end.y))
}

internal fun palmContourColorFor(
    isActive: Boolean,
    isShadow: Boolean,
    palette: AppPalette,
): Color? = when {
    isShadow -> null
    isActive -> Color(0x5C5C2E1E)
    palette.isDark -> Color(0x661E2C2C)
    else -> Color(0x552E4040)
}

internal fun DrawScope.drawOptionOneHand(
    wrist: JointPoint,
    handTip: JointPoint,
    posture: HandPosture,
    wristRadius: Float,
    handLength: Float,
    palmSign: Float,
    fillColor: Color,
    contourCueColor: Color?,
    outlineBoost: Float,
    reusablePath: Path,
) {
    val dx = handTip.x - wrist.x
    val dy = handTip.y - wrist.y
    val dist = hypot(dx, dy)
    val angleDeg = if (dist > 0.01f) (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() else 0f
    val r = wristRadius.coerceAtLeast(1.6f)
    val length = handLength.coerceIn(5.4f, 9.2f)
    val s = when (posture) {
        HandPosture.OPEN_PALM_UP -> -palmSign
        else -> palmSign
    }

    translate(left = wrist.x, top = wrist.y) {
        rotate(degrees = angleDeg, pivot = Offset.Zero) {
            when (posture) {
                HandPosture.GRIP_FIST -> {
                    val fistLength = r * 2.25f + outlineBoost * 0.5f
                    val fistHalfH = r * 1.10f + outlineBoost * 0.5f
                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(-r * 0.65f, -fistHalfH),
                        size = Size(fistLength, fistHalfH * 2f),
                        cornerRadius = CornerRadius(fistHalfH * 0.82f, fistHalfH * 0.82f),
                    )
                    if (contourCueColor != null && outlineBoost <= 0.01f) {
                        drawLine(
                            color = contourCueColor,
                            start = Offset(r * 0.25f, s * r * 0.35f),
                            end = Offset(r * 1.15f, s * r * 0.35f),
                            strokeWidth = FistCreaseStroke.width,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                HandPosture.FLAT_SURFACE -> {
                    // Razor-flush flat underside matching exact wrist radius (zero wrist bump!)
                    val pad = outlineBoost * 0.5f
                    val flatY = s * (r + pad)
                    val topY = -s * (r + pad)
                    reusablePath.reset()
                    reusablePath.moveTo(-r * 0.55f, topY)
                    reusablePath.cubicTo(
                        length * 0.28f,
                        topY * 0.92f,
                        length * 0.72f,
                        -s * (r * 0.38f + pad),
                        length + pad,
                        s * (r * 0.22f),
                    )
                    reusablePath.cubicTo(
                        length + pad + 0.5f,
                        s * (r * 0.55f),
                        length * 0.96f,
                        flatY,
                        length * 0.80f,
                        flatY,
                    )
                    reusablePath.lineTo(-r * 0.55f, flatY)
                    reusablePath.cubicTo(
                        -r * 1.05f,
                        flatY * 0.78f,
                        -r * 1.05f,
                        topY * 0.78f,
                        -r * 0.55f,
                        topY,
                    )
                    reusablePath.close()
                    drawPath(path = reusablePath, color = fillColor)
                    if (contourCueColor != null && outlineBoost <= 0.01f) {
                        drawLine(
                            color = contourCueColor,
                            start = Offset(0.2f, s * r * 0.58f),
                            end = Offset(length * 0.74f, s * r * 0.58f),
                            strokeWidth = PalmContourStroke.width,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                HandPosture.PRAYER_PRESSED -> {
                    // Flush pressed vertical palms meeting cleanly along the centerline
                    val pad = outlineBoost * 0.5f
                    val innerY = s * (r * 0.14f + pad * 0.2f)
                    val outerY = -s * (r + pad)
                    reusablePath.reset()
                    reusablePath.moveTo(-r * 0.55f, outerY)
                    reusablePath.cubicTo(
                        length * 0.30f,
                        outerY * 0.92f,
                        length * 0.76f,
                        -s * (r * 0.52f + pad),
                        length + pad,
                        -s * (r * 0.10f),
                    )
                    reusablePath.cubicTo(
                        length + pad + 0.3f,
                        innerY,
                        length * 0.92f,
                        innerY,
                        length * 0.76f,
                        innerY,
                    )
                    reusablePath.lineTo(-r * 0.55f, innerY)
                    reusablePath.cubicTo(
                        -r * 1.0f,
                        innerY,
                        -r * 1.0f,
                        outerY * 0.75f,
                        -r * 0.55f,
                        outerY,
                    )
                    reusablePath.close()
                    drawPath(path = reusablePath, color = fillColor)
                    if (contourCueColor != null && outlineBoost <= 0.01f) {
                        drawLine(
                            color = contourCueColor,
                            start = Offset(-r * 0.2f, innerY),
                            end = Offset(length * 0.88f, innerY),
                            strokeWidth = 0.9f,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                HandPosture.AUTO,
                HandPosture.OPEN_PALM_DOWN,
                HandPosture.OPEN_PALM_UP,
                -> {
                    // Approved Option 1 · Flush-Step Thumb (subtle thumb tucked inside wrist baseline)
                    // + subtle palm-side contour line clearly distinguishing palm vs back of hand!
                    val pad = outlineBoost * 0.5f
                    val topR = r + pad
                    val palmR = r + pad
                    reusablePath.reset()
                    reusablePath.moveTo(-r * 0.65f, -s * topR * 0.94f)
                    reusablePath.cubicTo(
                        r * 0.45f,
                        -s * topR * 0.90f,
                        length * 0.62f,
                        -s * topR * 0.76f,
                        length * 0.95f + pad,
                        -s * topR * 0.44f,
                    )
                    reusablePath.cubicTo(
                        length + 0.55f + pad,
                        -s * topR * 0.28f,
                        length + 0.55f + pad,
                        s * palmR * 0.20f,
                        length * 0.92f + pad,
                        s * palmR * 0.32f,
                    )
                    reusablePath.cubicTo(
                        length * 0.74f,
                        s * palmR * 0.42f,
                        length * 0.56f,
                        s * palmR * 0.44f,
                        length * 0.48f,
                        s * palmR * 0.52f,
                    )
                    reusablePath.cubicTo(
                        length * 0.52f,
                        s * palmR * 0.78f,
                        length * 0.44f,
                        s * palmR * 0.98f,
                        length * 0.30f,
                        s * palmR * 0.99f,
                    )
                    reusablePath.lineTo(-r * 0.50f, s * palmR * 0.98f)
                    reusablePath.cubicTo(
                        -r * 1.05f,
                        s * palmR * 0.86f,
                        -r * 1.10f,
                        -s * topR * 0.52f,
                        -r * 0.65f,
                        -s * topR * 0.94f,
                    )
                    reusablePath.close()
                    drawPath(path = reusablePath, color = fillColor)

                    if (contourCueColor != null && outlineBoost <= 0.01f) {
                        reusablePath.reset()
                        reusablePath.moveTo(0.2f, s * r * 0.55f)
                        reusablePath.quadraticTo(
                            length * 0.28f,
                            s * r * 0.61f,
                            length * 0.47f,
                            s * r * 0.49f,
                        )
                        reusablePath.quadraticTo(
                            length * 0.68f,
                            s * r * 0.30f,
                            length * 0.84f,
                            s * r * 0.19f,
                        )
                        drawPath(path = reusablePath, color = contourCueColor, style = PalmContourStroke)
                    }
                }
            }
        }
    }
}
