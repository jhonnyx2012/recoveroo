---
name: create-exercise
description: >-
  End-to-end guide for designing, rigging, localizing, and testing pure-Compose
  exercises in Recoveroo (Profile 16-joint [14 core + 2 hand-tip] and Frontal
  18-joint [16 core + 2 hand-tip] 2-pose rigs, Movement Families, 8 BodyAreas,
  10 Equipment items, 11 composable surfaces, 7 props, and modular EN/ES copy).
  Use whenever adding or refining exercises in the catalog.
---

# Create Exercise — Recoveroo Pure-Compose Authoring Skill (v4)

Recoveroo renders every exercise natively in `commonMain` via a **2-pose kinematic engine** (`ExercisePoseEvaluator`) supporting both a **16-joint Profile `BodyPose`** (14 core body/foot joints + 2 optional hand-tip joints `nearHand`/`farHand`) and an **18-joint Frontal `FrontalBodyPose`** (16 core body/foot joints + 2 optional hand-tip joints `leftHand`/`rightHand`, plus `headTurnOffset`), drawn in a zero-allocation Compose `Canvas` (`ExerciseAnimationStage`, `ExerciseStageDrawHelpers`, `ExerciseHandDrawHelpers`, `FrontalFigureRenderer`, `FrontalTorsoDrawHelpers`, `FrontalLimbDrawHelpers`, `ExerciseEquipmentPropDrawHelpers`, `ExercisePropShapeDrawHelpers`). Follow this guide whenever adding or refining exercises so they scale cleanly to ~200+ exercises, feel calm and anatomically natural, and pass all checks on Android and Apple Silicon iOS.

---

## 1. Catalog Schema, Movement Families, Body Areas & Equipment (`exercises.json`)

Every catalog exercise lives in `composeApp/src/commonMain/composeResources/files/exercises.json` and is seeded into Room (`AppDatabase` v3, indexed by `familyId`).

### A. 8 Supported `BodyArea` Values
`LOWER_BACK` · `HIPS_GLUTES` · `KNEES` · `CALVES_ANKLES` · `CORE` · `UPPER_BACK_SHOULDERS` · `NECK` · `ELBOW_WRIST_HAND`

### B. 10 Supported `ExerciseEquipment` Values (`requiredEquipment`)
Author `requiredEquipment` as an explicit JSON array of zero or more values (use `[]` only for true equipment-free standing/seated mobility that needs no mat, chair, wall, or prop):
`FLOOR_MAT` · `CHAIR_OR_BENCH` · `WALL` · `MOBILITY_BALL` · `DUMBBELLS` · `RESISTANCE_BAND` · `FOAM_ROLLER` · `TOWEL_OR_STRAP` · `STEP_OR_STAIRS` · `DOWEL_OR_CANE`

* Keep `requiredEquipment` in sync with the exercise's visual `stageSurface` and `equipmentProps` so both the Routine "Needs:" chip row and offline catalog search (`ExerciseCatalogSearchEngine`, which indexes bilingual `requiredEquipment` keywords, `BodyArea` clinical/everyday synonyms, localized titles, and `variantLabel`s) stay accurate.

### C. Movement Families (`familyId`, `variantLabel`, `isDefaultFamilyVariant`)
The Exercise Library groups exercises by `familyId` into one calm card per movement family, with a `N variations` pill and visual mini-pose variation tiles (`ExerciseVariationChipRow`) directly below the live preview inside `EditExerciseBottomSheet`.
* **Same Core Movement Rule (No Catch-All Buckets):** Only group exercises that are genuine variations of the **same core movement pattern** (e.g., *Floor / Incline / Wall / Bear Hover* under `fam-front-plank`, or *Standard / Banded* under `fam-clamshell`). Never bundle unrelated exercises into one bucket (e.g., keep *Biceps Curl*, *Triceps Pressdown*, and *Gravity Elbow Stretch* separate; keep *Donkey Kick* and *Fire Hydrant* separate).
* **Standalone exercise (singleton):**
  * `"familyId": "<same as id>"` (e.g., `"ex-cat-cow"`)
  * `"variantLabel": null`
  * `"isDefaultFamilyVariant": true`
* **Multi-variant movement family (2+ variations, e.g. `fam-glute-bridge`, `fam-calf-raise`, `fam-hip-hinge`):**
  * Share a stable `"familyId": "fam-<movement-slug>"` across all sibling variants (typically within the same `bodyArea`).
  * Give every variant a short 1–2 word `"variantLabel"` (e.g., `"Standard"`, `"Single-Leg"`, `"Bent-Knee"`, `"Cobra"`, `"Superman"`, `"Floor"`, `"Full"`).
  * **Canonical Base Default (`isDefaultFamilyVariant = true`):** **Exactly one** exercise in each `familyId` must be the default, and it must always be the **canonical, immediately recognizable base movement** (*Forearm Front Plank*, *Full Side Plank*, *Cobra Press-Up*, *Prone Superman*, *Bodyweight Mini Squat*, *Static Split Squat*) — never an obscure modified/incline/bulgarian variant.
  * **Never Mutate Existing `id` or `mediaKey`:** When regrouping or renaming families, keep existing `id` and `mediaKey` values stable so Room's `ExerciseDao.upsertAll(...)` updates existing installs in-place with zero schema migration and zero broken saved routines.
  * **Localize every new `variantLabel`:** Add `variant_label_<slug>` to both `values/strings.xml` and `values-es/strings.xml`, and register it in `resolveVariantLabelResource(...)` in `composeApp/src/commonMain/kotlin/com/jhonnyb/recoveroo/ui/animation/ExerciseLocalizedText.kt`.

---

## 2. Choosing & Authoring the Right 2-Pose Rig

Recoveroo uses the exact same `restPose` ↔ `peakPose` + `EXTEND / HOLD / RETURN` evaluator for both rigs. Pick the camera angle that makes the movement readable from 2 meters away:

| Movement Pattern | Rig & Surface Choice | Examples |
| --- | --- | --- |
| Sagittal floor, kneeling, supine, prone, or standing profile | **Profile 16-Joint Rig** (`ExerciseAnimationSpec(...)`) + `FLOOR_MAT` / `WALL_LEFT` / `BENCH_SEATED` / `BENCH_REAR` / `BENCH_LONG` / `STEP_LOW` | *Cat-Cow*, *Bird Dog*, *Glute Bridge*, *Standing Pallof Press*, *Prone Knee Hang*, *Wall Slide*, *Step-Up* |
| Side-lying abduction, thoracic rotation, seated figure-4 | **Profile 16-Joint Rig** + `PERSPECTIVE_MAT` | *Clamshell*, *Thoracic Open Book*, *Seated Glute Release* |
| Supine cross-body hip stretch | **Profile 16-Joint Rig** + `ISOMETRIC_CORNER_MAT` | *Piriformis Cross-Body Stretch* |
| Top-down kneeling floor stretch | **Frontal 18-Joint Rig** (`isTopDownChildsPose = true`) + `OVERHEAD_MAT` | *Child's Pose Side Reach* |
| Frontal plane motion: arm abduction/snow-angels, cross-body stretch, banded ER/IR / pull-aparts, lateral raises, neck side-bend/rotation, lateral monster walks, seated frontal chair work, side planks | **Frontal 18-Joint Rig** (`ExerciseAnimationSpec.frontal(...)`) + `WALL_BACK` / `FLOOR_MAT` / `BENCH_SEATED` / `NONE` | *Wall Angels*, *Cross-Body Shoulder Stretch*, *Banded Ankle Side-Press*, *Standing/Seated QL Stretch*, *Full/Modified Side Plank* |

### A. Coordinate Space, Grounding & Proportions
* Author poses in Recoveroo's **isotropic `320 × 200` logical stage** with the floor mat baseline at **`y = 158f`** (`ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y`, top surface at `y = 158.25f`).
* **Strict Mat-Surface & Wall Grounding (Never Clip Below or Float Above Surfaces):**
  * **Head resting flat on mat:** `head.y = 146.5f` (`158.25 - 11.5`)
  * **Torso (`shoulder`, `spineControl`, `hip`) resting flat on mat:** `y = 150.5f` (`158.25 - 7.25`)
  * **Knees and ankles resting flat on mat:** `y = 153.5f` (`158.25 - 4.5`)
  * **Floor-planted `FLAT_SURFACE` wrists & hands (Profile):** `nearWrist.y = 154.9f`, `nearHand = JointPoint(nearWrist.x ± 8.6f, 154.9f)` (far limb `-1f` higher at `153.9f`) so the flat palm underside sits razor-flush on the mat surface with zero gap and zero clipping.
  * **Wall-support `FLAT_SURFACE` wrists & hands (`WALL_LEFT`, face at `x = 120f`):** `nearWrist.x = 121.2f`, `nearHand = JointPoint(121.2f, nearWrist.y - 8.6f)` (far limb `x = 122.2f`) — palms rest flat vertically against the wall for support, never gripping air or piercing the wall.
  * **Flat planted toes (`nearFoot` / `farFoot` or `leftFoot` / `rightFoot`):** `y = 155.5f` (`158.25 - 2.1`); frontal seated soles (`frontalSeatedBasePose`): `ankle.y = 155.2f`, `foot.y = 156.4f`.
  * Supine/prone bodies must lie **dead-level**.
  * **Zero Directional Arrows on Stage:** Never add arrow overlays to explain movement — communicate direction purely through legible posture, prop interaction, and clean motion amplitude.
* **Reuse Base Postures via `.copy(...)`** so the figure reads as the exact same human body across exercises:
  * **Profile floor:** `quadrupedBasePose`, `supineBasePose`, `clamshellRestPose` (`FloorExerciseChoreographies.kt`).
  * **Frontal:** `frontalStandingBasePose`, `frontalSeatedBasePose` (`FrontalFigureRenderer.kt`).
* Keep limb proportions consistent:
  * Head radius: `11.5f` (drawn automatically) · Thigh: `~36–46` · Shin: `~34–46` · Upper arm: `~24–34` · Forearm: `~24–34` · Torso: `~52–74`.

### B. Frontal Rig Authoring Rules (`ExerciseAnimationSpec.frontal(...)`) — Option 2B · Balanced Athletic
* `FrontalBodyPose` separates `leftShoulder`/`rightShoulder` and `leftHip`/`rightHip` using **stage-viewer coordinates** centered at `x = 160f`: `left*` sits on viewer-left (`x < 160f`), `right*` sits on viewer-right (`x > 160f`).
* **Balanced Athletic Proportions (Match `frontalStandingBasePose` / `frontalSeatedBasePose`):**
  * Head radius: `9.5f` (minimalist blank silhouette — **never** draw face/brow lines or cyclops dots; use `headTurnOffset` only for subtle meridian head-turn cues when `abs(headTurnOffset) > 0.06f`).
  * Shoulders: `148.4f / 171.6f` with a flat natural collarbone (zero top dome) and **high armpits** directly under the shoulders.
  * Hips & legs: `leftHip = 154.2f / rightHip = 165.8f` (hip gap `<= 14.5f` enforced across upright frontal exercises!) with `3.9f → 3.45f` tapered thighs so thighs sit **100% flush inside** the 2B pelvis silhouette (`154.2 - 3.9 = 150.3 == lHipX`, never straddling outside the torso!) paired with sculpted bilateral calves (`3.75f → 2.75f`), subtle single-sided rear heels, and flat-grounded soles (`resolveGroundedFootPair`).
  * Recessed slimmer arms (`5.8f` upper, tapered `2.82f → 1.95f` forearm): resting/side/overhead arms tuck cleanly behind the torso in a subtle muted shade with soft torso-edge & chin-on-neck cast shadows; arms crossing over the torso or reaching onto the head automatically layer **in front** with cast shadow + outline.
  * **Clinical Straight-Lever & Bench-Clearance Safety (`Copenhagen Adductor Long Lever`):** Never allow planted-ankle IK to buckle a straight top leg into medial knee valgus (`leftKnee` must stay strictly collinear at `(leftHip + leftAnkle) * 0.5f` with `0°` bend), and keep the bottom leg strictly underneath the bench seat (`y > 130f`, zero chair clipping).
  * **Front Quadruped Threading (`isFrontQuadrupedThread = true` — *Thread the Needle*):** Keep hips cleanly above shoulders (`y = 92f` vs `111f..148f`) so the upper-back torso never inverts, start **both arms 100% straight vertical pillars** with symmetrical outward hands, and let `solveFloorSlidingThreadArm` sweep the active threading arm strictly straight along the mat (`y = 155.8f`) while the supporting elbow bends calmly outward.
  * **True-Seated Frontal Chair (`StageSurface.BENCH_SEATED` + `frontalSeatedBasePose`):** Proportional seat (`y = 123..129`, backrest `y = 93..123`, legs `x = 141 & 179`), clean un-outlined seated thighs (`figureBody` — **never** add thigh outlines or knee shadows), bent forearms resting hands naturally on the lap, and **both soles grounded flush on the floor** (`ankle y = 155.2f`, `foot y = 156.4f`). Keep hips centered at `x ≈ 160f`.
  * **Horizontal Side-Lying V-Taper (`Side Planks`, `Side-Lying Leg Lift`, `Side-Lying DB ER`):** `FrontalFigureRenderer` always orients the torso broader at shoulders and sleeker at hips, with a **continuous `shMid → neckBase → head` join** (`distance(shMid, neckBase) <= 11f` enforced mechanically — never detach the head!). Use `FLOOR_MAT` with neutral dorsiflexed feet (never splayed 90° vertical boots) and bottom shins/feet grounded flat along the mat (`Modified Side Plank` keeps both knees and shins stacked on the floor).
  * **Top-Down Floor View (`isTopDownChildsPose = true` + `StageSurface.OVERHEAD_MAT`):** Renders top-down hips/torso/head/kneeling posture with bent elbows and reaching forearms cleanly over an overhead rectangular mat (*Child's Pose Side Reach*).
  * **Split Cross-Body Arm Layering (`splitHelpingForearmInFront = true` + `HandPosture.WRAP_GRIP`):** Layers the helping upper arm behind, the stretched active arm straight across the chest in front, and the helping forearm + cupped `WRAP_GRIP` hand hooking in front of the stretched arm (*Cross-Body Shoulder Stretch*).
  * **Supporting Hands Behind Hips (`armsBehindTorso = true`):** Set on seated floor mobility (e.g., *Seated Hip Rotation Switches*) so supporting arms render cleanly behind the torso without obstructing the legs.
* Highlight target regions via `Set<FrontalBodyPart>` (`HEAD_NECK`, `TORSO`, `LEFT_ARM`, `RIGHT_ARM`, `LEFT_THIGH`, `LEFT_SHIN`, `RIGHT_THIGH`, `RIGHT_SHIN`). On lateral side-bend stretches (*Standing/Seated QL Stretch*), highlight `TORSO` only so raised arms remain visually distinct from the active torso.

### C. Foot Positioning & Kinematics Rules (Critical — Always Author Explicitly)
* **Never leave stale feet when using `.copy(...)`:** Whenever `restPose` or `peakPose` moves an ankle, you **MUST** update the corresponding foot (`nearFoot`/`farFoot` or `leftFoot`/`rightFoot`). Otherwise `ExercisePoseEvaluator.interpolateFoot` sees `distance(startFoot, endFoot) < 3f`, treats the foot as planted, and hooks it backward toward the floor.
* **Never rely on default Profile feet for right-facing figures:** `BodyPose` defaults `nearFoot`/`farFoot` to point **left** (`ankle.x - 10.5f`). Always pass explicit feet for right-facing standing, seated, or half-kneeling figures.
* **Mechanical Invariant:** Every exercise must keep `distance(ankle, foot)` within `6.5f..13.5f` at `restPose`, `peakPose`, and every mid-cycle frame (enforced by `ExerciseChoreographyCatalogTest`).

### D. Hand Positioning, Orientation, Morphing & `HandPosture` Rules (Global Across All 200 Exercises)
Every exercise renders tapered forearms (`drawTaperedCapsule`) and **Option 1 · Flush-Step Thumb + Palm Contour Line** hands (`ExerciseHandDrawHelpers.kt`) with **frame-invariant posture resolution** (`resolveProfileHandPosture`, `resolveFrontalHandPosture`) so thumbs and palms NEVER flip mid-cycle:

| `HandPosture` | When to Use | Positioning & Authoring Rules |
| --- | --- | --- |
| `HandPosture.FLAT_SURFACE` | Palms planted flat on floor mat, wall, bench, or resisting head/hip | Renders the **smooth flat-bottomed tapered wedge** (`tipR = r * 0.48`, single dorsal curve, razor-flush underside) **exclusively for surface contact**. Keep `hand.y == wrist.y` on floor surfaces (`y = 154.9f` near / `153.9f` far, length `8.6f`) and vertical along `WALL_LEFT` (`x = 121.2f`, `hand.y = wrist.y - 8.6f`). `resolveProfilePalmSign(...)` automatically orients left-pointing supine hands (e.g., *Glute Bridge*) palm-down (`+y`) and `WALL_LEFT` hands palm-into-wall (`-x`). |
| `HandPosture.OPEN_PALM_UP` | Supine arms in air palm-up, thumbs-up prone raises (*Prone Y/T Raise*), or supinated stretches | Keeps Recoveroo's **Option 1** open-air hand with thumb/palm contour facing up (*Roller Snow Angels*, *Supine Gravity Elbow Stretch*, *Prone Y/T Raise*). |
| `HandPosture.OPEN_PALM_DOWN` | Neutral standing/seated open-air hands, frontal hands, bench hip thrust hands, or downward stretches | Default **Option 1** open-air hand (untouched by the flat wedge!). Set explicitly whenever a hand stays open near a surface without resting flat (*Bench Hip Thrust*, *Clamshell*). |
| `HandPosture.GRIP_FIST` | Holding `Dumbbells`, `DowelOrCane`, `ResistanceBand`, held `TowelOrStrap`, or clasped two-hand presses | Auto-resolved for wrist-anchored props; set explicitly for clasped band presses (*Standing/Overhead Pallof Press*). |
| `HandPosture.PALM_UP_CUPPED_FIST` | Supinated palm-up seated wrist curls (*Seated Dumbbell Wrist Curl*, *Seated Banded Forearm Curl*) | Seamless 2-pass palm-up forearm-to-cupped-fist transition (zero wrist seam) with curled finger creases. Pair with `StageEquipmentProp.Dumbbells(isSideProfileDisc = true)` or `StageAnchorJoint.NEAR_HAND` resistance bands and `HORIZONTAL_MIRROR`. |
| `HandPosture.PRAYER_PRESSED` | Pressed-palm midline stretches (*Palms-Together Prayer Stretch*) | Place both wrists tightly at midline (`x = 158.2f / 161.8f`) with vertical `leftHand`/`rightHand` tips so palms press flush together with a center contact seam. |
| `HandPosture.WRAP_GRIP` | Helping hand hooking/cupping across another limb (*Cross-Body Shoulder Stretch*) | Renders a clean cupped grip wrapping across the active forearm/upper arm when paired with `splitHelpingForearmInFront = true`. |

* **Continuous `flatBlend` Morphing (No Snap, No Size Jump):** When a hand starts on the floor/wall and lifts into open air mid-rep (e.g., *Bird Dog*), leave `HandPosture.AUTO` and `resolveProfileFlatBlend(...)` smoothly morphs the Bezier control points between the flat wedge (`1.0`) and Option 1 open hand (`0.0`) at identical hand length (`8.6f`).
* **CRITICAL `.copy(...)` Stale Hand-Tip Trap:** Base poses (`supineBasePose`, `quadrupedBasePose`, `proneFlatBasePose`, `longSitBandBasePose`, `quadrupedUpperBasePose`, `frontalSeatedBasePose`) carry explicit surface/lap `nearHand`/`farHand` or `leftHand`/`rightHand` coordinates! Whenever a derived pose moves a wrist away from that surface via `.copy(...)`, you **MUST** either update the hand tip to match the new wrist (`length ≈ 6.5f–8.6f`) OR clear it to `null` (`nearHand = null`, `farHand = null`, `leftHand = null`, `rightHand = null`). Enforced across all 200 exercises by `ExerciseAnimationInvariantsTest.allCatalogExercisesMaintainAnatomicalHandLengthsThroughoutMotion`.

### E. Unified Scale Groups, Kinematics, Physics & Core-Anchored Centering
* **Unified Scale Groups:**
  * `ExerciseScaleGroup.FLOOR` — all mat-based exercises (quadruped, supine, prone, kneeling, side-lying).
  * `ExerciseScaleGroup.VERTICAL` — standing, wall, seated, step, and frontal standing/seated exercises.
* **Open-Chain vs. Closed-Chain Kinematics & Bilateral Sync:**
  * **Planted / Closed-Chain (`distance(restEnd, peakEnd) < 3f`):** Distal joint stays rock-solid anchored to the floor/mat/bench/wall/step. Use identical `(x, y)` coordinates in `restPose` and `peakPose` (critical for planted heels on *Seated Hip Rotation Switches* so shins never swing below the mat!).
  * **Bilateral Limb Sync:** Paired planted near/far limbs automatically share a scale-invariant IK decision in `ExercisePoseEvaluator` so they never diverge into separate IK vs linear tracks. Keep straight-arm rocking poses (e.g., *Quadruped Wrist Rocks*) aligned on the same elbow-bend side.
  * **Swinging / Open-Chain (`distance(restEnd, peakEnd) >= 3f`):** 2-bone chain interpolates along a polar arc (with outward-sweep protection and local-elbow FK for large Frontal overhead raises) so limb lengths stay rigid without shrinking, snapping, or torso-slicing.
  * **Rigid Neutral Neck (`lockNeutralNeck = true`):** Always enable on Profile hip-hinge patterns so head and neck stay inline with `hip → shoulder`.
  * **Rigid Constant-Bone Kneeling Fold (`rigidKneelingFold = true`):** Use for deep kneeling folds (*Child's Pose*) so hips fold all the way onto heels via rigid knee/hip polar arcs with straight arms gliding along the mat (0% body shrinking, 0% elbow kink).
  * **Crown-Pinned Head-Tilt IK (`pinWorkingHandToHeadCrown = true`):** Use on Frontal assisted neck tilts (*Upper Trap Stretch*) so the working hand stays 100% locked to the head crown with constant arm bone lengths driving the tilt.
  * **Gravity-Driven Hops (`motionCurve = ExerciseMotionCurve.GRAVITY_HOP`):** Mandatory for hop/landing exercises (*Lateral Hop & Stick*, *Soft Athletic Landing*) — runs symmetric 4-stage Earth-gravity parabolic flight (~14px compact mini-hop, cushioned knee absorption, balanced stick holds) in both directions instead of slow floating interpolation.
* **Core-Anchored Centering (`StageBoundingBox.coreCenterX`):** `ExerciseAnimationStage` centers stages horizontally on the person's mean torso midpoint (clamped so full bounds never clip), keeping asymmetric reaches (*Bird Dog Leg Only*, *Child's Pose*) centered on the core automatically.
* **Bilateral Mode (`bilateralMode`):**
  * `ExerciseBilateralMode.OPPOSITE_LIMB_SWAP` — camera stays fixed while near↔far (Profile) or left↔right (Frontal) limbs, active parts, and `headTurnOffset` swap automatically on `ExerciseSide.RIGHT`.
  * `ExerciseBilateralMode.HORIZONTAL_MIRROR` — entire stage mirrors cleanly for side-switch exercises (*Clamshell*, *Piriformis Stretch*, *Bulgarian Split Squat*, *Soleus Heel Raise*).
  * `ExerciseBilateralMode.NONE` — symmetric exercises (*Cat-Cow*, *Glute Bridge*, *Wall Angels*, *Banded Pull-Apart*).
* **Breathing Micro-Motion (`breathTarget`):** Set `SPINE` or `HIP` only on slow mobility/hold exercises where a gentle hold swell feels natural.

---

## 3. Composable Stage Surfaces & Equipment Props

Stage geometry is cleanly decoupled into **1 background `StageSurface`** + **`List<StageEquipmentProp>`** (`0..N` foreground/background props). Both Profile and Frontal rigs share every surface and prop drawer automatically.

### A. `StageSurface` (11 Surfaces)
* `FLOOR_MAT` — standard side-profile mat at `y = 158f`.
* `PERSPECTIVE_MAT` — 3/4 horizontal perspective mat (side-lying, seated figure-4).
* `ISOMETRIC_CORNER_MAT` — 45-degree corner mat (supine cross-body stretches).
* `OVERHEAD_MAT` — top-down rectangular mat for overhead floor stretches (*Child's Pose Side Reach*).
* `WALL_LEFT` — full-height architectural left wall panel (`x = 120f`) + baseboard (never draw a skinny pole!).
* `WALL_BACK` — full-width subtle architectural back wall with delicate panel seams and full-width baseboard behind Frontal standing exercises (*Wall Angels*, *Doorway Pec Stretch*) — never a dark boxed cutout.
* `BENCH_SEATED` — proportional seated chair/bench surface (Profile bench or Frontal centered chair with seat `y = 123..129` and backrest `y = 93..123`).
* `BENCH_REAR` — rear elevated bench for split squats and hip thrusts.
* `BENCH_LONG` — full-length horizontal treatment table/bench (`leftX = 46f, topY = 118f, width = 128f`) supporting full torso + thighs (*Prone Knee Hang*, *Thomas Stretch*).
* `STEP_LOW` — low plyo/rehab step box + surface highlight (heel drops, step-ups — align moving feet tightly to the step border).
* `NONE` — clean floor shadow only (no mat/wall/bench).

### B. `StageEquipmentProp` (7 Composable Props) & `StagePropAnchor`
Attach props declaratively using `StagePropAnchor.Joint(StageAnchorJoint.*)`, `StagePropAnchor.JointWithOffset(joint, dx, dy)`, or `StagePropAnchor.FixedPoint(x, y)`:
* `StageEquipmentProp.MobilityBall(anchor, radius, isRolling)` — set `isRolling = true` on active rolling drills (*Seated Arch Ball Roll*) to layer between far & near limbs (never hidden behind the far foot) and render a physical no-slip rotating marker dot.
* `StageEquipmentProp.Dumbbells(showFarWrist, showNearWrist, isSideProfileDisc)` — set `isSideProfileDisc = true` on side-profile palm-up wrist curls to draw the 3/4 far/near round discs around `HandPosture.PALM_UP_CUPPED_FIST` using Recoveroo's exact dark-charcoal dumbbell palette (`plateFill`, `plateBorder`, `figureOutline`).
* `StageEquipmentProp.ResistanceBand(startAnchor, endAnchor, isLoop, wrapAtMidfoot)` — supports `StageAnchorJoint.NEAR_HAND`/`FAR_HAND` for curling-fist attachments; set `wrapAtMidfoot = true` on seated foot loops (*Ankle Band Side-Press*) to split rear/front strands cleanly across the midfoot instep without covering the toes.
* `StageEquipmentProp.FoamRoller(centerAnchor, radius, isLengthwise, length, isVertical, drawBetweenLimbs)` — set `isLengthwise = true, isVertical = true` for supine lengthwise spine rollers (*Roller Snow Angels*), and `drawBetweenLimbs = true` when the roller sits directly under the near leg/calf so it layers between far and near limbs instead of behind the body (*Short-Arc Quad*, *Foam Roll Calves*).
* `StageEquipmentProp.TowelOrStrap(startAnchor, endAnchor, foldedWidth, foldedHeight, isRolled)` — **always set `endAnchor = null`** for folded pads under toes/knees (*Towel-Toes Heel Raise*), because any non-null `endAnchor` draws a held strap with a loop ring; set `isRolled = true` to draw an end-on 2-turn Archimedean cotton spiral rolled towel (*Isometric Quad Set*).
* `StageEquipmentProp.StepOrStairs(leftX, topY, width)`
* `StageEquipmentProp.DowelOrCane(startAnchor, endAnchor, extensionPastEnds)`

* **Frontal Anchor Mapping:** On `FrontalBodyPose`, `FAR_*` anchors map to `left*` (viewer-left, `x < 160f`), `NEAR_*` anchors map to `right*` (viewer-right, `x > 160f`), `SHOULDER` maps to the shoulder midpoint, and `HIP` maps to the hip midpoint — and `OPPOSITE_LIMB_SWAP` automatically swaps `NEAR_*` ↔ `FAR_*` on `ExerciseSide.RIGHT`.
* **Color & Highlight Rule:** Equipment props always use calm sage/neutral tones (`palette.primary`, `palette.matFill`, `palette.figureOutline`) — **never** active terracotta (`palette.secondary`), which is reserved exclusively for active target limbs/muscles across **Coastal Pine & Peach (Light & Dark)**.

---

## 4. Calm Copy, Modular EN/ES Localization & 700-Line File Discipline

### A. Modular Per-`BodyArea` Resources (Never Dump Exercises Back Into `strings.xml`)
All exercise copy is modularized by `BodyArea` so the catalog scales cleanly to ~200+ exercises:
1. **English XML:** `composeApp/src/commonMain/composeResources/values/strings_exercises_<area>.xml`
2. **Spanish XML:** `composeApp/src/commonMain/composeResources/values-es/strings_exercises_<area>.xml`
   *(where `<area>` is `lower_back`, `hips_glutes`, `knees`, `calves_ankles`, `core`, `upper_back_shoulders`, `neck`, or `elbow_wrist_hand`)*
3. **Kotlin Copy Map:** `composeApp/src/commonMain/kotlin/com/jhonnyb/recoveroo/ui/animation/copy/<Area>ExerciseCopy.kt` (composed automatically by `ExerciseCopyCatalog.kt`).
4. **700-Line Mechanical Gate (`:composeApp:verifyUiArchitecture`):** Every `.kt` file under `composeApp` must stay **under 700 lines**. As exercise batches grow, organize choreography specs into modular per-`BodyArea` or per-rig files composed in `ExerciseChoreographyCatalog.kt`.

### B. Copy & TTS Quality Invariants (Enforced by `LocalizationParityTest`)
* **Zero Escaped Quotes/Apostrophes (`\'`, `\"`):** Compose Multiplatform XML renders `\'` and `\"` literally on screen. Always use plain apostrophes (`Child's Pose`) and typographic quotes (`“...”`) or `&quot;`.
* **Zero Duplicate Keys & 1:1 File Parity:** `values/` and `values-es/` must contain identical XML filenames with zero duplicate `<string>` or `<plurals>` keys across files.
* **TTS-Safe Spoken Units & Strict `setup` vs. `steady_cue` Separation (`exercise_*_setup`, `exercise_*_steady_cue`, `audio_cue_*`):**
  * **Player & Detail Timing Contract:** During the **Up-Next break** (minimum `8s` preset via `8s / 10s / 15s`), TTS speaks **title + dosage + `setup`** (`AudioCueSpeech.UpNext`), and when the exercise **actually begins**, TTS speaks **`steady_cue`** (`AudioCueSpeech.ExerciseInstruction`). Inside `EditExerciseBottomSheet`, both appear under *How to do it* (*Starting position* + *The movement* + *Breathing*) and can be previewed aloud with the animation.
  * **`setup` = Strictly Starting Position (`≤ 14 words`):** Describe only how to get into position — **never** mix movement steps into `setup` (otherwise Up-Next and Exercise Start repeat the movement twice and overflow an 8s break).
  * **`steady_cue` = Strictly The Movement & Form Cue (`≤ 15 words`, ~45–75 chars):** Describe the actual motion and key form focus cleanly so it both reads at 2 meters in Distance Mode and sounds natural when spoken at exercise start.
  * **Spoken Units:** Spell out degrees and units (`90 degrees` / `90 grados`, `centimeters` / `centímetros`) — **never** write raw `°`, numeric slash ratios like `90/90`, or abbreviated `cm`/`mm`. Prefer periods `.` and commas `,` over semicolons `;`.
* **Plain Everyday EN/ES Movement Names:** Avoid obscure clinical jargon users must look up (e.g., `Talón a Una Pierna` over `Sóleo`, `Mentón Atrás` over `Retracción Cervical`). Keep natural universal terms (`Mat`, `Core`, `Bird Dog`, `Dead Bug`).
* **Distance-Mode Copy Budget:**
  * `title`: Clear, standard name (e.g., `Bulgarian Split Squat`).
  * `steady_cue`: **1 concise sentence (~45–65 chars)** readable from 2 meters away.
  * `phase_extend`, `phase_hold`, `phase_return`: **1–2 short words** each.
  * `setup` & `breathing`: 1 calm sentence shown on the Up Next screen and Info Sheet.
* **Non-Prescription Safety Tone & Calm Pacing:** Describe gentle, pain-free movement mechanics only. Aim for `4.0f–6.5f` seconds per rep (`~20s` timed holds) and `peakHoldRatio` between `0.24f` and `0.44f`.

---

## 5. Step-by-Step Implementation Checklist

1. **Prototype Visually First With Crisp `<svg>` (Mandatory for New Visuals / Silhouettes):** Never ship unfamiliar 3D angles, new Frontal poses, hand/figure tweaks, or multi-prop rigs without prototyping 2–3 options in a crisp vector `<svg viewBox="...">` HTML preview (locked `aspect-ratio`, never stretched `<canvas>`) and getting user approval first.
2. **Add Catalog Metadata (`exercises.json`):**
   * Add or update the entry in `composeApp/src/commonMain/composeResources/files/exercises.json` with valid `id`, `bodyArea`, `mediaKey`, `audioCueKey`, `familyId`, `variantLabel`, `isDefaultFamilyVariant`, `requiredEquipment`, defaults, and `cues`.
   * **Surgical Diff Hygiene:** Edit `exercises.json` surgically (preserving 2-space UTF-8 LF formatting — never reformat the entire file with PowerShell `ConvertTo-Json`) and check `git diff --stat`.
   * If introducing a new `variantLabel`, add `variant_label_<slug>` to `values/strings.xml` + `values-es/strings.xml` and map it in `ExerciseLocalizedText.kt`.
3. **Add Animation Spec (With Mindful Hands & Exact Bone Conservation):**
   * Add a `const val` key in `ExerciseMediaKeys` (`ExerciseChoreographyCatalog.kt`).
   * Add the Profile (`ExerciseAnimationSpec(...)`) or Frontal (`ExerciseAnimationSpec.frontal(...)`) spec in the appropriate modular choreography file and include it in `ExerciseChoreographyCatalog.allSpecs`.
   * Explicitly verify hand posture (`HandPosture`), foot grounding, and constant bone lengths between `restPose` and `peakPose`.
4. **Add Localized Copy (7 Keys in Both EN & ES):**
   * Add `exercise_<key>_{title,steady_cue,setup,breathing,phase_extend,phase_hold,phase_return}` to **both** `values/strings_exercises_<area>.xml` and `values-es/strings_exercises_<area>.xml`.
   * Register the `ExerciseCopyResources` entry in `ui/animation/copy/<Area>ExerciseCopy.kt`.
5. **Verify All-Catalog Guards, Parity & Build:**
   * Run `powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1` (verifies `:domain:verifyDomainImmutability`, `:domain:jvmTest`, `:data:testAndroidHostTest`, `:composeApp:verifyUiArchitecture`, `:composeApp:testAndroidHostTest` — including `ExerciseCatalogParityTest`, `LocalizationParityTest`, `ExerciseChoreographyCatalogTest` [anatomical foot lengths, in-plane bone conservation, anatomical joint limits/arcs, zero snapping, floor-mat clearance, bilateral planted-limb sync], and `ExerciseAnimationInvariantsTest` [frame-invariant hand postures, anatomical hand lengths catching stale `.copy(...)` hand tips, hand-tip floor clearance, smooth hand-tip & `flatBlend` morphing, wall-support palm alignment, floor `FLAT_SURFACE` palm-down orientation, grounded non-floating figures, Option 2B upright frontal hip widths, continuous side-lying neck attachment, and seated frontal floor-flush feet] — plus `:androidApp:assembleDebug`).
   * Visually inspect both **Light** and **Dark** Coastal Pine & Peach themes to confirm clean limb separation, accurate hand orientation, prop anchoring, zero floor clipping, and core-centered framing.
