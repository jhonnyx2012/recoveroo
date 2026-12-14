---
name: implement-ticket
description: >-
  End-to-end workflow for planning, incrementally implementing, verifying, shipping,
  and syncing a Recoveroo roadmap ticket (Trello card) across Android and Apple Silicon iOS.
  Use whenever the user asks to start, plan, or implement a roadmap ticket or sprint card
  (e.g., "let's start working on W2", "pick up the next card", "implement this ticket").
---

# Recoveroo Ticket Delivery Workflow

Use this procedure to take a roadmap ticket from Trello card to verified cross-platform commit and updated board without cutting corners or overwhelming a single diff.

## Phase 1: Pull Context & Verify Prerequisites
1. **Load Live Project Context:**
   - Read `.agents/skills/project-sync/SKILL.md` (and any Trello tool guide/skill available in your environment) before calling Trello tools.
   - Fetch the target card (full details, checklists, comments) from the live Trello board; never rely on cached or hardcoded statuses.
   - **Design-First Gate (Hard Stop for UI):** If the ticket involves UI screens or design tokens, you **must** inspect the actual Penpot boards (both `MVP Screens - Warm Earth` Light and `Dark Mode - Soft Stone D3`, calling `await penpot.openPage(page)` before exporting PNGs or reading shapes) *before* writing the implementation plan. If Penpot is disconnected or unreachable, stop and ask the user to connect it rather than guessing the layout from text alone.
   - Load any additional domain-relevant skills (e.g., `create-exercise` for rigged exercises).
2. **Inspect the Codebase & Toolchain:**
   - Read `docs/ARCHITECTURE.md`, `gradle/libs.versions.toml`, and the relevant modules (`:domain`, `:data`, `:composeApp`, `:androidApp`, `iosApp`) to align with existing conventions and avoid duplicating work.
   - When introducing new libraries, compiler plugins, or native integrations, verify stable versions and Kotlin Multiplatform / Apple Silicon iOS compatibility before drafting the plan.

## Phase 2: Author an Incremental Plan (Before Editing Code)
1. **Scope Screen-by-Screen for Multi-Screen Tickets:** When a Trello card spans multiple screens or flows, plan and deliver **one screen (or tightly coupled screen + sheet pair) at a time** (typically 2–3 tasks per screen), committing and verifying CI between screens. Only move the Trello card to `✅ Done` once all screens on the card are shipped and green on CI.
2. **Present an Implementation Plan & Wait for Approval:** Share a structured implementation plan (via your environment's plan/artifact workflow or a concise Markdown plan in chat) and wait for explicit user approval before modifying repository files.
3. **Surface Key Decisions Early:** Call out architectural choices, ambiguities, or scope trims upfront—such as:
   - Single-shot `suspend` queries vs. cold reactive `Flow`s (avoid unnecessary invalidation tracking for static data).
   - Avoiding pass-through UseCase boilerplate (`ViewModel`s inject `:domain` repositories directly when a single repository suffices; put pure domain calculations directly on `:domain` models).
   - Simplifying redundant UI controls (e.g., dropping duplicate add CTAs when a header `+ New` already exists) and dropping unused toggles, stubs, or dead properties rather than building speculative scaffolding—after confirming no dormant bridge is intentionally reserved for a planned milestone.
   - **Prototype-First Visual Gate (Mandatory for UI / Animation / Sensory UX):** Never edit production UI layouts, figure anatomy, or subjective motion/audio feel without first presenting **2–3 options** in a crisp vector `<svg viewBox="...">` HTML preview (locked `aspect-ratio`, never stretched low-res `<canvas>`) so the user can audition and pick a direction before writing Kotlin.
   - Any schema, architecture, or rule documentation (`docs/ARCHITECTURE.md`, `AGENTS.md`, `.agents/rules/`) that should stay in sync with the change.
4. **Split Into Sequential, Independently Verifiable Tasks:**
   - Break the active screen or ticket into **2–4 ordered tasks** (typically bottom-up by dependency layer: `:domain` helpers/contracts → `:data` persistence/sources → `:composeApp` MVI/DI/tests → decomposed Compose UI & navigation).
   - Every task must leave the entire multi-module repository compiling and passing its verification checks—never leave intermediate broken builds.
5. **Incorporate Review Feedback:** If the user comments on the plan, update the plan (and any harness docs they request) before starting Task 1.

## Phase 3: Execute & Verify One Task at a Time
1. **Move Card to `🚧 In Progress`:** As soon as the user approves the implementation plan and Task 1 begins, move the active Trello card to `🚧 In Progress` (unless it is already there).
2. **Track Progress Live:** Keep a visible task checklist updated as you work through the active task's sub-steps (using your agent's built-in task/todo tracker if available, or concise status updates).
3. **Enforce Engineering Invariants:**
   - Respect strict `:domain` → `:data` → `:composeApp` boundaries (never leak database entities, DataStore keys, or platform types outside their owning module).
   - Keep `:domain` models deeply immutable (`val` only, read-only collections).
   - Follow Model-View-Intent (`State`, `Intent`, `Effect`, single `onIntent(...)`) and keep UI screens decomposed, localized, landscape/tablet-ready, and limited to one `@Preview` per visual file.
   - Ship business-driven unit tests in the same task (real local drivers or stateful fakes proving invariants, boundaries, and side effects; zero dead code or leftover legacy stubs).
4. **Verify Every Task Locally:**
   - Run the full multi-module verification harness (`powershell -ExecutionPolicy Bypass -File .\scripts\verify.ps1` on Windows, or the Gradle command in `AGENTS.md`).
   - Fix any failures and re-run until green.
5. **Checkpoint Between Tasks:** Report a concise summary of files changed and verification results after each task, and wait for the user's go-ahead before starting the next task (unless they asked to batch multiple tasks).

## Phase 4: Walkthrough, Local Commit & Board Sync
1. **Write a Walkthrough & On-Device Checklist:** Once all tasks pass locally, provide a clear summary (via a walkthrough artifact or in chat) documenting the completed changes, test suites, verification results, and a concise **"How to Verify on Device"** checklist (exact user actions and expected behavior) so the user can test manually.
2. **Commit Locally & Move to In Review (Default Workflow):**
   - Review `git status -s` carefully—especially when multiple agents may be editing the repo concurrently. Prefer surgical edits on shared files (never reformat large data files like `exercises.json` with `ConvertTo-Json`) and stage **only** the ticket's intended files explicitly (`git add <paths>`).
   - Commit locally with a clear conventional commit message (`feat(...)`, `fix(...)`, `refactor(...)`, etc.) and move the Trello card to **`👀 In Review`** (do **not** push or watch remote CI unless the user explicitly asks to push/ship).
3. **Push, Remote CI & `✅ Done` (Only When Explicitly Requested):**
   - When the user asks to push and verify CI, push to the target branch, watch the GitHub Actions run (`gh run list --limit 1 --json databaseId,headSha,status,url` + `gh run watch <runId> --exit-status`) until both **Android** and **Apple Silicon iOS** pass, then move the card to `✅ Done` with a completion comment linking the commit SHA and passing CI run URL.
   - If the ticket spawns any follow-up cards, confirm with the user whether each belongs in `📝 To Do (MVP)` or `📋 Backlog (V1.1+)` before creating it.
