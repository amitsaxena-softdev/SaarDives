package saardives.systemtest.regression

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import saardives.systemtest.SimulationResult
import saardives.systemtest.Simulator
import java.nio.file.Path
import kotlin.io.path.readLines
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Runs the simulator's command line as a user would and checks the log, the error message and the exit code:
 * 0 after help or a simulation, 1 if a file cannot be used, 2 if the command line is wrong.
 */
class CommandLineExitCodes {
    private val corporationsParsed = "Initialization Info: corporations.json successfully parsed and validated."

    /** The command line for one tick on valid input, with the given map, scenario and tick count instead. */
    private fun arguments(
        map: String = Simulator.resource("mapFiles/smallMap.json"),
        scenario: String = Simulator.resource("scenarioFiles/scenario.json"),
        maxTicks: String = "1",
    ): List<String> = listOf(
        "--map" to map,
        "--corporations" to Simulator.resource("corporationFiles/corporations.json"),
        "--scenario" to scenario,
        "--max_ticks" to maxTicks,
    ).flatMap { it.toList() }

    private fun SimulationResult.errorLines(): List<String> = errors.lines().dropLastWhile { it.isEmpty() }

    private fun assertStartsWith(prefix: String, actual: String) =
        assertTrue(actual.startsWith(prefix), "Expected text starting with <$prefix>, actual <$actual>.")

    private fun assertExitCode(expected: Int, result: SimulationResult) =
        assertEquals(expected, result.exitCode, "exit code; error output:\n${result.errors}")

    private fun assertUsageError(message: String, result: SimulationResult) {
        assertEquals(listOf("saardives: $message", "Run with --help to see the options."), result.errorLines())
        assertEquals(emptyList(), result.output, "log")
        assertExitCode(2, result)
    }

    private fun assertFileError(log: List<String>, message: String, result: SimulationResult) {
        assertStartsWith("saardives: $message", result.errors)
        assertEquals(log, result.output, "log")
        assertExitCode(1, result)
    }

    @Test
    fun testHelp() {
        val result = Simulator.runCommand(listOf("--help"))
        assertStartsWith("Usage: saardives --map <file> --corporations <file>", result.output.first())
        assertEquals("", result.errors)
        assertExitCode(0, result)
    }

    @Test
    fun testMissingOptions() {
        val result = Simulator.runCommand(listOf("--map", "smallMap.json"))
        assertUsageError("missing --corporations, --scenario, --max_ticks", result)
    }

    @Test
    fun testUnknownOption() {
        val result = Simulator.runCommand(arguments() + listOf("--verbose", "yes"))
        assertUsageError("unknown option '--verbose'", result)
    }

    @Test
    fun testMaxTicksThatIsNotANumber() {
        val result = Simulator.runCommand(arguments(maxTicks = "many"))
        assertUsageError("--max_ticks must be a whole number of 0 or more, not 'many'", result)
    }

    @Test
    fun testMissingFile(@TempDir directory: Path) {
        val missing = directory.resolve("missing.json").toString()
        val result = Simulator.runCommand(arguments(scenario = missing))
        val log = listOf(
            "Initialization Info: smallMap.json successfully parsed and validated.",
            corporationsParsed,
            "Initialization Info: missing.json is invalid.",
        )
        assertFileError(log, "cannot read $missing (", result)
    }

    @Test
    fun testTruncatedJson() {
        val result = Simulator.runCommand(arguments(map = Simulator.resource("mapFiles/invalidMaps/truncated.json")))
        val log = listOf("Initialization Info: truncated.json is invalid.")
        assertFileError(log, "truncated.json: not valid JSON", result)
    }

    @Test
    fun testInvalidMap() {
        val map = Simulator.resource("mapFiles/invalidMaps/harborListedTwice.json")
        val result = Simulator.runCommand(arguments(map = map))
        val log = listOf("Initialization Info: harborListedTwice.json is invalid.")
        assertFileError(log, "harborListedTwice.json: ", result)
    }

    @Test
    fun testLogFile(@TempDir directory: Path) {
        val logFile = directory.resolve("simulation.log")
        val result = Simulator.runCommand(arguments() + listOf("--out", logFile.toString()))
        assertEquals("", result.errors)
        assertEquals(emptyList(), result.output, "standard output")
        assertExitCode(0, result)
        val log = logFile.readLines()
        assertEquals("Initialization Info: smallMap.json successfully parsed and validated.", log.first())
        assertEquals(corporationsParsed, log[1])
        assertStartsWith("Simulation Statistics: Total amount of garbage still in the ocean: ", log.last())
    }

    @Test
    fun testLogFileThatCannotBeWritten(@TempDir directory: Path) {
        val logFile = directory.resolve("no-such-directory").resolve("simulation.log").toString()
        val result = Simulator.runCommand(arguments() + listOf("--out", logFile))
        assertFileError(emptyList(), "cannot write the log to $logFile (", result)
    }
}
