# SaarDives

Command-line ocean-cleanup simulation in Kotlin. It reads a hex-tile ocean map, the corporations with their
ships, and a scenario of events and tasks (JSON files checked against JSON Schemas), simulates tick by tick and
prints a deterministic log that ends in statistics.

Audience: engineers and recruiters looking at the owner's portfolio. The README is written for them.

## Stack

- Kotlin 2.5.0 on the JVM, compiled for Java 17 (`jvmTarget` 17 and `-Xjdk-release=17`) by whichever JDK 17 or
  newer runs Gradle; builds and tests are checked on JDK 17, 21 and 25.
- Gradle 9.9.4 wrapper with a pinned distribution checksum. It stays on Gradle 9 while the build uses detekt 1.23,
  whose plugin calls Gradle methods that Gradle 10 removes (see `docs/DECISIONS.md`).
- Libraries: org.json and json-sKema (JSON parsing and schema validation); at run time json-sKema also brings
  jmail and snakeyaml, and the Kotlin standard library brings JetBrains annotations. There is no logging library:
  `Logger.kt` prints the simulation log and `Main.kt` prints errors to standard error.
- Quality: kotlin-test (JUnit 5), detekt 1.23.8 with detekt-formatting (without type resolution, see
  `docs/DECISIONS.md`), JaCoCo.

## Structure

- `src/main/kotlin/saardives/`: `Main.kt` and `CommandLine.kt` (command line), `control/` (simulation phases),
  `data/`, `event/`, `parser/`, `enums/`, `task/`.
- `src/main/resources/schema/`: JSON Schemas for the input files.
- `examples/`: the README's example (map, corporations, scenario) and `output.log`, the log it prints in 25 ticks.
- `src/test/`: unit tests, and in `src/test/resources` the input files that unit and system tests share.
- `src/systemtest/`: end-to-end tests. `SystemTest.kt` is the harness: each test runs the
  simulator's command line in a separate JVM (`Simulator.kt`) and checks the log line by line.
  `regression/` holds the tests for fixed bugs, and `ExampleRun.kt` checks the example against `examples/output.log`.
- `config/detekt/detekt.yml`: lint rules.
- `.github/workflows/ci.yml`: CI runs `./gradlew build` on Temurin 17, 21 and 25 for every push to `main` and every
  pull request; the JDK 17 job adds a coverage summary to the run and uploads the coverage report.
- `.github/workflows/release.yml`: for a pushed tag `v<version>`, checks that it matches `version` in
  `gradle.properties`, builds on JDK 17 and publishes a GitHub release with the jar and its SHA-256 checksum.
- `docs/DECISIONS.md`: decision log.

## Commands

- Everything (compile, unit and system tests, detekt, jar, coverage report): `./gradlew build`. The JaCoCo report
  in `build/reports/jacoco/test` counts both kinds of tests: the system tests hand the agent to the simulator JVMs.
- Unit tests: `./gradlew test`; system tests: `./gradlew systemTest`, one test: `--tests '*RefuelSimple3'`
- Lint: `./gradlew detekt` (all source sets; skipped on JDK 25 and newer, where detekt 1.23 cannot start). Do not
  use `detektMain` and friends: their type resolution reports false positives on Kotlin 2.5.
- Run: `./gradlew run --args="--map <file> --corporations <file> --scenario <file> --max_ticks <n>"`; add
  `--out <file>` to write the log to a file, or run with `--help` for the options.
- Jar: `./gradlew jar` builds `build/libs/saardives-<version>.jar`, which runs with `java -jar` and contains the
  libraries and, in `META-INF`, `THIRD-PARTY-NOTICES.txt`.
- Release: set `version` in `gradle.properties` and in the jar name in `README.md`, merge to `main`, then push
  the tag: `git tag v<version> && git push origin v<version>`. The release workflow does the rest.
- Rewrite the example's log after an intended log change:
  ```
  ./gradlew run -q --args="--map examples/map.json --corporations examples/corporations.json --scenario examples/scenario.json --max_ticks 25" > examples/output.log
  ```

## Conventions

- Kotlin official code style, 4-space indentation, lines of at most 120 characters (detekt enforces this).
- No `@Suppress` annotations, and no compiler warnings: the build treats them as errors.
- The log format is the contract: system tests compare the output line by line, so any change to a log message
  needs matching test changes, and a new `examples/output.log` if the example's log changes.
- The JSON Schemas in `src/main/resources/schema` must be strict JSON: json-sKema also reads files with missing or
  trailing commas, so CI checks them with `python3 -m json.tool`.
- Exit codes: 0 after help or a simulation, 1 if an input file cannot be used, 2 if the command line is wrong.
  Errors go to standard error as `saardives: <message>`, never as a stack trace.
- No global mutable state: whatever a run changes belongs to objects that its `Simulation` creates, such as
  `Statistics`. `Logger` only holds where the log goes.
- Names, packages and comments are project-specific; the project's background is described only in the README.
- When a run-time library is added, removed or updated, update `THIRD-PARTY-NOTICES.txt` to match: the jar ships
  the libraries, so it must ship their licences and notices too.
- Every bug fix comes with a regression test that fails without the fix, usually a system test in
  `regression/` with its scenario in `src/test/resources`.
