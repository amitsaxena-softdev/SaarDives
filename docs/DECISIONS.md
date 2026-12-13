# Decisions

Newest first.

## 2026-12-13: Run the system tests with an in-repo JUnit harness

**Decision:** The 72 end-to-end tests extend a small `SystemTest` base class in `src/systemtest`. Each test starts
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

## 2026-12-13: Project-specific names and self-contained build

**Decision:** Replace the original course names (Gradle project, jar, Maven group and the
`de.unisaarland.cs.se.selab` package) with project names. Remove the course's Maven server, its credentials and
the bundled test-runner jar, so the project builds with nothing but a JDK.

**Reason:** Strangers must be able to clone, build and test the project. The course infrastructure is not public.

**Rejected alternatives:** Keeping the course namespace and build setup, which only builds inside the course.
