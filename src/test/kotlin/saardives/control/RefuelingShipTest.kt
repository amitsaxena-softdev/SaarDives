package saardives.control

import org.junit.jupiter.api.Test
import saardives.data.Ship
import saardives.enums.ShipType
import saardives.parser.Parser
import kotlin.test.assertTrue

class RefuelingShipTest {

    @Test
    fun testRefuelingShipRefillsWhenItCannotFillTheShipInNeed() {
        val simulationData = Parser().parse(
            listOf(
                "src/test/resources/mapFiles/worldMap2.json",
                "src/test/resources/corporationFiles/smallCorp3.json",
                "src/test/resources/scenarioFiles/simpleScenario.json"
            )
        ).getOrThrow()
        val oceanMap = checkNotNull(simulationData.oceanMap)
        val corporation = checkNotNull(simulationData.corporations[0])

        // Ship 0 has a quarter of its 3000 fuel left. Next to it waits a refueling ship
        // whose remaining refueling capacity is too small to fill it.
        val shipInNeed = corporation.ships.first { it.id == 0 }
        shipInNeed.fuel = shipInNeed.maxFuel / 4
        val refuelingShip = Ship(100, ShipType.REFUELING, corporation, 55, 27, 12345, 8, 0, mutableMapOf())
        refuelingShip.refuelCap = 25000
        refuelingShip.refuelFuel = 1000
        refuelingShip.refuelTim = 2
        corporation.ships.add(refuelingShip)
        oceanMap.addShip(refuelingShip, oceanMap.getShipTile(shipInNeed))

        Simulation(simulationData, 10)

        // Only a refueling station can raise a refueling ship's capacity.
        assertTrue(
            refuelingShip.refuelFuel > 1000,
            "The refueling ship never refilled its capacity: ${refuelingShip.refuelFuel} left"
        )
    }
}
