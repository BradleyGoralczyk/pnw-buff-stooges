# AI Prompt Log

Record significant AI prompts as work happens, as required by the Phase 3.2 assignment. Preserve the prompt text and briefly describe how its output was reviewed.

| # | Date | Version / FR | Prompt (copy the text) | What the AI produced | What changed or was rejected, and why |
|---|---|---|---|---|---|
| 1 | 2026-11-30 | v0.1 / project setup | `I appreciate your research. We need a project solution to start writing code to satisfy our requirements, so please write up a Maven build system capable of supporting JavaFX code. Get the repository far enough to produce a "Hello World" example with an OK button which closes the application.` | Added Maven configuration for Java 21 and JavaFX, the `HelloApplication` starter window, Maven Wrapper setup, and README run/build instructions. | Used a standard JavaFX controls application and Maven dependency management. The project environment had JDK 21 but no installed `mvn`, so the wrapper was included to make the build repeatable without a separate Maven installation. No generated code was rejected; the team should review and understand the starter before extending it. |
