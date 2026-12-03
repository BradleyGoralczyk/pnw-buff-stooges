# Deferred integration work

This file tracks requested work that needs a separate, reviewable implementation slice.

## FR9 calorie target range and profile migration

**Status:** Approved design change; implementation deferred.

Replace the single daily calorie target with independent lower and upper targets. A value of 0 disables that side, and two zero values disable calorie warnings. Preserve FR9's strict threshold semantics relative to each configured boundary and update the profile editor, Food Log, dashboard, tests, and acceptance checklist.

This is a profile JSON schema change. The current storage version is 3, and `ProfileStore` skips unsupported versions unchanged. Implement this only with an explicit versioned v3-to-v4 migration that preserves all profile-owned workout, food, and plan data, and keeps a recoverable backup of the original before writing. Test representative v3 JSON fixtures, a round trip to v4, unknown future versions, and files left unchanged when migration fails. Update the README coverage row and FR9 documentation when delivered.

The range was intentionally separated from this integration pass so a partially migrated profile schema does not make existing profiles disappear from the application.
