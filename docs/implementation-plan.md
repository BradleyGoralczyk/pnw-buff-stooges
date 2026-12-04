# Phase 3.2 Implementation Plan

This plan summarizes the procedure in `Phase_3_2_Implementation.pdf` and gives the current version roadmap for Buff Stooges. It is a working plan: update it when scope or sequencing changes and record the reason in the team report.

## Goal and constraints

Deliver a working, demonstrable application that implements the Phase 1 functional requirements, addresses non-functional requirements, and follows the Phase 2 design and Phase 3.1 UI/UX design. When implementation requires a design change, update the relevant documents in `docs/` and explain the change in the report. Use the existing GitHub repository, work incrementally over the project month, and ensure both team members contribute under their own accounts.

The application must run from the README instructions on a clean clone. The project SRS specifies an offline Java desktop application for Windows with local JSON storage. Never commit secrets or rewrite/delete Git history to conceal work.

## Technology decision

The team has locked Java as the implementation language and selected JavaFX for the desktop GUI. Maven is the proposed build and dependency manager, which fits the VS Code Java workflow and can resolve JavaFX modules and Windows native artifacts from declared dependencies. Keep business logic separate from UI classes so calculations and persistence remain testable. Start with JavaFX controls and add FXML only if it makes the chosen screen design easier to maintain. Pin mutually compatible JDK and JavaFX versions in the project build configuration when scaffolding the application; document the exact versions and clean-clone run command in the README.

JavaFX is a good fit for this project because it is a current Java GUI toolkit with CSS styling, layouts, and controls suitable for the dashboard and multi-screen data entry. The trade-off is that it adds JavaFX dependencies and build configuration compared with Swing; Maven and the VS Code Java extensions keep that setup repeatable. Microsoft's VS Code Java GUI guide documents creating and running a Maven-based JavaFX project, and OpenJFX documents Maven/Gradle dependency setup.

## Version roadmap

The original four-version plan is superseded by the milestone reached at v0.4. The tagged v0.4 release implements every functional requirement in the SRS. It is a meaningful requirements-completion milestone, not the course-project completion represented by v1.0. Work after v0.4 is additional functionality and fixes discovered through development and use.

| Version | Target | Planned scope | GitHub evidence |
|---|---|---|---|
| v0.1 | End of week 1 | Runnable project skeleton, core domain and persistence foundation; first vertical slice for FR1 profiles and FR2 exercise search. | Tag `v0.1`; README install/run instructions. |
| v0.2 | End of week 2 | Basic UI connected to logic; implement the core workout and food logging paths (FR4, FR8), validation (FR15), and automatic per-profile saving (FR16). Expand automated tests alongside each feature. | Merged feature PRs; tag `v0.2`; FR test coverage. |
| v0.3 | End of week 3 | Complete the other must-have behavior: calorie target/warnings (FR9), streaks (FR12), and dashboard (FR14); validation/error handling across implemented flows. Add at least one test per implemented FR. | Tag `v0.3`; FR tests. |
| v0.4 | Requirements-completion milestone | All functional requirements described in the SRS are implemented. This release does not signify course-project completion. | Tagged `v0.4`. |
| v0.5 | Post-requirements follow-up | Features and bug fixes discovered during development and use; see [`future-work.md`](future-work.md). | Tag `v0.5` when the follow-up slice is ready. |
| v1.0 | Course-project completion (time permitting) | Graphical overhaul; complete final project documentation, evidence, and submission materials. | Tag `v1.0`; GitHub Release with release notes; final docs and report. |

Keep the README's FR-to-feature-to-version table synchronized with actual delivery. Additional post-v0.4 work does not change the SRS completion milestone; track it in `future-work.md` and report actual delivery versions.

## Engineering workflow

### Design and code

- Treat the updated class diagram, sequence diagrams, and UI/UX design as the starting specification. Trace diagram messages to method calls where appropriate.
- Keep code readable: meaningful names, small methods, one responsibility per class, no copied blocks, and comments that explain why. Use a formatter or linter consistently.
- Validate input and handle invalid data, missing items, and permission failures. Implement relevant alternative flows from the sequence scenarios.
- Write automated tests as features are built, at least one test for the main logic of every implemented FR. Run tests before each merge.
- Select at least two Phase 1 NFRs and collect evidence such as measurements, tests, or screenshots.
- Keep credentials and tokens out of Git; use environment variables or ignored local configuration.
- README must include project description, installation, run and test instructions, and a table mapping every FR to its feature and delivery version.

### GitHub collaboration

- Create a feature branch for each feature or FR; do not develop directly on `main`. Before branching, inspect and preserve existing work, fetch `origin`, switch to local `master`, and run `git pull --ff-only origin master`. Confirm `git rev-parse master` equals `git rev-parse origin/master`, then create the feature branch from that up-to-date base. If another worktree has `master` checked out, update it there or base a new worktree on the verified `origin/master` commit rather than using stale local history.
- Merge through pull requests. The teammate who did not author the change reviews it and leaves at least one comment.
- Make small, logical commits with descriptive messages. Both team members must commit through their own GitHub accounts, with work spread over the month.
- Tag `v0.1`, `v0.2`, `v0.3`, `v0.4`, `v0.5`, and `v1.0`; publish `v1.0` as a GitHub Release with short release notes.
- Keep code, tests, README, diagrams, UI/UX files, report, slides, and AI prompt log in the repository (documents in `docs/`).

### AI use and evidence

- Work with AI one feature, class, or bug at a time. Provide the relevant requirement, design context, and language/framework.
- Read, run, and test AI output; change or reject incorrect output before committing. Every team member must understand and be able to explain committed code.
- Do not provide private data to AI tools.
- Maintain `docs/ai-prompt-log.md` as work happens. For each significant prompt, record date, version/FR, exact prompt, brief description of AI output, and what was changed/rejected and why.
- The report and presentation must summarize AI use, one case where output was wrong or changed, and lessons learned.

## Final report and submission

Prepare one `Phase3_2_Report.pdf` per team, maximum 8 pages plus the prompt log appendix, and keep a copy in `docs/`. Include: project overview and repository link; FR/NFR coverage and status/version; final class diagram and design changes; version history; testing and NFR evidence; AI use and reflection; challenges/lessons; and contributions supported by Git history. One team member submits the PDF on Brightspace; deliverables must already be in GitHub.

The handout says the due date is Dec. 3, while the SRS states Dec. 5, 2026. Confirm the course's authoritative deadline with the instructor/course site and plan against the earlier date until resolved. The assignment handout's grading table also contains an unfilled weight placeholder; verify the actual course weighting separately.

## Working record

As this plan changes, add a dated note below describing the change and reason.

- 2026-12-03: Replaced the original four-version allocation after tagging v0.4 as the milestone where all SRS functional requirements are implemented. v0.5 now groups extra features and fixes discovered during development; v1.0 remains course-project completion and is planned for a graphical overhaul if time permits.
- 2026-12-03: Implemented the approved FR9 calorie target range in profile format 6, with independent zero-disable lower/upper targets and strict 80%/120% warnings in the profile editor, Food Log, and dashboard. Existing v5 alpha profiles are skipped unchanged without migration; updated FR9 storage and acceptance documentation.
- 2026-12-03: Added the v0.5 FR10 dashboard warning for protein intake below or above the inclusive recommended range. The dashboard derives the recommendation from body weight and recent distinct workout days, then compares it with today's logged protein; added boundary tests and an acceptance checklist.
- 2026-12-03: Added dashboard workout-history browsing for month and year ranges. The calendar service now builds only an inclusive requested range and reports distinct workout days plus the longest streak within that range; JavaFX controls provide Month/Year selection and Previous/Next navigation. Removed the delivered item from `docs/future-work.md`.
- 2026-12-03: Added v0.5 Food Log history in the main Food Log window: an in-window date selector defaults to today and filters that day's entries and nutrient totals. Historic entries remain editable/deletable; no profile schema change was needed.
- 2026-12-03: Added v0.5 custom exercise creation from Exercise Library. Exercises can be saved to the active profile or shared across all profiles on the computer. Profile-owned exercises use profile format 7; existing format 6 alpha profiles are skipped unchanged. Custom exercises are available in library filters and workout plan creation/details.
- 2026-12-03: Added profile export/import to the v0.5 profile picker. Export uses a Save As dialog and import uses an Open dialog; imported supported format 7 files become separate profiles with new IDs. Unsupported or missing versions are rejected without modifying the source or existing profiles.

- 2026-11-30: Initial plan drafted from the Phase 3.2 handout and SRS; FR sequencing is a proposed baseline and should be reconciled with the UI/UX design and team schedule.
- 2026-11-30: Locked Java as the implementation language and selected JavaFX for the GUI; Maven is the proposed build/dependency manager for a repeatable VS Code workflow.
- 2026-11-30: Added the Maven/JavaFX v0.1 starter window, JavaFX run/build instructions, and Maven Wrapper. The project builds under JDK 21; interactive button behavior is implemented but could not be visually exercised because the Windows UI inspection helper was unavailable.
- 2026-11-30: Made the JavaFX application explicitly modular and updated the VS Code debugger and Maven plugin main-class declarations. This addresses the Java launcher requirement that `javafx.graphics` be on the module path when starting a JavaFX `Application` subclass.
- 2026-12-02: Implemented FR5 and FR6 together on `feature/FR5-6-workout-notifications`: adjustable 90-second-default rest timer, configurable hydration alerts (20-minute default), desktop tray notifications with in-app toast preference/fallback, and profile JSON storage versions 4 and 5 for the notification preference and interval. Existing v3/v4 alpha files are skipped unchanged; no migration is implemented.
- 2026-11-30: Implemented the FR1 profile-management vertical slice on `feature/FR1-profile-management`: startup selection, create/edit/delete, field validation, and separate atomic JSON profile files with workout/food data owned by each profile. Added Jackson and documented current README coverage. The delete confirmation explains that profile-owned workout and food data will also be removed because the data is stored in the profile file.
- 2026-12-01: Added `docs/testing-strategy.md` to define isolated service, persistence, and UI acceptance test layers and map a test approach to every FR. Extracted profile lifecycle, input parsing, and unit conversion rules from JavaFX into `ProfileService`, added JUnit Jupiter/Maven Surefire, and added temporary-directory FR1 tests; `mvnw verify` passes all 15 test cases. This delivers the first automated tests in v0.1, ahead of the original v0.2 target.
- 2026-12-01: Renamed the JavaFX entry class from `HelloApplication` to `BuffStoogesApplication` and updated Maven and VS Code launch configuration references to match the app's actual role.
- 2026-12-01: Set profile height/weight storage to canonical centimeters/kilograms. Preferred units now affect presentation and interpretation of edited input only; changing the preference while leaving measurements untouched preserves their exact stored values. Added a one-time v1 JSON migration so existing Imperial profile files convert once and retain their display preference. `mvnw verify` passes all 17 FR1 cases, including canonical storage and legacy migration.
- 2026-12-01: Follow-up decision: removed automatic profile migration because the profile model is still changing quickly. Keep the JSON `dataVersion` field (current version 2), and initially reject older or unversioned profile files without modifying them. Migration can be reconsidered after the data model stabilizes. Updated FR1 tests and confirmed `mvnw verify` passes all 18 cases.
- 2026-12-01: Changed unsupported profile-version handling from throwing an error to skipping those files during loading. Their contents remain unchanged, and the FR1 tests/docs now verify the skip behavior.
- 2026-12-01: Implemented FR4 on `feature/FR4-workout-sessions` with JavaFX-independent session/lifting/cardio services, profile-owned JSON persistence, injected-clock timestamp tests, and a JavaFX workout screen. Set weights remain canonical in kilograms while Imperial profiles convert for input and display. Lifting/cardio edits and deletion are preserved as profile-owned session data.
- 2026-12-01: Restricted workout data entry by session type: lifting sessions accept lifting sets only, cardio sessions accept cardio entries only, and mixed sessions accept both. System-clock start and end timestamps remain recorded and are displayed in the workout session UI.
- 2026-12-01: Improved FR4 set and cardio entry forms into single modal dialogs for add and edit actions. Each dialog validates all fields together on OK, keeps valid field values after an error, and does not close until input is accepted or canceled.
- 2026-12-01: Replaced the separate FR4 Start/Finish controls with a single toggle action: it displays Start without an active workout and Stop during an active workout. The session type selector is disabled while active, and Stop finishes the active session even if another history row is selected.
- 2026-12-01: Implemented FR2 on `feature/FR2-exercise-library` with a fixed built-in exercise catalog, enum-backed supported muscle groups, JavaFX-independent search service, exercise-details UI, and focused JUnit coverage for all groups plus empty/unknown queries.
- 2026-12-01: Started FR8 on `feature/FR8-food-logging`. Added profile-owned typed food entries with dated CRUD, exact decimal nutrient values, JSON persistence, validation for nonnegative calories/macros, a food log UI, and isolated service/persistence tests; `mvnw test` passes all 36 tests. Added a manual FR8 UI checklist; human acceptance remains outstanding.
- 2026-12-01: Implemented FR9 by adding an additive daily calorie target to profile JSON, date-specific calorie totals, strict 20% warning boundaries, target editing and inline Food Log feedback. Kept dataVersion at 2 because missing target fields safely default to 0; bumping it would make the current loader skip every existing profile. Added automated FR9 coverage and a manual UI checklist.
- 2026-12-01: Compatibility review corrected the FR9 storage-version decision: defaulting an absent field lets the new reader load old JSON, but strict old application versions can reject JSON containing the new field. Published history remains unchanged. Future profile-schema changes require a documented read/write compatibility decision, a versioned/migrated format, and fixtures from the prior release; older binaries cannot be made forward-compatible retroactively by changing only the current loader.
- 2026-12-01: Implemented FR14 on `feature/FR14-dashboard` with a JavaFX-independent dashboard aggregator that combines today's exact macro/calorie totals, the existing calorie target warning, and a consecutive Monday-Sunday workout streak. The profile landing screen now presents the dashboard and a new-user explanation replaces streak data for profiles with no workouts.
- 2026-12-01: Implemented the approved FR12 variation alongside FR14: streaks count workout days, allow one non-workout day between workouts, reset after two consecutive non-workout days, and the dashboard reports a lost streak. Added the requested searchable SRS Markdown transcription and recorded this first SRS deviation in the requirements and reference edition.
- 2026-12-01: Split the dashboard streak status and next-step guidance into two labels, added encouragement for active streaks, and refreshed the active in-memory profile from saved data after workout start/finish so the streak updates without a profile switch.
- 2026-12-01: Implemented FR7 early on `feature/FR7-bmi`: a JavaFX-independent BMI calculator formats results to one decimal and classifies the active profile on the dashboard. Since the SRS leaves BMI 30–50 undefined, the implementation uses 30 as the obese threshold and treats 25 as the inclusive upper bound for normal; these interpretations are documented pending team confirmation. Added unit coverage and manual dashboard checks; the 20-case NFR5 reference comparison remains outstanding.
- 2026-12-01: Fixed profile loading to stream-scan the root JSON for `dataVersion` before Jackson binds the full `Profile`. Unsupported versions containing newer unknown fields are now skipped without a deserialization failure; regression coverage puts `dataVersion` after the unknown property.
- 2026-12-01: Started FR3 on `feature/FR3-workout-plans` with profile-owned named plans and ordered library exercise references. Incremented profile `dataVersion` to 3 because FR3 changes the persisted profile contract. The loader checks the version before binding JSON, skips unsupported/missing/future versions without changing them, and defers migration until v1.0.
- 2026-12-02: Integrated workout plans into tracking: starting from an optional plan snapshots its name and ordered exercise list into the session, and set entry suggests the next planned exercise. Added exercise descriptions to plan creation, adding library selections to existing plans, empty-workout cancellation, session-type-specific tracking sections, and a compact session history row. Editing a profile now also preserves its workout plans. Approved a calorie target range variation and deferred its implementation to `docs/future-work.md` as a separate behavior slice. Automated tests and interactive UI acceptance were not run during this change.
- 2026-12-02: Clarified the profile-version policy in `docs/AGENTS.md`: pre-v1.0 schemas are alpha and may change with a version bump but no migration, accepting that older alpha files may be skipped unchanged; after v1.0, incompatible schema changes require explicit migration code, recovery copies, and source-version persistence tests. This supersedes the stricter future-change wording in the earlier compatibility note above; FR9's deferred-work guidance was updated to match.
- 2026-12-02: Follow-up to FR5/FR6: moved the per-profile notification preference from its temporary sidecar into the profile JSON, incremented storage format 3 to 4, and removed sidecar persistence and deletion behavior. No migration was added under the pre-v1.0 alpha policy.
- 2026-12-02: Added a per-profile hydration reminder interval with a 20-minute default, positive whole-minute validation, and scheduler use of the selected interval. Incremented profile storage from 4 to 5 under the pre-v1.0 alpha policy; v4 profiles are skipped unchanged without migration.
- 2026-12-02: Fixed the FR4 empty-workout regression by separating `cancelEmptySession` from `finishSession`. The UI's **Cancel** action removes an empty session, while `finishSession` preserves its previous timestamp-and-save behavior expected by the existing service test. The failing targeted test now passes unchanged.
- 2026-12-02: Started FR11 with a feature branch and a JavaFX-independent muscle-group history service. Body-category filtering uses the broad Upper body, Lower body, and Core categories; Upper body contains arms, chest, shoulders, and back; Lower body contains glutes, upper legs, and lower legs; Core contains core. Forward/reverse sorting, date filters, and never-exercised filtering derive from logged lifting sets and built-in exercise tags.
- 2026-12-02: Added JavaFX-independent `RestTimer` and `HydrationReminderSchedule` state logic with unit tests for default/custom durations, exact one-shot expiry, positive values, configurable cadence from session start, missed-poll behavior, and active-session ownership. Added profile persistence checks for default and custom notification settings across edits/reloads. The full `mvnw test` suite passes all 73 tests.
