# 015 — Discoverable techniques and Breathing Pause

Status: production implementation and automated validation complete; owner review outstanding. Public release blocked on manual review.

## Scope

Implement the owner's 2026-11-30 request and [ADR-0024](../architecture/adr/0024-discoverable-practice-expansion.md). Reuse [014](014-environment-design-and-prediction-prototype.md) and the existing [research and proposal](../proposals/prediction-testing/proposal.md). Preserve 014 as historical evidence, including its uncompleted review gates.

- [x] Standalone Environment Design and Prediction Testing in production and prototype, four locales.
- [x] Sixteen discoverable techniques; five existing skill categories; authored Days 15/16 and catch-up access.
- [x] Durable, frozen prediction records, neutral evidence review and exactly-once practice credit.
- [x] Additive Room migration; history/export/reset; preservation of existing plans and payloads.
- [x] Optional foreground-only no-hold Breathing Pause without credit or session storage.
- [x] Tests for content, upgrades, progression, persistence, credit, lifecycle and accessibility semantics.
- [x] Production CI command including strict golden verification, prototype validation and production APK.
- [ ] Owner's manual visual, translation and spoken accessibility review; release remains gated until complete.

## Constraints and references

Read AGENTS.md/local instructions, PRD 05/07/10, migration/versioning specification, training and completion engines, current design components and prediction prototype, testing matrix and definition of done. No network dependency, AI, account, display capture, commit, push, tag or publishing. BLUF and Communication are out of scope. Validation results and remaining gaps will be recorded here as work proceeds.

## Implemented behavior and review paths

- **Environment Design:** Train → Library → Habits → Environment Design → Practice (unlocks Day 15). Choose behavior/obstacle/one change; apply it before completing. Evaluation can be deferred to the next opportunity or ordinary evening reflection.
- **Prediction Testing:** Train → Library → Reflection → Prediction Testing → Practice (Day 16). Prepare, Save and try, leave, then Train → Saved experiments → Resume. Review all four evidence outcomes equally. History → Saved experiments also opens retained records. Daily reflection links to the technique independently.
- **Breathing Pause:** Train → Breathing pause, or a Focus technique detail → Breathing pause. Choose 1/2/3 minutes; Start pause; Stop or leave. Backgrounding stops it and returning never restarts it automatically.
- Existing users past the introductions see catch-up choices in Train. Library details remain available. No history or stored plans are regenerated, including plans generated under the old generator.

The original order remains: 2-minute rule, Pomodoro, Eisenhower, 5-second rule, Habit stacking, Feynman, Two-list strategy, Deep Work, 80/20, Spaced repetition, Information diet, Premortem, 1% improvement, Day 14 combination. Day 15 introduces Environment Design; Day 16 introduces Prediction Testing. Daily reflection remains available from the beginning. Skill distribution: Focus 4 / Planning 3 / Learning 2 / Habits 4 / Reflection 3.

Prediction supports one unfinished experiment at a time and multiple historical completed/closed records. Closing without evidence earns nothing. Introductory completion requires the first real reviewed experiment; repeated reviewed experiments use the ordinary distinct-day and sustained-use mastery rules. Prediction is excluded from synchronous generated combinations because it can span days; no Integrated credit is invented for planning or a favorable result. Environment Design can occupy the Habits slot in generated combinations. Recall reviews are not scheduled for either technique's private task notes.

## Automated visual review

Reviewed 65 synthetic headless candidates individually: Train, Library, Technique, Progress, History, Reflection, Environment Design, prediction preparation/ready/comparison/reviewed, breathing idle/running; each in English light/dark at 1x/2x and Russian light. New baselines cover new features; existing changes cover counts and navigation. Russian copy was aligned to the existing informal tone and affected renders rechecked. Candidate images were generated under ignored build output before copying reviewed files into baselines. Golden helper/filter were restored; comparison tolerance is unchanged. No desktop or device image was captured.

Large-text content scrolls behind fixed actions using the existing screen components. The history calendar's narrow numeric columns at 2x should receive particular attention in owner review, along with lengthy German labels and spoken breathing phase announcements. These synthetic checks do not constitute owner approval.

## Manual release checklist (outstanding)

- [ ] Review production and prototype in both themes and EN/RU/DE/ES, including native-language terminology.
- [ ] Review 2x text, smaller device/landscape, keyboard visibility, all below-fold controls and optional confidence/lesson fields.
- [ ] Run TalkBack: headings, field labels, selected outcomes, focus order and breathing announcements; check reduced motion.
- [ ] Walk an experiment across an application restart and another calendar day, all evidence outcomes, closing without outcome, multiple history records and journal export.
- [ ] Review existing-user catch-up on a representative personal backup without clearing data.
- [ ] Approve the visual/accessibility gate before any public release. No commit, tag or release is part of this work.

## Validation log (2026-12-01)

- Production exact CI command passed: `./gradlew --no-daemon spotlessCheck lintDebug testDebugUnitTest verifyRoborazziDebug koverVerify assembleDebug`. No record/update flags; full default golden set and original comparison tolerance.
- Prototype `assembleDebug testDebugUnitTest` passed after matching production navigation and dynamic catalog counts.
- `./gradlew -p buildSrc --no-daemon test` passed; `python scripts/tests/test_release.py` passed all 10 sandboxed release-tool tests. No actual release command was run.
- First full pass found an export-test Markdown escaping expectation, a missing Progress string format argument, and a voice-preference timeout. Export expectation and both apps' Progress count were corrected; full rerun passed without relaxing assertions or timeouts.
- Synthetic golden review expanded to Progress's five variants; the original master helper and full fixture list were restored before strict verification.
- Debug production artifact: `app/build/outputs/apk/debug/app-debug.apk`. This is a review APK, not a signed public release.

- API 36 headless emulator: all 7 connected tests passed, including populated Room 1→2 upgrade preserving an existing completion payload/note and experiment persistence after reopening the database. Existing storage, workers, journal provider, notification and language tests passed.
- Both production and prototype APKs installed with `adb install -r` and cold-launched successfully. No data-clearing command or display capture was used.
- Breathing lifecycle host test verifies stop on `ON_PAUSE`, no automatic restart on resume, and explicit cancellation. Navigation round trips include the new technique details, experiment activity/record routes, saved experiments and breathing.
- Production APK SHA-256: `5BB92A2115FC88BB4C0CF084325145917B27F1F2360A01C6ABC05FEB7D265DD2`.

## Remaining limits

Only one experiment can be unfinished at once; history retains multiple records. Prediction's asynchronous flow currently reaches Applied through repeated real use but does not award Integrated combination credit. The prototype uses an independent atomic local adapter, not production Room. Automated lifecycle and semantic tests do not establish spoken TalkBack quality or device-wide visual fidelity; the manual checklist remains binding. New-screen end-to-end manual walkthroughs, native-language review and the existing narrow history-calendar columns at 2x are not signed off. BLUF/Communication remains deferred.

- A real-Room Prediction ViewModel test also verifies queued preparation edits, freezing, later-day recreation, recoverable load failure/retry, evidence completion and read-only completed predictions.
