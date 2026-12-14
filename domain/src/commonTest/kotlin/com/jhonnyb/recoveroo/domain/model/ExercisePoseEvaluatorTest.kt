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
}
