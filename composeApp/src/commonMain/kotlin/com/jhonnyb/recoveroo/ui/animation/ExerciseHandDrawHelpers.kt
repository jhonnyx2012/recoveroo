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
private const val FLOOR_CONTACT_THRESHOLD = 6.0f
private const val FLOOR_CONTACT_START_Y_OFFSET = 3.5f
private const val MIN_FLOOR_MORPH_LIFT_SPAN = 24.0f
private const val FLOOR_MORPH_TRAVEL_RATIO = 0.65f
private const val WALL_CONTACT_X_THRESHOLD = 126.0f
private const val WALL_MORPH_PULL_SPAN = 10.0f
internal const val PROFILE_HAND_LENGTH = 8.6f

internal fun deriveDefaultHandTip(
    elbow: JointPoint,
    wrist: JointPoint,
    length: Float = PROFILE_HAND_LENGTH,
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

private fun StageSurface.hasProfileFloorBaseline(): Boolean =
    this != StageSurface.NONE &&
        this != StageSurface.PERSPECTIVE_MAT &&
        this != StageSurface.ISOMETRIC_CORNER_MAT &&
        this != StageSurface.OVERHEAD_MAT

internal fun resolveProfileHandPosture(
    spec: ExerciseAnimationSpec,
    isNear: Boolean,
    isLimbSwapped: Boolean = false,
): HandPosture {
    val originalIsNear = if (isLimbSwapped) !isNear else isNear
    val explicit = if (originalIsNear) spec.nearHandPosture else spec.farHandPosture
    if (explicit != HandPosture.AUTO) return explicit

    val targetJoint = if (originalIsNear) StageAnchorJoint.NEAR_WRIST else StageAnchorJoint.FAR_WRIST
    if (isJointHoldingProp(spec.equipmentProps, targetJoint, isNear = originalIsNear)) {
        return HandPosture.GRIP_FIST
    }

    val restWrist = if (originalIsNear) spec.restPose.nearWrist else spec.restPose.farWrist
    val peakWrist = if (originalIsNear) spec.peakPose.nearWrist else spec.peakPose.farWrist
    val matBaseline = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    if (spec.stageSurface.hasProfileFloorBaseline() &&
        restWrist.y >= matBaseline - FLOOR_CONTACT_THRESHOLD &&
        peakWrist.y >= matBaseline - FLOOR_CONTACT_THRESHOLD
    ) {
        return HandPosture.FLAT_SURFACE
    }
    if (spec.stageSurface == StageSurface.WALL_LEFT &&
        restWrist.x <= WALL_CONTACT_X_THRESHOLD &&
        peakWrist.x <= WALL_CONTACT_X_THRESHOLD
    ) {
        return HandPosture.FLAT_SURFACE
    }
    if (isSupineProfilePose(spec.restPose) && isSupineProfilePose(spec.peakPose)) {
        return HandPosture.OPEN_PALM_UP
    }
    return HandPosture.OPEN_PALM_DOWN
}

private fun isSupineProfilePose(pose: BodyPose): Boolean =
    abs(pose.shoulder.y - pose.hip.y) < 22f &&
        (pose.nearKnee.y < pose.hip.y - 8f || pose.nearFoot.y < pose.nearAnkle.y - 4f) &&
        pose.head.y <= pose.shoulder.y + 8f

internal fun resolveProfileFlatBlend(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    isNear: Boolean,
    posture: HandPosture,
    isLimbSwapped: Boolean = false,
): Float {
    if (posture == HandPosture.FLAT_SURFACE) return 1f
    if (posture == HandPosture.GRIP_FIST ||
        posture == HandPosture.PALM_UP_CUPPED_FIST ||
        posture == HandPosture.PRAYER_PRESSED ||
        posture == HandPosture.WRAP_GRIP
    ) {
        return 0f
    }
    val originalIsNear = if (isLimbSwapped) !isNear else isNear
    val explicit = if (originalIsNear) spec.nearHandPosture else spec.farHandPosture
    if (explicit != HandPosture.AUTO) return 0f

    val wrist = if (isNear) pose.nearWrist else pose.farWrist
    val restWrist = if (originalIsNear) spec.restPose.nearWrist else spec.restPose.farWrist
    val peakWrist = if (originalIsNear) spec.peakPose.nearWrist else spec.peakPose.farWrist
    val matBaseline = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
    val touchesFloorInCycle = spec.stageSurface.hasProfileFloorBaseline() &&
        (restWrist.y >= matBaseline - FLOOR_CONTACT_THRESHOLD || peakWrist.y >= matBaseline - FLOOR_CONTACT_THRESHOLD)
    if (touchesFloorInCycle) {
        val liftSpan = (abs(restWrist.y - peakWrist.y) * FLOOR_MORPH_TRAVEL_RATIO).coerceAtLeast(MIN_FLOOR_MORPH_LIFT_SPAN)
        val contactY = matBaseline - FLOOR_CONTACT_START_Y_OFFSET
        return ((wrist.y - (contactY - liftSpan)) / liftSpan).coerceIn(0f, 1f)
    }
    val touchesWallInCycle = spec.stageSurface == StageSurface.WALL_LEFT &&
        (restWrist.x <= WALL_CONTACT_X_THRESHOLD || peakWrist.x <= WALL_CONTACT_X_THRESHOLD)
    if (touchesWallInCycle) {
        return (((WALL_CONTACT_X_THRESHOLD + 4f) - wrist.x) / WALL_MORPH_PULL_SPAN).coerceIn(0f, 1f)
    }
    return 0f
}

internal fun resolveProfileHandTip(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    isNear: Boolean,
    posture: HandPosture,
    flatBlend: Float,
    handLength: Float = PROFILE_HAND_LENGTH,
): JointPoint {
    val explicitTip = if (isNear) pose.nearHand else pose.farHand
    if (explicitTip != null) return explicitTip

    val elbow = if (isNear) pose.nearElbow else pose.farElbow
    val wrist = if (isNear) pose.nearWrist else pose.farWrist
    val defaultTip = deriveDefaultHandTip(elbow = elbow, wrist = wrist, length = handLength)
    if (posture != HandPosture.FLAT_SURFACE && flatBlend <= 0.02f) {
        return defaultTip
    }

    val contactY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - FLOOR_CONTACT_START_Y_OFFSET
    val surfaceTip = when {
        spec.stageSurface == StageSurface.WALL_LEFT && wrist.x <= WALL_CONTACT_X_THRESHOLD + 4f -> {
            JointPoint(wrist.x, wrist.y - handLength)
        }

        spec.stageSurface.hasProfileFloorBaseline() && (posture == HandPosture.FLAT_SURFACE || flatBlend > 0.02f) -> {
            val isFloorLyingSupine = pose.shoulder.y >= ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 26f &&
                isSupineProfilePose(spec.restPose) &&
                isSupineProfilePose(spec.peakPose)
            val dirX = when {
                wrist.x < pose.hip.x - 12f && pose.shoulder.y < pose.hip.y - 16f -> -1f
                isFloorLyingSupine -> if (pose.hip.x >= pose.shoulder.x) 1f else -1f
                else -> if (pose.head.x >= pose.hip.x) 1f else -1f
            }
            JointPoint(wrist.x + dirX * handLength, wrist.y)
        }

        else -> defaultTip
    }
    val floorProximityBlend = ((wrist.y - (contactY - MIN_FLOOR_MORPH_LIFT_SPAN)) / MIN_FLOOR_MORPH_LIFT_SPAN)
        .coerceIn(0f, 1f)
    val blend = when {
        posture == HandPosture.FLAT_SURFACE -> 1f
        spec.stageSurface == StageSurface.WALL_LEFT && wrist.x <= WALL_CONTACT_X_THRESHOLD + 4f -> flatBlend.coerceIn(0f, 1f)
        else -> minOf(flatBlend.coerceIn(0f, 1f), floorProximityBlend)
    }
    if (blend >= 0.999f) return surfaceTip
    if (blend <= 0.001f) return defaultTip
    val defaultAngle = atan2((defaultTip.y - wrist.y).toDouble(), (defaultTip.x - wrist.x).toDouble())
    val surfaceAngle = atan2((surfaceTip.y - wrist.y).toDouble(), (surfaceTip.x - wrist.x).toDouble())
    var deltaAngle = surfaceAngle - defaultAngle
    while (deltaAngle > PI) deltaAngle -= 2.0 * PI
    while (deltaAngle < -PI) deltaAngle += 2.0 * PI
    val blendedAngle = defaultAngle + deltaAngle * blend
    return JointPoint(
        x = wrist.x + (cos(blendedAngle) * handLength).toFloat(),
        y = wrist.y + (sin(blendedAngle) * handLength).toFloat(),
    )
}

internal fun resolveProfilePalmSign(
    handDx: Float,
    handDy: Float,
    posture: HandPosture,
    stageSurface: StageSurface,
    wrist: JointPoint,
): Float {
    if (posture == HandPosture.FLAT_SURFACE &&
        stageSurface == StageSurface.WALL_LEFT &&
        wrist.x <= WALL_CONTACT_X_THRESHOLD + 4f &&
        abs(handDy) > abs(handDx)
    ) {
        // Pointing UP along WALL_LEFT (angle = -90deg): local -y faces LEFT (-x) into the wall.
        return if (handDy < 0f) -1f else 1f
    }
    return if (handDx < -0.5f) -1f else 1f
}

internal fun resolveFrontalHandPosture(
    spec: ExerciseAnimationSpec,
    isLeft: Boolean,
    isLimbSwapped: Boolean = false,
): HandPosture {
    val frontalRig = spec.frontalRig
    val originalIsLeft = if (isLimbSwapped) !isLeft else isLeft
    val explicit = if (originalIsLeft) frontalRig?.leftHandPosture else frontalRig?.rightHandPosture
    if (explicit != null && explicit != HandPosture.AUTO) return explicit

    val targetJoint = if (originalIsLeft) StageAnchorJoint.FAR_WRIST else StageAnchorJoint.NEAR_WRIST
    if (isJointHoldingProp(spec.equipmentProps, targetJoint, isNear = !originalIsLeft)) {
        return HandPosture.GRIP_FIST
    }

    if (frontalRig != null && spec.stageSurface != StageSurface.NONE && spec.stageSurface != StageSurface.OVERHEAD_MAT) {
        val restWrist = if (originalIsLeft) frontalRig.restPose.leftWrist else frontalRig.restPose.rightWrist
        val peakWrist = if (originalIsLeft) frontalRig.peakPose.leftWrist else frontalRig.peakPose.rightWrist
        val matBaseline = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
        if (restWrist.y >= matBaseline - FLOOR_CONTACT_THRESHOLD &&
            peakWrist.y >= matBaseline - FLOOR_CONTACT_THRESHOLD
        ) {
            return HandPosture.FLAT_SURFACE
        }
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
    flatBlend: Float = if (posture == HandPosture.FLAT_SURFACE) 1f else 0f,
) {
    val dx = handTip.x - wrist.x
    val dy = handTip.y - wrist.y
    val dist = hypot(dx, dy)
    val angleDeg = if (dist > 0.01f) (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() else 0f
    val r = wristRadius.coerceAtLeast(1.6f)
    val length = handLength.coerceIn(5.4f, 9.6f)
    val s = when (posture) {
        HandPosture.OPEN_PALM_UP -> -palmSign
        else -> palmSign
    }

    translate(left = wrist.x, top = wrist.y) {
        rotate(degrees = angleDeg, pivot = Offset.Zero) {
            when (posture) {
                HandPosture.GRIP_FIST -> {
                    val fistLength = r * 2.25f + outlineBoost * 0.55f
                    val fistHalfH = r * 1.10f + outlineBoost * 0.55f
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

                HandPosture.PALM_UP_CUPPED_FIST -> {
                    val pad = outlineBoost * 0.50f
                    val wr = r + pad
                    reusablePath.reset()
                    reusablePath.moveTo(0f, wr)
                    reusablePath.cubicTo(
                        2.6f,
                        wr + 0.15f,
                        5.4f,
                        wr + 0.15f,
                        7.6f,
                        1.8f + pad,
                    )
                    reusablePath.cubicTo(
                        9.4f,
                        0.8f + pad,
                        9.8f,
                        -1.2f - pad,
                        8.6f,
                        -3.2f - pad,
                    )
                    reusablePath.cubicTo(
                        7.5f,
                        -4.6f - pad,
                        5.2f,
                        -4.9f - pad,
                        3.6f,
                        -3.9f - pad,
                    )
                    reusablePath.cubicTo(
                        2.3f,
                        -3.1f - pad,
                        1.4f,
                        -wr - 0.1f,
                        0f,
                        -wr,
                    )
                    reusablePath.cubicTo(
                        -wr * 0.95f,
                        -wr * 0.72f,
                        -wr * 0.95f,
                        wr * 0.72f,
                        0f,
                        wr,
                    )
                    reusablePath.close()
                    drawPath(path = reusablePath, color = fillColor)
                    if (contourCueColor != null && outlineBoost <= 0.01f) {
                        reusablePath.reset()
                        reusablePath.moveTo(4.0f, -3.2f)
                        reusablePath.quadraticTo(6.4f, -3.5f, 7.9f, -1.8f)
                        drawPath(path = reusablePath, color = contourCueColor, style = PalmContourStroke)
                        reusablePath.reset()
                        reusablePath.moveTo(4.4f, -1.6f)
                        reusablePath.quadraticTo(6.8f, -1.8f, 8.2f, -0.2f)
                        drawPath(path = reusablePath, color = contourCueColor, style = PalmContourStroke)
                        reusablePath.reset()
                        reusablePath.moveTo(4.6f, 0.0f)
                        reusablePath.quadraticTo(6.6f, -0.1f, 7.6f, 1.1f)
                        drawPath(path = reusablePath, color = contourCueColor, style = PalmContourStroke)
                    }
                }

                HandPosture.WRAP_GRIP -> {
                    // Cupped helping hand wrapping cleanly over a crossed arm (Cross-Body Shoulder Stretch)
                    val pad = outlineBoost * 0.58f
                    val wrapLen = (r * 2.95f).coerceAtLeast(5.8f) + pad
                    val halfH = r * 1.25f + pad
                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(-r * 0.65f, -halfH),
                        size = Size(wrapLen, halfH * 2f),
                        cornerRadius = CornerRadius(halfH * 0.88f, halfH * 0.88f),
                    )
                    if (contourCueColor != null && outlineBoost <= 0.01f) {
                        drawLine(
                            color = contourCueColor,
                            start = Offset(wrapLen * 0.38f, -halfH * 0.42f),
                            end = Offset(wrapLen * 0.80f, -halfH * 0.42f),
                            strokeWidth = FistCreaseStroke.width,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = contourCueColor,
                            start = Offset(wrapLen * 0.42f, 0f),
                            end = Offset(wrapLen * 0.84f, 0f),
                            strokeWidth = FistCreaseStroke.width,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = contourCueColor,
                            start = Offset(wrapLen * 0.38f, halfH * 0.42f),
                            end = Offset(wrapLen * 0.80f, halfH * 0.42f),
                            strokeWidth = FistCreaseStroke.width,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                HandPosture.PRAYER_PRESSED -> {
                    val pad = outlineBoost * 0.55f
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

                HandPosture.FLAT_SURFACE,
                HandPosture.AUTO,
                HandPosture.OPEN_PALM_DOWN,
                HandPosture.OPEN_PALM_UP,
                -> {
                    // Continuous Bezier morph between untouched Option 1 open hand (f = 0)
                    // and settled smooth flat-bottomed surface wedge (f = 1) at constant hand length.
                    val f = if (posture == HandPosture.FLAT_SURFACE) 1f else flatBlend.coerceIn(0f, 1f)
                    val pad = outlineBoost * 0.60f
                    val bigR = r + pad
                    val tipR = r * 0.48f + pad
                    val flatY = s * bigR
                    val topY = -s * bigR
                    val tipTopY = flatY - s * (tipR * 2f)

                    val m0x = lerpFloat(-r * 0.65f, 0f, f)
                    val m0y = lerpFloat(-s * bigR * 0.94f, topY, f)
                    reusablePath.reset()
                    reusablePath.moveTo(m0x, m0y)
                    reusablePath.cubicTo(
                        lerpFloat(r * 0.45f, length * 0.36f, f),
                        lerpFloat(-s * bigR * 0.90f, topY * 0.94f, f),
                        lerpFloat(length * 0.62f, length * 0.68f, f),
                        lerpFloat(-s * bigR * 0.76f, tipTopY * 1.15f - s * 0.4f, f),
                        lerpFloat(length * 0.95f + pad, length - tipR * 0.15f, f),
                        lerpFloat(-s * bigR * 0.44f, tipTopY, f),
                    )
                    reusablePath.cubicTo(
                        lerpFloat(length + 0.55f + pad, length + tipR * 0.95f, f),
                        lerpFloat(-s * bigR * 0.28f, tipTopY, f),
                        lerpFloat(length + 0.55f + pad, length + tipR * 0.95f, f),
                        lerpFloat(s * bigR * 0.20f, flatY, f),
                        lerpFloat(length * 0.92f + pad, length - tipR * 0.15f, f),
                        lerpFloat(s * bigR * 0.32f, flatY, f),
                    )
                    reusablePath.cubicTo(
                        lerpFloat(length * 0.74f, length * 0.72f, f),
                        lerpFloat(s * bigR * 0.42f, flatY, f),
                        lerpFloat(length * 0.56f, length * 0.54f, f),
                        lerpFloat(s * bigR * 0.44f, flatY, f),
                        lerpFloat(length * 0.48f, length * 0.48f, f),
                        lerpFloat(s * bigR * 0.52f, flatY, f),
                    )
                    reusablePath.cubicTo(
                        lerpFloat(length * 0.52f, length * 0.42f, f),
                        lerpFloat(s * bigR * 0.78f, flatY, f),
                        lerpFloat(length * 0.44f, length * 0.36f, f),
                        lerpFloat(s * bigR * 0.98f, flatY, f),
                        lerpFloat(length * 0.30f, length * 0.30f, f),
                        lerpFloat(s * bigR * 0.99f, flatY, f),
                    )
                    reusablePath.lineTo(
                        lerpFloat(-r * 0.50f, 0f, f),
                        lerpFloat(s * bigR * 0.98f, flatY, f),
                    )
                    reusablePath.cubicTo(
                        lerpFloat(-r * 1.05f, -bigR * 0.92f, f),
                        lerpFloat(s * bigR * 0.86f, flatY * 0.72f, f),
                        lerpFloat(-r * 1.10f, -bigR * 0.92f, f),
                        lerpFloat(-s * bigR * 0.52f, topY * 0.72f, f),
                        m0x,
                        m0y,
                    )
                    reusablePath.close()
                    drawPath(path = reusablePath, color = fillColor)

                    if (contourCueColor != null && outlineBoost <= 0.01f && f < 0.95f) {
                        val fadedCue = contourCueColor.copy(alpha = contourCueColor.alpha * (1f - f))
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
                        drawPath(path = reusablePath, color = fadedCue, style = PalmContourStroke)
                    }
                }
            }
        }
    }
}

private fun lerpFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction
