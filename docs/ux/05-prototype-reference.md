# Using the prototype

`design/` is a running Kotlin + Jetpack Compose Android app. It is the primary implementation reference for every UI issue (`docs/00-source-of-truth.md` section 1).

## 1. Run it first

```
Android Studio -> File > Open -> design/
```

AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compileSdk 35, minSdk 26. It builds and runs on its own; it does not depend on the production module.

Two things make exploring it fast:

- **"Explore with demo data"** on Welcome, or **You -> Load demo data**, jumps to Day 9 with nine days of history (including a deliberate rest day), so every screen has content.
- The **language pill** on Welcome and **You -> Language & region** switch between English, Russian, German and Spanish at runtime.

Walk the whole loop once before writing any UI code: onboarding -> exercise -> result -> focus -> reflection -> day complete -> next day, then all four tabs in both themes and at least two languages.

## 2. Screen to file

| Screen | Prototype file | Composable | Issue |
| --- | --- | --- | --- |
| Theme, colours, type | `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` | `IteraTheme`, `IteraColors`, `IteraType` | 003 |
| Shared components | `ui/components/Components.kt` | 15 composables | 004 |
| Icons | `ui/components/IteraIcons.kt` | 38 `ImageVector`s | 003, 017 |
| Navigation, bottom bar | `ui/IteraApp.kt` | `IteraApp`, `Routes`, `BottomBar`, `switchTab`, `backToToday` | 015 |
| Welcome | `ui/screens/Onboarding.kt` | `WelcomeScreen`, `RisingPath` | 016 |
| Goals | `ui/screens/Onboarding.kt` | `GoalsScreen`, `OnboardingHeader` | 016 |
| Rhythm | `ui/screens/Onboarding.kt` | `RhythmScreen`, `TimeRow` | 016 |
| First week | `ui/screens/Onboarding.kt` | `FirstWeekScreen` | 016 |
| Language picker | `ui/screens/Onboarding.kt` | `LanguageSheet`, `LanguagePill`, `AppLanguage`, `RadioDot` | 041 |
| Today | `ui/screens/Today.kt` | `TodayScreen`, `HeroCard` | 017 |
| Exercise intro | `ui/screens/Exercise.kt` | `ExerciseIntroScreen` | 018 |
| 2-minute rule | `ui/screens/Exercise.kt` | `TwoMinuteScreen`, `CheckCircle` | 018 |
| Exercise result | `ui/screens/Exercise.kt` | `ExerciseResultScreen`, `AnimatedCheck` | 018 |
| Focus timer | `ui/screens/Focus.kt` | `FocusScreen`, `TextControl` | 021 |
| Evening reflection | `ui/screens/Reflection.kt` | `ReflectionScreen` | 019 |
| Day complete | `ui/screens/Reflection.kt` | `DayCompleteScreen`, `DayRing` | 020 |
| Combination day | `ui/screens/Practice.kt` | `CombinationScreen`, `ChainStep` | 027 |
| Eisenhower | `ui/screens/Practice.kt` | `EisenhowerScreen`, `QuadrantBox`, `AxisLabel`, `SideLabel` | 022 |
| Feynman - explain | `ui/screens/Practice.kt` | `FeynmanScreen` | 023 |
| Feynman - reflect | `ui/screens/Practice.kt` | `FeynmanFeedbackScreen`, `FeedbackRow` | 023 |
| Review | `ui/screens/Practice.kt` | `ReviewScreen`, `IntervalLadder` | 026 |
| Premortem | `ui/screens/Practice.kt` | `PremortemScreen` | 024 |
| Habit stacking | `ui/screens/Practice.kt` | `HabitStackScreen` | 025 |
| Train | `ui/screens/Train.kt` | `TrainScreen`, `LinkRow` | 028 |
| Library | `ui/screens/Train.kt` | `LibraryScreen`, `MasteryDots` | 029 |
| Technique detail | `ui/screens/Train.kt` | `TechniqueDetailScreen` | 030 |
| Progress | `ui/screens/Progress.kt` | `ProgressScreen` | 031 |
| History | `ui/screens/Progress.kt` | `HistoryScreen` | 032 |
| Settings | `ui/screens/Profile.kt` | `ProfileScreen`, `Group`, `ValueRow`, `SwitchRow` | 034 |
| Strings, all 4 locales | `res/values*/strings.xml` | 362 strings + 4 plurals each | 008, 041 |
| Technique catalogue | `model/Model.kt` | `Technique`, `Skill`, `Program`, `Mastery` | 008 |

## 3. How to port a screen

**Planned milestone 012:** voice is not in the prototype yet. Before implementing it, run the existing inputs/actions in `Today.kt`, `Exercise.kt`, `Practice.kt`, `Reflection.kt` and `Focus.kt`. Add only the mic affordance and shared listening/transcript/failure/permission/unavailable/ambiguity/confirmation/cancel states in [voice UX](10-voice-input.md), reusing `Components.kt`, `IteraIcons.kt` and the existing sheet/dialog treatment. Update `Profile.kt` privacy copy and all four string catalogues. No new screen route or conversational surface; prototype and production changes land together in 012. This documentation pass adds no prototype code.

1. **Run the prototype screen.** Interact with it. Note what changes on tap, what animates, what is disabled and when.
2. **Read its composable end to end**, including the private helpers below it.
3. **Reproduce the layout tree** - the same containers, in the same order, with the same `Arrangement`, `Alignment`, padding and size values.
4. **Reuse the ported components** (`IteraButton`, `IteraCard`, `ScreenColumn`, `StepRow`, ...) rather than re-inlining their contents.
5. **Replace the data source.** The prototype reads `AppViewModel` directly; production reads a `UiState` produced by a real ViewModel over repositories. The composable signature changes; the layout does not.
6. **Add what the prototype omits** - loading, empty and error states, accessibility semantics, and the product rules listed in `docs/00-source-of-truth.md` section 6.
7. **Compare side by side** on one device, in light and dark, before opening the change for review.

## 4. What to change when porting

| Prototype | Production |
| --- | --- |
| `com.itera.app` | `com.wivernz.itera` |
| `AppViewModel` passed into composables | `UiState` + `(UiEvent) -> Unit` (`docs/architecture/02-state-management.md`) |
| `LocalDate.now()` / `LocalTime.now()` inline | injected `Clock` (ADR-0011) |
| `remember { mutableStateListOf(...) }` holding sample data | repository-backed state, with drafts persisted |
| `R.string.eis_task_1` style sample content | user-entered content |
| String route constants | type-safe `@Serializable` route classes (ADR-0008) - same route set, same behaviour |
| No loading / empty / error states | per `docs/ux/03-ux-states.md` |
| `rememberSaveable` countdown in `FocusScreen` | wall-clock `endsAt` + foreground service (ADR-0009) |

## 5. What must not change

Everything in `docs/00-source-of-truth.md` section 1, row 2. Concretely: if your ported screen differs from the prototype in spacing, size, radius, colour, type style, ordering, wording, placement, or in what happens when something is tapped, that is a defect - unless a product rule in section 6 required it, in which case say so in the change description.

## 6. Known prototype limitations

Do not copy these; they are scaffolding, not design.

| Limitation | What production does |
| --- | --- |
| Time pickers step by 30 minutes per tap | A Material 3 `TimePicker` in a bottom sheet |
| `Change topic` on Feynman does nothing | Opens the learning-topic picker |
| Review screen is static sample content | Real review item, hidden previous answer, grading |
| Eisenhower starts with 4 of 7 tasks pre-placed | Starts from the user's own entered tasks |
| Premortem reasons are hard-coded | User-entered, reorderable |
| `Export journal` and `Privacy` rows do nothing | Implemented (issues 034, 035) |
| No notification permission request | Requested in onboarding (issue 033) |
| No reset actions | Two-tier reset (issue 034) |
| `practicedOn` recomputes by scanning the whole log | Indexed queries (issue 013) |
| The AI coach box contains sample feedback text | Box kept, sample rows replaced by one explanatory line (D-10) |

## 7. Keeping the prototype honest

The prototype is a reference, not a dependency: production code never imports from it, and it is excluded from the production Gradle build (`settings.gradle.kts` includes only `:app`).

If a design change is agreed during implementation, change the prototype too, in the same change, so it never becomes stale. A prototype that no longer matches the app is worse than no prototype.

## Post-MVP prototype: Prediction Testing (014)

Prototype only: `ui/screens/Prediction.kt`, route `prediction`, with `data/PredictionState.kt` and `PredictionViewModel.kt`. Entry points are Daily Reflection detail, the optional evening-reflection link and History. This route is not part of the production screen inventory and must not be ported before prototype approval.

The screen uses existing Itera components, progressive preparation/review pages and local atomic draft storage excluded from backup. It preserves the pre-action prediction and allows all evidence directions. See [014](../issues/014-environment-design-and-prediction-prototype.md) for the review walkthrough, single-record prototype limitation and outstanding visual/accessibility gates. No desktop capture is used at the owner's request.

Environment Design content is mirrored in the existing prototype HabitStack/intro/result and reflection surfaces; there are no additional curriculum screens.

## Milestone 015 additions

Production `feature/prediction/PredictionScreen.kt` corresponds to `design/.../ui/expansion/PredictionScreen.kt`; the prototype adapter keeps multiple atomic local records while production uses Room. Environment Design uses production's existing template runner; `ui/expansion/EnvironmentScreen.kt` mirrors its five fields. Breathing Pause is mirrored in `ui/expansion/BreathingPauseScreen.kt`.

Navigation: Train → Technique library → Habits → Environment Design; Train → Technique library → Reflection → Prediction Testing. Locked details remain readable. Once unlocked, Practice opens the exercise. Train also offers missing new introductions and Saved experiments. History → Saved experiments opens full preparation/evidence records. Daily reflection offers an optional Prediction Testing link without changing ordinary reflection completion. Train → Breathing Pause and Focus technique detail → Breathing Pause open the transient tool.

Experiments have four presentation states: prepare, ready/resume, review and read-only result. Confidence controls are optional and collapsed during preparation. Save and leave retains work; beginning freezes the original prediction/action/evidence. No outcome is presented as better than another.

## Milestone 017 additions

Mindset techniques: production template runner (`feature/exercise/runner/MindsetGuidance.kt` + `TemplateBody`) corresponds to `design/.../ui/expansion/MindsetScreen.kt` (route `mindset/{technique}`). Two-Minute Rule preparation and countdown: production `feature/exercise/runner/PreparedTasks.kt` corresponds to `TwoMinuteScreen` in `ui/screens/Exercise.kt`. The prototype's Daily Reflection shows the intention saved in the same session. Navigation: Train → Technique library → Mindset & Resilience → technique → Practice. Train's "New techniques to explore" section (production `TrainScreens.kt`, `TrainUiState.catchUp`) is mirrored in the prototype's `TrainScreen`: Environment Design, Prediction Testing and the four Mindset techniques, in that order, when unlocked and not yet practised; each opens its technique detail. Skip on Two-Minute and Mindset exercises returns to Today in both apps.

## Milestone 018 additions

The palette, type scale and action hierarchy changed centrally in both apps: `ui/theme/Color.kt`, `Type.kt` and `Theme.kt` mirror production `core/designsystem/theme/`, and `ui/components/Components.kt` mirrors production `core/designsystem/component/Components.kt` (`IteraButton` kinds `Primary`/`Secondary`/`Outlined`/`Ghost`/`Danger`, `SkillActions`/`LocalActionSkill`, `TechniqueNavRow`, `StatTile`, the vertical `MasteryLadder`, the neutral skipped `StepDot`). Exercise routes get their skill accent from `actionSkill` in `IteraApp.kt` (prototype) and `AppDestinations.kt` / the runner routes (production). Train's "Explore new techniques" section and the detail screen's related techniques use `TechniqueNavRow` in both apps; the prototype's duplicate Environment/Prediction buttons above the week block were removed for parity with production. The prototype has no skipped Today rows (its demo day cannot skip), so that state is production-only.
