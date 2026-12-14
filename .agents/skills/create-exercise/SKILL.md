---
name: create-exercise
description: >-
  End-to-end guide for designing, rigging, localizing, and testing pure-Compose
  exercises in Recoveroo (Profile 14-joint and Frontal full-body 2-pose rigs,
  Movement Families, 8 BodyAreas, 10 Equipment items, composable surfaces/props,
  and modular EN/ES copy). Use whenever adding or refining exercises in the catalog.
---

# Create Exercise — Recoveroo Pure-Compose Authoring Skill (v2)

Recoveroo renders every exercise natively in `commonMain` via a **2-pose kinematic engine** (`ExercisePoseEvaluator`) supporting both a **14-joint Profile `BodyPose`** and a **Frontal full-body `FrontalBodyPose`**, drawn in a zero-allocation Compose `Canvas` (`ExerciseAnimationStage` + `ExerciseStageDrawHelpers` + `FrontalFigureRenderer` + `ExerciseEquipmentPropDrawHelpers`). Follow this guide whenever adding or refining exercises so they scale cleanly to ~200+ exercises, feel calm and anatomically natural, and pass all checks on Android and Apple Silicon iOS.

---

## 1. Catalog Schema, Movement Families, Body Areas & Equipment (`exercises.json`)

Every catalog exercise lives in `composeApp/src/commonMain/composeResources/files/exercises.json` and is seeded into Room (`AppDatabase` v3, indexed by `familyId`).

### A. 8 Supported `BodyArea` Values
`LOWER_BACK` · `HIPS_GLUTES` · `KNEES` · `CALVES_ANKLES` · `CORE` · `UPPER_BACK_SHOULDERS` · `NECK` · `ELBOW_WRIST_HAND`

### B. 10 Supported `ExerciseEquipment` Values (`requiredEquipment`)
Author `requiredEquipment` as an explicit JSON array of zero or more values (use `[]` only for true equipment-free standing/seated mobility that needs no mat, chair, wall, or prop):
`FLOOR_MAT` · `CHAIR_OR_BENCH` · `WALL` · `MOBILITY_BALL` · `DUMBBELLS` · `RESISTANCE_BAND` · `FOAM_ROLLER` · `TOWEL_OR_STRAP` · `STEP_OR_STAIRS` · `DOWEL_OR_CANE`

* Keep `requiredEquipment` in sync with the exercise's visual `stageSurface` and `equipmentProps` so the Routine "Needs:" chip row matches what the user sees on stage.

### C. Movement Families (`familyId`, `variantLabel`, `isDefaultFamilyVariant`)
The Exercise Library groups exercises by `familyId` into one calm card per movement family, with a `N variations` pill and an inline `FlowRow` of variation chips inside the preview/edit sheet.
* **Standalone exercise (singleton):**
  * `"familyId": "<same as id>"` (e.g., `"ex-cat-cow"`)
  * `"variantLabel": null`
  * `"isDefaultFamilyVariant": true`
* **Multi-variant movement family (2+ variations, e.g. `fam-glute-bridge`, `fam-calf-raise`, `fam-hip-hinge`):**
  * Share a stable `"familyId": "fam-<movement-slug>"` across all sibling variants (typically within the same `bodyArea`).
  * Give every variant a short 1–2 word `"variantLabel"` (e.g., `"Standard"`, `"Single-Leg"`, `"Bent-Knee"`, `"Banded"`, `"Elevated"`, `"Eccentric"`).
  * **Exactly one** exercise in each `familyId` must have `"isDefaultFamilyVariant": true` (the base/most accessible variation shown as the family's card title & preview default).
  * **Localize every new `variantLabel`:** Add `variant_label_<slug>` to both `values/strings.xml` and `values-es/strings.xml`, and register it in `resolveVariantLabelResource(...)` in `composeApp/src/commonMain/kotlin/com/jhonnyb/recoveroo/ui/animation/ExerciseLocalizedText.kt`.

---

## 2. Choosing & Authoring the Right 2-Pose Rig

Recoveroo uses the exact same `restPose` ↔ `peakPose` + `EXTEND / HOLD / RETURN` evaluator for both rigs. Pick the camera angle that makes the movement readable from 2 meters away:

| Movement Pattern | Rig & Surface Choice | Examples |
| --- | --- | --- |
| Sagittal floor, kneeling, supine, prone, or standing profile | **Profile 14-Joint Rig** (`ExerciseAnimationSpec(...)`) + `FLOOR_MAT` / `WALL_LEFT` / `BENCH_SEATED` / `BENCH_REAR` / `STEP_LOW` | *Cat-Cow*, *Bird Dog*, *Glute Bridge*, *Deadlift Hip Hinge*, *Wall Slide*, *Step-Up* |
| Side-lying abduction, thoracic rotation, seated figure-4 | **Profile 14-Joint Rig** + `PERSPECTIVE_MAT` | *Clamshell*, *Thoracic Open Book*, *Seated Glute Release* |
| Supine cross-body hip stretch | **Profile 14-Joint Rig** + `ISOMETRIC_CORNER_MAT` | *Piriformis Cross-Body Stretch* |
| Frontal plane motion: arm abduction/snow-angels, scapular Y/T/W, banded external rotation / pull-aparts, lateral raises, neck side-bend/rotation, lateral monster walks, doorway pec stretch, forearm pronation/wrist work facing camera | **Frontal Full-Body 2-Pose Rig** (`ExerciseAnimationSpec.frontal(...)`) + `WALL_BACK` / `FLOOR_MAT` / `BENCH_SEATED` / `NONE` | *Wall Angels*, *Banded External Rotation*, *Upper Trap Neck Stretch*, *Seated Cervical Rotation*, *Lateral Band Walk* |

### A. Coordinate Space, Grounding & Proportions
* Author poses in Recoveroo's **isotropic `320 × 200` logical stage** with the floor mat baseline at **`y = 158f`** (`ExercisePoseEvaluator.FLOOR_MAT_BASELINE_Y`, top surface at `y = 158.25f`).
* **Strict Mat-Surface Grounding (Never Clip Below or Float Above the Mat):**
  * **Head resting flat on mat:** `head.y = 146.5f` (`158.25 - 11.5`)
  * **Torso (`shoulder`, `spineControl`, `hip`) resting flat on mat:** `y = 150.5f` (`158.25 - 7.25`)
  * **Wrists, knees, and ankles resting flat on mat:** `y = 153.5f` (`158.25 - 4.5`)
  * **Flat planted toes (`nearFoot` / `farFoot` or `leftFoot` / `rightFoot`):** `y = 155.5f` (`158.25 - 2.1`)
  * Supine/prone bodies must lie **dead-level**.
* **Reuse Base Postures via `.copy(...)`** so the figure reads as the exact same human body across exercises:
  * **Profile floor:** `quadrupedBasePose`, `supineBasePose`, `clamshellRestPose` (`FloorExerciseChoreographies.kt`).
  * **Frontal:** `frontalStandingBasePose`, `frontalSeatedBasePose` (`FrontalFigureRenderer.kt`).
* Keep limb proportions consistent:
  * Head radius: `11.5f` (drawn automatically) · Thigh: `~36–46` · Shin: `~34–46` · Upper arm: `~24–34` · Forearm: `~24–34` · Torso: `~52–74`.

### B. Frontal Rig Authoring Rules (`ExerciseAnimationSpec.frontal(...)`)
* `FrontalBodyPose` separates `leftShoulder`/`rightShoulder` and `leftHip`/`rightHip` using **stage-viewer coordinates** centered at `x = 160f`: `left*` sits on viewer-left (`x < 160f`), `right*` sits on viewer-right (`x > 160f`).
* Use `headTurnOffset: Float` (`-1f..1f`) for cervical rotation or lateral gaze cues (`FrontalFigureRenderer` renders a subtle chin/gaze indicator when `abs(headTurnOffset) > 0.05f`, and `OPPOSITE_LIMB_SWAP` automatically negates it on `ExerciseSide.RIGHT`).
* Highlight target regions via `Set<FrontalBodyPart>` (`HEAD_NECK`, `TORSO`, `LEFT_ARM`, `RIGHT_ARM`, `LEFT_THIGH`, `LEFT_SHIN`, `RIGHT_THIGH`, `RIGHT_SHIN`).

### C. Foot Positioning & Kinematics Rules (Critical — Always Author Explicitly)
* **Never leave stale feet when using `.copy(...)`:** Whenever `restPose` or `peakPose` moves an ankle, you **MUST** update the corresponding foot (`nearFoot`/`farFoot` or `leftFoot`/`rightFoot`). Otherwise `ExercisePoseEvaluator.interpolateFoot` sees `distance(startFoot, endFoot) < 3f`, treats the foot as planted, and hooks it backward toward the floor.
* **Never rely on default Profile feet for right-facing figures:** `BodyPose` defaults `nearFoot`/`farFoot` to point **left** (`ankle.x - 10.5f`). Always pass explicit feet for right-facing standing, seated, or half-kneeling figures.
* **Mechanical Invariant:** Every exercise must keep `distance(ankle, foot)` within `6.5f..13.5f` at `restPose`, `peakPose`, and every mid-cycle frame (enforced by `ExerciseChoreographyCatalogTest`).

### D. Unified Scale Groups, Kinematics & Bilateral Modes
* **Unified Scale Groups:**
  * `ExerciseScaleGroup.FLOOR` — all mat-based exercises (quadruped, supine, prone, kneeling, side-lying).
  * `ExerciseScaleGroup.VERTICAL` — standing, wall, seated, step, and frontal standing/seated exercises.
* **Open-Chain vs. Closed-Chain Kinematics:**
  * **Planted / Closed-Chain (`distance(restEnd, peakEnd) < 3f`):** Distal joint stays rock-solid anchored to the floor/mat/bench/wall/step. Use identical `(x, y)` coordinates in `restPose` and `peakPose`.
  * **Swinging / Open-Chain (`distance(restEnd, peakEnd) >= 3f`):** 2-bone chain interpolates along a polar arc so limb lengths stay rigid without shrinking or clipping.
  * **Rigid Neutral Neck (`lockNeutralNeck = true`):** Always enable on Profile hip-hinge patterns so head and neck stay inline with `hip → shoulder`.
* **Bilateral Mode (`bilateralMode`):**
  * `ExerciseBilateralMode.OPPOSITE_LIMB_SWAP` — camera stays fixed while near↔far (Profile) or left↔right (Frontal) limbs, active parts, and `headTurnOffset` swap automatically on `ExerciseSide.RIGHT`.
  * `ExerciseBilateralMode.HORIZONTAL_MIRROR` — entire stage mirrors cleanly for side-switch exercises (*Clamshell*, *Piriformis Stretch*, *Bulgarian Split Squat*, *Soleus Heel Raise*).
  * `ExerciseBilateralMode.NONE` — symmetric exercises (*Cat-Cow*, *Glute Bridge*, *Wall Angels*, *Banded Pull-Apart*).
* **Breathing Micro-Motion (`breathTarget`):** Set `SPINE` or `HIP` only on slow mobility/hold exercises where a gentle hold swell feels natural.

---

## 3. Composable Stage Surfaces & Equipment Props

Stage geometry is cleanly decoupled into **1 background `StageSurface`** + **`List<StageEquipmentProp>`** (`0..N` foreground/background props). Both Profile and Frontal rigs share every surface and prop drawer automatically.

### A. `StageSurface` (9 Surfaces)
* `FLOOR_MAT` — standard side-profile mat at `y = 158f`.
* `PERSPECTIVE_MAT` — 3/4 horizontal perspective mat (side-lying, seated figure-4).
* `ISOMETRIC_CORNER_MAT` — 45-degree corner mat (supine cross-body stretches).
* `WALL_LEFT` — full-height architectural left wall panel + baseboard (never draw a skinny pole!).
* `WALL_BACK` — full-width back wall + baseboard behind Frontal standing exercises (*Wall Angels*, *Doorway Pec Stretch*).
* `BENCH_SEATED` — seated chair/bench surface.
* `BENCH_REAR` — rear elevated bench for split squats.
* `STEP_LOW` — low plyo/rehab step box + surface highlight (heel drops, step-ups).
* `NONE` — clean floor shadow only (no mat/wall/bench).

### B. `StageEquipmentProp` (7 Composable Props) & `StagePropAnchor`
Attach props declaratively using `StagePropAnchor.Joint(StageAnchorJoint.*)`, `StagePropAnchor.JointWithOffset(joint, dx, dy)`, or `StagePropAnchor.FixedPoint(x, y)`:
* `StageEquipmentProp.MobilityBall(anchor, radius)`
* `StageEquipmentProp.Dumbbells(showFarWrist, showNearWrist)`
* `StageEquipmentProp.ResistanceBand(startAnchor, endAnchor, isLoop)` — taut/slack tension wave interpolates dynamically as joints separate!
* `StageEquipmentProp.FoamRoller(centerAnchor, radius, isLengthwise, length)`
* `StageEquipmentProp.TowelOrStrap(startAnchor, endAnchor, foldedWidth, foldedHeight)`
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
* **TTS-Safe Spoken Units (`exercise_*_setup` & `audio_cue_*`):** Because `setup` is read aloud by TTS in both EN and ES, spell out degrees and units (`90 degrees` / `90 grados`, `centimeters` / `centímetros`) — **never** write raw `°`, numeric slash ratios like `90/90`, or abbreviated `cm`/`mm`. Prefer periods `.` and commas `,` over semicolons `;`.
* **Plain Everyday EN/ES Movement Names:** Avoid obscure clinical jargon users must look up (e.g., `Talón a Una Pierna` over `Sóleo`, `Mentón Atrás` over `Retracción Cervical`). Keep natural universal terms (`Mat`, `Core`, `Bird Dog`, `Dead Bug`).
* **Distance-Mode Copy Budget:**
  * `title`: Clear, standard name (e.g., `Bulgarian Split Squat`).
  * `steady_cue`: **1 concise sentence (~45–65 chars)** readable from 2 meters away.
  * `phase_extend`, `phase_hold`, `phase_return`: **1–2 short words** each.
  * `setup` & `breathing`: 1 calm sentence shown on the Up Next screen and Info Sheet.
* **Non-Prescription Safety Tone & Calm Pacing:** Describe gentle, pain-free movement mechanics only. Aim for `4.0f–6.5f` seconds per rep (`~20s` timed holds) and `peakHoldRatio` between `0.24f` and `0.44f`.

---

## 5. Step-by-Step Implementation Checklist

1. **Prototype Complex Postures First (Recommended):** For unfamiliar 3D angles, new Frontal poses, or multi-prop rigs, prototype `restPose` → `peakPose` in an interactive HTML preview before finalizing coordinates.
2. **Add Catalog Metadata (`exercises.json`):**
   * Add the entry to `composeApp/src/commonMain/composeResources/files/exercises.json` with valid `id`, `bodyArea`, `mediaKey`, `audioCueKey`, `familyId`, `variantLabel`, `isDefaultFamilyVariant`, `requiredEquipment`, defaults, and `cues`.
   * If introducing a new `variantLabel`, add `variant_label_<slug>` to `values/strings.xml` + `values-es/strings.xml` and map it in `ExerciseLocalizedText.kt`.
3. **Add Animation Spec:**
   * Add a `const val` key in `ExerciseMediaKeys` (`ExerciseChoreographyCatalog.kt`).
   * Add the Profile (`ExerciseAnimationSpec(...)`) or Frontal (`ExerciseAnimationSpec.frontal(...)`) spec in the appropriate modular choreography file and include it in `ExerciseChoreographyCatalog.allSpecs`.
4. **Add Localized Copy (7 Keys in Both EN & ES):**
   * Add `exercise_<key>_{title,steady_cue,setup,breathing,phase_extend,phase_hold,phase_return}` to **both** `values/strings_exercises_<area>.xml` and `values-es/strings_exercises_<area>.xml`.
   * Register the `ExerciseCopyResources` entry in `ui/animation/copy/<Area>ExerciseCopy.kt`.
5. **Verify Parity, Kinematics & Build:**
   * Run `powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1` (verifies `:domain:verifyDomainImmutability`, `:domain:jvmTest`, `:data:testAndroidHostTest`, `:composeApp:verifyUiArchitecture`, `:composeApp:testAndroidHostTest` including `ExerciseCatalogParityTest`, `ExerciseChoreographyCatalogTest`, `LocalizationParityTest`, and `:androidApp:assembleDebug`).
   * Visually inspect both **Light** and **Dark** Coastal Pine & Peach themes to confirm clean limb separation, prop anchoring, zero floor clipping, and centered framing.
