package com.jhonnyb.recoveroo.ui.animation.choreographies

import com.jhonnyb.recoveroo.domain.model.BodyPose
import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.ExerciseBilateralMode
import com.jhonnyb.recoveroo.domain.model.ExerciseBodyPart
import com.jhonnyb.recoveroo.domain.model.ExerciseBreathTarget
import com.jhonnyb.recoveroo.domain.model.ExerciseScaleGroup
import com.jhonnyb.recoveroo.domain.model.FrontalBodyPart
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageAnchorJoint
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StagePropAnchor
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.animation.frontalStandingBasePose
import com.jhonnyb.recoveroo.ui.animation.supineBasePose

private val seatedElbowBasePose = BodyPose(
    head = JointPoint(142f, 42f),
    shoulder = JointPoint(138f, 66f),
    spineControl = JointPoint(136f, 90f),
    hip = JointPoint(138f, 114f),
    nearElbow = JointPoint(144f, 92f),
    nearWrist = JointPoint(152f, 118f),
    farElbow = JointPoint(140f, 91f),
    farWrist = JointPoint(162f, 108f),
    nearKnee = JointPoint(178f, 115f),
    nearAnkle = JointPoint(178f, 153f),
    farKnee = JointPoint(173f, 114f),
    farAnkle = JointPoint(173f, 151f),
    nearFoot = JointPoint(188.5f, 155.5f),
    farFoot = JointPoint(183.5f, 153.5f),
)

private val standingElbowBasePose = BodyPose(
    head = JointPoint(156f, 34f),
    shoulder = JointPoint(156f, 54f),
    spineControl = JointPoint(156f, 75f),
    hip = JointPoint(156f, 96f),
    nearElbow = JointPoint(156f, 76f),
    nearWrist = JointPoint(162f, 102f),
    farElbow = JointPoint(152f, 75f),
    farWrist = JointPoint(154f, 99f),
    nearKnee = JointPoint(156f, 124f),
    nearAnkle = JointPoint(156f, 153.5f),
    farKnee = JointPoint(161f, 123f),
    farAnkle = JointPoint(161f, 152.5f),
    nearFoot = JointPoint(166.5f, 155.5f),
    farFoot = JointPoint(171.5f, 154.5f),
)

internal val elbowWristBatch3Specs: List<ExerciseAnimationSpec> = listOf(
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.ELBOW_FLEX_EXT_ROM,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.BENCH_SEATED,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = seatedElbowBasePose,
        peakPose = seatedElbowBasePose.copy(
            nearElbow = JointPoint(146f, 92f),
            nearWrist = JointPoint(154f, 68f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.ECC_BICEPS_CURL,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.NONE,
        equipmentProps = listOf(
            StageEquipmentProp.Dumbbells(showFarWrist = false, showNearWrist = true),
        ),
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = standingElbowBasePose.copy(
            nearElbow = JointPoint(156f, 76f),
            nearWrist = JointPoint(166f, 56f),
        ),
        peakPose = standingElbowBasePose.copy(
            nearElbow = JointPoint(156f, 76f),
            nearWrist = JointPoint(162f, 102f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.BANDED_TRICEPS_EXT,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.NONE,
        stageSurface = StageSurface.WALL_LEFT,
        equipmentProps = listOf(
            StageEquipmentProp.ResistanceBand(
                startAnchor = StagePropAnchor.FixedPoint(x = 120f, y = 32f),
                endAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
            ),
        ),
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = BodyPose(
            head = JointPoint(166f, 34f),
            shoulder = JointPoint(166f, 54f),
            spineControl = JointPoint(166f, 75f),
            hip = JointPoint(166f, 96f),
            nearElbow = JointPoint(162f, 76f),
            nearWrist = JointPoint(138f, 64f),
            farElbow = JointPoint(158f, 75f),
            farWrist = JointPoint(134f, 63f),
            nearKnee = JointPoint(166f, 124f),
            nearAnkle = JointPoint(166f, 153.5f),
            farKnee = JointPoint(171f, 123f),
            farAnkle = JointPoint(171f, 152.5f),
            nearFoot = JointPoint(155.5f, 155.5f),
            farFoot = JointPoint(160.5f, 154.5f),
        ),
        peakPose = BodyPose(
            head = JointPoint(166f, 34f),
            shoulder = JointPoint(166f, 54f),
            spineControl = JointPoint(166f, 75f),
            hip = JointPoint(166f, 96f),
            nearElbow = JointPoint(162f, 76f),
            nearWrist = JointPoint(160f, 102f),
            farElbow = JointPoint(162f, 75f),
            farWrist = JointPoint(160f, 101f),
            nearKnee = JointPoint(166f, 124f),
            nearAnkle = JointPoint(166f, 153.5f),
            farKnee = JointPoint(171f, 123f),
            farAnkle = JointPoint(171f, 152.5f),
            nearFoot = JointPoint(155.5f, 155.5f),
            farFoot = JointPoint(160.5f, 154.5f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM, ExerciseBodyPart.FAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.ELBOW_EXT_GRAVITY_STRETCH,
        scaleGroup = ExerciseScaleGroup.FLOOR,
        bilateralMode = ExerciseBilateralMode.HORIZONTAL_MIRROR,
        stageSurface = StageSurface.FLOOR_MAT,
        equipmentProps = listOf(
            StageEquipmentProp.TowelOrStrap(
                startAnchor = StagePropAnchor.JointWithOffset(
                    joint = StageAnchorJoint.NEAR_ELBOW,
                    offsetX = 4f,
                    offsetY = 4.5f,
                ),
                foldedWidth = 14f,
                foldedHeight = 6f,
            ),
        ),
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = supineBasePose.copy(
            nearElbow = JointPoint(182f, 150.5f),
            nearWrist = JointPoint(171f, 127f),
            farElbow = JointPoint(190f, 153f),
            farWrist = JointPoint(166f, 153f),
        ),
        peakPose = supineBasePose.copy(
            nearElbow = JointPoint(182f, 150.5f),
            nearWrist = JointPoint(156f, 148.5f),
            farElbow = JointPoint(190f, 153f),
            farWrist = JointPoint(166f, 153f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.WRIST_EXTENSOR_STRETCH,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.NONE,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = standingElbowBasePose.copy(
            nearElbow = JointPoint(180f, 58f),
            nearWrist = JointPoint(205f, 58f),
            nearHand = JointPoint(214f, 58f),
            farElbow = JointPoint(179f, 69f),
            farWrist = JointPoint(204f, 64f),
            farHand = JointPoint(211f, 61f),
        ),
        peakPose = standingElbowBasePose.copy(
            nearElbow = JointPoint(180f, 58f),
            nearWrist = JointPoint(205f, 58f),
            nearHand = JointPoint(209f, 67f),
            farElbow = JointPoint(179f, 71f),
            farWrist = JointPoint(203f, 68f),
            farHand = JointPoint(209f, 67f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.WRIST_FLEXOR_STRETCH,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.NONE,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = standingElbowBasePose.copy(
            nearElbow = JointPoint(180f, 60f),
            nearWrist = JointPoint(205f, 60f),
            nearHand = JointPoint(214f, 60f),
            farElbow = JointPoint(179f, 70f),
            farWrist = JointPoint(204f, 58f),
            farHand = JointPoint(211f, 57f),
        ),
        peakPose = standingElbowBasePose.copy(
            nearElbow = JointPoint(180f, 60f),
            nearWrist = JointPoint(205f, 60f),
            nearHand = JointPoint(209f, 51f),
            farElbow = JointPoint(179f, 68f),
            farWrist = JointPoint(202f, 53f),
            farHand = JointPoint(209f, 51f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
    ExerciseAnimationSpec.frontal(
        mediaKey = ExerciseMediaKeys.WRIST_PRAYER_STRETCH,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.NONE,
        stageSurface = StageSurface.NONE,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = frontalStandingBasePose.copy(
            leftElbow = JointPoint(133f, 73f),
            leftWrist = JointPoint(156.5f, 64f),
            leftHand = JointPoint(157.5f, 55f),
            rightElbow = JointPoint(187f, 73f),
            rightWrist = JointPoint(163.5f, 64f),
            rightHand = JointPoint(162.5f, 55f),
        ),
        peakPose = frontalStandingBasePose.copy(
            leftElbow = JointPoint(132f, 76f),
            leftWrist = JointPoint(156.5f, 82f),
            leftHand = JointPoint(157.5f, 73f),
            rightElbow = JointPoint(188f, 76f),
            rightWrist = JointPoint(163.5f, 82f),
            rightHand = JointPoint(162.5f, 73f),
        ),
        activeBodyParts = setOf(FrontalBodyPart.LEFT_ARM, FrontalBodyPart.RIGHT_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.QUADRUPED_WRIST_ROCKS,
        scaleGroup = ExerciseScaleGroup.FLOOR,
        bilateralMode = ExerciseBilateralMode.NONE,
        stageSurface = StageSurface.FLOOR_MAT,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = BodyPose(
            head = JointPoint(200f, 94f),
            shoulder = JointPoint(176f, 96f),
            spineControl = JointPoint(144f, 96f),
            hip = JointPoint(112f, 96f),
            nearElbow = JointPoint(180f, 124f),
            nearWrist = JointPoint(184f, 152f),
            nearHand = JointPoint(193f, 154f),
            farElbow = JointPoint(175f, 123f),
            farWrist = JointPoint(179f, 151f),
            farHand = JointPoint(188f, 153f),
            nearKnee = JointPoint(112f, 149f),
            nearAnkle = JointPoint(76f, 149f),
            farKnee = JointPoint(117f, 148f),
            farAnkle = JointPoint(81f, 148f),
            nearFoot = JointPoint(66f, 152f),
            farFoot = JointPoint(71f, 151f),
        ),
        peakPose = BodyPose(
            head = JointPoint(222f, 94f),
            shoulder = JointPoint(198f, 96f),
            spineControl = JointPoint(160f, 96f),
            hip = JointPoint(124f, 96f),
            nearElbow = JointPoint(192f, 124f),
            nearWrist = JointPoint(184f, 152f),
            nearHand = JointPoint(193f, 154f),
            farElbow = JointPoint(187f, 123f),
            farWrist = JointPoint(179f, 151f),
            farHand = JointPoint(188f, 153f),
            nearKnee = JointPoint(112f, 149f),
            nearAnkle = JointPoint(76f, 149f),
            farKnee = JointPoint(117f, 148f),
            farAnkle = JointPoint(81f, 148f),
            nearFoot = JointPoint(66f, 152f),
            farFoot = JointPoint(71f, 151f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM, ExerciseBodyPart.FAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.ECC_WRIST_EXT_DB,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.BENCH_SEATED,
        equipmentProps = listOf(
            StageEquipmentProp.Dumbbells(showFarWrist = false, showNearWrist = true),
        ),
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = seatedElbowBasePose.copy(
            nearElbow = JointPoint(156f, 110f),
            nearWrist = JointPoint(185f, 108f),
            nearHand = JointPoint(193f, 102f),
        ),
        peakPose = seatedElbowBasePose.copy(
            nearElbow = JointPoint(156f, 110f),
            nearWrist = JointPoint(185f, 112f),
            nearHand = JointPoint(193f, 119f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
    ExerciseAnimationSpec(
        mediaKey = ExerciseMediaKeys.FOREARM_BAND_TWIST,
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.BENCH_SEATED,
        equipmentProps = listOf(
            StageEquipmentProp.ResistanceBand(
                startAnchor = StagePropAnchor.FixedPoint(x = 186f, y = 154f),
                endAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
            ),
        ),
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = seatedElbowBasePose.copy(
            nearElbow = JointPoint(156f, 110f),
            nearWrist = JointPoint(185f, 112f),
            nearHand = JointPoint(193f, 117f),
        ),
        peakPose = seatedElbowBasePose.copy(
            nearElbow = JointPoint(156f, 110f),
            nearWrist = JointPoint(185f, 106f),
            nearHand = JointPoint(193f, 100f),
        ),
        activeBodyParts = setOf(ExerciseBodyPart.NEAR_ARM),
    ),
)
