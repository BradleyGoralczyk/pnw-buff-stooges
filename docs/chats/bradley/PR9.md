> Read AGENTS.md to catch up on the mission of this repository.  My parter was working on FR14 (user dashboard) and realized it was closely tied to the completion of FR12 (streak tracker).  We have been asked to implement FR12 so that the dashboard pull request may be finished, albeit with some modifications to the requirements from the original SRS document:\
> \- Even though the SRS requires weekly streaks, we should instead implement daily streaks to match common practice.\
> \- Allows for at most one rest day between working workout days.\
> \- Reset the streak to zero after two non-working workout days.Let user know in dashboard when a streak was lost.\
> Since this marked the first intentional divergence from the original SRS document, it would be wise to mention this discrepancy in an appropriate markdown document.  Some AI agents occasionally reference the SRS PDF document for clarification because the existing markdown documents abridge its contents.  If it's not too much to ask, it may be a good idea to create an unabridged markdown edition of the product perspective, product functions, requirements (functional and non-functional), apportioning of requirements, constraints, assumptions, and user stories now to save compute in the future (and mention in AGENTS.md that checking the PDF for that information is a waste of effort from here on out).

<details><summary>5 previous messages</summary>

> I’ll read the repo guidance and current FR12/FR14 implementation first, then document the SRS divergence and build the tracker/dashboard changes around the project’s existing patterns.
>
> The dashboard already has weekly streak counting, so FR12 can be implemented by replacing that calculation and adding explicit loss state to the dashboard. I’m also checking the source SRS PDF directly for the requested unabridged Markdown edition; the existing summary has mangled character encoding in a few places, so I’ll preserve PDF text carefully and record the approved daily-streak rules as a separate change.
>
> <details><summary>Created a file, edited 4 files, deleted a file</summary>
>
> - Deleted `./src/main/java/edu/pnw/buffstooges/service/StreakCalculator.java` (+0 -43)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/StreakCalculator.java` (+48 -0)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/StreakCalculator.java` (+3 -3)
> - Wrote `./src/main/java/edu/pnw/buffstooges/BuffStoogesApplication.java` (+6 -4)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/DashboardService.java` (+2 -2)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/DashboardSnapshot.java` (+1 -0)
>
> </details>
>
> The chosen streak behavior is now: count workout days, allow one calendar day off between workouts, and mark the streak lost after two consecutive days without a workout. The dashboard will show the reset message only while there is no current streak; a workout on the recovery day starts a fresh streak.
>
> I’ve also extracted the SRS text. I’m adding the requested sections as a faithful transcription with the existing approved FR12 variation called out separately, and I’ll align the traceability and manual acceptance documentation to that behavior.
>
> <details><summary>Created a file, edited 8 files</summary>
>
> - Wrote `./README.md` (+3 -2)
> - Wrote `./docs/AGENTS.md` (+1 -0)
> - Wrote `./docs/requirements.md` (+4 -4)
> - Wrote `./docs/SRS-reference.md` (+270 -0)
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+7 -5)
> - Wrote `./src/main/java/edu/pnw/buffstooges/service/StreakCalculator.java` (+0 -1)
> - Wrote `./src/test/java/edu/pnw/buffstooges/service/DashboardServiceTest.java` (+15 -8)
> - Wrote `./docs/implementation-plan.md` (+1 -0)
>
> </details>
</details>

Implemented FR12 and updated the FR14 dashboard. Streaks now count workout days, allow one rest day between workouts, and reset after two consecutive days off. The dashboard explains the loss when the streak has reset and offers new users guidance.

Added the requested SRS Markdown reference and recorded the weekly-to-daily change in the requirements and project notes. Updated README coverage, the FR12 acceptance checklist, and existing dashboard tests to reflect the new rules.

`git diff --check` passed. I did not run the test suite.

> The streak text for new users is so long that it does not fit within the default window width.  My recommendation: split the streak text into two Labels: one for the current streak (includes the message "No workouts logged yet" for new users and "Your streak was lost..." for returning users) and the other which explains what the user must do next ("Log workouts with..." / "Log a workout to...").  Add a new message to the proposed second label encouraging those with streaks to keep it up.
>
> The workout streak message fails to update when a workout is done that day until the user switches profiles.

<details><summary>2 previous messages</summary>

> I’ll adjust the dashboard into two shorter streak labels and trace the workout save/return path so the dashboard refreshes as soon as the user finishes a workout.
>
> <details><summary>Edited 4 files</summary>
>
> - Wrote `./src/main/java/edu/pnw/buffstooges/BuffStoogesApplication.java` (+19 -8)
> - Wrote `./docs/ai-prompt-log.md` (+1 -0)
> - Wrote `./docs/implementation-plan.md` (+1 -0)
> - Wrote `./docs/testing-strategy.md` (+1 -0)
>
> </details>
</details>

Split the streak display into a status label and a next-step label, with wrapped guidance and encouragement for users with an active streak. After a workout starts or finishes, the app now reloads the saved profile so the dashboard shows the updated streak when you return.

Added a manual acceptance checklist item for this flow. `git diff --check` passed; I did not run tests.
