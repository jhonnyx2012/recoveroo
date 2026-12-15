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

    @Test
    fun gravityHopCurveProducesSymmetricParabolicApexWithoutFloorDip() {
        val hopSpec = ExerciseAnimationSpec.frontal(
            mediaKey = "gravity_hop_test",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.FLOOR_MAT,
            breathTarget = ExerciseBreathTarget.NONE,
            motionCurve = ExerciseMotionCurve.GRAVITY_HOP,
            restPose = standingRestPose.copy(
                head = JointPoint(153f, 38f),
                neckBase = JointPoint(153f, 54f),
                leftShoulder = JointPoint(141f, 61f),
                rightShoulder = JointPoint(165f, 61f),
                leftHip = JointPoint(147f, 99f),
                rightHip = JointPoint(159f, 99f),
                leftAnkle = JointPoint(147f, 153.5f),
                rightAnkle = JointPoint(159f, 146.5f),
            ),
            peakPose = standingRestPose.copy(
                head = JointPoint(167f, 38f),
                neckBase = JointPoint(167f, 54f),
                leftShoulder = JointPoint(155f, 61f),
                rightShoulder = JointPoint(179f, 61f),
                leftHip = JointPoint(161f, 99f),
                rightHip = JointPoint(173f, 99f),
                leftAnkle = JointPoint(161f, 146.5f),
                rightAnkle = JointPoint(173f, 153.5f),
            ),
            activeBodyParts = setOf(FrontalBodyPart.LEFT_THIGH, FrontalBodyPart.RIGHT_THIGH),
        )

        val moveSpan = (1f - 0.30f * 0.90f) * 0.5f
        val extendApex = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = hopSpec,
            cycleProgress = moveSpan * 0.37f,
            peakHoldRatio = 0.30f,
            activeSide = ExerciseSide.LEFT,
        ).pose
        val returnApex = ExercisePoseEvaluator.evaluateFrontalFrame(
            spec = hopSpec,
            cycleProgress = moveSpan + (0.30f * 0.90f) + moveSpan * 0.37f,
            peakHoldRatio = 0.30f,
            activeSide = ExerciseSide.LEFT,
        ).pose

        assertTrue(extendApex.head.y < 33.5f, "Expected parabolic upward lift during extend flight")
        assertTrue(
            kotlin.math.abs(extendApex.head.y - returnApex.head.y) < 0.5f,
            "Expected symmetric gravity hop apex height in both directions",
        )
        for (step in 0..40) {
            val pose = ExercisePoseEvaluator.evaluateFrontalFrame(hopSpec, step / 40f, 0.30f, ExerciseSide.LEFT).pose
            assertTrue(pose.leftAnkle.y <= 155f && pose.rightAnkle.y <= 155f)
        }
    }

    @Test
    fun crownPinnedArmKeepsWristLockedToHeadCrownAndElbowBentOutward() {
        val trapSpec = ExerciseAnimationSpec.frontal(
            mediaKey = "crown_pin_test",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.NONE,
            breathTarget = ExerciseBreathTarget.NONE,
            pinWorkingHandToHeadCrown = true,
            restPose = standingRestPose.copy(
                leftElbow = JointPoint(132.5f, 38f),
                leftWrist = JointPoint(154.5f, 25.2f),
                leftHand = JointPoint(163.5f, 25.0f),
            ),
            peakPose = standingRestPose.copy(
                head = JointPoint(150.5f, 38.2f),
                leftElbow = JointPoint(125.8f, 45.2f),
                leftWrist = JointPoint(144.2f, 30.8f),
                leftHand = JointPoint(153.0f, 27.5f),
            ),
            activeBodyParts = setOf(FrontalBodyPart.HEAD_NECK),
        )

        val rig = requireNotNull(trapSpec.frontalRig)
        val startDist = kotlin.math.hypot(
            rig.restPose.leftWrist.x - rig.restPose.head.x,
            rig.restPose.leftWrist.y - rig.restPose.head.y,
        )
        for (step in 0..10) {
            val pose = ExercisePoseEvaluator.evaluateFrontalFrame(trapSpec, step * 0.035f, 0.30f, ExerciseSide.LEFT).pose
            val curDist = kotlin.math.hypot(pose.leftWrist.x - pose.head.x, pose.leftWrist.y - pose.head.y)
            assertTrue(
                kotlin.math.abs(curDist - startDist) < 1.0f,
                "Expected wrist-to-head distance to stay pinned ($curDist vs $startDist)",
            )
            assertTrue(
                pose.leftElbow.x < pose.leftShoulder.x - 8f,
                "Expected left crown-pinned elbow to bend outward left of shoulder (${pose.leftElbow.x} vs ${pose.leftShoulder.x})",
            )
            val hand = requireNotNull(pose.leftHand)
            assertTrue(
                hand.y <= pose.head.y - 4f,
                "Expected crown-pinned hand to stay resting atop the head (${hand.y} vs ${pose.head.y})",
            )
        }
    }

    @Test
    fun quadrupedThreadArmSlidesFlushAlongFloorMatWithoutDippingBelow() {
        val threadSpec = ExerciseAnimationSpec.frontal(
            mediaKey = "thread_slide_test",
            scaleGroup = ExerciseScaleGroup.FLOOR,
            bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
            stageSurface = StageSurface.FLOOR_MAT,
            breathTarget = ExerciseBreathTarget.NONE,
            isFrontQuadrupedThread = true,
            restPose = FrontalBodyPose(
                head = JointPoint(160f, 96f),
                neckBase = JointPoint(160f, 108f),
                leftShoulder = JointPoint(145f, 111f),
                rightShoulder = JointPoint(175f, 111f),
                leftElbow = JointPoint(145f, 133.4f),
                leftWrist = JointPoint(145f, 155.8f),
                leftHand = JointPoint(138.5f, 155.8f),
                rightElbow = JointPoint(175f, 133.4f),
                rightWrist = JointPoint(175f, 155.8f),
                rightHand = JointPoint(181.5f, 155.8f),
                leftHip = JointPoint(152f, 92f),
                rightHip = JointPoint(168f, 92f),
                leftKnee = JointPoint(150f, 153f),
                leftAnkle = JointPoint(150f, 153.5f),
                leftFoot = JointPoint(143f, 155.5f),
                rightKnee = JointPoint(170f, 153f),
                rightAnkle = JointPoint(170f, 153.5f),
                rightFoot = JointPoint(177f, 155.5f),
            ),
            peakPose = FrontalBodyPose(
                head = JointPoint(157.5f, 148.5f),
                neckBase = JointPoint(154f, 139f),
                leftShoulder = JointPoint(143f, 123f),
                rightShoulder = JointPoint(160f, 148f),
                leftElbow = JointPoint(129f, 139.0f),
                leftWrist = JointPoint(145f, 155.8f),
                leftHand = JointPoint(138.5f, 155.8f),
                rightElbow = JointPoint(138.0f, 151.9f),
                rightWrist = JointPoint(116.0f, 155.8f),
                rightHand = JointPoint(109.5f, 155.8f),
                leftHip = JointPoint(152f, 92f),
                rightHip = JointPoint(168f, 92f),
                leftKnee = JointPoint(150f, 153f),
                leftAnkle = JointPoint(150f, 153.5f),
                leftFoot = JointPoint(143f, 155.5f),
                rightKnee = JointPoint(170f, 153f),
                rightAnkle = JointPoint(170f, 153.5f),
                rightFoot = JointPoint(177f, 155.5f),
            ),
            activeBodyParts = setOf(FrontalBodyPart.TORSO, FrontalBodyPart.RIGHT_ARM),
        )

        for (step in 0..20) {
            val pose = ExercisePoseEvaluator.evaluateFrontalFrame(
                spec = threadSpec,
                cycleProgress = step / 20f,
                peakHoldRatio = 0.30f,
                activeSide = ExerciseSide.LEFT,
            ).pose
            assertEquals(155.8f, pose.rightWrist.y, 0.05f)
            assertEquals(155.8f, pose.leftWrist.y, 0.05f)
            assertEquals((pose.rightShoulder.x + pose.rightWrist.x) * 0.5f, pose.rightElbow.x, 0.1f)
            assertEquals((pose.rightShoulder.y + pose.rightWrist.y) * 0.5f, pose.rightElbow.y, 0.1f)
            assertEquals(155.8f, requireNotNull(pose.rightHand).y, 0.05f)
        }
    }

    @Test
    fun copenhagenLongLeverKeepsTopLegStraightWithZeroKneeValgus() {
        val copenhagenSpec = ExerciseAnimationSpec.frontal(
            mediaKey = "copenhagen_long_test",
            scaleGroup = ExerciseScaleGroup.FLOOR,
            bilateralMode = ExerciseBilateralMode.HORIZONTAL_MIRROR,
            stageSurface = StageSurface.BENCH_REAR,
            breathTarget = ExerciseBreathTarget.NONE,
            restPose = FrontalBodyPose(
                head = JointPoint(230f, 114f),
                neckBase = JointPoint(216f, 117.5f),
                leftShoulder = JointPoint(208f, 108f),
                rightShoulder = JointPoint(213f, 129.5f),
                leftElbow = JointPoint(188f, 110f),
                leftWrist = JointPoint(170f, 125.5f),
                rightElbow = JointPoint(215f, 152.5f),
                rightWrist = JointPoint(239f, 152.5f),
                leftHip = JointPoint(168f, 126.5f),
                rightHip = JointPoint(171f, 141.5f),
                leftKnee = JointPoint(131.9f, 121.0f),
                leftAnkle = JointPoint(95.8f, 115.5f),
                leftFoot = JointPoint(93.3f, 106.0f),
                rightKnee = JointPoint(135.4f, 147.0f),
                rightAnkle = JointPoint(99.8f, 152.5f),
                rightFoot = JointPoint(97.3f, 144.0f),
            ),
            peakPose = FrontalBodyPose(
                head = JointPoint(233f, 112f),
                neckBase = JointPoint(219f, 116f),
                leftShoulder = JointPoint(212f, 106.5f),
                rightShoulder = JointPoint(215f, 128.5f),
                leftElbow = JointPoint(190f, 99f),
                leftWrist = JointPoint(170f, 112.5f),
                rightElbow = JointPoint(215f, 152.5f),
                rightWrist = JointPoint(239f, 152.5f),
                leftHip = JointPoint(168f, 113.5f),
                rightHip = JointPoint(171f, 128.5f),
                leftKnee = JointPoint(131.5f, 114.5f),
                leftAnkle = JointPoint(95.0f, 115.5f),
                leftFoot = JointPoint(92.5f, 106.0f),
                rightKnee = JointPoint(135.6f, 135.0f),
                rightAnkle = JointPoint(100.2f, 141.5f),
                rightFoot = JointPoint(97.7f, 133.0f),
            ),
            activeBodyParts = setOf(FrontalBodyPart.LEFT_THIGH, FrontalBodyPart.LEFT_SHIN, FrontalBodyPart.TORSO),
        )

        for (step in 0..20) {
            val pose = ExercisePoseEvaluator.evaluateFrontalFrame(
                spec = copenhagenSpec,
                cycleProgress = step / 20f,
                peakHoldRatio = 0.30f,
                activeSide = ExerciseSide.LEFT,
            ).pose
            val midX = (pose.leftHip.x + pose.leftAnkle.x) * 0.5f
            val midY = (pose.leftHip.y + pose.leftAnkle.y) * 0.5f
            val kneeDeviation = kotlin.math.hypot(pose.leftKnee.x - midX, pose.leftKnee.y - midY)
            assertTrue(
                kneeDeviation < 0.75f,
                "Expected Copenhagen Long Lever top knee to stay strictly straight (deviation=$kneeDeviation)",
            )
            assertTrue(
                pose.rightFoot.y >= 131.5f,
                "Expected bottom foot to stay strictly beneath bench seat (y=${pose.rightFoot.y})",
            )
        }
    }
}
