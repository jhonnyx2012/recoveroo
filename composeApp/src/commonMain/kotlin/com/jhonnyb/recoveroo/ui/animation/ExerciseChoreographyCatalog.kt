package com.jhonnyb.recoveroo.ui.animation

import com.jhonnyb.recoveroo.domain.model.ExerciseAnimationSpec
import com.jhonnyb.recoveroo.domain.model.ExerciseScaleGroup
import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem
import com.jhonnyb.recoveroo.domain.model.StageBoundingBox
import com.jhonnyb.recoveroo.domain.usecase.ExercisePoseEvaluator
import com.jhonnyb.recoveroo.ui.animation.choreographies.ankleMobilityBatch2Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.balanceGaitBatch2Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.calvesStrengthBatch2Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.coreBatch1Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.hipsGlutesMobilityBatch1Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.hipsGlutesStrengthBatch1Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.kneesRehabBatch2Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.kneesStrengthBatch2Specs
import com.jhonnyb.recoveroo.ui.animation.choreographies.lowerBackBatch1Specs

object ExerciseMediaKeys {
    const val CAT_COW: String = "cat_cow"
    const val BIRD_DOG: String = "bird_dog"
    const val GLUTE_BRIDGE: String = "glute_bridge"
    const val DEAD_BUG: String = "dead_bug"
    const val CHILDS_POSE: String = "childs_pose"
    const val CLAMSHELL: String = "clamshell"
    const val WALL_SLIDE: String = "wall_slide"
    const val CHIN_TUCK: String = "chin_tuck"
    const val BULGARIAN_SPLIT_SQUAT: String = "bulgarian_split_squat"
    const val KNEE_TO_CHEST: String = "knee_to_chest"
    const val HEEL_SLIDES: String = "heel_slides"
    const val STRAIGHT_LEG_RAISE: String = "straight_leg_raise"
    const val PRONE_PRESS_UP: String = "prone_press_up"
    const val HALF_KNEELING_HIP_FLEXOR: String = "hip_flexor_stretch"
    const val MODIFIED_SIDE_PLANK: String = "modified_side_plank"
    const val CHAIR_SIT_TO_STAND: String = "chair_sit_to_stand"
    const val SEATED_KNEE_EXTENSION: String = "seated_knee_extension"
    const val STANDING_CALF_RAISE: String = "standing_calf_raise"
    const val THORACIC_OPEN_BOOK: String = "thoracic_open_book"
    const val PELVIC_TILT: String = "pelvic_tilt"
    const val MCGILL_CURL_UP: String = "mcgill_curl_up"
    const val HAMSTRING_BRIDGE: String = "hamstring_bridge"
    const val LYING_LEG_CURL: String = "lying_leg_curl"
    const val SINGLE_LEG_HIP_HINGE: String = "single_leg_hip_hinge"
    const val SOLEUS_HEEL_RAISE: String = "soleus_heel_raise"
    const val WALL_CALF_STRETCH: String = "wall_calf_stretch"
    const val DEADLIFT_HIP_HINGE: String = "deadlift_hip_hinge"
    const val PIRIFORMIS_STRETCH: String = "piriformis_stretch"
    const val SEATED_GLUTE_RELEASE: String = "seated_glute_release"

    // Batch 1 — Lower Back (+18)
    const val DOUBLE_KNEE_TO_CHEST: String = "double_knee_to_chest"
    const val PRONE_ELBOWS_SPHINX: String = "prone_elbows_sphinx"
    const val STANDING_LUMBAR_EXT: String = "standing_lumbar_ext"
    const val CHILDS_POSE_LAT_REACH: String = "childs_pose_lat_reach"
    const val SEATED_PELVIC_TILT: String = "seated_pelvic_tilt"
    const val SUPINE_KNEE_ROCKS: String = "supine_knee_rocks"
    const val SUPINE_SPINAL_TWIST: String = "supine_spinal_twist"
    const val CHAIR_LEGS_DECOMP: String = "chair_legs_decomp"
    const val SEATED_LUMBAR_FLEXION: String = "seated_lumbar_flexion"
    const val COUNTERTOP_LUMBAR_UNLOAD: String = "countertop_lumbar_unload"
    const val PRONE_SWIMMING_ALT: String = "prone_swimming_alt"
    const val PRONE_SUPERMAN_DART: String = "prone_superman_dart"
    const val PRONE_HIP_EXT_LUMBAR: String = "prone_hip_ext_lumbar"
    const val STANDING_QL_STRETCH: String = "standing_ql_stretch"
    const val SEATED_QL_STRETCH: String = "seated_ql_stretch"
    const val QUADRUPED_ROCK_BACKS: String = "quadruped_rock_backs"
    const val WALL_LATERAL_SHIFT: String = "wall_lateral_shift"
    const val DOWEL_SPINE_HINGE: String = "dowel_spine_hinge"

    // Batch 1 — Core (+18)
    const val FULL_SIDE_PLANK: String = "full_side_plank"
    const val SIDE_PLANK_CLAMSHELL: String = "side_plank_clamshell"
    const val WALL_PLANK: String = "wall_plank"
    const val INCLINE_FOREARM_PLANK: String = "incline_forearm_plank"
    const val FOREARM_FRONT_PLANK: String = "forearm_front_plank"
    const val BEAR_PLANK_HOVER: String = "bear_plank_hover"
    const val DEAD_BUG_HEEL_TAPS: String = "dead_bug_heel_taps"
    const val DEAD_BUG_BAND_PRESS: String = "dead_bug_band_press"
    const val BIRD_DOG_LEG_ONLY: String = "bird_dog_leg_only"
    const val TRA_ABDOMINAL_BRACE: String = "tra_abdominal_brace"
    const val SUPINE_HEEL_SLIDE_CORE: String = "supine_heel_slide_core"
    const val SUPINE_BENT_KNEE_FALLOUT: String = "supine_bent_knee_fallout"
    const val PALLOF_PRESS_STANDING: String = "pallof_press_standing"
    const val PALLOF_PRESS_OVERHEAD: String = "pallof_press_overhead"
    const val SUITCASE_HOLD: String = "suitcase_hold"
    const val FARMERS_HOLD: String = "farmers_hold"
    const val HALF_KNEELING_CHOP: String = "half_kneeling_chop"
    const val HOLLOW_BODY_TUCK: String = "hollow_body_tuck"

    // Batch 1 — Hips & Glutes (+24)
    const val SINGLE_LEG_GLUTE_BRIDGE: String = "single_leg_glute_bridge"
    const val MARCHING_GLUTE_BRIDGE: String = "marching_glute_bridge"
    const val BANDED_GLUTE_BRIDGE: String = "banded_glute_bridge"
    const val BANDED_CLAMSHELL: String = "banded_clamshell"
    const val SIDE_LYING_HIP_ABD: String = "side_lying_hip_abd"
    const val STANDING_BANDED_HIP_ABD: String = "standing_banded_hip_abd"
    const val LATERAL_BAND_WALK: String = "lateral_band_walk"
    const val WALL_GLUTE_MED_ISO: String = "wall_glute_med_iso"
    const val COPENHAGEN_SHORT_LEVER: String = "copenhagen_short_lever"
    const val COPENHAGEN_LONG_LEVER: String = "copenhagen_long_lever"
    const val SUPINE_ADDUCTOR_SQUEEZE: String = "supine_adductor_squeeze"
    const val SIDE_LYING_HIP_ADD: String = "side_lying_hip_add"
    const val DONKEY_KICK: String = "donkey_kick"
    const val FIRE_HYDRANT: String = "fire_hydrant"
    const val COUCH_STRETCH_MOD: String = "couch_stretch_mod"
    const val THOMAS_STRETCH_EDGE: String = "thomas_stretch_edge"
    const val SUPINE_STRAP_HAMSTRING: String = "supine_strap_hamstring"
    const val STANDING_BENCH_HAMSTRING: String = "standing_bench_hamstring"
    const val B_STANCE_RDL: String = "b_stance_rdl"
    const val HIP_ROTATION_SWITCHES: String = "hip_rotation_switches"
    const val FROG_STRETCH_ROCKS: String = "frog_stretch_rocks"
    const val HIP_THRUST_BENCH: String = "hip_thrust_bench"
    const val HIP_HITCH_STEP: String = "hip_hitch_step"
    const val BANDED_HIP_FLEXOR_MARCH: String = "banded_hip_flexor_march"

    // Batch 2 — Knees (+28)
    const val QUAD_SET_TOWEL: String = "quad_set_towel"
    const val SHORT_ARC_QUAD: String = "short_arc_quad"
    const val TERMINAL_KNEE_EXT_TKE: String = "terminal_knee_ext_tke"
    const val STRAP_HEEL_SLIDES: String = "strap_heel_slides"
    const val WALL_HEEL_SLIDES: String = "wall_heel_slides"
    const val BANDED_KNEE_EXTENSION: String = "banded_knee_extension"
    const val WALL_SIT_ISO: String = "wall_sit_iso"
    const val SINGLE_LEG_WALL_SIT: String = "single_leg_wall_sit"
    const val PRONE_KNEE_HANG: String = "prone_knee_hang"
    const val SEATED_HAMSTRING_ISO: String = "seated_hamstring_iso"
    const val SEATED_SCIATIC_SLIDER: String = "seated_sciatic_slider"
    const val STANDING_QUAD_STRETCH: String = "standing_quad_stretch"
    const val PRONE_STRAP_QUAD_STRETCH: String = "prone_strap_quad_stretch"
    const val FOAM_ROLL_QUADS: String = "foam_roll_quads"
    const val MINI_SQUAT: String = "mini_squat"
    const val GOBLET_SQUAT: String = "goblet_squat"
    const val SPANISH_SQUAT: String = "spanish_squat"
    const val SINGLE_LEG_SIT_TO_STAND: String = "single_leg_sit_to_stand"
    const val STATIC_SPLIT_SQUAT: String = "static_split_squat"
    const val REVERSE_LUNGE: String = "reverse_lunge"
    const val FORWARD_STEP_UP: String = "forward_step_up"
    const val LATERAL_STEP_UP: String = "lateral_step_up"
    const val ANTERIOR_STEP_DOWN: String = "anterior_step_down"
    const val HEEL_TAP_STEP_DOWN: String = "heel_tap_step_down"
    const val BANDED_LEG_CURL: String = "banded_leg_curl"
    const val SLIDER_HAMSTRING_CURL: String = "slider_hamstring_curl"
    const val ASSISTED_NORDIC_LOWER: String = "assisted_nordic_lower"
    const val FOAM_ROLL_ITB_THIGH: String = "foam_roll_itb_thigh"

    // Batch 2 — Calves & Ankles (+19)
    const val SINGLE_LEG_CALF_RAISE: String = "single_leg_calf_raise"
    const val SEATED_SOLEUS_RAISE: String = "seated_soleus_raise"
    const val ISO_CALF_HOLD: String = "iso_calf_hold"
    const val ALFREDSON_ECC_STRAIGHT: String = "alfredson_ecc_straight"
    const val ALFREDSON_ECC_BENT: String = "alfredson_ecc_bent"
    const val RATHLEFF_PLANTAR_RAISE: String = "rathleff_plantar_raise"
    const val WALL_SOLEUS_STRETCH: String = "wall_soleus_stretch"
    const val STEP_CALF_STRETCH: String = "step_calf_stretch"
    const val KNEE_TO_WALL_DF: String = "knee_to_wall_df"
    const val BANDED_ANKLE_MOB: String = "banded_ankle_mob"
    const val ANKLE_BAND_DORSIFLEX: String = "ankle_band_dorsiflex"
    const val ANKLE_BAND_PLANTARFLEX: String = "ankle_band_plantarflex"
    const val ANKLE_BAND_EVERSION: String = "ankle_band_eversion"
    const val TIBIALIS_WALL_RAISE: String = "tibialis_wall_raise"
    const val FOAM_ROLL_CALVES: String = "foam_roll_calves"
    const val PLANTAR_BALL_ROLL: String = "plantar_ball_roll"
    const val BALL_SQUEEZE_HEEL_RAISE: String = "ball_squeeze_heel_raise"
    const val ANKLE_PUMPS: String = "ankle_pumps"
    const val KNEELING_TOE_ROCK: String = "kneeling_toe_rock"

    // Batch 2 — Standing Balance & Gait (+8)
    const val ROMBERG_STANCE: String = "romberg_stance"
    const val TANDEM_STANCE: String = "tandem_stance"
    const val SINGLE_LEG_STANCE: String = "single_leg_stance"
    const val SINGLE_LEG_HEAD_TURNS: String = "single_leg_head_turns"
    const val SINGLE_LEG_REACH_TAP: String = "single_leg_reach_tap"
    const val HIGH_KNEE_MARCH: String = "high_knee_march"
    const val SOFT_LANDING_STICK: String = "soft_landing_stick"
    const val LATERAL_HOP_STICK: String = "lateral_hop_stick"
}

object ExerciseChoreographyCatalog {
    val allSpecs: List<ExerciseAnimationSpec> =
        floorExerciseSpecs +
            verticalExerciseSpecs +
            lowerBackBatch1Specs +
            coreBatch1Specs +
            hipsGlutesStrengthBatch1Specs +
            hipsGlutesMobilityBatch1Specs +
            kneesRehabBatch2Specs +
            kneesStrengthBatch2Specs +
            calvesStrengthBatch2Specs +
            ankleMobilityBatch2Specs +
            balanceGaitBatch2Specs

    private val specsByMediaKey: Map<String, ExerciseAnimationSpec> =
        allSpecs.associateBy { it.mediaKey }

    private val sampledBoundsByMediaKey: Map<String, StageBoundingBox> =
        allSpecs.associate { spec -> spec.mediaKey to ExercisePoseEvaluator.computeSampledBounds(spec) }

    val unifiedGroupDimensions: Map<ExerciseScaleGroup, Pair<Float, Float>> =
        ExercisePoseEvaluator.computeUnifiedGroupDimensions(allSpecs)

    fun resolveSpec(mediaKey: String): ExerciseAnimationSpec =
        specsByMediaKey[mediaKey] ?: specsByMediaKey.getValue(ExerciseMediaKeys.BIRD_DOG)

    fun resolveBounds(mediaKey: String): StageBoundingBox =
        sampledBoundsByMediaKey[mediaKey]
            ?: sampledBoundsByMediaKey.getValue(ExerciseMediaKeys.BIRD_DOG)

    fun sampleLowerBackSessionExercises(): List<GuidedExerciseItem> = listOf(
        GuidedExerciseItem(
            identifier = "ex-cat-camel",
            mediaKey = ExerciseMediaKeys.CAT_COW,
            targetRepetitions = 5,
            sets = 1,
            repetitionPaceSeconds = 6.0f,
            peakHoldRatio = 0.50f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-childs-pose",
            mediaKey = ExerciseMediaKeys.CHILDS_POSE,
            targetRepetitions = 1,
            sets = 1,
            repetitionPaceSeconds = 24.0f,
            peakHoldRatio = 0.96f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-mcgill-curl-up",
            mediaKey = ExerciseMediaKeys.MCGILL_CURL_UP,
            targetRepetitions = 5,
            sets = 1,
            repetitionPaceSeconds = 6.0f,
            peakHoldRatio = 0.50f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-bridge-pelvic-tilt",
            mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
            targetRepetitions = 6,
            sets = 1,
            repetitionPaceSeconds = 6.0f,
            peakHoldRatio = 0.50f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-hamstring-bridge",
            mediaKey = ExerciseMediaKeys.HAMSTRING_BRIDGE,
            targetRepetitions = 5,
            sets = 1,
            repetitionPaceSeconds = 6.0f,
            peakHoldRatio = 0.50f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-lying-leg-curl",
            mediaKey = ExerciseMediaKeys.LYING_LEG_CURL,
            targetRepetitions = 8,
            sets = 1,
            repetitionPaceSeconds = 3.5f,
            peakHoldRatio = 0.30f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-single-leg-hip-hinge",
            mediaKey = ExerciseMediaKeys.SINGLE_LEG_HIP_HINGE,
            targetRepetitions = 5,
            sets = 1,
            repetitionPaceSeconds = 3.5f,
            peakHoldRatio = 0.25f,
            isBilateral = true,
        ),
        GuidedExerciseItem(
            identifier = "ex-soleus-heel-raise",
            mediaKey = ExerciseMediaKeys.SOLEUS_HEEL_RAISE,
            targetRepetitions = 8,
            sets = 1,
            repetitionPaceSeconds = 2.5f,
            peakHoldRatio = 0.22f,
            isBilateral = true,
        ),
        GuidedExerciseItem(
            identifier = "ex-standing-calf-raise",
            mediaKey = ExerciseMediaKeys.STANDING_CALF_RAISE,
            targetRepetitions = 8,
            sets = 1,
            repetitionPaceSeconds = 2.5f,
            peakHoldRatio = 0.22f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-wall-calf-stretch",
            mediaKey = ExerciseMediaKeys.WALL_CALF_STRETCH,
            targetRepetitions = 1,
            sets = 1,
            repetitionPaceSeconds = 24.0f,
            peakHoldRatio = 0.96f,
            isBilateral = true,
        ),
        GuidedExerciseItem(
            identifier = "ex-deadlift-hip-hinge",
            mediaKey = ExerciseMediaKeys.DEADLIFT_HIP_HINGE,
            targetRepetitions = 6,
            sets = 1,
            repetitionPaceSeconds = 3.5f,
            peakHoldRatio = 0.25f,
            isBilateral = false,
        ),
        GuidedExerciseItem(
            identifier = "ex-piriformis-stretch",
            mediaKey = ExerciseMediaKeys.PIRIFORMIS_STRETCH,
            targetRepetitions = 1,
            sets = 1,
            repetitionPaceSeconds = 24.0f,
            peakHoldRatio = 0.96f,
            isBilateral = true,
        ),
        GuidedExerciseItem(
            identifier = "ex-seated-glute-release",
            mediaKey = ExerciseMediaKeys.SEATED_GLUTE_RELEASE,
            targetRepetitions = 1,
            sets = 1,
            repetitionPaceSeconds = 24.0f,
            peakHoldRatio = 0.96f,
            isBilateral = true,
        ),
    )
}
