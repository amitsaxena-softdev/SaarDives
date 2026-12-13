package saardives.systemtest

import java.io.File

/**
 * Runs the example from the README and compares its whole log with `examples/output.log`, so the log that the README
 * shows stays the one the simulator prints.
 */
class ExampleRun : SystemTest() {
    override val name = "Example run"
    override val description = "The example prints the log in examples/output.log"
    override val map = "examples/map.json"
    override val corporations = "examples/corporations.json"
    override val scenario = "examples/scenario.json"
    override val maxTicks = 25

    override fun run() {
        File(Simulator.resource("examples/output.log")).forEachLine { assertNextLine(it) }
        assertEnd()
    }
}
