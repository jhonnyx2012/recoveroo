---
name: redesign-screen
description: >-
  End-to-end guide for redesigning Recoveroo screens with our locked Fresh
  Meadow Light / Soft Dusk Dark design system, reusable Compose components,
  adaptive min/max-width rules, >=14sp legibility floor, lightweight
  phase-deferred animation budget, HTML/SVG prototyping gate, Android Studio
  Compose Preview verification, and EN/ES localization parity. Use whenever
  prototyping or implementing a screen UI/UX revamp in Recoveroo.
---

# Redesign Screen — Recoveroo UI/UX System & Refactoring Skill

Use this skill whenever designing, prototyping, or refactoring any screen in Recoveroo so every screen shares one cohesive visual language, maximizes Compose component reuse with minimal architectural churn, stays featherweight on Android and Apple Silicon iOS, and passes all architecture/localization guards.

> **Living Reference Implementation:** Inspect `TodayHomeScreen.kt`, `TodayDioramaHeader.kt`, `RoutinesScreen.kt`, `RoutinesPracticeHeader.kt`, `PracticeStudioPalette.kt`, `ProgressScreen.kt`, `ProgressCourtyardHeader.kt`, `ProgressConsistencyCard.kt`, `ProgressPainAndFeelCard.kt`, `ProgressEmptyCard.kt`, `ProgressFlexRooDrawHelpers.kt`, `RoutineSummaryCard.kt`, `RoutineExercisePreviewWell.kt`, `TodayRecoverySnapshotCard.kt`, `TodayEmptyStateCard.kt`, `WeeklyActivityRow.kt`, `RoutineEditorScreen.kt`, `RoutineEditorExercisesCard.kt`, `RoutineEditorReorderGrid.kt`, `RoutineEditorExerciseRow.kt`, `RoutineNameCard.kt`, `ExerciseLibraryPickerScreen.kt`, `ExercisePickerCard.kt`, `ExercisePickerFilterBar.kt`, `ExercisePreviewStageWell.kt`, `EditExerciseBottomSheet.kt`, `EditExercisePreviewCard.kt`, `EditExerciseDosageCard.kt`, and `ExerciseVariationChipRow.kt` as the canonical shipped reference for this design system.

---

## 1. Visual Identity & Hard Guardrails

* **Brand Feeling:** Warm, tactile, game-inspired physical-therapy recovery companion — crisp flat architectural surfaces, soft nature-inspired tint accents, expressive micro-life, zero visual clutter, and **never** a Duolingo clone (no aggressive red streak pressure, no noisy cartoon gamification).
* **Canonical Product Vocabulary, Copy Tone & Focused Scope:**
  * Always call user programs **routines** (never mix "plans" and "routines" for the same concept), and never hardcode catalog counts (e.g., `"50 exercises"`) into copy because the library evolves.
  * **Natural, Direct Copy (Avoid Overusing "Calm"):** Keep copy warm, clear, and straightforward (`"Every session counts"`, `"Lower is better"`, `"1–2 Low"`) — do **not** attach the word `"calm"` to every subtitle, legend, or empty-state message.
  * **Faithful to Real Domain Rules (Zero Invented Mechanics):** Never invent untracked gamification mechanics (such as arbitrary milestone bars) during a UI revamp, and represent check-in rules accurately (**pain rating is required**, while **body feeling** `Good` / `Manageable` / `Stiff` is **optional**).
  * **Zero Redundant Metrics, Zero Redundant Copy & Zero Filler Icons:** Never repeat the same stat (such as `Current streak`, exercise count, or estimated duration) across a header, section heading, and footer on the same screen, and never add pointless filler icons (like checkmarks on already-completed session history rows) — surface real, clearly labeled data (e.g., semantic `Pain 2/5` pill, never cramped stacked `2 /5` boxes). Keep action labels concise and non-redundant with the screen title (e.g. `Save` / `Guardar` inside `Edit Routine` / `Editar rutina`, not `Guardar rutina`), and show full destructive labels (`Delete` / `Eliminar`) whenever horizontal space permits (icon-only strictly on compact phones).
  * Keep each tab faithful to its single purpose — e.g., `Routines` is strictly for creating, customizing, and launching routines (do **not** duplicate daily completion counts, streaks, or progress telemetry from `Today` or `Progress`).
  * **Distinct Tab Header Worlds vs. Calm Utility Modal Sheets:** Keep headers across top-level tabs cohesive in curved bottom arch (`20–22.dp` standard / `14.dp` compact landscape), tight curve-to-content clearance (`20–28.dp` / `16–22.dp` compact landscape), and smooth scroll-collapse (`216–282.dp → 64.dp`, compact landscape `126–138.dp → 52.dp`), while giving each tab its **own distinct visual world** instead of repeating sky/mountains everywhere (`Today` = Living Sky, `Routines` = Sunlit Studio, `Progress` = Botanical Courtyard Ribbon with tighter vertical framing and zero sky/mountains). Conversely, **utility/editor & catalog modal sheets** (`RoutineEditor`, `ExerciseLibraryPicker`, forms) must skip Roo and decorative headers completely: use a calm pinned top bar (`RecoverooSheetCloseButton`, title, concise non-redundant `maxLines = 2` phone-safe subtitle, and shared `RecoverooTopBarPrimaryPill` top-bar `Save` / `Done (N)` actions), keep search/filter bars pinned below the top bar when browsing large catalogs, and omit space-wasting bottom footer bars so tablets immediately display multiple rows of content.
* **Typography (`AppTypography.kt`):**
  * Bundled official Google Fonts **Nunito**: `Regular 400`, `Medium 500`, `SemiBold 600`, `Bold 700`, `ExtraBold 800`, and `Black 900` (`nunito_black.ttf`, verified `OS/2 usWeightClass = 900`).
  * Use **`FontWeight.Black` (900)** intentionally for hero display greetings/titles (`27–32.sp`) so Android Skia grayscale rendering matches Chrome's chunky display feel; use **`FontWeight.ExtraBold` (800)** for hero subtitles, card headings, duration crests, and primary buttons; use tabular numerals (`fontFeatureSettings = "tnum"`) on durations, counts, streaks, and chart metrics.
  * **Strict `≥ 14.sp` Minimum Label Rule:** Routine/card titles use `20–21.sp`, primary list rows use `15–16.sp`, and **all labels, chips, metadata, secondary subtitles, disclaimers, weekday letters (tablet), and chart axis labels (tablet) must be `≥ 14.sp`**. Never blindly transcribe `10px`/`11px`/`12px` from CSS prototypes into Compose `sp` — they read far too small on tablets. The *only* allowed exceptions below `14.sp` are ultra-tight compact phone (`360.dp`) sparkline axis ticks (`13.sp`) or compact phone landscape (`height < 420.dp`) labels (`12–13.sp`) where `14.sp` would physically clip.
* **Guided Session Player Off-Limits:** Never redesign or alter `GuidedSessionPlayerScreen` layout/overlays/controls unless explicitly requested; it automatically inherits updated `AppPalette` colors cleanly.
* **One Screen at a Time:** Always prototype, lock, and verify one screen completely before moving to the next. Never make major UX/architectural decisions without asking the user first.

---

## 2. Locked Color System & 4-Theme Contract (`AppPalette.kt`)

Always read colors from `LocalAppPalette.current` (never hardcode hexes in screens). `AppColorTheme` supports `MEADOW` (default), `TERRACOTTA`, `COASTAL`, and `LAVENDER` across **Light** and **Soft Dusk Dark** (lifted charcoal-slate canvas, crisp cards, pure white primary text — never pitch-black OLED void).

### Fresh Meadow Default Tokens
| Token | Light (`Fresh Meadow`) | Dark (`Soft Dusk`) | Usage |
| --- | --- | --- | --- |
| `canvas` | `#F5F6F2` | `#2D353C` | Screen background |
| `surface` | `#FFFFFF` | `#3C464F` | Cards, dock, side rail, icon badges |
| `surfaceVariant` (well) | `#ECEEE7` | `#303941` | Recessed inner exercise lists, chips, chart wells |
| `border` | `#DCE2D8` | `#4E5A65` | Crisp `1.5.dp` flat card & button outline (`0.dp` shadow) |
| `plaqueEdge` | `#D2D9CC` | `#22292F` | Navigation dock/rail `2.dp` edge & `4.dp` lip |
| `primaryBright / primary / primaryDeep` | `#278C61 / #1F7550 / #155539` | `#2A9668 / #217E56 / #15563A` | Tactile CTA gradient (`Bright → Primary`) + `3.dp` `Deep` lip, completed states |
| `primarySoft` | `#DCF2E7` | `#274E42` | Tinted banners, active nav slot, duration crests, streak cushion, tonal secondary buttons (`Edit`) |
| `secondaryPillBorder / secondaryPillLip` | `#611F7550 / #A8D4BE` | `#6B91EEC4 / #17332A` | Actionable tonal pill border (`1.5.dp`) & tactile lip (`3.5.dp`) so secondary actions (`Edit`) clearly look tappable |
| `accentText` | `#1A6B48` | `#91EEC4` | Tinted text on `primarySoft` (Dark streak cushion uses `#FFFFFF` via `cushionText`) |
| `gold` | `#C68A18` | `#FAD87A` | Celebratory stars & streak highlights |
| `textPrimary / textMuted / textHint` | `#141A17 / #424E48 / #69756E` | `#FFFFFF / #DCE4E9 / #A8B5BE` | Typographic hierarchy |

### Semantic Pain Scale (1–5)
* `1` Very comfortable / calm green → `2` Mild sage-teal → `3` Moderate warm amber → `4` Elevated coral-orange → `5` High terracotta-red (`palette.painColorForScore(score)`). Always pair color with numeric labels (`1–5`) for accessibility.

---

## 3. Reusability-First Component Architecture (Minimal Churn Rule)

**Core Rule:** Prefer **replacing or extending existing shared composables in-place** over creating one-off widgets or duplicating headers/cards per state. Do **not** touch `:data`, Room, DataStore, DI, or Navigation unless a screen genuinely requires a small domain/UI-state field (and confirm any non-UI delta first).

### Shipped Shared Primitive Inventory (`composeApp/.../ui/`)
1. **`RecoverooSurfacePrimitives.kt` (`RecoverooSurfaceCard`):** Solid `surface` container, `26.dp` corner radius (`22.dp` compact landscape), `1.5.dp` solid `border`, `0.dp` shadow elevation. Supports optional `primarySoft` tinted header band (separated by `1.dp` `border`) for calm empty states and featured blocks.
2. **`RecoverooActionButtons.kt` (`RecoverooActionPillButton`, `RecoverooSecondaryPillButton`, `RecoverooTopBarPrimaryPill`, `RecoverooSafetyInfoButton`):** Full-width tactile pill (`999.dp` radius), vertical gradient `primaryBright → primary`, `3.5.dp` `primaryDeep` bottom lip, white `36.dp` circular icon disc **pinned at the start** (`ActionPillIcon.PLAY` / `PLUS` / `CHECK` / `ARROW_FORWARD` — use `ARROW_FORWARD` for tab navigation like `Go to Today`, not `PLAY`) with centered text, compact `44.dp` `RecoverooTopBarPrimaryPill` for pinned modal top bars (`Save`, `Done (N)`), plus calm tonal secondary pill and `32.dp` `(i)` safety button.
3. **`MainNavigationScaffold.kt`, `AppBottomNavigationBar.kt`, `AppNavigationRail.kt`:**
   * **Portrait Phone:** Floating Crafted 4-Slot Capsule Dock (`24.dp` radius, `2.dp` `plaqueEdge`, `4.dp` bottom lip, `primarySoft` active slot, `maxWidth = 410.dp`) above subtle canvas gradient fade.
   * **Landscape / Medium / Tablet:** Dock-Matched Top-Aligned Side Rail (`76.dp` tablet/foldable, `72.dp` compact phone landscape, `2.dp` `plaqueEdge` right border, **no logo**, **no rounded outer screen frame**).
4. **`AdaptiveWindowLayout.kt` (`LocalAdaptiveWindowLayout`, `WindowWidthTier`):** Provides `COMPACT` (`< 600.dp`), `MEDIUM` (`600–839.dp`), `EXPANDED` (`≥ 840.dp`), `isCompactHeight` (`< 420.dp`), `horizontalScreenPadding`, and `contentPaneSupportsTwoColumns` (`contentPaneWidth >= 680.dp`).
5. **`WeeklyActivityRow.kt`:** 5-state (`COMPLETED`, `MISSED`, `TODAY_READY` with pulsing dot, `TODAY_DONE`, `UPCOMING`) squircles (`35.dp` phone / `42.dp` tablet / `30.dp` compact landscape). Supports live-measured quadratic Bézier curve alignment via `arcDepth` + `archContainerWidthPx` (`0.dp` flat on Progress).
6. **`TodayRecoverySnapshotCard.kt` (`PainTrendSparkline`):** Reusable zero-allocation `Canvas` sparkline over a 7-day rolling window (`dailyPainSlots`), semantic pain 1–5 dots, rest-day gap ticks, and zero-session / 1-session empty-continuity helper copy.
7. **`CompanionFigure.kt` + `CompanionDrawHelpers.kt` + `DioramaHeroRooDrawHelpers.kt` + `PracticeStretchRooDrawHelpers.kt` + `PracticeStretchMotion.kt` + `ProgressFlexRooDrawHelpers.kt` + `ProgressFlexMotion.kt` (Roo):** Shared mascot composable (`DioramaHero`, `PracticeStretch`, `ProgressFlex`, etc.) sharing `drawHeadGeometry(...)` for identical facial/ear proportions across screens, consistent hero scale across top-level tabs, arms anchored *inside* the torso silhouette (drawn behind the torso with smooth cubic-Bézier resting curves so arms never detach or form pointy elbows at rest), torso-clipped collar (`clipPath(paths.torso)`), C1-continuous procedural motion loops, and `animate: Boolean` pause hook.
8. **`TodayDioramaHeader.kt` + `LivingSkyDrawHelpers.kt`, `RoutinesPracticeHeader.kt` + `PracticeStudioDrawHelpers.kt` + `PracticeStudioPalette.kt`, & `ProgressCourtyardHeader.kt`:** Reference single-header reuse patterns handling Populated, Zero-Data, and Empty states via props (`collapseProgressProvider`, action visibility) — **never** fork a separate empty-state header, and always support smooth scroll-collapse across **all 4 form factors including Compact Landscape**.
9. **`RoutineSummaryCard.kt` + `RoutineExercisePreviewWell.kt` & `RoutineEquipmentRow.kt`:** Shared routine summary card (`RoutineOverview.MAXIMUM_VISIBLE_EXERCISES = 3` + smooth `AnimatedVisibility` inline `Show N more` / `Show less` toggle with rotating vector chevron, duration crest, equipment chips, tactile Play/Repeat CTA, plus optional `onEditRoutine` management mode with tactile tonal `Edit` pill, whole-card tap-to-edit, and 0-move draft hint).
10. **`TodayEmptyStateCard.kt` & `ProgressEmptyCard.kt`:** Shared **Soft Tinted Crest Card** pattern (`primarySoft` header band + custom vector badge + reassuring copy + `FlowRow` feature cue chips + `RecoverooActionPillButton`).
11. **`ProgressConsistencyCard.kt` & `ProgressPainAndFeelCard.kt`:** Shared progress overview widgets (`Recovery rhythm` stat tiles + recessed `WeeklyActivityRow` well; 14-day zero-allocation `Canvas` pain sparkline + `How your body felt` proportional bar + `ProgressSessionCard` with right-aligned semantic `Pain X/5` pill).
12. **`RecoverooConfirmationDialog.kt`, `RecoverooSheetCloseButton` (`RecoverooStandardLayout.kt`), `RecoverooTrashIcon` (`RoutineEditorExerciseRow.kt`), `ExercisePreviewTiming.kt`, `ExercisePreviewStageWell.kt`, & `RecoverooModalBottomSheet.kt` (`LocalSheetTopBarDragModifier`):** Shared confirmation dialog (reused for Delete Routine, Remove Exercise, and Discard Unsaved Changes in both Routine Editor and Exercise Picker), `48.dp`-target circular sheet close button, shared trash vector icon, unified exercise preview timing (`STATIC_EXERCISE_PREVIEW_PROGRESS` + `exercisePreviewTiming`), shared single-active lifecycle-gated `ExercisePreviewStageWell` (`ExerciseAnimationStage` + `Playing` badge + Play/Pause disc button), and release-gated top-bar-only sheet drag (`allowContentScrollDismiss = false` + `canDismiss` + `onHandleDismissBlocked`).
13. **`RoutineSetupCard` (`RoutineNameCard.kt`), `RoutineEditorExercisesCard.kt`, `RoutineEditorReorderGrid.kt`, `RoutineEditorExerciseCard` (`RoutineEditorExerciseRow.kt`), `ExercisePickerCard.kt`, & `ExercisePickerFilterBar.kt`:** Reusable routine editor and catalog picker building blocks sharing an adaptive 4/3/2/1-column visual exercise grid (`resolveRoutineEditorGridColumns`: `≥ 920.dp` → 4, `≥ 680.dp` → 3, `≥ 460.dp` → 2, `< 460.dp` → 1), single-active Play/Pause `ExercisePreviewStageWell` previews, prominent primary-gradient `+ Add` pill, pinned catalog search + Body Area + `✓ Selected (N)` filter bar, direct card delete with confirmation, and drop-only spring-animated drag-to-reorder with edge auto-scroll.
14. **`EditExerciseBottomSheet.kt`, `EditExercisePreviewCard.kt`, `EditExerciseDosageCard.kt`, & `ExerciseVariationChipRow.kt`:** Unified pinned-top-bar exercise detail/editor sheet (`×`, `FontWeight.Black` title, subtitle, quiet `Remove`, primary `Save`/`Add`, `allowContentScrollDismiss = false` + `LocalSheetTopBarDragModifier`, tablet 2-column split), featuring a live lifecycle-gated preview stage with Play/Pause + opt-in MVI Voice Cue preview toggle, a `derivedStateOf`-driven 3-step live Phase Flow strip (`1. Extend → 2. Hold → 3. Return`), visual mini-pose variant tiles (`STATIC_EXERCISE_PREVIEW_PROGRESS`), a grouped 2-up tactile Dosage card with live prescription summary pill, recessed Practitioner Note card, and 3-part `How to do it` guidance (`Starting position` · `The movement` · `Breathing`).

---

## 4. Adaptive Layout, Centering & Empty-State Rules

1. **Card Width & Multi-Column Threshold (`AdaptiveWindowLayout`):**
   * Enforce **`minWidth = 320.dp`** per card — never squish two narrow cards side-by-side on phones or compact phone landscape.
   * Switch to a **2-column grid** only when the available content pane (excluding side rail) is **`>= 680.dp`** (`contentPaneSupportsTwoColumns`). Always align 2-column rows to **`Alignment.Top`** (`align-items: start`) — never stretch a shorter left/right card vertically to match a taller neighbor (which creates awkward empty internal gaps). Pair odd trailing cards with companion summary cards (e.g., 1 routine + pain trend) so tablets never leave awkward empty right halves.
   * For growing history lists (such as `Recent sessions`), keep initial rendering fast by showing a compact initial slice (e.g., **last 3**) and paging in-place in **batches of 10** (`Load 10 more` / `Show less`) without jumping scroll.
   * Constrain single-column cards to a centered readable `maxWidth` (`440.dp–480.dp`).
   * **Tablet Modal Sheet Proportions:** Never size a tablet modal sheet so its side gap equals the `76.dp` navigation rail (e.g., `0.88f` on `1280.dp`). Use `MODAL_SHEET_WIDTH_FRACTION = 0.94f` (`maxWidth = 1360.dp`, overlapping half the rail symmetrically) and `modalSheetHeightFraction = 0.95f` on tablets (`0.94f` phones/foldables) so multi-row modal workspaces maximize usable space.
   * **Scrollable Editor & Picker Sheet Dismissal & Unsaved Guards:** For scrollable workspace/picker modal sheets (`RoutineEditorScreen`, `ExerciseLibraryPickerScreen`), set `allowContentScrollDismiss = false` on `RecoverooModalBottomSheet` and attach `LocalSheetTopBarDragModifier.current` to the sheet's top bar so dragging down works **strictly from the top bar + handle** (never accidentally from scrolling body content — on **both** Android and iOS, even when `useReleaseGatedBottomSheetDrag` is `false` on Android!). Track unsaved changes via a **baseline snapshot comparison** (auto-clearing if edits/selections are reverted to initial state), silently block outside-tap dismissal while dirty, confirm destructive item removals via `RecoverooConfirmationDialog`, and trigger the discard dialog on `×`, System Back, or top-bar drag-down.
2. **Compact Landscape Safety (`height < 420.dp`):**
   * Every screen in `ui/screens/` **must** remain vertically scrollable (`LazyColumn`, `verticalScroll`, or `ResponsiveScrollableColumn` — enforced by `:composeApp:verifyUiArchitecture`).
   * Shrink tall decorative headers in compact landscape (e.g., `148.dp` / `122.dp` collapsing to `52.dp`) so primary content and CTAs stay immediately reachable.
   * Respect `WindowInsets.safeDrawing` (including horizontal cutout insets in landscape).
3. **Standardized Empty & Zero-Data States:**
   * **Full Empty State (no routines/logs yet):** Keep the screen's signature header intact (reusing the same header component, lowering/simplifying decorative chrome cleanly), hide irrelevant progress chrome (weekly strip, bottom disclaimer), and **center the Soft Tinted Crest Card both vertically and horizontally** in the remaining blank space inside a scrollable container (`BoxWithConstraints` + `heightIn(min = availableBlankHeight)`).
   * **Populated Zero-Data Edge Case (e.g., routines exist, 0 sessions logged):** Never abruptly hide companion widgets (like the streak pill or pain trend card) when a user has 0 sessions — keep them visible with warm starter messaging (`"Start your streak today"`, empty chart baseline + `"Complete a session to start tracking your pain trend"`).

---

## 5. Battle-Tested HTML-to-Compose Calibration & Pitfall Checklist

Apply these hard-won lessons from shipped redesigns (`Today`, `Routines`) to avoid multi-round visual back-and-forth:

1. **Never Lump `MEDIUM` (Foldable `600–839.dp`) and `EXPANDED` (Tablet `≥ 840.dp`) Together for Hero Art:**
   * A hero illustration or mascot sized for `1280.dp` (`260×152.dp`) will collide with left-aligned header text on a `700.dp` unfolded foldable!
   * Always tier large decorative elements across `COMPACT` / `MEDIUM` / `EXPANDED` (`isExpandedTablet`) and `COMPACT_LANDSCAPE`, clamp landscape hero placement clear of edge windows/decorations in narrow split-screen widths, and **verify `≥ 12.dp` vertical OR horizontal bounding-box clearance** between header text, hero art, and trailing actions at `412.dp`, `700.dp`, `840.dp`, `1280.dp`, and `800×360.dp`.
2. **Use Live-Measured Mathematical Alignment — Never Hardcoded Ratio Arrays:**
   * Whenever child UI elements dock onto a curved or width-dependent canvas shape (e.g., `WeeklyActivityRow` half-docked on `TodayDioramaHeader`'s quadratic Bézier arch), measure the real container and child widths via `onSizeChanged` and apply the **exact same curve equation** (`-archDepthPx * u²`) to both the canvas path and the child's `graphicsLayer { translationY = ... }`.
   * When collapsing a header into a compact top bar (e.g., animated mini-Roo + title + `+ New` pill), align all elements mathematically to the exact `collapsedContent * 0.5f` vertical centerline AND size `miniSlotWidth` for the mascot's **peak motion envelope** (not its resting width) so outstretched limbs/ears never crowd the title.
3. **Keep Curves, Proportions & Props Subtle:**
   * Wide tablet panes (`1200.dp+`) dramatically amplify deep arches and oversized graphics. Keep header curves subtle (`22.dp`, `14.dp` compact landscape), keep generous curve-to-content breathing room (`28.dp` / `22.dp` landscape), keep mascot scale consistent with `Today`, and keep studio props minimal and low-contrast (muted mat, small dumbbells — never busy multi-prop clutter).
4. **Isolate Phone vs. Tablet Adjustments:**
   * When refining tablet proportions after phone is approved, gate changes strictly behind `widthTier != COMPACT` (or `isExpandedTablet` / `MEDIUM`) so verified phone layouts stay untouched. Conversely, gate compact-only tweaks (such as smaller ambient sun/moon radius `16.dp` vs `22.dp` on tablet) behind `< 600.dp`.
5. **Stress-Test Spanish (`es`) Copy, Longest Real Catalog Names, 2-Line Subtitles & Vector Icons on `360.dp` Narrow Phones:**
   * Spanish strings are typically 15–30% longer than English, and real catalog exercise titles reach 30–31 characters (*Standing Banded Hip Abduction*, *Elevación Torácica Boca Abajo*). Always populate prototypes and `@Preview`s with the **actual longest EN/ES names in the catalog** alongside wide badge combinations (*Codo y muñeca* + *3 variantes*).
   * Never pack two long text labels on one horizontal `Row` on `360.dp` phones or 4-column tablet cards — allow `maxLines = 2` on exercise card titles and utility-sheet top-bar subtitles (never clip safety/practitioner subtitles to 1 `nowrap` line beside a top-bar CTA pill!), use `FlowRow` for badges/chips, and test `locale = "es"` at `360.dp` in previews.
   * **Never embed Unicode chevrons/arrows (`▾`, `▴`, `→`, `›`) in `strings.xml` when the composable already draws a vector icon** — otherwise users see double chevrons!
6. **Smooth Vectors, Tangent-Anchored Light Beams & C1-Continuous Motion Loops:**
   * Draw organic sky/ambient elements (clouds, hills) as **single continuous cubic-Bézier paths** and draw window light beams as **one continuous polygon tangent-anchored to the window arch and sill** (never bolt a separate floor oval onto a trapezoid — they drift out of alignment across widths and Light/Dark modes).
   * Keep ambient drift cycles genuinely calm (`220s+` full cycle). For piecewise character loops (reach → hold → return → pause), ensure **C1 continuity (matching value + zero velocity at every segment boundary)** so animations never glitch or snap at peak stretch, and lock it with a dense frame-delta unit test (`PracticeStretchMotionTest`).
   * Always clip mascot collars/bands with `clipPath(paths.torso)` so bending poses never poke outside the torso silhouette.
7. **Smooth Inline Disclosures & Scroll-Position Preservation (Prototype + Compose):**
   * Every show/hide disclosure (`Show N more` / `Show less`) must animate smoothly (`AnimatedVisibility(expandVertically + fadeIn / shrinkVertically + fadeOut)` + `AnimatedContent` label fade + `graphicsLayer { rotationZ }` chevron) — never swap lists instantaneously.
   * **Never jump scroll back to the top on inline toggle!** In HTML prototypes, toggle card sections **in-place** (never call full `render()` which rebuilds the scroller and resets `scrollTop = 0`). In Compose `LazyColumn`, preserve stable row `key`s and use adaptive post-collapse `BringIntoViewRequester` (sized to actual collapsed header height + `LocalBottomBarContentPadding`) so expanding never moves scroll and collapsing only gently keeps the toggle on screen when needed.
8. **Android Studio KMP Preview & Shell Tooling Discipline:**
   * **Compose Resource Cache:** After adding new fonts (`*.ttf`) or `strings.xml` keys, always run `:androidApp:assembleDebug` *before* calling `studio_show_in_memory_compose_preview` or `studio_render_compose_preview`, or LayoutLib will fail with a missing-resource error.
   * **KMP `:composeApp` `contextFilePath` Trick:** `studio_show_in_memory_compose_preview` fails on `commonMain` files (no LayoutLib `RenderResult`) and fails on `:androidApp/MainActivity.kt` if referencing `:domain` models. Pass an existing `:composeApp/src/androidMain/...` file (e.g., `BottomSheetPlatformConfig.android.kt`) so previews compile with full access to both `:composeApp` and `:domain`.
   * **Direct Inline Visual PNGs (`dpi=72..95`):** Using `device = "spec:width=...,height=...,dpi=85"` keeps rendered PNGs under `~65KB` so Android Studio's MCP harness returns crisp PNGs **inline** alongside the XML bounds tree — letting you visually verify sunbeams, contrast, chevrons, and alignment directly instead of auditing XML blind! Still audit XML pixel bounds across all 4 form factors (`412dp`, `700dp`, `1280dp`, `800×360dp`) plus `360dp` Spanish (`locale = "es"`).
   * **Windows Shell:** Always pass `pty = false` to `studio_run_shell_command` when executing PowerShell verification scripts (`scripts/verify.ps1`).
9. **Drag-to-Reorder Grid & Zero-Flash Placement Animation Rules (Compose Multiplatform):**
   * **Reorder on Drop (`onDragEnd`), Never Mid-Drag Across Rows:** Calling `onReorder` during `onDrag` in a `Column`/`Row` grid moves the dragged item to a new `Row`, unmounting its `pointerInput` node and prematurely cancelling the active drag gesture. Keep the dragged card floating on top (`zIndex` applied to **both** the containing `Row` and the `Card`, since `zIndex` only sorts siblings within one parent!), highlight the target slot, and commit `onReorder` once on drop.
   * **Zero Scroll-Induced Fake Animations & Zero 1-Frame Flash:** Measure grid-relative card slots using `gridCoordinates.localPositionOf(cardCoordinates, Offset.Zero)` (never `boundsInRoot - gridOriginInRoot`, which lags by 1 frame during scroll!). Record old positions in a `pendingOldTopLeftById` map *only* on drop or delete (empty during normal scroll), and snap `Animatable` inside `onGloballyPositioned` using `coroutineScope.launch(start = CoroutineStart.UNDISPATCHED)` so the snap runs synchronously in Layout **before** frame 0's Draw phase (never wait `withFrameMillis`, which causes a visible 1-frame backwards flash!).
   * **Edge Auto-Scroll:** Whenever a reorderable grid sits inside a scrollable viewport, wire a frame-paced `LaunchedEffect(draggingItemId, scrollState)` edge auto-scroller (`~88.dp` top/bottom hot zones) so users can drag an item from bottom to top in a single continuous gesture.
10. **Zero Main-Thread Stalls on Sheet Open & Instant Splash Framing:**
   * **Offload Heavy Catalog Warmup:** Pre-warm heavy static catalogs (such as `ExerciseChoreographyCatalog.warmUp()`) on `Dispatchers.Default` during cold boot (`ApplicationShellViewModel`) so opening modal editors, pickers, or the player never stalls the UI thread on first composition.
   * **Single-Active Preview Playback:** In grids showing `ExerciseAnimationStage` thumbnails on every card (`ExercisePreviewStageWell`), render paused cards at `STATIC_EXERCISE_PREVIEW_PROGRESS` (zero frames ticked), animate **at most one** active preview ID (gated on `Lifecycle.State.RESUMED`), and pause inline grid playback whenever a detail sheet opens.
   * **Instant Splash Elements:** Never hide splash center content behind a delayed fade-in (`alpha = 0f → 1f`) while the bottom backdrop renders immediately at `alpha = 1f` — show all splash elements together on frame 0.
11. **Production-Grade Offline Catalog Search (`ExerciseCatalogSearchEngine.kt`):**
   * Never ship naive single-substring `.contains(query)` for user-facing catalog search. Normalize diacritics + punctuation (strip apostrophes so `"childs pose"` matches `"Child's Pose"`; convert hyphens/separators to spaces so `"cat cow"` matches `"Cat-Cow"`), split into tokens (AND matching across localized & canonical titles, variation labels, `BodyArea` clinical/everyday synonyms, and bilingual `ExerciseEquipment` keywords), rank by relevance (exact/prefix/token title > variation > metadata/synonym) with **localized** alphabetical tie-breaking, and apply bounded Damerau-Levenshtein typo tolerance (`<= 1` edit for 4–6 chars, `<= 2` edits for 7+ chars, disabled on `<= 3` chars).

---

## 6. Lightweight Performance & Animation Budget (Mandatory)

Animations should make Recoveroo feel gently alive without ever feeling heavy or draining battery:
1. **Defer High-Frequency Reads to Layout/Draw:** Pass `() -> Float` providers (`collapseProgressProvider`, `archContainerWidthPx`) and read animated `State<Float>.value` strictly inside `Canvas {}`, `Modifier.drawBehind {}`, `Modifier.graphicsLayer {}`, or `Modifier.offset {}` — never trigger Composition on scroll or animation frames.
2. **Zero Allocations in `DrawScope`:** Pre-allocate `Path`, `Stroke`, and `Brush` via `remember` (or file-level `val`) and call `path.reset()` per frame.
3. **Auto-Pause Infinite Animations:** Gate `rememberInfiniteTransition` drivers (clouds, twinkling stars, Roo idle, Today focus pulse) on visibility & lifecycle (`isActive && lifecycle.currentState.isAtLeast(RESUMED)`). When collapsed (`progress >= 0.96f`), off-screen, or backgrounded, **zero frames tick**.
4. **Zero Heavy GPU Effects:** Avoid `Modifier.blur()`, `RenderEffect`, and animated drop shadows. Use crisp solid `1.5.dp` borders (`shadowElevation = 0.dp`) and simple flat vector shapes.
5. **Stable Compose Inputs & Lazy Keys:** Annotate UI state models `@Immutable` / `@Stable`, use `derivedStateOf` for scroll thresholds, and always set `key = { it.id }` + `contentType` on `LazyColumn` / `LazyGrid` items.

---

## 7. Screen-by-Screen Redesign Workflow

Follow this exact 4-phase gate for every screen:

### Phase 1 — Inspect & Audit Existing Screen
1. Read the current screen, its `*Contract.kt`, `*ViewModel.kt`, shared components in `ui/components/`, and EN/ES `strings.xml` entries.
2. Identify what can be **reused directly** from `ui/components/` and flag any tiny non-UI delta (if any) before designing.

### Phase 2 — Interactive HTML/SVG Prototype Gate (Mandatory Before Kotlin Edits)
1. Build a self-contained HTML/SVG prototype in the conversation artifact directory using **Nunito** and crisp inline `<svg>` (never stretched `<canvas>`).
2. Include interactive controls for:
   * **Language (`EN / ES`)** so natural Spanish copy, chip wrapping, and narrow-phone fit are validated *before* writing Compose code
   * **Light & Soft Dusk Dark**
   * **All 4 Themes** (`Meadow`, `Terracotta`, `Coastal`, `Lavender`)
   * **Time of Day** (`Morning`, `Afternoon`, `Evening`) only when the header uses sky or window lighting
   * **2–3 Distinct Visual/Pose Options** whenever introducing a brand-new header scene or a new Roo animation pose
   * **Key Screen States** (Populated with realistic multi-page data, Zero-Data / No-Pain / Streak-0 edge cases, Empty)
   * **Form Factors** (Phone `390–392`, Narrow `360`, Compact Landscape `660×360`, Foldable `700×840`, Tablet `1120–1280`, with interactive scroll-collapse enabled on **all** form factors including Compact Landscape, exact shipped button geometry such as start-pinned icon discs on `RecoverooActionPillButton`, and in-place animated card expand/collapse or batch paging that preserves `scrollTop`).
   * **Mobile/iPhone Viewing & Pinch-Zoom Stability (Mandatory):** Prototypes are frequently reviewed on an iPhone/mobile WebView as well as desktop. Always place controls in a **compact sticky top bar + expandable drawer**, render sheet/screen bodies in normal block flow (`display: block`, `flex-shrink: 0` on cards — **never** `height: 100dvh; overflow: hidden;` with shrinking flex children, which causes iOS WebKit to squish cards into clipped slivers), and lock the preview frame strictly to the chosen Device pill without `window.onresize` or viewport `@media` reflow overrides so pinching to zoom in/out never changes the prototype's shape.
3. Iterate visually with the user until the screen is **explicitly locked**. Do not edit production Kotlin files before sign-off.

### Phase 3 — Incremental Compose Implementation & Android Studio Preview Verification
1. Keep every file under **700 lines** (`:composeApp:verifyUiArchitecture`), decompose top-level screens into scannable ~25–50 line outlines, extract dedicated theme/draw/motion helpers when a file approaches ~550 lines, and maintain **exactly one `@Preview` per visual file** wrapped in `AppTheme` (`.agents/rules/compose-ui.md`).
2. Add/update all visible copy and content descriptions in **both** `composeResources/values/strings.xml` and `composeResources/values-es/strings.xml` (natural phrasing, matching lengths, zero `\'`/`\"` backslash escapes, zero duplicate Unicode chevron glyphs beside vector icons).
3. Build `:androidApp:assembleDebug`, then verify with Android Studio's Compose tools:
   * **`studio_show_in_memory_compose_preview`** using `:composeApp/src/androidMain/.../BottomSheetPlatformConfig.android.kt` as `contextFilePath` and `dpi=72..95` so crisp PNGs render inline alongside XML bounds across Phone (`412dp`), Foldable (`700dp`), Tablet (`1280dp`), Compact Landscape (`800×360dp`), Collapsed Header, Time-of-Day variants, and `360dp` Spanish (`locale = "es"`).
   * Audit both the inline pixels and XML bounds for zero overlap, `≥ 14.sp` legibility, `≥ 48.dp` touch targets, and Light/Dark visibility.

### Phase 4 — Automated & Device Verification
1. Run `powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1` (`pty = false` on Windows) — validates `:domain:verifyDomainImmutability`, `:domain:jvmTest`, `:data:testAndroidHostTest`, `:composeApp:verifyUiArchitecture`, `:composeApp:testAndroidHostTest` (including `LocalizationParityTest`), and `:androidApp:assembleDebug`.
2. Verify Light/Dark, Portrait/Landscape, and Spanish copy on an Android device or emulator before moving to the next screen.
