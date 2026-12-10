# Design system

**Source: `design/app/src/main/java/com/itera/app/ui/theme/` and `ui/components/`.** Every value below is transcribed from that code so a reviewer can check work without reading Kotlin. When the two disagree, the prototype is right and this document is stale - fix it.

Porting note: the theme and component packages are the most directly reusable code in the prototype. Copy them, change the package, and keep going.

## 1. Colour

### 1.1 `IteraColors`

The milestone 018 palette (`docs/proposals/ui-refinement/color-palette.md`): warm neutral surfaces, a sage primary in place of near-black filled buttons, and semantic status colours. Tokens live in `theme/Color.kt` and are exposed as `Itera.colors` via `LocalIteraColors`. Screens read tokens; they never hold their own hex values.

| Token | Light | Dark | Used for |
| --- | --- | --- | --- |
| `bg` | `#F6F4EF` | `#1B211E` | App canvas, bottom bar |
| `surface` | `#FFFCF8` | `#252D28` | Cards, dialogs, sheets, text fields, navigation rows |
| `surface2` | `#EFEBE4` | `#303A33` | Neutral containers: icon buttons, tracks, statistics, empty states |
| `ink` | `#28332E` | `#E9EDE6` | Titles and body text |
| `ink2` | `#58645D` | `#B3BFB5` | Descriptions, metadata, text actions, chevrons |
| `ink3` | `#A3AAA3` | `#66726A` | Decorative glyphs and dashed guides only (not text) |
| `line` | `#DADFD6` | `#414C44` | Hairlines, unfilled rings, unselected borders |
| `accent` | `#46745D` | `#96C3A6` | Global primary: filled actions, overall progress, selection rings |
| `accentPressed` | `#345943` | `#80AF91` | Pressed global primary |
| `onAccent` | `#FFFFFF` | `#1B211E` | Content on `accent` |
| `accentSoft` | `#E1ECE3` | `#34483B` | Tonal buttons, selected chips and items, "New" badge |
| `onAccentSoft` | `#315740` | `#C1DCC8` | Content on `accentSoft` |
| `selected` | `#E1ECE3` | `#34483B` | Selected bottom-navigation pill |
| `disabledBg` / `disabledFg` | `#E5E5DF` / `#858D85` | `#303A33` / `#78867C` | Disabled controls |
| `success` / `successSoft` | `#326749` / `#E1EFE5` | `#A6D3B4` / `#30483A` | Semantic success |
| `info` / `infoSoft` | `#385F8A` / `#E4ECF6` | `#9BBCE8` / `#303E51` | Semantic information |
| `warning` / `warningSoft` | `#8B5C1C` / `#F5E9D1` | `#E0B66F` / `#493D29` | Semantic warning |
| `danger` / `dangerSoft` | `#9A4541` / `#F5E3E1` | `#E8AAA6` / `#483031` | Destructive actions only |
| `onInk` | `#F6F4EF` | `#1B211E` | Kept for compatibility; no filled `ink` surfaces remain |
| `scrim` | `#6B28332E` | `#99000000` | Bottom-sheet scrim |
| `isDark` | `false` | `true` | Lets components pick a skill palette |

Skipped and unfinished activities use neutral colours (`surface2`, `ink2`) with a dash, never `danger`. Status is never carried by colour alone.

Contrast (WCAG, checked pair by pair): `onAccent` on `accent` 5.4 (light) / 8.3 (dark); tonal 6.7 / 6.7; `ink2` on `bg` 5.6, on `surface2` 5.2; every skill `onAccent`/`accent` pair 4.9-5.6 (light) and 8.3-9.4 (dark); every skill content on its container 4.8-5.9. Disabled pairs (2.7 / 3.1) are inactive controls and exempt.

### 1.1a Black theme

Appearance offers **System, Light, Dark, Black** (`ThemePreference.BLACK` in production, `ThemeMode.Black` in the prototype), each with a one-line description under the selector. Black is a dark theme whose palette is `BlackColors`: the exact pre-018 dark values mapped onto the 018 tokens (`bg #111311`, `surface #1B1E1B`, `surface2 #262A26`, `ink #EDECE6`, `ink2 #A6AAA2`, `line #2D312D`; filled actions `#EDECE6` on `#111311`; tonal actions `#262A26` with `#EDECE6`). Skill colours come from `Skill.colors(Itera.colors)`, which returns the original pre-018 dark skill pairs when `isBlack`. `IteraTheme(dark, black)` selects it; always-dark surfaces (focus timer, day complete) inherit Black from the active palette. Full table: `docs/proposals/ui-refinement/color-palette.md` §2a. Screens call `Skill.colors(c)` with the active palette, never a bare Boolean, so Black reaches every skill tint.

### 1.2 Skill colours

`Skill.colors(dark: Boolean): SkillColors(container, content, accent, onAccent)` in `theme/Color.kt`. `container` tints icon tiles and soft surfaces, `content` is the readable foreground on that container (and on neutral surfaces), `accent` fills the skill's primary actions, progress and step dots, `onAccent` sits on `accent` (`#FFFFFF` light, `#1B211E` dark).

| Skill | Light accent | Light container | Light content | Dark accent = content | Dark container |
| --- | --- | --- | --- | --- | --- |
| Focus | `#426D9C` | `#E4ECF6` | `#385F8A` | `#9BBCE8` | `#303E51` |
| Planning | `#94651F` | `#F5E9D1` | `#8B5C1C` | `#E0B66F` | `#493D29` |
| Learning | `#765A9F` | `#EEE6F6` | `#6C5096` | `#C4AFE8` | `#40354F` |
| Habits | `#467A60` | `#E1EFE5` | `#3E6E54` | `#95C9A6` | `#30483A` |
| Reflection | `#A05066` | `#F7E5EA` | `#94435B` | `#E7A8BA` | `#4C333C` |
| Mindset | `#377A80` | `#E0EFF0` | `#306B70` | `#92CFD0` | `#2B4548` |

Applied to: technique tiles, eyebrows, step dots, mastery stages, skill rows, calendar dots, switch tracks, the focus ring, and the primary action of a technique's own screens (`SkillActions` / `LocalActionSkill`, set per exercise route). Skill colours never paint whole screens or every card.

### 1.3 Material 3 mapping

`IteraTheme` builds an M3 `ColorScheme` from the tokens:

```
primary = accent             onPrimary = onAccent          primaryContainer = accentSoft
onPrimaryContainer = onAccentSoft                          background = bg     onBackground = ink
surface = surface            onSurface = ink               surfaceVariant = surface2
onSurfaceVariant = ink2      surfaceContainer(Low/High) = surface             surfaceContainerHighest = surface2
outline = line               outlineVariant = line         secondary = accent  onSecondary = onAccent
error = danger               scrim = scrim
```

Dynamic colour is off. Skill colours are **not** in `ColorScheme`; they are content colours reached through `Skill.colors(isDark)`.

### 1.4 Always-dark screens

The focus timer wraps itself in `IteraTheme(dark = true)` regardless of the app theme, and restores the system-bar icon appearance on dispose. Evening reflection and Day complete follow the same rule (R-08).

## 2. Typography

`theme/Type.kt`. Eleven styles, exposed as `Itera.type`.

### 2.1 Four bundled faces

The two brand faces do **not** cover Cyrillic, so a second Cyrillic-capable pair is bundled and selected deterministically (D-14, ADR-0019). All four are variable and OFL, and all four ship in the APK - there is no runtime download and no system fallback.

| Role | Latin locales (en, de, es) | Cyrillic locales (ru) |
| --- | --- | --- |
| Display | **Bricolage Grotesque** (Medium / SemiBold / Bold) | **Inter Tight** |
| Body | **Instrument Sans** (Regular / Medium / SemiBold / Bold) | **Inter** |

Measured coverage of the brand faces: Bricolage Grotesque ships `vietnamese`, `latin-ext`, `latin`; Instrument Sans ships `latin-ext`, `latin`. That covers `ä ö ü ß` and `á é í ó ú ñ ¿ ¡`; it does not cover U+0400-04FF.

### 2.2 Selection rule

Applied once, in `rememberIteraType()`:

1. **Chrome** - resolve from the active locale's script. Cyrillic script uses Inter Tight / Inter; everything else uses the brand faces.
2. **User-authored text** - **always Inter**, in every locale. The app cannot know what script someone types in, so note fields, reflection answers, explanations, task labels and history entries always use the widest-coverage face.

Both projects load bundled variable fonts from `res/font/` by resource ID. Missing resources fail the build. Issue 003 implements script-aware selection and `FontCoverageTest`; no silent fallback is permitted in production.

### 2.3 The scale

| Style | Family | Size | Weight | Line height | Letter spacing | Used for |
| --- | --- | --- | --- | --- | --- | --- |
| `hero` | Display | 32 | Bold | 35 | -0.02em | Welcome headline, large moments |
| `display` | Display | 28 | Bold | 32 | -0.02em | Screen titles, greeting, day-complete title |
| `title` | Display | 24 | Bold | 28 | -0.02em | Technique titles (Today card, detail, intro), flow-screen and sheet titles |
| `headline` | Display | 20 | Bold | 25 | -0.01em | Section headings, card questions, time values, statistics |
| `bodyLarge` | Body | 17 | Normal | 25 | 0 | Short descriptions, intro explanation, long text fields |
| `body` | Body | 16 | Normal | 23 | 0 | Default body, list titles, field text |
| `bodySmall` | Body | 14 | Normal | 20 | 0 | Secondary text, metadata, chips, mastery stages |
| `caption` | Body | 13 | Normal | 18 | 0 | Tab labels, pills, captions |
| `label` | Body | 16 | SemiBold | 21 | 0 | Button labels, row titles, section titles |
| `eyebrow` | Body | 12 | SemiBold | 16 | 0.06em | Uppercase eyebrows |
| `timer` | Display | 80 | SemiBold | 84 | -0.04em | Focus timer readout |

Milestone 018 tightened the large styles (screen titles 28, technique titles 24, section headings 20, button labels 16) so the Today schedule reaches the first screen. Components still grow with font scale; nothing is clipped to fit.

`Eyebrow` uppercases at the call site (`text.uppercase()`), never through a style property, so locales where uppercasing is lossy are unaffected.

Weight is varied at call sites with `.copy(fontWeight = ...)` - commonly `Medium` or `SemiBold` on `body` and `bodySmall`.

The sizes, weights, line heights and tracking above are the same for both face pairs. Only the family changes.

### 2.4 Coverage is verified, not assumed

`FontCoverageTest` asserts that, for each of the four shipping languages, the resolved typeface has a glyph for every character in that language's required set (`Paint.hasGlyph`). Replacing a bundled font with one that does not cover a shipping language fails the build.

Required sets, at minimum: EN basic Latin; DE `ä ö ü Ä Ö Ü ß`; ES `á é í ó ú ü ñ Á É Í Ó Ú Ñ ¿ ¡`; RU `а-я А-Я ё Ё`. Plus the punctuation the copy actually uses: `- · " " ' ' %`.

## 3. Layout primitives

### `ScreenColumn`

The standard page. Every screen except the focus timer uses it.

```
fillMaxSize, background = bg, windowInsetsPadding(safeDrawing)
  content column: weight 1, optional verticalScroll,
                  padding horizontal 20, top 12, bottom 24,
                  Arrangement.spacedBy(gap)          // gap default 20
  bottom block (optional): padding start/end/bottom 20, Arrangement.spacedBy(4)
```

Per-screen `gap` values in use: 16 (Eisenhower, Feynman, Review, Progress, History), 18 (First week, Day complete, Train, Library, Premortem, Feynman feedback), 20 (default; Welcome, Goals, Rhythm, Combination, Habit stack, Result), 22 (Today, Exercise intro, 2-minute, Reflection, Technique detail, Settings).

The bottom block is a sticky action area, outside the scroll. It holds the primary button and, where present, a ghost secondary beneath it.

### Insets

`Modifier.screenInsets()` = `windowInsetsPadding(WindowInsets.safeDrawing)` - status bar, cutout, navigation bar and IME. The `Scaffold` sets `contentWindowInsets = WindowInsets(0,0,0,0)` and passes only the bottom-bar padding down, so each screen owns its own insets.

## 4. Components

`ui/components/Components.kt`. All 15 are stateless and take plain data plus callbacks.

| Component | Spec |
| --- | --- |
| `IteraCard` | `fillMaxWidth`, radius **24** (28 on hero and intro cards), background `surface`, padding **20** (18 or 16 where noted), `Arrangement.spacedBy(14)` |
| `Divider` | `fillMaxWidth`, height 1, colour `line` |
| `Eyebrow` | uppercased text, `eyebrow` style, colour `ink2` or a skill content colour |
| `Pill` | `CircleShape`, padding h10 v4, `caption` SemiBold, caller supplies container + content colours |
| `IteraButton` | `fillMaxWidth`, `heightIn(min = 52)` (48 for compact pairs), radius **14**, padding h20 v12, `spacedBy(8, CenterHorizontally)`, optional leading icon at 20; the label wraps and the button grows. Kinds (the action hierarchy): `Primary` = `accent` on `onAccent`, or the skill's `accent`/`onAccent` inside a technique (Start, Continue, Finish, Practice now); `Secondary` = tonal `accentSoft` on `onAccentSoft` (or the skill container) for Add, Edit, Next; `Outlined` = transparent with a 1.5 dp `accent` border for lighter alternatives (Cancel and Discard beside a primary); `Ghost` = transparent on `ink2` for Skip, Later, Back; `Danger` = `dangerSoft` on `danger` for destructive confirmations only. Pressed darkens the fill (`accentPressed` for the global primary); disabled uses `disabledBg`/`disabledFg`; focus and ripple come from the theme's indication |
| `TechniqueNavRow` | Compact navigation row: `surface`, radius 16, `heightIn(min = 60)`, padding h14 v10, 40 dp `TechniqueToken`, name in `body` SemiBold (wraps), optional supporting line in `bodySmall` `ink2`, chevron 18 in `ink2`. Lists use 8 dp gaps. Used for Train's "Explore new techniques" and the detail screen's related techniques; never a filled button for navigation |
| `StatTile` | A value in `headline` over its label in `caption` `ink2`, on `surface2`, radius 12. The detail mastery card shows practices and practice days as two tiles |
| `SkillActions` | Provides `LocalActionSkill` so a technique's screens use its accent for their actions |
| `CircleIconButton` | 44 dp circle, `surface2`, icon 20, `onClickLabel` carries the description |
| `TopBar` | `CircleIconButton` (Close or Back) + centred title in `bodySmall` SemiBold `ink2` + trailing slot with `widthIn(min = 44)` |
| `TechniqueToken` | square, size default 48, radius `size * 0.26` (12 at 48), skill container fill, technique icon at `size / 2` in the skill content colour. Sizes in use: 36, 40, 44, 48, 56, 60, 64 |
| `ChoiceChip` | `heightIn(min = 44)`, `CircleShape`, border 1.5 (`accent` when selected, else `line`), fill `accentSoft` with a leading check and `onAccentSoft` text when selected, padding h14 v9, `bodySmall` Medium, `Role.Checkbox` (`RadioButton` for single choice) |
| `Segmented` | outer radius 16 on `surface2` with padding 4 and `spacedBy(4)`; each segment weight 1, `heightIn(min = 44)`, radius 12, `surface` when selected, `bodySmall` SemiBold, `Role.Tab` |
| `StepRow` | `heightIn(min = 56)`, `spacedBy(14)`, leading `StepDot`, title `body` SemiBold (strikethrough and `ink2` when done; no strikethrough when skipped), subtitle `bodySmall` `ink2` (the state in words), trailing chevron 18 when clickable. `StepDot`: done = filled skill `accent` with a check, now = accent ring with a pulsing dot, next = `line` ring, skipped = neutral `surface2` disc with a dash |
| `StepDot` | 28 dp. **Done**: filled skill circle, check at `size * 0.57` in `surface`, entering with `scaleIn(spring(MediumBouncy)) + fadeIn`. **Now**: 2 dp skill border with a 10 dp skill dot whose alpha pulses 0.35 to 1 on `infiniteRepeatable(tween(1200), Reverse)`. **Next**: 2 dp `line` border, empty |
| `MasteryLadder` | the four stages as a compact vertical list, `spacedBy(6)`, each row `heightIn(min = 28)`: a 22 dp indicator (reached = filled skill `accent` with a check, future = `line` ring), the localized stage name beside it in `bodySmall` (`ink` when reached, `ink2` otherwise, SemiBold for the current stage) and a "Current" marker in the accent on the current stage. Reached fills animate `tween(700, delayMillis = 150 * index)`. Replaces the four bars whose labels drifted away from them in longer languages |
| `ProgressBar` | height 6 (default), `CircleShape`, `surface2` track, `tween(800)` fill |
| `NoteField` | `BasicTextField` in a box: radius 16, `surface`, padding h16 v14, placeholder in `ink2`, cursor `ink`, optional 2 dp `ink` border (`bordered = true` for primary writing surfaces) |
| `SectionTitle` | `label` on the left, optional `bodySmall` SemiBold `ink2` counter on the right, bottom-aligned |

Screen-local components worth reusing verbatim: `CheckCircle` (Exercise.kt, 30 dp), `RadioDot` (Onboarding.kt, 26 dp), `LinkRow` (Train.kt, min height 60), `AnimatedCheck` (Exercise.kt), `DayRing` (Reflection.kt), `IntervalLadder` (Practice.kt), `QuadrantBox` (Practice.kt), `MasteryDots` (Train.kt), `Group`/`ValueRow`/`SwitchRow` (Profile.kt), `TimeRow` (Onboarding.kt).

## 5. Bottom navigation

`ui/IteraApp.kt`, `BottomBar`.

```
Column(fillMaxWidth, background = bg)
  Divider()                                   // 1 dp line
  Row(fillMaxWidth, navigationBarsPadding, height 68, padding horizontal 8,
      SpaceAround, CenterVertically)
    4 items: Column(widthIn(min = 72), clip RoundedCornerShape(16),
                    clickable(role = Role.Tab),
                    padding vertical 6 horizontal 8,
                    CenterHorizontally, spacedBy(4))
      Box(CircleShape, background = selected when selected, padding h16 v4)
        Icon 24 dp   tint = onAccentSoft when selected else ink2
      Text caption, SemiBold and ink when selected else Medium ink2, maxLines 1
```

Order is fixed: **Today, Train, Progress, You**. The bar is present only on those four routes.

## 6. Shape vocabulary

| Radius | Where |
| --- | --- |
| 20 | Cards: Today training card, detail explanation, mastery and history cards, exercise intro card, settings group, review hint |
| 24 | Older default cards not yet restyled |
| 22 | Eisenhower quadrant |
| 16 | Text fields, navigation rows, segmented outer, tab item, empty-state boxes |
| 14 | Buttons, inline selectable rows, time chip |
| 12 | Icon containers (`size * 0.26`), statistics tiles, calendar cell, segmented inner |
| 8 | Progress day bar |
| `CircleShape` | Pills, chips, dots, avatars, ladder bars, switches |
| `size * 0.26` | `TechniqueToken` |

## 7. Motion

All from the prototype. Reproduce the specs, not approximations.

| Where | Spec |
| --- | --- |
| `StepDot` done | `scaleIn(spring(dampingRatio = MediumBouncy)) + fadeIn()` |
| `StepDot` now | `infiniteRepeatable(tween(1200), RepeatMode.Reverse)` on alpha 0.35 -> 1 |
| `MasteryLadder` | per-bar `tween(700, delayMillis = 150 * index)` |
| `ProgressBar` | `tween(800)` |
| Skill bars (Progress) | `tween(700, delayMillis = 80 * index)` |
| `AnimatedCheck` | `Animatable` scale 0.5 -> 1 `spring(MediumBouncy, StiffnessLow)`, then the check path draws over `tween(450)` via `PathMeasure.getSegment` |
| `DayRing` | three 120-degree arcs (14-degree gap), each `tween(500)`, drawn in sequence |
| Focus ring | `animateFloatAsState(tween(900))` |
| Welcome `RisingPath` | each node `delay(120 * index)` then `spring(MediumBouncy)` scale 0.4 -> 1 |
| Reflection steps | `AnimatedContent` with `(fadeIn(tween(250)) + slideInVertically { it / 6 }) togetherWith fadeOut(tween(150))` |
| Eisenhower inbox and quadrants | `Modifier.animateContentSize()` |
| Onboarding progress segments | `animateFloatAsState` on fill |

**Reduced motion** is not handled by the prototype. Production adds it: a `LocalReduceMotion` flag from `Settings.Global.ANIMATOR_DURATION_SCALE == 0f`, and every animation above renders at its end state when set. See `docs/ux/03-ux-states.md` section 10.

## 8. Iconography

`ui/components/IteraIcons.kt`: 38 hand-authored `ImageVector`s on a 24x24 grid, stroke width **1.9**, round caps and joins, no fill except `Play`.

Technique icons: `TwoMinute, Pomodoro, Eisenhower, Feynman, FiveSecond, InfoDiet, OnePercent, DeepWork, Premortem, HabitStack, Pareto, TwoList, Reflection, Spaced, Environment, Prediction`, and for Mindset & Resilience (issue 017) `Sunrise` (Morning Intention), `MoonStar` (Evening Visualization), `Journal` (Journal of Positive Moments, a notebook with a heart) and `Reframe` (Reframing Your Reaction: two arrows turning around a point, mirrored from `Spaced` so the two stay distinguishable). Production maps technique ids to icons in `core/designsystem/icon/TechniqueIcons.kt`; the prototype in `Technique.icon` (`model/Model.kt`).
Navigation and UI: `Today, Train, Progress, You, Close, Back, Chevron, Check, Plus, Lock, Play, Pause, Spark, Bell, ArrowDown, Eye, Globe`.

Port the file as-is. **No `material-icons-extended` dependency** (D-12).

## 9. Elevation

None. Surfaces are separated by colour. No `shadowElevation`, no M3 tonal elevation tinting anywhere in the prototype - do not add either.

## 10. Touch targets

Buttons 52 (compact pairs 48), circle icon buttons 44 inside a 48 touch area, chips 44 with 8 dp gaps, navigation rows 60, step rows 56, settings rows 56, option rows 72, tab items 72x52, focus controls 72x48. Preserve these when porting; do not shrink a row to fit more on screen.

## 11. Production additions

Things the design system needs that the prototype does not have. Add them without changing anything above.

- `LocalReduceMotion` and the reduced-motion end states.
- `EmptyState` and `ErrorState` components (`docs/ux/03-ux-states.md`).
- Skeleton placeholders: `surface2` rectangles at the size of the content they replace, no shimmer, shown only after 150 ms.
- `@PreviewLightDark` previews for every component, plus `fontScale = 2f` previews for text-bearing ones.
- Accessibility semantics beyond what the prototype sets (`docs/ux/07-accessibility.md`).
