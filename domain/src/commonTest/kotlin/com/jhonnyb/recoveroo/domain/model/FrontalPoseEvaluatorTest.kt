package com.jhonnyb.recoveroo.domain.model

import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FrontalPoseEvaluatorTest {

    private val standingRestPose = FrontalBodyPose(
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
        headTurnOffset = 0f,
    )

    private val wallAngelPeakPose = standingRestPose.copy(
        leftElbow = JointPoint(124f, 34f),
        leftWrist = JointPoint(130f, 10f),
        rightElbow = JointPoint(196f, 34f),
        rightWrist = JointPoint(190f, 10f),
    )

    private val unilateralNeckAndArmSpec = ExerciseAnimationSpec.frontal(
        mediaKey = "frontal_neck_and_arm_test",
        scaleGroup = ExerciseScaleGroup.VERTICAL,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.WALL_BACK,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = standingRestPose,
        peakPose = standingRestPose.copy(
            head = JointPoint(167f, 35f),
            leftElbow = JointPoint(118f, 56f),
            leftWrist = JointPoint(92f, 56f),
            headTurnOffset = 0.75f,
        ),
        activeBodyParts = setOf(
            FrontalBodyPart.HEAD_NECK,
            FrontalBodyPart.LEFT_ARM,
        ),
    )

    @Test
    fun frontalOpenChainArmPreservesRigidLengthWhilePlantedFeetStayAnchored() {
        val wallAngelSpec = ExerciseAnimationSpec.frontal(
            mediaKey = "wall_angels_test",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.WALL_BACK,
            breathTarget = ExerciseBreathTarget.NONE,
            restPose = standingRestPose,
            peakPose = wallAngelPeakPose,
            activeBodyParts = setOf(FrontalBodyPart.LEFT_ARM, FrontalBodyPart.RIGHT_ARM),
        )

        val midLift = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = wallAngelSpec,
            cycleProgress = 0.2f,
            peakHoldRatio = 0.30f,
            activeSide = ExerciseSide.LEFT,
        )

        assertEquals(ExercisePhase.EXTEND, midLift.phase)
        assertFalse(midLift.shouldMirrorHorizontally)
        assertFalse(midLift.isLimbSwapped)

        // Planted feet remain anchored at exact rest coordinates
        assertEquals(standingRestPose.leftFoot.x, midLift.pose.leftFoot.x, 0.01f)
        assertEquals(standingRestPose.leftFoot.y, midLift.pose.leftFoot.y, 0.01f)
        assertEquals(standingRestPose.rightFoot.x, midLift.pose.rightFoot.x, 0.01f)
        assertEquals(standingRestPose.rightFoot.y, midLift.pose.rightFoot.y, 0.01f)

        // Open-chain upper arm preserves rigid length during polar arc interpolation
        val restUpperArm = hypot(
            standingRestPose.leftElbow.x - standingRestPose.leftShoulder.x,
            standingRestPose.leftElbow.y - standingRestPose.leftShoulder.y,
        )
        val peakUpperArm = hypot(
            wallAngelPeakPose.leftElbow.x - wallAngelPeakPose.leftShoulder.x,
            wallAngelPeakPose.leftElbow.y - wallAngelPeakPose.leftShoulder.y,
        )
        val midUpperArm = hypot(
            midLift.pose.leftElbow.x - midLift.pose.leftShoulder.x,
            midLift.pose.leftElbow.y - midLift.pose.leftShoulder.y,
        )
        val minExpected = minOf(restUpperArm, peakUpperArm) - 0.2f
        val maxExpected = maxOf(restUpperArm, peakUpperArm) + 0.2f
        assertTrue(
            midUpperArm in minExpected..maxExpected,
            "Expected mid-swing frontal upper arm ($midUpperArm) within $minExpected..$maxExpected",
        )
    }

    @Test
    fun oppositeLimbSwapMirrorsFrontalPoseActivePartsAndHeadTurnOffset() {
        val leftPeak = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = unilateralNeckAndArmSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.LEFT,
        )
        val rightPeak = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = unilateralNeckAndArmSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.RIGHT,
        )

        assertEquals(ExercisePhase.HOLD, leftPeak.phase)
        assertEquals(ExercisePhase.HOLD, rightPeak.phase)
        assertFalse(leftPeak.isLimbSwapped)
        assertTrue(rightPeak.isLimbSwapped)
        assertFalse(rightPeak.shouldMirrorHorizontally)

        // Active parts swap LEFT_ARM -> RIGHT_ARM while preserving midline HEAD_NECK
        assertEquals(
            setOf(FrontalBodyPart.HEAD_NECK, FrontalBodyPart.RIGHT_ARM),
            rightPeak.activeBodyParts,
        )

        // Head turn offset negates cleanly for opposite cervical rotation
        assertEquals(0.75f, leftPeak.pose.headTurnOffset, 0.01f)
        assertEquals(-0.75f, rightPeak.pose.headTurnOffset, 0.01f)

        // Mirrored head and lifted wrist sit symmetrically across centerX = 160f
        assertEquals(153f, rightPeak.pose.head.x, 0.2f)
        assertEquals(228f, rightPeak.pose.rightWrist.x, 0.5f)
        assertEquals(standingRestPose.leftWrist.x, rightPeak.pose.leftWrist.x, 0.5f)
    }

    @Test
    fun horizontalMirrorModeSetsMirrorFlagOnlyOnRightSideForFrontalRig() {
        val mirroredSpec = unilateralNeckAndArmSpec.copy(
            bilateralMode = ExerciseBilateralMode.HORIZONTAL_MIRROR,
        )

        val leftFrame = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = mirroredSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.LEFT,
        )
        val rightFrame = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = mirroredSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.RIGHT,
        )

        assertFalse(leftFrame.shouldMirrorHorizontally)
        assertFalse(leftFrame.isLimbSwapped)
        assertTrue(rightFrame.shouldMirrorHorizontally)
        assertFalse(rightFrame.isLimbSwapped)
    }

    @Test
    fun resolveFrontalPropAnchorMapsNearFarMidlineOffsetAndFixedPoints() {
        val nearWrist = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST)
        val farWrist = StagePropAnchor.Joint(StageAnchorJoint.FAR_WRIST)
        val shoulderMidpoint = StagePropAnchor.Joint(StageAnchorJoint.SHOULDER)
        val offsetHip = StagePropAnchor.JointWithOffset(StageAnchorJoint.HIP, offsetX = 4f, offsetY = -3f)
        val fixedAnchor = StagePropAnchor.FixedPoint(x = 72f, y = 95f)

        // Viewer-right (right*) maps to NEAR_*; viewer-left (left*) maps to FAR_*
        assertEquals(
            standingRestPose.rightWrist,
            ExercisePoseEvaluator.resolveFrontalPropAnchor(nearWrist, standingRestPose, swapLeftAndRight = false),
        )
        assertEquals(
            standingRestPose.leftWrist,
            ExercisePoseEvaluator.resolveFrontalPropAnchor(farWrist, standingRestPose, swapLeftAndRight = false),
        )
        // Swapping flips NEAR_WRIST -> leftWrist
        assertEquals(
            standingRestPose.leftWrist,
            ExercisePoseEvaluator.resolveFrontalPropAnchor(nearWrist, standingRestPose, swapLeftAndRight = true),
        )
        // Midline SHOULDER resolves to midpoint between leftShoulder and rightShoulder
        assertEquals(
            JointPoint(160f, 56f),
            ExercisePoseEvaluator.resolveFrontalPropAnchor(shoulderMidpoint, standingRestPose),
        )
        assertEquals(
            JointPoint(164f, 95f),
            ExercisePoseEvaluator.resolveFrontalPropAnchor(offsetHip, standingRestPose, swapLeftAndRight = true),
        )
        assertEquals(
            JointPoint(72f, 95f),
            ExercisePoseEvaluator.resolveFrontalPropAnchor(fixedAnchor, standingRestPose, swapLeftAndRight = true),
        )
    }

    @Test
    fun computeSampledBoundsIncludesWallBackAndFrontalEquipmentProps() {
        val bareFrontalSpec = ExerciseAnimationSpec.frontal(
            mediaKey = "frontal_bare_test",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.NONE,
            breathTarget = ExerciseBreathTarget.NONE,
            restPose = standingRestPose,
            peakPose = standingRestPose,
            activeBodyParts = setOf(FrontalBodyPart.TORSO),
        )
        val proppedFrontalSpec = bareFrontalSpec.copy(
            mediaKey = "frontal_propped_test",
            stageSurface = StageSurface.WALL_BACK,
            equipmentProps = listOf(
                StageEquipmentProp.ResistanceBand(
                    startAnchor = StagePropAnchor.FixedPoint(x = 58f, y = 104f),
                    endAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
                ),
                StageEquipmentProp.DowelOrCane(
                    startAnchor = StagePropAnchor.Joint(StageAnchorJoint.FAR_WRIST),
                    endAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
                    extensionPastEnds = 26f,
                ),
            ),
        )

        val bareBounds = ExercisePoseEvaluator.computeSampledBounds(bareFrontalSpec)
        val proppedBounds = ExercisePoseEvaluator.computeSampledBounds(proppedFrontalSpec)
        val bareRight = bareBounds.left + bareBounds.width
        val proppedRight = proppedBounds.left + proppedBounds.width
        val bareBottom = bareBounds.top + bareBounds.height
        val proppedBottom = proppedBounds.top + proppedBounds.height

        assertTrue(
            proppedBounds.left < bareBounds.left,
            "Expected WALL_BACK + band anchor to widen left bound (${proppedBounds.left} < ${bareBounds.left})",
        )
        assertTrue(
            proppedRight > bareRight,
            "Expected WALL_BACK + dowel extension to widen right bound ($proppedRight > $bareRight)",
        )
        assertTrue(
            proppedBottom > bareBottom,
            "Expected WALL_BACK floor baseboard to expand bottom bound ($proppedBottom > $bareBottom)",
        )

        val groupDimensions = ExercisePoseEvaluator.computeUnifiedGroupDimensions(
            listOf(bareFrontalSpec, proppedFrontalSpec),
        )
        val verticalEnvelope = requireNotNull(groupDimensions[ExerciseScaleGroup.VERTICAL])
        assertEquals(proppedBounds.width, verticalEnvelope.first, 0.01f)
        assertEquals(proppedBounds.height, verticalEnvelope.second, 0.01f)
    }

    @Test
    fun evaluateFrontalFrameRejectsNonFrontalProfileSpec() {
        val profileSpec = ExerciseAnimationSpec(
            mediaKey = "profile_only",
            scaleGroup = ExerciseScaleGroup.FLOOR,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.FLOOR_MAT,
            breathTarget = ExerciseBreathTarget.NONE,
            restPose = BodyPose(
                head = JointPoint(221f, 96f),
                shoulder = JointPoint(198f, 103f),
                spineControl = JointPoint(162f, 103f),
                hip = JointPoint(126f, 104f),
                nearElbow = JointPoint(199f, 127f),
                nearWrist = JointPoint(200f, 152f),
                farElbow = JointPoint(194f, 125f),
                farWrist = JointPoint(195f, 150f),
                nearKnee = JointPoint(128f, 152f),
                nearAnkle = JointPoint(96f, 153f),
                farKnee = JointPoint(123f, 150f),
                farAnkle = JointPoint(92f, 151f),
            ),
            peakPose = BodyPose(
                head = JointPoint(221f, 96f),
                shoulder = JointPoint(198f, 103f),
                spineControl = JointPoint(162f, 103f),
                hip = JointPoint(126f, 104f),
                nearElbow = JointPoint(199f, 127f),
                nearWrist = JointPoint(200f, 152f),
                farElbow = JointPoint(194f, 125f),
                farWrist = JointPoint(195f, 150f),
                nearKnee = JointPoint(128f, 152f),
                nearAnkle = JointPoint(96f, 153f),
                farKnee = JointPoint(123f, 150f),
                farAnkle = JointPoint(92f, 151f),
            ),
            activeBodyParts = setOf(ExerciseBodyPart.SPINE),
        )

        assertFalse(profileSpec.isFrontalRig)
        assertFailsWith<IllegalArgumentException> {
            ExercisePoseEvaluator.evaluateFrontalFrame(
                spec = profileSpec,
                cycleProgress = 0.5f,
                peakHoldRatio = 0.30f,
                activeSide = ExerciseSide.LEFT,
            )
        }
    }
}
