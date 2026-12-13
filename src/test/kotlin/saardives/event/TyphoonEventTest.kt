package saardives.event

import org.junit.jupiter.api.Test
import saardives.data.Ship
import saardives.enums.GarbageType
import saardives.enums.RewardType
import saardives.parser.Parser
import kotlin.test.assertEquals

class TyphoonEventTest {
    /** Lets a typhoon of [strength] hit collecting ship 2, which carries a telescope and 10000 of oil. */
    private fun hitShip(strength: Int): Ship {
        val simulationData = Parser().parse(
            listOf(
                "src/test/resources/mapFiles/smallMap.json",
                "src/test/resources/corporationFiles/corporations.json",
                "src/test/resources/scenarioFiles/scenario.json"
            )
        ).getOrThrow()
        val oceanMap = checkNotNull(simulationData.oceanMap)
        val ship = checkNotNull(simulationData.ships[2])
        ship.reward.add(RewardType.TELESCOPE)
        ship.garbageCapacity[GarbageType.OIL] = 40_000

        TyphoonEvent(id = 99, tick = 0, location = oceanMap.getShipTile(ship), radius = 0, strength = strength)
            .execute(oceanMap)
        return ship
    }

    @Test
    fun testEachStrengthDoesWhatTheWeakerOnesDoAndMore() {
        for (strength in 1..4) {
            val ship = hitShip(strength)
            val oilSpace = ship.garbageCapacity[GarbageType.OIL]
            assertEquals(12, ship.fuelConsumption, "strength $strength: fuel consumption doubles from 6")
            assertEquals(strength < 2, RewardType.TELESCOPE in ship.reward, "strength $strength: telescope kept")
            assertEquals(if (strength < 3) 40_000 else 50_000, oilSpace, "strength $strength: free oil capacity")
            assertEquals(strength == 4, ship.isDamaged, "strength $strength: damaged")
            assertEquals(if (strength < 4) 5 else 1, ship.acceleration, "strength $strength: acceleration")
        }
    }
}
