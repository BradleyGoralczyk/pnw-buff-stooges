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

The application opens with profile selection. Create a profile with a name, sex, height, weight, and preferred unit system, or select, edit, or delete an existing profile. Height and weight must be positive numbers; profile height is stored in centimeters and weight in kilograms, then converted for display according to the preferred units. Each profile and its owned workout and food data are stored together in a separate JSON file under `%APPDATA%\BuffStooges\profiles` on Windows. On other systems, files are stored under `~/.buff-stooges/profiles`. Profile files include a data format version; files with unsupported versions are skipped during loading and left unchanged. Automatic migration is deferred while the profile model is changing.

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
- [Implementation plan](docs/implementation-plan.md)
- [Testing strategy](docs/testing-strategy.md)
- [AI prompt log](docs/ai-prompt-log.md)

## Requirement coverage

| Requirement | Feature | Version |
|---|---|---|
| FR1 | Create, select, edit, and delete locally stored profiles with separate profile-owned data. | v0.1 |
| FR2 | Built-in exercise library with equipment and muscle-group search. | v0.1 |
| FR3 | Reusable named workout plans. | Planned |
| FR4 | Start/finish workout sessions and log, edit, and delete lifting sets and cardio entries. | v0.1 |
| FR5-FR16 | See the [requirements summary](docs/requirements.md); not yet implemented. | Planned |
