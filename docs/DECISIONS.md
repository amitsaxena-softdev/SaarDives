# Decisions

Newest first.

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
