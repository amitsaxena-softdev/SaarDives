package saardives.control

import org.junit.jupiter.api.Test
import saardives.captureLog
import saardives.parser.Parser
import kotlin.test.assertEquals

class ShipRefuelingDriftTest {
    @Test
    fun testDriftingCancelsRefuelingFromAShip() {
        val simulationData = Parser().parse(
            listOf(
                "src/test/resources/mapFiles/worldMap2.json",
                "src/test/resources/corporationFiles/smallCorp.json",
                "src/test/resources/scenarioFiles/typhoon6.json"
            )
        ).getOrThrow()
        val log = captureLog { Simulation(simulationData, 15).run() }
        val refueling = log.lines().filter { it.startsWith("Refueling:") }

        // From tick 6 to 12 a current moves ship 0 on every tick, which cancels its refueling, so refueling ship 5
        // starts again on each of ticks 6 to 13 and never finishes.
        assertEquals(List(8) { "Refueling: Ship 5 started to refuel ship 0." }, refueling)
    }
}
