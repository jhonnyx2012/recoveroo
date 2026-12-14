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

private const val FRONTAL_HEAD_RADIUS = 11.2f
private const val FRONTAL_OUTLINE_BOOST = 1.4f
private const val FRONTAL_SHADOW_OFFSET_X = 1.5f
private const val FRONTAL_SHADOW_OFFSET_Y = 2.2f

private val FrontalTorsoJoinStroke = Stroke(
    width = 9.0f,
    join = StrokeJoin.Round,
    cap = StrokeCap.Round,
)
private val FrontalHeadTurnStroke = Stroke(width = 2.0f, cap = StrokeCap.Round)

internal val frontalStandingBasePose: FrontalBodyPose = FrontalBodyPose(
    head = JointPoint(160f, 36f),
    neckBase = JointPoint(160f, 52f),
    leftShoulder = JointPoint(144f, 56f),
    rightShoulder = JointPoint(176f, 56f),
    leftElbow = JointPoint(138f, 80f),
    leftWrist = JointPoint(136f, 102f),
    rightElbow = JointPoint(182f, 80f),
    rightWrist = JointPoint(184f, 102f),
    leftHip = JointPoint(149f, 98f),
    rightHip = JointPoint(171f, 98f),
    leftKnee = JointPoint(147f, 127f),
    leftAnkle = JointPoint(147f, 153.5f),
    leftFoot = JointPoint(138.5f, 155.5f),
    rightKnee = JointPoint(173f, 127f),
    rightAnkle = JointPoint(173f, 153.5f),
    rightFoot = JointPoint(181.5f, 155.5f),
)

internal val frontalSeatedBasePose: FrontalBodyPose = FrontalBodyPose(
    head = JointPoint(160f, 48f),
    neckBase = JointPoint(160f, 64f),
    leftShoulder = JointPoint(144f, 68f),
    rightShoulder = JointPoint(176f, 68f),
    leftElbow = JointPoint(136f, 92f),
    leftWrist = JointPoint(134f, 114f),
    rightElbow = JointPoint(184f, 92f),
    rightWrist = JointPoint(186f, 114f),
    leftHip = JointPoint(148f, 110f),
    rightHip = JointPoint(172f, 110f),
    leftKnee = JointPoint(142f, 126f),
    leftAnkle = JointPoint(142f, 153.5f),
    leftFoot = JointPoint(134.5f, 155.5f),
    rightKnee = JointPoint(178f, 126f),
    rightAnkle = JointPoint(178f, 153.5f),
    rightFoot = JointPoint(185.5f, 155.5f),
)

internal fun DrawScope.drawFrontalFigure(
    frame: EvaluatedFrontalFrame,
    reusablePath: Path,
    palette: AppPalette,
) {
    val pose = frame.pose
    val centerX = (pose.leftHip.x + pose.rightHip.x) * 0.5f
    val shadowRadiusX = (abs(pose.rightAnkle.x - pose.leftAnkle.x) * 0.5f + 16f).coerceAtLeast(24f)
    drawOval(
        color = palette.figureShadow,
        topLeft = Offset(centerX - shadowRadiusX, ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 2.8f),
        size = Size(shadowRadiusX * 2f, 7.6f),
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

    // Legs & anatomical feet
    drawFrontalSegment(pose.leftHip, pose.leftKnee, 10.8f, colorFor(FrontalBodyPart.LEFT_THIGH))
    drawFrontalSegment(pose.leftKnee, pose.leftAnkle, 9.2f, leftShinColor)
    drawBalancedAnatomicalFoot(
        ankle = pose.leftAnkle,
        rawFoot = pose.leftFoot,
        heelRadius = 4.0f,
        toeRadius = 2.0f,
        color = leftShinColor,
        reusablePath = reusablePath,
    )

    drawFrontalSegment(pose.rightHip, pose.rightKnee, 10.8f, colorFor(FrontalBodyPart.RIGHT_THIGH))
    drawFrontalSegment(pose.rightKnee, pose.rightAnkle, 9.2f, rightShinColor)
    drawBalancedAnatomicalFoot(
        ankle = pose.rightAnkle,
        rawFoot = pose.rightFoot,
        heelRadius = 4.0f,
        toeRadius = 2.0f,
        color = rightShinColor,
        reusablePath = reusablePath,
    )

    // Separated-shoulder & separated-hip rounded trapezoid torso
    val torsoColor = colorFor(FrontalBodyPart.TORSO)
    reusablePath.reset()
    reusablePath.moveTo(pose.leftShoulder.x, pose.leftShoulder.y)
    reusablePath.lineTo(pose.rightShoulder.x, pose.rightShoulder.y)
    reusablePath.lineTo(pose.rightHip.x, pose.rightHip.y)
    reusablePath.lineTo(pose.leftHip.x, pose.leftHip.y)
    reusablePath.close()
    drawPath(path = reusablePath, color = torsoColor)
    drawPath(path = reusablePath, color = torsoColor, style = FrontalTorsoJoinStroke)

    // Neck & head
    val neckColor = colorFor(FrontalBodyPart.HEAD_NECK)
    drawFrontalSegment(pose.neckBase, pose.head, 8.2f, neckColor)
    drawCircle(
        color = neckColor,
        radius = FRONTAL_HEAD_RADIUS,
        center = Offset(pose.head.x, pose.head.y),
    )
    if (!isShadow && abs(pose.headTurnOffset) > 0.08f) {
        val clampedTurn = pose.headTurnOffset.coerceIn(-1f, 1f)
        drawCircle(
            color = palette.canvas.copy(alpha = 0.85f),
            radius = 2.1f,
            center = Offset(pose.head.x + clampedTurn * 5.2f, pose.head.y),
            style = FrontalHeadTurnStroke,
        )
    }

    // Left & right arms with foreground outline boost so arms read cleanly across torso
    val leftArmColor = colorFor(FrontalBodyPart.LEFT_ARM)
    val rightArmColor = colorFor(FrontalBodyPart.RIGHT_ARM)
    if (!isShadow) {
        drawFrontalSegment(pose.leftShoulder, pose.leftElbow, 9.6f + FRONTAL_OUTLINE_BOOST, palette.figureOutline)
        drawFrontalSegment(pose.leftElbow, pose.leftWrist, 8.6f + FRONTAL_OUTLINE_BOOST, palette.figureOutline)
        drawFrontalSegment(pose.rightShoulder, pose.rightElbow, 9.6f + FRONTAL_OUTLINE_BOOST, palette.figureOutline)
        drawFrontalSegment(pose.rightElbow, pose.rightWrist, 8.6f + FRONTAL_OUTLINE_BOOST, palette.figureOutline)
    }
    drawFrontalSegment(pose.leftShoulder, pose.leftElbow, 9.6f, leftArmColor)
    drawFrontalSegment(pose.leftElbow, pose.leftWrist, 8.6f, leftArmColor)
    drawFrontalSegment(pose.rightShoulder, pose.rightElbow, 9.6f, rightArmColor)
    drawFrontalSegment(pose.rightElbow, pose.rightWrist, 8.6f, rightArmColor)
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
