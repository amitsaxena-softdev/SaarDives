package saardives.event

import org.junit.jupiter.api.Test
import saardives.parser.Parser
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PirateEventTest {
    @Test
    fun testSunkShipLeavesEveryQueueOfItsCorporation() {
        val simulationData = Parser().parse(
            listOf(
                "src/test/resources/mapFiles/worldMap2.json",
                "src/test/resources/corporationFiles/smallCorp4.json",
                "src/test/resources/scenarioFiles/pirateAttackWhileRefueling.json"
            )
        ).getOrThrow()
        val oceanMap = checkNotNull(simulationData.oceanMap)
        val ship = simulationData.ships.getValue(0)
        val corporation = ship.corporation
        val queues = listOf(
            corporation.shipsRefuelStationStarted,
            corporation.shipsRefuelStationEnded,
            corporation.shipStartedRepairing,
            corporation.shipsDoneRepairing
        )
        queues.forEach { it.add(ship) }

        // The scenario's only event is a pirate attack on ship 0.
        simulationData.events.values.single().execute(oceanMap)

        assertFalse(ship in corporation.ships)
        assertEquals(listOf(false, false, false, false), queues.map { ship in it })
        assertFalse(ship in oceanMap.shipToTile)
    }
}
