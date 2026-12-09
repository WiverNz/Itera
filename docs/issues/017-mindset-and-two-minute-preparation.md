# 017 — Mindset & Resilience techniques and Two-Minute Rule preparation

Owner request of 2026-12-09. Decisions: [ADR-0025](../architecture/adr/0025-mindset-and-task-preparation.md). Evidence and wording limits: [`docs/proposals/mindset/research.md`](../proposals/mindset/research.md). Work stays uncommitted; no release or publishing is authorized.

## 1. Two-Minute Rule

**Root cause.** The template checklist started an item's stopwatch from the add field's *first keystroke* (`pendingSince`) and kept it running from the moment the item was added (`running[id]`). Preparing the list therefore already counted as doing the task, so the second task's clock was running while the user was still typing it. The catalog also allowed up to five items while the copy asked for two, and nothing tied the number of tasks to the available time.

**Flow now.**

1. Preparation: exactly two tasks (`maxItems` 2). Each can be edited or removed; the unfinished add-field text is part of the draft. Adding never starts a timer.
2. **Start task · 2 min** is enabled once both tasks are written. Only this action starts a countdown, for one task at a time ("Task 1 of 2").
3. **Task completed** ends it early. When the two minutes are up the copy says so neutrally ("This is not a failure"), announced once as a polite live region; the user can still mark it completed or **Continue** (left for later, not marked done).
4. The next task needs another explicit Start. When both are handled, a short note points to **Finish exercise**.
5. **Skip exercise** closes the activity as skipped (no practice credit). **Finish** requires at least one task practised.

**Persistence.** Additive template metadata in the existing draft: `__task_started`, `__task_active`, `__task_end` (wall-clock deadline), `__pending_<key>`. Restored after backgrounding or process death; the countdown continues from the deadline. Metadata keys are stripped from the completed result. Legacy drafts whose stopwatches started during preparation keep their text and completed items; unfinished items lose the stale running time and need an explicit Start. No background alarm or foreground service is added: an expiry while the app is closed is shown on return.

## 2. Mindset & Resilience

New sixth skill `MINDSET` ("Mindset & Resilience", ru "Мышление и эмоциональная устойчивость"). Four `TEMPLATE` techniques, content version 5, curriculum Days 17–20:

| Day | Technique (ru) | Fields (required in bold) | Extras |
| --- | --- | --- | --- |
| 17 | Morning Intention (Утренняя установка) | **intention**, action | Six editable suggestion chips; "read or say it" prompt; today's intention is shown read-only in the evening reflection |
| 18 | Evening Visualization (Визуализация перед сном) | **goal**, scene, process, obstacle, **action**, **reflection** | Optional 5-minute guided timer, started and stopped only by the user; deadline survives restoration |
| 19 | Journal of Positive Moments (Журнал удачных моментов) | **moments** (one or more, free text), contribution | Short examples; explicitly no quota; entries in History |
| 20 | Reframing Your Reaction (Взгляд на ситуацию по-новому) | **situation**, **reaction**, **perspective**, **control**, lesson, **action** | Optional prompts; the lesson is optional; copy allows disappointment |

Every Mindset screen states that the practice is optional and offers **Skip exercise**. Existing multiline `NoteField`s, dictation and voice commands are reused.

## 3. Integration

- **Library / Train / unlock-all:** the skill filter, colours (`#DEF0F0/#28686B`, dark `#183032/#91CED0`), onboarding focus areas, Progress skill rows and the History legend include Mindset. Unlock all exposes all twenty techniques.
- **Scheduling:** Day 17–20 programs one technique each; Evening Visualization and Positive Moments are placed in the evening slot at the user's evening time, the other two in the morning. No extra mandatory slot, reminder or notification is added. Generated combinations may now take a Mindset technique for the reflection slot. Generated days start at Day 21; combinations stay on Days 23, 26, …
- **On demand:** all four open from Train/Library at any time (manual activities); an unfinished manual attempt is resumed, including after midnight, until it is completed or skipped.
- **Existing users:** no reset. `ContentReconciler` inserts the four rows and unlocks those whose intro day has been reached; Train offers them as missed introductions. Stored plans and history are untouched; a user mid-program sees Days 17–20 before generated days.
- **Day completion:** a skipped program activity does not complete the day, even when the reflection is completed. This matches `DayRollover` (COMPLETE only when the primary activity completed); the day repeats like any missed day. Before 017 the program activity could not be skipped, so this preserves the documented semantics rather than changing them.
- **History / export / reset:** template results already flow into History, journal export and both reset tiers; no new table or schema change (schema stays 2).
- **Analytics:** four new `AnalyticsTechnique` ids. No user text is logged.

## 4. Verification

- Prototype `assembleDebug testDebugUnitTest lintDebug` passed.
- Production unit tests added/updated: `MindsetPracticeTest` (preparation edit/remove/restore without starting, deadline survives recreation, expiry ≠ completion, four flows persist/complete/appear in History, optional fields and no quota, skip gives no credit, visualization timer only starts explicitly, cross-day resume, morning intention in reflection), `GenerateDailyPlanUseCaseTest.mindsetDaysUseTheirSlotAndKeepOneReflection`, `ExpansionTest.mindsetUpgradeFromVersionFourKeepsProgressAndUnlocksReachedDays`, plus count updates in catalog, unlock, library, progress and enum-coverage tests.
- Goldens: seven new fixtures (four Mindset screens, task preparation/running/expired) recorded and reviewed in all five variants; Goals, Progress, History, Train and Library re-recorded for the sixth skill and the 20-technique count. Comparison tolerance unchanged.
- Strict CI command result: recorded in the final report of this change.

## 5. Open items

- Device walk-through of both apps, spoken TalkBack, physical soft-keyboard behaviour and timer expiry after real process death are not verified here.
- Native-speaker review of Russian, German and Spanish copy, and an expert review of the psychological wording.
- Owner visual approval of the new screens.

## Final verification pass (2026-12-09)

- **References:** all 14 checked against Crossref; DOIs added; the Webb et al. (2012) title corrected; effect-size wording tightened (implementation intentions d ≈ 0.65; reappraisal small-to-medium). App copy already avoids outcome, luck and therapy claims and needed no change.
- **Progression fix:** the first 017 guard ("no activity completed") let a skipped program activity plus a completed reflection advance the day, contradicting `DayRollover`. The guard now requires the primary activity to be completed. Test: `skippedPrimaryRepeatsTheDayEvenWhenTheReflectionIsDone` (Day 1 morning, Day 18 evening).
- **Emulator (API 36 x86_64 image, existing Day 9 install upgraded in place):** upgrade kept Day 9 and progress; unlock-all exposed all four Mindset techniques in Library and Train. Morning Intention: chips, editing, optional action, soft keyboard, completion and level "Met"; draft survived `am kill`. Evening Visualization: timer restored after `am force-stop` with the correct remaining time; expiry while the app was stopped was handled. Journal of Positive Moments (prototype): multiline entry and completion. Two-Minute Rule (both apps): no timer while preparing, soft-keyboard Done adds a task, Start enabled only with two tasks.
- **Issues found and fixed:** the expired visualization showed "0:00" with a Stop button (now a neutral "Time is up" line, announced politely, and a restart button; the ticker stops); skipping from the run step returned to the skipped activity's intro (now returns to Today, in both apps); task fields were announced as "Add another quick task" and remove buttons were indistinguishable for TalkBack (now "Task 1 of 2" / "Remove task: Task 1 of 2"); a pre-existing mojibake "Р’В·" on the prototype Train screen.
- **Not verified on the emulator (the owner will check manually):** the Two-Minute run, expiry and continuation; Reframing in production; dark theme; TalkBack speech output; production Positive Moments and History review. The last session ended while the emulator stopped responding to `adb`.
- The five one-off generator scripts in `tools/` were deleted.

## Owner design decisions and second emulator pass (2026-12-09)

- **Icons:** each Mindset technique has its own icon in the existing hand-authored set (24-unit grid, 1.9 stroke, round caps): `Sunrise`, `MoonStar`, `Journal` (notebook with a heart) and `Reframe` (two arrows turning around a point, mirrored from `Spaced`). Production `TechniqueIcons.kt` and prototype `Technique.icon` map them; the prototype gallery lists them. No screenshot fixture shows these icons, so no baseline changed (47/47 goldens match).
- **Prototype parity:** the prototype Train screen now has production's "New techniques to explore" section, with the same content, order, visibility rule (unlocked, not yet practised) and destination (technique detail). It copies production's layout, including buttons stacked with no gap; whether to add spacing in production is an open owner decision.
- **History detail fix:** a template entry repeated its first answer, which was already shown as the summary, and left gaps for empty optional answers. Blank and duplicate answers are now omitted. Field labels are still not shown (pre-existing).
- **Emulator verified (API 36 image):**
  - Icons at list, detail and History sizes, in light and dark themes.
  - Two-Minute Rule: Start, countdown, early completion, the next task waiting for its own Start, expiry while the app was force-stopped, the neutral expired message, Continue, "both tasks handled" and Finish.
  - Production Reframing in the dark theme: all fields, the optional lesson left blank, completion and level "Met".
  - Production Journal of Positive Moments: two lines, completion, and the History list and entry in the dark theme.
  - Prototype Train catch-up section.
- **Not verified:** spoken TalkBack. TalkBack is installed on the image, but it logs speech text only with verbose developer logging; that was enabled, then the pass was stopped at the owner's request before any announcement was captured. Native-speaker review and physical-device behaviour remain open.
