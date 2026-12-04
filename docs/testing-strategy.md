# Testing Strategy

This document describes how to verify each functional requirement without coupling core behavior to JavaFX screens, a real user profile folder, the network, or the current clock. Add requirement-specific cases as each feature is implemented and keep this matrix aligned with `requirements.md`.

## Test layers

1. **Unit tests** exercise domain rules and services directly. Keep calculations, validation, search, aggregation, and state transitions in plain Java classes that accept their inputs as arguments. Do not create a JavaFX stage for these tests.
2. **Persistence integration tests** use the real JSON repository with a JUnit `@TempDir`. Each test receives a fresh directory, checks the files written and data reloaded, and lets JUnit remove the directory afterward. Never point tests at `%APPDATA%` or `~/.buff-stooges`.
3. **UI acceptance checks** verify JavaFX navigation and user-visible behavior after the service tests pass. Keep a short manual checklist for each screen. Add automated UI tests only where stable test hooks make them reliable; do not put calculations or persistence rules exclusively in UI event handlers.

### Test stable behavior, not presentation wording

Prefer frontend-independent functions that return domain values or enums, then map those values to display strings in JavaFX. Unit tests should assert the lower-level result once; do not also assert the frontend string when it is only a presentation of that same result. If there is no lower-level value-producing function, a string assertion can be appropriate when needed to cover behavior, but do not add future unit tests that depend on exact UI wording unless the wording itself is a defined requirement. This keeps tests useful through ordinary text and UI refinements.

### Profile JSON version policy

Before v1.0, profile JSON is a pre-release alpha format and may change without migration code. Increment `Profile.CURRENT_STORAGE_VERSION` when a schema change is incompatible. Older alpha profile files may be skipped by the new app; the current loader checks the version before binding and is believed to leave mismatched files unchanged, but this has not been verified for every failure mode. Record the change and its data impact. Persistence fixtures and migration tests are useful but are not a release gate for pre-v1.0 schema changes.

Starting with v1.0, every incompatible schema change must increment the version and provide migration code from supported prior released versions. Before binding, check the stored version; migrate in explicit order; write atomically; preserve an original recovery copy; and leave unknown future versions untouched. Persistence tests must use representative fixtures for each supported source version and verify user-data preservation, new-version round trips, migration failure safety, unknown-future handling, and documented downgrade behavior. Older binaries may reject newer profile files.

`ProfileStore` currently scans the JSON root with a streaming parser to read `dataVersion` before binding to `Profile`. Unsupported, missing, and unknown-future versions are skipped unchanged. Profile format 4 includes the FR5/FR6 notification preference; format 5 adds the configurable hydration interval, defaulting to 20 minutes; format 6 stores separate lower and upper calorie targets; format 7 stores profile-owned custom exercises. Pre-release v3 through v6 profiles are skipped unchanged; no migration is implemented under the pre-v1.0 policy. Shared custom exercises are stored separately in `custom-exercises.json` in the application data directory.

Run the automated suite from the repository root:

```powershell
.\mvnw.cmd test
```

Maven writes detailed reports to `target/surefire-reports/`. Tests should be repeatable, independent, and named after the behavior they verify. Do not use real personal data or shared persistent test fixtures.

## Requirement test plan

| Requirement | Isolated test boundary and key assertions |
|---|---|
| FR1 | `ProfileService` with a temporary `ProfileStore`: create/serialize/reload all fields with height in centimeters and weight in kilograms regardless of preference; list/select separate profiles; edit fields while preserving owned data; change preference without changing unedited canonical measurements; delete one profile file and its workout/food data without affecting another; reject invalid required fields and skip older or missing data versions without modifying those files. UI acceptance checks cover startup picker and confirmation/error messages. |
| FR2 | Exercise-library repository and search service: for every supported group, results include every matching exercise and exclude all non-matches; test unknown and empty queries. Keep the exercise data fixture local and fixed. |
| FR3 | Workout-plan service: create, edit, clone, rename, retrieve, and delete named plans; verify independent copies and exercise order, reject invalid/duplicate names and exercise references, and cover missing plan IDs. |
| FR4 | Workout-session service: start/finish timestamps and type; add/edit/delete lifting sets and cardio time; verify set weight conversion/storage in kilograms. Inject a `Clock` for date/time cases. |
| FR5 | `RestTimer`: verify 90-second default, positive custom duration, exact zero transition once, reset, and rejection of zero/negative durations. UI adapter acceptance verifies one sound and visual notification via the chosen channel/fallback. |
| FR6 | `HydrationReminderSchedule`: verify 20-minute default, positive custom interval, cadence anchored to session start, no duplicate/burst reminders after late polls, and no reminders for another/stopped session. `ProfileServiceTest` verifies interval and channel defaults, validation, save/reload, and preservation across profile edits. |
| FR7 | `BmiCalculator`: metric and imperial-equivalent reference cases, one-decimal formatting, positive finite measurements, and category boundary tests. The implementation uses obese at BMI 30 or above pending team confirmation of the SRS's apparent typo. |
| FR8 | `FoodEntryService` and profile JSON repository: create/edit/delete dated entries, allow multiple entries per day, persist/reload exact macro and calorie values, accept zero values, and reject negative values with a field-named error. |
| FR9 | `CalorieTargetService`: persist independent nonnegative lower/upper targets, reject lower greater than an enabled upper target, total calories for a date, treat 0 as disabling that side, suppress warnings at exact 80%/120% of each enabled boundary, and warn strictly outside. Verify saved food entries affect the next calculation and v5 profiles are skipped unchanged. |
| FR10 | Pure protein-range calculator: body-weight conversion and each weekly-training-volume band, including boundaries and invalid input; classify today's logged intake as below, within, or above the inclusive recommendation range. |
| FR11 | Muscle-group query service: forward/reverse ordering and last-exercised/body-category filters from session fixtures; verify empty and boundary date cases. |
| FR12 | Pure streak calculator with fixed session dates: consecutive workout days, one-rest-day allowance, reset after two consecutive non-workout days, lost-streak state, and no-workout explanation state. |
| FR13 | `WorkoutCalendarService`: map sessions into a Monday-first trailing 12-month grid; verify day range, duration/exercise-volume intensity levels, month/year boundaries, malformed dates, and empty days. |
| FR14 | Dashboard aggregator: combine food totals, target/warning, and streak outputs for a fixed date; verify new-user state and exact totals. Use service fixtures rather than UI controls. |
| FR15 | Validation unit tests by field: reject nonnumeric, zero, and negative weight/height/reps/durations; reject negative calories/macros but permit zero; assert each message names its field. |
| FR16 | JSON repository tests in `@TempDir`: one file per profile, automatic save/reload, profile data isolation, and simulated write/move failure preserving the previous valid JSON. Keep tests off the user's data directory. |

### Profile export/import portability coverage

`ProfileServiceTest` verifies exporting an existing profile to JSON, importing it as a separate profile with a new ID, preserving profile-owned custom exercises and data, rejecting unsupported or missing profile formats, and retaining unsupported source files unchanged. Profile edits also preserve profile-owned custom exercises.

### Profile export/import manual acceptance checklist

- [ ] Open the profile picker and confirm the selected profile enables **Export**.
- [ ] Choose **Export**, select a destination in a normal Save As dialog, and confirm the profile JSON is saved outside the application data folder.
- [ ] Close and relaunch, choose **Import**, select the exported JSON, and confirm it appears as a separate profile with its name.
- [ ] Select the imported profile and confirm its owned workouts, foods, plans, and profile-owned custom exercises are available.
- [ ] Import the same exported file twice and confirm the original and imported profiles remain separate.
- [ ] Attempt to import an older or unsupported profile file and confirm an error is shown without changing or replacing existing profiles.

For each implemented FR, include at least one test of its primary rule in the same change. Add failure-path and boundary cases where the requirement defines them. UI usability targets such as first-use completion time require human acceptance sessions; unit tests cannot establish those outcomes.

## Current FR13 coverage

`WorkoutCalendarServiceTest` verifies the rolling 12-month boundary, Monday-first date grid, today's activity, empty-day level, duration plus logged exercise-volume scoring, malformed/out-of-range date handling, explicit month/year ranges, reversed-range rejection, and range streak summaries. The dashboard renders the result as a JavaFX calendar heatmap with hover details and Month/Year browsing controls. Range queries filter sessions before building grid activity, avoiding out-of-range activity aggregation. Each workout day gets at least the lightest level. Intensity uses `minutes + 15 × distinct logged lifting exercises + logged entry count`, categorized as 1–29, 30–59, 60–89, and 90+ points. This is a visible interpretation of the SRS's undefined “greater daily activity” measure; no profile storage change is involved.

### FR13 manual acceptance checklist

- [ ] Open a profile dashboard and confirm the calendar shows the trailing 12 months in a Monday-first grid.
- [ ] Open the dashboard and confirm Year is the default calendar display mode.
- [ ] Confirm the controls appear in Year, Month, View, Previous, Next order.
- [ ] Switch the calendar to Month view, choose a month and year, and confirm only that month is displayed with that month's workout summary.
- [ ] Switch to Year view and confirm the full-year grid and workout/streak summary update and the Month field becomes inactive.
- [ ] Use Previous and Next and confirm they move the selected month or year and reload the corresponding range.
- [ ] Enter a year outside 1–9999 or enter a nonnumeric year and confirm the calendar shows a field-specific validation message.
- [ ] Enter a valid historic or future year and confirm Month/Year view updates beyond the previous selector limits.
- [ ] Confirm days without workouts are clear and a short workout appears in the lightest color.
- [ ] Log a longer workout and a workout with more distinct exercises; confirm higher activity receives a darker level.
- [ ] Hover over calendar days and confirm the date and activity detail appear.
- [ ] Check the grid across a month boundary, a year boundary, and leap day when within the displayed range.
- [ ] Finish a workout, return to the dashboard, and confirm its date appears; restart the app and confirm saved workout history remains visible.
- [ ] Switch profiles and confirm the calendar only reflects the selected profile's sessions.
- [ ] Confirm the dashboard remains usable at the default window size and can scroll to reach the calendar and controls.

## Current FR1 coverage

`ProfileServiceTest` runs with JUnit Jupiter through Maven Surefire. It uses a temporary JSON directory and verifies canonical metric persistence regardless of preferred units, current data-version persistence, skipping older or missing versions without modifying the files, separate profile selection, edit preservation of workout and food data, exact preservation of unedited measurements when preferences change, per-profile deletion, invalid-field rejection (including nonnumeric text and field-named messages), and display/input conversion. It does not launch JavaFX, so screen layout and dialogs still require an acceptance check.

### FR1 manual acceptance checklist

- [ ] On a fresh local data directory, launch into the profile picker and create an Imperial or Metric profile with Male or Female selected.
- [ ] Try a blank name, missing sex, nonnumeric height/weight, and zero or negative height/weight; confirm each invalid input is identified and no profile is saved.
- [ ] Close and relaunch; confirm the created profile remains selectable. Create a second profile and confirm both appear.
- [ ] Edit a profile, change units without editing height or weight, save and reopen the JSON file; confirm the displayed values convert while the stored centimeter/kilogram values remain exactly unchanged.
- [ ] Delete one profile, confirm the warning describes deleting its owned data, and verify the other profile remains selectable.

## Current FR2 coverage

`ExerciseServiceTest` runs through Maven Surefire without JavaFX or persistence dependencies. It verifies that every supported muscle group returns exactly the fixture exercises tagged with that group, that the `chest` case includes every chest exercise and excludes all others, and that empty/unknown searches behave consistently. Strength entries have supported muscle-group tags; cardio entries are categorized separately and do not need muscle-group assignments.

`ExerciseServiceTest` also verifies that cardio entries are returned by type search, have no lifting muscle groups, and are excluded from strength group searches. `WorkoutServiceTest` verifies that a cardio catalog entry is accepted in a plan, appears as the next planned exercise, and advances after a matching cardio entry is saved.

### FR2 manual acceptance checklist

- [ ] Launch, create or select a profile, and open **Exercise Library**.
- [ ] Search each supported muscle group and confirm results display only exercises tagged with that group.
- [ ] Select an exercise and confirm it shows equipment, muscle groups, and a description.
- [ ] Search for **Chest** and confirm every chest-tagged library exercise appears.
- [ ] Return to the profile and confirm the library is available without losing the selected profile.
- [ ] Choose **Cardio** and confirm the library shows cardio activities with equipment and descriptions, while muscle-group filtering is enabled for All exercises and Strength and disabled only for Cardio.
- [ ] Add a cardio activity to a workout plan and confirm it appears in the plan's saved order and details.
- [ ] Create a strength exercise with a name, equipment, instructions, and at least one muscle group; confirm it appears in the filtered library and can be added to a workout plan.
- [ ] Create a cardio exercise with no muscle group; confirm it appears under Cardio and can be added to a plan.
- [ ] Create an exercise without sharing it, switch profiles, and confirm it is absent there; return to the original profile and confirm it remains after restarting.
- [ ] Create an exercise with **Share with all profiles on this computer**, switch profiles, and confirm it appears in the library and can be selected in a workout plan.
- [ ] Try a blank name, equipment, or instructions, no muscle group for strength, and a duplicate exercise name; confirm the exercise is rejected and not saved.
- [ ] For each invalid field, click **OK** and confirm the dialog remains open, retains all entered values and selections, and displays the validation message inline; correct the field and confirm the exercise then saves.
- [ ] Confirm profiles stored in format 6 are skipped unchanged by the format 7 loader.

## Current FR4 coverage

`WorkoutServiceTest` runs through Maven Surefire with a fixed `Clock` and a temporary JSON directory. It verifies session type derivation from logged lifting/cardio contents, date, start/finish timestamps, prevention of overlapping active sessions, lifting-set and cardio create/edit/delete behavior, mixed sessions that allow both entry kinds, metric kilogram persistence for lifting weights, positive-value validation with field-named errors, and rejection of entries or edits after a session is finished.
It also verifies that a followed workout plan advances from the first unlogged planned exercise to the next and reports plan completion after all planned exercises have lifting sets.

### FR4 manual modal acceptance checklist

- [ ] Open **Add Set** and confirm Exercise, Weight, and Reps are shown in one dialog.
- [ ] Enter valid values in different fields and leave one invalid; press OK and confirm the dialog remains open and all entered values remain visible.
- [ ] Open **Add Cardio** and confirm Activity and Duration are shown in one dialog with the same retained-input behavior on validation failure.
- [ ] Confirm Edit Set and Edit Cardio use the same modal-field behavior with existing values prefilled.
- [ ] Confirm the workout control says **Start** when no session is active, changes to **Stop** when one is active, and stopping finishes that active session.
- [ ] Choose a workout plan before starting; confirm the session retains the plan name and offers its ordered exercises as set-name suggestions.
- [ ] Select a workout plan, then choose **No Plan** from the plan dropdown and confirm the next workout starts without a plan.
- [ ] Finish an unplanned workout and choose to save it as a new plan; enter only a title, confirm its distinct recorded activities are saved automatically, and verify the new plan is selected in the dropdown.
- [ ] Finish another unplanned workout and decline the save prompt; confirm no plan is created.
- [ ] In an unplanned workout, add a lifting set and confirm the Exercise field offers strength exercises in a dropdown; add cardio and confirm the Cardio activity field offers cardio activities.
- [ ] While following a lifting or mixed plan, confirm the next-exercise guidance shows the first planned exercise, advances after a set is logged for that exercise, and says **Plan complete** after the final planned exercise is logged.
- [ ] Confirm deleted or changed set exercise names update the next-exercise guidance correctly.
- [ ] Start and cancel an empty workout; confirm it disappears from history and does not contribute to streaks. Confirm the action says **Cancel** while it is empty.
- [ ] Confirm lifting and cardio activity sections remain visible for an active workout.
- [ ] Add both a lifting set and a cardio entry to the same active workout and confirm the session is classified as Mixed.
- [ ] Complete a plan, then add an extra lifting set or cardio entry and confirm both Add actions remain available.
- [ ] Confirm each history row puts type and start/end timestamps on one line.

## Current FR8 coverage

`FoodEntryServiceTest` exercises food-entry CRUD and JSON persistence using a temporary profile directory. It checks multiple entries on the same date, exact `BigDecimal` values after reload, edits and deletes, chronological listing, zero nutrient values, and field-named errors for negative calories and each macro. The entry form and date-filtered food log are JavaFX screens and still need a manual acceptance pass.

### FR8 manual acceptance checklist

- [ ] Open **Food Log** from an active profile and add two entries for the same date.
- [ ] Confirm each entry shows its date, name, calories, carbohydrates, protein, and fat.
- [ ] Edit one entry and confirm the changed date and values appear after leaving and reopening the food log.
- [ ] Delete one entry and confirm the other entry remains.
- [ ] Try a blank name, nonnumeric value, and negative value in each nutrient field; confirm an error names the invalid field and the entry is not saved.
- [ ] Enter zero for calories and macros and confirm the entry is accepted.
- [ ] Restart the application and confirm saved entries remain with the selected profile.
- [ ] Open **Food Log** and confirm it defaults to today's date and shows only today's entries.
- [ ] Change the in-window date selector to a historic date with multiple entries; confirm only that date's foods appear and daily calories/macronutrients total correctly.
- [ ] Select a date with no entries, then another historic date; confirm the empty day shows zero totals and the list updates immediately.
- [ ] Edit and delete a historic entry, then confirm the selected day's list and totals update; return to today's date and confirm those entries were left intact.

## Current FR9 coverage

FR9 now stores independent lower and upper calorie targets in profile format 6. The pre-v1.0 loader skips existing v5 profiles unchanged; no migration is implemented.

### FR9 manual acceptance checklist

- [ ] Set lower and upper targets of 1,800 and 2,200 kcal; confirm the range remains after leaving and reopening the profile.
- [ ] Edit each bound in the profile editor and Food Log range editor; confirm both screens show the saved values consistently.
- [ ] With bounds 1,800/2,200 kcal, confirm 1,440 and 2,640 show no warning, while 1,439.99 and 2,640.01 trigger the respective warning.
- [ ] Set the lower target to 0 and confirm no low-calorie warning appears, while the enabled upper-bound warning still works.
- [ ] Set the upper target to 0 and confirm no high-calorie warning appears, while the enabled lower-bound warning still works.
- [ ] Set both targets to 0 and confirm no calorie warning appears for any total.
- [ ] Enter a negative target and a lower target greater than the enabled upper target; confirm each is rejected with a field-specific message.
- [ ] Save, edit, and delete today's food entries and confirm the displayed total and warning update each time.
- [ ] Confirm a v5 profile file is skipped unchanged by the v6 application.

## Current FR3 coverage

`WorkoutPlanServiceTest` runs with JUnit Jupiter through Maven Surefire and a temporary profile store. It verifies named plan create/retrieve/rename/delete operations, ordered exercise names after profile reload, unique names, required plan names, required and valid library exercise references, missing plan IDs, lifting/cardio/mixed plan classification, plan filtering by session type, and creation from the distinct recorded activities in an unplanned workout.

### FR3 manual acceptance checklist

- [ ] Select a profile and open **Workout Plans**.
- [ ] Create a named plan, add multiple library exercises, reorder them, and confirm the plan saves.
- [ ] Select the plan and confirm it displays its exercises in the saved order.
- [ ] Rename the plan and confirm the new name appears after leaving and reopening it.
- [ ] Try a blank plan name or create a plan with no exercises; confirm the screen identifies the offending field and no plan is saved.
- [ ] Delete a plan and confirm it is removed without affecting workout sessions or other plans.
- [ ] Restart the application and confirm saved plans remain with the selected profile.
- [ ] Confirm plans owned by one profile do not appear while another profile is active.
- [ ] Filter plans by Lifting, Cardio, and Mixed and confirm only plans containing the matching exercise types are shown.
- [ ] In Exercise Library, select an exercise and add it to an existing plan; confirm it appears at the end.
- [ ] In the plan creation dialog, select an exercise and confirm its description is visible.
- [ ] In the create and edit plan dialogs, confirm muscle-group filtering is enabled for All exercises and Strength and disabled only for Cardio; filter exercises and confirm Add moves only selected visible exercises into the ordered plan list.
- [ ] Start a workout from a plan, then delete that plan; confirm the workout retains its plan name and exercise suggestions.
- [ ] Create a plan with the same exercise listed multiple times; confirm each occurrence appears as the next exercise in order and only advances after a matching set/cardio entry is logged.
- [ ] During a plan workout, confirm the matching entry button says **Add Next Set/Cardio** and the other says **Add Extra Set/Cardio**; confirm both use plain **Add Set/Cardio** labels when no plan is selected.
- [ ] Start a mixed plan with a strength exercise followed by a cardio activity; confirm the next-exercise label identifies each type, Add Set pre-fills the strength name, Add Cardio pre-fills the cardio name, and logging either advances the plan in order.
- [ ] Select a plan and use **Edit** to change its name and ordered exercises; confirm saving updates the plan and preserves its ID.
- [ ] Try editing a plan to a blank name, no exercises, or another plan's name; confirm the screen explains the issue and does not save.
- [ ] Enter a duplicate name or blank name in the create/edit dialog; confirm the dialog remains open, entered exercises are retained, and the name can be corrected and retried.
- [ ] Select a plan and use **Clone**; confirm a new plan receives a suggested unique name and a copy of the ordered exercises.
- [ ] Edit the clone and confirm the original plan's name and exercises remain unchanged.
- [ ] In Exercise Library, select an exercise, then choose **Create new workout plan**; enter a unique name and confirm a plan is created containing only that exercise.
- [ ] With no existing plans, select an exercise in Exercise Library and confirm the app offers a plan name instead of reporting that plans must be created elsewhere.
- [ ] Try a blank or duplicate name in the single-exercise plan dialog; confirm it remains open and can be corrected.

## Current FR11 coverage

`MuscleGroupHistoryServiceTest` exercises FR11 without JavaFX or profile-storage dependencies. It verifies that the latest lifted-exercise date is derived from matching built-in exercise names across logged sessions, broad upper-body/lower-body/core filters narrow the group list, never-exercised rows are returned correctly, tied dates have stable label ordering, and invalid session dates or unknown exercises are ignored. Date-based order is also covered by the manual UI checklist.

### FR11 manual acceptance checklist

- [ ] Open **Muscle Groups** from the dashboard and confirm all eight muscle groups appear.
- [ ] Log or finish lifting exercises for a group and confirm that group shows the session date as `Last exercised`.
- [ ] Select **Newest exercised first** and confirm muscle groups logged most recently appear before groups exercised earlier; groups never exercised appear last.
- [ ] Select **Oldest exercised first** and confirm older dates appear first and never-exercised groups appear before dated groups.
- [ ] Confirm muscle groups with the same last-exercised date are ordered consistently by label.
- [ ] Filter by **Upper body**, **Lower body**, and **Core** and confirm the expected muscle groups remain in each category.
- [ ] Filter by `Never exercised` and confirm only groups without matching logged lifting exercises appear.
- [ ] Filter by an on-or-after or on-or-before date and confirm boundary dates are included.
- [ ] Switch profiles and confirm the displayed history belongs only to the selected profile.
- [ ] Restart the application and confirm saved workout history remains the source for FR11 dates.

## Current FR5/FR6 coverage

`RestTimerTest` covers rest timer boundaries and one-shot expiry. `HydrationReminderScheduleTest` covers configured cadence, workout ownership, stopping, and late polling. `ProfileServiceTest` covers saved defaults and custom profile settings through edits and reloads. The JavaFX application polls these services once per second and presents alerts via the profile's desktop/in-app setting; desktop alerts use the Java desktop tray API and fall back to a six-second in-app toast when unavailable. Manual UI acceptance is outstanding.

### FR5 manual acceptance checklist

- [ ] Open **Edit Profile**, choose **Desktop notification**, save, and confirm the choice remains selected after reopening the profile editor.
- [ ] In **Workouts**, start a rest timer with no duration change and confirm it counts down from 90 seconds.
- [ ] Start a timer with a custom positive duration and confirm the displayed countdown follows it; try zero or nonnumeric input and confirm the error names Rest duration.
- [ ] Let a timer reach zero and confirm a visual alert appears and the computer plays a sound.
- [ ] Choose **In-app notification**, save, and confirm the timer alert appears as an in-app toast.
- [ ] With desktop notifications selected on a system without tray support, confirm alerts fall back to the in-app toast.
- [ ] Switch profiles and confirm each profile retains its own notification choice; delete a profile and confirm its preference is removed with it.
- [ ] Change the hydration reminder interval in **Edit Profile**, save, reopen the editor, and confirm the custom interval remains selected.
- [ ] Enter zero or nonnumeric text for the interval and confirm the form identifies Hydration reminder interval and does not save.

### FR6 manual acceptance checklist

- [ ] Leave the interval at its default and start a workout; confirm no hydration reminder appears before 20 minutes.
- [ ] At 20 minutes, confirm a hydration reminder appears through the selected notification channel.
- [ ] Set the interval to 1 minute, start a new workout, and confirm reminders arrive at one-minute intervals.
- [ ] Change the interval while editing the active profile and confirm the next reminder follows the new interval.
- [ ] Finish the workout before the next interval and confirm no later hydration alert is shown for that session.
- [ ] Restart the app with an active workout and confirm hydration timing resumes from that session's original start time.

## Current FR7 coverage

`BmiCalculatorTest` verifies metric calculations, equivalent imperial profile measurements, one-decimal display, positive finite input validation, and every category boundary. FR7 reads the profile's canonical centimeter/kilogram measurements and presents the result on the dashboard; it does not change persisted profile data.

### FR7 manual acceptance checklist

- [ ] Open the dashboard for a profile with known height and weight; confirm BMI appears to one decimal place with a category.
- [ ] Edit the profile height or weight, save, and confirm the dashboard BMI updates.
- [ ] Switch preferred units and confirm the BMI remains the same because the underlying measurements are unchanged.
- [ ] Check values around BMI 18.5, 25, and 30; confirm categories change at the documented boundaries.
- [ ] Confirm the dashboard layout remains usable at the default window size.

## Current FR10 coverage

`ProteinRangeCalculatorTest` verifies metric and imperial-equivalent weights, the 0-3, 4-5, and 6+ workout bands at their boundaries, invalid weight/session input, trailing seven-calendar-day distinct workout-day counting, and strict below/above warning boundaries. The dashboard combines this pure calculation with the profile's canonical weight and logged workout sessions and today's food protein total.

### FR10 manual acceptance checklist

- [ ] Open the dashboard and confirm the recommended protein range appears with a grams-per-day range.
- [ ] For a profile at 70 kg, confirm 0-3 workout days use 84-98 g/day and 4-5 workout days use 98-112 g/day.
- [ ] Confirm 6 or more distinct workout days in the trailing seven days use 112-119 g/day.
- [ ] Confirm workout days outside the trailing seven-day window do not change the band.
- [ ] Switch to imperial units and confirm the same protein recommendation is shown for the same canonical weight.
- [ ] For a 70 kg profile in the 0-3 workout band, log less than 84 g of protein today and confirm a warning says intake is below the recommended range.
- [ ] Log exactly 84 g or 98 g and confirm no protein warning appears; log more than 98 g and confirm the above-range warning appears.
- [ ] Edit today's food entries and confirm the dashboard protein warning updates to reflect the new total.

## Current FR14 coverage

`DashboardServiceTest` exercises the dashboard as a JavaFX-independent aggregation. It verifies exact today's carbohydrate, protein, fat, and calorie totals; excludes entries from previous dates; applies calorie and protein range warnings; shows new-user streak state; and reports the daily workout streak and loss state. The approved FR12 rule allows one non-workout day between logged workout days and resets after two consecutive non-workout days.

### FR14 manual acceptance checklist

- [ ] Select a profile and confirm the dashboard opens with today's date.
- [ ] Add or edit food entries for today and confirm carbohydrate, protein, fat, and calorie totals update exactly.
- [ ] Confirm calories and the configured target range are shown together and the warning follows the strict per-boundary 80%/120% limits.
- [ ] With no workouts, confirm the dashboard explains how daily streaks work rather than showing a streak number.
- [ ] Log workouts on three dates with one non-workout day between each and confirm the dashboard shows `3 workout days`.
- [ ] Confirm a workout yesterday still leaves the streak active today, even if no workout is logged today.
- [ ] Leave two consecutive days without a workout and confirm the streak is zero and the dashboard says it was lost.
- [ ] Log a workout after a lost streak and confirm a new streak starts at one workout day.
- [ ] Finish a workout, return to the dashboard, and confirm the streak reflects it immediately without switching profiles or restarting.
- [ ] Restart the application and confirm the dashboard reloads saved food and workout data for the selected profile.
- [ ] Open **Edit Profile** from the dashboard, change the name or calorie range, save, and confirm the dashboard returns without an exception and the change persists when the profile is reopened from the picker.
- [ ] Open **Edit Profile** from the dashboard, change a field, then cancel; confirm the dashboard returns with the original profile data unchanged.
- [ ] From the profile picker, edit a profile and cancel; confirm the picker remains visible. Also cancel profile creation and confirm the picker remains visible.

### Graphical overhaul manual acceptance checklist

- [ ] Launch the app and confirm the profile picker uses consistent spaced controls and readable theme styling.
- [ ] Select a profile and confirm the dashboard has a left navigation shell, page title, and pale central workspace.
- [ ] Navigate from the sidebar to Discovery, Daily Calories, Workout Plans, Workouts, Settings, and back to Home; confirm each screen remains usable and navigation preserves the active profile.
- [ ] Open the Food Log and confirm entries are readable in a wide list with date, calories, protein, carbohydrates, and fats visible.
- [ ] Add and edit a food entry and confirm the themed form controls retain validation behavior and return to the Food Log after saving or canceling.
- [ ] Resize the default dashboard window and confirm the sidebar, dashboard content, and workout calendar remain reachable without overlapping controls.
- [ ] On the dashboard, confirm BMI and protein guidance appear in the compact summary row, and nutrition totals and streak guidance appear side by side.
- [ ] Confirm BMI appears in the profile details row beside sex, units, height, and weight rather than in a separate card.
- [ ] With a profile that has no workouts, confirm the no-workouts-logged card sits beside Recommended protein and nutrition totals remain below.
- [ ] Confirm the compact dashboard summary leaves substantially more vertical room for the workout streak-history calendar.
