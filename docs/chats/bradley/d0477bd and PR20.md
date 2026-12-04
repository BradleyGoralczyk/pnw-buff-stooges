> Read /docs/AGENTS.md to catch up on the mission of this repository.  Though not originally described by the four-version plan, we have hit a meaningful milestone worth demarcating and have tagged the latest version of the Buff Stooges software as v0.4. Every functional requirement has been implemented as described by our software requirements specification document! After this version, all functionality we plan to add is extra, emerged from discoveries made while using and testing the application. This specifically is NOT version 1.0, as that version indicates the completion of the course project.  Our roadmap now includes the following versions.  Please update all appropriate documentation to reflect this updated plan.
>
> - v0.5: features and bugfixes found during development.
> - v1.0 a graphical overhaul (time permitting).
>
> Here is a list of planned features and fixes.  Please add this to the /docs/future-work.md document for other agents to understand.
>
> \
> Bugfix: Editing the user profile from dashboard then cancelling goes back to the profile selection screen rather than the dashboard.\
> \
> Muscle Groups: sorting should be based on date last exercised, not alphabetical.\
> \
> Dashboard: Add a protein range warning based on the user's protein recommendation (like the calorie warning).\
> \
> Dashboard: Allow the user to see historic workout streak data by scrolling by month or by year.  Note: the calendar display should only need what is currently shown, not all historic data.\
> \
> Food Log: Add the ability to see historic data.  Date selector can be the same as the comparison date field from muscle groups menu.\
> \
> Exercise Library: When adding an exercise to a plan, there should be the option to create a new workout plan containing just that exercise.\
> \
> Workout plans: Add the ability to edit workout plans.\
> \
> Workout plans: Add the ability to clone an existing workout plan.\
> \
> Workouts: Show next exercise in workout when following a plan.\
> \
> Feature: The Exercise library currently only contains lifting exercises.  Add cardio exercises to exercise library so that they may be a part of workout plans.\
> \
> Workouts: The contents of a workout should determine the session's type.  Session type combo box should instead be used as a filter option for workout plans.  It will be necessary to restore the visibility of both lifting and cardio controls so that workouts that extend beyond the end of a plan can add whatever the user wants.\
> \
> User Profiles: export and import user profiles (without requiring user to open %APPDATA%) with a save as and open dialog, respectively.\
> \
> Feature: The ability to create custom exercises for this user (stored in profile) or all users (stored in persistent location for application).  This may be done from exercise library or from workout plan creator.

<details><summary>4 previous messages</summary>

> I’ll read the repository guidance and current roadmap docs, then update the version plan and future-work list so they agree with the v0.4 milestone and your new v0.5/v1.0 definitions.
>
> <details><summary>Edited 4 files</summary>
>
> - Wrote `./docs/implementation-plan.md` (+10 -6)
> - Wrote `./README.md` (+9 -7)
> - Wrote `./docs/future-work.md` (+17 -1)
> - Wrote `./docs/ai-prompt-log.md` (+2 -0)
>
> </details>
>
> The main roadmap and backlog are updated. I’m checking for stale documentation that still treats v1.0 as the first completion of SRS requirements, and I’ll align any active version references while leaving historical prompt-log entries intact.
>
> <details><summary>Edited a file</summary>
>
> - Wrote `./README.md` (+1 -1)
>
> </details>
</details>

Updated the roadmap to distinguish the **v0.4 SRS completion milestone** from **v1.0 course-project completion**. The plan now assigns development discoveries and fixes to v0.5, with a graphical overhaul planned for v1.0 if time permits.

Added the supplied feature and bug-fix backlog to [future-work.md](/C:/Users/PNW_checkout/Documents/GitHub/pnw-buff-stooges/docs/future-work.md), updated the README’s requirement delivery versions and FR9 follow-up note, and recorded the direction change in the AI prompt log.

`git diff --check` passed. No application tests were run; this change only updates documentation.

> There's one common habit among the agents I've been working with that I'd like advised against in the appropriate markdown documents.  Some unit tests have been written that check the String return value of functions used by the JavaFX frontend.  This is unfortunately necessary in some cases where there is no lower-level function which returns an enumerated value, but I have seen agents redundantly checking both a lower-level return value and the string return value when that is unnecessary.  So I have two recommendations:
>
> 1. Prefer writing frontend-independent code that returns enumerated values.  The frontend can have its own functions that select the appropriate strings.
> 2. Don't build future unit tests that depend on specific return strings that may be later changed.
>
> Existing unit tests don't need to be changed at this time.

<details><summary>2 previous messages</summary>

> I’ll find the repo guidance and test strategy sections that cover design boundaries and unit-test expectations, then add this as a forward-looking convention. I’ll leave existing tests unchanged.
>
> <details><summary>Edited 3 files, ran 2 commands</summary>
>
> - Ran `rg -n "unit test|return value|JavaFX-independent|JavaFX|service test|presentation|String" docs/AGENTS.md docs/testing-strategy.md docs/implementation-plan.md`
> - Wrote `./docs/AGENTS.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+4 -0)
> - Wrote `./docs/ai-prompt-log.md` (+2 -0)
> - Ran `git diff --check; git status --short`
>
> </details>
</details>

Added the testing convention to [AGENTS.md](/C:/Users/PNW_checkout/Documents/GitHub/pnw-buff-stooges/docs/AGENTS.md) and [testing-strategy.md](/C:/Users/PNW_checkout/Documents/GitHub/pnw-buff-stooges/docs/testing-strategy.md): favor frontend-independent domain or enum results, and avoid redundant assertions or tests tied to changeable display wording.

Recorded the guidance in the AI prompt log. Existing tests were left unchanged. `git diff --check` passed.
