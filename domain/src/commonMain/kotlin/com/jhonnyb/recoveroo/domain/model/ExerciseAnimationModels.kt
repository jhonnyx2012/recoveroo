package com.jhonnyb.recoveroo.domain.model

enum class ExerciseSide {
    LEFT,
    RIGHT,
}

enum class ExercisePhase {
    EXTEND,
    HOLD,
    RETURN,
}

enum class ExerciseScaleGroup {
    FLOOR,
    VERTICAL,
}

enum class ExerciseBilateralMode {
    NONE,
    OPPOSITE_LIMB_SWAP,
    HORIZONTAL_MIRROR,
}

enum class HandPosture {
    AUTO,
    OPEN_PALM_DOWN,
    OPEN_PALM_UP,
    FLAT_SURFACE,
    GRIP_FIST,
    PALM_UP_CUPPED_FIST,
    PRAYER_PRESSED,
    WRAP_GRIP,
}

enum class ExerciseMotionCurve {
    SMOOTH_CUBIC,
    GRAVITY_HOP,
}

enum class StageSurface {
    NONE,
    FLOOR_MAT,
    PERSPECTIVE_MAT,
    ISOMETRIC_CORNER_MAT,
    OVERHEAD_MAT,
    WALL_LEFT,
    WALL_BACK,
    BENCH_SEATED,
    BENCH_REAR,
    BENCH_LONG,
    STEP_LOW,
}

enum class StageAnchorJoint {
    HEAD,
    SHOULDER,
    SPINE_CONTROL,
    HIP,
    NEAR_ELBOW,
    NEAR_WRIST,
    NEAR_HAND,
    FAR_ELBOW,
    FAR_WRIST,
    FAR_HAND,
    NEAR_KNEE,
    NEAR_ANKLE,
    NEAR_FOOT,
    FAR_KNEE,
    FAR_ANKLE,
    FAR_FOOT,
}

sealed interface StagePropAnchor {
    data class Joint(val joint: StageAnchorJoint) : StagePropAnchor

    data class JointWithOffset(
        val joint: StageAnchorJoint,
        val offsetX: Float = 0f,
        val offsetY: Float = 0f,
    ) : StagePropAnchor

    data class FixedPoint(
        val x: Float,
        val y: Float,
    ) : StagePropAnchor
}

sealed interface StageEquipmentProp {
    data class MobilityBall(
        val anchor: StagePropAnchor = StagePropAnchor.JointWithOffset(
            joint = StageAnchorJoint.HIP,
            offsetX = 1f,
            offsetY = 8.5f,
        ),
        val radius: Float = 7.5f,
        val isRolling: Boolean = false,
    ) : StageEquipmentProp

    data class Dumbbells(
        val showFarWrist: Boolean = true,
        val showNearWrist: Boolean = true,
        val isSideProfileDisc: Boolean = false,
    ) : StageEquipmentProp

    data class ResistanceBand(
        val startAnchor: StagePropAnchor,
        val endAnchor: StagePropAnchor,
        val isLoop: Boolean = false,
        val wrapAtMidfoot: Boolean = false,
    ) : StageEquipmentProp

    data class FoamRoller(
        val centerAnchor: StagePropAnchor,
        val radius: Float = 9.5f,
        val isLengthwise: Boolean = false,
        val length: Float = 54f,
        val isVertical: Boolean = false,
        val drawBetweenLimbs: Boolean = false,
    ) : StageEquipmentProp

    data class TowelOrStrap(
        val startAnchor: StagePropAnchor,
        val endAnchor: StagePropAnchor? = null,
        val foldedWidth: Float = 22f,
        val foldedHeight: Float = 7.5f,
        val isRolled: Boolean = false,
    ) : StageEquipmentProp

    data class StepOrStairs(
        val leftX: Float = DEFAULT_STEP_LEFT_X,
        val topY: Float = DEFAULT_STEP_TOP_Y,
        val width: Float = DEFAULT_STEP_WIDTH,
    ) : StageEquipmentProp {
        companion object {
            const val DEFAULT_STEP_LEFT_X: Float = 130f
            const val DEFAULT_STEP_TOP_Y: Float = 136f
            const val DEFAULT_STEP_WIDTH: Float = 56f
        }
    }

    data class DowelOrCane(
        val startAnchor: StagePropAnchor,
        val endAnchor: StagePropAnchor,
        val extensionPastEnds: Float = 12f,
    ) : StageEquipmentProp
}

enum class ExerciseBodyPart {
    NECK,
    SPINE,
    NEAR_ARM,
    FAR_ARM,
    NEAR_THIGH,
    NEAR_SHIN,
    FAR_THIGH,
    FAR_SHIN,
}

enum class ExerciseBreathTarget {
    NONE,
    SPINE,
    HIP,
}

data class JointPoint(
    val x: Float,
    val y: Float,
)

data class BodyPose(
    val head: JointPoint,
    val shoulder: JointPoint,
    val spineControl: JointPoint,
    val hip: JointPoint,
    val nearElbow: JointPoint,
    val nearWrist: JointPoint,
    val farElbow: JointPoint,
    val farWrist: JointPoint,
    val nearKnee: JointPoint,
    val nearAnkle: JointPoint,
    val farKnee: JointPoint,
    val farAnkle: JointPoint,
    val nearFoot: JointPoint = JointPoint(nearAnkle.x - DEFAULT_FOOT_LENGTH, nearAnkle.y + 1.5f),
    val farFoot: JointPoint = JointPoint(farAnkle.x - DEFAULT_FOOT_LENGTH, farAnkle.y + 1.5f),
    val nearHand: JointPoint? = null,
    val farHand: JointPoint? = null,
) {
    fun swappedNearAndFar(): BodyPose = copy(
        nearElbow = farElbow,
        nearWrist = farWrist,
        farElbow = nearElbow,
        farWrist = nearWrist,
        nearKnee = farKnee,
        nearAnkle = farAnkle,
        farKnee = nearKnee,
        farAnkle = nearAnkle,
        nearFoot = farFoot,
        farFoot = nearFoot,
        nearHand = farHand,
        farHand = nearHand,
    )

    companion object {
        const val DEFAULT_FOOT_LENGTH: Float = 10.5f
    }
}

data class ExerciseAnimationSpec(
    val mediaKey: String,
    val scaleGroup: ExerciseScaleGroup,
    val bilateralMode: ExerciseBilateralMode,
    val stageSurface: StageSurface,
    val breathTarget: ExerciseBreathTarget,
    val restPose: BodyPose,
    val peakPose: BodyPose,
    val activeBodyParts: Set<ExerciseBodyPart>,
    val lockNeutralNeck: Boolean = false,
    val equipmentProps: List<StageEquipmentProp> = emptyList(),
    val frontalRig: FrontalRigSpec? = null,
    val nearHandPosture: HandPosture = HandPosture.AUTO,
    val farHandPosture: HandPosture = HandPosture.AUTO,
    val motionCurve: ExerciseMotionCurve = ExerciseMotionCurve.SMOOTH_CUBIC,
    val rigidKneelingFold: Boolean = false,
) {
    val isFrontalRig: Boolean
        get() = frontalRig != null

    companion object {
        private val EMPTY_PROFILE_POSE: BodyPose = BodyPose(
            head = JointPoint(160f, 40f),
            shoulder = JointPoint(160f, 60f),
            spineControl = JointPoint(160f, 80f),
            hip = JointPoint(160f, 100f),
            nearElbow = JointPoint(160f, 80f),
            nearWrist = JointPoint(160f, 100f),
            farElbow = JointPoint(160f, 80f),
            farWrist = JointPoint(160f, 100f),
            nearKnee = JointPoint(160f, 128f),
            nearAnkle = JointPoint(160f, 153f),
            farKnee = JointPoint(160f, 128f),
            farAnkle = JointPoint(160f, 153f),
        )

        fun frontal(
            mediaKey: String,
            scaleGroup: ExerciseScaleGroup,
            bilateralMode: ExerciseBilateralMode,
            stageSurface: StageSurface,
            breathTarget: ExerciseBreathTarget,
            restPose: FrontalBodyPose,
            peakPose: FrontalBodyPose,
            activeBodyParts: Set<FrontalBodyPart>,
            equipmentProps: List<StageEquipmentProp> = emptyList(),
            armsBehindTorso: Boolean = false,
            pinWorkingHandToHeadCrown: Boolean = false,
            leftHandPosture: HandPosture = HandPosture.AUTO,
            rightHandPosture: HandPosture = HandPosture.AUTO,
            motionCurve: ExerciseMotionCurve = ExerciseMotionCurve.SMOOTH_CUBIC,
            isTopDownChildsPose: Boolean = false,
            splitHelpingForearmInFront: Boolean = false,
            isFrontQuadrupedThread: Boolean = false,
        ): ExerciseAnimationSpec = ExerciseAnimationSpec(
            mediaKey = mediaKey,
            scaleGroup = scaleGroup,
            bilateralMode = bilateralMode,
            stageSurface = stageSurface,
            breathTarget = breathTarget,
            restPose = EMPTY_PROFILE_POSE,
            peakPose = EMPTY_PROFILE_POSE,
            activeBodyParts = emptySet(),
            equipmentProps = equipmentProps,
            motionCurve = motionCurve,
            frontalRig = FrontalRigSpec(
                restPose = restPose,
                peakPose = peakPose,
                activeBodyParts = activeBodyParts,
                armsBehindTorso = armsBehindTorso,
                pinWorkingHandToHeadCrown = pinWorkingHandToHeadCrown,
                leftHandPosture = leftHandPosture,
                rightHandPosture = rightHandPosture,
                isTopDownChildsPose = isTopDownChildsPose,
                splitHelpingForearmInFront = splitHelpingForearmInFront,
                isFrontQuadrupedThread = isFrontQuadrupedThread,
            ),
        )
    }
}

data class StageBoundingBox(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val coreCenterX: Float = left + width * 0.5f,
) {
    val centerX: Float
        get() = left + width * 0.5f
}

data class EvaluatedExerciseFrame(
    val pose: BodyPose,
    val activeBodyParts: Set<ExerciseBodyPart>,
    val phase: ExercisePhase,
    val holdProgress: Float,
    val holdSpanRatio: Float,
    val shouldMirrorHorizontally: Boolean,
    val isLimbSwapped: Boolean = false,
)

data class GuidedExerciseItem(
    val identifier: String,
    val mediaKey: String,
    val targetRepetitions: Int,
    val sets: Int,
    val repetitionPaceSeconds: Float,
    val peakHoldRatio: Float,
    val isBilateral: Boolean,
    val exerciseId: String = identifier,
    val exerciseName: String = "",
    val mode: ExerciseExecutionMode = ExerciseExecutionMode.REPETITIONS,
    val holdSeconds: Int = 0,
    val practitionerNote: String? = null,
) {
    val singleSideDurationSeconds: Int
        get() = kotlin.math.ceil(targetRepetitions * repetitionPaceSeconds).toInt().coerceAtLeast(1)

    val singleSetDurationSeconds: Int
        get() = if (isBilateral) {
            singleSideDurationSeconds * 2 + SWITCH_SIDES_TRANSITION_SECONDS
        } else {
            singleSideDurationSeconds
        }

    fun totalDurationSeconds(betweenSetBreakSeconds: Int = 0): Int {
        val safeSets = sets.coerceAtLeast(1)
        return singleSetDurationSeconds * safeSets + (safeSets - 1) * betweenSetBreakSeconds.coerceAtLeast(0)
    }

    companion object {
        const val SWITCH_SIDES_TRANSITION_SECONDS: Int = 5
    }
}
