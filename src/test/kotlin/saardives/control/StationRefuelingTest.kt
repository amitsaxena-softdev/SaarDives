package saardives.control

import org.junit.jupiter.api.Test
import saardives.captureLog
import saardives.parser.Parser
import saardives.parser.SimulationData
import kotlin.test.assertEquals

/** Ships 0, 1 and 2 reach the refueling station of harbor 0 in the same tick, tick 7. */
class StationRefuelingTest {
    private val simulationData: SimulationData = Parser().parse(
        listOf(
            "src/test/resources/mapFiles/worldMap2.json",
            "src/test/resources/corporationFiles/smallCorp11.json",
            "src/test/resources/scenarioFiles/unload2.json"
        )
    ).getOrThrow()

    // Input files must allow a station at least 5 refuels, so the tests set lower counts directly.
    private val station = checkNotNull(simulationData.harbors.getValue(0).refuelingStation)

    private fun refuelingLines(): List<String> =
        captureLog { Simulation(simulationData, 15).run() }.lines().filter { it.startsWith("Refueling:") }

    @Test
    fun testAStationRefuelsOnlyAsManyShipsAsItHasRefuelsLeft() {
        station.refuelTimes = 2
        assertEquals(
            listOf(
                "Refueling: Ship 0 starts to refuel at harbor 0 and paid 450 credits.",
                "Refueling: Ship 1 starts to refuel at harbor 0 and paid 450 credits.",
                "Refueling: Ship 0 refueled at harbor 0.",
                "Refueling: Ship 1 refueled at harbor 0."
            ),
            refuelingLines()
        )
        assertEquals(0, station.refuelTimes)
    }

    @Test
    fun testOnlyOneShipPaysForTheLastRefuel() {
        station.refuelTimes = 1
        assertEquals(
            listOf(
                "Refueling: Ship 0 starts to refuel at harbor 0 and paid 450 credits.",
                "Refueling: Ship 0 refueled at harbor 0."
            ),
            refuelingLines()
        )
    }

    @Test
    fun testShipsThatCannotPayTryAgainEveryTick() {
        // 500 credits pay for one refuel at 450, so ships 1 and 2 cannot refuel from tick 7 to the last tick, 14.
        simulationData.corporations.getValue(0).credits = 500
        val cannotPay = listOf(
            "Refueling: Ship 1 cannot refuel at harbor 0.",
            "Refueling: Ship 2 cannot refuel at harbor 0."
        )
        assertEquals(
            listOf("Refueling: Ship 0 starts to refuel at harbor 0 and paid 450 credits.") + cannotPay +
                "Refueling: Ship 0 refueled at harbor 0." + List(7) { cannotPay }.flatten(),
            refuelingLines()
        )
    }
}
