# Deferred integration work

This file tracks requested work that needs a separate, reviewable implementation slice.

## FR9 calorie target range

**Status:** Approved design change; implementation deferred.

Replace the single daily calorie target with independent lower and upper targets. A value of 0 disables that side, and two zero values disable calorie warnings. Preserve FR9's strict threshold semantics relative to each configured boundary and update the profile editor, Food Log, dashboard, tests, and acceptance checklist.

This changes profile JSON. The current storage version is 5, and `ProfileStore` skips unsupported versions unchanged. If implemented before v1.0, increment the storage version and document that existing v5 alpha profiles will be skipped unchanged; migration code is optional under the pre-release policy in `docs/AGENTS.md`. If implemented after v1.0, provide a tested migration from the supported prior released format, preserve all profile-owned workout, food, plan, notification-preference, and hydration-interval data, and retain a recovery copy before writing. Update the README coverage row and FR9 documentation when delivered.

The range was intentionally separated from the FR5/FR6 integration pass as a distinct behavior change with its own UI, warning rules, and acceptance criteria.
