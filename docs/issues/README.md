# Issue backlog

## UI/UX refinement (2026-12-09)

Current follow-up: [018 — UI/UX refinement](018-ui-ux-refinement.md), requested by the owner, with its companion palette [`docs/proposals/ui-refinement/color-palette.md`](../proposals/ui-refinement/color-palette.md). Implemented in production and the prototype with lightweight verification by request; the owner reviews the result on a device.

## Mindset & Two-Minute Rule (2026-12-09)

Current follow-up: [017 — Mindset & Resilience techniques and Two-Minute Rule preparation](017-mindset-and-two-minute-preparation.md), requested by the owner (ADR-0025). Implemented and automatically verified; partly checked on an emulator (see the final verification pass in the issue). Owner device walkthrough, spoken TalkBack, native-speaker and owner visual review outstanding.

## Usability follow-up (2026-12-07)

Current follow-up: [016 — Manual-testing usability fixes](016-manual-testing-usability.md), requested by the owner. See that file for verification and remaining limitations.

Current authorized work: [015 — Discoverable techniques and Breathing Pause](015-discoverable-techniques.md), production implementation and automated validation complete; owner review outstanding. Public release remains gated on the owner’s manual review. Milestone 014 is historical.


Twelve milestone issues cover the Itera MVP. Each milestone points to the specification rather than repeating it. The specification - PRD, UX, architecture, data, engines, testing, `design/` - remains authoritative. Milestone 012 adds the planned voice capability; existing milestone numbers are preserved.

The previous 40-issue backlog is preserved unchanged under [`docs/history/issues-detailed/`](../history/issues-detailed). Each milestone lists the detailed issues it absorbs; **read those for scope detail, implementation notes and acceptance detail.** Where a detailed issue and its milestone disagree on dependencies, verification or recording, the milestone wins.

## Current status (2026-11-27)

This index is the implementation status entry point; each milestone owns its acceptance checklist and evidence.

- **001 and 002: complete.** Milestone 002's acceptance checklist is reconciled with its passing host and device results.
- **003: complete (2026-09-28).** Milestone 009 closed the final component-gallery refresh in both themes; see [003](003-design-system-and-app-shell.md#verification-gap-2026-09-24).
- **004: complete (2026-09-25).** Catalogue, engine and lifecycle are implemented with all required tests passing; see its decisions in `docs/00-source-of-truth.md`.
- **005: implemented (2026-09-25).** Required tests pass; the prototype comparison in light and dark remains open with 003's visual acceptance. See [005](005-onboarding-and-daily-flow.md#verification-gap).
- **006: implemented (2026-09-26).** Required tests pass; the prototype comparison in light and dark and the oldest-device timer check remain open. See [006](006-exercise-system.md#verification-gap).
- **007: complete (2026-09-26).** Train, Library and Technique Detail use the real catalog, progress, history and exercise flows. Required tests, build, lint and formatting pass; prototype comparisons completed in light and dark. See [007](007-train-and-technique-library.md#reconciled-differences).
- **008: implemented; one device acceptance check pending (2026-09-27).** Required tests, build, lint, formatting and light/dark prototype comparisons pass. API 26-30 language persistence remains open; see [008](008-progress-history-and-settings.md#verification-gaps).
- **012: implemented (2026-09-27).** Required tests, build, lint and formatting pass; the full visual/device voice comparison is owned by 010 (real offline-model behaviour verified in 013). See [012](012-voice-input-and-commands.md#verification-gap).
- **009: complete (2026-09-28).** Reminders, analytics/privacy guard and the automated accessibility/localisation sweeps are implemented and green. Remaining manual verification (TalkBack/Switch Access, maximum sizes, 005/006/012 visual comparisons, four-language walks, reboot/process death, API 26-30 if available) moved to 010. See [009](009-notifications-and-quality-passes.md).
- **013: complete (2026-09-28).** Built-in offline voice recognition (Vosk). RU/EN/DE verified on a vivo; ES device run waived; first-syllable hardening moved to 010, APK packaging and Play Console delivery to 011. See [013](013-offline-voice-recognition.md).
- **010: complete (2026-10-20).** Golden set (354 images) recorded and verified on Windows and Linux; instrumented CI job, schema guard, `GapIntegrationTest`, `LanguageSheetTest`; device passes for font/display size, grayscale, four languages, process death and reboot. Defects fixed: focus service not restarted after process death, offline-voice first-syllable loss, large-text layout breaks, two prototype deviations. Remaining (environment-limited): spoken TalkBack/Switch Access loops, API 26-30, real-speech and external-provider voice. See [010](010-test-hardening.md#gap-summary-2026-10-20).
- **011: complete (2026-10-21) for the GitHub sideload 1.0 release; Google Play not yet approved (Play Console Asset Delivery unverified).** Release tag v1.0.18 pending the owner. Signed release build, per-ABI sideload APKs, Play base download 6.9-7.3 MB, AAB/pack validation, upgrade v1.0.16 -> v1.0.17 with real-key artifacts, release smoke on an API 36 emulator and the vivo (V2405A, API 36), Russian real-speech first-syllable check, version footer. Known gaps, not blockers for the GitHub release: API 26-30, external provider, Spanish voice, spoken TalkBack/Switch Access loops, full two-device manual QA, Progress with 1 500 activities. See [011](011-release-readiness.md#release-record-2026-10-21).

Current post-MVP milestone: [014 — Environment Design and Prediction Testing prototype](014-environment-design-and-prediction-prototype.md), requested by the user. Production Prediction Testing is not authorized. All MVP milestones remain implemented.

Milestone 014 follows the proportional 002–008 verification scope, with additional prototype persistence/interaction tests. Per user instruction, no desktop capture is used; visual approval is recorded separately from automated device checks.

## Index

| # | Milestone | Depends on | Absorbs (detailed) |
| --- | --- | --- | --- |
| [001](001-project-bootstrap.md) | Project bootstrap - **complete** | - | 001 |
| [002](002-core-architecture-and-storage.md) | Core architecture & storage - **complete** | 001 | 002, 005, 006, 007, analytics core of 036 |
| [003](003-design-system-and-app-shell.md) | Design system & app shell - **complete** | 002 | 003, 004, 015 |
| [004](004-content-and-training-engine.md) | Content & training engine - **complete** | 002 | 008-014 |
| [005](005-onboarding-and-daily-flow.md) | Onboarding & daily flow - **complete** (comparison closed in 010) | 003, 004 | 016, 017, 019, 020 |
| [006](006-exercise-system.md) | Exercise system - **complete** (comparison closed in 010; oldest-device timer check environment-limited) | 005 | 018, 021-027 |
| [007](007-train-and-technique-library.md) | Train & technique library - **complete** | 006 | 028-030 |
| [008](008-progress-history-and-settings.md) | Progress, history & settings - **implemented; one device check pending** | 005 | 031, 032, 034, 035 |
| [009](009-notifications-and-quality-passes.md) | Notifications & quality passes - **complete** | 006, 007, 008, 012 | 033, rest of 036, 037, 041 |
| [010](010-test-hardening.md) | Test hardening - **complete** | 009 | 039 |
| [011](011-release-readiness.md) | Release readiness - **complete** (GitHub sideload; Play pending) | 010 | 040 |
| [012](012-voice-input-and-commands.md) | Voice input & commands - **complete** (comparison and goldens in 010; real-provider checks environment-limited) | 006, 007, 008 | New scope; none |
| [013](013-offline-voice-recognition.md) | Built-in offline voice recognition - **complete** | 012 | New scope; none |
| [014](014-environment-design-and-prediction-prototype.md) | Environment Design and Prediction Testing prototype — **in review** | 011 | Approved post-MVP scope |

Critical path: `001 -> 002 -> 004 -> 005 -> 006 -> 007 -> 012 -> 009 -> 010 -> 011`. 003 sits alongside 004; 008 runs alongside 006-007 and must finish before 012. The solo sequence after 007 is **008, 012, 009, 010, 011**. Finish outstanding core visual acceptance before 012; numbering is not execution order.

## Old-to-new mapping

| Detailed | New | | Detailed | New |
| --- | --- | --- | --- | --- |
| 001 | 001 | | 021-027 | 006 |
| 002, 005, 006, 007 | 002 | | 028, 029, 030 | 007 |
| 003, 004, 015 | 003 | | 031, 032, 034, 035 | 008 |
| 008-014 | 004 | | 033, 037, 041 | 009 |
| 016, 017, 019, 020 | 005 | | 036 | 002 (interface, catalogue, sink) + 009 (privacy guard, trim, gap-fill) |
| 018 | 006 | | 039 / 040 | 010 / 011 |

038 stays retired. Specification documents (`docs/testing/01-test-matrix.md`, `docs/ux/00-screen-inventory.md`, `docs/ux/05-prototype-reference.md`, `docs/00-source-of-truth.md` and others) still cite detailed numbers; translate them with this table.

New voice references explicitly say **milestone 012**; historical detailed issue 012 remains spaced repetition and still maps to milestone 004.

## Seams introduced by the consolidation

- **`Analytics`** (interface, catalogue, `event_log` sink) lands in 002, so each milestone instruments its own flows.
- **`ReminderScheduler`** exists from 004 with a no-op binding. 005, 006 and 008 call it; 009 binds the real implementation.
- **Notification channels**: 006 creates `focus_session` for the timer's foreground service; 009 adds the rest to the same registry.

## Working rules

1. Take the lowest-numbered milestone whose dependencies are done. Read it, the detailed issues it absorbs, and the documents it names.
2. For UI work, run `design/` and open the prototype files the milestone names (`docs/ux/05-prototype-reference.md`). Reproduce; do not redesign.
3. If a decision is not covered by the documentation, stop and record it in `docs/00-source-of-truth.md` or an ADR.
4. Strings are added in all four languages by the milestone that introduces them - never deferred to 009.
5. Work in small, working increments within a milestone; the app must build after each. Leave changes for the user to review and commit, following `AGENTS.md`.

## Verification scope

Keep verification proportional; the exhaustive passes happen once, at the end.

**Milestones 002-008 and 012** - per change:

- `./gradlew build` (formatting, lint, unit tests, coverage gate) must pass.
- Run and write only the tests for the area you changed, plus the milestone's required tests.
- UI: compare each new screen side by side with `design/` in light and dark. Record **deviations only**, in the milestone file. No comparison log when nothing deviates.
- Do not re-audit the whole repository, re-run earlier milestones' manual checks, or write verification reports. Write something down only when a failure or deviation needs documenting.
- The applicable sections of `docs/delivery/02-definition-of-done.md` are 1-6 and 9-11, read with this scope. Sections 7-8 apply as authoring rules (semantics, content descriptions, four-language strings), not as full manual sweeps.

**Milestones 009-011** own the exhaustive work: full-app accessibility (TalkBack, font scale, Switch Access), localisation audit and pseudo-locales, the golden-image set, the full regression and instrumented suites, release-build verification and manual QA.
