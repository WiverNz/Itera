# ADR-0024: Discoverable techniques and durable prediction experiments

Status: accepted for implementation (2026-11-30), by explicit owner request. Supersedes ADR-0023's extension-only catalogue and production authorization boundaries. Manual visual and spoken accessibility acceptance remains outstanding; public release is gated.

## Decision

Add `environment_design` (Habits, Day 15) and `prediction_testing` (Reflection, Day 16). Preserve Days 1–14 and all existing IDs, skill assignments and block keys. Five skills now contain 16 techniques (Focus 4, Planning 3, Learning 2, Habits 4, Reflection 3). Content version 3 is independent of Room schema version 2.

Environment Design uses the existing typed template infrastructure: behavior, obstacle, one change, actual application, and optional evaluation. Completion requires an account of an applied change, not a preparation checklist. Existing environmental examples remain useful cross-references.

Prediction Testing uses a dedicated interaction with preparation, ready/resume, evidence review and read-only result states. Situation and prediction share a field; action and its safe limit share a field. Confidence and lessons are optional. A Room record preserves preparation before action, independently of daily activity expiry. Completed records are retained; there is at most one unfinished experiment to keep resumption simple. No deadline, reminder or automatic interpretation.

Planning and reopening grant no practice credit. A completed observation plus one of four equal evidence outcomes grants one ordinary practice completion, transactionally linked to the experiment. A later-day review uses that day's optional manual activity when the original daily activity has expired. Original plans and history are never regenerated. Ordinary reflection remains independent. Experiment data belongs to the program reset tier and explicit journal export.

New introductory exercises remain accessible from unlocked technique details even when their authored days have passed. Train surfaces unlocked new techniques without completed introductions as catch-up choices. This does not rewind program days or relock techniques. Stored plan content takes precedence when rendering historical curriculum nodes. Generated combinations retain the original Day-14 cadence; a durable experiment is not forced into a single-sitting chain.

Breathing Pause is a separate optional support tool, with 1/2/3-minute no-hold pacing, immediate stop, reduced-motion/static cues and foreground-only operation. It has no database rows, practice credit or health claims. BLUF and Communication remain deferred.

## Consequences

The previous research remains evidence, not a claim that Itera improves health or permanently changes beliefs. The owner's discoverability requirement justifies independent techniques; efficacy of this exact app remains unproven. Migration is additive only. Old result payloads retain their meaning. All new copy and interaction states ship in EN/RU/DE/ES and are mirrored in the independent prototype.

Verification must include populated upgrades, cross-day and restart persistence, idempotent credit, reset/export, localization, navigation and strict golden checks. Synthetic headless renders are permitted; desktop/device capture is prohibited. Automated checks do not replace the owner's manual visual and spoken accessibility review.

Prediction mastery uses the existing Met, Practiced and Applied evidence thresholds. Its asynchronous independent flow does not grant Integrated combination credit; planning alone never substitutes for combined real practice. Environment Design is eligible for the Habits slot in generated combinations. The current limitation is explicit in milestone 015 and remains part of owner review.
