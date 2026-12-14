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
import com.jhonnyb.recoveroo.domain.model.EvaluatedFrontalFrame
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private const val FRONTAL_HEAD_RADIUS = 10.8f
private const val FRONTAL_OUTLINE_BOOST = 1.4f
private const val FRONTAL_SHADOW_OFFSET_X = 1.5f
private const val FRONTAL_SHADOW_OFFSET_Y = 2.2f
private const val FRONTAL_WAIST_TAPER_RATIO = 0.13f

private val FrontalTorsoEdgeStroke = Stroke(
    width = 4.2f,
    join = StrokeJoin.Round,
    cap = StrokeCap.Round,
)
private val FrontalHeadMeridianStroke = Stroke(width = 1.45f, cap = StrokeCap.Round)

internal val frontalStandingBasePose: FrontalBodyPose = FrontalBodyPose(
    head = JointPoint(160f, 34f),
    neckBase = JointPoint(160f, 49f),
    leftShoulder = JointPoint(147f, 54f),
    rightShoulder = JointPoint(173f, 54f),
    leftElbow = JointPoint(140f, 78f),
    leftWrist = JointPoint(138f, 101f),
    rightElbow = JointPoint(180f, 78f),
    rightWrist = JointPoint(182f, 101f),
    leftHip = JointPoint(151f, 96f),
    rightHip = JointPoint(169f, 96f),
    leftKnee = JointPoint(149f, 126f),
    leftAnkle = JointPoint(149f, 153.5f),
    leftFoot = JointPoint(141f, 155.5f),
    rightKnee = JointPoint(171f, 126f),
    rightAnkle = JointPoint(171f, 153.5f),
    rightFoot = JointPoint(179f, 155.5f),
)

internal val frontalSeatedBasePose: FrontalBodyPose = FrontalBodyPose(
    head = JointPoint(160f, 46f),
    neckBase = JointPoint(160f, 60f),
    leftShoulder = JointPoint(147f, 65f),
    rightShoulder = JointPoint(173f, 65f),
    leftElbow = JointPoint(139f, 88f),
    leftWrist = JointPoint(144f, 108f),
    rightElbow = JointPoint(181f, 88f),
    rightWrist = JointPoint(176f, 108f),
    leftHip = JointPoint(150f, 108f),
    rightHip = JointPoint(170f, 108f),
    leftKnee = JointPoint(148f, 122f),
    leftAnkle = JointPoint(148f, 152.5f),
    leftFoot = JointPoint(141.5f, 155f),
    rightKnee = JointPoint(172f, 122f),
    rightAnkle = JointPoint(172f, 152.5f),
    rightFoot = JointPoint(178.5f, 155f),
)

internal fun DrawScope.drawFrontalFigure(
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
    val shadowRadiusX = ((maxShadowX - minShadowX) * 0.5f + 14f).coerceAtLeast(22f)
    drawOval(
        color = palette.figureShadow,
        topLeft = Offset(shadowCenterX - shadowRadiusX, ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 2.6f),
        size = Size(shadowRadiusX * 2f, 7.0f),
    )

    translate(left = FRONTAL_SHADOW_OFFSET_X, top = FRONTAL_SHADOW_OFFSET_Y) {
        drawFrontalBodyPass(
            pose = pose,
            activeBodyParts = frame.activeBodyParts,
            isShadow = true,
            reusablePath = reusablePath,
            palette = palette,
        )
    }

    drawFrontalBodyPass(
        pose = pose,
        activeBodyParts = frame.activeBodyParts,
        isShadow = false,
        reusablePath = reusablePath,
        palette = palette,
    )
}

private fun DrawScope.drawFrontalBodyPass(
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

    val isHorizontalSideLying = abs(pose.leftShoulder.x - pose.leftHip.x) >
        abs(pose.leftShoulder.y - pose.leftHip.y)

    // Back / bottom leg (matte continuous silhouette matching Profile — zero knee seam rings)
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

    // Left / top leg — seamless matte in upright stance, or subtle 2-pass silhouette when stacked
    // horizontally (Side Plank / Copenhagen / Side-Lying ER) so stacked legs separate cleanly.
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

    // Bottom support arm in horizontal side-lying renders behind torso in muted tone
    val rightArmColor = colorFor(FrontalBodyPart.RIGHT_ARM, isRecessed = isHorizontalSideLying)
    if (isHorizontalSideLying) {
        drawFrontalArmChain(
            shoulder = pose.rightShoulder,
            elbow = pose.rightElbow,
            wrist = pose.rightWrist,
            hand = pose.rightHand,
            fillColor = rightArmColor,
            outlineColor = null,
            reusablePath = reusablePath,
        )
    }

    // Smooth organic matte torso + neck + head (identical visual DNA to Profile & Isometric Corner)
    drawContouredFrontalTorso(
        pose = pose,
        fillColor = colorFor(FrontalBodyPart.TORSO),
        reusablePath = reusablePath,
    )

    val neckColor = colorFor(FrontalBodyPart.HEAD_NECK)
    drawFrontalSegment(
        start = pose.neckBase,
        end = pose.head,
        strokeWidth = 7.8f,
        color = neckColor,
    )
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

    // Foreground arms — Profile's exact 2-pass seamless contour (zero elbow seam rings!)
    val leftArmColor = colorFor(FrontalBodyPart.LEFT_ARM)
    val armOutlineColor = if (isShadow) null else palette.figureOutline
    drawFrontalArmChain(
        shoulder = pose.leftShoulder,
        elbow = pose.leftElbow,
        wrist = pose.leftWrist,
        hand = pose.leftHand,
        fillColor = leftArmColor,
        outlineColor = armOutlineColor,
        reusablePath = reusablePath,
    )
    if (!isHorizontalSideLying) {
        drawFrontalArmChain(
            shoulder = pose.rightShoulder,
            elbow = pose.rightElbow,
            wrist = pose.rightWrist,
            hand = pose.rightHand,
            fillColor = rightArmColor,
            outlineColor = armOutlineColor,
            reusablePath = reusablePath,
        )
    }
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
        drawFrontalSegment(hip, knee, 9.8f + FRONTAL_OUTLINE_BOOST, outlineColor)
        drawFrontalSegment(knee, ankle, 8.4f + FRONTAL_OUTLINE_BOOST, outlineColor)
        drawBalancedAnatomicalFoot(
            ankle = ankle,
            rawFoot = foot,
            heelRadius = 3.8f + FRONTAL_OUTLINE_BOOST * 0.5f,
            toeRadius = 1.9f + FRONTAL_OUTLINE_BOOST * 0.5f,
            color = outlineColor,
            reusablePath = reusablePath,
        )
    }
    drawFrontalSegment(hip, knee, 9.8f, thighColor)
    drawFrontalSegment(knee, ankle, 8.4f, shinColor)
    drawBalancedAnatomicalFoot(
        ankle = ankle,
        rawFoot = foot,
        heelRadius = 3.8f,
        toeRadius = 1.9f,
        color = shinColor,
        reusablePath = reusablePath,
    )
}

private fun DrawScope.drawFrontalArmChain(
    shoulder: JointPoint,
    elbow: JointPoint,
    wrist: JointPoint,
    hand: JointPoint?,
    fillColor: Color,
    outlineColor: Color?,
    reusablePath: Path,
) {
    if (outlineColor != null) {
        drawFrontalSegment(shoulder, elbow, 8.4f + FRONTAL_OUTLINE_BOOST, outlineColor)
        drawFrontalSegment(elbow, wrist, 7.6f + FRONTAL_OUTLINE_BOOST, outlineColor)
        if (hand != null) {
            drawBalancedAnatomicalHand(
                wrist = wrist,
                rawHand = hand,
                wristRadius = 3.6f + FRONTAL_OUTLINE_BOOST * 0.5f,
                fingerRadius = 2.1f + FRONTAL_OUTLINE_BOOST * 0.5f,
                color = outlineColor,
                reusablePath = reusablePath,
            )
        }
    }
    drawFrontalSegment(shoulder, elbow, 8.4f, fillColor)
    drawFrontalSegment(elbow, wrist, 7.6f, fillColor)
    if (hand != null) {
        drawBalancedAnatomicalHand(
            wrist = wrist,
            rawHand = hand,
            wristRadius = 3.6f,
            fingerRadius = 2.1f,
            color = fillColor,
            reusablePath = reusablePath,
        )
    }
}

private fun DrawScope.drawContouredFrontalTorso(
    pose: FrontalBodyPose,
    fillColor: Color,
    reusablePath: Path,
) {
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

    val shMidX = (pose.leftShoulder.x + pose.rightShoulder.x) * 0.5f
    val shMidY = (pose.leftShoulder.y + pose.rightShoulder.y) * 0.5f
    val hipMidX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val hipMidY = (pose.leftHip.y + pose.rightHip.y) * 0.5f

    val spineDx = hipMidX - shMidX
    val spineDy = hipMidY - shMidY
    val spineLen = hypot(spineDx, spineDy).coerceAtLeast(1f)
    val spUx = spineDx / spineLen
    val spUy = spineDy / spineLen

    val shPad = 1.6f
    val hipPad = 2.0f
    val lShX = pose.leftShoulder.x - shUx * shPad
    val lShY = pose.leftShoulder.y - shUy * shPad
    val rShX = pose.rightShoulder.x + shUx * shPad
    val rShY = pose.rightShoulder.y + shUy * shPad
    val rHipX = pose.rightHip.x + hipUx * hipPad
    val rHipY = pose.rightHip.y + hipUy * hipPad
    val lHipX = pose.leftHip.x - hipUx * hipPad
    val lHipY = pose.leftHip.y - hipUy * hipPad

    val waistTaper = shLen * FRONTAL_WAIST_TAPER_RATIO
    val rWaistX = (rShX * 0.42f + rHipX * 0.58f) - shUx * waistTaper
    val rWaistY = (rShY * 0.42f + rHipY * 0.58f) - shUy * waistTaper
    val lWaistX = (lShX * 0.42f + lHipX * 0.58f) + shUx * waistTaper
    val lWaistY = (lShY * 0.42f + lHipY * 0.58f) + shUy * waistTaper

    val topCapX = shMidX - spUx * 2.6f
    val topCapY = shMidY - spUy * 2.6f
    val botCapX = hipMidX + spUx * 2.8f
    val botCapY = hipMidY + spUy * 2.8f

    reusablePath.reset()
    reusablePath.moveTo(lShX, lShY)
    reusablePath.quadraticTo(topCapX, topCapY, rShX, rShY)
    reusablePath.quadraticTo(rWaistX, rWaistY, rHipX, rHipY)
    reusablePath.quadraticTo(botCapX, botCapY, lHipX, lHipY)
    reusablePath.quadraticTo(lWaistX, lWaistY, lShX, lShY)
    reusablePath.close()

    drawPath(path = reusablePath, color = fillColor)
    drawPath(path = reusablePath, color = fillColor, style = FrontalTorsoEdgeStroke)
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
    val shift = clampedTurn * 6.8f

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
