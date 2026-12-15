package com.jhonnyb.recoveroo.ui.animation

import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.HandPosture
import com.jhonnyb.recoveroo.domain.model.JointPoint
import com.jhonnyb.recoveroo.domain.model.StageSurface
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseAnimationInvariantsTest {

    @Test
    fun allCatalogExercisesMaintainFrameInvariantHandPostures() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            listOf(ExerciseSide.LEFT, ExerciseSide.RIGHT).forEach { side ->
                if (spec.isFrontalRig) {
                    val baselineLeft = resolveFrontalHandPosture(spec, isLeft = true, isLimbSwapped = false)
                    val baselineRight = resolveFrontalHandPosture(spec, isLeft = false, isLimbSwapped = false)
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { progress ->
                        val frame = ExercisePoseEvaluator.evaluateFrontalFrame(spec, progress, 0.30f, side)
                        val expectedLeft = resolveFrontalHandPosture(spec, isLeft = true, isLimbSwapped = frame.isLimbSwapped)
                        val expectedRight = resolveFrontalHandPosture(spec, isLeft = false, isLimbSwapped = frame.isLimbSwapped)
                        if (frame.isLimbSwapped) {
                            if (expectedLeft != baselineRight || expectedRight != baselineLeft) {
                                issues += "FRONTAL ${spec.mediaKey} ($side, t=$progress) swapped hand posture mismatch"
                            }
                        } else if (expectedLeft != baselineLeft || expectedRight != baselineRight) {
                            issues += "FRONTAL ${spec.mediaKey} ($side, t=$progress) flipped hand posture mid-cycle"
                        }
                    }
                } else {
                    val baselineNear = resolveProfileHandPosture(spec, isNear = true, isLimbSwapped = false)
                    val baselineFar = resolveProfileHandPosture(spec, isNear = false, isLimbSwapped = false)
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { progress ->
                        val frame = ExercisePoseEvaluator.evaluateFrame(spec, progress, 0.30f, side)
                        val expectedNear = resolveProfileHandPosture(spec, isNear = true, isLimbSwapped = frame.isLimbSwapped)
                        val expectedFar = resolveProfileHandPosture(spec, isNear = false, isLimbSwapped = frame.isLimbSwapped)
                        if (frame.isLimbSwapped) {
                            if (expectedNear != baselineFar || expectedFar != baselineNear) {
                                issues += "PROFILE ${spec.mediaKey} ($side, t=$progress) swapped hand posture mismatch"
                            }
                        } else if (expectedNear != baselineNear || expectedFar != baselineFar) {
                            issues += "PROFILE ${spec.mediaKey} ($side, t=$progress) flipped hand posture mid-cycle"
                        }
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} frame-variant hand posture bugs:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun supineLeftPointingFlatHandsOrientPalmsDownTowardMat() {
        val bridge = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.GLUTE_BRIDGE)
        val posture = resolveProfileHandPosture(bridge, isNear = true)
        assertEquals(HandPosture.FLAT_SURFACE, posture)
        val restTip = resolveProfileHandTip(bridge, bridge.restPose, isNear = true, posture = posture, flatBlend = 1f)
        val dx = restTip.x - bridge.restPose.nearWrist.x
        val dy = restTip.y - bridge.restPose.nearWrist.y
        assertTrue(dx < -4f, "Expected supine bridge hand pointing left along mat, got dx=$dx")
        val palmSign = resolveProfilePalmSign(dx, dy, posture, bridge.stageSurface, bridge.restPose.nearWrist)
        assertEquals(-1f, palmSign, "Left-pointing floor hand must use palmSign=-1f so flat palm faces down (+y)")
    }

    @Test
    fun birdDogLiftingHandMorphsSmoothlyFromFlatFloorToOpenAir() {
        val birdDog = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.BIRD_DOG)
        val restFrame = ExercisePoseEvaluator.evaluateFrame(birdDog, 0f, 0.30f, ExerciseSide.LEFT)
        val midFrame = ExercisePoseEvaluator.evaluateFrame(birdDog, 0.14f, 0.30f, ExerciseSide.LEFT)
        val peakFrame = ExercisePoseEvaluator.evaluateFrame(birdDog, 0.50f, 0.30f, ExerciseSide.LEFT)
        val posture = resolveProfileHandPosture(birdDog, isNear = true)
        val blendRest = resolveProfileFlatBlend(birdDog, restFrame.pose, isNear = true, posture = posture)
        val blendMid = resolveProfileFlatBlend(birdDog, midFrame.pose, isNear = true, posture = posture)
        val blendPeak = resolveProfileFlatBlend(birdDog, peakFrame.pose, isNear = true, posture = posture)
        assertTrue(blendRest >= 0.99f, "Bird Dog hand should be 100% flat on mat at rest, got $blendRest")
        assertTrue(blendPeak <= 0.01f, "Bird Dog hand should be 100% open in air at peak, got $blendPeak")
        assertTrue(blendMid in 0f..1f && blendRest > blendPeak, "Expected smooth morph from rest to peak")
    }

    @Test
    fun allFloorMatExercisesRemainGroundedWithoutFloating() {
        val groundedSurfaces = setOf(
            StageSurface.FLOOR_MAT,
            StageSurface.WALL_LEFT,
            StageSurface.WALL_BACK,
            StageSurface.BENCH_SEATED,
            StageSurface.BENCH_REAR,
        )
        val minGroundedY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 12.5f // 145.5f
        val issues = mutableListOf<String>()

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.stageSurface !in groundedSurfaces) return@forEach
            val maxContactY = if (spec.isFrontalRig) {
                val p = spec.frontalRig!!.restPose
                listOf(
                    p.leftHip.y,
                    p.rightHip.y,
                    p.leftKnee.y,
                    p.rightKnee.y,
                    p.leftAnkle.y,
                    p.rightAnkle.y,
                    p.leftFoot.y,
                    p.rightFoot.y,
                    p.leftElbow.y,
                    p.rightElbow.y,
                    p.leftWrist.y,
                    p.rightWrist.y,
                ).max()
            } else {
                val p = spec.restPose
                listOf(
                    p.hip.y,
                    p.nearKnee.y,
                    p.farKnee.y,
                    p.nearAnkle.y,
                    p.farAnkle.y,
                    p.nearFoot.y,
                    p.farFoot.y,
                    p.nearElbow.y,
                    p.farElbow.y,
                    p.nearWrist.y,
                    p.farWrist.y,
                ).max()
            }
            if (maxContactY < minGroundedY) {
                issues += "${spec.mediaKey} appears floating: lowest joint y=$maxContactY < $minGroundedY"
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} floating exercises:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allUprightFrontalExercisesUseBalancedAthleticHipWidth() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val rig = spec.frontalRig ?: return@forEach
            if (rig.isTopDownChildsPose || rig.isFrontQuadrupedThread) return@forEach
            val p = rig.restPose
            val isUpright = abs(p.leftShoulder.y - p.leftHip.y) > abs(p.leftShoulder.x - p.leftHip.x)
            if (!isUpright) return@forEach
            val hipGap = abs(p.rightHip.x - p.leftHip.x)
            if (hipGap > 14.5f) {
                issues += "FRONTAL ${spec.mediaKey} wide hip gap: ${hipGap}px > 14.5px"
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} wide-hip upright frontal exercises:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allSideLyingFrontalExercisesMaintainContinuousNeckAttachment() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val rig = spec.frontalRig ?: return@forEach
            if (rig.isTopDownChildsPose || rig.isFrontQuadrupedThread) return@forEach
            listOf(rig.restPose, rig.peakPose).forEachIndexed { idx, p ->
                val isHorizontal = abs(p.leftShoulder.x - p.leftHip.x) > abs(p.leftShoulder.y - p.leftHip.y)
                if (!isHorizontal) return@forEachIndexed
                val shMidX = (p.leftShoulder.x + p.rightShoulder.x) * 0.5f
                val shMidY = (p.leftShoulder.y + p.rightShoulder.y) * 0.5f
                val gap = hypot(p.neckBase.x - shMidX, p.neckBase.y - shMidY)
                if (gap > 11.0f) {
                    issues += "FRONTAL ${spec.mediaKey} (pose=$idx) detached neck gap=${gap}px > 11px"
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} side-lying neck attachment issues:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allCatalogExercisesMaintainAnatomicalHandLengthsThroughoutMotion() {
        val issues = mutableListOf<String>()
        val samples = listOf(0f, 0.15f, 0.3f, 0.5f, 0.85f, 1f)
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            listOf(ExerciseSide.LEFT, ExerciseSide.RIGHT).forEach { side ->
                samples.forEach { progress ->
                    if (spec.isFrontalRig) {
                        val frame = ExercisePoseEvaluator.evaluateFrontalFrame(spec, progress, 0.30f, side)
                        val p = frame.pose
                        val lTip = p.leftHand ?: deriveDefaultHandTip(p.leftElbow, p.leftWrist, length = 6.5f)
                        val rTip = p.rightHand ?: deriveDefaultHandTip(p.rightElbow, p.rightWrist, length = 6.5f)
                        val lLen = hypot(lTip.x - p.leftWrist.x, lTip.y - p.leftWrist.y)
                        val rLen = hypot(rTip.x - p.rightWrist.x, rTip.y - p.rightWrist.y)
                        if (lLen !in 4.0f..11.5f) {
                            issues += "FRONTAL ${spec.mediaKey} ($side, t=$progress) leftHand length=$lLen out of 4.0..11.5"
                        }
                        if (rLen !in 4.0f..11.5f) {
                            issues += "FRONTAL ${spec.mediaKey} ($side, t=$progress) rightHand length=$rLen out of 4.0..11.5"
                        }
                    } else {
                        val frame = ExercisePoseEvaluator.evaluateFrame(spec, progress, 0.30f, side)
                        val p = frame.pose
                        val nPosture = resolveProfileHandPosture(spec, isNear = true, isLimbSwapped = frame.isLimbSwapped)
                        val fPosture = resolveProfileHandPosture(spec, isNear = false, isLimbSwapped = frame.isLimbSwapped)
                        val nBlend = resolveProfileFlatBlend(spec, p, isNear = true, posture = nPosture, isLimbSwapped = frame.isLimbSwapped)
                        val fBlend = resolveProfileFlatBlend(spec, p, isNear = false, posture = fPosture, isLimbSwapped = frame.isLimbSwapped)
                        val nTip = resolveProfileHandTip(spec, p, isNear = true, posture = nPosture, flatBlend = nBlend)
                        val fTip = resolveProfileHandTip(spec, p, isNear = false, posture = fPosture, flatBlend = fBlend)
                        val nLen = hypot(nTip.x - p.nearWrist.x, nTip.y - p.nearWrist.y)
                        val fLen = hypot(fTip.x - p.farWrist.x, fTip.y - p.farWrist.y)
                        if (nLen !in 5.0f..11.5f) {
                            issues += "PROFILE ${spec.mediaKey} ($side, t=$progress) nearHand length=$nLen out of 5.0..11.5"
                        }
                        if (fLen !in 5.0f..11.5f) {
                            issues += "PROFILE ${spec.mediaKey} ($side, t=$progress) farHand length=$fLen out of 5.0..11.5"
                        }
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} non-anatomical hand lengths (stale .copy() hand tips?):\n" + issues.distinct().take(20).joinToString("\n"),
        )
    }

    @Test
    fun allCatalogExercisesKeepHandTipsAboveFloorMat() {
        val floorSurfaces = setOf(
            StageSurface.FLOOR_MAT,
            StageSurface.WALL_LEFT,
            StageSurface.WALL_BACK,
            StageSurface.BENCH_SEATED,
            StageSurface.BENCH_REAR,
            StageSurface.BENCH_LONG,
            StageSurface.STEP_LOW,
        )
        val maxHandY = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y + 0.5f // 158.5f
        val issues = mutableListOf<String>()
        val steps = 20

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.stageSurface !in floorSurfaces) return@forEach
            if (spec.isFrontalRig) {
                val frames = (0..steps).map { step ->
                    ExercisePoseEvaluator.evaluateFrontalFrame(spec, step / steps.toFloat(), 0.30f, ExerciseSide.LEFT)
                }
                val lMax = frames.maxOf { f ->
                    (f.pose.leftHand ?: deriveDefaultHandTip(f.pose.leftElbow, f.pose.leftWrist, length = 6.5f)).y
                }
                val rMax = frames.maxOf { f ->
                    (f.pose.rightHand ?: deriveDefaultHandTip(f.pose.rightElbow, f.pose.rightWrist, length = 6.5f)).y
                }
                if (lMax > maxHandY) issues += "FRONTAL ${spec.mediaKey} [leftHand] dips below mat: maxY=${lMax.toInt()} > ${maxHandY.toInt()}"
                if (rMax > maxHandY) issues += "FRONTAL ${spec.mediaKey} [rightHand] dips below mat: maxY=${rMax.toInt()} > ${maxHandY.toInt()}"
            } else {
                val frames = (0..steps).map { step ->
                    ExercisePoseEvaluator.evaluateFrame(spec, step / steps.toFloat(), 0.30f, ExerciseSide.LEFT)
                }
                val nMax = frames.maxOf { f ->
                    val posture = resolveProfileHandPosture(spec, isNear = true, isLimbSwapped = f.isLimbSwapped)
                    val blend = resolveProfileFlatBlend(spec, f.pose, isNear = true, posture = posture, isLimbSwapped = f.isLimbSwapped)
                    resolveProfileHandTip(spec, f.pose, isNear = true, posture = posture, flatBlend = blend).y
                }
                val fMax = frames.maxOf { f ->
                    val posture = resolveProfileHandPosture(spec, isNear = false, isLimbSwapped = f.isLimbSwapped)
                    val blend = resolveProfileFlatBlend(spec, f.pose, isNear = false, posture = posture, isLimbSwapped = f.isLimbSwapped)
                    resolveProfileHandTip(spec, f.pose, isNear = false, posture = posture, flatBlend = blend).y
                }
                if (nMax > maxHandY) issues += "PROFILE ${spec.mediaKey} [nearHand] dips below mat: maxY=${nMax.toInt()} > ${maxHandY.toInt()}"
                if (fMax > maxHandY) issues += "PROFILE ${spec.mediaKey} [farHand] dips below mat: maxY=${fMax.toInt()} > ${maxHandY.toInt()}"
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} hand-tip floor penetrations:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allCatalogExercisesAnimateHandTipsAndMorphsSmoothly() {
        val issues = mutableListOf<String>()
        val steps = 20
        val moveSpan = 0.35f

        fun checkHandTrack(specKey: String, name: String, points: List<JointPoint>) {
            val deltas = (0 until points.lastIndex).map { i ->
                hypot(points[i + 1].x - points[i].x, points[i + 1].y - points[i].y)
            }
            for (i in 0 until deltas.lastIndex) {
                val accel = abs(deltas[i + 1] - deltas[i])
                val isEndpoint = i <= 1 || i >= deltas.lastIndex - 2
                val maxAllowedAccel = if (isEndpoint) 4.8f else 7.5f
                if (accel > maxAllowedAccel) {
                    issues += "$specKey [$name] snap at step ${i + 1}: d0=${deltas[i].toInt()}px -> d1=${deltas[i + 1].toInt()}px"
                    break
                }
            }
        }

        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig) {
                val frames = (0..steps).map { step ->
                    ExercisePoseEvaluator.evaluateFrontalFrame(spec, (step.toFloat() / steps) * moveSpan, 0.30f, ExerciseSide.LEFT)
                }
                checkHandTrack(
                    spec.mediaKey,
                    "leftHand",
                    frames.map { it.pose.leftHand ?: deriveDefaultHandTip(it.pose.leftElbow, it.pose.leftWrist, 6.5f) },
                )
                checkHandTrack(
                    spec.mediaKey,
                    "rightHand",
                    frames.map { it.pose.rightHand ?: deriveDefaultHandTip(it.pose.rightElbow, it.pose.rightWrist, 6.5f) },
                )
            } else {
                val frames = (0..steps).map { step ->
                    ExercisePoseEvaluator.evaluateFrame(spec, (step.toFloat() / steps) * moveSpan, 0.30f, ExerciseSide.LEFT)
                }
                val nearBlends = mutableListOf<Float>()
                val farBlends = mutableListOf<Float>()
                val nearTips = frames.map { f ->
                    val posture = resolveProfileHandPosture(spec, isNear = true, isLimbSwapped = f.isLimbSwapped)
                    val blend = resolveProfileFlatBlend(spec, f.pose, isNear = true, posture = posture, isLimbSwapped = f.isLimbSwapped)
                    nearBlends += blend
                    resolveProfileHandTip(spec, f.pose, isNear = true, posture = posture, flatBlend = blend)
                }
                val farTips = frames.map { f ->
                    val posture = resolveProfileHandPosture(spec, isNear = false, isLimbSwapped = f.isLimbSwapped)
                    val blend = resolveProfileFlatBlend(spec, f.pose, isNear = false, posture = posture, isLimbSwapped = f.isLimbSwapped)
                    farBlends += blend
                    resolveProfileHandTip(spec, f.pose, isNear = false, posture = posture, flatBlend = blend)
                }
                checkHandTrack(spec.mediaKey, "nearHand", nearTips)
                checkHandTrack(spec.mediaKey, "farHand", farTips)

                for (i in 0 until nearBlends.lastIndex) {
                    if (abs(nearBlends[i + 1] - nearBlends[i]) > 0.35f) {
                        issues += "PROFILE ${spec.mediaKey} [nearFlatBlend] snapped ${nearBlends[i]} -> ${nearBlends[i + 1]}"
                        break
                    }
                }
                for (i in 0 until farBlends.lastIndex) {
                    if (abs(farBlends[i + 1] - farBlends[i]) > 0.35f) {
                        issues += "PROFILE ${spec.mediaKey} [farFlatBlend] snapped ${farBlends[i]} -> ${farBlends[i + 1]}"
                        break
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} hand tip or morph discontinuities:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allWallSupportPalmsAlignFlushWithWallFace() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig || spec.stageSurface != StageSurface.WALL_LEFT) return@forEach
            listOf(true, false).forEach { isNear ->
                val posture = resolveProfileHandPosture(spec, isNear = isNear)
                if (posture != HandPosture.FLAT_SURFACE) return@forEach
                listOf("rest" to spec.restPose, "peak" to spec.peakPose).forEach { (label, pose) ->
                    val wrist = if (isNear) pose.nearWrist else pose.farWrist
                    if (wrist.y >= ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 8f) return@forEach
                    val tip = resolveProfileHandTip(spec, pose, isNear = isNear, posture = posture, flatBlend = 1f)
                    if (wrist.x !in 118.5f..125.0f) {
                        issues += "PROFILE ${spec.mediaKey} ($label, isNear=$isNear) wall wrist x=${wrist.x} not flush (118.5..125.0)"
                    }
                    if (abs(tip.x - wrist.x) > 2.5f) {
                        issues += "PROFILE ${spec.mediaKey} ($label, isNear=$isNear) wall hand not vertical along wall: dx=${tip.x - wrist.x}"
                    }
                    val dx = tip.x - wrist.x
                    val dy = tip.y - wrist.y
                    val palmSign = resolveProfilePalmSign(dx, dy, posture, spec.stageSurface, wrist)
                    val angle = atan2(dy.toDouble(), dx.toDouble())
                    val palmNormalX = (-sin(angle) * palmSign).toFloat()
                    if (palmNormalX > -0.5f) {
                        issues += "PROFILE ${spec.mediaKey} ($label, isNear=$isNear) wall palm not facing into WALL_LEFT (normalX=$palmNormalX)"
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} wall-support palm alignment issues:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allFloorFlatSurfaceHandsOrientPalmDownTowardMat() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig) return@forEach
            if (spec.stageSurface == StageSurface.NONE) return@forEach
            listOf(true, false).forEach { isNear ->
                val posture = resolveProfileHandPosture(spec, isNear = isNear)
                if (posture != HandPosture.FLAT_SURFACE) return@forEach
                listOf("rest" to spec.restPose, "peak" to spec.peakPose).forEach { (label, pose) ->
                    val wrist = if (isNear) pose.nearWrist else pose.farWrist
                    if (wrist.y < ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y - 8f) return@forEach
                    val tip = resolveProfileHandTip(spec, pose, isNear = isNear, posture = posture, flatBlend = 1f)
                    val dx = tip.x - wrist.x
                    val dy = tip.y - wrist.y
                    val palmSign = resolveProfilePalmSign(dx, dy, posture, spec.stageSurface, wrist)
                    val angle = atan2(dy.toDouble(), dx.toDouble())
                    val palmNormalY = (cos(angle) * palmSign).toFloat()
                    if (palmNormalY < 0.5f) {
                        issues += "PROFILE ${spec.mediaKey} ($label, isNear=$isNear) floor flat hand not facing down into mat (normalY=$palmNormalY)"
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} backwards/inverted floor FLAT_SURFACE hands:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allSeatedFrontalExercisesKeepPlantedFeetGroundedOnFloor() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val rig = spec.frontalRig ?: return@forEach
            if (spec.stageSurface != StageSurface.BENCH_SEATED) return@forEach
            val rp = rig.restPose
            val pp = rig.peakPose
            val hipMidX = (rp.leftHip.x + rp.rightHip.x) * 0.5f
            if (abs(hipMidX - 160f) > 12f) {
                issues += "FRONTAL ${spec.mediaKey} seated hips off-center from chair: hipMidX=$hipMidX"
            }
            val lowestFootY = maxOf(rp.leftFoot.y, rp.rightFoot.y)
            if (lowestFootY < 153.5f) {
                issues += "FRONTAL ${spec.mediaKey} seated feet floating above floor: maxFootY=$lowestFootY < 153.5"
            }
            val leftStationary = hypot(pp.leftFoot.x - rp.leftFoot.x, pp.leftFoot.y - rp.leftFoot.y) < 3f
            val rightStationary = hypot(pp.rightFoot.x - rp.rightFoot.x, pp.rightFoot.y - rp.rightFoot.y) < 3f
            if (leftStationary && rightStationary && minOf(rp.leftFoot.y, rp.rightFoot.y) < 153.5f) {
                issues += "FRONTAL ${spec.mediaKey} stationary seated foot floating: l=${rp.leftFoot.y}, r=${rp.rightFoot.y}"
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} seated frontal grounding issues:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun allQuadrupedFloorHandsPointForwardTowardHead() {
        val issues = mutableListOf<String>()
        val matBaseline = ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.isFrontalRig || spec.stageSurface != StageSurface.FLOOR_MAT) return@forEach
            listOf("rest" to spec.restPose, "peak" to spec.peakPose).forEach { (label, pose) ->
                val isQuadrupedTorso = pose.shoulder.y < matBaseline - 30f &&
                    pose.hip.y < matBaseline - 25f &&
                    abs(pose.head.x - pose.hip.x) > 35f
                if (!isQuadrupedTorso) return@forEach
                val forwardSign = if (pose.head.x > pose.hip.x) 1f else -1f
                listOf(true, false).forEach { isNear ->
                    val wrist = if (isNear) pose.nearWrist else pose.farWrist
                    if (wrist.y < matBaseline - 6f) return@forEach
                    val posture = resolveProfileHandPosture(spec, isNear = isNear)
                    val blend = resolveProfileFlatBlend(spec, pose, isNear = isNear, posture = posture)
                    val tip = resolveProfileHandTip(spec, pose, isNear = isNear, posture = posture, flatBlend = blend)
                    val dx = tip.x - wrist.x
                    if (dx * forwardSign < 3f) {
                        issues += "PROFILE ${spec.mediaKey} ($label, isNear=$isNear) quadruped floor hand points backwards: dx=$dx, forwardSign=$forwardSign"
                    }
                }
            }
        }
        assertTrue(
            issues.isEmpty(),
            "Found ${issues.size} backwards quadruped floor hands:\n" + issues.joinToString("\n"),
        )
    }

    @Test
    fun forwardStepUpClearsStepCornerAndStandsFullyStraight() {
        val spec = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.FORWARD_STEP_UP)
        // Mid-motion clearance: trailing foot must arc ABOVE the step top (y=136) when crossing x=130
        val midPose = ExercisePoseEvaluator.evaluateFrame(spec, 0.175f, 0.30f, ExerciseSide.LEFT).pose
        assertTrue(
            midPose.farAnkle.y < 131f && midPose.farFoot.y < 135f,
            "Expected trailing foot to clear step lip (topY=136) mid-step, got ankleY=${midPose.farAnkle.y}, footY=${midPose.farFoot.y}",
        )
        // Peak stand-up: both legs plumb straight upright on top of the step with trailing foot beside static foot
        val peakPose = ExercisePoseEvaluator.evaluateFrame(spec, 0.50f, 0.30f, ExerciseSide.LEFT).pose
        assertTrue(
            abs(peakPose.head.x - peakPose.hip.x) <= 1f && abs(peakPose.nearKnee.x - peakPose.nearAnkle.x) <= 1.5f,
            "Expected full plumb straight stand-up at peak, got headX=${peakPose.head.x}, hipX=${peakPose.hip.x}, kneeX=${peakPose.nearKnee.x}",
        )
        assertTrue(
            peakPose.farAnkle.x <= peakPose.nearAnkle.x && peakPose.farAnkle.y < 134f,
            "Expected trailing foot to land beside static foot on top of step, got farAnkle=${peakPose.farAnkle}, nearAnkle=${peakPose.nearAnkle}",
        )
    }

    @Test
    fun isometricCalfHoldRemainsElevatedAboveStandingRest() {
        val standing = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.STANDING_CALF_RAISE)
        val iso = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.ISO_CALF_HOLD)
        assertTrue(
            standing.restPose.nearAnkle.y >= 152f,
            "Standing Calf Raise should start flat on the floor, got y=${standing.restPose.nearAnkle.y}",
        )
        assertTrue(
            iso.restPose.nearAnkle.y <= 145f && iso.peakPose.nearAnkle.y <= 145f,
            "Isometric Calf Hold must stay locked high on tiptoes throughout cycle, got rest=${iso.restPose.nearAnkle.y}, peak=${iso.peakPose.nearAnkle.y}",
        )
    }

    @Test
    fun allCrownPinnedFrontalExercisesKeepWorkingElbowOutwardOfShoulder() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val rig = spec.frontalRig ?: return@forEach
            if (!rig.pinWorkingHandToHeadCrown) return@forEach
            val leftPinned = rig.restPose.leftWrist.y < rig.restPose.leftShoulder.y
            for (step in 0..12) {
                val pose = ExercisePoseEvaluator.evaluateFrontalFrame(
                    spec = spec,
                    cycleProgress = step / 12f,
                    peakHoldRatio = 0.30f,
                    activeSide = ExerciseSide.LEFT,
                ).pose
                if (leftPinned && pose.leftElbow.x >= pose.leftShoulder.x - 6f) {
                    issues += "${spec.mediaKey} step=$step left elbow folded inward across face (${pose.leftElbow.x} vs sh=${pose.leftShoulder.x})"
                    break
                } else if (!leftPinned && pose.rightElbow.x <= pose.rightShoulder.x + 6f) {
                    issues += "${spec.mediaKey} step=$step right elbow folded inward across face (${pose.rightElbow.x} vs sh=${pose.rightShoulder.x})"
                    break
                }
            }
        }
        assertTrue(issues.isEmpty(), "Crown-pinned elbow regressions:\n" + issues.joinToString("\n"))
    }

    @Test
    fun allQuadrupedThreadExercisesStartStraightAndSweepWithoutElbowBuckling() {
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            val rig = spec.frontalRig ?: return@forEach
            if (!rig.isFrontQuadrupedThread) return@forEach
            val rest = rig.restPose
            if (abs(rest.leftElbow.x - (rest.leftShoulder.x + rest.leftWrist.x) * 0.5f) > 1.0f ||
                abs(rest.rightElbow.x - (rest.rightShoulder.x + rest.rightWrist.x) * 0.5f) > 1.0f
            ) {
                issues += "${spec.mediaKey} rest pose must start with both arms straight vertical pillars"
            }
            for (step in 0..16) {
                val pose = ExercisePoseEvaluator.evaluateFrontalFrame(
                    spec = spec,
                    cycleProgress = step / 16f,
                    peakHoldRatio = 0.30f,
                    activeSide = ExerciseSide.LEFT,
                ).pose
                val midX = (pose.rightShoulder.x + pose.rightWrist.x) * 0.5f
                val midY = (pose.rightShoulder.y + pose.rightWrist.y) * 0.5f
                if (hypot(pose.rightElbow.x - midX, pose.rightElbow.y - midY) > 1.0f) {
                    issues += "${spec.mediaKey} step=$step threading elbow buckled off straight reach"
                    break
                }
                if (pose.rightWrist.y > 156.5f || (pose.rightHand?.y ?: 0f) > 156.5f) {
                    issues += "${spec.mediaKey} step=$step threading wrist/hand dipped below floor mat"
                    break
                }
            }
        }
        assertTrue(issues.isEmpty(), "Quadruped thread regressions:\n" + issues.joinToString("\n"))
    }

    @Test
    fun copenhagenLongLeverPreventsKneeValgusAndKeepsBottomFootBelowBench() {
        val spec = ExerciseChoreographyCatalog.resolveSpec(ExerciseMediaKeys.COPENHAGEN_LONG_LEVER)
        for (step in 0..20) {
            val pose = ExercisePoseEvaluator.evaluateFrontalFrame(
                spec = spec,
                cycleProgress = step / 20f,
                peakHoldRatio = 0.30f,
                activeSide = ExerciseSide.LEFT,
            ).pose
            val midX = (pose.leftHip.x + pose.leftAnkle.x) * 0.5f
            val midY = (pose.leftHip.y + pose.leftAnkle.y) * 0.5f
            val deviation = hypot(pose.leftKnee.x - midX, pose.leftKnee.y - midY)
            assertTrue(
                deviation < 0.85f,
                "Copenhagen Long Lever top knee bent at step=$step (valgus deviation=$deviation)",
            )
            assertTrue(
                pose.rightFoot.y >= 131.5f,
                "Copenhagen Long Lever bottom foot clipped bench seat at step=$step (y=${pose.rightFoot.y})",
            )
        }
    }

    @Test
    fun allWallLeftExercisesKeepHandsAndLimbsOutsideWallFace() {
        val wallRightFaceX = 118.0f
        val minWristOrHandX = wallRightFaceX + 2.4f // 120.4f: zero penetration into wall face
        val issues = mutableListOf<String>()
        ExerciseChoreographyCatalog.allSpecs.forEach { spec ->
            if (spec.stageSurface != StageSurface.WALL_LEFT || spec.isFrontalRig) return@forEach
            for (step in 0..16) {
                val frame = ExercisePoseEvaluator.evaluateFrame(spec, step / 16f, 0.30f, ExerciseSide.LEFT)
                val pose = frame.pose
                val nearHand = resolveProfileHandTip(
                    spec = spec,
                    pose = pose,
                    isNear = true,
                    posture = resolveProfileHandPosture(spec, isNear = true, isLimbSwapped = frame.isLimbSwapped),
                    flatBlend = 1f,
                )
                val farHand = resolveProfileHandTip(
                    spec = spec,
                    pose = pose,
                    isNear = false,
                    posture = resolveProfileHandPosture(spec, isNear = false, isLimbSwapped = frame.isLimbSwapped),
                    flatBlend = 1f,
                )
                if (pose.nearWrist.x < minWristOrHandX || nearHand.x < minWristOrHandX) {
                    issues += "${spec.mediaKey} near wrist/hand penetrated WALL_LEFT (wristX=${pose.nearWrist.x}, handX=${nearHand.x})"
                    break
                }
                if (pose.farWrist.x < minWristOrHandX || farHand.x < minWristOrHandX) {
                    issues += "${spec.mediaKey} far wrist/hand penetrated WALL_LEFT (wristX=${pose.farWrist.x}, handX=${farHand.x})"
                    break
                }
            }
        }
        assertTrue(issues.isEmpty(), "Found WALL_LEFT penetrations:\n" + issues.joinToString("\n"))
    }
}
