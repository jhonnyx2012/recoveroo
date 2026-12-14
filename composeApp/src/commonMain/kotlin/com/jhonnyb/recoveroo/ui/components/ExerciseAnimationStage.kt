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
import com.jhonnyb.recoveroo.ui.animation.deriveDefaultHandTip
import com.jhonnyb.recoveroo.ui.animation.drawBalancedAnatomicalFoot
import com.jhonnyb.recoveroo.ui.animation.drawEquipmentPropsBehindFigure
import com.jhonnyb.recoveroo.ui.animation.drawEquipmentPropsBetweenLimbs
import com.jhonnyb.recoveroo.ui.animation.drawEquipmentPropsInFrontOfFigure
import com.jhonnyb.recoveroo.ui.animation.drawFrontalEquipmentPropsBehindFigure
import com.jhonnyb.recoveroo.ui.animation.drawFrontalEquipmentPropsInFrontOfFigure
import com.jhonnyb.recoveroo.ui.animation.drawFrontalFigure
import com.jhonnyb.recoveroo.ui.animation.drawIsometricCornerFigure
import com.jhonnyb.recoveroo.ui.animation.drawIsometricPullArrow
import com.jhonnyb.recoveroo.ui.animation.drawOptionOneHand
import com.jhonnyb.recoveroo.ui.animation.drawStageSurfaceBackground
import com.jhonnyb.recoveroo.ui.animation.drawTaperedCapsule
import com.jhonnyb.recoveroo.ui.animation.palmContourColorFor
import com.jhonnyb.recoveroo.ui.animation.resolveProfileHandPosture
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val FOREGROUND_OUTLINE_BOOST = 1.4f
private const val HEAD_RADIUS = 11.5f
private const val SHADOW_OFFSET_X = 1.5f
private const val SHADOW_OFFSET_Y = 2.2f

private val SpineStrokeBase = Stroke(width = 14.5f, cap = StrokeCap.Round)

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
                                isShadow = true,
                                spinePath = spinePath,
                                footPath = reusablePath,
                                palette = palette,
                                colorFor = { _, _ -> palette.figureShadow },
                            )
                            drawNearLimbs(
                                spec = spec,
                                pose = frame.pose,
                                activeBodyParts = frame.activeBodyParts,
                                isShadow = true,
                                widthBoost = 0f,
                                footPath = reusablePath,
                                palette = palette,
                                colorFor = { palette.figureShadow },
                            )
                        }
                        drawBackAndTorso(
                            spec = spec,
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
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
                            palette = palette,
                        )
                        drawNearLimbs(
                            spec = spec,
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
                            isShadow = false,
                            widthBoost = FOREGROUND_OUTLINE_BOOST,
                            footPath = reusablePath,
                            palette = palette,
                            colorFor = { palette.figureOutline },
                        )
                        drawNearLimbs(
                            spec = spec,
                            pose = frame.pose,
                            activeBodyParts = frame.activeBodyParts,
                            isShadow = false,
                            widthBoost = 0f,
                            footPath = reusablePath,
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
        spec.stageSurface == StageSurface.WALL_LEFT && !hasStepProp -> 150f
        spec.stageSurface == StageSurface.STEP_LOW || hasDumbbells || hasStepProp -> pose.nearAnkle.x
        else -> (pose.hip.x + pose.shoulder.x) * 0.5f
    }
    val centerY = if (spec.stageSurface == StageSurface.PERSPECTIVE_MAT) {
        max(pose.hip.y, pose.shoulder.y) + 10f
    } else {
        ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y + 1f
    }
    val radiusX = if (isGroundedStanding) {
        18f
    } else {
        max(32f, abs(pose.shoulder.x - pose.hip.x) * 0.8f + 16f)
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
    isShadow: Boolean,
    spinePath: Path,
    footPath: Path,
    palette: AppPalette,
    colorFor: (ExerciseBodyPart?, Boolean) -> Color,
) {
    val farShinColor = colorFor(ExerciseBodyPart.FAR_SHIN, true)
    drawSegment(pose.hip, pose.farKnee, 10.5f, colorFor(ExerciseBodyPart.FAR_THIGH, true))
    drawSegment(pose.farKnee, pose.farAnkle, 9.0f, farShinColor)
    drawBalancedAnatomicalFoot(
        ankle = pose.farAnkle,
        rawFoot = pose.farFoot,
        heelRadius = 4.0f,
        toeRadius = 2.0f,
        color = farShinColor,
        reusablePath = footPath,
    )
    val farArmColor = colorFor(ExerciseBodyPart.FAR_ARM, true)
    drawSegment(pose.shoulder, pose.farElbow, 9.2f, farArmColor)
    drawTaperedCapsule(
        start = pose.farElbow,
        end = pose.farWrist,
        startRadius = 4.0f,
        endRadius = 2.4f,
        color = farArmColor,
        reusablePath = footPath,
    )
    val farHandTip = pose.farHand ?: deriveDefaultHandTip(pose.farElbow, pose.farWrist, 7.2f)
    val farPosture = resolveProfileHandPosture(spec = spec, pose = pose, isNear = false)
    drawOptionOneHand(
        wrist = pose.farWrist,
        handTip = farHandTip,
        posture = farPosture,
        wristRadius = 2.4f,
        handLength = 7.2f,
        palmSign = 1f,
        fillColor = farArmColor,
        contourCueColor = palmContourColorFor(ExerciseBodyPart.FAR_ARM in activeBodyParts, isShadow, palette),
        outlineBoost = 0f,
        reusablePath = footPath,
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

private fun DrawScope.drawNearLimbs(
    spec: ExerciseAnimationSpec,
    pose: BodyPose,
    activeBodyParts: Set<ExerciseBodyPart>,
    isShadow: Boolean,
    widthBoost: Float,
    footPath: Path,
    palette: AppPalette,
    colorFor: (ExerciseBodyPart) -> Color,
) {
    val nearShinColor = colorFor(ExerciseBodyPart.NEAR_SHIN)
    drawSegment(pose.hip, pose.nearKnee, 11.5f + widthBoost, colorFor(ExerciseBodyPart.NEAR_THIGH))
    drawSegment(pose.nearKnee, pose.nearAnkle, 9.5f + widthBoost, nearShinColor)
    drawBalancedAnatomicalFoot(
        ankle = pose.nearAnkle,
        rawFoot = pose.nearFoot,
        heelRadius = 4.2f + widthBoost * 0.5f,
        toeRadius = 2.1f + widthBoost * 0.5f,
        color = nearShinColor,
        reusablePath = footPath,
    )
    val nearArmColor = colorFor(ExerciseBodyPart.NEAR_ARM)
    drawSegment(pose.shoulder, pose.nearElbow, 9.6f + widthBoost, nearArmColor)
    drawTaperedCapsule(
        start = pose.nearElbow,
        end = pose.nearWrist,
        startRadius = 4.3f + widthBoost * 0.5f,
        endRadius = 2.6f + widthBoost * 0.5f,
        color = nearArmColor,
        reusablePath = footPath,
    )
    val nearHandTip = pose.nearHand ?: deriveDefaultHandTip(pose.nearElbow, pose.nearWrist, 7.6f)
    val nearPosture = resolveProfileHandPosture(spec = spec, pose = pose, isNear = true)
    drawOptionOneHand(
        wrist = pose.nearWrist,
        handTip = nearHandTip,
        posture = nearPosture,
        wristRadius = 2.6f,
        handLength = 7.6f,
        palmSign = 1f,
        fillColor = nearArmColor,
        contourCueColor = if (widthBoost > 0f) {
            null
        } else {
            palmContourColorFor(ExerciseBodyPart.NEAR_ARM in activeBodyParts, isShadow, palette)
        },
        outlineBoost = widthBoost,
        reusablePath = footPath,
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
