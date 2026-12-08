# 016 — Manual-testing usability fixes

Owner-requested follow-up to 015. Work stays uncommitted; no release or publishing is authorized.

## Investigation and changes

- **Reflection theme:** `AppNavHost` applied `NightSurface`, forcing dark colors and system-bar appearance. Reflection now inherits the selected theme. The component already used theme tokens. Breathing also inherits the selected theme; Focus and Day complete retain their intentional night treatment.
- **Reflection actions:** the existing APK successfully completed a library-launched reflection on the API 36 emulator with multiple suggestions selected. The reported failure was not reproduced from selection alone. An independently verified defect was found at the ViewModel boundary: a thrown persistence or post-save lookup exception left `saving=true`, disabling Done and Skip indefinitely. Save and draft failures now preserve answers, report a generic error, log only fixed categories, and release the controls for retry. Cancellation remains cancellation; a cancelled draft write is joined before completing or skipping.
- **Multiline entry:** both shared `NoteField` overloads forced `ImeAction.Done`. They now use the normal multiline action unless the caller explicitly supplies an add/Done handler. This covers Eisenhower and longer free-text answers while preserving intentional add-item behavior and voice selection handling. Unsorted Eisenhower input now also autosaves into an optional `entryText` field in its existing JSON draft payload. Older payloads decode with null; no database reset or migration is needed.
- **Access override:** You → Program → Unlock all techniques, off by default, stored in the existing DataStore. Access checks and reactive library/detail/history state use it. Enabling writes no earned unlocks or progress; real manual completion earns the ordinary introduction and permanent access. Disabling restores ordinary gates for unpractised techniques, preserving completed practice. Curriculum order and existing daily plans are unchanged.
- **Copy:** all sixteen implemented techniques, including Environment Design and Prediction Testing, have revised short descriptions, explanations with everyday examples, and introductory tasks in English, Russian, German and Spanish. Additional Eisenhower/Feynman/80–20 instructions clarify the steps. Library copy explains both access paths. Existing resource locations and keys are retained; content version is 4. Prototype copy matches production where the same resources exist.
- **Breathing:** the existing foreground-only tool was a four-second inhale/exhale pattern without holds, below the Train curriculum. Train now exposes Breathing exercises below its subtitle and opens at the top. Box Breathing is an additional mode in that same tool: four seconds each of inhale, hold, exhale, hold. The original gentle mode remains available. Phase text and circle expansion guide the exercise. Stop, Back and backgrounding stop it; it awards no training credit and creates no separate technique.

## Verification

- Production focused tests and `assembleDebug` passed, including reflection persistence/retry, multiline IME configuration and restoration, access override with Day 1 and Day 9 profiles, DataStore reopening, and breathing phases/lifecycle.
- Prototype `assembleDebug testDebugUnitTest lintDebug` passed on the final sources.
- The checked-in `ScreenGoldenTest` was restricted to Progress. Restored the full fixture list so strict CI covers all screens.
- Final strict production command passed: `--no-daemon spotlessCheck lintDebug testDebugUnitTest verifyRoborazziDebug koverVerify assembleDebug`, without recording or update flags. All 764 host tests passed, with no failures or skips.
- `connectedDebugAndroidTest` passed on the API 36 emulator.
- Reviewed 70 synthetic renders: fourteen affected fixtures in English light/dark, English light/dark at 2x text, and Russian light. Updated only affected baselines and added Box Breathing idle/hold fixtures. Changes reflect revised copy, selected-theme reflection/breathing, the Train link placement, and the Program switch. The complete strict fixture suite passes with unchanged comparison tolerance.
- API 36 emulator semantic checks: Box Breathing could be found at the top of Train, started, reached hold guidance, completed after one minute, and exited. Injected Enter in Eisenhower preserved `First\nSecond` without submitting. Enabling the setting exposed all sixteen techniques, force-stop/relaunch retained that access, and disabling restored the existing profile's ten earned techniques.

## Documentation updated

Source-of-truth decisions, functional requirements, content style, exercise and Train/You UX specifications, DataStore preferences, draft payload documentation, unlock rules, definition-of-done theme exceptions, and the issue index accompany this report.

## Review limits

The original reflection failure is not conclusively attributed to suggestion selection or a specific device fault. Failure-injection tests cover the stuck-saving path; this is not a claim that the original physical-device issue was reproduced. Emulator semantic interaction checks are distinct from visual or spoken accessibility acceptance. Physical-device touch and soft-keyboard Enter behavior still need manual verification; the emulator Enter check used an injected key event. Native-speaker review and the existing owner visual/TalkBack review gate remain outstanding. No desktop or device image capture was used.
