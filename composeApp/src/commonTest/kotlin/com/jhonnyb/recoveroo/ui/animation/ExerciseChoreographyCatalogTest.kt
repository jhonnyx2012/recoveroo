package com.jhonnyb.recoveroo.ui.animation

import com.jhonnyb.recoveroo.domain.model.ExerciseScaleGroup
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.StageEquipmentProp
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseChoreographyCatalogTest {

    @Test
    fun allSampleSessionExercisesResolveToMatchingSpecsInCatalog() {
        val sampleSession = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises()
        assertEquals(13, sampleSession.size)
        assertEquals(
            listOf(
                ExerciseMediaKeys.CAT_COW,
                ExerciseMediaKeys.CHILDS_POSE,
                ExerciseMediaKeys.MCGILL_CURL_UP,
                ExerciseMediaKeys.GLUTE_BRIDGE,
                ExerciseMediaKeys.HAMSTRING_BRIDGE,
                ExerciseMediaKeys.LYING_LEG_CURL,
                ExerciseMediaKeys.SINGLE_LEG_HIP_HINGE,
                ExerciseMediaKeys.SOLEUS_HEEL_RAISE,
                ExerciseMediaKeys.STANDING_CALF_RAISE,
                ExerciseMediaKeys.WALL_CALF_STRETCH,
                ExerciseMediaKeys.DEADLIFT_HIP_HINGE,
                ExerciseMediaKeys.PIRIFORMIS_STRETCH,
                ExerciseMediaKeys.SEATED_GLUTE_RELEASE,
            ),
            sampleSession.map { it.mediaKey },
        )

        sampleSession.forEach { exercise ->
            val resolved = ExerciseChoreographyCatalog.resolveSpec(exercise.mediaKey)
            assertEquals(exercise.mediaKey, resolved.mediaKey)
        }
    }

    @Test
    fun unknownMediaKeyFallsBackSafelyToBirdDog() {
        val fallback = ExerciseChoreographyCatalog.resolveSpec("non-existent-exercise")
        assertEquals(ExerciseMediaKeys.BIRD_DOG, fallback.mediaKey)
    }

    @Test
    fun allCatalogSpecsResolveToDedicatedCopyResourcesAndBounds() {
        assertEquals(200, ExerciseChoreographyCatalog.allSpecs.size)
        val birdDogTitle = ExerciseCopyCatalog.resolve(ExerciseMediaKeys.BIRD_DOG).title

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val resolvedSpec = ExerciseChoreographyCatalog.resolveSpec(spec.mediaKey)
            val resolvedBounds = ExerciseChoreographyCatalog.resolveBounds(spec.mediaKey)
            val resolvedCopy = ExerciseCopyCatalog.resolve(spec.mediaKey)

            assertEquals(spec.mediaKey, resolvedSpec.mediaKey)
            assertTrue(resolvedBounds.width > 40f && resolvedBounds.height > 40f)
            if (spec.mediaKey != ExerciseMediaKeys.BIRD_DOG) {
                assertTrue(resolvedCopy.title != birdDogTitle)
            }
        }
    }

    @Test
    fun floorAndVerticalScaleGroupsHavePositiveUnifiedDimensions() {
        val floorGroup = ExerciseChoreographyCatalog.unifiedGroupDimensions[ExerciseScaleGroup.FLOOR]
        val verticalGroup = ExerciseChoreographyCatalog.unifiedGroupDimensions[ExerciseScaleGroup.VERTICAL]

        assertTrue(floorGroup != null && floorGroup.first > 100f && floorGroup.second > 60f)
        assertTrue(verticalGroup != null && verticalGroup.first > 80f && verticalGroup.second > 100f)
    }

    @Test
    fun allCatalogExercisesMaintainAnatomicalFootLengthsThroughoutMotion() {
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            listOf(ExerciseSide.LEFT, ExerciseSide.RIGHT).forEach { side ->
                listOf(0f, 0.15f, 0.3f, 0.5f, 0.85f, 1f).forEach { progress ->
                    if (spec.isFrontalRig) {
                        val pose = ExercisePoseEvaluator.evaluateFrontalFrame(
                            spec = spec,
                            cycleProgress = progress,
                            peakHoldRatio = 0.30f,
                            activeSide = side,
                        ).pose
                        val leftFootLength = hypot(
                            pose.leftFoot.x - pose.leftAnkle.x,
                            pose.leftFoot.y - pose.leftAnkle.y,
                        )
                        val rightFootLength = hypot(
                            pose.rightFoot.x - pose.rightAnkle.x,
                            pose.rightFoot.y - pose.rightAnkle.y,
                        )
                        assertTrue(
                            leftFootLength in 6.5f..13.5f,
                            "Expected anatomical leftFoot length for ${spec.mediaKey} ($side, t=$progress), got $leftFootLength",
                        )
                        assertTrue(
                            rightFootLength in 6.5f..13.5f,
                            "Expected anatomical rightFoot length for ${spec.mediaKey} ($side, t=$progress), got $rightFootLength",
                        )
                    } else {
                        val pose = ExercisePoseEvaluator.evaluateFrame(
                            spec = spec,
                            cycleProgress = progress,
                            peakHoldRatio = 0.30f,
                            activeSide = side,
                        ).pose
                        val nearFootLength = hypot(
                            pose.nearFoot.x - pose.nearAnkle.x,
                            pose.nearFoot.y - pose.nearAnkle.y,
                        )
                        val farFootLength = hypot(
                            pose.farFoot.x - pose.farAnkle.x,
                            pose.farFoot.y - pose.farAnkle.y,
                        )
                        assertTrue(
                            nearFootLength in 6.5f..13.5f,
                            "Expected anatomical nearFoot length for ${spec.mediaKey} ($side, t=$progress), got $nearFootLength",
                        )
                        assertTrue(
                            farFootLength in 6.5f..13.5f,
                            "Expected anatomical farFoot length for ${spec.mediaKey} ($side, t=$progress), got $farFootLength",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun birdDogLiftedFootRemainsAlignedStraightBackWithExtendedLeg() {
        val birdDog = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.BIRD_DOG)
        val peakPose = ExercisePoseEvaluator.evaluateFrame(
            spec = birdDog,
            cycleProgress = 0.5f,
            peakHoldRatio = 0.35f,
            activeSide = ExerciseSide.LEFT,
        ).pose

        assertTrue(peakPose.farFoot.x < peakPose.farAnkle.x - 8f)
        assertTrue(abs(peakPose.farFoot.y - peakPose.farAnkle.y) < 3f)
    }

    @Test
    fun sampleSessionUsesConservativeStarterDefaults() {
        val sampleSession = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises()

        sampleSession.forEach { item ->
            assertEquals(1, item.sets, "Expected 1 starter set for ${item.identifier}")
            assertTrue(
                item.targetRepetitions in 1..8,
                "Expected conservative reps (1..8) for ${item.identifier}, got ${item.targetRepetitions}",
            )
            assertTrue(
                item.repetitionPaceSeconds <= 24.0f,
                "Expected conservative hold/pace (<=24s) for ${item.identifier}, got ${item.repetitionPaceSeconds}",
            )
        }
    }

    @Test
    fun legacyEquipmentExercisesComposeExpectedSurfacesAndEquipmentProps() {
        val seatedRelease = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.SEATED_GLUTE_RELEASE)
        assertEquals(StageSurface.PERSPECTIVE_MAT, seatedRelease.stageSurface)
        assertTrue(seatedRelease.equipmentProps.any { it is StageEquipmentProp.MobilityBall })

        val deadlift = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.DEADLIFT_HIP_HINGE)
        assertEquals(StageSurface.FLOOR_MAT, deadlift.stageSurface)
        assertTrue(deadlift.equipmentProps.any { it is StageEquipmentProp.Dumbbells })
    }
}
