# Recoveroo — Product & Multi-Module System Architecture

> [!IMPORTANT]
> **Recoveroo** (`com.jhonnyb.recoveroo`) is a calm, local-first, cross-platform (**Android & iOS**) guided recovery exercise player for **any practitioner-prescribed plan** (physiotherapy, chiropractic, osteopathy, athletic therapy, sports rehabilitation, kinesiology) — built with **Kotlin Multiplatform** and **Compose Multiplatform**.

---

## 1. Product Philosophy & Safety Boundaries

### Core User Loop
`Pick exercises (single tap, sensible defaults)` → `Press Start Session` → `Hands-free looping video + automatic repetition pacer + 8–15s "Up Next" breaks` → `5-second pain and feeling check-in` → `Track consistency and recovery over time`

### Playback & Simplicity Rules
- **Simplicity by Default, Editable When Needed:** Curated exercises ship with sensible defaults (`defaultMode`, `defaultRepetitions`, `defaultSets`, `defaultHoldSeconds`, `defaultRepetitionPaceSeconds`). Adding an exercise takes a single tap in the visual catalog picker (which supports inline single-active motion previews, `BodyArea` + `Selected (N)` filters, and offline tokenized/synonym/equipment/typo-tolerant search via `ExerciseCatalogSearchEngine`); selecting `Customize` edits repetitions, sets, hold duration, variations, or practitioner notes.
- **Hands-Free Automatic Pacing:** Repetition-based exercises pace smoothly alongside the looping video and advance automatically into the break when finished, while always allowing manual **Pause**, **Previous**, or **Next**.
- **Bilateral (`isBilateral`) Exercises:** Automatically run **Left Side → 3-second "Switch sides" transition → Right Side**.
- **Non-Prescription Safety Model:** Recoveroo never prescribes exercises or diagnoses injuries. First-launch onboarding (`00 · Welcome`), the persistent information dialog on `Today`, library picker reminders, and high-pain (`4–5`) check-in banners remind users to follow their clinician's plan and stop on sharp or worsening pain.

---

## 2. Design System Tokens (`AppPalette.kt`)

Recoveroo supports **4 user-selectable color themes** (`MEADOW` default, `TERRACOTTA`, `COASTAL`, `LAVENDER`) across **Fresh Meadow Light** and **Soft Dusk Dark** (lifted charcoal-slate canvas, crisp flat architectural cards, zero drop-shadow clutter):

| Token | Fresh Meadow (Light) | Soft Dusk (Dark) | Usage |
| :--- | :--- | :--- | :--- |
| `canvas` | `#F5F6F2` | `#2D353C` | Screen canvas |
| `surface` | `#FFFFFF` | `#3C464F` | Flat architectural cards (`26.dp` radius), dock, side rail |
| `surfaceVariant` | `#ECEEE7` | `#303941` | Recessed inner wells, exercise preview stages, chips |
| `border` | `#DCE2D8` | `#4E5A65` | Crisp `1.5.dp` flat card & control outlines (`0.dp` shadow) |
| `primaryBright / primary / primaryDeep` | `#278C61 / #1F7550 / #155539` | `#2A9668 / #217E56 / #15563A` | Tactile primary pill gradient + `3–3.5.dp` bottom lip |
| `primarySoft` | `#DCF2E7` | `#274E42` | Tinted crests, active nav slot, tonal secondary pills |
| `accentText` | `#1A6B48` | `#91EEC4` | High-contrast tinted text on `primarySoft` |
| `secondary` | `#C8603C` | `#F09373` | Active target limb/muscle highlight & quiet destructive cues |
| `textPrimary / textMuted` | `#141A17 / #424E48` | `#FFFFFF / #DCE4E9` | Floor-readable primary text & secondary metadata (`>= 14.sp`) |

- **Typography:** Bundled **Nunito** (`400`, `500`, `600`, `700`, `800`, `900`) with tabular numerals (`tnum`) and a strict `>= 14.sp` legibility floor.
- **Shapes:** `24–26.dp` cards and modal sheets (`22.dp` compact landscape), `999.dp` tactile gradient action pills, `14–20.dp` recessed stage/exercise wells, `24.dp` floating capsule dock / `76.dp` side rail.
- **Mascot & Pure-Compose Exercise Engine:** Shared procedural companion **Roo** (`CompanionFigure`) across distinct top-level tab worlds (`Today` = Living Sky, `Routines` = Sunlit Studio, `Progress` = Botanical Courtyard Ribbon), paired with calm Roo-free utility modal sheets (`RoutineEditor`, `ExerciseLibraryPicker`) and a zero-allocation pure-Compose 2-pose kinematic exercise renderer (`ExerciseAnimationStage`, Profile 16-joint & Frontal 18-joint rigs).

---

## 3. Multi-Module Architecture & Model-View-Intent Data Flow

```mermaid
flowchart TD
    ANDROID[":androidApp"] --> APP[":composeApp (Compose UI + Model-View-Intent ViewModels + Navigation + Platform)"]
    IOS["iosApp (Xcode)"] --> APP
    APP --> DOMAIN[":domain (Pure Kotlin Deeply-Immutable Models, Contracts, Use Cases)"]
    APP --> DATA[":data (Repository Implementations, Room, DataStore, Seed Catalog)"]
    DATA --> DOMAIN
```

### Model-View-Intent Unidirectional Data Flow (`:composeApp` `presentation/`)

```mermaid
flowchart LR
    SCREEN["Stateless Decomposed Screen"] -- "onIntent(Intent)" --> VIEWMODEL["Model-View-Intent ViewModel"]
    VIEWMODEL -- "StateFlow&lt;State&gt;" --> SCREEN
    VIEWMODEL -- "Flow&lt;Effect&gt; (One-Off Events)" --> HOST["Route / Navigation Collector"]
    VIEWMODEL --> DOMAIN[":domain Use Cases & Contracts"]
```

### Modules & Responsibilities
- **`:domain`** — Pure Kotlin deeply-immutable models (`RoutineOverview`, `ExerciseSummary`), repository contracts (`OnboardingPreferencesRepository`), use cases, and service contracts (`AudioCueService`, `MediaAssetLocator`). Stabilized across modules via `compose_stability.conf`.
- **`:data`** — Repository implementations backed by local storage (Room, DataStore Preferences, bundled JSON catalog).
- **`:composeApp`** — Hosts `presentation/` (`State` + `Intent` + `Effect` contracts and `ViewModel`s), `navigation/`, `platform/` (`expect`/`actual` native bridges), `dependencyinjection/` (Koin modules), and decomposed `ui/` (`theme/`, `components/`, `dialogs/`, `screens/`).
- **`:androidApp` & `iosApp/`** — Thin native application shells hosting `RecoverooRoot`.

---

## 4. Domain Persistence Schema & Session State Machine

```mermaid
erDiagram
    EXERCISE ||--o{ ROUTINE_EXERCISE : "included in"
    ROUTINE ||--o{ ROUTINE_EXERCISE : "contains"
    ROUTINE ||--o{ SESSION_LOG : "tracked by"
    SESSION_LOG ||--o{ SESSION_EXERCISE_LOG : "records"
    EXERCISE ||--o{ SESSION_EXERCISE_LOG : "logged as"

    EXERCISE {
        string id
        string name
        string bodyArea
        string mediaKey
        string audioCueKey
        boolean isBilateral
        string defaultMode
        int defaultRepetitions
        int defaultSets
        int defaultHoldSeconds
        float defaultRepetitionPaceSeconds
        string cuesJson
        string familyId
        string variantLabel "nullable"
        boolean isDefaultFamilyVariant
        string requiredEquipmentJson
    }

    ROUTINE {
        string id
        string name
        int dailyTargetCount
        int breakDurationSeconds
        long createdAtEpochMilliseconds
        boolean isArchived
    }

    ROUTINE_EXERCISE {
        string id
        string routineId
        string exerciseId
        int orderIndex
        string mode
        int targetRepetitions
        int holdSeconds
        int sets
        string practitionerNote "nullable"
    }

    SESSION_LOG {
        string id
        string routineId
        long startedAtEpochMilliseconds
        long completedAtEpochMilliseconds
        int totalDurationSeconds
        int completedExercises
        int totalExercises
        int painScore "nullable (1-5)"
        string feelingTag "nullable"
        string notes "nullable"
    }

    SESSION_EXERCISE_LOG {
        string id
        string sessionLogId
        string exerciseId
        int completedSets
        int completedRepetitionsOrSeconds
        boolean skipped
    }
```

### Guided Player State Machine

```mermaid
stateDiagram-v2
    [*] --> ReadyCountdown: Start Session (3s get ready)
    ReadyCountdown --> PlayingExercise: Timer reaches 0
    PlayingExercise --> Paused: Tap Pause
    Paused --> PlayingExercise: Tap Resume
    PlayingExercise --> InfoSheetOpen: Tap Info (auto-pauses)
    InfoSheetOpen --> PlayingExercise: Dismiss Info
    PlayingExercise --> SwitchSides: Bilateral Left done (3s cue)
    SwitchSides --> PlayingExercise: Start Right side
    PlayingExercise --> BreakTransition: Exercise done or Skip (more remaining)
    BreakTransition --> PlayingExercise: 8-15s break ends or Skip Break (speaks movement form cue)
    PlayingExercise --> SessionComplete: Last exercise done
    SessionComplete --> CheckInSaved: Save feedback on the logged session
    SessionComplete --> [*]: Dismiss Check-In with system Back and keep the session log
    CheckInSaved --> [*]
```
