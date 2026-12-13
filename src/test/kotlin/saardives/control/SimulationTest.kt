package saardives.control

import org.junit.jupiter.api.Test
import saardives.Logger
import saardives.parser.Parser
import saardives.parser.SimulationData
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SimulationTest {
    private fun parseExample(): SimulationData = Parser().parse(
        listOf(
            "src/test/resources/mapFiles/worldMap3.json",
            "src/test/resources/corporationFiles/smallCorp2.json",
            "src/test/resources/scenarioFiles/unload1.json"
        )
    ).getOrThrow()

    /** Runs [action] with the log written to a string instead of standard output and returns that log. */
    private fun captureLog(action: () -> Unit): String {
        val log = StringWriter()
        val standardOutput = Logger.printer
        Logger.printer = PrintWriter(log)
        try {
            action()
        } finally {
            Logger.printer = standardOutput
        }
        return log.toString()
    }

    @Test
    fun testCreatingASimulationLogsNothing() {
        val simulationData = parseExample()
        assertEquals("", captureLog { Simulation(simulationData, 3) })
    }

    @Test
    fun testASimulationRunsOnlyOnce() {
        val simulation = Simulation(parseExample(), 1)
        captureLog { simulation.run() }
        assertFailsWith<IllegalStateException> { captureLog { simulation.run() } }
    }

    @Test
    fun testEachSimulationCountsOnlyItsOwnGarbage() {
        val expected = listOf(
            "Simulation Statistics: Corporation 0 collected 1000 of garbage.",
            "Simulation Statistics: Total amount of plastic collected: 1000.",
            "Simulation Statistics: Total amount of oil collected: 0.",
            "Simulation Statistics: Total amount of chemicals collected: 0.",
            "Simulation Statistics: Total amount of garbage still in the ocean: 300."
        )
        repeat(2) { run ->
            val simulationData = parseExample()
            val log = captureLog { Simulation(simulationData, 3).run() }
            val statistics = log.lines().filter { it.startsWith("Simulation Statistics:") }
            assertEquals(expected, statistics, "simulation ${run + 1} in this JVM")
        }
    }
}
