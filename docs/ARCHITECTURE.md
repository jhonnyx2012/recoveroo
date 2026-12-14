# Recoveroo — Product & Multi-Module System Architecture

> [!IMPORTANT]
> **Recoveroo** (`com.jhonnyb.recoveroo`) is a calm, local-first, cross-platform (**Android & iOS**) guided recovery exercise player for **any practitioner-prescribed plan** (physiotherapy, chiropractic, osteopathy, athletic therapy, sports rehabilitation, kinesiology) — built with **Kotlin Multiplatform** and **Compose Multiplatform**.

---

## 1. Product Philosophy & Safety Boundaries

### Core User Loop
`Pick exercises (single tap, sensible defaults)` → `Press Start Session` → `Hands-free looping video + automatic repetition pacer + 5–10s "Up Next" breaks` → `5-second pain and feeling check-in` → `Track consistency and recovery over time`

### Playback & Simplicity Rules
- **Simplicity by Default, Editable When Needed:** Curated exercises ship with sensible defaults (`defaultMode`, `defaultRepetitions`, `defaultSets`, `defaultHoldSeconds`, `defaultRepetitionPaceSeconds`). Adding an exercise takes a single tap; selecting an exercise customizes repetitions, sets, hold duration, or practitioner notes.
- **Hands-Free Automatic Pacing:** Repetition-based exercises pace smoothly alongside the looping video and advance automatically into the break when finished, while always allowing manual **Pause**, **Previous**, or **Next**.
- **Bilateral (`isBilateral`) Exercises:** Automatically run **Left Side → 3-second "Switch sides" transition → Right Side**.
- **Non-Prescription Safety Model:** Recoveroo never prescribes exercises or diagnoses injuries. First-launch onboarding (`00 · Welcome`), the persistent information dialog on `Today`, library picker reminders, and high-pain (`4–5`) check-in banners remind users to follow their clinician's plan and stop on sharp or worsening pain.

---

## 2. Design System Tokens

| Token | Warm Earth (Light Mode) | Soft Stone D3 (Dark Mode) | Usage |
| :--- | :--- | :--- | :--- |
| `canvas` (`background`) | `#F7F5F0` *(Warm Linen)* | `#212624` *(Soft Stone)* | Screen canvas |
| `surface` | `#EFECE4` *(Soft Sand)* | `#313835` *(Lifted Moss Stone)* | Routine cards, sheets, inputs |
| `surfaceVariant` | `#E6E1D6` *(Stone Sand)* | `#3E4541` *(Elevated Stone)* | Video player stage, chips |
| `border` (`outline`) | `#DBD5C9` *(Warm Border)* | `#4D5752` *(Stone Border)* | Card and input borders |
| `primary` | `#5B7B6A` *(Calm Sage)* | `#96C2B0` *(Calm Mint)* | Primary action buttons, active navigation pill |
| `onPrimary` | `#FFFFFF` | `#18221D` | Text and icons on primary buttons |
| `secondary` | `#C87D55` *(Warm Terracotta)* | `#E0A26E` *(Soft Terracotta)* | Streaks, active limb, daily badge |
| `textPrimary` (`onBackground`) | `#232524` *(Deep Charcoal)* | `#F5F4F0` *(Warm Off-White)* | Primary floor-readable text |
| `textMuted` (`onSurfaceVariant`) | `#585D5A` | `#B6BCB8` | Captions, metadata, secondary labels |

- **Typography:** Bundled **Nunito** (`400`, `500`, `600`, `700`) with tabular numerals (`tnum`).
- **Shapes:** `18.dp` modals and sheets, `14.dp` cards / primary buttons / active navigation pill, `12.dp` inner rows and inputs, `9.dp` badges and chips.
- **Mascot & Placeholders:** Pure 2B Minimal Gentle Bunny (`Welcome`, `TodayCompanion`, `Celebration`; Dark Mode `#F2EEE6` fill + `#648977` sage border). Placeholder exercise figures use calm neutral gray (`#94989B` Light / `#D0D4D6` Dark) with terracotta active limbs.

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
    BreakTransition --> PlayingExercise: 5-10s ends or Skip Break
    PlayingExercise --> SessionComplete: Last exercise done
    SessionComplete --> CheckInSaved: Save feedback on the logged session
    SessionComplete --> [*]: Dismiss Check-In with system Back and keep the session log
    CheckInSaved --> [*]
```
