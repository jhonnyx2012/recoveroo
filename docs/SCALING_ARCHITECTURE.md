# Recoveroo — Lean Pure-Compose Scaling & Variations Architecture

> [!IMPORTANT]
> This technical specification defines the right-sized `:domain`, `:data`, and **100% pure-Compose Multiplatform** (`:composeApp`) architecture for scaling Recoveroo from 29 flat exercises to **~200 full-body musculoskeletal exercises (~110+ Movement Families)** across **8 body regions** on Android and Apple Silicon iOS — while keeping the existing **2-pose (`restPose ↔ peakPose`)** animation model and **2 player execution modes (`REPETITIONS`, `TIMED_HOLD`)** intact.
>
> Companion internal clinical reference corpus: [MASTER_EXERCISE_CATALOG.md](MASTER_EXERCISE_CATALOG.md) *(used internally for anatomical accuracy during authoring — external videos/links are not user-visible in-app)*. Active roadmap cards live on the Recoveroo Trello board (`Scale-01` through `Scale-07`).

---

## 1. Locked Scope & Design Decisions

| Dimension | Current Foundation (29 Exercises) | Target Scaled Architecture (~200 Exercises) |
|---|---|---|
| **Clinical Scope** | 29 full-body staples | Full-body **Musculoskeletal + full-body Elbow/Wrist stretches & curls** (~190–200 exercises). *TMJ, Vestibular, Foot-Zoom/Toe Yoga, Pelvic Floor, and close-up Hand/Fingers rig deferred to V1.1+.* |
| **Body Regions (`BodyArea`)** | 7 regions | **8 regions** — keep all 7 existing areas untouched + add **`ELBOW_WRIST_HAND`** |
| **Exercise Variations** | Flat standalone `Exercise` rows | **Movement Families (`familyId` + `variantLabel`)** with live-updating **variation chips** in Picker Preview & `EditExerciseBottomSheet`. *Load/support modifier chips deferred to V1.1+.* |
| **Equipment (`ExerciseEquipment`)** | 5 values derived 1:1 from `ExerciseStageProp` | **10 Lean Home-Rehab items** decoupled into `requiredEquipment: List<ExerciseEquipment>` on `Exercise` (existing 5 + `RESISTANCE_BAND`, `FOAM_ROLLER`, `TOWEL_OR_STRAP`, `STEP_OR_STAIRS`, `DOWEL_OR_CANE`) |
| **Pure-Compose Rigging** | 14-joint side-profile `BodyPose` (`restPose ↔ peakPose`) | **2-Pose Full-Body Rigs**: **16-joint Profile** (14 core + 2 optional hand-tip joints `nearHand`/`farHand`) + **18-joint Frontal Full-Body Rig** (16 core + 2 optional hand-tip joints `leftHand`/`rightHand`, separated L/R shoulders & hips, top-down & split-arm support) + **11 Composable Surfaces & 7 Props**. *Zero multi-keyframe/orbital/close-up zoom rewrites in this phase.* |
| **Player Execution Modes** | `REPETITIONS` & `TIMED_HOLD` | **Unchanged (`REPETITIONS` & `TIMED_HOLD`)** — zero player state machine or audio rewrites |
| **Clinical References** | None | **Internal-only** in [MASTER_EXERCISE_CATALOG.md](MASTER_EXERCISE_CATALOG.md) for anatomical accuracy; **no user-visible external videos or URLs** |
| **Localization & Authoring** | 29 × 7 keys in flat `strings.xml` | **Modular EN/ES exercise localization** + `.agents/skills/create-exercise/SKILL.md` v2 |

---

## 2. Domain & Data Model Changes (`:domain` & Room3 v3)

### 2.1 Expanded `BodyArea` (8 Values) & `ExerciseEquipment` (10 Values)
Keep all 7 existing `BodyArea` values intact for zero breaking migrations and append `ELBOW_WRIST_HAND`:

```kotlin
enum class BodyArea {
    LOWER_BACK,
    HIPS_GLUTES,
    KNEES,
    CALVES_ANKLES,
    CORE,
    UPPER_BACK_SHOULDERS,
    NECK,
    ELBOW_WRIST_HAND,
}

enum class ExerciseEquipment {
    FLOOR_MAT,
    CHAIR_OR_BENCH,
    WALL,
    MOBILITY_BALL,
    DUMBBELLS,
    RESISTANCE_BAND,
    FOAM_ROLLER,
    TOWEL_OR_STRAP,
    STEP_OR_STAIRS,
    DOWEL_OR_CANE,
}
```

### 2.2 Movement Families (`familyId` + `variantLabel`) & Decoupled Equipment
Each variation stays a normal, deeply-immutable `Exercise` row with its own stable `id` (preserving exact `RoutineExercise` and `SessionExerciseLog` history):

- `familyId: String` — groups structural variations under one Movement Family (e.g., `"fam-glute-bridge"`, `"fam-side-plank"`, `"fam-calf-raise"`). Standalone exercises default `familyId = id`.
- `variantLabel: String?` — concise, localized chip label for variations inside a family (e.g., `"Standard"`, `"Single-Leg"`, `"Hamstring"`, `"Modified"`, `"Full"`, `"With Band"`). `null` when standalone.
- `isDefaultFamilyVariant: Boolean` — marks the default variation shown when tapping a family card in the Library Picker.
- `requiredEquipment: List<ExerciseEquipment>` — explicit multi-item equipment list (0, 1, or 2+ items, e.g., `[FLOOR_MAT, FOAM_ROLLER]`, `[CHAIR_OR_BENCH, RESISTANCE_BAND]`), replacing the old 1:1 `stageProp.toEquipment()` derivation.

### 2.3 Room3 `MIGRATION_2_3` (`AppDatabase` v3)
- Add `familyId`, `variantLabel`, `isDefaultFamilyVariant`, and `requiredEquipmentJson` columns to `ExerciseEntity` (indexed on `bodyArea`, `familyId`, `mediaKey`).
- `RoutineExerciseEntity` requires **no breaking schema change** — switching a variation in `EditExerciseBottomSheet` cleanly updates `exerciseId` to the chosen variation's `Exercise.id`.
- `ExerciseCatalogSeeder` (`upsertAll` + `ignoreUnknownKeys = true`) upgrades all 29 starter exercises seamlessly on launch.

---

## 3. Variation UX (`ExerciseLibraryPickerScreen` & `EditExerciseBottomSheet`)

- **Library Picker (`ExerciseLibraryPickerScreen`):**
  - Displays **1 calm card per Movement Family** (with a subtle `"3 variations"` pill when a family has multiple variants).
  - Search matches **both** family names and individual variation names/labels (e.g., searching `"Single-Leg"` surfaces the *Glute Bridge* family pre-focused on *Single-Leg*).
  - Tapping a family opens the **Exercise Preview sheet** featuring **variation chips** that live-update the pure-Compose animation preview, cues, and equipment summary before adding.
- **Routine Editor (`EditExerciseBottomSheet`):**
  - When an exercise belongs to a multi-variant family, renders a clean row of **variation chips** right below the title/preview.
  - Tapping a variation chip **live-updates the Compose preview**, updates required equipment, and saves the newly selected variation's `exerciseId` so the **Guided Session Player** plays that exact variation seamlessly.
- **Equipment Chips:** `TodayHomeScreen`, `RoutinesScreen`, and `RoutineEditorScreen` aggregate `requiredEquipment` directly from each `Exercise` across all 10 localized equipment items.

---

## 4. Lean Pure-Compose Rig Architecture (`:composeApp`)

All animations remain **100% pure-Compose `Canvas`**, zero-allocation per frame, shared across Warm Earth (Light) and Soft Stone D3 (Dark), and strictly **2-pose (`restPose ↔ peakPose`)** evaluated by `ExercisePoseEvaluator`:

```mermaid
flowchart TD
    Stage["ExerciseAnimationStage (Single Compose Canvas)"] --> Router["RigView Router"]
    Router --> R1["Profile 16-Joint Rig (14 core + 2 optional hand-tip joints)"]
    Router --> R2["Frontal 18-Joint Rig (16 core + 2 optional hand-tip joints, L/R shoulders & hips)"]

    Stage --> L1["Layer 1: Composable StageSurface (Floor / Perspective / Corner / Overhead Mat, Wall, Seated/Rear/Long Bench, Step, None)"]
    Stage --> L2["Layer 2: Dynamic StageEquipmentProp List (Band, Foam Roller, Rolled Towel/Strap, Step, Dowel, Dumbbells, Ball)"]
    Stage --> L3["Layer 3: Active Rig Figure (Coastal Pine & Peach Light/Dark)"]
```

### 4.1 Composable Stage Surfaces & 7 Prop Renderers
Split monolithic `ExerciseStageProp` into:
1. **`StageSurface` (11 Surfaces):** `NONE`, `FLOOR_MAT`, `PERSPECTIVE_MAT`, `ISOMETRIC_CORNER_MAT`, `OVERHEAD_MAT`, `WALL_LEFT`, `WALL_BACK`, `BENCH_SEATED`, `BENCH_REAR`, `BENCH_LONG`, `STEP_LOW`.
2. **`List<StageEquipmentProp>` (7 Props):** Existing `MOBILITY_BALL` + `DUMBBELLS`, plus 5 pure-Compose prop renderers:
   - `RESISTANCE_BAND` (stretching elastic line/loop with optional `wrapAtMidfoot` split-instep wrap)
   - `FOAM_ROLLER` (horizontal, lengthwise, vertical, or `drawBetweenLimbs` foreground/between-limb layering)
   - `TOWEL_OR_STRAP` (held strap, folded towel, or `isRolled` end-on spiral rolled towel)
   - `STEP_OR_STAIRS` (raised platform for step-downs, calf drops, heel raises)
   - `DOWEL_OR_CANE` (straight calm-sage bar for shoulder flexion/ER & spine-neutral hip hinge)

### 4.2 Frontal Full-Body 2-Pose Rig
Adds a clean coronal/front-facing `FrontalBodyPose` (16 core joints: `head`, `neckBase`, L/R `shoulder`, `elbow`, `wrist`, `hip`, `knee`, `ankle`, `foot` + 2 optional hand tips `leftHand`/`rightHand`, plus subtle `headTurnOffset` cue, optional `isTopDownChildsPose`, and `splitHelpingForearmInFront`) evaluated by the same `restPose ↔ peakPose` polar/closed-chain math.
- **Unlocks:** Wall Angels, Band Pull-Aparts, Banded Shoulder ER/IR, Doorway Pec Stretch, Upper Trap/Scalene Neck Stretches, Side-Lying Hip Abduction, Hip Hitch, Copenhagen Adductor, Lateral Band Walks, Anterior Step-Downs, Standing Balance, and full-body Elbow/Wrist stretches.
- **Variation Pose Reuse:** Variations inside the same Movement Family reuse shared base postures via `.copy(...)` helpers so authoring ~200 exercises stays fast and consistent.

---

## 5. Modular Localization & `/create-exercise` v2

- **Modular EN/ES Copy:** Organize exercise copy cleanly per `BodyArea` (e.g., modular resource files or structured localized copy tables validated by `LocalizationParityTest` with zero escaped apostrophes and TTS-safe spoken units) so ~200 exercises (~1,400+ localized strings per language) stay easy to maintain.
- **Upgraded `.agents/skills/create-exercise/SKILL.md` (v2):** Updated directly inside `Scale-04` to document Movement Families, 8 `BodyArea` values, 10 `ExerciseEquipment` items, composable surfaces/props, the Frontal 2-pose rig, and modular EN/ES localization — then used as the mandatory authoring workflow for Catalog Batches 1–3 (`Scale-05`–`Scale-07`).

---

## 6. Deferred to Future Versions (V1.1+ Backlog)
Intentionally excluded from this lean scaling phase to keep delivery fast and focused:
- Close-up **Hand / Wrist / Fingers** rig & multi-keyframe finger tendon glides
- **TMJ / Jaw** (Rocabado 6×6) & **Vestibular** eye-tracking (VOR) rigs
- **Foot-Zoom / Toe Yoga** & **Pelvic Floor** breath-pacer player modes
- Toggleable **load/support modifier chips** (`+ Mini-Band`, `+ Ankle Weight`, `Eyes Closed`) on `RoutineExercise`
- Optional user-facing external video / reference links
