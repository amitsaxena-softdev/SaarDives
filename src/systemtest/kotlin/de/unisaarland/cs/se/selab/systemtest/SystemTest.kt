package de.unisaarland.cs.se.selab.systemtest

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.fail

/**
 * An end-to-end test of the command-line simulator.
 *
 * A test names its input files and a tick limit. The harness runs the simulator on them in a separate JVM, the
 * same way a user would, and [run] then checks the printed log line by line with [assertNextLine] and [assertEnd].
 */
abstract class SystemTest {
    /** Short name, shown in failure messages. */
    abstract val name: String

    /** What the test checks. */
    abstract val description: String

    /** Map file, relative to the system-test resources. */
    abstract val map: String

    /** Corporations file, relative to the system-test resources. */
    abstract val corporations: String

    /** Scenario file, relative to the system-test resources. */
    abstract val scenario: String

    /** Number of ticks to simulate. */
    abstract val maxTicks: Int

    private var log: List<String> = emptyList()
    private var linesRead = 0

    /** Checks the simulator's log with [assertNextLine] and [assertEnd]. */
    abstract fun run()

    /** Runs the simulator on this test's input and checks the log with [run]. */
    @Test
    fun simulationLog() {
        val result = Simulator.run(map, corporations, scenario, maxTicks)
        log = result.output
        linesRead = 0
        try {
            run()
        } catch (failure: AssertionError) {
            if (result.exitCode == 0) throw failure
            throw AssertionError(
                "${failure.message.orEmpty()}\nThe simulator exited with code ${result.exitCode}:\n${result.errors}",
                failure
            )
        }
    }

    /** Checks that the next line of the log is exactly [expected]. */
    protected fun assertNextLine(expected: String) {
        val actual = nextLine() ?: fail("$name: the log ended after $linesRead lines, expected: $expected")
        assertEquals(expected, actual, "$name ($description), log line $linesRead")
    }

    /** Checks that the log has no more lines. */
    protected fun assertEnd() {
        val extra = nextLine() ?: return
        fail("$name: expected the log to end after line ${linesRead - 1}, but found: $extra")
    }

    private fun nextLine(): String? = log.getOrNull(linesRead)?.also { linesRead++ }
}
