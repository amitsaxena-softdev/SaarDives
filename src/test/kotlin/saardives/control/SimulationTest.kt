package saardives.control

import org.junit.jupiter.api.Test
import saardives.Logger
import saardives.parser.Parser
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.test.assertEquals

class SimulationTest {
    /** Parses and simulates the example input in this JVM and returns the statistics lines of its log. */
    private fun simulateAndReadStatistics(): List<String> {
        val log = StringWriter()
        val standardOutput = Logger.printer
        Logger.printer = PrintWriter(log)
        try {
            val simulationData = Parser().parse(
                listOf(
                    "src/test/resources/mapFiles/worldMap3.json",
                    "src/test/resources/corporationFiles/smallCorp2.json",
                    "src/test/resources/scenarioFiles/unload1.json"
                )
            ).getOrThrow()
            Simulation(simulationData, 3)
        } finally {
            Logger.printer = standardOutput
        }
        return log.toString().lines().filter { it.startsWith("Simulation Statistics:") }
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
        assertEquals(expected, simulateAndReadStatistics(), "first simulation")
        assertEquals(expected, simulateAndReadStatistics(), "second simulation in the same JVM")
    }
}
