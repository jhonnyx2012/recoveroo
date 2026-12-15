package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import com.jhonnyb.recoveroo.domain.model.EvaluatedFrontalFrame
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.HandPosture
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private const val FRONTAL_HEAD_RADIUS = 9.5f
private const val FRONTAL_SHADOW_OFFSET_X = 1.6f
private const val FRONTAL_SHADOW_OFFSET_Y = 2.2f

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
    head = JointPoint(160f, 63.0f),
    neckBase = JointPoint(160f, 77.5f),
    leftShoulder = JointPoint(148.4f, 84.0f),
    rightShoulder = JointPoint(171.6f, 84.0f),
    leftElbow = JointPoint(142.5f, 106.5f),
    leftWrist = JointPoint(150.0f, 121.5f),
    rightElbow = JointPoint(177.5f, 106.5f),
    rightWrist = JointPoint(170.0f, 121.5f),
    leftHip = JointPoint(154.0f, 121.0f),
    rightHip = JointPoint(166.0f, 121.0f),
    leftKnee = JointPoint(150.5f, 125.0f),
    leftAnkle = JointPoint(150.5f, 155.2f),
    leftFoot = JointPoint(143.5f, 156.4f),
    rightKnee = JointPoint(169.5f, 125.0f),
    rightAnkle = JointPoint(169.5f, 155.2f),
    rightFoot = JointPoint(176.5f, 156.4f),
    leftHand = JointPoint(153.5f, 126.5f),
    rightHand = JointPoint(166.5f, 126.5f),
)

internal fun DrawScope.drawFrontalFigure(
    spec: ExerciseAnimationSpec,
    frame: EvaluatedFrontalFrame,
    reusablePath: Path,
    palette: AppPalette,
) {
    val pose = frame.pose
    val isTopDown = spec.frontalRig?.isTopDownChildsPose == true || spec.stageSurface == StageSurface.OVERHEAD_MAT
    if (!isTopDown) {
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
    }

    translate(left = FRONTAL_SHADOW_OFFSET_X, top = FRONTAL_SHADOW_OFFSET_Y) {
        drawFrontalBodyPass(
            spec = spec,
            pose = pose,
            activeBodyParts = frame.activeBodyParts,
            isLimbSwapped = frame.isLimbSwapped,
            isShadow = true,
            reusablePath = reusablePath,
            palette = palette,
        )
    }

    drawFrontalBodyPass(
        spec = spec,
        pose = pose,
        activeBodyParts = frame.activeBodyParts,
        isLimbSwapped = frame.isLimbSwapped,
        isShadow = false,
        reusablePath = reusablePath,
        palette = palette,
    )
}

private fun DrawScope.drawFrontalBodyPass(
    spec: ExerciseAnimationSpec,
    pose: FrontalBodyPose,
    activeBodyParts: Set<FrontalBodyPart>,
    isLimbSwapped: Boolean,
    isShadow: Boolean,
    reusablePath: Path,
    palette: AppPalette,
) {
    if (spec.frontalRig?.isTopDownChildsPose == true) {
        drawTopDownChildsPoseBody(
            pose = pose,
            activeBodyParts = activeBodyParts,
            isShadow = isShadow,
            reusablePath = reusablePath,
            palette = palette,
        )
        return
    }
    if (spec.frontalRig?.isFrontQuadrupedThread == true) {
        val leftPosture = resolveFrontalHandPosture(spec, isLeft = true, isLimbSwapped = isLimbSwapped)
        val rightPosture = resolveFrontalHandPosture(spec, isLeft = false, isLimbSwapped = isLimbSwapped)
        drawFrontQuadrupedThreadBody(
            pose = pose,
            activeBodyParts = activeBodyParts,
            leftPosture = leftPosture,
            rightPosture = rightPosture,
            isShadow = isShadow,
            reusablePath = reusablePath,
            palette = palette,
        )
        return
    }

    val softMutedArmColor = lerp(palette.figureBody, palette.figureBack, 0.28f)
    val recessedShinColor = lerp(palette.figureBody, palette.figureBack, 0.24f)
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
    val isSeatedChair = spec.stageSurface == StageSurface.BENCH_SEATED && !isHorizontalSideLying
    val forceArmsBehind = spec.frontalRig?.armsBehindTorso == true
    val splitHelpingForearm = spec.frontalRig?.splitHelpingForearmInFront == true
    val leftHandPosture = resolveFrontalHandPosture(spec, isLeft = true, isLimbSwapped = isLimbSwapped)
    val rightHandPosture = resolveFrontalHandPosture(spec, isLeft = false, isLimbSwapped = isLimbSwapped)

    // 1. Legs: for seated chair draw shins behind torso/thighs first, and draw clean thighs on top of torso
    if (isSeatedChair) {
        val leftShinBase = if (isShadow) palette.figureShadow else if (FrontalBodyPart.LEFT_SHIN in activeBodyParts) palette.secondary else recessedShinColor
        val rightShinBase = if (isShadow) palette.figureShadow else if (FrontalBodyPart.RIGHT_SHIN in activeBodyParts) palette.secondary else recessedShinColor
        drawFrontalShinAndFoot(
            knee = pose.leftKnee,
            ankle = pose.leftAnkle,
            foot = pose.leftFoot,
            color = leftShinBase,
            outlineColor = if (!isShadow && FrontalBodyPart.LEFT_SHIN in activeBodyParts) palette.figureOutline else null,
            reusablePath = reusablePath,
        )
        drawFrontalShinAndFoot(
            knee = pose.rightKnee,
            ankle = pose.rightAnkle,
            foot = pose.rightFoot,
            color = rightShinBase,
            outlineColor = if (!isShadow && FrontalBodyPart.RIGHT_SHIN in activeBodyParts) palette.figureOutline else null,
            reusablePath = reusablePath,
        )
    } else {
        drawFrontalLegChain(
            hip = pose.rightHip,
            knee = pose.rightKnee,
            ankle = pose.rightAnkle,
            foot = pose.rightFoot,
            thighColor = colorFor(FrontalBodyPart.RIGHT_THIGH, isRecessed = isHorizontalSideLying),
            shinColor = colorFor(FrontalBodyPart.RIGHT_SHIN, isRecessed = isHorizontalSideLying),
            outlineColor = null,
            reusablePath = reusablePath,
        )
        drawFrontalLegChain(
            hip = pose.leftHip,
            knee = pose.leftKnee,
            ankle = pose.leftAnkle,
            foot = pose.leftFoot,
            thighColor = colorFor(FrontalBodyPart.LEFT_THIGH),
            shinColor = colorFor(FrontalBodyPart.LEFT_SHIN),
            outlineColor = if (!isShadow && isHorizontalSideLying) palette.figureOutline else null,
            reusablePath = reusablePath,
        )
    }

    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f
    val leftLapSplit = isSeatedChair && !forceArmsBehind &&
        pose.leftWrist.y >= hipMidY - 5f && pose.leftElbow.y < pose.leftWrist.y - 6f
    val rightLapSplit = isSeatedChair && !forceArmsBehind &&
        pose.rightWrist.y >= hipMidY - 5f && pose.rightElbow.y < pose.rightWrist.y - 6f

    val leftArmInFront: Boolean
    val rightArmInFront: Boolean
    if (isHorizontalSideLying) {
        leftArmInFront = true
        rightArmInFront = false
    } else if (forceArmsBehind) {
        leftArmInFront = false
        rightArmInFront = false
    } else if (splitHelpingForearm) {
        leftArmInFront = true
        rightArmInFront = true
    } else {
        leftArmInFront = !leftLapSplit && shouldLayerUprightArmInFront(
            pose = pose,
            wrist = pose.leftWrist,
            isLeft = true,
            pinWorkingHandToCrown = spec.frontalRig?.pinWorkingHandToHeadCrown == true,
        )
        rightArmInFront = !rightLapSplit && shouldLayerUprightArmInFront(
            pose = pose,
            wrist = pose.rightWrist,
            isLeft = false,
            pinWorkingHandToCrown = spec.frontalRig?.pinWorkingHandToHeadCrown == true,
        )
    }

    // 2. Back-layered arms (and upper arms of seated lap-resting arms)
    if (leftLapSplit) {
        drawFrontalSegment(
            start = pose.leftShoulder,
            end = pose.leftElbow,
            strokeWidth = FRONTAL_UPPER_ARM_WIDTH,
            color = colorFor(FrontalBodyPart.LEFT_ARM, isSoftRecessed = true),
        )
    } else if (!leftArmInFront) {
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
    if (rightLapSplit) {
        drawFrontalSegment(
            start = pose.rightShoulder,
            end = pose.rightElbow,
            strokeWidth = FRONTAL_UPPER_ARM_WIDTH,
            color = colorFor(FrontalBodyPart.RIGHT_ARM, isSoftRecessed = true),
        )
    } else if (!rightArmInFront) {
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

    // 3. Soft torso-edge cast shadow onto recessed arms + balanced athletic torso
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

    // 4. Continuous neck + chin cast shadow + proportional head
    val neckColor = colorFor(FrontalBodyPart.HEAD_NECK)
    if (isHorizontalSideLying) {
        val shMid = JointPoint(
            x = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f,
            y = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f,
        )
        drawFrontalSegment(start = shMid, end = pose.neckBase, strokeWidth = 6.6f, color = neckColor)
    }
    drawFrontalSegment(start = pose.neckBase, end = pose.head, strokeWidth = 6.6f, color = neckColor)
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

    // 4b. Clean seated thighs resting on the chair seat (in front of shins & torso bottom, zero knee blotches)
    if (isSeatedChair) {
        drawTaperedCapsule(
            start = pose.leftHip,
            end = pose.leftKnee,
            startRadius = 4.6f,
            endRadius = 4.3f,
            color = colorFor(FrontalBodyPart.LEFT_THIGH),
            reusablePath = reusablePath,
        )
        drawTaperedCapsule(
            start = pose.rightHip,
            end = pose.rightKnee,
            startRadius = 4.6f,
            endRadius = 4.3f,
            color = colorFor(FrontalBodyPart.RIGHT_THIGH),
            reusablePath = reusablePath,
        )
    }

    // 5. Foreground arms (including split V-hook for Cross-Body Shoulder Stretch & seated lap forearms)
    val armOutlineColor = if (isShadow) null else palette.figureOutline
    if (splitHelpingForearm) {
        drawSplitCrossBodyArms(
            pose = pose,
            activeBodyParts = activeBodyParts,
            leftPosture = leftHandPosture,
            rightPosture = rightHandPosture,
            isShadow = isShadow,
            partShadowColor = partShadowColor,
            armOutlineColor = armOutlineColor,
            colorFor = { part, isSoft -> colorFor(part, isSoftRecessed = isSoft) },
            reusablePath = reusablePath,
            palette = palette,
        )
        return
    }

    if (leftLapSplit) {
        drawFrontalForearmAndHand(
            elbow = pose.leftElbow,
            wrist = pose.leftWrist,
            hand = pose.leftHand,
            posture = leftHandPosture,
            palmSign = -1f,
            fillColor = colorFor(FrontalBodyPart.LEFT_ARM),
            partShadowColor = if (isShadow) null else partShadowColor,
            outlineColor = armOutlineColor,
            contourCueColor = palmContourColorFor(FrontalBodyPart.LEFT_ARM in activeBodyParts, isShadow, palette),
            reusablePath = reusablePath,
        )
    } else if (leftArmInFront) {
        drawForegroundFrontalArm(
            shoulder = pose.leftShoulder,
            elbow = pose.leftElbow,
            wrist = pose.leftWrist,
            hand = pose.leftHand,
            posture = leftHandPosture,
            palmSign = if (isHorizontalSideLying || (spec.frontalRig?.pinWorkingHandToHeadCrown == true && pose.leftWrist.y < pose.leftShoulder.y)) 1f else -1f,
            fillColor = colorFor(FrontalBodyPart.LEFT_ARM),
            partShadowColor = if (isShadow) null else partShadowColor,
            outlineColor = armOutlineColor,
            contourCueColor = palmContourColorFor(FrontalBodyPart.LEFT_ARM in activeBodyParts, isShadow, palette),
            isHorizontalSideLying = isHorizontalSideLying,
            reusablePath = reusablePath,
        )
    }
    if (rightLapSplit) {
        drawFrontalForearmAndHand(
            elbow = pose.rightElbow,
            wrist = pose.rightWrist,
            hand = pose.rightHand,
            posture = rightHandPosture,
            palmSign = 1f,
            fillColor = colorFor(FrontalBodyPart.RIGHT_ARM),
            partShadowColor = if (isShadow) null else partShadowColor,
            outlineColor = armOutlineColor,
            contourCueColor = palmContourColorFor(FrontalBodyPart.RIGHT_ARM in activeBodyParts, isShadow, palette),
            reusablePath = reusablePath,
        )
    } else if (rightArmInFront) {
        drawForegroundFrontalArm(
            shoulder = pose.rightShoulder,
            elbow = pose.rightElbow,
            wrist = pose.rightWrist,
            hand = pose.rightHand,
            posture = rightHandPosture,
            palmSign = if (spec.frontalRig?.pinWorkingHandToHeadCrown == true && pose.rightWrist.y < pose.rightShoulder.y) -1f else 1f,
            fillColor = colorFor(FrontalBodyPart.RIGHT_ARM),
            partShadowColor = if (isShadow) null else partShadowColor,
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
    val torsoTopY = min(pose.leftShoulder.y, pose.rightShoulder.y) - 4f
    val torsoBotY = max(pose.leftHip.y, pose.rightHip.y) + 8f
    // Any arm reaching inward past its shoulder edge (including crossing past the opposite shoulder!) draws IN FRONT
    val reachesInwardAcrossTorso = if (isLeft) {
        wrist.x > pose.leftShoulder.x + 2.5f && wrist.y in torsoTopY..torsoBotY
    } else {
        wrist.x < pose.rightShoulder.x - 2.5f && wrist.y in torsoTopY..torsoBotY
    }
    if (reachesInwardAcrossTorso) return true
    if (pinWorkingHandToCrown && wrist.y < pose.neckBase.y + 4f) {
        return true
    }
    val elbow = if (isLeft) pose.leftElbow else pose.rightElbow
    val shoulder = if (isLeft) pose.leftShoulder else pose.rightShoulder
    val tuckedAtRibs = abs(elbow.x - shoulder.x) < 6f && elbow.y > shoulder.y + 14f && abs(wrist.y - elbow.y) < 10f
    return tuckedAtRibs
}
