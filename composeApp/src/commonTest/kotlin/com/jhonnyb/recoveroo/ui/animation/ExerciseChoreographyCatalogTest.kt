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

    @Test
    fun allCatalogExercisesConserveInPlaneBoneLengths() {
        // Explicit allowlist ONLY for limbs genuinely rotating out-of-plane toward/away from the
        // 2D camera (frontal seated/squatting/marching thighs, perspective-mat rolling knees,
        // forward Pallof press / band pull-aparts, and cross-body arm reach).
        val allowedOutOfPlaneForeshortening = setOf(
            "thoracic_open_book:nUArm",
            "thoracic_open_book:nFArm",
            "piriformis_stretch:nThigh",
            "piriformis_stretch:nShin",
            "seated_glute_release:nThigh",
            "supine_knee_rocks:nThigh",
            "supine_knee_rocks:fThigh",
            "supine_knee_rocks:nShin",
            "supine_knee_rocks:fShin",
            "supine_spinal_twist:nThigh",
            "supine_spinal_twist:fThigh",
            "supine_spinal_twist:nFArm",
            "supine_bent_knee_fallout:nThigh",
            "supine_bent_knee_fallout:nShin",
            "fire_hydrant:nThigh",
            "seated_ql_stretch:lThigh",
            "seated_ql_stretch:rThigh",
            "seated_dowel_t_rot:lThigh",
            "seated_dowel_t_rot:rThigh",
            "ankle_band_eversion:lThigh",
            "ankle_band_eversion:rThigh",
            "pallof_press_standing:lFArm",
            "pallof_press_standing:rFArm",
            "hip_rotation_switches:lThigh",
            "hip_rotation_switches:rThigh",
            "frog_stretch_rocks:lShin",
            "frog_stretch_rocks:rShin",
            "frog_stretch_rocks:torso",
            "goblet_squat:lThigh",
            "goblet_squat:rThigh",
            "single_leg_sit_to_stand:lThigh",
            "single_leg_sit_to_stand:rThigh",
            "lateral_step_up:lThigh",
            "anterior_step_down:lThigh",
            "anterior_step_down:lShin",
            "single_leg_stance:rThigh",
            "single_leg_head_turns:rThigh",
            "lateral_hop_stick:lThigh",
            "lateral_hop_stick:rThigh",
            "cross_body_shoulder_stretch:rUArm",
            "band_pull_aparts:lUArm",
            "band_pull_aparts:rUArm",
            "band_pull_aparts:lFArm",
            "band_pull_aparts:rFArm",
        )
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val samples = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)
            if (spec.isFrontalRig) {
                val frames = samples.map { p ->
                    ExercisePoseEvaluator.evaluateFrontalFrame(spec, p, 0.30f, ExerciseSide.LEFT).pose
                }
                fun checkF(name: String, minOk: Float, extractor: (com.jhonnyb.recoveroo.domain.model.FrontalBodyPose) -> Float) {
                    if ("${spec.mediaKey}:$name" in allowedOutOfPlaneForeshortening) return
                    val lens = frames.map(extractor)
                    val lo = lens.min()
                    val hi = lens.max()
                    val ratio = if (lo > 0.01f) hi / lo else 99f
                    if (ratio > 1.22f || lo < minOk) {
                        issues += "FRONTAL ${spec.mediaKey} [$name]: min=${lo.toInt()} max=${hi.toInt()} ratio=${(ratio * 100).toInt()}%"
                    }
                }
                checkF("lThigh", 16f) { hypot(it.leftKnee.x - it.leftHip.x, it.leftKnee.y - it.leftHip.y) }
                checkF("rThigh", 16f) { hypot(it.rightKnee.x - it.rightHip.x, it.rightKnee.y - it.rightHip.y) }
                checkF("lShin", 20f) { hypot(it.leftAnkle.x - it.leftKnee.x, it.leftAnkle.y - it.leftKnee.y) }
                checkF("rShin", 20f) { hypot(it.rightAnkle.x - it.rightKnee.x, it.rightAnkle.y - it.rightKnee.y) }
                checkF("lUArm", 14f) { hypot(it.leftElbow.x - it.leftShoulder.x, it.leftElbow.y - it.leftShoulder.y) }
                checkF("rUArm", 14f) { hypot(it.rightElbow.x - it.rightShoulder.x, it.rightElbow.y - it.rightShoulder.y) }
                checkF("lFArm", 14f) { hypot(it.leftWrist.x - it.leftElbow.x, it.leftWrist.y - it.leftElbow.y) }
                checkF("rFArm", 14f) { hypot(it.rightWrist.x - it.rightElbow.x, it.rightWrist.y - it.rightElbow.y) }
                checkF("torso", 30f) {
                    val sx = (it.leftShoulder.x + it.rightShoulder.x) * 0.5f
                    val sy = (it.leftShoulder.y + it.rightShoulder.y) * 0.5f
                    val hx = (it.leftHip.x + it.rightHip.x) * 0.5f
                    val hy = (it.leftHip.y + it.rightHip.y) * 0.5f
                    hypot(sx - hx, sy - hy)
                }
            } else {
                val frames = samples.map { p ->
                    ExercisePoseEvaluator.evaluateFrame(spec, p, 0.30f, ExerciseSide.LEFT).pose
                }
                fun checkP(name: String, minOk: Float, extractor: (com.jhonnyb.recoveroo.domain.model.BodyPose) -> Float) {
                    if ("${spec.mediaKey}:$name" in allowedOutOfPlaneForeshortening) return
                    val lens = frames.map(extractor)
                    val lo = lens.min()
                    val hi = lens.max()
                    val ratio = if (lo > 0.01f) hi / lo else 99f
                    if (ratio > 1.22f || lo < minOk) {
                        issues += "PROFILE ${spec.mediaKey} [$name]: min=${lo.toInt()} max=${hi.toInt()} ratio=${(ratio * 100).toInt()}%"
                    }
                }
                checkP("torso", 32f) { hypot(it.shoulder.x - it.hip.x, it.shoulder.y - it.hip.y) }
                checkP("neck", 14f) { hypot(it.head.x - it.shoulder.x, it.head.y - it.shoulder.y) }
                checkP("nThigh", 24f) { hypot(it.nearKnee.x - it.hip.x, it.nearKnee.y - it.hip.y) }
                checkP("fThigh", 24f) { hypot(it.farKnee.x - it.hip.x, it.farKnee.y - it.hip.y) }
                checkP("nShin", 24f) { hypot(it.nearAnkle.x - it.nearKnee.x, it.nearAnkle.y - it.nearKnee.y) }
                checkP("fShin", 24f) { hypot(it.farAnkle.x - it.farKnee.x, it.farAnkle.y - it.farKnee.y) }
                checkP("nUArm", 14f) { hypot(it.nearElbow.x - it.shoulder.x, it.nearElbow.y - it.shoulder.y) }
                checkP("nFArm", 14f) { hypot(it.nearWrist.x - it.nearElbow.x, it.nearWrist.y - it.nearElbow.y) }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} in-plane biomechanical bone-conservation issues:\n" + issues.joinToString("\n"),
        )
    }
}
