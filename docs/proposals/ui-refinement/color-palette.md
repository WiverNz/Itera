# Itera - Color palette and visual design system

## Purpose

Target visual identity for milestone 018: warm minimalism, calm natural colors, soft surfaces, restrained saturation, and clear visual hierarchy. The palette is a proposed design specification, not a description of the current implementation.

Preserve Itera's warm, neutral character while replacing visually heavy almost-black buttons and using meaningful skill-specific accents. The light theme should feel warm and airy; the dark theme should use soft graphite surfaces with a subtle green undertone rather than pure black.

## 1. Light theme

| Token | HEX | Usage |
|---|---|---|
| Background | `#F6F4EF` | Warm neutral screen background |
| Surface | `#FFFCF8` | Cards, dialogs, primary surfaces |
| SurfaceSecondary | `#EFEBE4` | Secondary surfaces and neutral containers |
| SurfaceSelected | `#E1ECE3` | Selected navigation and controls |
| Outline | `#DADFD6` | Subtle borders and dividers |
| TextPrimary | `#28332E` | Titles and body text |
| TextSecondary | `#58645D` | Descriptions and metadata |
| Primary | `#46745D` | General primary actions |
| OnPrimary | `#FFFFFF` | Content on primary buttons |
| PrimaryHover | `#3F6954` | Hovered primary actions |
| PrimaryPressed | `#345943` | Pressed primary actions |
| PrimaryContainer | `#E1ECE3` | Tonal buttons and selected surfaces |
| OnPrimaryContainer | `#315740` | Content on primary containers |
| DisabledContainer | `#E5E5DF` | Disabled control background |
| DisabledContent | `#858D85` | Disabled control content |

## 2. Dark theme

| Token | HEX | Usage |
|---|---|---|
| Background | `#1B211E` | Soft dark graphite screen background |
| Surface | `#252D28` | Cards, dialogs, primary surfaces |
| SurfaceSecondary | `#303A33` | Secondary and elevated surfaces |
| SurfaceSelected | `#34483B` | Selected navigation and controls |
| Outline | `#414C44` | Subtle borders and dividers |
| TextPrimary | `#E9EDE6` | Titles and body text |
| TextSecondary | `#B3BFB5` | Descriptions and metadata |
| Primary | `#96C3A6` | General primary actions |
| OnPrimary | `#1B211E` | Content on primary buttons |
| PrimaryHover | `#A5CFB3` | Hovered primary actions |
| PrimaryPressed | `#80AF91` | Pressed primary actions |
| PrimaryContainer | `#34483B` | Tonal buttons and selected surfaces |
| OnPrimaryContainer | `#C1DCC8` | Content on primary containers |
| DisabledContainer | `#303A33` | Disabled control background |
| DisabledContent | `#78867C` | Disabled control content |

## 2a. Black theme (follow-up)

A third selectable theme, **Black**, restores the original neutral, higher-contrast dark palette used before milestone 018 for people who prefer it to the sage-tinted Dark theme. Light and Dark are unchanged. Black is a full palette on the same semantic tokens (not screen overrides), and keeps every 018 layout, type and component change. Values were taken from the pre-018 `theme/Color.kt` in Git history.

| Token | Black | Origin |
|---|---|---|
| Background (`bg`) | `#111311` | pre-018 dark `bg` |
| Surface | `#1B1E1B` | pre-018 dark `surface` |
| SurfaceSecondary (`surface2`) | `#262A26` | pre-018 dark `surface2` |
| TextPrimary (`ink`) | `#EDECE6` | pre-018 dark `ink` |
| TextSecondary (`ink2`) | `#A6AAA2` | pre-018 dark `ink2` |
| Decorative (`ink3`) | `#5C605A` | pre-018 dark `ink3` |
| Outline (`line`) | `#2D312D` | pre-018 dark `line` |
| Primary (`accent`) | `#EDECE6` | pre-018 filled buttons (light neutral `ink`) |
| OnPrimary (`onAccent`) | `#111311` | pre-018 `onInk` |
| PrimaryPressed | `#D2D1CB` | derived: `ink` darkened |
| PrimaryContainer (`accentSoft`) / OnPrimaryContainer | `#262A26` / `#EDECE6` | pre-018 secondary buttons (`surface2` on `ink`) |
| SurfaceSelected (`selected`) | `#2D312D` | derived from pre-018 `line` |
| DisabledContainer / DisabledContent | `#262A26` / `#7C8079` | derived |
| Success / container | `#88C99E` / `#18291E` | pre-018 Habits skill pair |
| Information / container | `#93B5E6` / `#1C2736` | pre-018 Focus skill pair |
| Warning / container | `#E2B669` / `#2E2618` | pre-018 Planning skill pair |
| Error / container | `#EA9CA4` / `#321C1F` | pre-018 Reflection skill pair |

Skill colours in Black are the exact pre-018 dark pairs (container / content); the accent equals the content and `onAccent` is `#111311`:

| Skill | Container | Content = accent |
|---|---|---|
| Focus | `#1C2736` | `#93B5E6` |
| Planning | `#2E2618` | `#E2B669` |
| Learning | `#261F36` | `#B9A3EC` |
| Habits | `#18291E` | `#88C99E` |
| Reflection | `#321C1F` | `#EA9CA4` |
| Mindset & Resilience | `#183032` | `#91CED0` |

The pre-018 terracotta accent (`#F2825F` / `#3A231B`) is not carried over: in the 018 token model `accent` means the primary action colour, which in the original palette was the light neutral. The "New" badge and selection therefore read in neutral tones in Black.

## 3. Skill colors

Each of the six skills has its own restrained accent and tinted container. Use the actual skill definitions in the repository when mapping these tokens.

| Skill | Light accent | Light container | Light on-container | Dark accent | Dark container |
|---|---|---|---|---|---|
| Focus | `#426D9C` | `#E4ECF6` | `#385F8A` | `#9BBCE8` | `#303E51` |
| Planning | `#94651F` | `#F5E9D1` | `#8B5C1C` | `#E0B66F` | `#493D29` |
| Learning | `#765A9F` | `#EEE6F6` | `#6C5096` | `#C4AFE8` | `#40354F` |
| Habits | `#467A60` | `#E1EFE5` | `#3E6E54` | `#95C9A6` | `#30483A` |
| Reflection | `#A05066` | `#F7E5EA` | `#94435B` | `#E7A8BA` | `#4C333C` |
| Mindset & Resilience | `#377A80` | `#E0EFF0` | `#306B70` | `#92CFD0` | `#2B4548` |

Visual character:

- Focus: muted blue.
- Planning: warm ochre.
- Learning: soft violet.
- Habits: natural green.
- Reflection: dusty rose.
- Mindset & Resilience: muted teal.

These are aesthetic associations, not claims about psychological effects.

### Skill color usage

- Use skill-specific accents for exercise primary actions, icons, relevant progress indicators and selected filters.
- Use tinted containers for icons and secondary surfaces.
- Use `#FFFFFF` as the initial light-theme filled button content color and `#1B211E` for dark-theme filled button content.
- Use the light on-container color for text on light tinted containers and the dark accent on dark tinted containers.
- Verify contrast for the actual foreground/background pair. Adjust accent or content tokens if necessary rather than applying a color that fails the contrast target.
- Do not use skill colors to paint entire screens or every card.

## 4. Button hierarchy

| Button role | Light background | Light content | Dark background | Dark content |
|---|---|---|---|---|
| General primary | `#46745D` | `#FFFFFF` | `#96C3A6` | `#1B211E` |
| Tonal secondary | `#E1ECE3` | `#315740` | `#34483B` | `#C1DCC8` |
| Outlined | Transparent | `#46745D` | Transparent | `#96C3A6` |
| Text action | Transparent | `#58645D` | Transparent | `#B3BFB5` |
| Disabled | `#E5E5DF` | `#858D85` | `#303A33` | `#78867C` |
| Destructive tonal | `#F5E3E1` | `#9A4541` | `#483031` | `#E8AAA6` |

Outlined controls use the corresponding primary accent for their outline. Skill-specific primary buttons use the corresponding skill palette.

### Interaction states

| State | Light primary | Dark primary |
|---|---|---|
| Default | `#46745D` | `#96C3A6` |
| Hover | `#3F6954` | `#A5CFB3` |
| Pressed | `#345943` | `#80AF91` |
| Disabled | `#E5E5DF` | `#303A33` |

Provide visible focus, selected and pressed states, including keyboard and accessibility focus where applicable. Use existing interaction and ripple conventions.

### Action hierarchy rules

- Use filled primary buttons for Start, Finish, Continue and other main actions.
- Use tonal, outlined or text buttons for Add, Edit, Cancel and Skip according to their importance.
- Do not use filled primary buttons as navigation rows.
- Replace stacks of large black buttons with compact, neutral technique rows with tinted icons and chevrons.
- Avoid excessive rounding and maintain comfortable touch targets.

## 5. Semantic colors

| Meaning | Light content | Light container | Dark content | Dark container |
|---|---|---|---|---|
| Success | `#326749` | `#E1EFE5` | `#A6D3B4` | `#30483A` |
| Information | `#385F8A` | `#E4ECF6` | `#9BBCE8` | `#303E51` |
| Warning | `#8B5C1C` | `#F5E9D1` | `#E0B66F` | `#493D29` |
| Error | `#9A4541` | `#F5E3E1` | `#E8AAA6` | `#483031` |
| Neutral | `#58645D` | `#EFEBE4` | `#B3BFB5` | `#303A33` |

Skipped or unfinished exercises are neutral, not errors. Do not visually punish users for missing an exercise. Never communicate status through color alone; include a meaningful icon or label.

## 6. Typography and geometry

| Element | Recommended default |
|---|---|
| Screen titles | 28-30 sp |
| Technique titles | 24-26 sp |
| Section headings | 20 sp |
| Body text | 16 sp |
| Secondary text | 14 sp |
| Metadata | 12-13 sp |
| Button labels | 16 sp |
| Primary button minimum height | 52 dp |
| Minimum interactive target | 48 dp |
| Button corner radius | 14 dp |
| Card corner radius | 20 dp |
| Icon container corner radius | 12 dp |
| Screen horizontal padding | 20 dp |
| Card padding | 16 dp |
| Item spacing | 12 dp |
| Section spacing | 24 dp |

Treat these as design defaults, not rigid constraints. Components must grow to accommodate long localized text and accessibility font scaling. Do not clip labels or reduce text size just to force content into a fixed height.

## 7. Example application of the palette

### Today screen

- Use Background for the screen and Surface for the training card.
- Place the technique icon in its skill container next to the technique name.
- Use TextPrimary for titles and TextSecondary for duration and supporting text.
- Use the Focus accent for the Pomodoro start button and its corresponding on-color.
- Use the global Primary color for overall daily progress.
- Use neutral activity rows with small skill-colored icon containers.
- Use PrimaryContainer and OnPrimaryContainer for the selected bottom navigation item.

### Train and Library

- Present new techniques as compact navigation rows, not large filled buttons.
- Use neutral card surfaces, skill-tinted icons, primary text and subtle chevrons.
- Use selected containers and meaningful accents for category filters.

### Technique details and exercise screens

- Use the relevant skill accent for progress and the main practice action.
- Keep long explanations on neutral surfaces.
- Clearly separate mastery stages, statistics, related techniques and actions.
- Use consistent secondary, skip and cancel styles.
- Ensure timers, inputs, dialogs, bottom sheets and system bars follow the selected theme.

## 8. Implementation requirements for Claude Code

Implement this specification as part of milestone 018 in both production and the design prototype.

- Read and follow the repository instructions and existing design system.
- Centralize colors in semantic theme tokens. Do not hardcode these values separately in individual screens.
- Map the tokens to the existing Compose/Material theme and skill color infrastructure where appropriate.
- Eliminate almost-black filled buttons in light mode.
- Use the global sage-green accent for general primary actions and skill accents for exercise-specific primary actions.
- Preserve warm neutral backgrounds and avoid pure black or pure white as large background surfaces.
- Use color sparingly and meaningfully; avoid excessive gradients, shadows and decorative effects.
- Target at least 4.5:1 contrast for normal enabled text and 3:1 for essential non-text control boundaries and indicators where needed. Subtle decorative dividers are not necessarily control boundaries.
- Treat the supplied palette as a target; make small documented contrast adjustments if required.
- Keep all four languages, existing accessibility behavior and dynamic text sizing.
- Preserve all 20 techniques, six skills, scheduling, progression, settings, data, history and exercise functionality.
- Maintain visual parity between production and prototype.
- Update the relevant design system documentation.
- Keep verification lightweight: compile both apps, run focused checks for changed behavior and update directly affected screenshot baselines. Do not weaken existing CI requirements.
- The owner will manually evaluate the visual results on a physical Android device.
- Report the final palette and any deviations from this specification, including the reasons for changes.
- Do not commit, push, publish or create a release without explicit approval.
