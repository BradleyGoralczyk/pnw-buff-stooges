# Buff Stooges

An offline fitness tracking desktop application for Windows, built with Java 21 and JavaFX. The project uses Maven to manage JavaFX dependencies and build the app.

## Prerequisites

- JDK 21 (the `JAVA_HOME` environment variable must point to the JDK installation)
- Internet access on the first build so the Maven Wrapper can download Maven and Maven can resolve dependencies

You do not need a separate Maven installation. In Visual Studio Code, install the **Extension Pack for Java**, open this repository, and allow the Java extensions to import the Maven project.

## Run or debug in Visual Studio Code

Open **Run and Debug**, choose **Buff Stooges**, and press **F5** to launch it with the debugger. The project declares its JavaFX module in `module-info.java`, so VS Code can place JavaFX on the module path when it resolves the Maven project dependencies from `pom.xml`.

## Run the application

From the repository root in PowerShell:

```powershell
.\mvnw.cmd javafx:run
```

On macOS or Linux:

```sh
./mvnw javafx:run
```

The application opens with profile selection. Create a profile with a name, sex, height, weight, and preferred unit system, or select, edit, or delete an existing profile. Height and weight must be positive numbers; profile height is stored in centimeters and weight in kilograms, then converted for display according to the preferred units. Each profile and its owned workout and food data are stored together in a separate JSON file under `%APPDATA%\BuffStooges\profiles` on Windows. On other systems, files are stored under `~/.buff-stooges/profiles`. Profile files include a data format version; files with unsupported versions are skipped during loading and left unchanged. The current format is version 7; existing version 6 alpha profiles are skipped unchanged because custom profile exercises are now stored in the profile. Automatic migration is deferred while the profile model is changing. Custom exercises created for the active profile are saved with that profile; exercises marked shared are saved in `%APPDATA%\BuffStooges\custom-exercises.json` (or `~/.buff-stooges/custom-exercises.json`) and appear for every profile on this computer.
Use **Export** in the profile picker to save the selected profile and its owned data to a JSON file through a Save As dialog. Use **Import** to open a supported JSON profile file as a separate profile; imports receive a new profile ID and do not replace an existing profile.

## Build

```powershell
.\mvnw.cmd clean package
```

The Maven Wrapper pins the Maven distribution used by the project. JavaFX version and the JDK release target are declared in `pom.xml`.

## Tests

Run the automated tests with:

```powershell
.\mvnw.cmd test
```

Test scope and the test plan for each functional requirement are in [docs/testing-strategy.md](docs/testing-strategy.md). Maven stores test reports in `target/surefire-reports/`.

## Requirements and project records

- [Requirements summary](docs/requirements.md)
- [SRS reference edition](docs/SRS-reference.md)
- [Implementation plan](docs/implementation-plan.md)
- [Testing strategy](docs/testing-strategy.md)
- [AI prompt log](docs/ai-prompt-log.md)

## Requirement coverage

| Requirement | Feature | Version |
|---|---|---|
| FR1 | Create, select, edit, and delete profiles with separate profile-owned data. | v0.1 |
| FR2 | Search built-in and custom strength/cardio exercises by type and muscle group, view details, create profile-only or shared exercises, and add them to plans. | v0.1 + v0.5 |
| FR3 | Create, edit, clone, and delete reusable plans; add built-in or custom library exercises, follow plans during workouts, and filter plan choices by workout type. | v0.4 + v0.5 |
| FR4 | Start, finish, or cancel workouts; derive session type from logged lifting/cardio contents; add, edit, and delete lifting sets and cardio entries. Filter plans by lifting, cardio, or mixed type while keeping both activity controls available. | v0.1 + v0.5 |
| FR5 | Adjustable 90-second-default rest timer with sound and desktop/in-app visual alert. | v0.4 |
| FR6 | Configurable desktop/in-app hydration reminders during an active workout (20-minute default). | v0.4 |
| FR7 | Calculate BMI from saved profile measurements and show a one-decimal value and category on the dashboard. | v0.4 |
| FR8 | Log, edit, and delete dated food entries with calories and macronutrients; browse daily history. | v0.2 + v0.5 |
| FR9 | Configure independent lower/upper calorie targets and show inline warnings outside their strict 80%/120% thresholds. | v0.3 + v0.5 |
| FR10 | Show a recommended daily protein range and warn when logged protein falls outside it. | v0.4 + v0.5 |
| FR11 | Sort and filter muscle groups using logged workout history. | v0.4 |
| FR12 | Track daily workout streaks, allowing one rest day and resetting after two consecutive non-workout days. | v0.3 |
| FR13 | Display workout activity in a month/year-browsable color intensity calendar grid on the dashboard. | v0.4 + v0.5 |
| FR14 | Dashboard with today's macros, calories versus target, warning, and daily workout streak or loss message. | v0.3 |
| FR15 | Reject nonnumeric, zero, and negative profile/workout measurements; reject negative food calories/macros and name invalid fields. | v0.1-v0.2 |
| FR16 | Automatically save each profile's data to its own JSON file. | v0.1 |

The application was tagged **v0.4** after implementing every functional requirement in the SRS. This marks requirements completion, not course-project completion. **v0.5** is for extra features and fixes discovered during development and use; **v1.0** represents course-project completion and includes a graphical overhaul if time permits. See [the follow-up roadmap](docs/future-work.md).
