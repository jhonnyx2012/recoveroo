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
            "childs_pose_lat_reach:lThigh",
            "childs_pose_lat_reach:rThigh",
            "hip_rotation_switches:lThigh",
            "hip_rotation_switches:rThigh",
            "thread_the_needle:lShin",
            "thread_the_needle:rShin",
            "thread_the_needle:torso",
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
            "banded_er_0deg:rFArm",
            "banded_ir_0deg:rFArm",
            "overhead_90_90_er_band:rFArm",
            "side_lying_db_er:lFArm",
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

    @Test
    fun allCatalogExercisesRespectAnatomicalJointLimitsAndArcs() {
        val issues = mutableListOf<String>()
        val samples = (0..8).map { it / 8f }

        // Only allowlist genuine 3D out-of-plane axial rotations (humerus/hip rotating across the
        // 2D camera plane) where the 2D projection intentionally crosses from one side to the other.
        val allowedAxialProjectionFlips = setOf(
            "banded_er_0deg:rElbow",
            "banded_ir_0deg:rElbow",
            "overhead_90_90_er_band:rElbow",
            "side_lying_db_er:lElbow",
            "clamshell:nearKnee",
            "banded_clamshell:nearKnee",
            "supine_bent_knee_fallout:nearKnee",
            "hip_rotation_switches:lKnee",
            "pallof_press_overhead:lElbow",
            "pallof_press_overhead:rElbow",
            "band_pull_aparts:lElbow",
            "band_pull_aparts:rElbow",
        )

        fun signedTurnDegrees(
            parent: com.jhonnyb.recoveroo.domain.model.JointPoint,
            mid: com.jhonnyb.recoveroo.domain.model.JointPoint,
            child: com.jhonnyb.recoveroo.domain.model.JointPoint,
        ): Float {
            val ax = (mid.x - parent.x).toDouble()
            val ay = (mid.y - parent.y).toDouble()
            val bx = (child.x - mid.x).toDouble()
            val by = (child.y - mid.y).toDouble()
            if (hypot(ax, ay) < 4.0 || hypot(bx, by) < 4.0) return 0f
            val cross = ax * by - ay * bx
            val dot = ax * bx + ay * by
            return (kotlin.math.atan2(cross, dot) * 180.0 / kotlin.math.PI).toFloat()
        }

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig) {
                val rig = requireNotNull(spec.frontalRig)
                val frames = samples.map { p ->
                    ExercisePoseEvaluator.evaluateFrontalFrame(spec, p, 0.30f, ExerciseSide.LEFT).pose
                }
                val isUpright = kotlin.math.abs(rig.restPose.leftShoulder.y - rig.restPose.leftHip.y) >
                    kotlin.math.abs(rig.restPose.leftShoulder.x - rig.restPose.leftHip.x)

                // Guard 1: Frontal arm raising overhead must ALWAYS sweep OUTWARD away from torso
                if (isUpright) {
                    val leftRaisesOverhead = (rig.restPose.leftElbow.y > rig.restPose.leftShoulder.y + 10f) &&
                        (rig.peakPose.leftElbow.y < rig.peakPose.leftShoulder.y - 10f)
                    if (leftRaisesOverhead) {
                        val mid = frames[2]
                        if (mid.leftElbow.x > mid.leftShoulder.x + 6f) {
                            issues += "FRONTAL ${spec.mediaKey} [lArm] sliced inward through torso (elbowX=${mid.leftElbow.x.toInt()} > shoulderX=${mid.leftShoulder.x.toInt()})"
                        }
                    }
                    val rightRaisesOverhead = (rig.restPose.rightElbow.y > rig.restPose.rightShoulder.y + 10f) &&
                        (rig.peakPose.rightElbow.y < rig.peakPose.rightShoulder.y - 10f)
                    if (rightRaisesOverhead) {
                        val mid = frames[2]
                        if (mid.rightElbow.x < mid.rightShoulder.x - 6f) {
                            issues += "FRONTAL ${spec.mediaKey} [rArm] sliced inward through torso (elbowX=${mid.rightElbow.x.toInt()} < shoulderX=${mid.rightShoulder.x.toInt()})"
                        }
                    }
                }

                // Guard 2: No unexpected mid-motion joint bend sign-flips across 180°
                fun checkFrontalJoint(name: String, angles: List<Float>) {
                    if ("${spec.mediaKey}:$name" in allowedAxialProjectionFlips) return
                    val lo = angles.min()
                    val hi = angles.max()
                    if (lo < -14f && hi > 14f) {
                        issues += "FRONTAL ${spec.mediaKey} [$name] bend sign-flip: min=${lo.toInt()}deg max=${hi.toInt()}deg"
                    }
                }
                checkFrontalJoint("lElbow", frames.map { signedTurnDegrees(it.leftShoulder, it.leftElbow, it.leftWrist) })
                checkFrontalJoint("rElbow", frames.map { signedTurnDegrees(it.rightShoulder, it.rightElbow, it.rightWrist) })
                checkFrontalJoint("lKnee", frames.map { signedTurnDegrees(it.leftHip, it.leftKnee, it.leftAnkle) })
                checkFrontalJoint("rKnee", frames.map { signedTurnDegrees(it.rightHip, it.rightKnee, it.rightAnkle) })
            } else {
                val frames = samples.map { p ->
                    ExercisePoseEvaluator.evaluateFrame(spec, p, 0.30f, ExerciseSide.LEFT).pose
                }
                fun checkProfileJoint(name: String, angles: List<Float>) {
                    if ("${spec.mediaKey}:$name" in allowedAxialProjectionFlips) return
                    val lo = angles.min()
                    val hi = angles.max()
                    if (lo < -14f && hi > 14f) {
                        issues += "PROFILE ${spec.mediaKey} [$name] bend sign-flip: min=${lo.toInt()}deg max=${hi.toInt()}deg"
                    }
                }
                val nElbowAngles = frames.map { signedTurnDegrees(it.shoulder, it.nearElbow, it.nearWrist) }
                val fElbowAngles = frames.map { signedTurnDegrees(it.shoulder, it.farElbow, it.farWrist) }
                val nKneeAngles = frames.map { signedTurnDegrees(it.hip, it.nearKnee, it.nearAnkle) }
                val fKneeAngles = frames.map { signedTurnDegrees(it.hip, it.farKnee, it.farAnkle) }

                checkProfileJoint("nearElbow", nElbowAngles)
                checkProfileJoint("farElbow", fElbowAngles)
                checkProfileJoint("nearKnee", nKneeAngles)
                checkProfileJoint("farKnee", fKneeAngles)

                // Guard 3: Facing-aware anatomical hinge-joint hyperextension checks
                val rp = spec.restPose
                val torsoDx = rp.shoulder.x - rp.hip.x
                val torsoDy = rp.shoulder.y - rp.hip.y
                val isUpright = kotlin.math.abs(torsoDy) > kotlin.math.abs(torsoDx) * 0.9f && torsoDy < -15f
                val isSideOrPerspective = spec.stageSurface == StageSurface.PERSPECTIVE_MAT ||
                    spec.stageSurface == StageSurface.ISOMETRIC_CORNER_MAT ||
                    spec.mediaKey.startsWith("side_lying_")
                if (isUpright && !isSideOrPerspective) {
                    val isTallKneeling = rp.nearKnee.y >= 145f && rp.hip.y < 120f
                    val facingRight = if (isTallKneeling) {
                        rp.nearAnkle.x < rp.nearKnee.x
                    } else {
                        val footDx = (rp.nearFoot.x - rp.nearAnkle.x) + (rp.farFoot.x - rp.farAnkle.x)
                        if (kotlin.math.abs(footDx) <= 4f) null else footDx > 0f
                    }
                    if (facingRight != null) {
                        val badKnee = if (facingRight) nKneeAngles.min() < -12f else nKneeAngles.max() > 12f
                        val badFarKnee = if (facingRight) fKneeAngles.min() < -12f else fKneeAngles.max() > 12f
                        val badElbow = if (facingRight) nElbowAngles.max() > 16f else nElbowAngles.min() < -16f
                        if (badKnee) issues += "PROFILE ${spec.mediaKey} [nearKnee hyperext]: min=${nKneeAngles.min().toInt()} max=${nKneeAngles.max().toInt()} facingRight=$facingRight"
                        if (badFarKnee) issues += "PROFILE ${spec.mediaKey} [farKnee hyperext]: min=${fKneeAngles.min().toInt()} max=${fKneeAngles.max().toInt()} facingRight=$facingRight"
                        if (badElbow) issues += "PROFILE ${spec.mediaKey} [nearElbow hyperext]: min=${nElbowAngles.min().toInt()} max=${nElbowAngles.max().toInt()} facingRight=$facingRight"
                    }
                } else if (torsoDx > 20f && kotlin.math.abs(torsoDy) < 20f && !isSideOrPerspective) {
                    val isProne = rp.farKnee.y >= rp.hip.y - 2f &&
                        rp.farAnkle.y >= rp.hip.y - 2f &&
                        rp.farFoot.y >= rp.farAnkle.y - 8f &&
                        rp.nearKnee.y >= rp.hip.y - 2f &&
                        rp.head.y >= rp.shoulder.y - 10f
                    val isSupine = !isProne && (rp.nearKnee.y < rp.hip.y - 8f || rp.nearFoot.y < rp.nearAnkle.y - 4f)
                    if (isSupine) {
                        if (nElbowAngles.min() < -14f) {
                            issues += "PROFILE ${spec.mediaKey} [supine nearElbow hyperext]: min=${nElbowAngles.min().toInt()} max=${nElbowAngles.max().toInt()}"
                        }
                        if (nKneeAngles.max() > 14f) {
                            issues += "PROFILE ${spec.mediaKey} [supine nearKnee hyperext]: min=${nKneeAngles.min().toInt()} max=${nKneeAngles.max().toInt()}"
                        }
                    } else if (isProne) {
                        if (nKneeAngles.min() < -14f) {
                            issues += "PROFILE ${spec.mediaKey} [prone nearKnee hyperext]: min=${nKneeAngles.min().toInt()} max=${nKneeAngles.max().toInt()}"
                        }
                    } else if (rp.nearWrist.y > rp.shoulder.y + 28f && rp.nearKnee.y > rp.hip.y + 28f) {
                        // Quadruped facing right: knees must never hyperextend downward below straight.
                        if (nKneeAngles.min() < -12f) {
                            issues += "PROFILE ${spec.mediaKey} [quadruped nearKnee hyperext]: min=${nKneeAngles.min().toInt()} max=${nKneeAngles.max().toInt()}"
                        }
                        if (fKneeAngles.min() < -12f) {
                            issues += "PROFILE ${spec.mediaKey} [quadruped farKnee hyperext]: min=${fKneeAngles.min().toInt()} max=${fKneeAngles.max().toInt()}"
                        }
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Anatomical joint/sweep audit found ${issues.size} flags:\n" + issues.distinct().joinToString("\n"),
        )
    }

    @Test
    fun allCatalogExercisesAnimateSmoothlyWithoutSnapping() {
        val issues = mutableListOf<String>()
        val steps = 20
        val moveSpan = 0.35f // matches peakHoldRatio = 0.30f

        fun checkTrack(
            specKey: String,
            jointName: String,
            points: List<com.jhonnyb.recoveroo.domain.model.JointPoint>,
        ) {
            val deltas = (0 until points.lastIndex).map { i ->
                hypot(points[i + 1].x - points[i].x, points[i + 1].y - points[i].y)
            }
            for (i in 0 until deltas.lastIndex) {
                val accel = kotlin.math.abs(deltas[i + 1] - deltas[i])
                val isEndpoint = i <= 1 || i >= deltas.lastIndex - 2
                // Under easeInOutCubic over 20 steps, smooth joints decelerate gently to 0 at both
                // ends; any sudden velocity jump indicates an IK cliff or angle-wrap snap.
                val maxAllowedAccel = if (isEndpoint) 4.2f else 6.8f
                if (accel > maxAllowedAccel) {
                    issues += "$specKey [$jointName] snap at step ${i + 1}: d0=${deltas[i].toInt()}px -> d1=${deltas[i + 1].toInt()}px (accel=${accel.toInt()}px)"
                    break
                }
            }
        }

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig) {
                val poses = (0..steps).map { step ->
                    val progress = (step.toFloat() / steps) * moveSpan
                    ExercisePoseEvaluator.evaluateFrontalFrame(spec, progress, 0.30f, ExerciseSide.LEFT).pose
                }
                checkTrack(spec.mediaKey, "lElbow", poses.map { it.leftElbow })
                checkTrack(spec.mediaKey, "lWrist", poses.map { it.leftWrist })
                checkTrack(spec.mediaKey, "rElbow", poses.map { it.rightElbow })
                checkTrack(spec.mediaKey, "rWrist", poses.map { it.rightWrist })
                checkTrack(spec.mediaKey, "lKnee", poses.map { it.leftKnee })
                checkTrack(spec.mediaKey, "lAnkle", poses.map { it.leftAnkle })
                checkTrack(spec.mediaKey, "rKnee", poses.map { it.rightKnee })
                checkTrack(spec.mediaKey, "rAnkle", poses.map { it.rightAnkle })
            } else {
                val poses = (0..steps).map { step ->
                    val progress = (step.toFloat() / steps) * moveSpan
                    ExercisePoseEvaluator.evaluateFrame(spec, progress, 0.30f, ExerciseSide.LEFT).pose
                }
                checkTrack(spec.mediaKey, "nearElbow", poses.map { it.nearElbow })
                checkTrack(spec.mediaKey, "nearWrist", poses.map { it.nearWrist })
                checkTrack(spec.mediaKey, "farElbow", poses.map { it.farElbow })
                checkTrack(spec.mediaKey, "farWrist", poses.map { it.farWrist })
                checkTrack(spec.mediaKey, "nearKnee", poses.map { it.nearKnee })
                checkTrack(spec.mediaKey, "nearAnkle", poses.map { it.nearAnkle })
                checkTrack(spec.mediaKey, "farKnee", poses.map { it.farKnee })
                checkTrack(spec.mediaKey, "farAnkle", poses.map { it.farAnkle })
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} joint snapping discontinuities:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allCatalogExercisesStayAboveFloorMatBaseline() {
        val floorSurfaces = setOf(
            StageSurface.FLOOR_MAT,
            StageSurface.WALL_LEFT,
            StageSurface.WALL_BACK,
            StageSurface.BENCH_SEATED,
            StageSurface.BENCH_REAR,
            StageSurface.BENCH_LONG,
            StageSurface.STEP_LOW,
        )
        val maxJointY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 1.5f // 156.5f
        val maxFootY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y + 0.5f // 158.5f
        val issues = mutableListOf<String>()

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.stageSurface !in floorSurfaces) return@forEach
            val steps = 20
            if (spec.isFrontalRig) {
                val poses = (0..steps).map { step ->
                    ExercisePoseEvaluator.evaluateFrontalFrame(spec, step / steps.toFloat(), 0.30f, ExerciseSide.LEFT).pose
                }
                fun checkY(name: String, limit: Float, ys: List<Float>) {
                    val worst = ys.max()
                    if (worst > limit) {
                        issues += "FRONTAL ${spec.mediaKey} [$name] dips below mat: maxY=${worst.toInt()} > ${limit.toInt()}"
                    }
                }
                checkY("lKnee", maxJointY, poses.map { it.leftKnee.y })
                checkY("rKnee", maxJointY, poses.map { it.rightKnee.y })
                checkY("lAnkle", maxJointY, poses.map { it.leftAnkle.y })
                checkY("rAnkle", maxJointY, poses.map { it.rightAnkle.y })
                checkY("lElbow", maxJointY, poses.map { it.leftElbow.y })
                checkY("rElbow", maxJointY, poses.map { it.rightElbow.y })
                checkY("lWrist", maxJointY, poses.map { it.leftWrist.y })
                checkY("rWrist", maxJointY, poses.map { it.rightWrist.y })
                checkY("lFoot", maxFootY, poses.map { it.leftFoot.y })
                checkY("rFoot", maxFootY, poses.map { it.rightFoot.y })
            } else {
                val poses = (0..steps).map { step ->
                    ExercisePoseEvaluator.evaluateFrame(spec, step / steps.toFloat(), 0.30f, ExerciseSide.LEFT).pose
                }
                fun checkY(name: String, limit: Float, ys: List<Float>) {
                    val worst = ys.max()
                    if (worst > limit) {
                        issues += "PROFILE ${spec.mediaKey} [$name] dips below mat: maxY=${worst.toInt()} > ${limit.toInt()}"
                    }
                }
                checkY("nearKnee", maxJointY, poses.map { it.nearKnee.y })
                checkY("farKnee", maxJointY, poses.map { it.farKnee.y })
                checkY("nearAnkle", maxJointY, poses.map { it.nearAnkle.y })
                checkY("farAnkle", maxJointY, poses.map { it.farAnkle.y })
                checkY("nearElbow", maxJointY, poses.map { it.nearElbow.y })
                checkY("farElbow", maxJointY, poses.map { it.farElbow.y })
                checkY("nearWrist", maxJointY, poses.map { it.nearWrist.y })
                checkY("farWrist", maxJointY, poses.map { it.farWrist.y })
                checkY("nearFoot", maxFootY, poses.map { it.nearFoot.y })
                checkY("farFoot", maxFootY, poses.map { it.farFoot.y })
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} floor-mat penetrations:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allCatalogExercisesKeepBilateralPlantedLimbsInSync() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig) return@forEach
            val rp = spec.restPose
            val pp = spec.peakPose

            fun checkPairedLimbs(
                limbName: String,
                startNearMid: com.jhonnyb.recoveroo.domain.model.JointPoint,
                startFarMid: com.jhonnyb.recoveroo.domain.model.JointPoint,
                endNearMid: com.jhonnyb.recoveroo.domain.model.JointPoint,
                endFarMid: com.jhonnyb.recoveroo.domain.model.JointPoint,
                startNearEnd: com.jhonnyb.recoveroo.domain.model.JointPoint,
                startFarEnd: com.jhonnyb.recoveroo.domain.model.JointPoint,
                endNearEnd: com.jhonnyb.recoveroo.domain.model.JointPoint,
                endFarEnd: com.jhonnyb.recoveroo.domain.model.JointPoint,
                selectMids: (com.jhonnyb.recoveroo.domain.model.BodyPose) -> Pair<com.jhonnyb.recoveroo.domain.model.JointPoint, com.jhonnyb.recoveroo.domain.model.JointPoint>,
            ) {
                val nearPlanted = hypot(endNearEnd.x - startNearEnd.x, endNearEnd.y - startNearEnd.y) < 3.0f
                val farPlanted = hypot(endFarEnd.x - startFarEnd.x, endFarEnd.y - startFarEnd.y) < 3.0f
                if (!nearPlanted || !farPlanted) return
                val startGap = hypot(startNearMid.x - startFarMid.x, startNearMid.y - startFarMid.y)
                val endGap = hypot(endNearMid.x - endFarMid.x, endNearMid.y - endFarMid.y)
                val endDistalGap = hypot(startNearEnd.x - startFarEnd.x, startNearEnd.y - startFarEnd.y)
                if (startGap > 14f || endGap > 14f || endDistalGap > 20f) return

                val allowedMidGap = kotlin.math.max(startGap, endGap) + 7.5f
                for (step in 1..9) {
                    val pose = ExercisePoseEvaluator.evaluateFrame(spec, step * 0.035f, 0.30f, ExerciseSide.LEFT).pose
                    val (nearMid, farMid) = selectMids(pose)
                    val gap = hypot(nearMid.x - farMid.x, nearMid.y - farMid.y)
                    if (gap > allowedMidGap) {
                        issues += "PROFILE ${spec.mediaKey} [$limbName] desynced mid-motion: gap=${gap.toInt()}px > allowed=${allowedMidGap.toInt()}px"
                        break
                    }
                }
            }

            checkPairedLimbs(
                limbName = "knees",
                startNearMid = rp.nearKnee,
                startFarMid = rp.farKnee,
                endNearMid = pp.nearKnee,
                endFarMid = pp.farKnee,
                startNearEnd = rp.nearAnkle,
                startFarEnd = rp.farAnkle,
                endNearEnd = pp.nearAnkle,
                endFarEnd = pp.farAnkle,
                selectMids = { it.nearKnee to it.farKnee },
            )
            checkPairedLimbs(
                limbName = "elbows",
                startNearMid = rp.nearElbow,
                startFarMid = rp.farElbow,
                endNearMid = pp.nearElbow,
                endFarMid = pp.farElbow,
                startNearEnd = rp.nearWrist,
                startFarEnd = rp.farWrist,
                endNearEnd = pp.nearWrist,
                endFarEnd = pp.farWrist,
                selectMids = { it.nearElbow to it.farElbow },
            )
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} bilateral limb desynchronizations:\n" + issues.joinToString("\n"),
        )
    }
}
