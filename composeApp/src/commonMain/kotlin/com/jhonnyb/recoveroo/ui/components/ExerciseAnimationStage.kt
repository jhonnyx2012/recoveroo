package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import com.jhonnyb.recoveroo.domain.model.BodyPose
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.ExerciseBodyPart
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.PROFILE_HAND_LENGTH
import com.jhonnyb.recoveroo.ui.animation.drawAnatomicalHeelFoot
import com.jhonnyb.recoveroo.ui.animation.drawEquipmentPropsBehindFigure
import com.jhonnyb.recoveroo.ui.animation.drawEquipmentPropsBetweenLimbs
import com.jhonnyb.recoveroo.ui.animation.drawEquipmentPropsInFrontOfFigure
import com.jhonnyb.recoveroo.ui.animation.drawFrontalEquipmentPropsBehindFigure
import com.jhonnyb.recoveroo.ui.animation.drawFrontalEquipmentPropsInFrontOfFigure
import com.jhonnyb.recoveroo.ui.animation.drawFrontalFigure
import com.jhonnyb.recoveroo.ui.animation.drawIsometricCornerFigure
import com.jhonnyb.recoveroo.ui.animation.drawIsometricPullArrow
import com.jhonnyb.recoveroo.ui.animation.drawOptionOneHand
import com.jhonnyb.recoveroo.ui.animation.drawSculptedCalf
import com.jhonnyb.recoveroo.ui.animation.drawStageSurfaceBackground
import com.jhonnyb.recoveroo.ui.animation.drawTaperedCapsule
import com.jhonnyb.recoveroo.ui.animation.palmContourColorFor
import com.jhonnyb.recoveroo.ui.animation.resolveGroundedFootPair
import com.jhonnyb.recoveroo.ui.animation.resolveProfileFlatBlend
import com.jhonnyb.recoveroo.ui.animation.resolveProfileHandPosture
import com.jhonnyb.recoveroo.ui.animation.resolveProfileHandTip
import com.jhonnyb.recoveroo.ui.animation.resolveProfilePalmSign
import com.jhonnyb.recoveroo.ui.animation.supportsFlatFloorGrounding
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

private const val FOREGROUND_OUTLINE_BOOST = 1.4f
private const val HEAD_RADIUS = 11.5f
private const val SHADOW_OFFSET_X = 1.5f
private const val SHADOW_OFFSET_Y = 2.2f

private val SpineStrokeBase = Stroke(width = 14.2f, cap = StrokeCap.Round)

@Composable
fun ExerciseAnimationStage(
    mediaKey: String,
    peakHoldRatio: Float,
    activeSide: ExerciseSide,
    cycleProgressProvider: () -> Float,
    modifier: Modifier = Modifier,
    figureScale: Float = 1f,
) {
    val palette = LocalAppPalette.current
    val spec = remember(mediaKey) { ExerciseChoreographyCatalog.resolveSpec(mediaKey) }
    val bounds = remember(mediaKey) { ExerciseChoreographyCatalog.resolveBounds(mediaKey) }
    val groupDimensions = remember(spec.scaleGroup) {
        ExerciseChoreographyCatalog.unifiedGroupDimensions[spec.scaleGroup]
            ?: (bounds.width to bounds.height)
    }
    val spinePath = remember { Path() }
    val reusablePath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(palette.surfaceVariant),
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        if (canvasWidth <= 0f || canvasHeight <= 0f) return@Canvas

        val cycleProgress = cycleProgressProvider()
        val uniformScale = min(
            canvasWidth / groupDimensions.first,
            canvasHeight / groupDimensions.second,
        ) * figureScale.coerceIn(0.6f, 1.0f)
        // Core-anchored horizontal centering: keep the person's torso dead-center on asymmetric
        // exercises (Bird Dog Leg Only, Child's Pose), clamped safely so full bounds never clip.
        val halfVisibleSpan = (canvasWidth / uniformScale) * 0.5f - 6f
        val minAllowedCenterX = bounds.left + bounds.width - halfVisibleSpan
        val maxAllowedCenterX = bounds.left + halfVisibleSpan
        val figureCenterX = if (minAllowedCenterX <= maxAllowedCenterX) {
            bounds.coreCenterX.coerceIn(minAllowedCenterX, maxAllowedCenterX)
        } else {
            bounds.centerX
        }
        val figureCenterY = bounds.top + bounds.height * 0.5f
        val translateX = canvasWidth * 0.5f - figureCenterX * uniformScale
        val translateY = canvasHeight * 0.5f - figureCenterY * uniformScale
        val visibleLeft = -translateX / uniformScale + 8f
        val visibleRight = (canvasWidth - translateX) / uniformScale - 8f
        val visibleTop = -translateY / uniformScale + 4f

        translate(left = translateX, top = translateY) {
            scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero) {
                val mirrorPivot = Offset(figureCenterX, 0f)
                if (spec.isFrontalRig) {
                    val frontalFrame = ExercisePoseEvaluator.evaluateFrontalFrame(
                        spec = spec,
                        cycleProgress = cycleProgress,
                        peakHoldRatio = peakHoldRatio,
                        activeSide = activeSide,
                    )
                    val horizontalScale = if (frontalFrame.shouldMirrorHorizontally) -1f else 1f
                    scale(scaleX = horizontalScale, scaleY = 1f, pivot = mirrorPivot) {
                        drawStageSurfaceBackground(
                            spec = spec,
                            bounds = bounds,
                            visibleLeft = visibleLeft,
                            visibleRight = visibleRight,
                            visibleTop = visibleTop,
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                        drawFrontalEquipmentPropsBehindFigure(
                            props = spec.equipmentProps,
                            pose = frontalFrame.pose,
                            isLimbSwapped = frontalFrame.isLimbSwapped,
                            palette = palette,
                        )
                        drawFrontalFigure(
                            spec = spec,
                            frame = frontalFrame,
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                        drawFrontalEquipmentPropsInFrontOfFigure(
                            props = spec.equipmentProps,
                            pose = frontalFrame.pose,
                            isLimbSwapped = frontalFrame.isLimbSwapped,
                            palette = palette,
                        )
                    }
                    return@scale
                }

                val frame = ExercisePoseEvaluator.evaluateFrame(
                    spec = spec,
                    cycleProgress = cycleProgress,
                    peakHoldRatio = peakHoldRatio,
                    activeSide = activeSide,
                )
                val horizontalScale = if (frame.shouldMirrorHorizontally) -1f else 1f
                scale(scaleX = horizontalScale, scaleY = 1f, pivot = mirrorPivot) {
                    drawStageSurfaceBackground(
                        spec = spec,
                        bounds = bounds,
                        visibleLeft = visibleLeft,
                        visibleRight = visibleRight,
                        visibleTop = visibleTop,
                        reusablePath = reusablePath,
                        palette = palette,
                    )
                    drawEquipmentPropsBehindFigure(
                        props = spec.equipmentProps,
                        pose = frame.pose,
                        isLimbSwapped = frame.isLimbSwapped,
                        reusablePath = reusablePath,
                        palette = palette,
                    )

                    if (spec.stageSurface == StageSurface.ISOMETRIC_CORNER_MAT) {
                        translate(left = SHADOW_OFFSET_X, top = SHADOW_OFFSET_Y) {
                            drawIsometricCornerFigure(
                                pose = frame.pose,
                                activeBodyParts = frame.activeBodyParts,
                                isShadow = true,
                                outlineBoost = 0f,
                                reusablePath = reusablePath,
                                palette = palette,
                            )
                        }
                        drawIsometricCornerFigure(
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
                            isShadow = false,
                            outlineBoost = FOREGROUND_OUTLINE_BOOST,
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                        drawIsometricPullArrow(
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                    } else {
                        drawContactShadow(
                            spec = spec,
                            pose = frame.pose,
                            palette = palette,
                        )
                        translate(left = SHADOW_OFFSET_X, top = SHADOW_OFFSET_Y) {
                            drawBackAndTorso(
                                spec = spec,
                                pose = frame.pose,
                                activeBodyParts = frame.activeBodyParts,
                                isLimbSwapped = frame.isLimbSwapped,
                                isShadow = true,
                                spinePath = spinePath,
                                footPath = reusablePath,
                                palette = palette,
                                colorFor = { _, _ -> palette.figureShadow },
                            )
                            drawNearLeg(
                                spec = spec,
                                pose = frame.pose,
                                widthBoost = 0f,
                                footPath = reusablePath,
                                colorFor = { palette.figureShadow },
                            )
                            drawNearArm(
                                spec = spec,
                                pose = frame.pose,
                                activeBodyParts = frame.activeBodyParts,
                                isLimbSwapped = frame.isLimbSwapped,
                                isShadow = true,
                                widthBoost = 0f,
                                handPath = reusablePath,
                                palette = palette,
                                colorFor = { palette.figureShadow },
                            )
                        }
                        drawBackAndTorso(
                            spec = spec,
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
                            isLimbSwapped = frame.isLimbSwapped,
                            isShadow = false,
                            spinePath = spinePath,
                            footPath = reusablePath,
                            palette = palette,
                            colorFor = { part, isFar ->
                                when {
                                    part == null -> palette.figureBody
                                    part in frame.activeBodyParts -> palette.secondary
                                    isFar -> palette.figureBack
                                    else -> palette.figureBody
                                }
                            },
                        )
                        drawEquipmentPropsBetweenLimbs(
                            props = spec.equipmentProps,
                            pose = frame.pose,
                            isLimbSwapped = frame.isLimbSwapped,
                            reusablePath = reusablePath,
                            palette = palette,
                        )
                        if (spec.mediaKey == ExerciseMediaKeys.ISO_CALF_HOLD) {
                            val pulseAlpha = 0.16f + 0.14f * (0.5f + 0.5f * sin(cycleProgress * 2.0 * PI).toFloat())
                            drawLine(
                                color = palette.secondary.copy(alpha = pulseAlpha),
                                start = Offset(frame.pose.nearKnee.x, frame.pose.nearKnee.y),
                                end = Offset(frame.pose.nearAnkle.x, frame.pose.nearAnkle.y),
                                strokeWidth = 13.5f,
                                cap = StrokeCap.Round,
                            )
                        }
                        drawNearLeg(
                            spec = spec,
                            pose = frame.pose,
                            widthBoost = FOREGROUND_OUTLINE_BOOST,
                            footPath = reusablePath,
                            colorFor = { palette.figureOutline },
                        )
                        drawNearLeg(
                            spec = spec,
                            pose = frame.pose,
                            widthBoost = 0f,
                            footPath = reusablePath,
                            colorFor = { part ->
                                if (part in frame.activeBodyParts) palette.secondary else palette.figureBody
                            },
                        )
                        drawNearArm(
                            spec = spec,
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
                            isLimbSwapped = frame.isLimbSwapped,
                            isShadow = false,
                            widthBoost = FOREGROUND_OUTLINE_BOOST,
                            handPath = reusablePath,
                            palette = palette,
                            colorFor = { palette.figureOutline },
                        )
                        drawNearArm(
                            spec = spec,
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
                            isLimbSwapped = frame.isLimbSwapped,
                            isShadow = false,
                            widthBoost = 0f,
                            handPath = reusablePath,
                            palette = palette,
                            colorFor = { part ->
                                if (part in frame.activeBodyParts) palette.secondary else palette.figureBody
                            },
                        )
                        drawEquipmentPropsInFrontOfFigure(
                            props = spec.equipmentProps,
                            pose = frame.pose,
                            isLimbSwapped = frame.isLimbSwapped,
                            palette = palette,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawContactShadow(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    palette: AppPalette,
) {
    if (spec.stageSurface == StageSurface.OVERHEAD_MAT) return
    val hasDumbbells = spec.equipmentProps.any { it is StageEquipmentProp.Dumbbells }
    val hasStepProp = spec.equipmentProps.any { it is StageEquipmentProp.StepOrStairs }
    val isGroundedStanding = spec.stageSurface == StageSurface.WALL_LEFT ||
        spec.stageSurface == StageSurface.BENCH_SEATED ||
        spec.stageSurface == StageSurface.BENCH_REAR ||
        spec.stageSurface == StageSurface.STEP_LOW ||
        hasDumbbells ||
        hasStepProp
    val centerX = when {
        spec.stageSurface == StageSurface.BENCH_SEATED -> 160f
        spec.stageSurface == StageSurface.BENCH_REAR -> 168f
        spec.stageSurface == StageSurface.BENCH_LONG -> 110f
        spec.stageSurface == StageSurface.WALL_LEFT && !hasStepProp -> 150f
        spec.stageSurface == StageSurface.STEP_LOW || hasDumbbells || hasStepProp -> pose.nearAnkle.x
        else -> (pose.hip.x + pose.shoulder.x) * 0.5f
    }
    val centerY = if (spec.stageSurface == StageSurface.PERSPECTIVE_MAT) {
        max(pose.hip.y, pose.shoulder.y) + 10f
    } else {
        ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y + 1f
    }
    val radiusX = when {
        spec.stageSurface == StageSurface.BENCH_LONG -> 58f
        isGroundedStanding -> 18f
        else -> max(32f, abs(pose.shoulder.x - pose.hip.x) * 0.8f + 16f)
    }
    drawOval(
        color = palette.figureShadow,
        topLeft = Offset(centerX - radiusX, centerY - 3.8f),
        size = Size(radiusX * 2f, 7.6f),
    )
}

private fun DrawScope.drawBackAndTorso(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    activeBodyParts: Set<ExerciseBodyPart>,
    isLimbSwapped: Boolean,
    isShadow: Boolean,
    spinePath: Path,
    footPath: Path,
    palette: AppPalette,
    colorFor: (ExerciseBodyPart?, Boolean) -> Color,
) {
    val farShinColor = colorFor(ExerciseBodyPart.FAR_SHIN, true)
    val (farAnkle, farFoot) = resolveGroundedFootPair(
        ankle = pose.farAnkle,
        foot = pose.farFoot,
        heelRadius = 2.90f,
        toeRadius = 1.90f,
        outlinePad = 0f,
        allowFloorGrounding = spec.stageSurface.supportsFlatFloorGrounding(),
    )
    drawTaperedCapsule(
        start = pose.hip,
        end = pose.farKnee,
        startRadius = 5.8f,
        endRadius = 4.3f,
        color = colorFor(ExerciseBodyPart.FAR_THIGH, true),
        reusablePath = footPath,
    )
    drawSculptedCalf(
        knee = pose.farKnee,
        ankle = farAnkle,
        foot = farFoot,
        kneeRadius = 4.2f,
        calfBulgeRadius = 4.85f,
        ankleRadius = 2.90f,
        color = farShinColor,
        symmetric = false,
        reusablePath = footPath,
    )
    drawAnatomicalHeelFoot(
        ankle = farAnkle,
        rawFoot = farFoot,
        heelRadius = 2.90f,
        toeRadius = 1.90f,
        heelProjection = 1.5f,
        color = farShinColor,
        reusablePath = footPath,
    )
    val farArmColor = colorFor(ExerciseBodyPart.FAR_ARM, true)
    drawTaperedCapsule(
        start = pose.shoulder,
        end = pose.farElbow,
        startRadius = 4.25f,
        endRadius = 3.65f,
        color = farArmColor,
        reusablePath = footPath,
    )
    drawTaperedCapsule(
        start = pose.farElbow,
        end = pose.farWrist,
        startRadius = 3.6f,
        endRadius = 2.35f,
        color = farArmColor,
        reusablePath = footPath,
    )
    val farPosture = resolveProfileHandPosture(spec = spec, isNear = false, isLimbSwapped = isLimbSwapped)
    val farFlatBlend = resolveProfileFlatBlend(
        spec = spec,
        pose = pose,
        isNear = false,
        posture = farPosture,
        isLimbSwapped = isLimbSwapped,
    )
    val farHandTip = resolveProfileHandTip(
        spec = spec,
        pose = pose,
        isNear = false,
        posture = farPosture,
        flatBlend = farFlatBlend,
        handLength = PROFILE_HAND_LENGTH,
    )
    val farPalmSign = resolveProfilePalmSign(
        handDx = farHandTip.x - pose.farWrist.x,
        handDy = farHandTip.y - pose.farWrist.y,
        posture = farPosture,
        stageSurface = spec.stageSurface,
        wrist = pose.farWrist,
    )
    drawOptionOneHand(
        wrist = pose.farWrist,
        handTip = farHandTip,
        posture = farPosture,
        wristRadius = 2.4f,
        handLength = PROFILE_HAND_LENGTH,
        palmSign = farPalmSign,
        fillColor = farArmColor,
        contourCueColor = palmContourColorFor(ExerciseBodyPart.FAR_ARM in activeBodyParts, isShadow, palette),
        outlineBoost = 0f,
        reusablePath = footPath,
        flatBlend = farFlatBlend,
    )
    drawSegment(pose.shoulder, pose.head, 8.5f, colorFor(ExerciseBodyPart.NECK, false))

    spinePath.reset()
    spinePath.moveTo(pose.hip.x, pose.hip.y)
    spinePath.quadraticTo(
        pose.spineControl.x,
        pose.spineControl.y,
        pose.shoulder.x,
        pose.shoulder.y,
    )
    drawPath(
        path = spinePath,
        color = colorFor(ExerciseBodyPart.SPINE, false),
        style = SpineStrokeBase,
    )
    drawCircle(
        color = colorFor(null, false),
        radius = HEAD_RADIUS,
        center = pose.head.toOffset(),
    )
}

private fun DrawScope.drawNearLeg(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    widthBoost: Float,
    footPath: Path,
    colorFor: (ExerciseBodyPart) -> Color,
) {
    val nearShinColor = colorFor(ExerciseBodyPart.NEAR_SHIN)
    val pad = widthBoost * 0.5f
    val (nearAnkle, nearFoot) = resolveGroundedFootPair(
        ankle = pose.nearAnkle,
        foot = pose.nearFoot,
        heelRadius = 3.15f,
        toeRadius = 2.0f,
        outlinePad = FOREGROUND_OUTLINE_BOOST * 0.5f,
        allowFloorGrounding = spec.stageSurface.supportsFlatFloorGrounding(),
    )
    drawTaperedCapsule(
        start = pose.hip,
        end = pose.nearKnee,
        startRadius = 6.4f + pad,
        endRadius = 4.65f + pad,
        color = colorFor(ExerciseBodyPart.NEAR_THIGH),
        reusablePath = footPath,
    )
    drawSculptedCalf(
        knee = pose.nearKnee,
        ankle = nearAnkle,
        foot = nearFoot,
        kneeRadius = 4.55f + pad,
        calfBulgeRadius = 5.25f + pad,
        ankleRadius = 3.15f + pad,
        color = nearShinColor,
        symmetric = false,
        reusablePath = footPath,
    )
    drawAnatomicalHeelFoot(
        ankle = nearAnkle,
        rawFoot = nearFoot,
        heelRadius = 3.15f + pad,
        toeRadius = 2.0f + pad,
        heelProjection = 1.6f,
        color = nearShinColor,
        reusablePath = footPath,
    )
}

private fun DrawScope.drawNearArm(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    activeBodyParts: Set<ExerciseBodyPart>,
    isLimbSwapped: Boolean,
    isShadow: Boolean,
    widthBoost: Float,
    handPath: Path,
    palette: AppPalette,
    colorFor: (ExerciseBodyPart) -> Color,
) {
    val nearArmColor = colorFor(ExerciseBodyPart.NEAR_ARM)
    val pad = widthBoost * 0.5f
    drawTaperedCapsule(
        start = pose.shoulder,
        end = pose.nearElbow,
        startRadius = 4.45f + pad,
        endRadius = 3.85f + pad,
        color = nearArmColor,
        reusablePath = handPath,
    )
    drawTaperedCapsule(
        start = pose.nearElbow,
        end = pose.nearWrist,
        startRadius = 3.8f + pad,
        endRadius = 2.5f + pad,
        color = nearArmColor,
        reusablePath = handPath,
    )
    val nearPosture = resolveProfileHandPosture(spec = spec, isNear = true, isLimbSwapped = isLimbSwapped)
    val nearFlatBlend = resolveProfileFlatBlend(
        spec = spec,
        pose = pose,
        isNear = true,
        posture = nearPosture,
        isLimbSwapped = isLimbSwapped,
    )
    val nearHandTip = resolveProfileHandTip(
        spec = spec,
        pose = pose,
        isNear = true,
        posture = nearPosture,
        flatBlend = nearFlatBlend,
        handLength = PROFILE_HAND_LENGTH,
    )
    val nearPalmSign = resolveProfilePalmSign(
        handDx = nearHandTip.x - pose.nearWrist.x,
        handDy = nearHandTip.y - pose.nearWrist.y,
        posture = nearPosture,
        stageSurface = spec.stageSurface,
        wrist = pose.nearWrist,
    )
    drawOptionOneHand(
        wrist = pose.nearWrist,
        handTip = nearHandTip,
        posture = nearPosture,
        wristRadius = 2.5f,
        handLength = PROFILE_HAND_LENGTH,
        palmSign = nearPalmSign,
        fillColor = nearArmColor,
        contourCueColor = if (widthBoost > 0f) {
            null
        } else {
            palmContourColorFor(ExerciseBodyPart.NEAR_ARM in activeBodyParts, isShadow, palette)
        },
        outlineBoost = widthBoost,
        reusablePath = handPath,
        flatBlend = nearFlatBlend,
    )
}

private fun DrawScope.drawSegment(
    start: JointPoint,
    end: JointPoint,
    strokeWidth: Float,
    color: Color,
) {
    drawLine(
        color = color,
        start = start.toOffset(),
        end = end.toOffset(),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
}

private fun JointPoint.toOffset(): Offset = Offset(x, y)

@Preview(widthDp = 420, heightDp = 240)
@Composable
private fun ExerciseAnimationStagePreview() {
    AppTheme {
        ExerciseAnimationStage(
            mediaKey = ExerciseMediaKeys.HAMSTRING_BRIDGE,
            peakHoldRatio = 0.30f,
            activeSide = ExerciseSide.LEFT,
            cycleProgressProvider = { 0.5f },
        )
    }
}
