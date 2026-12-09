# Test matrix

Per-area coverage. Each row names the subject, the test type, the file, and the issue that must deliver it.

Legend: **U** unit (JVM), **R** Robolectric, **C** Compose UI, **I** instrumented integration.

## Voice input (new milestone 012, not historical detailed issue 012)

These are test requirements for future implementation, not tests added by this documentation change. Use an injectable fake recognizer for deterministic CI; real microphone/service checks belong to device QA.

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| Eight commands and documented aliases in EN/RU/DE/ES; original arguments; anchored matching; unsupported/negated/chained inputs, empty arguments and trailing garbage | U | `VoiceCommandParserTest` | Milestone 012 |
| Omitted duration; digits/number words in four languages; minute variants; setup choices/suggestions; malformed, zero, negative, fractional, overflow, multiple and unavailable durations never default/round silently | U | `VoiceDurationTest` | Milestone 012 |
| Exact/partial query, duplicate exact labels, multiple/no match, already-done items, current-list scope; partial/duplicate matches require confirmation | U | `VoiceItemMatchingTest` | Milestone 012 |
| API 26-30, missing service/model, unsupported language, busy/timeout/no-match/error, missing partials, stop/cancel/destroy, duplicate/late callbacks and competing alternatives | R | `VoiceRecognitionTest` | Milestone 012 |
| First-use request, denial, permanent denial/settings, revocation; no onboarding prompt, unbound default-platform recognizer, automatic retry or blocked manual input | R/C | `VoicePermissionTest` | Milestone 012 |
| ADR-0022 chain: on-device used without consent; system default only when selected and resolvable, after consent; picker with no pre-selection; named consent stores only on accept; Not now stores nothing; chosen provider gone/bind error/no answer in 8 s is cleared and re-asked with no fall-through; choices persist and are revoked/changed in Settings; no service is unavailable | U/R/C | `VoiceProviderTest`, `YouViewModelTest` | ADR-0022 amendment (2026-09-28) |
| Caller audio: API 33+ external provider gets `EXTRA_AUDIO_SOURCE` with 16 kHz/mono/PCM16; on-device and API < 33 do not; audio closes on result/error/cancel/release/timeout and Stop ends it; mic failure and competing capture fail without switching; provider-side permission error; unsupported vs missing language states; no file-backed audio or variable logging | U/R/C | `VoiceCallerAudioTest` | ADR-0022 caller audio (2026-09-28) |
| Offline recogniser: order on-device → offline → system → selected; missing model falls through per language; no consent/caller audio/platform recogniser for offline; partial/final through the unchanged controller; stop/cancel/trim reach the engine; model load failure reported and next tap falls through; grammar only for fixed-phrase contexts, kept on retry, every phrase accepted by the parser; Vosk JSON parsing; only `VoskSpeechEngine` imports Vosk, no file audio or variable logs | U/R | `VoiceOfflineTest` | Milestone 013 |
| Model store: pinned import by checksum, persistence, unknown/unsafe/incomplete archives rejected, unreadable URI, tamper check, remove, damage, Play download only on request, progress/Wi-Fi/failure states, pack folder install; catalog equals build pins; on-demand pack per language | U | `AndroidVoiceModelStoreTest`, `VoiceModelCatalogTest` | Milestone 013 |
| Settings offline model: actions reach the store, nothing automatic; sheet offers Download only with Play, Import with the exact file, Remove when installed, progress | R/C | `YouVoiceModelTest`, `OfflineModelSheetTest` | Milestone 013 |
| Merged manifest permissions equal the reviewed set (no `INTERNET`, Play Asset Delivery's data-sync service) | R | `OfflineTest` | Milestone 013 |
| Select/Confirm/Cancel/Back, EndFocus and valid exercise completion; changed/deleted target or draft, duplicate confirm, background/locale change cannot execute stale action | C/R | `VoiceConfirmationTest` | Milestone 012 |
| Every target, caret/selection insertion once, editing/autosave, partial preview, caps, cancel, changed field/text/selection; command-looking dictation never executes | C/R | `VoiceDictationTest` | Milestone 012 |
| App vs device language, Match device, regional limitation, missing model, switch while listening/confirming; next-session locale and saved-text preservation in four languages | R/C | `VoiceLocaleTest` | Milestone 012 |
| Default/specified start, missing setup/task, unlock gates, active-session protection, pause/resume/confirmed end, under-60-second rule, natural completion race, restore and single completion through controller | R | `VoiceFocusIntegrationTest` | Milestone 012 |
| Existing add/complete actions; no Eisenhower completion/global inbox; required fields, checklist threshold, review grading and combination gates; recommendation equals Today hero including rest/day-complete | R | `VoiceExerciseIntegrationTest` | Milestone 012 |
| Speech sentinels never reach logger/event log; uncommitted transcripts/alternatives/arguments never reach saved state/export; accepted text follows normal draft/result/export rules; no audio storage, network access, unconsented fallback or background capture | U/R | `VoicePrivacyTest` | Milestone 012 |
| Domain/recognizer boundaries, four-locale copy/examples, TalkBack/Switch Access semantics, large-text states | U/C | Extend `ArchitectureTest`, translation and accessibility tests | Milestone 012; full sweep 009 |

010 includes these in regression/goldens; 011 checks real recognition and unavailable/denied paths on release devices. Sections below retain historical detailed numbering.

## Domain engines

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| All 42 state-machine transitions | U | `ActivityStateMachineTest` | 009 |
| Availability rules per day part | U | `ActivityStateMachineTest` | 009 |
| Day rollover: expiry, abandoned vs complete | U | `DayRolloverTest` | 009 |
| Plan: Day 1 fixture exact match | U | `GenerateDailyPlanUseCaseTest` | 011 |
| Plan: Day 2 practice-prompt rule | U | same | 011 |
| Plan: Day 9 review displaces the optional | U | same | 011 |
| Plan: Day 14 combination | U | same | 011 |
| Plan: idempotence, determinism x100 | U | same | 011 |
| Plan: review cap per pace | U | same | 011 |
| Plan: never emits a locked technique (1 000 days) | U | same | 011 |
| Plan: Day 15+ generation, all paces | U | same | 011 |
| Unlock set for days 1..20 | U | `UnlockRulesTest` | 010 |
| Unlock never reverses on an abandoned day | U | same | 010 |
| Review ladder: each grade from each stage | U | `ReviewSchedulerTest` | 012 |
| Review: retirement at stage 4 + SOLID | U | same | 012 |
| Review: 90-day overdue is due once | U | same | 012 |
| Review: due ordering with mixed overdue | U | same | 012 |
| Mastery truth table incl. 14-day boundary | U | `MasteryTest` | 013 |
| Mastery: INTEGRATED overrides | U | same | 013 |
| Skill level: every artboard row | U | `SkillLevelTest` | 013 |
| Skill level: every threshold, both sides | U | same | 013 |
| Progress window across month end, DST, empty DB | U | `ProgressSummaryTest` | 013 |
| Completion effects 1-7 | U | `CompleteActivityUseCaseTest` | 014 |
| Day completion idempotence | U | same | 014 |
| Program advance exactly once | U | `AdvanceProgramDayUseCaseTest` | 014 |
| Focus timer remaining, pause, extend, restore | U | `FocusTimerStateTest` | 021 |
| Focus timer: backward clock jump | U | same | 021 |
| Focus timer: <60 s end records nothing | U | same | 021 |

## Data

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| Entity / domain round-trip, all aggregates | U | `MapperTest` | 006 |
| Corrupt `resultPayload` yields `result = null` and logs | U | `ResultPayloadTest` | 006 |
| Every `ActivityResult` subtype round-trips | U | same | 006 |
| Copy resolution from `copyKey` + args | R | `CopyResolverTest` | 006 |
| Preferences: defaults, round-trip, unknown enum, IOException | R | `DataStorePreferencesRepositoryTest` | 007 |
| Catalog: all eight validations | U | `CatalogValidationTest` | 008 |
| Catalog: forbidden change detection | U | `CatalogCompatibilityTest` | 008 |
| Content reconciler idempotence and no re-lock | U | `ContentReconcilerTest` | 008 |
| Room schema v1 opens and seeds | I | `DatabaseCreationTest` | 006 |
| Migration per version step | I | `MigrationTest` (from schema 2; none exists while version 1 is the only schema) | (each schema change) |
| Schema version, exports and `IteraMigrations.ALL` agree; a version without its migration fails | R | `SchemaMigrationGuardTest` (+ CI `git diff --exit-code -- app/schemas`) | 039 |
| Journal export golden file | U | `MarkdownJournalWriterTest` | 035 |
| Journal export: empty DB, special characters | U | same | 035 |

## ViewModels

One per screen. Each covers: initial state, every event, the error path, the empty/first-run path.

| ViewModel | Test | Issue |
| --- | --- | --- |
| `OnboardingViewModel` | `OnboardingViewModelTest` | 016 |
| `TodayViewModel` | `TodayViewModelTest` | 017 |
| `ExerciseRunnerViewModel` | `ExerciseRunnerViewModelTest` | 018 |
| `FocusViewModel` | `FocusViewModelTest` | 021 |
| `EisenhowerViewModel` | `EisenhowerViewModelTest` | 022 |
| `FeynmanViewModel` | `FeynmanViewModelTest` | 023 |
| `PremortemViewModel` | `PremortemViewModelTest` | 024 |
| `HabitStackViewModel` | `HabitStackViewModelTest` | 025 |
| `ReviewViewModel` | `ReviewViewModelTest` | 026 |
| `CombinationViewModel` | `CombinationViewModelTest` | 027 |
| `ReflectionViewModel` | `ReflectionViewModelTest` | 019 |
| `DayCompleteViewModel` | `DayCompleteViewModelTest` | 020 |
| `TrainViewModel` | `TrainViewModelTest` | 028 |
| `LibraryViewModel` | `LibraryViewModelTest` | 029 |
| `TechniqueDetailViewModel` | `TechniqueDetailViewModelTest` | 030 |
| `ProgressViewModel` | `ProgressViewModelTest` | 031 |
| `HistoryViewModel` | `HistoryViewModelTest` | 032 |
| `YouViewModel` | `YouViewModelTest` | 034 |

## Compose UI

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| Every design-system component, light + dark | C | `ComponentTest` (assertions, not screenshots) | 004 |
| Onboarding: 3 steps, max-2 selection, continue with zero | C | `OnboardingScreenTest` | 016 |
| Today: hero per source, checklist states, counter | C | `TodayScreenTest` | 017 |
| Today: practice-prompt tap completes in place with undo | C | same | 017 |
| Today: day-complete state | C | same | 020 |
| Exercise: intro -> run -> result chrome | C | `ExerciseRunnerScreenTest` | 018 |
| Template: each block type renders and edits | C | `TemplateBodyTest` | 018 |
| Focus: controls, ring, end confirmation | C | `FocusScreenTest` | 021 |
| Eisenhower: select then place, auto-advance, all-sorted | C | `EisenhowerScreenTest` | 022 |
| Feynman: word-count gate, step 2, no AI panel | C | `FeynmanScreenTest` | 023 |
| Review: previous answer absent before reveal | C | `ReviewScreenTest` | 026 |
| Reflection: three steps, skip tonight | C | `ReflectionScreenTest` | 019 |
| Library: filter, locked rendering, sort order | C | `LibraryScreenTest` | 029 |
| Technique detail: locked vs unlocked | C | `TechniqueDetailScreenTest` | 030 |
| Progress: no streak/points/percentage strings | C | `ProgressHonestyTest` | 031 |
| History: month bounds, rest-day row | C | `HistoryScreenTest` | 032 |
| You: every toggle writes, reset dialogs | C | `YouScreenTest` | 034 |
| Tab switching keeps back stacks; re-tap pops to root | C | `NavigationTest` | 015 |
| Full-screen routes hide the bottom bar | C | same | 015 |

## Integration

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| Onboarding -> Day 1 plan exists | I | `FirstRunIntegrationTest` | 016 |
| Complete exercise -> mastery MET -> row filled | I | `DailyLoopIntegrationTest` | 018 |
| Complete all -> day complete -> program advances | I | same | 014 |
| Five-day gap -> no advance, same curriculum day | I | `GapIntegrationTest` | 014 |
| Feynman Day 6 -> review due Day 7 | I | `ReviewIntegrationTest` | 026 |
| Combination day -> INTEGRATED for each technique | I | `CombinationIntegrationTest` | 027 |
| Reset program: what is deleted and kept | I | `ResetIntegrationTest` | 034 |
| Erase everything: returns to first run | I | same | 034 |
| `DailyPlanWorker` twice -> one row | I | `WorkerIdempotencyTest` | 033 |
| Each suppression rule posts nothing | I | `NotificationSuppressionTest` | 033 |
| Reminder cancelled on completion | I | same | 033 |
| Focus timer survives process kill | I | `FocusTimerServiceTest` | 021 |
| Deep link from each notification | I | `DeepLinkTest` | 033 |

## Localisation

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
Ownership follows D-15: each test belongs to the issue that builds the thing it covers. Issue 041 audits that they exist and pass.

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| `AppLanguage.set` / `current` round-trip for each tag | R | `AppLanguageTest` | 002 |
| Date, time, month, weekday and first-day-of-week per locale | U | `LocaleFormattingTest` | 002 |
| Russian standalone month names (`LLLL`) | U | same | 002 |
| 12/24-hour rendering follows the system preference | U | same | 002 |
| Per-language glyph coverage of the bundled fonts | U | `FontCoverageTest` | 003 |
| Cyrillic locale resolves to Inter / Inter Tight | U | same | 003 |
| User-authored text styles resolve to Inter in every locale | U | same | 003 |
| `LanguageSheet` lists, names and applies each language | C | `LanguageSheetTest` | 004 |
| Technique content present in all four locales | U | `CatalogValidationTest` | 008 |
| Language change re-renders immediately, from both entry points | C | `LanguageSwitchTest` | 016, 034 |
| Language persists across an activity recreate | C | same | 034 |
| Every key exists in all four locales | U | `TranslationCompletenessTest` | 041 |
| Plural categories per language (ru: one/few/many/other) | U | `PluralCategoryTest` | 041 |
| No non-positional format argument | U | `NoConcatenationTest` | 041 |
| Every screen renders in en/ru/de/es with no truncation or missing glyph | C | `LocalizedRenderTest` | 041 |
| History re-renders correctly after a language change | I | `LanguageHistoryTest` | 041 |

## Visual fidelity

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| Every screen matches its golden, light and dark | Golden | `ScreenGoldenTest` | 039 |
| Every screen matches its golden at `fontScale 2.0` | Golden | same | 039 |
| Every screen matches its Russian golden (light, default scale) | Golden | same | 039 |
| Every design-system component matches its golden | Golden | `ComponentGoldenTest` | 039 |
| Voice states (panels in normal and always-dark hosts, command sheet, Settings voice section and sheets) match their goldens | Golden | `VoicePanelGoldenTest`, `VoiceSheetGoldenTest` | Milestone 012 / 010 |
| Per-screen element presence and order | C | each screen's test | per screen |
| Side-by-side comparison against `design/` | Manual | recorded in the issue | per screen |

## Cross-cutting guarantees

| Subject | Type | Test | Issue |
| --- | --- | --- | --- |
| Layer boundary rules (7) | U | `ArchitectureTest` | 002 |
| No hex literal outside the theme | U | same | 003 |
| No ambient time outside the clock | U | same | 002 |
| No streak/points/percentage language | U | `NoStreakLanguageTest` | 031 |
| No user text reaches the logger | U | `NoUserTextLoggedTest` | 036 |
| Every table assigned a reset tier | U | `ResetCoverageTest` | 034 |
| No `INTERNET` permission in the merged manifest | U | `OfflineTest` | 001 |
| Every screen at `fontScale 2.0`, no English word split across lines | C | `FontScaleTest` | 037 |
| Every screen has a content description for each control | C | `AccessibilityAuditTest` | 037 |
| Pseudo-locale `en-XA` / `en-XB` render | C | `PseudoLocaleTest` | 041 |

## Coverage gate

`domain` at 85 % lines, enforced in CI (issue 039). No gate elsewhere.

## Milestone 015 expansion

- Catalog: sixteen IDs, 4/3/2/4/3 skills, original compatibility snapshot, authored 15/16 and original Day 14 combination.
- Upgrade: reconciliation at Days 1/7/14/15/16/30, preserved stored plans, additive populated Room 1→2 migration and database reopen.
- Exercises: Environment Design requires an applied change; prediction preparation is frozen, survives a later day, and earns no credit. All four outcome types earn equal, exactly-once completion; concurrent duplicate submissions retain one activity.
- Data: experiment history, four-language paired journal export and both reset tiers.
- UI: prediction preparation/ready/comparison/result; Environment Design; breathing idle/running. Existing headless locale/theme/large-text audit and golden matrix applies.
- Manual release gate: owner reviews both themes, four languages, 2x text, keyboard/scrolling, TalkBack labels/order/live announcements, motion disabled and interruption behavior on a device. Synthetic renders do not close these checks.

## Milestone 017 (ADR-0025)

- Two-Minute Rule: preparation edit/remove/pending-input restore without a running clock; explicit start; deadline restored after recreation; expiry is not completion; finish strips metadata; skip gives no credit; voice cannot complete a task that is not running (`MindsetPracticeTest`, `VoiceExerciseIntegrationTest`).
- Mindset: four flows persist, restore, complete and appear in History; optional fields and no quota; visualization timer starts only explicitly; cross-day library resume; morning intention in reflection (`MindsetPracticeTest`).
- Engine: Day 17–20 slot placement and one reflection (`GenerateDailyPlanUseCaseTest`); version-4 upgrade keeps plans/progress and unlocks reached days (`ExpansionTest`); 20 IDs, 4/3/2/4/3/4 skills (catalog, unlock, library tests).
- UI goldens: MorningIntention, EveningVisualization, PositiveMoments, ReframingReaction, TaskPreparation, TaskRunning, TaskExpired in all five variants.
- Manual gate: device walk-through, spoken TalkBack, soft keyboard, expiry after real process death, native-speaker review.
