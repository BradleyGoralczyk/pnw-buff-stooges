# Deferred integration work

This file tracks post-v0.4 features and fixes discovered during development and use. The v0.4 tag marks implementation of every functional requirement in the SRS; the work below is additional scope, planned for v0.5. The v1.0 milestone remains course-project completion, with a graphical overhaul if time permits. Implement each item as a separate, reviewable slice and update the README coverage/version record when delivered.

## v0.5 feature and bug-fix backlog

- **Dashboard profile edit cancellation:** Editing the user profile from the dashboard and then cancelling currently returns to the profile selection screen. Return to the dashboard instead.
- **Muscle Groups sorting:** Sort by date last exercised rather than alphabetically.
- **Calorie Target Range:** See next section for more details.
- **Dashboard protein warning:** Add a protein range warning based on the user's protein recommendation, similar to the calorie warning.
- **Dashboard workout history:** Allow browsing historic workout streak data by month or year. Load only the data needed for the currently displayed calendar range rather than all history.
- **Food Log history:** Add a historic-data view with a date selector matching the comparison-date field in the Muscle Groups menu.
- **Exercise Library to plan:** When adding an exercise to a plan, offer to create a new workout plan containing only that exercise.
- **Workout plan editing:** Allow users to edit existing workout plans.
- **Workout plan cloning:** Allow users to clone an existing workout plan.
- **Next exercise guidance:** Show the next exercise while following a plan in a workout.
- **Cardio exercise library:** Add cardio exercises to the Exercise Library so they can be included in workout plans.
- **Workout type and plan filtering:** Derive a workout session's type from its contents. Use the session type combo box to filter workout plans instead. Keep both lifting and cardio controls visible so users can add either kind of activity after completing the plan.
- **Profile export/import:** Let users export and import profiles through Save As and Open dialogs, without requiring them to browse `%APPDATA%`.
- **Custom exercises:** Allow users to create custom exercises either for the active profile (stored in that profile) or for all users (stored in an application-persistent location). Creation may be offered from the Exercise Library or workout plan creator.

## FR9 calorie target range

**Status:** Approved design change; implementation deferred.

Replace the single daily calorie target with independent lower and upper targets. A value of 0 disables that side, and two zero values disable calorie warnings. Preserve FR9's strict threshold semantics relative to each configured boundary and update the profile editor, Food Log, dashboard, tests, and acceptance checklist.

This changes profile JSON. The current storage version is 5, and `ProfileStore` skips unsupported versions unchanged. If implemented before v1.0, increment the storage version and document that existing v5 alpha profiles will be skipped unchanged; migration code is optional under the pre-release policy in `docs/AGENTS.md`. If implemented after v1.0, provide a tested migration from the supported prior released format, preserve all profile-owned workout, food, plan, notification-preference, and hydration-interval data, and retain a recovery copy before writing. Update the README coverage row and FR9 documentation when delivered.

The range was intentionally separated from the FR5/FR6 integration pass as a distinct behavior change with its own UI, warning rules, and acceptance criteria.
