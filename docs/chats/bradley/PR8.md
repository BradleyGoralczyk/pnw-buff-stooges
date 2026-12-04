> Read AGENTS.md to catch up on the mission of this repository.  Today we will be implementing calorie target / warnings (FR9).  This change touches the user profile JSON, so it may be necessary to increment the user profile version (use your best judgement).

<details><summary>6 previous messages</summary>

> I’ll read the repository guidance and trace the profile and food logging flows first, then implement FR9 in a way that preserves existing profile data and migrations.
>
> The repository guidance is under `docs/AGENTS.md`; the root file mentioned in the request is absent. The requirements define both warning boundaries and target 0 as unset, so I’m following those. I’m now checking the profile serialization and food log screens to decide whether a version bump is needed and where the target controls fit.
>
> This is an additive profile field, so I’m keeping storage version 2: existing v2 JSON files can safely deserialize the missing target as 0 (unset), while a version bump would cause the current loader to skip every existing profile. The target will be saved through profile JSON, and the food log will show today’s total and an inline warning that refreshes after entry saves, edits, or deletes.
>
> <details><summary>Created 2 files, edited 3 files</summary>
>
> - Wrote `./src/main/java/edu/pnw/buffstooges/model/Profile.java` (+4 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/ProfileService.java` (+1 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/CalorieTargetService.java` (+50 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/BuffStoogesApplication.java` (+40 -1)
> - Wrote `./src/test/java/edu/pnw/buffstooges/service/CalorieTargetServiceTest.java` (+63 -0)
>
> </details>
>
> The core behavior and UI are in place. I also preserved the calorie target when a profile is edited; otherwise FR1’s profile save path would silently reset this new FR9 setting. I’m updating the requirement records and then I’ll run the project’s required verification suite.
>
> <details><summary>Edited 4 files</summary>
>
> - Wrote `./README.md` (+1 -1)
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./docs/implementation-plan.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+14 -1)
>
> </details>
</details>

Implemented FR9. The Food Log now lets users set a daily calorie target, shows today’s calorie total, and displays an inline warning when intake is strictly below 80% or above 120% of the target. Target 0 disables warnings. The display refreshes after food entries are added, edited, or deleted.

The target is saved in profile JSON and preserved when profiles are edited. I kept `dataVersion` at 2: existing v2 profiles default the new field to 0, while a version bump would cause the current loader to skip them. Updated the README and FR9 testing and acceptance records.

Verification: `.\mvnw.cmd test` passed all 46 tests; `git diff --check` passed. Human UI acceptance is still pending.

> It would be nice if the calorie warning told you whether your were below 80% or above 120%.  Please make it so.

<details><summary>2 previous messages</summary>

> I’ll make the Food Log warning identify which boundary was crossed and include the target context, then update the FR9 acceptance notes.
>
> <details><summary>Edited 5 files</summary>
>
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+1 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/BuffStoogesApplication.java` (+1 -3)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/CalorieTargetService.java` (+13 -0)
> - Wrote `./src/test/java/edu/pnw/buffstooges/service/CalorieTargetServiceTest.java` (+5 -0)
>
> </details>
</details>

Updated the warning to say whether today’s total is **below 80%** or **above 120%** of the daily target. Added checks for both messages and confirmed that an unset target still shows no warning.

All 46 tests pass. `git diff --check` reports no whitespace errors.

> The `CalorieTargetService.hasWarning` method is now borderline unused, however it is still used in certain unit tests.  I can see how having a method like this is useful for separating backend logic from frontend presentation, so I propose reworking this method to return an enum with three states (over, within, under) and switch on that enum to decide the warning string (you can still do this in `CalorieTargetService.warningMessage`).  This avoids duplicated code as well.

<details><summary>2 previous messages</summary>

> Agreed. I’ll make the service’s classification method return `OVER`, `WITHIN`, or `UNDER`, treat an unset target as `WITHIN`, and have `warningMessage` switch on that result. I’ll update the tests to exercise classification directly as well as the displayed wording.
>
> <details><summary>Edited 3 files</summary>
>
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/CalorieTargetService.java` (+12 -14)
> - Wrote `./src/test/java/edu/pnw/buffstooges/service/CalorieTargetServiceTest.java` (+9 -7)
>
> </details>
</details>

Replaced `hasWarning` with `classify`, which returns `OVER`, `WITHIN`, or `UNDER`. An unset target classifies as `WITHIN`; `warningMessage` switches on the classification to choose the text.

All 46 tests pass, and `git diff --check` passes.

> Since this is a profile-related feature, it would make sense to be able to modify it from the Edit Profile menu as well (it should also be modifiable at its present location).

<details><summary>2 previous messages</summary>

> I’ll add the daily calorie target to the Edit Profile form while keeping the Food Log control. I’m checking how profile creation and editing currently share the form so the new field stays optional for new profiles and existing targets are retained.
>
> <details><summary>Edited 4 files</summary>
>
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/ProfileService.java` (+28 -1)
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+1 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/BuffStoogesApplication.java` (+8 -3)
>
> </details>
</details>

Added **Daily calorie target** to the shared Create/Edit Profile form. Changes save with the rest of the profile; new profiles default to 0, and the Food Log target editor remains available. Updated the FR9 checklist and prompt log.

All 46 tests pass, and `git diff --check` passes.

> Looks good.  One last UX request: If the user inputs no calorie target, that should be acceptable and default to the sentinel value 0.  Additionally, if the stored calorie target is 0, the field should initially present empty.  Finally, the "Calories per day; 0 disables warnings" message does not fit within the text box.

<details><summary>2 previous messages</summary>

> I’ll make blank input equivalent to 0 in both target fields, display stored 0 as an empty field, and shorten the Food Log field hint so it fits.
>
> <details><summary>Edited 3 files</summary>
>
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+1 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/BuffStoogesApplication.java` (+12 -7)
>
> </details>
</details>

Both target fields now accept blank input as 0 and appear empty when the stored target is 0. I shortened the hint to `kcal (0 = off)`.

All 46 tests pass, and `git diff --check` passes.
