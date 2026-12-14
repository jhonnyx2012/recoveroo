package com.jhonnyb.recoveroo.domain.usecase

import com.jhonnyb.recoveroo.domain.model.BodyPose
import com.jhonnyb.recoveroo.domain.model.EvaluatedExerciseFrame
import com.jhonnyb.recoveroo.domain.model.EvaluatedFrontalFrame
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.ExerciseBilateralMode
import com.jhonnyb.recoveroo.domain.model.ExerciseBodyPart
import com.jhonnyb.recoveroo.domain.model.ExerciseBreathTarget
import com.jhonnyb.recoveroo.domain.model.ExercisePhase
import com.jhonnyb.recoveroo.domain.model.ExerciseScaleGroup
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPose
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageAnchorJoint
import com.jhonnyb.recoveroo.domain.model.StageBoundingBox
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StagePropAnchor
import com.jhonnyb.recoveroo.domain.model.StageSurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

object ExercisePoseEvaluator {
    const val FLOOR_MAT_BASELINE_Y: Float = 158f
    private const val PLANTED_DISTAL_THRESHOLD: Float = 3.0f
    private const val MAX_HOLD_SPAN_MULTIPLIER: Float = 0.90f
    private const val HEAD_BOUNDING_RADIUS: Float = 12.5f
    private const val LIMB_BOUNDING_RADIUS: Float = 7.5f
    private const val BOUNDING_PADDING: Float = 4.0f
    private const val BREATH_AMPLITUDE: Float = 1.5f

    fun evaluateFrame(
        spec: ExerciseAnimationSpec,
        cycleProgress: Float,
        peakHoldRatio: Float,
        activeSide: ExerciseSide,
    ): EvaluatedExerciseFrame {
        val clampedProgress = cycleProgress.coerceIn(0f, 1f)
        val holdSpan = (peakHoldRatio.coerceIn(0f, 1f)) * MAX_HOLD_SPAN_MULTIPLIER
        val moveSpan = (1f - holdSpan) * 0.5f

        val lift: Float
        val phase: ExercisePhase
        val holdProgress: Float

        when {
            clampedProgress < moveSpan -> {
                lift = if (moveSpan > 0.001f) easeInOutCubic(clampedProgress / moveSpan) else 1f
                phase = ExercisePhase.EXTEND
                holdProgress = 0f
            }

            clampedProgress < moveSpan + holdSpan -> {
                lift = 1f
                phase = ExercisePhase.HOLD
                holdProgress = if (holdSpan > 0.001f) (clampedProgress - moveSpan) / holdSpan else 0f
            }

            else -> {
                val returnFraction = if (moveSpan > 0.001f) {
                    1f - (clampedProgress - moveSpan - holdSpan) / moveSpan
                } else {
                    0f
                }
                lift = easeInOutCubic(returnFraction.coerceIn(0f, 1f))
                phase = ExercisePhase.RETURN
                holdProgress = 0f
            }
        }

        val swapLimbs = spec.bilateralMode == ExerciseBilateralMode.OPPOSITE_LIMB_SWAP &&
            activeSide == ExerciseSide.RIGHT
        val startPose = if (swapLimbs) spec.restPose.swappedNearAndFar() else spec.restPose
        val endPose = if (swapLimbs) spec.peakPose.swappedNearAndFar() else spec.peakPose
        val activeParts = if (swapLimbs) {
            spec.activeBodyParts.map(::swapBodyPart).toSet()
        } else {
            spec.activeBodyParts
        }

        val breathOffset = if (phase == ExercisePhase.HOLD) {
            sin(holdProgress * PI).toFloat() * BREATH_AMPLITUDE
        } else {
            0f
        }

        val shoulderIsPlanted = !spec.lockNeutralNeck &&
            distance(startPose.shoulder, endPose.shoulder) < PLANTED_DISTAL_THRESHOLD &&
            distance(startPose.hip, endPose.hip) >= PLANTED_DISTAL_THRESHOLD
        val shoulder: JointPoint
        val rawHip: JointPoint
        if (shoulderIsPlanted) {
            shoulder = lerpPoint(startPose.shoulder, endPose.shoulder, lift)
            rawHip = polarArcStep(
                currentParent = shoulder,
                startParent = startPose.shoulder,
                startChild = startPose.hip,
                endParent = endPose.shoulder,
                endChild = endPose.hip,
                fraction = lift,
            )
        } else {
            rawHip = lerpPoint(startPose.hip, endPose.hip, lift)
            shoulder = if (spec.lockNeutralNeck) {
                polarArcStep(
                    currentParent = rawHip,
                    startParent = startPose.hip,
                    startChild = startPose.shoulder,
                    endParent = endPose.hip,
                    endChild = endPose.shoulder,
                    fraction = lift,
                )
            } else {
                lerpPoint(startPose.shoulder, endPose.shoulder, lift)
            }
        }
        val hip = if (spec.breathTarget == ExerciseBreathTarget.HIP) {
            rawHip.copy(y = rawHip.y - breathOffset * 0.7f)
        } else {
            rawHip
        }
        val rawSpineControl = if (spec.lockNeutralNeck) {
            JointPoint(
                x = (hip.x + shoulder.x) * 0.5f,
                y = (hip.y + shoulder.y) * 0.5f,
            )
        } else {
            lerpPoint(startPose.spineControl, endPose.spineControl, lift)
        }
        val spineControl = if (spec.breathTarget == ExerciseBreathTarget.SPINE) {
            rawSpineControl.copy(y = rawSpineControl.y + breathOffset)
        } else {
            rawSpineControl
        }
        val head = if (spec.lockNeutralNeck) {
            val spineDx = shoulder.x - hip.x
            val spineDy = shoulder.y - hip.y
            val spineLength = hypot(spineDx, spineDy).coerceAtLeast(0.001f)
            val neckLength = distance(startPose.shoulder, startPose.head)
            JointPoint(
                x = shoulder.x + (spineDx / spineLength) * neckLength,
                y = shoulder.y + (spineDy / spineLength) * neckLength,
            )
        } else {
            lerpPoint(startPose.head, endPose.head, lift)
        }

        val farArm = interpolateTwoBoneChain(
            currentRoot = shoulder,
            startRoot = startPose.shoulder,
            startMid = startPose.farElbow,
            startEnd = startPose.farWrist,
            endRoot = endPose.shoulder,
            endMid = endPose.farElbow,
            endEnd = endPose.farWrist,
            fraction = lift,
        )
        val nearArm = interpolateTwoBoneChain(
            currentRoot = shoulder,
            startRoot = startPose.shoulder,
            startMid = startPose.nearElbow,
            startEnd = startPose.nearWrist,
            endRoot = endPose.shoulder,
            endMid = endPose.nearElbow,
            endEnd = endPose.nearWrist,
            fraction = lift,
        )
        val farLeg = interpolateTwoBoneChain(
            currentRoot = hip,
            startRoot = startPose.hip,
            startMid = startPose.farKnee,
            startEnd = startPose.farAnkle,
            endRoot = endPose.hip,
            endMid = endPose.farKnee,
            endEnd = endPose.farAnkle,
            fraction = lift,
        )
        val nearLeg = interpolateTwoBoneChain(
            currentRoot = hip,
            startRoot = startPose.hip,
            startMid = startPose.nearKnee,
            startEnd = startPose.nearAnkle,
            endRoot = endPose.hip,
            endMid = endPose.nearKnee,
            endEnd = endPose.nearAnkle,
            fraction = lift,
        )

        val farFoot = interpolateFoot(
            currentAnkle = farLeg.second,
            startAnkle = startPose.farAnkle,
            startFoot = startPose.farFoot,
            endAnkle = endPose.farAnkle,
            endFoot = endPose.farFoot,
            fraction = lift,
        )
        val nearFoot = interpolateFoot(
            currentAnkle = nearLeg.second,
            startAnkle = startPose.nearAnkle,
            startFoot = startPose.nearFoot,
            endAnkle = endPose.nearAnkle,
            endFoot = endPose.nearFoot,
            fraction = lift,
        )

        return EvaluatedExerciseFrame(
            pose = BodyPose(
                head = head,
                shoulder = shoulder,
                spineControl = spineControl,
                hip = hip,
                nearElbow = nearArm.first,
                nearWrist = nearArm.second,
                farElbow = farArm.first,
                farWrist = farArm.second,
                nearKnee = nearLeg.first,
                nearAnkle = nearLeg.second,
                farKnee = farLeg.first,
                farAnkle = farLeg.second,
                nearFoot = nearFoot,
                farFoot = farFoot,
            ),
            activeBodyParts = activeParts,
            phase = phase,
            holdProgress = holdProgress,
            holdSpanRatio = holdSpan,
            shouldMirrorHorizontally = spec.bilateralMode == ExerciseBilateralMode.HORIZONTAL_MIRROR &&
                activeSide == ExerciseSide.RIGHT,
            isLimbSwapped = swapLimbs,
        )
    }

    fun resolvePropAnchor(
        anchor: StagePropAnchor,
        pose: BodyPose,
        swapNearAndFar: Boolean = false,
    ): JointPoint = when (anchor) {
        is StagePropAnchor.FixedPoint -> JointPoint(anchor.x, anchor.y)
        is StagePropAnchor.Joint -> pose.pointFor(
            if (swapNearAndFar) swapAnchorJoint(anchor.joint) else anchor.joint,
        )
        is StagePropAnchor.JointWithOffset -> {
            val base = pose.pointFor(
                if (swapNearAndFar) swapAnchorJoint(anchor.joint) else anchor.joint,
            )
            JointPoint(base.x + anchor.offsetX, base.y + anchor.offsetY)
        }
    }

    fun evaluateFrontalFrame(
        spec: ExerciseAnimationSpec,
        cycleProgress: Float,
        peakHoldRatio: Float,
        activeSide: ExerciseSide,
    ): EvaluatedFrontalFrame {
        val frontalRig = requireNotNull(spec.frontalRig) {
            "ExerciseAnimationSpec '${spec.mediaKey}' does not define a frontalRig."
        }
        val clampedProgress = cycleProgress.coerceIn(0f, 1f)
        val holdSpan = (peakHoldRatio.coerceIn(0f, 1f)) * MAX_HOLD_SPAN_MULTIPLIER
        val moveSpan = (1f - holdSpan) * 0.5f

        val lift: Float
        val phase: ExercisePhase
        val holdProgress: Float

        when {
            clampedProgress < moveSpan -> {
                lift = if (moveSpan > 0.001f) easeInOutCubic(clampedProgress / moveSpan) else 1f
                phase = ExercisePhase.EXTEND
                holdProgress = 0f
            }

            clampedProgress < moveSpan + holdSpan -> {
                lift = 1f
                phase = ExercisePhase.HOLD
                holdProgress = if (holdSpan > 0.001f) (clampedProgress - moveSpan) / holdSpan else 0f
            }

            else -> {
                val returnFraction = if (moveSpan > 0.001f) {
                    1f - (clampedProgress - moveSpan - holdSpan) / moveSpan
                } else {
                    0f
                }
                lift = easeInOutCubic(returnFraction.coerceIn(0f, 1f))
                phase = ExercisePhase.RETURN
                holdProgress = 0f
            }
        }

        val swapSides = spec.bilateralMode == ExerciseBilateralMode.OPPOSITE_LIMB_SWAP &&
            activeSide == ExerciseSide.RIGHT
        val centerX = (frontalRig.restPose.leftHip.x + frontalRig.restPose.rightHip.x) * 0.5f
        val startPose = if (swapSides) frontalRig.restPose.swappedLeftAndRight(centerX) else frontalRig.restPose
        val endPose = if (swapSides) frontalRig.peakPose.swappedLeftAndRight(centerX) else frontalRig.peakPose
        val activeParts = if (swapSides) {
            frontalRig.activeBodyParts.map(::swapFrontalBodyPart).toSet()
        } else {
            frontalRig.activeBodyParts
        }

        val breathOffset = if (phase == ExercisePhase.HOLD) {
            sin(holdProgress * PI).toFloat() * BREATH_AMPLITUDE
        } else {
            0f
        }
        val shoulderBreathY = if (spec.breathTarget == ExerciseBreathTarget.SPINE) -breathOffset * 0.6f else 0f
        val hipBreathY = if (spec.breathTarget == ExerciseBreathTarget.HIP) -breathOffset * 0.6f else 0f

        val leftShoulder = lerpPoint(startPose.leftShoulder, endPose.leftShoulder, lift)
            .let { it.copy(y = it.y + shoulderBreathY) }
        val rightShoulder = lerpPoint(startPose.rightShoulder, endPose.rightShoulder, lift)
            .let { it.copy(y = it.y + shoulderBreathY) }
        val neckBase = lerpPoint(startPose.neckBase, endPose.neckBase, lift)
            .let { it.copy(y = it.y + shoulderBreathY) }
        val head = lerpPoint(startPose.head, endPose.head, lift)
            .let { it.copy(y = it.y + shoulderBreathY) }
        val leftHip = lerpPoint(startPose.leftHip, endPose.leftHip, lift)
            .let { it.copy(y = it.y + hipBreathY) }
        val rightHip = lerpPoint(startPose.rightHip, endPose.rightHip, lift)
            .let { it.copy(y = it.y + hipBreathY) }

        val leftArm = interpolateTwoBoneChain(
            currentRoot = leftShoulder,
            startRoot = startPose.leftShoulder,
            startMid = startPose.leftElbow,
            startEnd = startPose.leftWrist,
            endRoot = endPose.leftShoulder,
            endMid = endPose.leftElbow,
            endEnd = endPose.leftWrist,
            fraction = lift,
        )
        val rightArm = interpolateTwoBoneChain(
            currentRoot = rightShoulder,
            startRoot = startPose.rightShoulder,
            startMid = startPose.rightElbow,
            startEnd = startPose.rightWrist,
            endRoot = endPose.rightShoulder,
            endMid = endPose.rightElbow,
            endEnd = endPose.rightWrist,
            fraction = lift,
        )
        val leftLeg = interpolateTwoBoneChain(
            currentRoot = leftHip,
            startRoot = startPose.leftHip,
            startMid = startPose.leftKnee,
            startEnd = startPose.leftAnkle,
            endRoot = endPose.leftHip,
            endMid = endPose.leftKnee,
            endEnd = endPose.leftAnkle,
            fraction = lift,
        )
        val rightLeg = interpolateTwoBoneChain(
            currentRoot = rightHip,
            startRoot = startPose.rightHip,
            startMid = startPose.rightKnee,
            startEnd = startPose.rightAnkle,
            endRoot = endPose.rightHip,
            endMid = endPose.rightKnee,
            endEnd = endPose.rightAnkle,
            fraction = lift,
        )
        val leftFoot = interpolateFoot(
            currentAnkle = leftLeg.second,
            startAnkle = startPose.leftAnkle,
            startFoot = startPose.leftFoot,
            endAnkle = endPose.leftAnkle,
            endFoot = endPose.leftFoot,
            fraction = lift,
        )
        val rightFoot = interpolateFoot(
            currentAnkle = rightLeg.second,
            startAnkle = startPose.rightAnkle,
            startFoot = startPose.rightFoot,
            endAnkle = endPose.rightAnkle,
            endFoot = endPose.rightFoot,
            fraction = lift,
        )

        return EvaluatedFrontalFrame(
            pose = FrontalBodyPose(
                head = head,
                neckBase = neckBase,
                leftShoulder = leftShoulder,
                rightShoulder = rightShoulder,
                leftElbow = leftArm.first,
                leftWrist = leftArm.second,
                rightElbow = rightArm.first,
                rightWrist = rightArm.second,
                leftHip = leftHip,
                rightHip = rightHip,
                leftKnee = leftLeg.first,
                leftAnkle = leftLeg.second,
                leftFoot = leftFoot,
                rightKnee = rightLeg.first,
                rightAnkle = rightLeg.second,
                rightFoot = rightFoot,
                headTurnOffset = lerp(startPose.headTurnOffset, endPose.headTurnOffset, lift),
            ),
            activeBodyParts = activeParts,
            phase = phase,
            holdProgress = holdProgress,
            holdSpanRatio = holdSpan,
            shouldMirrorHorizontally = spec.bilateralMode == ExerciseBilateralMode.HORIZONTAL_MIRROR &&
                activeSide == ExerciseSide.RIGHT,
            isLimbSwapped = swapSides,
        )
    }

    fun resolveFrontalPropAnchor(
        anchor: StagePropAnchor,
        pose: FrontalBodyPose,
        swapLeftAndRight: Boolean = false,
    ): JointPoint = when (anchor) {
        is StagePropAnchor.FixedPoint -> JointPoint(anchor.x, anchor.y)
        is StagePropAnchor.Joint -> pose.pointFor(
            if (swapLeftAndRight) swapAnchorJoint(anchor.joint) else anchor.joint,
        )
        is StagePropAnchor.JointWithOffset -> {
            val base = pose.pointFor(
                if (swapLeftAndRight) swapAnchorJoint(anchor.joint) else anchor.joint,
            )
            JointPoint(base.x + anchor.offsetX, base.y + anchor.offsetY)
        }
    }

    fun computeSampledBounds(spec: ExerciseAnimationSpec): StageBoundingBox {
        var minimumX = Float.POSITIVE_INFINITY
        var minimumY = Float.POSITIVE_INFINITY
        var maximumX = Float.NEGATIVE_INFINITY
        var maximumY = Float.NEGATIVE_INFINITY

        fun include(x: Float, y: Float, radius: Float) {
            minimumX = min(minimumX, x - radius)
            maximumX = max(maximumX, x + radius)
            minimumY = min(minimumY, y - radius)
            maximumY = max(maximumY, y + radius)
        }

        val sidesToSample = if (spec.bilateralMode == ExerciseBilateralMode.OPPOSITE_LIMB_SWAP) {
            listOf(ExerciseSide.LEFT, ExerciseSide.RIGHT)
        } else {
            listOf(ExerciseSide.LEFT)
        }

        sidesToSample.forEach { side ->
            for (step in 0..40) {
                if (spec.isFrontalRig) {
                    val frame = evaluateFrontalFrame(
                        spec = spec,
                        cycleProgress = step / 40f,
                        peakHoldRatio = 0.25f,
                        activeSide = side,
                    )
                    val pose = frame.pose
                    include(pose.head.x, pose.head.y, HEAD_BOUNDING_RADIUS)
                    include(pose.neckBase.x, pose.neckBase.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftShoulder.x, pose.leftShoulder.y, LIMB_BOUNDING_RADIUS)
                    include(pose.rightShoulder.x, pose.rightShoulder.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftElbow.x, pose.leftElbow.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftWrist.x, pose.leftWrist.y, LIMB_BOUNDING_RADIUS)
                    include(pose.rightElbow.x, pose.rightElbow.y, LIMB_BOUNDING_RADIUS)
                    include(pose.rightWrist.x, pose.rightWrist.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftHip.x, pose.leftHip.y, LIMB_BOUNDING_RADIUS)
                    include(pose.rightHip.x, pose.rightHip.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftKnee.x, pose.leftKnee.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftAnkle.x, pose.leftAnkle.y, LIMB_BOUNDING_RADIUS)
                    include(pose.leftFoot.x, pose.leftFoot.y, 4.5f)
                    include(pose.rightKnee.x, pose.rightKnee.y, LIMB_BOUNDING_RADIUS)
                    include(pose.rightAnkle.x, pose.rightAnkle.y, LIMB_BOUNDING_RADIUS)
                    include(pose.rightFoot.x, pose.rightFoot.y, 4.5f)

                    spec.equipmentProps.forEach { prop ->
                        includeEquipmentPropBounds(
                            prop = prop,
                            resolveAnchor = { anchor ->
                                resolveFrontalPropAnchor(anchor, pose, frame.isLimbSwapped)
                            },
                            farWrist = pose.leftWrist,
                            nearWrist = pose.rightWrist,
                            include = ::include,
                        )
                    }
                } else {
                    val frame = evaluateFrame(
                        spec = spec,
                        cycleProgress = step / 40f,
                        peakHoldRatio = 0.25f,
                        activeSide = side,
                    )
                    val pose = frame.pose
                    include(pose.head.x, pose.head.y, HEAD_BOUNDING_RADIUS)
                    include(pose.shoulder.x, pose.shoulder.y, LIMB_BOUNDING_RADIUS)
                    include(pose.hip.x, pose.hip.y, LIMB_BOUNDING_RADIUS)
                    include(pose.nearElbow.x, pose.nearElbow.y, LIMB_BOUNDING_RADIUS)
                    include(pose.nearWrist.x, pose.nearWrist.y, LIMB_BOUNDING_RADIUS)
                    include(pose.farElbow.x, pose.farElbow.y, LIMB_BOUNDING_RADIUS)
                    include(pose.farWrist.x, pose.farWrist.y, LIMB_BOUNDING_RADIUS)
                    include(pose.nearKnee.x, pose.nearKnee.y, LIMB_BOUNDING_RADIUS)
                    include(pose.nearAnkle.x, pose.nearAnkle.y, LIMB_BOUNDING_RADIUS)
                    include(pose.nearFoot.x, pose.nearFoot.y, 4.5f)
                    include(pose.farKnee.x, pose.farKnee.y, LIMB_BOUNDING_RADIUS)
                    include(pose.farAnkle.x, pose.farAnkle.y, LIMB_BOUNDING_RADIUS)
                    include(pose.farFoot.x, pose.farFoot.y, 4.5f)

                    for (spineStep in 1..3) {
                        val fraction = spineStep / 4f
                        val inverse = 1f - fraction
                        val curveX = inverse * inverse * pose.hip.x +
                            2f * inverse * fraction * pose.spineControl.x +
                            fraction * fraction * pose.shoulder.x
                        val curveY = inverse * inverse * pose.hip.y +
                            2f * inverse * fraction * pose.spineControl.y +
                            fraction * fraction * pose.shoulder.y
                        include(curveX, curveY, 8f)
                    }

                    spec.equipmentProps.forEach { prop ->
                        includeEquipmentPropBounds(
                            prop = prop,
                            resolveAnchor = { anchor ->
                                resolvePropAnchor(anchor, pose, frame.isLimbSwapped)
                            },
                            farWrist = pose.farWrist,
                            nearWrist = pose.nearWrist,
                            include = ::include,
                        )
                    }
                }
            }
        }

        when (spec.stageSurface) {
            StageSurface.PERSPECTIVE_MAT -> {
                minimumY = min(minimumY, 96f)
                maximumY = max(maximumY, 168f)
                minimumX -= 6f
                maximumX += 6f
            }

            StageSurface.ISOMETRIC_CORNER_MAT -> {
                minimumX = min(minimumX, 50f)
                maximumX = max(maximumX, 268f)
                minimumY = min(minimumY, 72f)
                maximumY = max(maximumY, 178f)
            }

            StageSurface.WALL_LEFT -> {
                minimumX = min(minimumX, 94f)
                maximumY = max(maximumY, FLOOR_MAT_BASELINE_Y + 7f)
            }

            StageSurface.WALL_BACK -> {
                minimumX = min(minimumX, 72f)
                maximumX = max(maximumX, 248f)
                maximumY = max(maximumY, FLOOR_MAT_BASELINE_Y + 7f)
            }

            StageSurface.BENCH_SEATED -> {
                minimumX = min(minimumX, 116f)
                maximumY = max(maximumY, FLOOR_MAT_BASELINE_Y + 7f)
            }

            StageSurface.BENCH_REAR -> {
                minimumX = min(minimumX, 74f)
                maximumY = max(maximumY, FLOOR_MAT_BASELINE_Y + 7f)
            }

            StageSurface.STEP_LOW -> {
                minimumX = min(minimumX, StageEquipmentProp.StepOrStairs.DEFAULT_STEP_LEFT_X)
                maximumX = max(
                    maximumX,
                    StageEquipmentProp.StepOrStairs.DEFAULT_STEP_LEFT_X + StageEquipmentProp.StepOrStairs.DEFAULT_STEP_WIDTH,
                )
                minimumY = min(minimumY, StageEquipmentProp.StepOrStairs.DEFAULT_STEP_TOP_Y)
                maximumY = max(maximumY, FLOOR_MAT_BASELINE_Y + 7f)
            }

            StageSurface.FLOOR_MAT -> {
                maximumY = max(maximumY, FLOOR_MAT_BASELINE_Y + 7f)
            }

            StageSurface.NONE -> Unit
        }

        return StageBoundingBox(
            left = minimumX - BOUNDING_PADDING,
            top = minimumY - BOUNDING_PADDING,
            width = (maximumX - minimumX) + BOUNDING_PADDING * 2f,
            height = (maximumY - minimumY) + BOUNDING_PADDING * 2f,
        )
    }

    fun computeUnifiedGroupDimensions(
        specs: List<ExerciseAnimationSpec>,
    ): Map<ExerciseScaleGroup, Pair<Float, Float>> {
        val grouped = specs.groupBy { it.scaleGroup }
        return grouped.mapValues { (_, groupSpecs) ->
            var maxWidth = 1f
            var maxHeight = 1f
            groupSpecs.forEach { spec ->
                val bounds = computeSampledBounds(spec)
                maxWidth = max(maxWidth, bounds.width)
                maxHeight = max(maxHeight, bounds.height)
            }
            maxWidth to maxHeight
        }
    }

    private fun interpolateFoot(
        currentAnkle: JointPoint,
        startAnkle: JointPoint,
        startFoot: JointPoint,
        endAnkle: JointPoint,
        endFoot: JointPoint,
        fraction: Float,
    ): JointPoint {
        if (distance(startFoot, endFoot) < PLANTED_DISTAL_THRESHOLD) {
            return lerpPoint(startFoot, endFoot, fraction)
        }
        return polarArcStep(
            currentParent = currentAnkle,
            startParent = startAnkle,
            startChild = startFoot,
            endParent = endAnkle,
            endChild = endFoot,
            fraction = fraction,
        )
    }

    private fun interpolateTwoBoneChain(
        currentRoot: JointPoint,
        startRoot: JointPoint,
        startMid: JointPoint,
        startEnd: JointPoint,
        endRoot: JointPoint,
        endMid: JointPoint,
        endEnd: JointPoint,
        fraction: Float,
    ): Pair<JointPoint, JointPoint> {
        if (distance(startEnd, endEnd) < PLANTED_DISTAL_THRESHOLD) {
            val currentEnd = lerpPoint(startEnd, endEnd, fraction)
            val l1 = lerp(distance(startRoot, startMid), distance(endRoot, endMid), fraction)
            val l2 = lerp(distance(startMid, startEnd), distance(endMid, endEnd), fraction)
            val startCross = cross2d(startRoot, startEnd, startMid)
            val endCross = cross2d(endRoot, endEnd, endMid)
            val refCross = if (abs(endCross) >= abs(startCross)) endCross else startCross
            val reach = distance(currentRoot, currentEnd)
            val canSolveIk = abs(refCross) > 4.0f &&
                l1 > 10f &&
                l2 > 10f &&
                reach > abs(l1 - l2) + 2.0f &&
                reach < l1 + l2 - 0.5f
            val mid = if (canSolveIk) {
                solveTwoBoneMid(
                    root = currentRoot,
                    target = currentEnd,
                    upperLength = l1,
                    lowerLength = l2,
                    bendSign = if (refCross >= 0f) 1.0 else -1.0,
                )
            } else {
                lerpPoint(startMid, endMid, fraction)
            }
            return mid to currentEnd
        }
        val mid = polarArcStep(currentRoot, startRoot, startMid, endRoot, endMid, fraction)
        val end = polarArcStep(mid, startMid, startEnd, endMid, endEnd, fraction)
        return mid to end
    }

    private fun cross2d(
        origin: JointPoint,
        target: JointPoint,
        mid: JointPoint,
    ): Float = (target.x - origin.x) * (mid.y - origin.y) - (target.y - origin.y) * (mid.x - origin.x)

    private fun solveTwoBoneMid(
        root: JointPoint,
        target: JointPoint,
        upperLength: Float,
        lowerLength: Float,
        bendSign: Double,
    ): JointPoint {
        val dx = (target.x - root.x).toDouble()
        val dy = (target.y - root.y).toDouble()
        val d = hypot(dx, dy).coerceAtLeast(0.001)
        val baseAngle = atan2(dy, dx)
        val cosAngle = (
            (upperLength * upperLength + d * d - lowerLength * lowerLength) /
                (2.0 * upperLength * d)
            ).coerceIn(-1.0, 1.0)
        val jointAngle = baseAngle + bendSign * acos(cosAngle)
        return JointPoint(
            x = root.x + (cos(jointAngle) * upperLength).toFloat(),
            y = root.y + (sin(jointAngle) * upperLength).toFloat(),
        )
    }

    private fun polarArcStep(
        currentParent: JointPoint,
        startParent: JointPoint,
        startChild: JointPoint,
        endParent: JointPoint,
        endChild: JointPoint,
        fraction: Float,
    ): JointPoint {
        val startAngle = atan2(
            (startChild.y - startParent.y).toDouble(),
            (startChild.x - startParent.x).toDouble(),
        )
        val endAngle = atan2(
            (endChild.y - endParent.y).toDouble(),
            (endChild.x - endParent.x).toDouble(),
        )
        var deltaAngle = endAngle - startAngle
        while (deltaAngle > PI) deltaAngle -= 2.0 * PI
        while (deltaAngle < -PI) deltaAngle += 2.0 * PI

        val radius = lerp(distance(startParent, startChild), distance(endParent, endChild), fraction)
        val angle = startAngle + deltaAngle * fraction
        return JointPoint(
            x = currentParent.x + cos(angle).toFloat() * radius,
            y = currentParent.y + sin(angle).toFloat() * radius,
        )
    }

    private fun swapBodyPart(part: ExerciseBodyPart): ExerciseBodyPart = when (part) {
        ExerciseBodyPart.NEAR_ARM -> ExerciseBodyPart.FAR_ARM
        ExerciseBodyPart.FAR_ARM -> ExerciseBodyPart.NEAR_ARM
        ExerciseBodyPart.NEAR_THIGH -> ExerciseBodyPart.FAR_THIGH
        ExerciseBodyPart.FAR_THIGH -> ExerciseBodyPart.NEAR_THIGH
        ExerciseBodyPart.NEAR_SHIN -> ExerciseBodyPart.FAR_SHIN
        ExerciseBodyPart.FAR_SHIN -> ExerciseBodyPart.NEAR_SHIN
        ExerciseBodyPart.NECK,
        ExerciseBodyPart.SPINE,
        -> part
    }

    private fun easeInOutCubic(fraction: Float): Float =
        if (fraction < 0.5f) {
            4f * fraction * fraction * fraction
        } else {
            1f - (-2f * fraction + 2f).pow(3) / 2f
        }

    private fun lerp(start: Float, end: Float, fraction: Float): Float =
        start + (end - start) * fraction

    private fun lerpPoint(start: JointPoint, end: JointPoint, fraction: Float): JointPoint =
        JointPoint(
            x = lerp(start.x, end.x, fraction),
            y = lerp(start.y, end.y, fraction),
        )

    private fun distance(first: JointPoint, second: JointPoint): Float =
        hypot(second.x - first.x, second.y - first.y)

    private fun includeEquipmentPropBounds(
        prop: StageEquipmentProp,
        resolveAnchor: (StagePropAnchor) -> JointPoint,
        farWrist: JointPoint,
        nearWrist: JointPoint,
        include: (x: Float, y: Float, radius: Float) -> Unit,
    ) {
        when (prop) {
            is StageEquipmentProp.MobilityBall -> {
                val center = resolveAnchor(prop.anchor)
                include(center.x, center.y, prop.radius + 1f)
            }

            is StageEquipmentProp.Dumbbells -> {
                if (prop.showFarWrist) {
                    include(farWrist.x, farWrist.y + 2f, 9f)
                }
                if (prop.showNearWrist) {
                    include(nearWrist.x, nearWrist.y + 2f, 10f)
                }
            }

            is StageEquipmentProp.ResistanceBand -> {
                val start = resolveAnchor(prop.startAnchor)
                val end = resolveAnchor(prop.endAnchor)
                include(start.x, start.y, 5f)
                include(end.x, end.y, 5f)
            }

            is StageEquipmentProp.FoamRoller -> {
                val center = resolveAnchor(prop.centerAnchor)
                if (prop.isLengthwise) {
                    val halfLength = prop.length * 0.5f
                    include(center.x - halfLength, center.y, prop.radius + 1f)
                    include(center.x + halfLength, center.y, prop.radius + 1f)
                } else {
                    include(center.x, center.y, prop.radius + 1f)
                }
            }

            is StageEquipmentProp.TowelOrStrap -> {
                val start = resolveAnchor(prop.startAnchor)
                if (prop.endAnchor != null) {
                    val end = resolveAnchor(prop.endAnchor)
                    include(start.x, start.y, 5f)
                    include(end.x, end.y, 6f)
                } else {
                    val halfWidth = prop.foldedWidth * 0.5f
                    val halfHeight = prop.foldedHeight * 0.5f
                    include(start.x - halfWidth, start.y - halfHeight, 1.5f)
                    include(start.x + halfWidth, start.y + halfHeight, 1.5f)
                }
            }

            is StageEquipmentProp.StepOrStairs -> {
                include(prop.leftX, prop.topY, 1f)
                include(prop.leftX + prop.width, FLOOR_MAT_BASELINE_Y, 1f)
            }

            is StageEquipmentProp.DowelOrCane -> {
                val start = resolveAnchor(prop.startAnchor)
                val end = resolveAnchor(prop.endAnchor)
                val dx = end.x - start.x
                val dy = end.y - start.y
                val length = hypot(dx, dy).coerceAtLeast(0.001f)
                val ux = dx / length
                val uy = dy / length
                val ext = prop.extensionPastEnds.coerceAtLeast(0f)
                include(start.x - ux * ext, start.y - uy * ext, 4f)
                include(end.x + ux * ext, end.y + uy * ext, 4f)
            }
        }
    }

    private fun FrontalBodyPose.pointFor(joint: StageAnchorJoint): JointPoint = when (joint) {
        StageAnchorJoint.HEAD -> head
        StageAnchorJoint.SHOULDER -> JointPoint(
            (leftShoulder.x + rightShoulder.x) * 0.5f,
            (leftShoulder.y + rightShoulder.y) * 0.5f,
        )
        StageAnchorJoint.SPINE_CONTROL -> JointPoint(
            (leftShoulder.x + rightShoulder.x + leftHip.x + rightHip.x) * 0.25f,
            (leftShoulder.y + rightShoulder.y + leftHip.y + rightHip.y) * 0.25f,
        )
        StageAnchorJoint.HIP -> JointPoint(
            (leftHip.x + rightHip.x) * 0.5f,
            (leftHip.y + rightHip.y) * 0.5f,
        )
        StageAnchorJoint.FAR_ELBOW -> leftElbow
        StageAnchorJoint.FAR_WRIST -> leftWrist
        StageAnchorJoint.NEAR_ELBOW -> rightElbow
        StageAnchorJoint.NEAR_WRIST -> rightWrist
        StageAnchorJoint.FAR_KNEE -> leftKnee
        StageAnchorJoint.FAR_ANKLE -> leftAnkle
        StageAnchorJoint.FAR_FOOT -> leftFoot
        StageAnchorJoint.NEAR_KNEE -> rightKnee
        StageAnchorJoint.NEAR_ANKLE -> rightAnkle
        StageAnchorJoint.NEAR_FOOT -> rightFoot
    }

    private fun swapFrontalBodyPart(part: FrontalBodyPart): FrontalBodyPart = when (part) {
        FrontalBodyPart.LEFT_ARM -> FrontalBodyPart.RIGHT_ARM
        FrontalBodyPart.RIGHT_ARM -> FrontalBodyPart.LEFT_ARM
        FrontalBodyPart.LEFT_THIGH -> FrontalBodyPart.RIGHT_THIGH
        FrontalBodyPart.RIGHT_THIGH -> FrontalBodyPart.LEFT_THIGH
        FrontalBodyPart.LEFT_SHIN -> FrontalBodyPart.RIGHT_SHIN
        FrontalBodyPart.RIGHT_SHIN -> FrontalBodyPart.LEFT_SHIN
        FrontalBodyPart.HEAD_NECK,
        FrontalBodyPart.TORSO,
        -> part
    }

    private fun BodyPose.pointFor(joint: StageAnchorJoint): JointPoint = when (joint) {
        StageAnchorJoint.HEAD -> head
        StageAnchorJoint.SHOULDER -> shoulder
        StageAnchorJoint.SPINE_CONTROL -> spineControl
        StageAnchorJoint.HIP -> hip
        StageAnchorJoint.NEAR_ELBOW -> nearElbow
        StageAnchorJoint.NEAR_WRIST -> nearWrist
        StageAnchorJoint.FAR_ELBOW -> farElbow
        StageAnchorJoint.FAR_WRIST -> farWrist
        StageAnchorJoint.NEAR_KNEE -> nearKnee
        StageAnchorJoint.NEAR_ANKLE -> nearAnkle
        StageAnchorJoint.NEAR_FOOT -> nearFoot
        StageAnchorJoint.FAR_KNEE -> farKnee
        StageAnchorJoint.FAR_ANKLE -> farAnkle
        StageAnchorJoint.FAR_FOOT -> farFoot
    }

    private fun swapAnchorJoint(joint: StageAnchorJoint): StageAnchorJoint = when (joint) {
        StageAnchorJoint.NEAR_ELBOW -> StageAnchorJoint.FAR_ELBOW
        StageAnchorJoint.FAR_ELBOW -> StageAnchorJoint.NEAR_ELBOW
        StageAnchorJoint.NEAR_WRIST -> StageAnchorJoint.FAR_WRIST
        StageAnchorJoint.FAR_WRIST -> StageAnchorJoint.NEAR_WRIST
        StageAnchorJoint.NEAR_KNEE -> StageAnchorJoint.FAR_KNEE
        StageAnchorJoint.FAR_KNEE -> StageAnchorJoint.NEAR_KNEE
        StageAnchorJoint.NEAR_ANKLE -> StageAnchorJoint.FAR_ANKLE
        StageAnchorJoint.FAR_ANKLE -> StageAnchorJoint.NEAR_ANKLE
        StageAnchorJoint.NEAR_FOOT -> StageAnchorJoint.FAR_FOOT
        StageAnchorJoint.FAR_FOOT -> StageAnchorJoint.NEAR_FOOT
        StageAnchorJoint.HEAD,
        StageAnchorJoint.SHOULDER,
        StageAnchorJoint.SPINE_CONTROL,
        StageAnchorJoint.HIP,
        -> joint
    }
}
