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

private const val FRONTAL_HEAD_RADIUS = 9.8f
private const val FRONTAL_OUTLINE_BOOST = 1.8f
private const val FRONTAL_SHADOW_OFFSET_X = 1.4f
private const val FRONTAL_SHADOW_OFFSET_Y = 2.0f
private const val FRONTAL_WAIST_TAPER_RATIO = 0.14f

private val FrontalTorsoOutlineStroke = Stroke(
    width = 1.5f,
    join = StrokeJoin.Round,
    cap = StrokeCap.Round,
)
private val FrontalHeadOutlineStroke = Stroke(width = 1.4f)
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
    fun colorFor(part: FrontalBodyPart): Color = when {
        isShadow -> palette.figureShadow
        part in activeBodyParts -> palette.secondary
        else -> palette.figureBody
    }

    val leftShinColor = colorFor(FrontalBodyPart.LEFT_SHIN)
    val rightShinColor = colorFor(FrontalBodyPart.RIGHT_SHIN)

    // Sleek tapered legs & sculpted anatomical feet (matching Profile aesthetic)
    drawOutlinedFrontalSegment(
        start = pose.leftHip,
        end = pose.leftKnee,
        strokeWidth = 8.8f,
        fillColor = colorFor(FrontalBodyPart.LEFT_THIGH),
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawOutlinedFrontalSegment(
        start = pose.leftKnee,
        end = pose.leftAnkle,
        strokeWidth = 7.4f,
        fillColor = leftShinColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawBalancedAnatomicalFoot(
        ankle = pose.leftAnkle,
        rawFoot = pose.leftFoot,
        heelRadius = 3.6f,
        toeRadius = 1.9f,
        color = leftShinColor,
        reusablePath = reusablePath,
    )

    drawOutlinedFrontalSegment(
        start = pose.rightHip,
        end = pose.rightKnee,
        strokeWidth = 8.8f,
        fillColor = colorFor(FrontalBodyPart.RIGHT_THIGH),
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawOutlinedFrontalSegment(
        start = pose.rightKnee,
        end = pose.rightAnkle,
        strokeWidth = 7.4f,
        fillColor = rightShinColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawBalancedAnatomicalFoot(
        ankle = pose.rightAnkle,
        rawFoot = pose.rightFoot,
        heelRadius = 3.6f,
        toeRadius = 1.9f,
        color = rightShinColor,
        reusablePath = reusablePath,
    )

    // Orientation-invariant contoured athletic torso (works upright, tilted, AND horizontal Side Plank!)
    drawContouredFrontalTorso(
        pose = pose,
        fillColor = colorFor(FrontalBodyPart.TORSO),
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
        reusablePath = reusablePath,
    )

    // Sleek neck & head with artist-mannequin meridian turn cue (zero cyclops dot!)
    val neckColor = colorFor(FrontalBodyPart.HEAD_NECK)
    drawOutlinedFrontalSegment(
        start = pose.neckBase,
        end = pose.head,
        strokeWidth = 6.2f,
        fillColor = neckColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawCircle(
        color = neckColor,
        radius = FRONTAL_HEAD_RADIUS,
        center = Offset(pose.head.x, pose.head.y),
    )
    if (!isShadow) {
        drawCircle(
            color = palette.figureOutline,
            radius = FRONTAL_HEAD_RADIUS,
            center = Offset(pose.head.x, pose.head.y),
            style = FrontalHeadOutlineStroke,
        )
        if (abs(pose.headTurnOffset) > 0.06f) {
            drawHeadMeridianCue(
                pose = pose,
                reusablePath = reusablePath,
                color = palette.canvas.copy(alpha = 0.58f),
            )
        }
    }

    // Sleek foreground arms with crisp outline separation across torso
    val leftArmColor = colorFor(FrontalBodyPart.LEFT_ARM)
    val rightArmColor = colorFor(FrontalBodyPart.RIGHT_ARM)
    drawOutlinedFrontalSegment(
        start = pose.leftShoulder,
        end = pose.leftElbow,
        strokeWidth = 7.2f,
        fillColor = leftArmColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawOutlinedFrontalSegment(
        start = pose.leftElbow,
        end = pose.leftWrist,
        strokeWidth = 6.2f,
        fillColor = leftArmColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawOutlinedFrontalSegment(
        start = pose.rightShoulder,
        end = pose.rightElbow,
        strokeWidth = 7.2f,
        fillColor = rightArmColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
    drawOutlinedFrontalSegment(
        start = pose.rightElbow,
        end = pose.rightWrist,
        strokeWidth = 6.2f,
        fillColor = rightArmColor,
        outlineColor = palette.figureOutline,
        isShadow = isShadow,
    )
}

private fun DrawScope.drawContouredFrontalTorso(
    pose: FrontalBodyPose,
    fillColor: Color,
    outlineColor: Color,
    isShadow: Boolean,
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

    // Small shoulder & hip cap extensions along local axes for natural rounded volume
    val shPad = 2.0f
    val hipPad = 2.4f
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

    val topCapX = shMidX - spUx * 3.0f
    val topCapY = shMidY - spUy * 3.0f
    val botCapX = hipMidX + spUx * 3.4f
    val botCapY = hipMidY + spUy * 3.4f

    reusablePath.reset()
    reusablePath.moveTo(lShX, lShY)
    reusablePath.quadraticTo(topCapX, topCapY, rShX, rShY)
    reusablePath.quadraticTo(rWaistX, rWaistY, rHipX, rHipY)
    reusablePath.quadraticTo(botCapX, botCapY, lHipX, lHipY)
    reusablePath.quadraticTo(lWaistX, lWaistY, lShX, lShY)
    reusablePath.close()

    drawPath(path = reusablePath, color = fillColor)
    if (!isShadow) {
        drawPath(path = reusablePath, color = outlineColor, style = FrontalTorsoOutlineStroke)
    }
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
    // Right perpendicular to head-up axis
    val rightX = -upY
    val rightY = upX

    val radius = FRONTAL_HEAD_RADIUS * 0.86f
    val shift = clampedTurn * 6.4f

    reusablePath.reset()
    // Vertical meridian arc sweeping smoothly left/right as head rotates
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
    // Subtle brow-level horizontal arc completing the classic artist-mannequin cross-hair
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

private fun DrawScope.drawOutlinedFrontalSegment(
    start: JointPoint,
    end: JointPoint,
    strokeWidth: Float,
    fillColor: Color,
    outlineColor: Color,
    isShadow: Boolean,
) {
    if (!isShadow) {
        drawLine(
            color = outlineColor,
            start = Offset(start.x, start.y),
            end = Offset(end.x, end.y),
            strokeWidth = strokeWidth + FRONTAL_OUTLINE_BOOST,
            cap = StrokeCap.Round,
        )
    }
    drawLine(
        color = fillColor,
        start = Offset(start.x, start.y),
        end = Offset(end.x, end.y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
}
