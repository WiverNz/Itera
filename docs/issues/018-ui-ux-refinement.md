# Itera - Milestone 018: UI/UX refinement

## Goal and companion specification

Make Itera feel like a polished, modern, calm productivity application. Preserve its warm minimalist identity, but improve visual hierarchy, compactness, typography, spacing and the use of color throughout the application.

Read this file together with [`docs/proposals/ui-refinement/color-palette.md`](../proposals/ui-refinement/color-palette.md). That companion specification defines the target light and dark palettes, skill colors, semantic colors, button states, typography and geometry. This document defines the screen-level changes and implementation scope. Use both as a single specification. Small adjustments to the proposed design tokens are acceptable for readability, contrast or localization; explain any deviations in the final report.

Before editing, read `AGENTS.md`, `CLAUDE_START_HERE.md`, the current UX and design-system documentation, and the relevant production and prototype code. Inspect the working tree and preserve any existing uncommitted changes, including milestone 017 fixes. Do not revert or overwrite unrelated work.

Proceed with implementation, not just an audit or proposal.

## 1. Shared components and button hierarchy

The current almost-black filled buttons dominate the light theme, especially when multiple buttons are stacked together. Replace this visual pattern across the application, not only on individual screens.

- Use the global sage-green accent for general primary actions, and the relevant skill accent for primary actions within a specific technique where appropriate.
- Use filled buttons for the principal action of a screen or exercise step: Start, Continue, Finish, etc.
- Use tonal, outlined or text actions for secondary actions such as Add, Edit, Cancel and Skip, according to their importance.
- Use compact navigation rows or cards for destinations and technique selections, not full-width filled primary buttons.
- Provide consistent default, pressed, selected, focused and disabled states using semantic theme tokens.
- Reduce oversized labels, heights and excessive corner rounding while keeping comfortable touch targets. Buttons must grow for longer text instead of clipping it.
- Preserve meaningful destructive-action styling. Skipped and unfinished activities must not look like errors.
- Reuse the existing icon system and shared components. Avoid introducing a separate styling implementation for each screen.

Apply the palette companion's contrast requirements and both theme variants, including system bars, dialogs, bottom sheets and inputs.

## 2. Today screen

### Current problems

The greeting and daily training card take up too much vertical space. The technique icon occupies a separate large row, and large text, padding and the primary button push the daily schedule below the visible area.

### Target layout

- Use a compact greeting and keep the program day visible. Allow them to reflow on smaller screens or with larger fonts.
- Keep the daily training card as the primary content, with clear distinction from the schedule.
- Place the technique icon next to its name in a skill-tinted container.
- Group the technique title, duration and skill category logically.
- Preserve the existing short description and new-technique status, but reduce unnecessary whitespace and visual weight.
- Use a skill-accented primary action, following the companion palette.
- Keep the daily schedule visible as early as possible without removing information or forcing content into a fixed height.
- Show daily completion as a readable count, such as 0 of 3, and a subtle progress indicator reflecting the actual existing state.
- Use compact activity rows with an icon or status indicator, title, time/duration or action hint, and a chevron when the row navigates.
- Clearly differentiate pending, active, completed and skipped states using both text or icons and color. Preserve the existing activity interaction semantics.

Do not change daily scheduling, time-dependent greetings, activity selection, completion or progression logic.

## 3. Train screen: New techniques to explore

### Current problems

The section shows six large almost-black buttons with little or no separation. Navigation choices look like competing primary actions and form a visually heavy block.

### Target layout

Replace the filled buttons with a compact, reusable technique navigation list:

- Existing technique-specific icon in a softly tinted skill-colored container.
- Technique name, with natural wrapping for longer translations.
- Optional existing short description or duration only when it adds useful context without clutter.
- Subtle navigation chevron.
- Neutral or softly tinted surfaces, moderate rounding and consistent spacing between rows.
- A shorter, friendly section heading and concise supporting text. Suggested heading: `Explore new techniques` in English and `Попробуй новое` in Russian; use natural German and Spanish equivalents.
- Clear spacing between the preceding section, this section, and the Library entry.

Preserve the existing eligibility rules, order, destinations, and all technique entries. Do not hardcode a list of six items: render the actual eligible techniques from the existing data. Maintain production/prototype parity, including the section introduced during milestone 017.

Reuse this navigation pattern for related techniques and other technique lists wherever appropriate, without removing existing metadata or actions.

## 4. Technique detail screen

### Introduction and explanation

- Present the technique icon, name, category and short description as a coherent group.
- Make the practical explanation, example and instructions easy to scan. Preserve their meaning and avoid duplicating content.
- Use neutral surfaces for long text, rather than large blocks of saturated color.

### Mastery card

The current four progress segments are visually disconnected from their labels. In Russian, for example, the fourth stage wraps onto a separate line.

- Redesign the mastery card so each stage label is clearly associated with its state.
- Prefer a compact vertical list of stages if the horizontal layout cannot accommodate all supported languages. If retaining a horizontal indicator, ensure it communicates progress without relying on misaligned labels.
- Retain the four existing stages and their localized names: Introduction, Practice, Application and Integration (use actual repository terminology).
- Clearly distinguish completed, current, future and not-started states. Do not introduce lock indicators or additional progression requirements unless they already exist in the engine.
- Use the relevant skill accent for actual progress, with neutral colors for future stages.
- Display practice count and practice-day count as separate readable statistics with meaningful localized labels.
- Keep the component compact; do not make a small amount of information unnecessarily tall.
- Preserve all existing calculations, levels, thresholds and statistics.

### Actions, practice and related techniques

- Apply the new primary button style to Practice now.
- Improve the visual structure of practice history and empty states.
- Use compact technique rows for related techniques instead of oversized pills.
- Maintain clear section spacing and preserve navigation and all existing information.

## 5. Application-wide visual review

Apply the revised shared design system consistently to the other screens. Focus on real inconsistencies rather than redesigning working flows for their own sake.

| Area | Focus |
|---|---|
| Train and Library | Technique rows, skill filters, spacing, category accents, clear navigation hierarchy |
| Exercise preparation and active exercises | Clear primary/secondary actions, inputs, prompts, task lists, timers and compact layouts |
| Completion and Daily Reflection | Clear answer states, readable selected suggestions, distinct Finish and Skip actions |
| Breathing exercises | Calm theme-aware visuals, readable phases and timer, distinct start/stop/exit actions |
| Progress and statistics | Readable numbers, clear labels, consistent progress indicators and semantic colors |
| History and details | Compact entries and readable localized question/answer grouping; preserve blank/duplicate answer handling from milestone 017 |
| Profile and Settings | Consistent settings rows, switches, section headings and destructive actions |
| Onboarding | Consistent typography, action hierarchy and spacing; preserve the existing flow |
| Dialogs, sheets and empty states | Theme-aware surfaces, clear titles, readable text and appropriate action priority |
| Bottom navigation | Clear selected state with a restrained accent, readable labels and consistent icon sizes |

Across all screens:

- Remove unnecessary visual heaviness and oversized elements.
- Use color meaningfully rather than coloring every surface.
- Standardize margins, paddings, section gaps, text styles, icon sizes and corner radii using central tokens.
- Allow natural scrolling and text wrapping. Respect system insets and accessibility font scaling. Avoid clipping content behind navigation or system bars.
- Preserve the established visual identity and avoid unnecessary gradients, shadows or decorative elements.
- Review existing localized strings where labels are visually awkward. Keep translations natural and consistent across English, Russian, German and Spanish. Do not rewrite unrelated technique content.

## 6. Implementation sequence

1. Inspect the existing theme, design tokens and reusable components in both applications.
2. Implement the companion palette and the revised visual hierarchy centrally in the design prototype.
3. Refine the three priority areas: Today, Train's new-technique section and technique details.
4. Apply the same design system and relevant layouts to production and propagate shared visual improvements throughout both applications.
5. Update the design system and UX documentation with the implemented tokens, component roles, layouts and any necessary deviations.

Complete both applications in this milestone. Do not stop after the prototype or ask for approval between implementation stages. The owner will review the actual result on a physical Android device.

## 7. Scope and constraints

- This is a visual and usability refinement milestone, not a feature or architecture milestone.
- Preserve all 20 techniques, six skills, exercise flows, scheduling, unlocking (including unlock-all), mastery, reminders, statistics and history.
- Preserve existing user data, settings, persistence, timers and voice input.
- Preserve all previously implemented bug fixes and accessibility behavior.
- Maintain light/dark theme support and all four existing languages.
- Do not introduce hardcoded user-facing strings or screen-specific copies of theme colors.
- Use existing dependencies and icon infrastructure. Avoid new dependencies and unrelated refactoring.
- Keep production and prototype visually synchronized.
- Follow repository conventions. Do not alter unrelated files or Git history.

## 8. Lightweight verification only

The owner explicitly wants to evaluate the new design personally. Prioritize implementation and visual consistency over exhaustive automated validation.

- Compile the production application and the design prototype.
- Run focused tests only where changed components affect existing behavior.
- Update directly affected screenshot baselines using the established repository workflow, if necessary. Do not change unrelated baselines or conceal regressions.
- Do not spend time on extensive emulator sessions, exhaustive screenshot inspection across all configurations, repeated full regression/coverage runs, or extensive TalkBack, keyboard and process termination tests.
- Do not disable tests, lower coverage requirements or weaken CI configuration. If repository instructions impose mandatory checks, follow them or clearly identify which checks remain outstanding.
- Do not claim that manual, device or accessibility verification was performed when it was not.

## 9. Completion report

Provide a short report covering:

- Main visual changes, including button hierarchy and the three priority screens.
- Actual palette and any deviations from the companion specification.
- Shared components and other screens updated in both applications.
- Documentation and directly affected screenshot baselines updated.
- Build and focused test results, including checks not performed.
- Any remaining issues or visual decisions for the owner to assess.

Do not commit, push, publish or create a release without explicit approval.

---

## Implementation record (2026-12-09)

**Status: implemented in production and the prototype; owner device review outstanding.** Verification was lightweight by request (section 8).

### What changed

- **Palette and tokens** (`theme/Color.kt`, `Theme.kt` in both apps): the companion palette applied as specified, including skill accents/containers and semantic colours, plus `onAccent`, `accentPressed`, `onAccentSoft`, `selected`, `disabledBg`/`disabledFg`. Material `ColorScheme` maps `primary` to the sage accent, so dialogs, sheets, the time picker and inputs follow the theme. `SkillColors` gained `accent` and `onAccent`.
- **Type and geometry**: screen titles 28, technique titles 24, section headings 20, button labels 16, eyebrow 12; buttons radius 14, min height 52; icon tiles radius ≈12; main cards radius 20.
- **Action hierarchy**: `IteraButton` kinds `Primary` (sage, or the skill accent on a technique's screens via `SkillActions`), `Secondary` (tonal), `Outlined`, `Ghost`, `Danger`, with pressed and disabled states. No filled near-black controls remain; selected chips, matrix items and radio dots use the sage tokens; Cancel/Discard beside a primary are outlined; reset/erase confirmation and removing the offline voice model are `Danger`.
- **Today**: compact greeting with the day pill, training card with the icon beside the name and duration/skill under it, skill-accented start button, "N of M done" with a 4 dp progress bar, neutral dash for skipped rows.
- **Train**: "Explore new techniques" ("Попробуй новое", "Neues ausprobieren", "Prueba algo nuevo") as compact `TechniqueNavRow`s from the existing eligible list; 24 dp section spacing.
- **Technique detail**: grouped header, explanation on a neutral card, vertical mastery stages with a "Current" marker, separate Practices / Practice days tiles, skill-accented Practice now, carded history and empty state, related techniques as navigation rows.
- **Elsewhere**: exercise intro header grouped the same way; the focus play/pause button uses the Focus accent; the bottom navigation marks the selected tab with a sage pill; voice-panel actions are 48 dp.

### Deviations from the companion specification

None in colour values: every listed pair met its contrast target as given (see `docs/ux/04-design-system.md` §1.1). `ink3` (`#A3AAA3` / `#66726A`) is an added decorative token, not used for text. Hover colours are not used (touch-only app). Typography follows the recommended ranges.

### Verification

- Strict CI command from `.github/workflows/android.yml` (`spotlessCheck lintDebug testDebugUnitTest verifyRoborazziDebug koverVerify assembleDebug`), no record flags: passed, 786 tests, 0 failed, 0 skipped.
- Prototype `assembleDebug testDebugUnitTest lintDebug`: passed.
- Golden screenshots: every fixture re-recorded (434 images) because the palette and type scale change every screen; Today, Train, technique detail (Russian) and Two-Minute preparation were inspected. The remaining images were not individually reviewed.
- Updated tests: `ColorTokenTest`, `TypeTokenTest` (new token values) and three `TodayScreenTest` counter expectations ("N of M done").
- Not performed: emulator or device runs, TalkBack, native-speaker review of the new strings.

### Final usability improvements (owner request, 2026-12-09)

- **History details** (production `HistoryResultScreen` / `resultSections`): each saved answer sits under its localized question in one compact card (question in `caption` SemiBold `ink2`, answer in `userText`). Template techniques take the question from the technique's catalog template; the dedicated exercises reuse their existing localized questions (reflection, Feynman, premortem, Eisenhower quadrants, review, habit stack, focus task). Answers saved under a block the template no longer has are still shown, without a label; internal keys are never shown. Blank answers stay hidden, and the summary line is shown only when no section already holds it. The prototype has no history detail screen, so this is production-only.
- **Two-Minute preparation** (production `PreparedTasks.kt`, prototype `TwoMinuteScreen`): the full-width "Remove task" text action is now a compact `IteraIcons.Trash` icon to the right of each task, `ink2` (muted neutral), 48 dp target, TalkBack label "Remove task: Task N of M" from the existing `task_remove_named` string. Editing and removal behaviour are unchanged.
- Verification: both apps compile; `HistoryScreenTest` (new `answersSitUnderTheirQuestionsAndNoKeysAreShown`), `MindsetPracticeTest`, `ExerciseRunnerScreenTest`, architecture and localization tests pass; `TaskPreparation` goldens (5 variants) re-recorded and `verifyRoborazziDebug` and `lintDebug` pass. No emulator run.

### Black theme (owner request, 2026-12-10)

- New selectable theme **Black** (System / Light / Dark / Black, with localized names and one-line descriptions in all four languages). Light and Dark are unchanged.
- Palette: the exact pre-018 dark values from Git history (`theme/Color.kt` before commit `855d083`), mapped onto the 018 semantic tokens; skill tints are the original dark pairs. See `docs/proposals/ui-refinement/color-palette.md` §2a.
- Implementation: `BlackColors` plus `isBlack` on `IteraColors`; `IteraTheme(dark, black)`; `Skill.colors(IteraColors)` used at every call site so all skill tints follow the theme; Material `ColorScheme`, system bars, dialogs, sheets and the always-dark focus/day-complete surfaces follow it. Persisted through the existing `ThemePreference` setting (stored by enum name, so existing preferences and the System default are unchanged).
- Prototype: `ThemeMode.Black`, the same palette and selector.
- Verification: both apps compile; `ColorTokenTest` (new `blackIsTheOriginalDarkPalette`), `EnumCoverageTest`, `DataStorePreferencesRepositoryTest` (new `blackThemeSurvivesStoreRestart`), settings, localization and architecture tests pass. A Black golden variant (`en/black`, 47 screens) was added to the screen golden set; Today and technique detail were inspected. No existing golden changed. No emulator run.

### Open for the owner

- The prototype's demo day cannot show skipped Today rows; that state exists only in production.
