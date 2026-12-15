package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.HandPosture
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.ui.theme.AppPalette

internal const val FRONTAL_OUTLINE_BOOST = 1.25f
internal const val FRONTAL_UPPER_ARM_WIDTH = 5.8f
private const val FRONTAL_FOREARM_ELBOW_RADIUS = 2.82f
private const val FRONTAL_FOREARM_WRIST_RADIUS = 1.95f
private const val FRONTAL_HAND_LENGTH = 6.5f

internal fun DrawScope.drawSplitCrossBodyArms(
    pose: FrontalBodyPose,
    activeBodyParts: Set<FrontalBodyPart>,
    leftPosture: HandPosture,
    rightPosture: HandPosture,
    isShadow: Boolean,
    partShadowColor: Color,
    armOutlineColor: Color?,
    colorFor: (FrontalBodyPart, Boolean) -> Color,
    reusablePath: Path,
    palette: AppPalette,
) {
    val isRightStretched = FrontalBodyPart.RIGHT_ARM in activeBodyParts ||
        FrontalBodyPart.LEFT_ARM !in activeBodyParts
    val stretchedPart = if (isRightStretched) FrontalBodyPart.RIGHT_ARM else FrontalBodyPart.LEFT_ARM
    val helpingPart = if (isRightStretched) FrontalBodyPart.LEFT_ARM else FrontalBodyPart.RIGHT_ARM

    val stSh = if (isRightStretched) pose.rightShoulder else pose.leftShoulder
    val stEl = if (isRightStretched) pose.rightElbow else pose.leftElbow
    val stWr = if (isRightStretched) pose.rightWrist else pose.leftWrist
    val stHd = if (isRightStretched) pose.rightHand else pose.leftHand
    val stPosture = if (isRightStretched) rightPosture else leftPosture
    val stPalmSign = if (isRightStretched) -1f else 1f

    val hpSh = if (isRightStretched) pose.leftShoulder else pose.rightShoulder
    val hpEl = if (isRightStretched) pose.leftElbow else pose.rightElbow
    val hpWr = if (isRightStretched) pose.leftWrist else pose.rightWrist
    val hpHd = if (isRightStretched) pose.leftHand else pose.rightHand
    val hpPosture = if (isRightStretched) leftPosture else rightPosture
    val hpPalmSign = if (isRightStretched) 1f else -1f

    // 1. Helping upper arm hangs beside ribs behind the stretched arm
    drawFrontalSegment(
        start = hpSh,
        end = hpEl,
        strokeWidth = FRONTAL_UPPER_ARM_WIDTH,
        color = colorFor(helpingPart, true),
    )

    // 2. Stretched active arm crosses straight across the chest IN FRONT of torso
    drawForegroundFrontalArm(
        shoulder = stSh,
        elbow = stEl,
        wrist = stWr,
        hand = stHd,
        posture = stPosture,
        palmSign = stPalmSign,
        fillColor = colorFor(stretchedPart, false),
        partShadowColor = if (isShadow) null else partShadowColor,
        outlineColor = armOutlineColor,
        contourCueColor = palmContourColorFor(stretchedPart in activeBodyParts, isShadow, palette),
        isHorizontalSideLying = false,
        reusablePath = reusablePath,
    )

    // 3. Helping forearm + cupped WRAP_GRIP hand hooks cleanly IN FRONT of the stretched arm
    drawFrontalForearmAndHand(
        elbow = hpEl,
        wrist = hpWr,
        hand = hpHd,
        posture = hpPosture,
        palmSign = hpPalmSign,
        fillColor = colorFor(helpingPart, false),
        partShadowColor = if (isShadow) null else partShadowColor,
        outlineColor = armOutlineColor,
        contourCueColor = palmContourColorFor(helpingPart in activeBodyParts, isShadow, palette),
        reusablePath = reusablePath,
    )
}

internal fun DrawScope.drawForegroundFrontalArm(
    shoulder: JointPoint,
    elbow: JointPoint,
    wrist: JointPoint,
    hand: JointPoint?,
    posture: HandPosture,
    palmSign: Float,
    fillColor: Color,
    partShadowColor: Color?,
    outlineColor: Color?,
    contourCueColor: Color?,
    isHorizontalSideLying: Boolean,
    reusablePath: Path,
) {
    if (partShadowColor != null) {
        translate(left = 1.2f, top = 1.9f) {
            drawFrontalArmChain(
                shoulder = shoulder,
                elbow = elbow,
                wrist = wrist,
                hand = hand,
                posture = posture,
                palmSign = palmSign,
                fillColor = partShadowColor,
                outlineColor = null,
                contourCueColor = null,
                isHorizontalSideLying = isHorizontalSideLying,
                reusablePath = reusablePath,
            )
        }
    }
    drawFrontalArmChain(
        shoulder = shoulder,
        elbow = elbow,
        wrist = wrist,
        hand = hand,
        posture = posture,
        palmSign = palmSign,
        fillColor = fillColor,
        outlineColor = outlineColor,
        contourCueColor = contourCueColor,
        isHorizontalSideLying = isHorizontalSideLying,
        reusablePath = reusablePath,
    )
}

internal fun DrawScope.drawFrontalForearmAndHand(
    elbow: JointPoint,
    wrist: JointPoint,
    hand: JointPoint?,
    posture: HandPosture,
    palmSign: Float,
    fillColor: Color,
    partShadowColor: Color?,
    outlineColor: Color?,
    contourCueColor: Color?,
    reusablePath: Path,
) {
    val resolvedTip = hand ?: deriveDefaultHandTip(elbow, wrist, FRONTAL_HAND_LENGTH)
    if (partShadowColor != null) {
        translate(left = 0.8f, top = 1.4f) {
            drawTaperedCapsule(
                start = elbow,
                end = wrist,
                startRadius = FRONTAL_FOREARM_ELBOW_RADIUS,
                endRadius = FRONTAL_FOREARM_WRIST_RADIUS,
                color = partShadowColor,
                reusablePath = reusablePath,
            )
            drawOptionOneHand(
                wrist = wrist,
                handTip = resolvedTip,
                posture = posture,
                wristRadius = FRONTAL_FOREARM_WRIST_RADIUS,
                handLength = FRONTAL_HAND_LENGTH,
                palmSign = palmSign,
                fillColor = partShadowColor,
                contourCueColor = null,
                outlineBoost = 0f,
                reusablePath = reusablePath,
            )
        }
    }
    if (outlineColor != null) {
        drawTaperedCapsule(
            start = elbow,
            end = wrist,
            startRadius = FRONTAL_FOREARM_ELBOW_RADIUS + FRONTAL_OUTLINE_BOOST * 0.5f,
            endRadius = FRONTAL_FOREARM_WRIST_RADIUS + FRONTAL_OUTLINE_BOOST * 0.5f,
            color = outlineColor,
            reusablePath = reusablePath,
        )
        drawOptionOneHand(
            wrist = wrist,
            handTip = resolvedTip,
            posture = posture,
            wristRadius = FRONTAL_FOREARM_WRIST_RADIUS,
            handLength = FRONTAL_HAND_LENGTH,
            palmSign = palmSign,
            fillColor = outlineColor,
            contourCueColor = null,
            outlineBoost = FRONTAL_OUTLINE_BOOST,
            reusablePath = reusablePath,
        )
    }
    drawTaperedCapsule(
        start = elbow,
        end = wrist,
        startRadius = FRONTAL_FOREARM_ELBOW_RADIUS,
        endRadius = FRONTAL_FOREARM_WRIST_RADIUS,
        color = fillColor,
        reusablePath = reusablePath,
    )
    drawOptionOneHand(
        wrist = wrist,
        handTip = resolvedTip,
        posture = posture,
        wristRadius = FRONTAL_FOREARM_WRIST_RADIUS,
        handLength = FRONTAL_HAND_LENGTH,
        palmSign = palmSign,
        fillColor = fillColor,
        contourCueColor = contourCueColor,
        outlineBoost = 0f,
        reusablePath = reusablePath,
    )
}

internal fun DrawScope.drawFrontalShinAndFoot(
    knee: JointPoint,
    ankle: JointPoint,
    foot: JointPoint,
    color: Color,
    outlineColor: Color?,
    reusablePath: Path,
) {
    val outlinePad = if (outlineColor != null) FRONTAL_OUTLINE_BOOST * 0.5f else 0f
    val (groundedAnkle, groundedFoot) = resolveGroundedFootPair(
        ankle = ankle,
        foot = foot,
        heelRadius = 2.75f,
        toeRadius = 1.85f,
        outlinePad = outlinePad,
        allowFloorGrounding = true,
    )
    if (outlineColor != null) {
        drawSculptedCalf(
            knee = knee,
            ankle = groundedAnkle,
            foot = groundedFoot,
            kneeRadius = 3.4f + outlinePad,
            calfBulgeRadius = 3.75f + outlinePad,
            ankleRadius = 2.75f + outlinePad,
            color = outlineColor,
            symmetric = true,
            reusablePath = reusablePath,
        )
        drawAnatomicalHeelFoot(
            ankle = groundedAnkle,
            rawFoot = groundedFoot,
            heelRadius = 2.75f + outlinePad,
            toeRadius = 1.85f + outlinePad,
            heelProjection = 1.2f,
            color = outlineColor,
            reusablePath = reusablePath,
        )
    }
    drawSculptedCalf(
        knee = knee,
        ankle = groundedAnkle,
        foot = groundedFoot,
        kneeRadius = 3.4f,
        calfBulgeRadius = 3.75f,
        ankleRadius = 2.75f,
        color = color,
        symmetric = true,
        reusablePath = reusablePath,
    )
    drawAnatomicalHeelFoot(
        ankle = groundedAnkle,
        rawFoot = groundedFoot,
        heelRadius = 2.75f,
        toeRadius = 1.85f,
        heelProjection = 1.2f,
        color = color,
        reusablePath = reusablePath,
    )
}

internal fun DrawScope.drawFrontalLegChain(
    hip: JointPoint,
    knee: JointPoint,
    ankle: JointPoint,
    foot: JointPoint,
    thighColor: Color,
    shinColor: Color,
    outlineColor: Color?,
    reusablePath: Path,
) {
    val outlinePad = if (outlineColor != null) FRONTAL_OUTLINE_BOOST * 0.5f else 0f
    val (groundedAnkle, groundedFoot) = resolveGroundedFootPair(
        ankle = ankle,
        foot = foot,
        heelRadius = 2.75f,
        toeRadius = 1.85f,
        outlinePad = outlinePad,
        allowFloorGrounding = true,
    )
    if (outlineColor != null) {
        drawTaperedCapsule(
            start = hip,
            end = knee,
            startRadius = 3.9f + outlinePad,
            endRadius = 3.45f + outlinePad,
            color = outlineColor,
            reusablePath = reusablePath,
        )
        drawSculptedCalf(
            knee = knee,
            ankle = groundedAnkle,
            foot = groundedFoot,
            kneeRadius = 3.4f + outlinePad,
            calfBulgeRadius = 3.75f + outlinePad,
            ankleRadius = 2.75f + outlinePad,
            color = outlineColor,
            symmetric = true,
            reusablePath = reusablePath,
        )
        drawAnatomicalHeelFoot(
            ankle = groundedAnkle,
            rawFoot = groundedFoot,
            heelRadius = 2.75f + outlinePad,
            toeRadius = 1.85f + outlinePad,
            heelProjection = 1.2f,
            color = outlineColor,
            reusablePath = reusablePath,
        )
    }
    drawTaperedCapsule(
        start = hip,
        end = knee,
        startRadius = 3.9f,
        endRadius = 3.45f,
        color = thighColor,
        reusablePath = reusablePath,
    )
    drawSculptedCalf(
        knee = knee,
        ankle = groundedAnkle,
        foot = groundedFoot,
        kneeRadius = 3.4f,
        calfBulgeRadius = 3.75f,
        ankleRadius = 2.75f,
        color = shinColor,
        symmetric = true,
        reusablePath = reusablePath,
    )
    drawAnatomicalHeelFoot(
        ankle = groundedAnkle,
        rawFoot = groundedFoot,
        heelRadius = 2.75f,
        toeRadius = 1.85f,
        heelProjection = 1.2f,
        color = shinColor,
        reusablePath = reusablePath,
    )
}

internal fun DrawScope.drawFrontalArmChain(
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

internal fun DrawScope.drawFrontalSegment(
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
