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

The starter window displays “Hello World!” and an **OK** button. Selecting **OK** closes the application.

## Build

```powershell
.\mvnw.cmd clean package
```

The Maven Wrapper pins the Maven distribution used by the project. JavaFX version and the JDK release target are declared in `pom.xml`.

## Tests

Automated tests will be added alongside implemented requirements. Once present, run them with:

```powershell
.\mvnw.cmd test
```

## Requirements and project records

- [Requirements summary](docs/requirements.md)
- [Implementation plan](docs/implementation-plan.md)
- [AI prompt log](docs/ai-prompt-log.md)

The FR-to-feature-to-version coverage table will be maintained here as features are delivered.
