# SaarDives

Command-line ocean-cleanup simulation in Kotlin. It reads a hex-tile ocean map, the corporations with their
ships, and a scenario of events and tasks (JSON files checked against JSON Schemas), simulates tick by tick and
prints a deterministic log that ends in statistics.

Audience: engineers and recruiters looking at the owner's portfolio. The README is written for them.

## Stack

- Kotlin 1.9.24 on the JVM, compiled for JDK 17 (Gradle toolchain).
- Gradle 8.10.2 wrapper. It only runs on JDK 17 for now; set `JAVA_HOME` to a JDK 17.
- Libraries: kotlinx-serialization-json, org.json and json-sKema (schema validation), kotlin-logging with
  slf4j-simple.
- Quality: kotlin-test (JUnit 5), detekt with detekt-formatting, JaCoCo.

## Structure

- `src/main/kotlin/de/unisaarland/cs/se/selab/`: `Main.kt` (command line), `control/` (simulation phases),
  `data/`, `event/`, `parser/`, `enums/`, `task/`.
- `src/main/resources/schema/`: JSON Schemas for the input files.
- `src/test/`: unit tests and their input files.
- `src/systemtest/`: end-to-end tests that compare the simulation log line by line, and their input files.
- `config/detekt/detekt.yml`: lint rules.
- `docs/DECISIONS.md`: decision log.

## Commands

- Unit tests: `./gradlew test`
- Lint: `./gradlew detektMain detektTest`
- Run: `./gradlew run --args="--map <file> --corporations <file> --scenario <file> --max_ticks <n>"`
- `./gradlew build` does not work yet: the system tests still depend on a test runner that is not public.

## Conventions

- Kotlin official code style, 4-space indentation, lines of at most 120 characters (detekt enforces this).
- No `@Suppress` annotations.
- The log format is the contract: system tests compare the output line by line, so any change to a log message
  needs matching test changes.
- Names, packages and comments are project-specific; the project's background is described only in the README.
- Every bug fix comes with a regression test.
