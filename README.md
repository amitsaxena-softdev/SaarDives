# SaarDives

A command-line simulation of corporations cleaning up a hex-tile ocean: their ships search for garbage, collect it,
refuel, get repaired and react to storms, oil spills, typhoons and pirates, tick by tick, with a reproducible log.

[![CI](https://github.com/amitsaxena-softdev/SaarDives/actions/workflows/ci.yml/badge.svg)](https://github.com/amitsaxena-softdev/SaarDives/actions/workflows/ci.yml)
![Java 17+](https://img.shields.io/badge/Java-17%2B-blue)
[![Latest release](https://img.shields.io/github/v/release/amitsaxena-softdev/SaarDives)](../../releases/latest)

## Demo

The [example](examples) has two corporations on a 6 × 6 map: one collects oil, the other plastic. In tick 9 a
typhoon hits ships 0 and 4 on tile 24; in tick 11 both start repairs at the shipyard of harbor 1, while the
collecting ships carry on. By tick 25 the ocean is clean. An excerpt of the log (`…` marks left-out lines; the
full log is [examples/output.log](examples/output.log)):

```text
$ ./gradlew run -q --args="--map examples/map.json --corporations examples/corporations.json --scenario examples/scenario.json --max_ticks 25"
Initialization Info: map.json successfully parsed and validated.
Initialization Info: corporations.json successfully parsed and validated.
Initialization Info: scenario.json successfully parsed and validated.
Simulation Info: Simulation started.
…
Event: Event 3 of type TYPHOON happened.
Event: Typhoon 3 at tile 24 with radius 0 affected ships: 0, 4.
Simulation Info: Tick 10 started.
Corporation Action: Corporation 0 is starting to move its ships.
Ship Movement: Ship 0 moved with speed 21 to tile 16.
Ship Movement: Ship 1 moved with speed 10 to tile 9.
Ship Movement: Ship 2 moved with speed 10 to tile 34.
Corporation Action: Corporation 0 is starting to collect garbage.
Garbage Collection: Ship 2 collected 600 of garbage OIL with 2.
Garbage Collection: Ship 2 collected 200 of garbage OIL with 11.
…
Repair: Ship 0 is being repaired at harbor 1 for 200 credits.
…
Garbage Collection: Ship 3 collected 800 of garbage PLASTIC with 4.
…
Repair: Ship 4 is being repaired at harbor 1 for 200 credits.
…
Simulation Statistics: Corporation 0 collected 2900 of garbage.
Simulation Statistics: Corporation 1 collected 1300 of garbage.
Simulation Statistics: Total amount of plastic collected: 1300.
Simulation Statistics: Total amount of oil collected: 2900.
Simulation Statistics: Total amount of chemicals collected: 0.
Simulation Statistics: Total amount of garbage still in the ocean: 0.
```

## Run it

You need a JDK, version 17 or newer, for example [Temurin](https://adoptium.net/) (`brew install --cask temurin`
on macOS, `sudo apt install openjdk-17-jdk` on Debian and Ubuntu). The Gradle wrapper downloads everything else.

```sh
git clone https://github.com/amitsaxena-softdev/SaarDives.git
cd SaarDives
./gradlew run -q --args="--map examples/map.json --corporations examples/corporations.json --scenario examples/scenario.json --max_ticks 25"
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

Or download `saardives-1.0.0.jar` from the [latest release](../../releases/latest), save `map.json`,
`corporations.json` and `scenario.json` from [examples](examples) next to it, and run it with Java 17 or newer:

```sh
java -jar saardives-1.0.0.jar --map map.json --corporations corporations.json --scenario scenario.json --max_ticks 25
```

Add `--out <file>` to write the log to a file, and see `--help` for all options. The JSON Schemas in
[src/main/resources/schema](src/main/resources/schema) define the three input files; the example's files are a
good start for your own.

## Features

- **An ocean of hex tiles**: shore, shallow and deep water and land, with currents that carry garbage (plastic, oil
  and chemicals) and ships along. Ships take shortest paths around land and restricted areas.
- **Fleets with roles**: scouting ships search, coordinating ships direct the others and meet ships of other
  corporations to share what they know, and collecting ships pick up one kind of garbage and unload it at harbors
  for credits.
- **Harbors and money**: ships refuel at stations for credits, get repaired at shipyards, and corporations buy
  refueling ships that refuel other ships at sea.
- **Events**: storms push garbage away, oil spills add oil, typhoons of strength 1 to 4 raise fuel use, destroy
  telescopes and radios, make ships dump their load and finally damage them, restrictions close an area, and
  pirates sink a ship.
- **Tasks and rewards**: explore, find, collect and cooperate tasks earn a ship a telescope, tracker, bigger
  container or radio.
- **Checked input and clear errors**: every file is checked against its schema, and the references between the
  files are checked too. An error names the file, the rule it breaks and the place. Exit codes: 0 after a
  simulation or `--help`, 1 if a file cannot be used, 2 if the command line is wrong.

## How it works

The parsers turn the three files into the simulation's data. Then each tick, every corporation takes its turn
through eight phases, and afterwards garbage and ships drift, events happen and tasks start or pay out. A run ends
with statistics.

```mermaid
flowchart LR
    cli["Main + CommandLine"] --> parser["parser<br/>schemas and cross-file checks"]
    parser --> data["data<br/>map, harbors, corporations,<br/>ships, garbage"]
    data --> sim["Simulation<br/>tick loop"]
    sim --> corp["each corporation: move, track,<br/>collect, cooperate, refuel,<br/>unload, repair, buy"]
    sim --> world["drift, events, tasks"]
    corp --> logger["Logger<br/>standard output or --out"]
    world --> logger
    sim -- "statistics at the end" --> logger
```

| Package | Lines of Kotlin | What it holds |
| --- | ---: | --- |
| `saardives` | 454 | `Main` and `CommandLine` (options, errors, exit codes), `Logger` (every log line), `Constants` |
| `saardives.parser` | 1,727 | Reading the three files, schema validation, checks across files, building the data |
| `saardives.control` | 1,855 | `Simulation` and the phase handlers: movement, breadth-first path finding, visibility, collecting, cooperation, refueling, unloading, repairs, purchases, drift, events, tasks |
| `saardives.data` | 555 | The model: ocean map, tiles, harbors and their stations, corporations, ships, garbage, statistics |
| `saardives.event` | 292 | Storm, oil spill, typhoon, restriction and pirate attack |
| `saardives.task` | 131 | Explore, find, collect and cooperate tasks |
| `saardives.enums` | 177 | Ship, tile, garbage, reward and task types, ship behaviours and directions |

Lines of Kotlin are non-blank lines. The design decisions an engineer would ask about, with the reasons for each,
are in [docs/DECISIONS.md](docs/DECISIONS.md). The main ones:

- **The log is the contract.** A run is deterministic, so the 88 system tests run the real command line and compare
  the whole log line by line, or the exit code and error message. Each test starts the simulator in its own JVM, so
  no state carries over between tests, and JUnit runs them in parallel: on an 8-core laptop the suite takes about
  50 seconds instead of about 90 seconds one after another.
- **Two layers of input checks.** A JSON Schema checks each file's shape; the parsers then check what a schema
  cannot see, such as a ship's position on the map or a harbor claimed by the wrong corporation. Errors point to
  the place:

  ```text
  saardives: missingCategory.json: does not match the schema at #/tiles/2 (line 21, character 5): required properties are missing: category
  ```

- **Coverage counts the end-to-end tests.** The system tests run the simulator in child JVMs, which a default JaCoCo
  setup does not measure. The build gives each child JVM the coverage agent and merges the results: 93.7 % of lines
  are covered, against 83.7 % from the unit tests alone.
- **Each simulation owns its state.** The statistics and the counter for new ship IDs belong to the `Simulation`
  object, not to globals, so two simulations in one JVM cannot mix their numbers; a unit test runs two in a row to
  check it.

## Tests

```sh
./gradlew build        # compile with warnings as errors, all tests, lint, jar and coverage report
./gradlew test         # 48 unit tests
./gradlew systemTest   # 88 end-to-end tests
```

The unit tests cover the command line, the parsers and their error messages, ship limits, refueling at stations
and from refueling ships, the storm, typhoon and pirate events, and running more than one simulation. The system
tests cover refueling, unloading, purchases, repairs, typhoons and the other events, every task type, command-line
errors and exit codes, regression tests for the bugs that were fixed, and the example above.

Coverage of both kinds together, from the JaCoCo report in `build/reports/jacoco/test/html`:

| Package | Lines | Branches |
| --- | ---: | ---: |
| `saardives` | 98.0 % | 90.3 % |
| `saardives.control` | 97.2 % | 78.5 % |
| `saardives.data` | 99.6 % | 91.1 % |
| `saardives.enums` | 89.9 % | 74.2 % |
| `saardives.event` | 97.5 % | 81.2 % |
| `saardives.parser` | 86.9 % | 64.5 % |
| `saardives.task` | 100.0 % | 93.8 % |
| **All** | **93.7 %** | **74.5 %** |

[CI](.github/workflows/ci.yml) runs `./gradlew build` on JDK 17, 21 and 25 for every push to `main` and every pull
request, and adds this coverage summary to each run. Pushing a tag such as `v1.0.0` publishes a release with the jar
and its SHA-256 checksum ([release.yml](.github/workflows/release.yml)).

## Project structure

```text
.
├── src/main/kotlin/saardives/    the simulator, in the packages above
├── src/main/resources/schema/    JSON Schemas for the map, corporations and scenario files
├── src/test/                     unit tests, and the input files that all tests share
├── src/systemtest/               end-to-end tests: each runs the command line in its own JVM
├── examples/                     the example's input files and its full log
├── config/detekt/                lint rules
├── docs/DECISIONS.md             the decisions behind the build and the code
├── .github/workflows/            CI and releases
└── THIRD-PARTY-NOTICES.txt       licences of the libraries inside the jar
```

## Credits

SaarDives began as university coursework. The course provided the specification and the base simulation: the map
with currents and drift, path finding, visibility, the scouting, coordinating and collecting ships, the first
events and tasks, and their parsers. On that base this project added harbors with refueling, unloading and shipyard
stations, credits, repairs, ship purchases, refueling ships and typhoons. It later became a standalone tool, with
bug fixes and their regression tests, the command line, the release jar, CI and the example.

## Licence

No licence has been chosen yet, so the code is not offered for reuse. The libraries inside the release jar keep
their own licences; see [THIRD-PARTY-NOTICES.txt](THIRD-PARTY-NOTICES.txt).
