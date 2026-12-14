package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import com.jhonnyb.recoveroo.domain.model.EvaluatedFrontalFrame
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.HandPosture
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private const val FRONTAL_HEAD_RADIUS = 9.5f
private const val FRONTAL_OUTLINE_BOOST = 1.25f
private const val FRONTAL_SHADOW_OFFSET_X = 1.6f
private const val FRONTAL_SHADOW_OFFSET_Y = 2.2f
private const val FRONTAL_UPPER_ARM_WIDTH = 5.8f
private const val FRONTAL_FOREARM_ELBOW_RADIUS = 2.82f
private const val FRONTAL_FOREARM_WRIST_RADIUS = 1.95f
private const val FRONTAL_HAND_LENGTH = 6.5f

private val FrontalTorsoJoinStroke = Stroke(
    width = 1.5f,
    join = StrokeJoin.Round,
    cap = StrokeCap.Round,
)
private val HorizontalTorsoJoinStroke = Stroke(
    width = 3.2f,
    join = StrokeJoin.Round,
    cap = StrokeCap.Round,
)
private val FrontalHeadMeridianStroke = Stroke(width = 1.4f, cap = StrokeCap.Round)

internal val frontalStandingBasePose: FrontalBodyPose = FrontalBodyPose(
    head = JointPoint(160f, 34.5f),
    neckBase = JointPoint(160f, 50.5f),
    leftShoulder = JointPoint(148.4f, 57.5f),
    rightShoulder = JointPoint(171.6f, 57.5f),
    leftElbow = JointPoint(146.4f, 79.5f),
    leftWrist = JointPoint(146.0f, 99.0f),
    rightElbow = JointPoint(173.6f, 79.5f),
    rightWrist = JointPoint(174.0f, 99.0f),
    leftHip = JointPoint(154.2f, 95.5f),
    rightHip = JointPoint(165.8f, 95.5f),
    leftKnee = JointPoint(153.8f, 125.0f),
    leftAnkle = JointPoint(154.2f, 153.5f),
    leftFoot = JointPoint(148.0f, 155.5f),
    rightKnee = JointPoint(166.2f, 125.0f),
    rightAnkle = JointPoint(165.8f, 153.5f),
    rightFoot = JointPoint(172.0f, 155.5f),
)

internal val frontalSeatedBasePose: FrontalBodyPose = FrontalBodyPose(
    head = JointPoint(160f, 46.5f),
    neckBase = JointPoint(160f, 61.0f),
    leftShoulder = JointPoint(148.4f, 67.5f),
    rightShoulder = JointPoint(171.6f, 67.5f),
    leftElbow = JointPoint(145.6f, 89.0f),
    leftWrist = JointPoint(148.0f, 108.5f),
    rightElbow = JointPoint(174.4f, 89.0f),
    rightWrist = JointPoint(172.0f, 108.5f),
    leftHip = JointPoint(154.0f, 107.5f),
    rightHip = JointPoint(166.0f, 107.5f),
    leftKnee = JointPoint(152.5f, 122.0f),
    leftAnkle = JointPoint(152.5f, 152.5f),
    leftFoot = JointPoint(146.5f, 155.0f),
    rightKnee = JointPoint(167.5f, 122.0f),
    rightAnkle = JointPoint(167.5f, 152.5f),
    rightFoot = JointPoint(173.5f, 155.0f),
)

internal fun DrawScope.drawFrontalFigure(
    spec: ExerciseAnimationSpec,
    frame: EvaluatedFrontalFrame,
    reusablePath: Path,
    palette: AppPalette,
) {
    val pose = frame.pose
    var minShadowX = min(
        min(pose.leftAnkle.x, pose.rightAnkle.x),
        min(pose.leftHip.x, pose.rightHip.x),
    )
    var maxShadowX = max(
        max(pose.leftAnkle.x, pose.rightAnkle.x),
        max(pose.leftHip.x, pose.rightHip.x),
    )
    if (pose.rightElbow.y > ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 22f) {
        minShadowX = min(minShadowX, min(pose.rightElbow.x, pose.rightWrist.x))
        maxShadowX = max(maxShadowX, max(pose.rightElbow.x, pose.rightWrist.x))
    }
    if (pose.leftElbow.y > ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 22f) {
        minShadowX = min(minShadowX, min(pose.leftElbow.x, pose.leftWrist.x))
        maxShadowX = max(maxShadowX, max(pose.leftElbow.x, pose.leftWrist.x))
    }
    val shadowCenterX = (minShadowX + maxShadowX) * 0.5f
    val shadowRadiusX = ((maxShadowX - minShadowX) * 0.5f + 13f).coerceAtLeast(19f)
    drawOval(
        color = palette.figureShadow,
        topLeft = Offset(shadowCenterX - shadowRadiusX, ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 2.4f),
        size = Size(shadowRadiusX * 2f, 6.4f),
    )

    translate(left = FRONTAL_SHADOW_OFFSET_X, top = FRONTAL_SHADOW_OFFSET_Y) {
        drawFrontalBodyPass(
            spec = spec,
            pose = pose,
            activeBodyParts = frame.activeBodyParts,
            isShadow = true,
            reusablePath = reusablePath,
            palette = palette,
        )
    }

    drawFrontalBodyPass(
        spec = spec,
        pose = pose,
        activeBodyParts = frame.activeBodyParts,
        isShadow = false,
        reusablePath = reusablePath,
        palette = palette,
    )
}

private fun DrawScope.drawFrontalBodyPass(
    spec: ExerciseAnimationSpec,
    pose: FrontalBodyPose,
    activeBodyParts: Set<FrontalBodyPart>,
    isShadow: Boolean,
    reusablePath: Path,
    palette: AppPalette,
) {
    val softMutedArmColor = lerp(palette.figureBody, palette.figureBack, 0.28f)
    val partShadowColor = palette.figureShadow.copy(alpha = 0.22f)

    fun colorFor(part: FrontalBodyPart, isRecessed: Boolean = false, isSoftRecessed: Boolean = false): Color = when {
        isShadow -> palette.figureShadow
        part in activeBodyParts -> palette.secondary
        isRecessed -> palette.figureBack
        isSoftRecessed -> softMutedArmColor
        else -> palette.figureBody
    }

    val isHorizontalSideLying = abs(pose.leftShoulder.x - pose.leftHip.x) >
        abs(pose.leftShoulder.y - pose.leftHip.y)
    val forceArmsBehind = spec.frontalRig?.armsBehindTorso == true
    val leftHandPosture = resolveFrontalHandPosture(spec, pose, isLeft = true)
    val rightHandPosture = resolveFrontalHandPosture(spec, pose, isLeft = false)

    // 1. Legs cleanly inside pelvis
    val rightThighColor = colorFor(FrontalBodyPart.RIGHT_THIGH, isRecessed = isHorizontalSideLying)
    val rightShinColor = colorFor(FrontalBodyPart.RIGHT_SHIN, isRecessed = isHorizontalSideLying)
    drawFrontalLegChain(
        hip = pose.rightHip,
        knee = pose.rightKnee,
        ankle = pose.rightAnkle,
        foot = pose.rightFoot,
        thighColor = rightThighColor,
        shinColor = rightShinColor,
        outlineColor = null,
        reusablePath = reusablePath,
    )

    val leftThighColor = colorFor(FrontalBodyPart.LEFT_THIGH)
    val leftShinColor = colorFor(FrontalBodyPart.LEFT_SHIN)
    drawFrontalLegChain(
        hip = pose.leftHip,
        knee = pose.leftKnee,
        ankle = pose.leftAnkle,
        foot = pose.leftFoot,
        thighColor = leftThighColor,
        shinColor = leftShinColor,
        outlineColor = if (!isShadow && isHorizontalSideLying) palette.figureOutline else null,
        reusablePath = reusablePath,
    )

    // Determine arm depth layering:
    // - Option 2B upright/seated: resting/overhead arms tuck cleanly BEHIND the torso in a subtle
    //   muted shade; arms crossing over the torso or reaching onto the head automatically draw IN FRONT!
    // - Horizontal side-lying: bottom arm behind torso, top arm in front.
    val leftArmInFront: Boolean
    val rightArmInFront: Boolean
    if (isHorizontalSideLying) {
        leftArmInFront = true
        rightArmInFront = false
    } else if (forceArmsBehind) {
        leftArmInFront = false
        rightArmInFront = false
    } else {
        leftArmInFront = shouldLayerUprightArmInFront(
            pose = pose,
            wrist = pose.leftWrist,
            isLeft = true,
            pinWorkingHandToCrown = spec.frontalRig?.pinWorkingHandToHeadCrown == true,
        )
        rightArmInFront = shouldLayerUprightArmInFront(
            pose = pose,
            wrist = pose.rightWrist,
            isLeft = false,
            pinWorkingHandToCrown = spec.frontalRig?.pinWorkingHandToHeadCrown == true,
        )
    }

    // 2. Back-layered arms (recessed behind torso — Option 2B)
    if (!leftArmInFront) {
        val leftColor = colorFor(
            part = FrontalBodyPart.LEFT_ARM,
            isRecessed = forceArmsBehind,
            isSoftRecessed = !forceArmsBehind,
        )
        drawFrontalArmChain(
            shoulder = pose.leftShoulder,
            elbow = pose.leftElbow,
            wrist = pose.leftWrist,
            hand = pose.leftHand,
            posture = leftHandPosture,
            palmSign = -1f,
            fillColor = leftColor,
            outlineColor = null,
            contourCueColor = palmContourColorFor(FrontalBodyPart.LEFT_ARM in activeBodyParts, isShadow, palette),
            isHorizontalSideLying = isHorizontalSideLying,
            reusablePath = reusablePath,
        )
    }
    if (!rightArmInFront) {
        val rightColor = colorFor(
            part = FrontalBodyPart.RIGHT_ARM,
            isRecessed = isHorizontalSideLying || forceArmsBehind,
            isSoftRecessed = !isHorizontalSideLying && !forceArmsBehind,
        )
        drawFrontalArmChain(
            shoulder = pose.rightShoulder,
            elbow = pose.rightElbow,
            wrist = pose.rightWrist,
            hand = pose.rightHand,
            posture = rightHandPosture,
            palmSign = 1f,
            fillColor = rightColor,
            outlineColor = null,
            contourCueColor = palmContourColorFor(FrontalBodyPart.RIGHT_ARM in activeBodyParts, isShadow, palette),
            isHorizontalSideLying = isHorizontalSideLying,
            reusablePath = reusablePath,
        )
    }

    // 3. Soft torso-edge cast shadow onto recessed arms + Option 2B balanced athletic torso
    if (isHorizontalSideLying) {
        drawHorizontalSideLyingTorso(
            pose = pose,
            fillColor = colorFor(FrontalBodyPart.TORSO),
            reusablePath = reusablePath,
        )
    } else {
        if (!isShadow) {
            translate(left = 0.7f, top = 0.8f) {
                drawBalancedUprightTorso(
                    pose = pose,
                    fillColor = partShadowColor,
                    isShadowOverlay = true,
                    reusablePath = reusablePath,
                )
            }
        }
        drawBalancedUprightTorso(
            pose = pose,
            fillColor = colorFor(FrontalBodyPart.TORSO),
            isShadowOverlay = false,
            reusablePath = reusablePath,
        )
    }

    // 4. Neck + chin cast shadow onto neck + proportional head
    val neckColor = colorFor(FrontalBodyPart.HEAD_NECK)
    drawFrontalSegment(
        start = pose.neckBase,
        end = pose.head,
        strokeWidth = 6.6f,
        color = neckColor,
    )
    if (!isShadow) {
        val neckDx = pose.neckBase.x - pose.head.x
        val neckDy = pose.neckBase.y - pose.head.y
        val neckLen = hypot(neckDx, neckDy).coerceAtLeast(1f)
        val chinShadowX = pose.head.x + (neckDx / neckLen) * (FRONTAL_HEAD_RADIUS + 0.3f) + 0.5f
        val chinShadowY = pose.head.y + (neckDy / neckLen) * (FRONTAL_HEAD_RADIUS + 0.3f)
        drawOval(
            color = partShadowColor,
            topLeft = Offset(chinShadowX - 3.9f, chinShadowY - 2.2f),
            size = Size(7.8f, 4.4f),
        )
    }
    drawCircle(
        color = neckColor,
        radius = FRONTAL_HEAD_RADIUS,
        center = Offset(pose.head.x, pose.head.y),
    )
    if (!isShadow && abs(pose.headTurnOffset) > 0.06f) {
        drawHeadMeridianCue(
            pose = pose,
            reusablePath = reusablePath,
            color = palette.canvas.copy(alpha = 0.58f),
        )
    }

    // 5. Foreground arms (crossing over torso, reaching onto head, or top arm in horizontal side-lying)
    val armOutlineColor = if (isShadow) null else palette.figureOutline
    if (leftArmInFront) {
        if (!isShadow) {
            translate(left = 1.2f, top = 1.9f) {
                drawFrontalArmChain(
                    shoulder = pose.leftShoulder,
                    elbow = pose.leftElbow,
                    wrist = pose.leftWrist,
                    hand = pose.leftHand,
                    posture = leftHandPosture,
                    palmSign = if (isHorizontalSideLying) 1f else -1f,
                    fillColor = partShadowColor,
                    outlineColor = null,
                    contourCueColor = null,
                    isHorizontalSideLying = isHorizontalSideLying,
                    reusablePath = reusablePath,
                )
            }
        }
        drawFrontalArmChain(
            shoulder = pose.leftShoulder,
            elbow = pose.leftElbow,
            wrist = pose.leftWrist,
            hand = pose.leftHand,
            posture = leftHandPosture,
            palmSign = if (isHorizontalSideLying) 1f else -1f,
            fillColor = colorFor(FrontalBodyPart.LEFT_ARM),
            outlineColor = armOutlineColor,
            contourCueColor = palmContourColorFor(FrontalBodyPart.LEFT_ARM in activeBodyParts, isShadow, palette),
            isHorizontalSideLying = isHorizontalSideLying,
            reusablePath = reusablePath,
        )
    }
    if (rightArmInFront) {
        if (!isShadow) {
            translate(left = 1.2f, top = 1.9f) {
                drawFrontalArmChain(
                    shoulder = pose.rightShoulder,
                    elbow = pose.rightElbow,
                    wrist = pose.rightWrist,
                    hand = pose.rightHand,
                    posture = rightHandPosture,
                    palmSign = 1f,
                    fillColor = partShadowColor,
                    outlineColor = null,
                    contourCueColor = null,
                    isHorizontalSideLying = isHorizontalSideLying,
                    reusablePath = reusablePath,
                )
            }
        }
        drawFrontalArmChain(
            shoulder = pose.rightShoulder,
            elbow = pose.rightElbow,
            wrist = pose.rightWrist,
            hand = pose.rightHand,
            posture = rightHandPosture,
            palmSign = 1f,
            fillColor = colorFor(FrontalBodyPart.RIGHT_ARM),
            outlineColor = armOutlineColor,
            contourCueColor = palmContourColorFor(FrontalBodyPart.RIGHT_ARM in activeBodyParts, isShadow, palette),
            isHorizontalSideLying = isHorizontalSideLying,
            reusablePath = reusablePath,
        )
    }
}

private fun shouldLayerUprightArmInFront(
    pose: FrontalBodyPose,
    wrist: JointPoint,
    isLeft: Boolean,
    pinWorkingHandToCrown: Boolean,
): Boolean {
    val torsoMinX = min(pose.leftShoulder.x, pose.rightShoulder.x) + 2.5f
    val torsoMaxX = max(pose.leftShoulder.x, pose.rightShoulder.x) - 2.5f
    val torsoTopY = min(pose.leftShoulder.y, pose.rightShoulder.y) - 4f
    val torsoBotY = max(pose.leftHip.y, pose.rightHip.y) + 8f
    val crossesTorso = wrist.x in torsoMinX..torsoMaxX && wrist.y in torsoTopY..torsoBotY
    if (crossesTorso) return true
    if (pinWorkingHandToCrown && wrist.y < pose.neckBase.y + 4f) {
        return true
    }
    // Keep external-rotation forearm sweeping smoothly in front when elbow is tucked at waist
    val elbow = if (isLeft) pose.leftElbow else pose.rightElbow
    val shoulder = if (isLeft) pose.leftShoulder else pose.rightShoulder
    val tuckedAtRibs = abs(elbow.x - shoulder.x) < 6f && elbow.y > shoulder.y + 14f && abs(wrist.y - elbow.y) < 10f
    return tuckedAtRibs
}

private fun DrawScope.drawFrontalLegChain(
    hip: JointPoint,
    knee: JointPoint,
    ankle: JointPoint,
    foot: JointPoint,
    thighColor: Color,
    shinColor: Color,
    outlineColor: Color?,
    reusablePath: Path,
) {
    if (outlineColor != null) {
        drawFrontalSegment(hip, knee, 7.8f + FRONTAL_OUTLINE_BOOST, outlineColor)
        drawFrontalSegment(knee, ankle, 6.8f + FRONTAL_OUTLINE_BOOST, outlineColor)
        drawBalancedAnatomicalFoot(
            ankle = ankle,
            rawFoot = foot,
            heelRadius = 3.2f + FRONTAL_OUTLINE_BOOST * 0.5f,
            toeRadius = 1.75f + FRONTAL_OUTLINE_BOOST * 0.5f,
            color = outlineColor,
            reusablePath = reusablePath,
        )
    }
    drawFrontalSegment(hip, knee, 7.8f, thighColor)
    drawFrontalSegment(knee, ankle, 6.8f, shinColor)
    drawBalancedAnatomicalFoot(
        ankle = ankle,
        rawFoot = foot,
        heelRadius = 3.2f,
        toeRadius = 1.75f,
        color = shinColor,
        reusablePath = reusablePath,
    )
}

private fun DrawScope.drawFrontalArmChain(
    shoulder: JointPoint,
    elbow: JointPoint,
    wrist: JointPoint,
    hand: JointPoint?,
    posture: HandPosture,
    palmSign: Float,
    fillColor: Color,
    outlineColor: Color?,
    contourCueColor: Color?,
    isHorizontalSideLying: Boolean,
    reusablePath: Path,
) {
    val upperWidth = if (isHorizontalSideLying) 6.4f else FRONTAL_UPPER_ARM_WIDTH
    val forearmElbowR = if (isHorizontalSideLying) 3.1f else FRONTAL_FOREARM_ELBOW_RADIUS
    val forearmWristR = if (isHorizontalSideLying) 2.15f else FRONTAL_FOREARM_WRIST_RADIUS
    val resolvedTip = hand ?: deriveDefaultHandTip(elbow, wrist, FRONTAL_HAND_LENGTH)

    if (outlineColor != null) {
        drawFrontalSegment(shoulder, elbow, upperWidth + FRONTAL_OUTLINE_BOOST, outlineColor)
        drawTaperedCapsule(
            start = elbow,
            end = wrist,
            startRadius = forearmElbowR + FRONTAL_OUTLINE_BOOST * 0.5f,
            endRadius = forearmWristR + FRONTAL_OUTLINE_BOOST * 0.5f,
            color = outlineColor,
            reusablePath = reusablePath,
        )
        drawOptionOneHand(
            wrist = wrist,
            handTip = resolvedTip,
            posture = posture,
            wristRadius = forearmWristR,
            handLength = FRONTAL_HAND_LENGTH,
            palmSign = palmSign,
            fillColor = outlineColor,
            contourCueColor = null,
            outlineBoost = FRONTAL_OUTLINE_BOOST,
            reusablePath = reusablePath,
        )
    }
    drawFrontalSegment(shoulder, elbow, upperWidth, fillColor)
    drawTaperedCapsule(
        start = elbow,
        end = wrist,
        startRadius = forearmElbowR,
        endRadius = forearmWristR,
        color = fillColor,
        reusablePath = reusablePath,
    )
    drawOptionOneHand(
        wrist = wrist,
        handTip = resolvedTip,
        posture = posture,
        wristRadius = forearmWristR,
        handLength = FRONTAL_HAND_LENGTH,
        palmSign = palmSign,
        fillColor = fillColor,
        contourCueColor = contourCueColor,
        outlineBoost = 0f,
        reusablePath = reusablePath,
    )
}

private fun DrawScope.drawBalancedUprightTorso(
    pose: FrontalBodyPose,
    fillColor: Color,
    isShadowOverlay: Boolean,
    reusablePath: Path,
) {
    // Approved Option 2B · Balanced Athletic torso:
    // Flat natural collarbone, high armpits directly under the shoulders, legs cleanly inside hips.
    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f
    val measuredShHalf = (hypot(pose.rightShoulder.x - pose.leftShoulder.x, pose.rightShoulder.y - pose.leftShoulder.y) * 0.5f)
        .coerceIn(9.8f, 12.2f)
    val measuredHipHalf = (hypot(pose.rightHip.x - pose.leftHip.x, pose.rightHip.y - pose.leftHip.y) * 0.5f + 3.9f)
        .coerceIn(9.2f, 11.2f)

    val pad = if (isShadowOverlay) 0.15f else 0f
    val shHalf = (measuredShHalf - 0.7f + pad).coerceAtLeast(10.5f)
    val pitHalf = (shHalf - 0.4f).coerceAtLeast(10.1f)
    val hipHalf = max(9.7f, measuredHipHalf) + pad
    val collarY = min(pose.neckBase.y + 1.4f, shMidY - 3.6f)
    val shoulderY = shMidY - 2.1f
    val armpitY = shMidY + 4.6f
    val waistY = armpitY * 0.44f + hipMidY * 0.56f
    val waistInset = 0.65f

    val lSh = shMidX - shHalf
    val rSh = shMidX + shHalf
    val lPit = shMidX - pitHalf
    val rPit = shMidX + pitHalf
    val lHip = hipMidX - hipHalf
    val rHip = hipMidX + hipHalf
    val lWaist = lPit * 0.42f + lHip * 0.58f + waistInset
    val rWaist = rPit * 0.42f + rHip * 0.58f - waistInset

    reusablePath.reset()
    reusablePath.moveTo(pose.neckBase.x - 3.3f, collarY)
    reusablePath.lineTo(pose.neckBase.x + 3.3f, collarY)
    reusablePath.quadraticTo(pose.neckBase.x + 6.8f, collarY + 1.3f, rSh, shoulderY)
    reusablePath.quadraticTo(rSh + 0.5f, (shoulderY + armpitY) * 0.5f, rPit, armpitY)
    reusablePath.quadraticTo(rWaist, waistY, rHip, hipMidY)
    reusablePath.quadraticTo(hipMidX, hipMidY + 2.6f, lHip, hipMidY)
    reusablePath.quadraticTo(lWaist, waistY, lPit, armpitY)
    reusablePath.quadraticTo(lSh - 0.5f, (shoulderY + armpitY) * 0.5f, lSh, shoulderY)
    reusablePath.quadraticTo(pose.neckBase.x - 6.8f, collarY + 1.3f, pose.neckBase.x - 3.3f, collarY)
    reusablePath.close()

    drawPath(path = reusablePath, color = fillColor)
    if (!isShadowOverlay) {
        drawPath(path = reusablePath, color = fillColor, style = FrontalTorsoJoinStroke)
    }
}

private fun DrawScope.drawHorizontalSideLyingTorso(
    pose: FrontalBodyPose,
    fillColor: Color,
    reusablePath: Path,
) {
    // Standardized V-taper torso for horizontal side-lying poses (Side Planks, Clamshell, Side-Lying):
    // ALWAYS broader at shoulders, sleeker at hips (never inverted/pear-shaped).
    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f

    val spineDx = hipMidX - shMidX
    val spineDy = hipMidY - shMidY
    val spineLen = hypot(spineDx, spineDy).coerceAtLeast(1f)
    val spUx = spineDx / spineLen
    val spUy = spineDy / spineLen
    // Perpendicular axis pointing "up" (toward ceiling / top side)
    val rawPerpX = -spUy
    val rawPerpY = spUx
    val sign = if (rawPerpY < 0f) 1f else -1f
    val upX = rawPerpX * sign
    val upY = rawPerpY * sign

    val shoulderHalf = 9.4f
    val hipHalf = 7.6f
    val topShX = shMidX + upX * shoulderHalf
    val topShY = shMidY + upY * shoulderHalf
    val botShX = shMidX - upX * shoulderHalf
    val botShY = shMidY - upY * shoulderHalf
    val topHipX = hipMidX + upX * hipHalf
    val topHipY = hipMidY + upY * hipHalf
    val botHipX = hipMidX - upX * hipHalf
    val botHipY = hipMidY - upY * hipHalf

    val waistTopX = topShX * 0.44f + topHipX * 0.56f - upX * 0.9f
    val waistTopY = topShY * 0.44f + topHipY * 0.56f - upY * 0.9f
    val waistBotX = botShX * 0.44f + botHipX * 0.56f + upX * 0.9f
    val waistBotY = botShY * 0.44f + botHipY * 0.56f + upY * 0.9f

    reusablePath.reset()
    reusablePath.moveTo(topShX, topShY)
    reusablePath.quadraticTo(waistTopX, waistTopY, topHipX, topHipY)
    reusablePath.quadraticTo(hipMidX + spUx * 3.0f, hipMidY + spUy * 3.0f, botHipX, botHipY)
    reusablePath.quadraticTo(waistBotX, waistBotY, botShX, botShY)
    reusablePath.quadraticTo(shMidX - spUx * 3.2f, shMidY - spUy * 3.2f, topShX, topShY)
    reusablePath.close()

    drawPath(path = reusablePath, color = fillColor)
    drawPath(path = reusablePath, color = fillColor, style = HorizontalTorsoJoinStroke)
}

private fun DrawScope.drawHeadMeridianCue(
    pose: FrontalBodyPose,
    reusablePath: Path,
    color: Color,
) {
    val clampedTurn = pose.headTurnOffset.coerceIn(-1f, 1f)
    val upDx = pose.head.x - pose.neckBase.x
    val upDy = pose.head.y - pose.neckBase.y
    val upLen = hypot(upDx, upDy).coerceAtLeast(1f)
    val upX = upDx / upLen
    val upY = upDy / upLen
    val rightX = -upY
    val rightY = upX

    val radius = FRONTAL_HEAD_RADIUS * 0.84f
    val shift = clampedTurn * 6.4f

    reusablePath.reset()
    reusablePath.moveTo(
        pose.head.x + upX * (radius * 0.78f) + rightX * (shift * 0.22f),
        pose.head.y + upY * (radius * 0.78f) + rightY * (shift * 0.22f),
    )
    reusablePath.quadraticTo(
        pose.head.x + rightX * (shift * 1.18f),
        pose.head.y + rightY * (shift * 1.18f),
        pose.head.x - upX * (radius * 0.78f) + rightX * (shift * 0.22f),
        pose.head.y - upY * (radius * 0.78f) + rightY * (shift * 0.22f),
    )
    reusablePath.moveTo(
        pose.head.x - rightX * (radius * 0.68f) + upX * 1.2f,
        pose.head.y - rightY * (radius * 0.68f) + upY * 1.2f,
    )
    reusablePath.quadraticTo(
        pose.head.x + rightX * (shift * 0.68f) + upX * 0.5f,
        pose.head.y + rightY * (shift * 0.68f) + upY * 0.5f,
        pose.head.x + rightX * (radius * 0.68f) + upX * 1.2f,
        pose.head.y + rightY * (radius * 0.68f) + upY * 1.2f,
    )
    drawPath(path = reusablePath, color = color, style = FrontalHeadMeridianStroke)
}

private fun DrawScope.drawFrontalSegment(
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
