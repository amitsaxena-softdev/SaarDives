# Decisions

Newest first.

## 2026-12-13: A station counts a refuel when it starts

**Decision:** A refueling station takes one of its remaining refuels when a ship starts to refuel and pays, not
when the refuel ends in the next tick. A ship that arrives when no refuel is left pays nothing and is not refueled,
as before for a station that has run out. A refuel that is cancelled after it started, for example by a
restriction, still uses up its refuel, as it uses up the money.

**Reason:** The station checked its remaining refuels at the start but counted them down only at the end. All ships
that arrived in the same tick passed the check, so several ships paid for the station's last refuel and only the
first was refueled; the others got neither fuel nor a log line.

**Rejected alternatives:** Refunding the ships that lose out when the refuel ends, which needs a log line for the
refund that the log format does not have; reserving refuels and releasing them on every path that cancels a
refuel, which spreads one rule over the movement, event and refueling code.

## 2026-12-13: Releases are built from version tags

**Decision:** Pushing a tag `v<version>` starts `release.yml`. It fails unless the tag matches `version` in
`gradle.properties`, runs the full build on JDK 17, and publishes a GitHub release with the jar, a SHA-256
checksum and notes that GitHub generates from the merged pull requests. The job has no dependency cache, and only
it may write to the repository.

**Reason:** A tag names exactly one commit, so the jar comes from code that CI also built, and the version inside
the jar matches the release name. Without a cache, a release depends only on the tagged commit and the published
libraries.

**Rejected alternatives:** Building the jar locally and uploading it by hand, which nothing ties to a commit; a
release for every push to `main`, which publishes versions nobody chose; reading the version from the tag and
passing it to Gradle, which leaves `gradle.properties` out of date.

## 2026-12-13: One runnable jar that carries its libraries and their licences

**Decision:** `./gradlew jar` builds a single jar with the run-time libraries unpacked into it, and
`THIRD-PARTY-NOTICES.txt` in `META-INF`. The jar is marked `Multi-Release`, like three of the libraries, and leaves
out their `module-info.class` files.

**Reason:** A stranger needs only Java to run one file with `java -jar`. Shipping the libraries means shipping their
licence terms: the MIT licences require their copyright notices, and the Apache licence requires its text and the
Kotlin NOTICE file. Without the `Multi-Release` attribute, the jar would use other SnakeYAML classes than
`./gradlew run` does on Java 9 and newer.

**Rejected alternatives:** The application plugin's zip with start scripts and a `lib` folder, which is more to
download and unpack for the same result; the Shadow plugin, a build dependency for what a few lines of the `jar`
task do; building the jar from `compileClasspath`, as before, which would miss any library needed only at run
time.

## 2026-12-13: The README's example is checked against its recorded log

**Decision:** `examples/` holds a small two-corporation scenario that shows every kind of event, and
`examples/output.log` is the full log it prints in 25 ticks. The system test `ExampleRun` runs the example and
compares the output with that file line by line; the build copies `examples/` into the system tests' resources.

**Reason:** The README quotes lines from this log, so a log change that the tests do not notice would make the
README wrong. A recorded file also lets a reader see a whole run without running anything.

**Rejected alternatives:** Writing the 388 expected lines into the test code like the regression tests, which buries
the log in Kotlin; pointing the README at test inputs, which were written to test edge cases, not to show the
simulation.

## 2026-12-13: Run state belongs to the simulation

**Decision:** The garbage statistics live in a `Statistics` object and the counter for new ship IDs in
`ShipHandler`; each `Simulation` creates its own. `Logger` keeps only its output stream and formats the lines.

**Reason:** Both were global. A second simulation in the same JVM, such as the next unit test, started with the
totals of the first and printed wrong statistics. The command line runs one simulation per process, so only tests
and other in-process callers were affected.

**Rejected alternatives:** Resetting the globals when a simulation starts, which keeps the hidden coupling and
breaks as soon as two simulations overlap; making `Logger` an instance passed to every handler, a large change for
no gain while one run writes to one stream.

## 2026-12-13: CI caches Gradle with setup-java

**Decision:** The CI workflow sets up Temurin with `actions/setup-java` and uses its built-in Gradle cache. It does
not use `gradle/actions/setup-gradle`; from that repository it only uses `wrapper-validation`, which checks that
`gradle-wrapper.jar` is an official Gradle release.

**Reason:** Since version 6, the caching in `setup-gradle` is a proprietary component, and using it means accepting
Gradle's terms of use. The cache in `setup-java` is open source and enough for a single-project build. Wrapper
validation does not use the caching component.

**Rejected alternatives:** `setup-gradle` 6, which would accept those terms on the owner's behalf; staying on
`setup-gradle` 5, an older major version; no cache, which downloads Gradle and all dependencies on every run.

## 2026-12-13: Coverage includes the system tests

**Decision:** The JaCoCo report merges the unit tests with the system tests. The system-test harness starts each
simulator JVM with the same JaCoCo agent as the test JVM, and the agents append to one execution data file.

**Reason:** The system tests check most of the behaviour, but they run the simulator in child JVMs, which the
default setup does not measure. Without them the report understates what is tested, and `main` showed as never
run.

**Rejected alternatives:** Running the simulator inside the test JVM for coverage, which would let global state
leak between tests; reporting the unit tests only.

## 2026-12-13: Command-line errors and exit codes

**Decision:** The simulator checks its command line before it reads any file. `--map`, `--corporations`,
`--scenario` and `--max_ticks` are required, `--out` is optional, and `--help` prints the usage. Unknown, repeated
or empty options are errors. A wrong command line exits with 2, an input file that cannot be read, is not JSON or
fails validation exits with 1, and help or a finished simulation exits with 0. Errors go to standard error as one
line, `saardives: <message>`, that names the file and the reason. The files are read one at a time, so the log
still says which file was invalid.

**Reason:** Before, no arguments or `--help` crashed with a stack trace, a missing file or malformed JSON did the
same, unknown options were ignored, a missing `--max_ticks` silently simulated nothing, and an invalid file exited
with 0, so scripts could not tell a failed run from a good one. The usual Unix convention of 2 for usage errors
lets a caller tell its own mistakes from bad input files.

**Rejected alternatives:** A command-line library such as kotlinx-cli, a dependency for five options; defaulting
`--max_ticks`, which hides a forgotten option; keeping kotlin-logging and slf4j-simple just to print one error
line.

## 2026-12-13: Refueling ships refill when they cannot fill the closest ship

**Decision:** A refueling ship heads for the closest ship of its corporation that has less than half of its fuel
left. If its remaining refueling capacity cannot fill that ship, it first refills its capacity at the closest
refueling station.

**Reason:** That is what `Ship.canRefuelShip` was written to do. A filter in the movement code only ever offered it
ships it could fill, so the refill never happened: a refueling ship that ran low stayed idle for the rest of the
simulation. Removing that one condition brings the existing refill path to life.

**Rejected alternatives:** Serving the ships it can still fill first and refilling only when it can fill none of
them. That needs a second rule next to `canRefuelShip`, whose refill branch would stay unreachable.

## 2026-12-13: Ships that pirates sank

**Decision:** If pirates have sunk a task's ship by the tick the task starts, the task is dropped without a log
line. If they sink a task's reward ship before the task is finished, nobody gets the reward and no reward line is
logged. A pirate attack on a ship that an earlier attack sank is logged like any other event but changes nothing.
A ship sunk while it waits at a station to finish refueling or a repair leaves the station's queue, and what its
corporation paid is not refunded.

**Reason:** In all four cases the simulation crashed. The log has no line for a dropped task or a lost reward, and
the simulation already drops a task without a line when its destination is out of reach. Every event is logged
when its tick comes, as a storm is even when it moves no garbage.

**Rejected alternatives:** A new log line, which would change the log format that the tests check; giving the
reward to another ship; leaving a second attack out of the log; rejecting such scenarios in the parser, which would
refuse inputs that are valid.

## 2026-12-13: Run detekt without type resolution

**Decision:** The build runs the plain `detekt` task over all source sets. Its own Kotlin compiler stays on the
version detekt was built with, and its JVM target is fixed at 17. On JDK 25 and newer the task is skipped: detekt
1.23 predates JDK 25, and on Temurin 25 its compiler fails to start because it cannot parse the version string
`25.0.5.1`. CI lints on JDK 17 and 21.

The detekt 1.23 Gradle plugin also calls two Gradle methods that Gradle 9 deprecates
(`ReportingExtension.file(String)` and `Configuration.setVisible(boolean)`), so every build ends with a note about
deprecated features. Gradle 10 is set to remove the first, so the build stays on Gradle 9. When detekt 2.0 is
stable, check whether it lifts these three limits.

**Reason:** detekt 1.23.8 is the latest stable release and is built on Kotlin 2.0. With type resolution it cannot
read the metadata of the Kotlin 2.5 standard library and reports false positives (for example, every line after
`?: return` as unreachable). The style, complexity, naming and formatting rules work without type resolution.

**Rejected alternatives:** detekt 2.0, which supports Kotlin 2 but is still an alpha; staying on Kotlin 2.0 only
for the linter; dropping detekt.

## 2026-12-13: Compile for Java 17 on any newer JDK

**Decision:** Kotlin compiles with `jvmTarget` 17 and `-Xjdk-release=17` using the JDK that runs Gradle, instead of
a Gradle toolchain fixed to JDK 17. Gradle 9.9.4 and Kotlin 2.5.0 support JDK 17 to 25.

**Reason:** Anyone with JDK 17 or newer can build without installing a second JDK, and the tests run on the JDK
that runs the build, so a CI matrix over JDK 17, 21 and 25 really tests all three.

**Rejected alternatives:** A toolchain fixed to JDK 17, which needs that exact JDK (or an automatic download) and
runs every test on 17 whatever the CI matrix says.

## 2026-12-13: Run the system tests with an in-repo JUnit harness

**Decision:** The end-to-end tests extend a small `SystemTest` base class in `src/systemtest`. Each test starts
the simulator's command line in its own JVM, reads standard output and compares it line by line. The tests run in
parallel as the Gradle task `systemTest`, which `check` and `build` depend on.

**Reason:** The original test runner and its API came from a private Maven server, so nobody else could run the
tests. A separate process per test matches how that runner worked, tests the real command line, and keeps tests
independent while the simulator still keeps state in global objects.

**Rejected alternatives:** Committing the runner jar (not ours to publish, and still opaque); running the
simulation in the test JVM (global state leaks between runs until it is refactored); dropping the system tests.

## 2026-12-13: Fix bugs in place, refactor only behind tests

**Decision:** Fix every verified bug in its own change with a regression test that fails before the fix. Refactor
moderately: per-run state instead of global singletons, a proper command-line interface, no dead code. Keep the
existing design of refueling, repair and ship purchases and fix it where it is.

**Reason:** The tests pin down the current behaviour, so every change is safe to review. A rewrite would throw away
working, tested behaviour.

**Rejected alternatives:** Rewriting the movement and ship-handling code from scratch; leaving known bugs in place.

## 2026-12-13: Project-specific names and a self-contained build

**Decision:** Name the Gradle project and the root package `saardives`, replacing the names the code started
with. Remove the private Maven server, its credentials and the bundled test-runner jar, so the project builds with
nothing but a JDK.

**Reason:** Strangers must be able to clone, build and test the project, and the names should describe it.

**Rejected alternatives:** Keeping the original namespace and build setup, which only worked in the environment the
code was written for; a reverse-domain package such as `io.github.<user>.saardives`, which is longer and buys
nothing for an application that is not published as a library.
