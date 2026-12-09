# Functional requirements

## Usability follow-up (2026-12-07)

FR-10/11: the optional Unlock all techniques preference grants immediate manual access without curriculum or progress changes. FR-36 includes this default-off Program setting. Breathing remains an independent support tool: gentle no-hold pacing or four-phase Box Breathing, with no training credit.

Each requirement links to the document that specifies it fully. `FR-` ids are referenced by issue acceptance criteria and by the test matrix.

## Daily training plan

- **FR-01** The app generates a local daily plan for each calendar day the user opens it. `docs/engine/01-training-plan-engine.md`
- **FR-02** Generation is idempotent and deterministic: the same inputs always produce the same plan, and the plan for a given day is stable once generated.
- **FR-03** A plan contains exactly one program (or combination) activity, exactly one reflection, at most one optional secondary activity, and zero or more due reviews (capped by pace).
- **FR-04** Each activity carries: technique, exercise type, source, day part, resolved copy, estimated duration, state, optional flag, and - once done - a result.
- **FR-05** `programDay` advances by exactly one when a day completes, and never on an abandoned day.

## Exercise lifecycle

- **FR-06** States: `SCHEDULED`, `AVAILABLE`, `IN_PROGRESS`, `SNOOZED`, `COMPLETED`, `SKIPPED`, `EXPIRED`. Transitions are exhaustively specified in `docs/engine/00-exercise-state-machine.md`.
- **FR-07** An invalid transition is a no-op, never a crash.
- **FR-08** In-progress work is autosaved as a draft and restored after process death.
- **FR-09** An activity may be snoozed once to a later time the same day.

## Technique unlocks

- **FR-10** A technique unlocks when `programDay` reaches its `introDay`. There is no performance gate. `docs/engine/04-unlock-rules.md`
- **FR-11** Locked techniques are visible and openable in the library, showing the day they unlock.
- **FR-12** The plan engine never emits a locked technique.

## Exercise completion

- **FR-13** Completion captures: timestamp, duration, an optional difficulty rating (Easy / Okay / Hard), an optional note, and a type-specific structured result.
- **FR-14** Completing the first instance of a technique sets mastery to `MET`.
- **FR-15** Completing a review-eligible exercise schedules a review.
- **FR-16** Completing every non-optional activity completes the day and advances the program.

## Spaced repetition

- **FR-17** Review intervals are a fixed five-stage ladder: 1, 4, 9, 21, 60 days. `docs/engine/02-spaced-repetition.md`
- **FR-18** Recall is self-graded three ways, which reset, repeat, or advance the stage.
- **FR-19** The previous answer is not revealed before the user submits their attempt.
- **FR-20** Overdue reviews are due exactly once, with no penalty and no pile-up multiplier.

## Progress

- **FR-21** Progress is derived on read from the activity log; no progress value is stored. `docs/engine/03-mastery-and-progress.md`
- **FR-22** Technique mastery is `Met / Practiced / Applied / Integrated` with the thresholds in that document.
- **FR-23** Skill level is `Starting / Building / Steady / Strong` over a trailing 14-day window.
- **FR-24** Only completed activities, focus minutes and completed reviews count. Opening the app counts for nothing.
- **FR-25** No streak, points total, or program-completion percentage appears anywhere.

## Reminders

- **FR-26** Local reminders for morning training, the optional focus block, and the evening reflection, plus optional habit-stack nudges. `docs/engine/06-workmanager-strategy.md`
- **FR-27** At most one nudge per day part.
- **FR-28** A reminder is never posted for something already done, or while the app is in the foreground.
- **FR-29** Scheduling uses WorkManager with inexact timing. No exact alarms.
- **FR-30** The app is fully functional with notifications denied.

## Focus sessions

- **FR-31** A focus session survives backgrounding, screen-off and process death, and does not drift. `docs/engine/05-timer-lifecycle.md`
- **FR-32** Pause, resume, +5 minutes and early end are supported; an early end under 60 seconds records nothing.
- **FR-33** A running session holds a foreground service with a countdown notification.

## History

- **FR-34** Users can review previous exercises, focus sessions, reflections and technique practice, by month and by day.
- **FR-35** Days with no training are shown as rest days, not hidden.

## Settings

- **FR-36** Theme (System / Light / Dark), reminder toggles, morning and evening times, daily time budget, program pace, focus areas, learning topics, and an optional local display name.
- **FR-37** Journal export to Markdown, shared or saved locally. `docs/data/03-journal-export-format.md`
- **FR-38** Two-tier reset: "Reset program" and "Erase everything", each confirmed and each naming exactly what it removes. ADR-0014.

## Content

- **FR-39** The technique catalog and curriculum are bundled, versioned assets. ADR-0005.
- **FR-40** A content update reconciles unlock state without regenerating past days or re-locking met techniques. ADR-0015.

## Constraints that are requirements

- **FR-41** Every training interaction works with no network via touch/keyboard. Optional voice requires a usable recognizer (on-device, or a consented system/user-chosen provider per ADR-0022) and language model; unavailable voice never blocks training. The app declares no `INTERNET` permission.
- **FR-42** No account, no backend, no subscription, no AI dependency.
- **FR-43** No user-authored text is ever logged or transmitted.

## Voice input (milestone 012)

- **FR-44** Explicit push-to-talk dictation in Feynman, Premortem, Reflection, Eisenhower/2-minute task entry, Habit stacking and other appropriate exercise free-text fields inserts editable final text; dictation never executes commands. [UX contract](../ux/10-voice-input.md).
- **FR-45** Support `AddItem(text)`, `CompleteItem(query)`, `StartFocus(duration?)`, `PauseFocus`, `ResumeFocus`, `EndFocus`, `CompleteCurrentExercise`, `ShowCurrentRecommendation` using existing contexts/business rules; no global task store or inbox.
- **FR-46** A deterministic EN/RU/DE/ES parser extracts arguments; no AI, conversation, background listening or hotword. Recognition follows the selected app language.
- **FR-47** Ambiguous/destructive actions require confirmation. Unsupported, invalid and out-of-context commands change nothing; recognition cannot write Room or bypass use cases.
- **FR-48** Listening, optional partial/final transcript, failure, permission, service/language unavailable, ambiguity, confirmation and cancellation states remain accessible, localised and consistent with `design/`.
- **FR-49** Select the recognizer as ON_DEVICE → usable SYSTEM DEFAULT → USER-SELECTED INSTALLED PROVIDER → UNAVAILABLE (ADR-0022, amended 2026-09-28). Anything but on-device needs explicit, locally stored, revocable consent that says the provider may process audio remotely; installed providers are picked by the user from a list and named in the consent. Never pre-select, never use the assistant app as an implied default, never fall through silently. Request microphone permission on explicit use and preserve manual input on denial/unavailability.

## Mindset & Two-Minute Rule (ADR-0025, issue 017)

- **FR-50** The Two-Minute Rule separates preparation from execution: exactly two editable/removable tasks, no timer before an explicit Start, one two-minute countdown per task, early completion, a neutral expiry that never marks a task done, Continue, Finish and Skip. State, including unfinished input and a running deadline, survives backgrounding and process recreation.
- **FR-51** A sixth skill, Mindset & Resilience, contains Morning Intention, Evening Visualization, Journal of Positive Moments and Reframing Your Reaction as full template exercises on Days 17–20, available in the library, Train catch-up, History, export, reset and Unlock all, in all four languages.
- **FR-52** Mindset exercises are optional and skippable, add no mandatory daily activity or reminder, impose no quota, and make no manifestation, luck, subconscious or guaranteed-outcome claims; they are not presented as treatment.
- **FR-53** Today's saved Morning Intention appears read-only in that evening's Daily Reflection without adding a step.
