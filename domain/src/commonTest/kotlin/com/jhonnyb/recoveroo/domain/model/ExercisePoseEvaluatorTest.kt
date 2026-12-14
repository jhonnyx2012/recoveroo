package com.jhonnyb.recoveroo.domain.model

import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExercisePoseEvaluatorTest {

    private val quadrupedBase = BodyPose(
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
    )

    private val birdDogSpec = ExerciseAnimationSpec(
        mediaKey = "bird_dog",
        scaleGroup = ExerciseScaleGroup.FLOOR,
        bilateralMode = ExerciseBilateralMode.OPPOSITE_LIMB_SWAP,
        stageSurface = StageSurface.FLOOR_MAT,
        breathTarget = ExerciseBreathTarget.NONE,
        restPose = quadrupedBase,
        peakPose = quadrupedBase.copy(
            nearElbow = JointPoint(222f, 103f),
            nearWrist = JointPoint(247f, 103f),
            farKnee = JointPoint(80f, 104f),
            farAnkle = JointPoint(48f, 104f),
        ),
        activeBodyParts = setOf(
            ExerciseBodyPart.NEAR_ARM,
            ExerciseBodyPart.FAR_THIGH,
            ExerciseBodyPart.FAR_SHIN,
        ),
    )

    @Test
    fun closedChainSupportLimbRemainsPlantedWhileOpenChainLimbPreservesLengthDuringSwing() {
        val midSwing = ExercisePoseEvaluator.evaluateFrame(
            spec = birdDogSpec,
            cycleProgress = 0.2f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.LEFT,
        )

        // Planted support wrist stays anchored at rest coordinates
        assertEquals(quadrupedBase.farWrist.x, midSwing.pose.farWrist.x, 0.01f)
        assertEquals(quadrupedBase.farWrist.y, midSwing.pose.farWrist.y, 0.01f)

        // Open-chain swinging upper arm preserves its exact length mid-arc
        val restArmLength = hypot(
            quadrupedBase.nearElbow.x - quadrupedBase.shoulder.x,
            quadrupedBase.nearElbow.y - quadrupedBase.shoulder.y,
        )
        val midArmLength = hypot(
            midSwing.pose.nearElbow.x - midSwing.pose.shoulder.x,
            midSwing.pose.nearElbow.y - midSwing.pose.shoulder.y,
        )
        assertTrue(abs(restArmLength - midArmLength) < 0.2f)
        assertEquals(ExercisePhase.EXTEND, midSwing.phase)
    }

    @Test
    fun oppositeLimbSwapMirrorsActivePartsAndLimbMotionForRightSide() {
        val rightSidePeak = ExercisePoseEvaluator.evaluateFrame(
            spec = birdDogSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.RIGHT,
        )

        assertEquals(ExercisePhase.HOLD, rightSidePeak.phase)
        assertFalse(rightSidePeak.shouldMirrorHorizontally)
        assertEquals(
            setOf(
                ExerciseBodyPart.FAR_ARM,
                ExerciseBodyPart.NEAR_THIGH,
                ExerciseBodyPart.NEAR_SHIN,
            ),
            rightSidePeak.activeBodyParts,
        )
        assertEquals(247f, rightSidePeak.pose.farWrist.x, 0.5f)
        assertEquals(quadrupedBase.farWrist.x, rightSidePeak.pose.nearWrist.x, 0.5f)
    }

    @Test
    fun horizontalMirrorModeSetsMirrorFlagOnlyOnRightSide() {
        val clamshellSpec = birdDogSpec.copy(
            mediaKey = "clamshell",
            bilateralMode = ExerciseBilateralMode.HORIZONTAL_MIRROR,
            stageSurface = StageSurface.PERSPECTIVE_MAT,
        )

        val leftFrame = ExercisePoseEvaluator.evaluateFrame(
            spec = clamshellSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.LEFT,
        )
        val rightFrame = ExercisePoseEvaluator.evaluateFrame(
            spec = clamshellSpec,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.RIGHT,
        )

        assertFalse(leftFrame.shouldMirrorHorizontally)
        assertTrue(rightFrame.shouldMirrorHorizontally)
    }

    @Test
    fun unifiedGroupDimensionsShareEnvelopeAcrossFloorExercises() {
        val compactFloorSpec = birdDogSpec.copy(
            mediaKey = "glute_bridge",
            peakPose = quadrupedBase,
        )
        val groupDimensions = ExercisePoseEvaluator.computeUnifiedGroupDimensions(
            listOf(birdDogSpec, compactFloorSpec),
        )
        val floorEnvelope = groupDimensions[ExerciseScaleGroup.FLOOR]
        val birdDogBounds = ExercisePoseEvaluator.computeSampledBounds(birdDogSpec)

        assertTrue(floorEnvelope != null)
        assertEquals(birdDogBounds.width, floorEnvelope.first, 0.01f)
        assertEquals(birdDogBounds.height, floorEnvelope.second, 0.01f)
    }

    @Test
    fun lockNeutralNeckKeepsHeadInlineWithSpineAcrossHipHinge() {
        val restStanding = quadrupedBase.copy(
            head = JointPoint(154f, 32f),
            shoulder = JointPoint(154f, 54f),
            spineControl = JointPoint(154f, 74f),
            hip = JointPoint(154f, 94f),
        )
        val peakHinge = restStanding.copy(
            head = JointPoint(202f, 72f),
            shoulder = JointPoint(182f, 82f),
            spineControl = JointPoint(160f, 91f),
            hip = JointPoint(138f, 98f),
        )
        val hingeSpec = birdDogSpec.copy(
            mediaKey = "deadlift_hip_hinge",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.FLOOR_MAT,
            equipmentProps = listOf(StageEquipmentProp.Dumbbells()),
            restPose = restStanding,
            peakPose = peakHinge,
            lockNeutralNeck = true,
        )

        val midHinge = ExercisePoseEvaluator.evaluateFrame(
            spec = hingeSpec,
            cycleProgress = 0.2f,
            peakHoldRatio = 0.30f,
            activeSide = ExerciseSide.LEFT,
        ).pose

        val spineDx = midHinge.shoulder.x - midHinge.hip.x
        val spineDy = midHinge.shoulder.y - midHinge.hip.y
        val neckDx = midHinge.head.x - midHinge.shoulder.x
        val neckDy = midHinge.head.y - midHinge.shoulder.y
        val crossProduct = abs(spineDx * neckDy - spineDy * neckDx)
        assertTrue(crossProduct < 0.1f)
        assertEquals(22f, hypot(neckDx, neckDy), 0.1f)
    }

    @Test
    fun plantedFootRemainsAnchoredWhileHeelPivotsUpward() {
        val restRaise = quadrupedBase.copy(
            nearAnkle = JointPoint(158f, 153.5f),
            nearFoot = JointPoint(147.5f, 155.5f),
        )
        val peakRaise = restRaise.copy(
            nearAnkle = JointPoint(154f, 143.5f),
            nearFoot = JointPoint(147.5f, 155.5f),
        )
        val raiseSpec = birdDogSpec.copy(
            mediaKey = "soleus_heel_raise",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.WALL_LEFT,
            restPose = restRaise,
            peakPose = peakRaise,
        )

        val midRaise = ExercisePoseEvaluator.evaluateFrame(
            spec = raiseSpec,
            cycleProgress = 0.2f,
            peakHoldRatio = 0.30f,
            activeSide = ExerciseSide.LEFT,
        ).pose

        assertEquals(147.5f, midRaise.nearFoot.x, 0.01f)
        assertEquals(155.5f, midRaise.nearFoot.y, 0.01f)
        assertTrue(midRaise.nearAnkle.y < restRaise.nearAnkle.y)
    }

    @Test
    fun propAnchorResolutionHandlesJointOffsetFixedPointAndOppositeLimbSwap() {
        val nearWristAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST)
        val offsetHipAnchor = StagePropAnchor.JointWithOffset(
            joint = StageAnchorJoint.HIP,
            offsetX = 1f,
            offsetY = 8.5f,
        )
        val wallAnchor = StagePropAnchor.FixedPoint(x = 88f, y = 92f)

        assertEquals(
            quadrupedBase.nearWrist,
            ExercisePoseEvaluator.resolvePropAnchor(nearWristAnchor, quadrupedBase, swapNearAndFar = false),
        )
        assertEquals(
            quadrupedBase.farWrist,
            ExercisePoseEvaluator.resolvePropAnchor(nearWristAnchor, quadrupedBase, swapNearAndFar = true),
        )
        assertEquals(
            JointPoint(quadrupedBase.hip.x + 1f, quadrupedBase.hip.y + 8.5f),
            ExercisePoseEvaluator.resolvePropAnchor(offsetHipAnchor, quadrupedBase, swapNearAndFar = true),
        )
        assertEquals(
            JointPoint(88f, 92f),
            ExercisePoseEvaluator.resolvePropAnchor(wallAnchor, quadrupedBase, swapNearAndFar = true),
        )

        val leftFrame = ExercisePoseEvaluator.evaluateFrame(birdDogSpec, 0.5f, 0.35f, ExerciseSide.LEFT)
        val rightFrame = ExercisePoseEvaluator.evaluateFrame(birdDogSpec, 0.5f, 0.35f, ExerciseSide.RIGHT)
        assertFalse(leftFrame.isLimbSwapped)
        assertTrue(rightFrame.isLimbSwapped)
    }

    @Test
    fun computeSampledBoundsExpandsForComposableSurfacesAndAllFiveNewProps() {
        val bareSpec = birdDogSpec.copy(
            mediaKey = "bare_test",
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.NONE,
            peakPose = quadrupedBase,
            equipmentProps = emptyList(),
        )
        val bareBounds = ExercisePoseEvaluator.computeSampledBounds(bareSpec)

        val bandSpec = bareSpec.copy(
            equipmentProps = listOf(
                StageEquipmentProp.ResistanceBand(
                    startAnchor = StagePropAnchor.FixedPoint(x = 20f, y = 90f),
                    endAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
                ),
            ),
        )
        val bandBounds = ExercisePoseEvaluator.computeSampledBounds(bandSpec)
        assertTrue(bandBounds.left < 20f, "Expected band fixed anchor to pull bounds left past 20f")

        val lengthwiseRollerSpec = bareSpec.copy(
            equipmentProps = listOf(
                StageEquipmentProp.FoamRoller(
                    centerAnchor = StagePropAnchor.Joint(StageAnchorJoint.HIP),
                    radius = 9.5f,
                    isLengthwise = true,
                    length = 160f,
                ),
            ),
        )
        val rollerBounds = ExercisePoseEvaluator.computeSampledBounds(lengthwiseRollerSpec)
        assertTrue(rollerBounds.width > bareBounds.width)

        val towelAndStepSpec = bareSpec.copy(
            stageSurface = StageSurface.WALL_LEFT,
            equipmentProps = listOf(
                StageEquipmentProp.StepOrStairs(leftX = 40f, topY = 136f, width = 56f),
                StageEquipmentProp.TowelOrStrap(
                    startAnchor = StagePropAnchor.JointWithOffset(StageAnchorJoint.HEAD, offsetY = 12f),
                    endAnchor = null,
                    foldedWidth = 30f,
                    foldedHeight = 8f,
                ),
                StageEquipmentProp.TowelOrStrap(
                    startAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
                    endAnchor = StagePropAnchor.FixedPoint(x = 270f, y = 120f),
                ),
            ),
        )
        val towelAndStepBounds = ExercisePoseEvaluator.computeSampledBounds(towelAndStepSpec)
        assertTrue(towelAndStepBounds.left < 40f)
        assertTrue(towelAndStepBounds.left + towelAndStepBounds.width > 270f)

        val dowelSpec = bareSpec.copy(
            stageSurface = StageSurface.STEP_LOW,
            equipmentProps = listOf(
                StageEquipmentProp.DowelOrCane(
                    startAnchor = StagePropAnchor.Joint(StageAnchorJoint.FAR_WRIST),
                    endAnchor = StagePropAnchor.Joint(StageAnchorJoint.NEAR_WRIST),
                    extensionPastEnds = 60f,
                ),
            ),
        )
        val dowelBounds = ExercisePoseEvaluator.computeSampledBounds(dowelSpec)
        assertTrue(dowelBounds.left + dowelBounds.width > bareBounds.left + bareBounds.width + 20f)
    }

    @Test
    fun pairedPlantedLimbsStaySynchronizedWithoutDivergingIntoSeparateIkBranches() {
        // Seated-to-standing style pose where a slight 2px parallax offset on farKnee near full
        // extension previously flipped raw cross2d and split nearLeg (IK) vs farLeg (lerp).
        val sitToStandLike = ExerciseAnimationSpec(
            mediaKey = "sync_sit_stand_test",
            scaleGroup = ExerciseScaleGroup.VERTICAL,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.BENCH_SEATED,
            breathTarget = ExerciseBreathTarget.NONE,
            restPose = BodyPose(
                head = JointPoint(148f, 44f),
                shoulder = JointPoint(140f, 68f),
                spineControl = JointPoint(138f, 92f),
                hip = JointPoint(140f, 115f),
                nearElbow = JointPoint(150f, 92f),
                nearWrist = JointPoint(174f, 92f),
                farElbow = JointPoint(146f, 91f),
                farWrist = JointPoint(170f, 91f),
                nearKnee = JointPoint(178f, 117f),
                nearAnkle = JointPoint(174f, 153f),
                farKnee = JointPoint(173f, 116f),
                farAnkle = JointPoint(169f, 151f),
            ),
            peakPose = BodyPose(
                head = JointPoint(170f, 28f),
                shoulder = JointPoint(170f, 48f),
                spineControl = JointPoint(170f, 70f),
                hip = JointPoint(170f, 92f),
                nearElbow = JointPoint(172f, 72f),
                nearWrist = JointPoint(176f, 96f),
                farElbow = JointPoint(168f, 71f),
                farWrist = JointPoint(172f, 95f),
                nearKnee = JointPoint(173f, 123f),
                nearAnkle = JointPoint(174f, 153f),
                farKnee = JointPoint(168f, 122f),
                farAnkle = JointPoint(169f, 151f),
            ),
            activeBodyParts = setOf(ExerciseBodyPart.NEAR_THIGH, ExerciseBodyPart.FAR_THIGH),
        )

        for (step in 1..9) {
            val frame = ExercisePoseEvaluator.evaluateFrame(sitToStandLike, step * 0.04f, 0.25f, ExerciseSide.LEFT)
            val kneeGap = kotlin.math.hypot(
                frame.pose.nearKnee.x - frame.pose.farKnee.x,
                frame.pose.nearKnee.y - frame.pose.farKnee.y,
            )
            assertTrue(
                kneeGap < 12f,
                "Expected paired near/far knees to stay synchronized (gap=$kneeGap at step=$step)",
            )
        }
    }

    @Test
    fun rigidKneelingFoldConservesBoneLengthsAndCoreCenterTracksTorso() {
        val foldSpec = ExerciseAnimationSpec(
            mediaKey = "rigid_fold_test",
            scaleGroup = ExerciseScaleGroup.FLOOR,
            bilateralMode = ExerciseBilateralMode.NONE,
            stageSurface = StageSurface.FLOOR_MAT,
            breathTarget = ExerciseBreathTarget.SPINE,
            rigidKneelingFold = true,
            restPose = quadrupedBase,
            peakPose = BodyPose(
                head = JointPoint(175.5f, 146f),
                shoulder = JointPoint(152.7f, 142f),
                spineControl = JointPoint(117f, 133f),
                hip = JointPoint(82.4f, 137f),
                nearElbow = JointPoint(177.3f, 147.8f),
                nearWrist = JointPoint(202.0f, 153.5f),
                farElbow = JointPoint(173.3f, 146.8f),
                farWrist = JointPoint(198.0f, 152.5f),
                nearKnee = JointPoint(128f, 152f),
                nearAnkle = JointPoint(96f, 153f),
                farKnee = JointPoint(123f, 150f),
                farAnkle = JointPoint(92f, 151f),
            ),
            activeBodyParts = setOf(ExerciseBodyPart.SPINE),
        )

        val startThigh = kotlin.math.hypot(
            quadrupedBase.hip.x - quadrupedBase.nearKnee.x,
            quadrupedBase.hip.y - quadrupedBase.nearKnee.y,
        )
        val startTorso = kotlin.math.hypot(
            quadrupedBase.shoulder.x - quadrupedBase.hip.x,
            quadrupedBase.shoulder.y - quadrupedBase.hip.y,
        )
        for (step in 0..10) {
            val pose = ExercisePoseEvaluator.evaluateFrame(foldSpec, step * 0.035f, 0.30f, ExerciseSide.LEFT).pose
            val thigh = kotlin.math.hypot(pose.hip.x - pose.nearKnee.x, pose.hip.y - pose.nearKnee.y)
            val torso = kotlin.math.hypot(pose.shoulder.x - pose.hip.x, pose.shoulder.y - pose.hip.y)
            assertTrue(
                kotlin.math.abs(thigh - startThigh) < 2.0f,
                "Expected rigid fold thigh length to stay constant ($thigh vs $startThigh)",
            )
            assertTrue(
                kotlin.math.abs(torso - startTorso) < 2.0f,
                "Expected rigid fold torso length to stay constant ($torso vs $startTorso)",
            )
            assertTrue(pose.farWrist.y <= pose.nearWrist.y + 0.1f)
        }

        val asymmetricSpec = birdDogSpec.copy(
            bilateralMode = ExerciseBilateralMode.NONE,
            peakPose = quadrupedBase.copy(
                farKnee = JointPoint(84f, 104f),
                farAnkle = JointPoint(48f, 104f),
                farFoot = JointPoint(46f, 114f),
            ),
        )
        val bounds = ExercisePoseEvaluator.computeSampledBounds(asymmetricSpec)
        val torsoMid = (quadrupedBase.hip.x + quadrupedBase.shoulder.x) * 0.5f
        assertTrue(
            kotlin.math.abs(bounds.coreCenterX - torsoMid) < 4.0f,
            "Expected coreCenterX (${bounds.coreCenterX}) to anchor near torso ($torsoMid), not extreme leg reach",
        )
    }
}
