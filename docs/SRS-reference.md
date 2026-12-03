# SRS Reference Edition

This is a Markdown transcription of the requested text sections from `SRS.pdf`, dated October 31, 2026. It preserves the source requirements and wording (including source typos and ambiguities) so that future project work can consult searchable Markdown. Where a project-approved decision changes the source, the variation is stated after the source material and is also maintained in `requirements.md`.

## 2. Overall Description

### 2.1 Product perspective

The Buff Stooges workout app will be a standalone software system designed to provide a streamlined fitness tracking experience for gym-goers. The software system will be developed using Java and will be hosted on the Windows platform.

System interfaces: The system shall interact with its environment in four ways:

- **User interface:** A graphical interface used by one person at time, through which the Dashboard and all other screens are presented.
- **File system:** One JSON file per user profile (FR16).
- **Audio output:** The computer’s sound output, used to play the rest timer alert (FR5).
- **Operating system clock:** Used for dates, session times, timers, and reminders (FR1, FR4, FR5, FR6, FR11, FR12, FR13).

### 2.2 Product functions

The Buff Stooges workout app will provide the following functions for its users.

#### 2.2.1 Profile management

Create, select, edit, and delete user profiles with name, sex, height, weight, and unit preference, keeping each user’s data separate (FR1).

#### 2.2.2 Exercise library and workout planning

Brows and search the built-in exercise library by muscle group, and build reusable named workout plans (FR2, FR3).

#### 2.2.3 Workout tracking and in-session aids

Start and finish workout sessions, log sets and cardio time, and use the rest timer and hydration reminders during a session (FR4, FR5, FR6).

#### 2.2.4 Nutrition and body metrics

Calculate BMI, log food and macros, set a calorie target with warnings, and view a recommended protein range (FR7, FR8, FR9, FR10).

#### 2.2.5 Progress tracking

View muscle groups by when they were last exercised, the weekly streak, and the 12-month activity calendar (FR11, FR12, FR13).

#### 2.2.6 Dashboard

See today’s macro totals, calories versus target, and the current streak on the home screen (FR14).

#### 2.2.7 Data validation and storage

Reject invalid numeric input with a clear message and save each user’s data automatically in JSON files (FR15, FR16).

### 2.4 Constraints

The development of the Buff Stooges workout app is subject to a number of constraints that must be considered during the design and implementation process. These constraints include:

- **Time constraints:** The project has a tight timeline, with a project submission date of December 5th, 2026.
- **Team constraints:** The system is built by a team of two students who are both developers and product owners.
- **Technology constraints:** The system will be written in Java, run on Windows 10 and 11, and use an existing JSON library for file input and output (NFR1).
- **Offline constraint:** The system shall not use the network (NFR7).
- **Storage constraint:** User data is stored as one JSON file per user (FR16).
- **Budget constraint:** There is no budget, so only free software and libraries are used.
- **Regulatory note:** The app is informational. BMI categories, calorie warnings, and protein ranges are guidance only and are not medical advice.

### 2.5 Assumptions

- Only one person uses the application at a time.
- Users enter one’s own height, weight, and food data honestly and accurately.
- A calendar week runs from Monday to Sunday, and a streak counts consecutive calendar weeks that contain at least one logged workout.
- A daily calorie target of 0 means that no target has been set. No calorie warning is shown in that case.
- Weight of logged sets are stored in kilograms and converted for display when the user prefers imperial units.
- The computer has working sound output for rest timer alert. The visual notification is always shown as well.

### 2.6 Dependencies

- Java runtime and Windows operating system.
- An existing Java JSON library for reading and writing user files.
- A Java user interface toolkit (JavaFX, Swing, etc.).
- Published nutrition guidance for the protein recommendations (See Appendix 5.3).

### 2.7 Apportioning of requirements

Because the available time is short, the requirements have been apportioned into priorities. All non-functional requirements apply to the core requirements, so they are not mentioned here.

| Priority | Requirements | Rationale |
|---|---|---|
| Must Have | FR1, FR2, FR4, FR8, FR9, FR12, FR14, FR15, FR16 | Needed for the four user stories, the data handling that supports them, the dashboard, and to keep data valid and saved. |
| Should Have | FR3, FR5, FR6, FR7, FR10, FR11, FR13 | Valuable additions that are independent of the core stories; implemented as time allows. |
| Could / Won’t Have | Data export/import, custom exercises, per-exercise progress charts, settings screen, malformed-file recovery | Not needed for the first release. May be added by the v1.0 revision? |

## 3. Specific Requirements

### 3.1 Functional Requirements

The system shall...

#### 3.1.1 FR1 – User Profiles

Let users create, select (at startup), edit, and delete profiles (name, sex, height, weight, preferred units: imperial or metric). Each profile data is kept separate.

- Sex is chosen from Male or Female, and preferred units from Imperial or Metric.
- Profiles are stored locally and are not password protected (NFR7).
- A profile owns its workout sessions and food entries, so deleting a profile deletes them as well.

#### 3.1.2 FR2 – Exercise Library

Include a built-in exercise library, tagged by muscle group and equipment, that can be searched by muscle group.

- Each exercise has a name, a list of equipment, a description, and one or more muscle groups.
- The muscle groups are arms, chest, core, glutes, upper legs, lower legs, shoulders, and back.
- A search for a muscle group returns every exercise tagged with it.

#### 3.1.3 FR3 – Plan Builder

Let users create reusable, named workout plans made of an ordered list of exercises.

- Plans are built from exercises in the exercise library (FR2) and can be reused for later sessions.

#### 3.1.4 FR4 – Log workout

Let users start and finish a workout session and log sets (weight, reps) and cardio times and edit or delete logged entries.

- A session has a type (lifting or cardio), a date, a start time, and an end time.
- A logged set records a weight (stored in kilograms) and the number of repetitions.
- Cardio time is a time between the session’s start and end.

#### 3.1.5 FR5 – Rest Timer

Provide a rest timer between sets (default 90 s, adjustable) that shows a visual notification and plays a sound at zero.

- The user can change the duration of the timer.
- Approved implementation presentation: show the visual alert as a desktop notification by default, with a per-profile option for an in-app toast and automatic in-app fallback when desktop notifications are unavailable.

#### 3.1.6 FR6 – Hydration notifier

Show a hydration reminder every 20 minutes during an active workout session.

- A session is active from the moment a user starts it until the user finishes it (FR4).
- Approved implementation presentation: use the same per-profile desktop/in-app notification preference as FR5; desktop unavailability falls back to an in-app toast.
- Approved customization: the hydration interval is configurable in the profile, with the SRS's 20-minute interval as the default.

#### 3.1.7 FR7 – BMI calculator

Calculate and display BMI and its category (underweight, normal, overweight, obese) from height and weight.

- BMI is weight in kilograms divided by height in meters squared. For imperial units, BMI is weight in pounds divided by height in inches squared, multiplied by the constant 703.
- The formula and categories are the same for both sexes.

| Underweight BMI | Normal BMI | Overweight BMI | Obese BMI |
|---|---|---|---|
| Below 18.5 | 18.5 to 25 | 25 to 30 | 50 and above |

#### 3.1.8 FR8 – Food tracker

Let users log food entries (calories, carbohydrates, protein, fat) per day and edit or delete them.

- Each entry has a name, calories, and grams of carbohydrates, protein, and fat.
- Entries are grouped by date, and a day may contain many entries.
- Negative values are rejected (FR15).

#### 3.1.9 FR9 – Calorie Goal

Let users set a daily calorie target and warn them when the day’s logged calories are more than 20% above or below it.

- A target of 0 means that no target is set, and no warning is shown.
- The check runs automatically after each food entry is stored.
- The warning shall not be intrusive as to not interrupt remaining information logging. No pop-up window with confirmation.

#### 3.1.10 FR10 – Protein Goal

Display a recommended daily protein range (grams) calculated from body weight and weekly training volume.

- See Appendix 5.3 for published reference values for protein ranges.

#### 3.1.11 FR11 – Last time exercised

Display the muscle group list with sorting (forward/reverse) and filtering by date last exercised and body category.

- The date last exercised for a muscle group comes from the user’s logged sessions.

#### 3.1.12 FR12 – Streak tracker

Track and display the current streak of consecutive calendar weeks containing at least one workout.

- A calendar week with one workout day counts the same as a week with several (because rest days matter).
- Counting stops at the first week that has no logged workout.
- A new user who has no logged workouts is neither streaking nor failing, so instead of a streak number, the dashboard shows a message explaining how streaks work.

#### 3.1.13 FR13 – Calander activity log

Display the past 12 months of workouts as a calendar grid whose color intensity reflects logged activity.

- Each day is one cell. Days with more logged activity are drawn with a more intense color, and days with none use the lightest shade.

#### 3.1.14 FR14 – Main Dashboard

Show a dashboard home screen with today’s macro totals, calories vs. target, and the current streak.

- Macro totals are the day’s grams of carbohydrates, protein, and fat.
- The dashboard also shows the calorie warning from FR9 when it is active, and the streak explanation from FR12 for new users.

#### 3.1.15 FR15 – Invalid value rejector

Reject non-numeric, zero, or negative values for weight, height, reps, and durations (and negative calories or macros), with an error message naming the invalid field.

- For calories and macros, zero is accepted (a food can contain 0 g of fat).

#### 3.1.16 FR16 – User data file format

Save each user’s data automatically to its own JSON file.

- There is one file per profile, and the saving of data is automatic.
- Files are written safely so that an interrupted save does not damage the previous file (NFR6).

### 3.2 Non-functional Requirements

The system shall...

#### 3.2.1 NFR1 (Constraint)

Run on Windows 10 and 11, be written in Java (or the final language choice), and use an existing JSON library for file I/O.

#### 3.2.2 NFR2 (Performance)

Launch and show the profile selection screen within 10 seconds on a PC with 8 GB RAM and an SSD.

#### 3.2.3 NFR3 (Performance)

Complete search, sort, and filter operations within 1 second, save a log entry within 3 seconds, and show the dashboard within 5 seconds for a profile with 2 years of logs.

#### 3.2.4 NFR4 (Accuracy)

Keep the timers within ±1 second of real time for durations up to 20 minutes, with alerts firing within 1 second of zero.

#### 3.2.5 NFR5 (Accuracy)

Calculate BMI to one decimal place, matching a reference calculator on all 20 test cases (imperial and metric), and keeping daily macro and calorie totals exact.

#### 3.2.6 NFR6 (Reliability)

Leave the previous valid file intact if the app is killed during a save (write to a temp file, then rename).

#### 3.2.7 NFR7 (Security / Privacy)

Make zero network connections and provide no encryption or access control (data is only as secure as the storage media; this replaces the old NFR4).

#### 3.2.8 NFR8 (Usability)

Let at least 2 of 3 first-time testers create a profile and log a first workout in under 10 minutes without instructions.

#### 3.2.9 NFR9 (Usability)

Name the offending field in 100% validation of error messages.

#### 3.2.10 NFR10 (Scalability)

Support 20 profiles on one machine, each with up to 3 years of logs, while still meeting NFR2 and NFR3.

#### 3.2.11 NFR11 (Maintainability)

Have automated unit tests covering at least 80% of lines in the calculation modules (BMI, protein, calorie warning, streaks).

## 4. User Stories and Acceptance Criteria

### 4.1 Table A – User Stories

| # | Source | User Story | Acceptance Criterion |
|---|---|---|---|
| US1 | FR2 | As a beginner who isn’t sure where to start, I want to search for exercises by muscle group so that I can build a workout for the body area I want to train. | Given the exercise library is loaded, when I search for the muscle group “chest”, every result shown is tagged “chest” and every chest-tagged exercise in the library appears. |
| US2 | FR12 | As an avid gym-goer, I want to see my streak of consecutive weeks with at least one workout so that I stay consistent while still taking the rest days my body needs. | Given I logged at least one workout in each of the last 3 calendar weeks (but none in the week before that), including a week with only one workout day, when I open the dashboard, then my streak displays “3 weeks.” |
| US3 | FR9 | As a bodybuilder following a cutting or bulking plan, I want a warning when my logged calories are more than 20% off my daily target so that I can correct course for future days. | Given my daily calorie target is 2,000 kcal, when my logged total for the day reaches 2,401 kcal, then a warning is displayed (and none is displayed at exactly 2,400 kcal). |
| US4 | NFR9 | As a first-time user with no fitness-app experience, I want to set up my profile and log my first workout without reading instructions so that I don’t get discouraged and quit. | Given three first-time testers with no instructions, when each is asked to create a profile and log one workout, then at least two of them finish within 10 minutes. |

## Approved project variation

**Decision dated 2026-12-01:** The implementation replaces the SRS weekly streak with a daily workout streak to match common practice. A streak counts workout days and allows at most one consecutive non-workout day between them. Two consecutive non-workout days reset the current streak to zero. The dashboard tells the user when an existing streak has been lost; a profile with no workouts receives the new-user explanation. This approved variation supersedes the weekly wording above for implementation and acceptance.
