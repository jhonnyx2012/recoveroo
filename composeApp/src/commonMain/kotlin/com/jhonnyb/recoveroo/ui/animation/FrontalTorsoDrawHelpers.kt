package com.jhonnyb.recoveroo.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.HandPosture
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private const val FRONTAL_HEAD_RADIUS_TORSO = 9.5f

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
private val TopDownSpineCreaseStroke = Stroke(width = 1.15f, cap = StrokeCap.Round)

internal fun DrawScope.drawBalancedUprightTorso(
    pose: FrontalBodyPose,
    fillColor: Color,
    isShadowOverlay: Boolean,
    reusablePath: Path,
) {
    // Option 2B Balanced Athletic torso aligned dynamically to actual shoulder and hip vectors
    // so lateral side-bends tilt and curve cleanly with zero detached shoulders.
    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f

    val shDx = pose.rightShoulder.x - pose.leftShoulder.x
    val shDy = pose.rightShoulder.y - pose.leftShoulder.y
    val rawShLen = hypot(shDx, shDy).coerceAtLeast(1f)
    val shUx = shDx / rawShLen
    val shUy = shDy / rawShLen
    val shDnX = -shUy
    val shDnY = shUx

    val hipDx = pose.rightHip.x - pose.leftHip.x
    val hipDy = pose.rightHip.y - pose.leftHip.y
    val rawHipLen = hypot(hipDx, hipDy).coerceAtLeast(1f)
    val hipUx = hipDx / rawHipLen
    val hipUy = hipDy / rawHipLen
    val hipDnX = -hipUy
    val hipDnY = hipUx

    val measuredShHalf = (rawShLen * 0.5f).coerceIn(9.8f, 12.2f)
    val measuredHipHalf = (rawHipLen * 0.5f + 3.9f).coerceIn(9.2f, 11.2f)

    val pad = if (isShadowOverlay) 0.15f else 0f
    val shHalf = (measuredShHalf - 0.7f + pad).coerceAtLeast(10.5f)
    val pitHalf = (shHalf - 0.4f).coerceAtLeast(10.1f)
    val hipHalf = max(9.7f, measuredHipHalf) + pad

    val collarCenterX = pose.neckBase.x + shDnX * 1.4f
    val collarCenterY = min(pose.neckBase.y + 1.4f, shMidY - 3.6f)

    val lShX = shMidX - shUx * shHalf - shDnX * 2.1f
    val lShY = shMidY - shUy * shHalf - shDnY * 2.1f
    val rShX = shMidX + shUx * shHalf - shDnX * 2.1f
    val rShY = shMidY + shUy * shHalf - shDnY * 2.1f

    val lPitX = shMidX - shUx * pitHalf + shDnX * 4.6f
    val lPitY = shMidY - shUy * pitHalf + shDnY * 4.6f
    val rPitX = shMidX + shUx * pitHalf + shDnX * 4.6f
    val rPitY = shMidY + shUy * pitHalf + shDnY * 4.6f

    val lHipX = hipMidX - hipUx * hipHalf
    val lHipY = hipMidY - hipUy * hipHalf
    val rHipX = hipMidX + hipUx * hipHalf
    val rHipY = hipMidY + hipUy * hipHalf

    val midUx = (shUx + hipUx) * 0.5f
    val midUy = (shUy + hipUy) * 0.5f
    val waistInset = 0.65f
    val lWaistX = lPitX * 0.42f + lHipX * 0.58f + midUx * waistInset
    val lWaistY = lPitY * 0.44f + lHipY * 0.56f + midUy * waistInset
    val rWaistX = rPitX * 0.42f + rHipX * 0.58f - midUx * waistInset
    val rWaistY = rPitY * 0.44f + rHipY * 0.56f - midUy * waistInset

    val lCollarX = collarCenterX - shUx * 3.3f
    val lCollarY = collarCenterY - shUy * 3.3f
    val rCollarX = collarCenterX + shUx * 3.3f
    val rCollarY = collarCenterY + shUy * 3.3f

    reusablePath.reset()
    reusablePath.moveTo(lCollarX, lCollarY)
    reusablePath.lineTo(rCollarX, rCollarY)
    reusablePath.quadraticTo(
        collarCenterX + shUx * 6.8f + shDnX * 1.3f,
        collarCenterY + shUy * 6.8f + shDnY * 1.3f,
        rShX,
        rShY,
    )
    reusablePath.quadraticTo(
        (rShX + rPitX) * 0.5f + shUx * 0.5f,
        (rShY + rPitY) * 0.5f + shUy * 0.5f,
        rPitX,
        rPitY,
    )
    reusablePath.quadraticTo(rWaistX, rWaistY, rHipX, rHipY)
    reusablePath.quadraticTo(hipMidX + hipDnX * 2.6f, hipMidY + hipDnY * 2.6f, lHipX, lHipY)
    reusablePath.quadraticTo(lWaistX, lWaistY, lPitX, lPitY)
    reusablePath.quadraticTo(
        (lShX + lPitX) * 0.5f - shUx * 0.5f,
        (lShY + lPitY) * 0.5f - shUy * 0.5f,
        lShX,
        lShY,
    )
    reusablePath.quadraticTo(
        collarCenterX - shUx * 6.8f + shDnX * 1.3f,
        collarCenterY - shUy * 6.8f + shDnY * 1.3f,
        lCollarX,
        lCollarY,
    )
    reusablePath.close()

    drawPath(path = reusablePath, color = fillColor)
    if (!isShadowOverlay) {
        drawPath(path = reusablePath, color = fillColor, style = FrontalTorsoJoinStroke)
    }
}

internal fun DrawScope.drawHorizontalSideLyingTorso(
    pose: FrontalBodyPose,
    fillColor: Color,
    reusablePath: Path,
) {
    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f

    val spineDx = hipMidX - shMidX
    val spineDy = hipMidY - shMidY
    val spineLen = hypot(spineDx, spineDy).coerceAtLeast(1f)
    val spUx = spineDx / spineLen
    val spUy = spineDy / spineLen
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

internal fun DrawScope.drawTopDownChildsPoseBody(
    pose: FrontalBodyPose,
    activeBodyParts: Set<FrontalBodyPart>,
    isShadow: Boolean,
    reusablePath: Path,
    palette: AppPalette,
) {
    fun colorFor(part: FrontalBodyPart, isRecessed: Boolean = false): Color = when {
        isShadow -> palette.figureShadow
        part in activeBodyParts -> palette.secondary
        isRecessed -> palette.figureBack
        else -> palette.figureBody
    }

    // 1. Tucked knees & peeking toes underneath seated hips (recessed plane on mat)
    val leftThighColor = colorFor(FrontalBodyPart.LEFT_THIGH, isRecessed = true)
    val leftShinColor = colorFor(FrontalBodyPart.LEFT_SHIN, isRecessed = true)
    val rightThighColor = colorFor(FrontalBodyPart.RIGHT_THIGH, isRecessed = true)
    val rightShinColor = colorFor(FrontalBodyPart.RIGHT_SHIN, isRecessed = true)
    drawLine(
        color = leftThighColor,
        start = Offset(pose.leftHip.x, pose.leftHip.y),
        end = Offset(pose.leftKnee.x, pose.leftKnee.y),
        strokeWidth = 9.0f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = leftShinColor,
        start = Offset(pose.leftKnee.x, pose.leftKnee.y),
        end = Offset(pose.leftAnkle.x, pose.leftAnkle.y),
        strokeWidth = 6.8f,
        cap = StrokeCap.Round,
    )
    drawBalancedAnatomicalFoot(
        ankle = pose.leftAnkle,
        rawFoot = pose.leftFoot,
        heelRadius = 3.0f,
        toeRadius = 1.7f,
        color = leftShinColor,
        reusablePath = reusablePath,
    )
    drawLine(
        color = rightThighColor,
        start = Offset(pose.rightHip.x, pose.rightHip.y),
        end = Offset(pose.rightKnee.x, pose.rightKnee.y),
        strokeWidth = 9.0f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = rightShinColor,
        start = Offset(pose.rightKnee.x, pose.rightKnee.y),
        end = Offset(pose.rightAnkle.x, pose.rightAnkle.y),
        strokeWidth = 6.8f,
        cap = StrokeCap.Round,
    )
    drawBalancedAnatomicalFoot(
        ankle = pose.rightAnkle,
        rawFoot = pose.rightFoot,
        heelRadius = 3.0f,
        toeRadius = 1.7f,
        color = rightShinColor,
        reusablePath = reusablePath,
    )

    // 2. Extended reaching arms sweeping laterally across the overhead mat
    val leftArmColor = colorFor(FrontalBodyPart.LEFT_ARM)
    val rightArmColor = colorFor(FrontalBodyPart.RIGHT_ARM)
    drawTopDownArm(
        shoulder = pose.leftShoulder,
        elbow = pose.leftElbow,
        wrist = pose.leftWrist,
        hand = pose.leftHand,
        palmSign = -1f,
        color = leftArmColor,
        contourColor = palmContourColorFor(FrontalBodyPart.LEFT_ARM in activeBodyParts, isShadow, palette),
        reusablePath = reusablePath,
    )
    drawTopDownArm(
        shoulder = pose.rightShoulder,
        elbow = pose.rightElbow,
        wrist = pose.rightWrist,
        hand = pose.rightHand,
        palmSign = 1f,
        color = rightArmColor,
        contourColor = palmContourColorFor(FrontalBodyPart.RIGHT_ARM in activeBodyParts, isShadow, palette),
        reusablePath = reusablePath,
    )

    // 3. Compact rounded folded back curving in a smooth lateral C-arc over tucked hips
    val torsoColor = colorFor(FrontalBodyPart.TORSO)
    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f
    val shDx = pose.rightShoulder.x - pose.leftShoulder.x
    val shDy = pose.rightShoulder.y - pose.leftShoulder.y
    val shLen = hypot(shDx, shDy).coerceAtLeast(1f)
    val shUx = shDx / shLen
    val shUy = shDy / shLen
    val hipDx = pose.rightHip.x - pose.leftHip.x
    val hipDy = pose.rightHip.y - pose.leftHip.y
    val hipLen = hypot(hipDx, hipDy).coerceAtLeast(1f)
    val hipUx = hipDx / hipLen
    val hipUy = hipDy / hipLen

    val lShX = shMidX - shUx * 11.8f
    val lShY = shMidY - shUy * 11.8f
    val rShX = shMidX + shUx * 11.8f
    val rShY = shMidY + shUy * 11.8f
    val lHipX = hipMidX - hipUx * 13.8f
    val lHipY = hipMidY - hipUy * 13.8f
    val rHipX = hipMidX + hipUx * 13.8f
    val rHipY = hipMidY + hipUy * 13.8f

    val lateralCurve = (shMidX - hipMidX) * 0.36f
    val lMidX = (lShX + lHipX) * 0.5f - lateralCurve * 0.35f
    val lMidY = (lShY + lHipY) * 0.5f
    val rMidX = (rShX + rHipX) * 0.5f - lateralCurve * 0.35f
    val rMidY = (rShY + rHipY) * 0.5f

    reusablePath.reset()
    reusablePath.moveTo(lShX, lShY)
    reusablePath.quadraticTo(shMidX, shMidY - 4.2f, rShX, rShY)
    reusablePath.quadraticTo(rMidX, rMidY, rHipX, rHipY)
    reusablePath.quadraticTo(hipMidX, hipMidY + 8.5f, lHipX, lHipY)
    reusablePath.quadraticTo(lMidX, lMidY, lShX, lShY)
    reusablePath.close()

    drawPath(path = reusablePath, color = torsoColor)
    drawPath(path = reusablePath, color = torsoColor, style = HorizontalTorsoJoinStroke)

    if (!isShadow) {
        val creaseColor = palette.figureOutline.copy(alpha = 0.42f)
        reusablePath.reset()
        reusablePath.moveTo(hipMidX, hipMidY + 3.5f)
        reusablePath.quadraticTo(
            (hipMidX + shMidX) * 0.5f - lateralCurve * 0.40f,
            (hipMidY + shMidY) * 0.5f,
            shMidX,
            shMidY + 1.5f,
        )
        drawPath(path = reusablePath, color = creaseColor, style = TopDownSpineCreaseStroke)
    }

    // 4. Forehead resting cleanly between arms
    val headColor = colorFor(FrontalBodyPart.HEAD_NECK)
    drawLine(
        color = headColor,
        start = Offset(pose.neckBase.x, pose.neckBase.y),
        end = Offset(pose.head.x, pose.head.y),
        strokeWidth = 6.2f,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = headColor,
        radius = FRONTAL_HEAD_RADIUS_TORSO,
        center = Offset(pose.head.x, pose.head.y),
    )
}

private fun DrawScope.drawTopDownArm(
    shoulder: JointPoint,
    elbow: JointPoint,
    wrist: JointPoint,
    hand: JointPoint?,
    palmSign: Float,
    color: Color,
    contourColor: Color?,
    reusablePath: Path,
) {
    val tip = hand ?: deriveDefaultHandTip(elbow, wrist, 6.8f)
    drawLine(
        color = color,
        start = Offset(shoulder.x, shoulder.y),
        end = Offset(elbow.x, elbow.y),
        strokeWidth = 6.4f,
        cap = StrokeCap.Round,
    )
    drawTaperedCapsule(
        start = elbow,
        end = wrist,
        startRadius = 3.0f,
        endRadius = 2.05f,
        color = color,
        reusablePath = reusablePath,
    )
    drawOptionOneHand(
        wrist = wrist,
        handTip = tip,
        posture = HandPosture.OPEN_PALM_DOWN,
        wristRadius = 2.05f,
        handLength = 6.8f,
        palmSign = palmSign,
        fillColor = color,
        contourCueColor = contourColor,
        outlineBoost = 0f,
        reusablePath = reusablePath,
        flatBlend = 0f,
    )
}

internal fun DrawScope.drawHeadMeridianCue(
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

    val radius = FRONTAL_HEAD_RADIUS_TORSO * 0.84f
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

internal fun DrawScope.drawFrontQuadrupedThreadBody(
    pose: FrontalBodyPose,
    activeBodyParts: Set<FrontalBodyPart>,
    leftPosture: HandPosture,
    rightPosture: HandPosture,
    isShadow: Boolean,
    reusablePath: Path,
    palette: AppPalette,
) {
    fun colorFor(part: FrontalBodyPart, isRecessed: Boolean = false): Color = when {
        isShadow -> palette.figureShadow
        part in activeBodyParts -> palette.secondary
        isRecessed -> palette.figureBack
        else -> palette.figureBody
    }

    val outlineColor = if (isShadow) null else palette.figureOutline
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f
    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f

    // 1. Smooth unified pelvis dome + tapered knees/thighs (zero protruding thigh-cap bumps)
    val leftLegCol = colorFor(FrontalBodyPart.LEFT_THIGH, isRecessed = true)
    val rightLegCol = colorFor(FrontalBodyPart.RIGHT_THIGH, isRecessed = true)
    drawTaperedCapsule(
        start = JointPoint(pose.leftHip.x, pose.leftHip.y + 4f),
        end = pose.leftKnee,
        startRadius = 5.2f,
        endRadius = 4.6f,
        color = leftLegCol,
        reusablePath = reusablePath,
    )
    drawTaperedCapsule(
        start = JointPoint(pose.rightHip.x, pose.rightHip.y + 4f),
        end = pose.rightKnee,
        startRadius = 5.2f,
        endRadius = 4.6f,
        color = rightLegCol,
        reusablePath = reusablePath,
    )
    drawBalancedAnatomicalFoot(
        ankle = pose.leftAnkle,
        rawFoot = pose.leftFoot,
        heelRadius = 3.6f,
        toeRadius = 2.0f,
        color = leftLegCol,
        reusablePath = reusablePath,
    )
    drawBalancedAnatomicalFoot(
        ankle = pose.rightAnkle,
        rawFoot = pose.rightFoot,
        heelRadius = 3.6f,
        toeRadius = 2.0f,
        color = rightLegCol,
        reusablePath = reusablePath,
    )
    reusablePath.reset()
    reusablePath.moveTo(pose.leftHip.x - 5.2f, pose.leftHip.y + 6f)
    reusablePath.quadraticTo(pose.leftHip.x - 5.2f, pose.leftHip.y - 3.5f, hipMidX, hipMidY - 4.2f)
    reusablePath.quadraticTo(pose.rightHip.x + 5.2f, pose.rightHip.y - 3.5f, pose.rightHip.x + 5.2f, pose.rightHip.y + 6f)
    reusablePath.lineTo(pose.rightHip.x + 4.8f, pose.rightHip.y + 15f)
    reusablePath.lineTo(pose.leftHip.x - 4.8f, pose.leftHip.y + 15f)
    reusablePath.close()
    drawPath(path = reusablePath, color = leftLegCol)

    // 2. Smooth rounded rotating upper back / chest sloping toward twisted shoulders
    val torsoCol = colorFor(FrontalBodyPart.TORSO)
    reusablePath.reset()
    reusablePath.moveTo(pose.leftHip.x - 4.5f, pose.leftHip.y + 6f)
    reusablePath.quadraticTo(hipMidX, hipMidY - 1.5f, pose.rightHip.x + 4.5f, pose.rightHip.y + 6f)
    reusablePath.quadraticTo(
        pose.rightHip.x + 3.0f,
        (pose.rightHip.y + pose.rightShoulder.y) * 0.5f + 3f,
        pose.rightShoulder.x + 3.5f,
        pose.rightShoulder.y + 2f,
    )
    reusablePath.quadraticTo(shMidX, shMidY + 7f, pose.leftShoulder.x - 3.5f, pose.leftShoulder.y + 2f)
    reusablePath.quadraticTo(
        pose.leftHip.x - 3.0f,
        (pose.leftHip.y + pose.leftShoulder.y) * 0.5f + 3f,
        pose.leftHip.x - 4.5f,
        pose.leftHip.y + 6f,
    )
    reusablePath.close()
    if (outlineColor != null) {
        drawPath(path = reusablePath, color = outlineColor, style = HorizontalTorsoJoinStroke)
    }
    drawPath(path = reusablePath, color = torsoCol)

    // 3. Threading arm draws first on mat plane, supporting pillar arm draws cleanly in front
    val isRightThreading = FrontalBodyPart.RIGHT_ARM in activeBodyParts ||
        FrontalBodyPart.LEFT_ARM !in activeBodyParts
    val threadPart = if (isRightThreading) FrontalBodyPart.RIGHT_ARM else FrontalBodyPart.LEFT_ARM
    val supportPart = if (isRightThreading) FrontalBodyPart.LEFT_ARM else FrontalBodyPart.RIGHT_ARM
    val thSh = if (isRightThreading) pose.rightShoulder else pose.leftShoulder
    val thEl = if (isRightThreading) pose.rightElbow else pose.leftElbow
    val thWr = if (isRightThreading) pose.rightWrist else pose.leftWrist
    val thHd = if (isRightThreading) pose.rightHand else pose.leftHand
    val thPosture = if (isRightThreading) rightPosture else leftPosture
    val spSh = if (isRightThreading) pose.leftShoulder else pose.rightShoulder
    val spEl = if (isRightThreading) pose.leftElbow else pose.rightElbow
    val spWr = if (isRightThreading) pose.leftWrist else pose.rightWrist
    val spHd = if (isRightThreading) pose.leftHand else pose.rightHand
    val spPosture = if (isRightThreading) leftPosture else rightPosture

    drawForegroundFrontalArm(
        shoulder = thSh,
        elbow = thEl,
        wrist = thWr,
        hand = thHd,
        posture = thPosture,
        palmSign = if (isRightThreading) 1f else -1f,
        fillColor = colorFor(threadPart),
        partShadowColor = null,
        outlineColor = outlineColor,
        contourCueColor = palmContourColorFor(threadPart in activeBodyParts, isShadow, palette),
        isHorizontalSideLying = false,
        reusablePath = reusablePath,
    )
    drawForegroundFrontalArm(
        shoulder = spSh,
        elbow = spEl,
        wrist = spWr,
        hand = spHd,
        posture = spPosture,
        palmSign = if (isRightThreading) -1f else 1f,
        fillColor = colorFor(supportPart),
        partShadowColor = null,
        outlineColor = outlineColor,
        contourCueColor = palmContourColorFor(supportPart in activeBodyParts, isShadow, palette),
        isHorizontalSideLying = false,
        reusablePath = reusablePath,
    )

    // 4. Neck & head dropping calmly toward the mat
    val headCol = colorFor(FrontalBodyPart.HEAD_NECK)
    drawLine(
        color = headCol,
        start = Offset(pose.neckBase.x, pose.neckBase.y),
        end = Offset(pose.head.x, pose.head.y),
        strokeWidth = 6.2f,
        cap = StrokeCap.Round,
    )
    if (outlineColor != null) {
        drawCircle(
            color = outlineColor,
            radius = FRONTAL_HEAD_RADIUS_TORSO + 1.15f,
            center = Offset(pose.head.x, pose.head.y),
        )
    }
    drawCircle(
        color = headCol,
        radius = FRONTAL_HEAD_RADIUS_TORSO,
        center = Offset(pose.head.x, pose.head.y),
    )
}
