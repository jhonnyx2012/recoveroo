package com.jhonnyb.recoveroo.domain.model

enum class FrontalBodyPart {
    HEAD_NECK,
    TORSO,
    LEFT_ARM,
    RIGHT_ARM,
    LEFT_THIGH,
    LEFT_SHIN,
    RIGHT_THIGH,
    RIGHT_SHIN,
}

data class FrontalBodyPose(
    val head: JointPoint,
    val neckBase: JointPoint,
    val leftShoulder: JointPoint,
    val rightShoulder: JointPoint,
    val leftElbow: JointPoint,
    val leftWrist: JointPoint,
    val rightElbow: JointPoint,
    val rightWrist: JointPoint,
    val leftHip: JointPoint,
    val rightHip: JointPoint,
    val leftKnee: JointPoint,
    val leftAnkle: JointPoint,
    val leftFoot: JointPoint,
    val rightKnee: JointPoint,
    val rightAnkle: JointPoint,
    val rightFoot: JointPoint,
    val headTurnOffset: Float = 0f,
    val leftHand: JointPoint? = null,
    val rightHand: JointPoint? = null,
) {
    fun swappedLeftAndRight(centerX: Float = DEFAULT_CENTER_X): FrontalBodyPose {
        fun mirror(point: JointPoint): JointPoint = JointPoint(
            x = 2f * centerX - point.x,
            y = point.y,
        )
        return FrontalBodyPose(
            head = mirror(head),
            neckBase = mirror(neckBase),
            leftShoulder = mirror(rightShoulder),
            rightShoulder = mirror(leftShoulder),
            leftElbow = mirror(rightElbow),
            leftWrist = mirror(rightWrist),
            rightElbow = mirror(leftElbow),
            rightWrist = mirror(leftWrist),
            leftHip = mirror(rightHip),
            rightHip = mirror(leftHip),
            leftKnee = mirror(rightKnee),
            leftAnkle = mirror(rightAnkle),
            leftFoot = mirror(rightFoot),
            rightKnee = mirror(leftKnee),
            rightAnkle = mirror(leftAnkle),
            rightFoot = mirror(leftFoot),
            headTurnOffset = -headTurnOffset,
            leftHand = rightHand?.let(::mirror),
            rightHand = leftHand?.let(::mirror),
        )
    }

    companion object {
        const val DEFAULT_CENTER_X: Float = 160f
    }
}

data class FrontalRigSpec(
    val restPose: FrontalBodyPose,
    val peakPose: FrontalBodyPose,
    val activeBodyParts: Set<FrontalBodyPart>,
    val armsBehindTorso: Boolean = false,
    val pinWorkingHandToHeadCrown: Boolean = false,
    val leftHandPosture: HandPosture = HandPosture.AUTO,
    val rightHandPosture: HandPosture = HandPosture.AUTO,
    val isTopDownChildsPose: Boolean = false,
    val splitHelpingForearmInFront: Boolean = false,
    val isFrontQuadrupedThread: Boolean = false,
)

data class EvaluatedFrontalFrame(
    val pose: FrontalBodyPose,
    val activeBodyParts: Set<FrontalBodyPart>,
    val phase: ExercisePhase,
    val holdProgress: Float,
    val holdSpanRatio: Float,
    val shouldMirrorHorizontally: Boolean,
    val isLimbSwapped: Boolean = false,
)
