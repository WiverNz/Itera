# AGENTS.md

Instructions for any agent working in this repository. Read this before touching anything.

If `AGENTS.local.md` exists in this checkout, read it for machine-specific build, run, and verification instructions. It supplements this file and is not committed.

## Git ownership - do not commit

- **Do not create Git commits, amend commits, or push changes.** Leave completed work in the working tree for the user to review and commit manually.
- Do not bypass hooks or use alternate tools, Git aliases, plumbing commands, or scripts to create commits indirectly.
- Do not merge, rebase, cherry-pick, revert, stash, rewrite history, create/delete tags, publish PRs/releases, or discard uncommitted work. Report what is ready and let the user perform those operations.
- Read-only Git inspection and staging explicitly required by the task are allowed; staging is not permission to commit.
- `.claude/hooks/block-git-write.sh`, registered in `.claude/settings.json`, enforces the command guard for Claude Code's Bash tool. Other agents must follow this instruction too; that Claude hook does not intercept their tools or manual Git usage.

- Codex additionally uses `.codex/rules/no-git-commit.rules` in the trusted project layer to forbid direct commit/push/history-write commands. Reload Codex after rule changes. Prefix matching is not a complete shell sandbox; the no-bypass instruction above applies to aliases, wrappers, and alternate tools too. Manual Git commands outside Codex are unaffected.

## What this is

**Itera** - a native Android app (Kotlin + Jetpack Compose) that teaches productivity techniques through daily practice. The specification is complete. Milestones 001-004, 007, 009, 010, 011 and 013 are complete; 010 closed the visual and device checks 005, 006, 008 and 012 left open, except the environment-limited ones it records. 011 (release readiness) is complete for the GitHub sideload 1.0 release (Google Play not yet approved); its known verification gaps are recorded in the milestone file. Owner-requested post-MVP follow-ups continue after them: 014 (historical), 015, 016, 017 (Mindset & Resilience techniques and Two-Minute Rule preparation) and, most recently, 018 (UI/UX refinement); the owner device, accessibility and native-speaker review of 017 and 018 is outstanding. See `docs/issues/README.md` for current status.

## Repository layout

| Path | What it is | Status |
| --- | --- | --- |
| `docs/` | The full specification - the PRD, UX specs, architecture, data model, engines, testing, delivery, and 12 milestone issues (the detailed 40-issue backlog is kept in `docs/history/issues-detailed/`) | Authoritative |
| `design/` | **A running Kotlin + Compose prototype of the app.** 24 screens, theme, components, icons, navigation, four languages | The UI/UX source of truth |
| `app/` | The production Android app | Every MVP feature implemented: core, design system, engine, onboarding, the daily flow, exercises, Train and library, progress/history/settings, voice input. Notifications, quality passes (009), built-in offline voice (013) and test hardening (010) complete |
| `CLAUDE_START_HERE.md` | Entry point for implementation | |

## Source priority

Stated in full in `docs/00-source-of-truth.md` section 1. In short:

1. **Explicit product requirements** - `docs/prd/**`, `CLAUDE_START_HERE.md`, direct instructions from the user. These win.
2. **`design/`** - everything UI and interaction: layout, spacing, sizes, colour, type, icons, states, transitions, navigation, copy placement.
3. **`docs/**`** - architecture, persistence, engines, curriculum, scheduling, testing, delivery.

`Itera.html`, a bundle of static artboards from an earlier pass, has been removed from the repository; `design/` supersedes it.

When `design/` and a product rule conflict, the product rule wins and the discrepancy is documented. The known cases are listed in `docs/00-source-of-truth.md` section 6.

## Before implementing a UI issue

1. Open `design/` in Android Studio and **run it**.
2. Use "Explore with demo data" on Welcome to reach Day 9 with history.
3. Walk the screen you are about to build. Note what animates, what is disabled, what changes on tap.
4. Open the file named in the issue's **Prototype reference** section.
5. Reproduce it. Do not redesign it.

`docs/ux/05-prototype-reference.md` has the screen-to-file map and the porting checklist.

## Working rules

- **Read the issue and every document it names before writing code.** Issues are written so no product or architecture decision is needed while implementing.
- **If a decision is needed anyway, stop.** Record it in `docs/00-source-of-truth.md` or as a new ADR, then continue. Do not decide it silently inside an implementation.
- **Implement only what the issue's Scope names.** Non-goals in the detailed issues it absorbs are binding.
- **Keep verification proportional.** Follow "Verification scope" in `docs/issues/README.md`: build, lint and the tests for the changed area during 002-008 and 012; no repository-wide re-audits or verification reports unless a failure or deviation needs documenting. Exhaustive passes belong to 009-011.
- **Check against `docs/delivery/02-definition-of-done.md`** before calling anything done.
- **If you change anything visual, change `design/` to match, in the same change.** A prototype that has drifted from the app makes every future comparison worthless.
- **Never import from `design/` in production code.** It is a reference, not a dependency, and is not part of the production Gradle build.

### Visual changes and CI verification

- **Copy changes can change screenshots.** After changing visible text, layout, typography, components or resources, identify the affected golden fixtures in `app/src/test/screenshots/`. Include their baseline updates in the same change once the intended rendering has been reviewed against `design/`.
- Re-record only the affected fixtures and inspect **every affected variant** (locale, theme and text scale). Follow `docs/testing/04-visual-regression.md`; document why the images changed. Never blindly regenerate the whole set, weaken comparison tolerances or disable tests to obtain a pass.
- **A passing `build`, ordinary unit-test run or compare-only render does not establish strict golden verification.** Before reporting a production visual change or CI fix as validated, read the current checks in `.github/workflows/android.yml` and run that command, including `verifyRoborazziDebug`, without record/update flags. Currently:

  ```bash
  ./gradlew --no-daemon spotlessCheck lintDebug testDebugUnitTest verifyRoborazziDebug koverVerify assembleDebug
  ```

- If review or verification cannot be completed, explicitly report that the change is **not CI-ready**, naming any stale baselines or failing/unrun checks. Do not describe known golden failures as an optional follow-up while reporting validation as passed.
- Headless renders of synthetic test fixtures do not capture the user's display. Use them when display capture is prohibited; do not infer permission for desktop/device capture.

### Line endings

- **Every text file is LF in the working copy too** (`.gitattributes`, `.editorconfig`); only `*.bat`/`*.cmd` are CRLF. Git normalizes on `git add`, but a CRLF working copy produces "CRLF will be replaced by LF" warnings and noisy diffs.
- **Scripts that write files on Windows must not translate newlines.** Python's `Path.write_text()` and `open(path, "w")` write `\r\n` on Windows: use `open(path, "w", encoding="utf-8", newline="")` or `write_bytes`. Likewise avoid PowerShell `Set-Content`/`Out-File` defaults; write with an explicit LF encoder or use the guarded `itera-session.ps1 -Action WriteFiles` / `itera-maintenance.ps1 -Action NormalizeLf` helpers.
- **Before reporting work done**, check that no changed or new file has CRLF; this must print nothing:

  ```bash
  git ls-files --eol -m -o --exclude-standard | grep 'w/crlf' | grep -vE '\.(bat|cmd)$'
  ```

  The same check over staged files: `git diff --cached --name-only | xargs git ls-files --eol -- | grep 'w/crlf'`.

## Non-negotiables

Product decisions, not preferences. Each is enforced by a test.

- **No streak, XP, points or percentage-complete, anywhere, in any language.** Progress represents real practice only.
- **Program days advance when the user trains, not by calendar.** Missing a day never resets anything and never shows a warning.
- **Offline.** No backend, no account, no subscription, no AI dependency. The manifest declares no `INTERNET` permission.
- **No user-authored text is ever logged or transmitted**, in any build, at any level.
- **No fabricated or generated coaching feedback is ever shown.** The AI coach container ships in its "Coming later" state; its content does not.
- **Four languages ship: English, Russian, German, Spanish.** Every new string needs all four, added in the issue that introduces it - not deferred to the audit issue.
- **The home screen answers "what should I do right now?"** - one hero action, one short list. Not a dashboard.
- Rest days are shown honestly, never hidden or scolded.

## Technical baseline

Production (`app/`): Kotlin, Compose, Material 3, AGP 9.4.1, Kotlin 2.2.10, compileSdk/targetSdk 37, minSdk 26, package `com.wivernz.itera`. Single activity extending **`AppCompatActivity`** (required for per-app language switching), single Gradle module with enforced package boundaries, MVVM with one immutable `UiState` per screen.

Added by issue 001: Hilt, Room, DataStore, WorkManager, Navigation Compose, kotlinx.serialization, appcompat, KSP, Kover, Roborazzi, and four bundled fonts. Full list and exclusions: `docs/architecture/06-dependency-catalog.md`.

Four faces ship because the two brand fonts are Latin-only: **Inter Tight** and **Inter** cover Cyrillic and are selected by the active locale's script (ADR-0019). There is no uncontrolled system-font fallback.

Prototype (`design/`): AGP 8.7.3, Kotlin 2.0.21, compileSdk 35, package `com.itera.app`. Builds and runs independently. Version differences between the two are expected and fine.

## Commands

```bash
# production app
./gradlew build
./gradlew installDebug
./gradlew testDebugUnitTest
./gradlew lintDebug

# prototype - open design/ as its own Android Studio project
cd design && ./gradlew installDebug
```

Both apps can be installed at once: `com.itera.app` and `com.wivernz.itera` are different application ids. That is the intended setup for side-by-side comparison.

## Where to start

`CLAUDE_START_HERE.md`, then `docs/00-source-of-truth.md`, then `docs/issues/README.md`, then the requested milestone. No milestone is next; post-MVP work needs a user request. Do not start a milestone without a user request.
