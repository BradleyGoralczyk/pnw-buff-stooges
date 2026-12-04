# Buff Stooges Requirements Summary

Source: `SRS.pdf` (dated October 31, 2026). This document summarizes the product scope and requirement baseline for implementation. See [`SRS-reference.md`](SRS-reference.md) for an unabridged Markdown transcription of the product perspective, product functions, requirements, priorities, constraints, assumptions, and user stories. Record approved changes here and in the final report.

## Product and users

Buff Stooges is a single-user-at-a-time, offline fitness desktop application for Windows. It helps beginners and avid gym-goers plan workouts, log training and nutrition, and review progress. The team has locked Java as the implementation language and selected JavaFX for the graphical UI, with Maven as the proposed dependency/build manager for VS Code. The application will use one local JSON file per profile, operating-system time for dates/timers/reminders, and audio output for the rest timer. Profile height is stored in centimeters and weight in kilograms; the preferred unit setting controls display and input conversion without changing stored values. It makes no network connections. Profiles are not password-protected; data security is therefore limited to the local storage medium. The app is informational, not medical advice.

The two primary user groups are beginners seeking guidance and avid gym-goers seeking detailed tracking. The app is English-only, supports imperial or metric preferences, and assumes users supply accurate personal/food data and have working sound output. The SRS assumes Monday-Sunday calendar weeks; a week counts toward a streak when it contains at least one workout. **Approved variation (2026-12-01):** FR12 uses daily workout streaks instead of weekly streaks, permits one rest day between workout days, and resets after two consecutive days without a workout. The dashboard reports a lost streak until the user logs another workout.

## Functional requirements

| ID | Requirement summary |
|---|---|
| FR1 | Create, select at startup, edit, and delete profiles with name, sex, height, weight, and preferred units; keep profile data separate. Deleting a profile deletes its workout and food data. |
| FR2 | Provide a built-in exercise library with name, equipment, description, and one or more muscle groups; search by group and return every matching exercise. Groups: arms, chest, core, glutes, upper legs, lower legs, shoulders, back. |
| FR3 | Create reusable named workout plans from an ordered list of library exercises. |
| FR4 | Start/finish workout sessions; log, edit, and delete lifting sets (weight and reps) and cardio time. Sessions include type, date, start, and end; set weights are stored in kilograms. |
| FR5 | Provide an adjustable rest timer (90-second default) with a visual alert and sound at zero. |
| FR6 | Show a configurable hydration reminder during an active workout (20-minute default). |
| FR7 | Calculate BMI and display a category from profile height and weight; use the stated metric/imperial formulas. |
| FR8 | Log, edit, and delete dated food entries containing name, calories, carbohydrate, protein, and fat values; allow multiple entries per day. Negative values are rejected. |
| FR9 | Set independent lower and upper daily calorie targets and show a non-intrusive warning when daily calories are strictly more than 20% below the lower target or above the upper target. Each target 0 means that side is unset; recheck after each saved food entry. |
| FR10 | Display a recommended daily protein range based on body weight and weekly training volume, using the referenced guidance; warn when today's intake falls outside the range. |
| FR11 | Display muscle groups with sorting (forward/reverse) and filters for last-exercised date and body category; derive dates from logged sessions. |
| FR12 | Track daily workout streaks, allowing up to one non-workout day between workout days; reset after two consecutive non-workout days and tell the user on the dashboard when a streak was lost. For a user with no workouts, show an explanation rather than a streak number. |
| FR13 | Display the past 12 months of workouts in a calendar grid; greater daily activity uses a more intense color. The JavaFX calendar uses four activity levels based on completed session minutes, distinct logged lifting exercises, and logged entry count; no workout is clear. |
| FR14 | Dashboard shows today's carbohydrate/protein/fat totals, calories versus target range, active calorie warning, and current streak or new-user explanation. |
| FR15 | Reject nonnumeric, zero, or negative weight, height, reps, and durations; reject negative calories/macros. Name the invalid field in the error. Zero calories/macros are permitted. |
| FR16 | Automatically save each profile's data to its own JSON file; an interrupted save must preserve the prior valid file. |

**Approved FR10 volume bands (2026-12-02):** display 1.2-1.4 g/kg/day for 0-3 workouts in the trailing seven days, 1.4-1.6 g/kg/day for 4-5 workouts, and 1.6-1.7 g/kg/day for 6 or more workouts. Count distinct workout dates, not duplicate sessions on one date. These bands refine the SRS guidance because it cites the 1.2-1.7 g/kg/day range but does not state explicit weekly-volume thresholds.

**Approved FR10 dashboard warning (2026-12-03; delivered in v0.5):** show a non-intrusive warning when today's logged protein is below the recommended lower amount or above the recommended upper amount. The endpoints are inclusive; no warning appears at either endpoint or between them.

**Approved FR9 improvement (2026-12-02; delivered in v0.5):** calorie tracking supports independent lower and upper daily limits. Either limit may be 0 to disable that side; both 0 disables warnings. Each enabled boundary retains the SRS's strict 20% warning rule. The profile JSON format is now version 6; existing version 5 alpha files are skipped unchanged without migration. After v1.0, migration follows the supported-version policy in [`AGENTS.md`](AGENTS.md).

**v0.5 custom exercises:** The Exercise Library allows creating strength or cardio exercises for the active profile or for all profiles on the computer. Profile-specific exercises are stored in profile JSON format 7; shared exercises are stored in the application data directory. Existing format 6 profiles are skipped unchanged without migration under the pre-v1.0 policy.

**FR5/FR6 notification decision (2026-12-02):** Rest timer and hydration alerts use the user's per-profile notification preference: desktop notification by default, or a non-modal in-app toast. Desktop alerts fall back to the in-app toast when the operating system tray API is unavailable. The hydration interval is configurable in profile settings and defaults to 20 minutes. Both settings are stored in profile JSON. Format 4 added the notification preference; format 5 adds the interval. Pre-release v3 and v4 profiles are skipped unchanged without migration under the pre-v1.0 policy in [`AGENTS.md`](AGENTS.md).

### Priority from the SRS

- **Must have:** FR1, FR2, FR4, FR8, FR9, FR12, FR14, FR15, FR16.
- **Should have:** FR3, FR5, FR6, FR7, FR10, FR11, FR13.
- **Could/won't for the initial release:** data import/export, custom exercises, per-exercise progress charts, settings screen, and malformed-file recovery.

## Non-functional requirements

| ID | Quality attribute | Acceptance target |
|---|---|---|
| NFR1 | Platform/technology constraint | Run on Windows 10/11; Java implementation; JavaFX GUI; existing JSON library for file I/O. |
| NFR2 | Performance | Show profile selection within 10 seconds on an 8 GB RAM PC with SSD. |
| NFR3 | Performance | Search/sort/filter within 1 second; save a log entry within 3 seconds; dashboard within 5 seconds for a profile with two years of logs. |
| NFR4 | Timer accuracy | Stay within ±1 second for durations up to 20 minutes; alert within 1 second of zero. |
| NFR5 | Calculation accuracy | BMI to one decimal, matching a reference calculator on 20 metric/imperial cases; daily macro and calorie totals exact. |
| NFR6 | Reliability | Preserve prior valid data if killed during save, by writing a temporary file then renaming. |
| NFR7 | Privacy/security | Make zero network connections. No encryption or access control; data protection depends on storage media. |
| NFR8 | Usability | At least 2 of 3 first-time testers create a profile and log a first workout in under 10 minutes without instructions. |
| NFR9 | Validation usability | Name the offending field in 100% of validation error messages. |
| NFR10 | Scalability | Support 20 profiles, each with up to three years of logs, while meeting NFR2 and NFR3. |
| NFR11 | Maintainability/testing | Automated unit tests cover at least 80% of lines in BMI, protein, calorie warning, and streak calculation modules. |

## User stories and acceptance criteria

| Story | User need | Acceptance criterion |
|---|---|---|
| US1 (FR2) | A beginner searches the library by muscle group to choose exercises for that area. | Searching `chest` returns only chest-tagged exercises and includes every chest-tagged exercise in the library. |
| US2 (FR12) | An avid gym-goer wants a daily workout streak that permits a rest day. | Workouts on three days, with at most one non-workout day between them, display `3 workout days`; after two consecutive non-workout days the streak resets to zero and the dashboard explains the loss. |
| US3 (FR9) | A bodybuilder wants an alert when calories are more than 20% from target. | With a 2,000 kcal target, 2,401 kcal warns; exactly 2,400 kcal does not. |
| US4 (NFR8) | A first-time user wants to create a profile and log a first workout without instructions. | Of three first-time testers, at least two finish within 10 minutes. |

## Design references and implementation cautions

The class diagram and two sequence diagrams in the SRS express an earlier design for selected features, not a complete or binding architecture. The class diagram centers on profile/food/calorie warning and workout streak behavior, contains fields/operations marked TBD, and does not model the full SRS scope. The calorie-warning sequence describes creating and storing a food entry, checking a date's daily total against the target (with unset target returning false), and presenting a warning. The streak sequence describes dashboard -> workout service -> repository -> streak calculator, with counting stopped at the first missing week. Treat these as traceability context; if implementation changes the design, update the design docs and explain why in the report.

Clarify these SRS inconsistencies rather than silently coding an interpretation:

- The BMI category table lists underweight below 18.5, normal 18.5 to 25, overweight 25 to 30, and obese 50 and above. This leaves BMI values from 30 to 50 unspecified and appears likely to contain a typo. FR7 implementation treats 25 as the inclusive upper bound for normal and uses the conventional obese threshold of 30 or above; these are explicit working interpretations pending team confirmation. NFR5's 20-case reference comparison remains a release validation item.
- US4 refers to NFR9, although the no-instructions first-use target is NFR8; NFR9 is field naming in validation errors.
- Phase 3.2 handout says due Dec. 3, 2026; this SRS says Dec. 5, 2026. Use the earlier deadline pending instructor/course-site clarification.
- The SRS says “Java (or the final language choice)” in NFR1 despite earlier Java-only phrasing. The team resolved this on 2026-11-30: use Java. JavaFX is selected as the GUI framework; Maven is the proposed build/dependency tool for straightforward VS Code support.

## Source of truth and changes

The v0.5 cardio-library addition extends FR2's built-in catalog with typed cardio activities. Cardio activities can be browsed separately and added to workout plans; workout plans continue to store ordered exercise names, allowing the upcoming workout-type/plan-filtering feature to classify their contents without a second cardio-only plan model.

Use these requirements to plan features, tests, the README traceability table, and final coverage report. Update this summary and the report when the team approves a requirement change; label deferred or partial behavior honestly.

The original FR1 wording does not prescribe the persisted unit for profile height and weight. On 2026-12-01, the team selected metric canonical storage (centimeters and kilograms) with Imperial/Metric preference used only at input and display boundaries. Profile JSON includes a `dataVersion` field. FR3 introduced profile format 3 with profile-owned `workoutPlans`; FR5/FR6 added the notification preference in format 4 and configurable hydration interval in format 5; the v0.5 FR9 range uses format 6 and custom profile exercises use format 7. Current loading skips unsupported, missing, or future versions without changing them. Profile formats before v1.0 are pre-release alpha: incompatible changes may bump the version without migration, with skipped alpha files remaining on disk. Starting with v1.0, incompatible format changes require migration code from supported prior released versions, per `docs/AGENTS.md` and `docs/testing-strategy.md`.

**Workout type filtering (delivered in v0.5):** workout plans are classified from their library exercise contents as lifting, cardio, or mixed. The workout screen filters plan choices by that type and includes a **No Plan** option. Active sessions derive their type from logged lifting sets and cardio entries; lifting-only and cardio-only sessions remain type-specific, while sessions containing both become mixed. Both activity controls remain available for extra work after a plan is complete. After an unplanned workout finishes, the user may save its distinct logged activities as a new, titled plan.
