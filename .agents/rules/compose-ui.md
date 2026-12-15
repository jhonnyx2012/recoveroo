---
trigger: glob
globs: "**/ui/**/*.kt, **/navigation/**/*.kt, **/*Root.kt"
description: "Legible Composable decomposition, Compose recomposition & phase-deferral mastery, localization, single @Preview rule, and Recoveroo design system invariants."
---

# Compose Multiplatform Decomposition, Recomposition & Design System Rules

## 1. Legible Composable Decomposition & File Organization
- **Top-Level Composables Read Like an Outline:** Keep top-level screen and card composables concise (~25–50 lines) so their layout hierarchy is immediately scannable. Extract distinct visual sections (headers, badges, hero blocks, lists, action footers) into small, descriptive **sub-composables**—even when used only once!
- **Cohesive Placement:**
  - Keep private, single-screen/single-card sub-composables in the **same file** right below the parent composable they serve.
  - Promote a component to its own file in `ui/components/` (or `ui/dialogs/`) as soon as it is shared across screens or represents an independent domain widget (`RoutineSummaryCard`, `CompanionStreakCard`, `AppBottomNavigationBar`, `CompanionFigure`).
  - Never bundle multiple screens or unrelated public widgets into one file (max 700 lines per file).
- **Exactly One `@Preview` Per Visual File:** Every file under `ui/components/`, `ui/dialogs/`, and `ui/screens/` must declare **exactly one** `@Preview` function wrapped in `AppTheme`. Guard native views (`LoopingExerciseVideo`) with `LocalInspectionMode.current` so previews always render deterministically.

## 2. Landscape, Tablet & Window-Inset Compatibility (Mandatory)
Every screen in Recoveroo must feel natural in **both Portrait and Landscape** across phones, foldables, and tablets—even before dedicated multi-pane tablet layouts exist:
1. **Never Lock Non-Player Screens to Portrait:** All standard screens (`Welcome`, `Today`, `Routines`, `Progress`, `RoutineEditor`, `ExerciseLibraryPicker`, `PostSessionCheckIn`) must rotate freely (`SCREEN_ORIENTATION_UNSPECIFIED`). Only the Guided Session Player invokes `PreferLandscapeOrientationEffect()`, restoring `UNSPECIFIED` on exit (`:composeApp:verifyUiArchitecture` forbids `SCREEN_ORIENTATION_PORTRAIT`).
2. **Vertical Scroll Resilience Everywhere:** Landscape phones and split-screen tablets often have `< 400.dp` of vertical height. Every screen in `ui/screens/` **must** support vertical scrolling (`ResponsiveScrollableColumn`, `verticalScroll`, or `LazyColumn`)—never trap primary actions below a non-scrollable `Column` or use `Spacer(Modifier.weight(1f))` without bounded/scrollable safety (`:composeApp:verifyUiArchitecture` enforces scroll support in every screen file).
3. **Centered Readable Max-Width (`ResponsiveScrollableColumn`):** Never stretch single-column cards, forms, primary buttons, or bottom navigation pills full-bleed across `1000.dp+` tablet widths. Constrain single-column screen content to a centered `maxWidth` (`560.dp–640.dp` via `ResponsiveScrollableColumn`, keeping scroll gestures active across the outer full-width container) and cap inner bottom-bar tab rows similarly.
4. **Safe Drawing & Display Cutout Insets:** Respect `WindowInsets.safeDrawing` (including **horizontal** insets in landscape so camera cutouts and system bars never overlap headers, cards, or navigation bars).

## 3. Recomposition & Rendering Performance Guardrails
Avoid unnecessary recompositions and frame drops across Android and iOS:
1. **Stable Inputs Only:** Pass `@Immutable` / `@Stable` UI states, primitives, or `:domain` models (trusted via `compose_stability.conf`). Never pass `MutableList`, `Flow`, `StateFlow`, or `ViewModel` instances into stateless screen or component composables—hoist `collectAsStateWithLifecycle()` to the route boundary.
2. **Defer High-Frequency State Reads to Layout or Draw Phases:**
   - Never read rapidly changing `State<Float>` / `State<Int>` values (animations, scroll offsets, countdown progress) directly in a parent composable body if only Layout or Draw depends on them.
   - For animations in `Canvas`, hold the `State<Float>` reference (`val animationProgress = transition.animateFloat(...)`) and read `animationProgress.value` **inside `Canvas { ... }` (`DrawScope`)** so Compose skips Composition and Layout completely on every frame.
   - For positional or visual transforms, prefer lambda modifiers (`Modifier.graphicsLayer { ... }`, `Modifier.offset { ... }`, `Modifier.drawBehind { ... }`) over value modifiers (`Modifier.alpha(x)`, `Modifier.offset(x.dp)`).
   - For ticking timers or rep counters, pass lambda state providers (`remainingSecondsProvider: () -> Int`) or isolate the text read inside a tiny leaf composable so surrounding video players and controls never recompose on every tick.
3. **Zero Per-Frame Allocations in `DrawScope`:** Never allocate `Path()`, `Stroke()`, `Brush`, or collections inside `Canvas` / `drawBehind`. Allocate mutable `Path` objects once via `remember { Path() }` and call `path.reset()` inside `DrawScope`, and hoist constant `Stroke` styles to file-level `private val`s.
4. **Derived Thresholds & Lazy List Keys:**
   - Wrap high-frequency-to-boolean derivations (e.g., `listState.firstVisibleItemIndex > 0`) in `remember { derivedStateOf { ... } }`.
   - Every `LazyColumn` / `LazyRow` `items(...)` call **must** specify a stable `key = { it.id }` (and `contentType` when heterogeneous) so list updates skip unchanged rows.

## 4. Localization, Naming & Constants
- **Zero Hardcoded User-Facing Strings (UI + Presentation):** Every visible string in `ui/`, `navigation/`, and `presentation/` must live in `composeResources/values/strings.xml` **and** `composeResources/values-es/strings.xml` (enforced by `:composeApp:verifyUiArchitecture` and `LocalizationParityTest`). Never hardcode user-facing English strings in `ViewModel`s, contracts, or domain summaries (e.g., `"reps"`, `"sec"`, `"sets"`, default routine names, or search labels)—resolve via `stringResource(...)`, `ExerciseCopyCatalog`, or `localizedRoutineName(...)`.
- **Zero Backslash Escapes in Compose Multiplatform XML:** Compose Multiplatform resources render `\"` and `\'` literally on screen. Always write plain apostrophes (`'`) and typographic quotes (`“...”`) or `&quot;` (enforced by `LocalizationParityTest`).
- **Natural, Compact Multilingual Copy & TTS Prosody (Both English & Spanish):**
  - Keep Spanish copy natural and roughly the same length as English so buttons, chips, and circular timer rings never truncate on iPhone or landscape layouts.
  - Use plain, everyday movement names instead of obscure anatomical jargon (e.g., `Talón a Una Pierna` rather than `Sóleo`, `Estiramiento de Glúteo` rather than `Piriforme`, `Mentón Atrás` rather than `Retracción Cervical`).
  - Avoid overtranslation (keep widely natural terms like `Mat`, `Core`, `Bird Dog`, `Dead Bug`, `podcasts`, `premium`), pick one concise label instead of slash pairs (`Chair`/`Silla`, `Pelota`), and avoid false friends (use `Comenzar` rather than `Iniciar sesión` for starting an exercise session, and `Sostener`/`Duración` rather than `Pausa` for holds).
  - For strings read aloud by TTS (`audio_cue_*` and `exercise_*_setup`) in **both English and Spanish**, spell out spoken units (`90-degree` / `90 degrees` / `90 grados`, `centímetros` instead of `90/90`, `90°`, or `cm`) and use warm, natural phrasing with clear punctuation (periods `.`, commas `,`, and `!` / `¡!` where encouraging) instead of semicolons or abrupt colons.
- **Readable, Idiomatic Naming & Constants:** Prefer clear, descriptive names (`centerX`, `canvasWidth`, `routineId`, `uiState`, `navigationController`) over cryptic abbreviations (`cx`, `w`, `btn`, `cfg`). Natural, universally understood abbreviations (`id`, `ui`, `db`, `dao`, `dto`, `url`) are completely fine and idiomatic. Extract repeatable keys into constant objects only when reused.

## 5. Locked Recoveroo Design System Invariants
- **Semantic Palette (`AppPalette.kt`):** Read colors via `LocalAppPalette.current` (`LightAppPalette` Light / `DarkAppPalette` Dark — Coastal Pine & Peach) and shapes/typography via `MaterialTheme`.
- **Typography & Legibility:** Bundled `Nunito` with tabular numerals (`fontFeatureSettings = "tnum"`). Routine card titles use `Bold` (`20–21.sp`), exercise row titles use `Regular` (`16.sp`), minimum `14.sp` labels, and `56.dp+` primary touch targets.
- **Corner Radii:** Modals/sheets `18.dp`, cards / primary buttons / active navigation pill `14.dp`, inner rows/inputs `12.dp`, badges/chips `9.dp`.
- **Domain Copy & Layout Rules:** Display **real numeric exercise values only** (`10 reps`, `8 / side`, `12 reps · 2 sets`, `45s hold` — never `"default"` or `"Edited"` badges). Cap Today's `RoutineSummaryCard` at **4 visible exercises** + ellipsis. Keep the Guided Session Player and its Info/Pause overlays in **Full-Screen Landscape**.
- **Standardized Empty States & Sticky Sheet CTAs:**
  - Top-level tab empty states (`Today`, `Routines`, `Progress`) must be **centered both vertically and horizontally** inside `RecoverooTabScreenScaffold` (`Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center)`) with `verticalScroll(rememberScrollState())` on the card for landscape safety.
  - Tall scrollable bottom sheets (e.g., `EditExerciseBottomSheet`) must pin their primary CTA (`Add to Routine` / `Save Changes`) in a **sticky bottom footer** separated by a hairline divider so it is never hidden below the scroll fold, keeping destructive actions (`Remove from Routine`) at the bottom of the scroll content.
- **Prototype-First Visual Gate & Figure Identity:**
  - **Never** ship new visual UI layouts, character anatomy tweaks, or new movement silhouettes straight to production code without presenting **2–3 options** in a crisp vector `<svg viewBox="...">` HTML prototype (locked `aspect-ratio`, never stretched low-res `<canvas>`) and getting explicit user approval first.
  - Preserve Recoveroo's calm minimalist figure identity identically across Profile (16-joint: 14 core + 2 hand-tip), Isometric, and Frontal (18-joint: 16 core + 2 hand-tip) rigs: blank minimalist head (zero face/brow lines or cyclops dots; subtle meridian arc only for head turns), zero directional arrow overlays (clarity comes strictly from posture, props, and motion), real part-to-part shadows (chin-on-neck, torso-on-recessed-arms), tapered arms & forearms, **sculpted athletic legs** (`ExerciseLimbDrawHelpers.kt` — fuller thighs nesting flush inside hips with Frontal thigh top radius `<= 3.9f` strictly inside the 2B torso, organic gastrocnemius calf curves, subtle single-sided rear heels with `heelRadius == ankleRadius`, and automatic flat-sole floor grounding via `resolveGroundedFootPair` so heels never float), **Option 1** flush-thumb hands in open air & frontal views (`PALM_UP_CUPPED_FIST` for supinated wrist curls with Recoveroo's exact dark-charcoal dumbbell palette, and smooth `flatBlend` flat-wedge morphing reserved strictly for `HandPosture.FLAT_SURFACE`), clean un-outlined seated frontal thighs, and **Option 2B · Balanced Athletic** Frontal proportions (flat collarbone, high armpits, continuous side-lying neck join, standardized V-taper upright & horizontal).
