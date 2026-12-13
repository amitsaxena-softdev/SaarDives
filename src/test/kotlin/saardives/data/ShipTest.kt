package saardives.data

import org.junit.jupiter.api.Test
import saardives.enums.GarbageType
import saardives.enums.ShipType
import kotlin.test.assertNull

class ShipTest {
    private val corporation = Corporation(0, emptySet(), listOf(GarbageType.OIL), 1000)
    private val refuelingShip = Ship(1, ShipType.REFUELING, corporation, 55, 27, 12345, 8, 0, mutableMapOf())
    private val shipInNeed = Ship(2, ShipType.SCOUTING, corporation, 100, 25, 3000, 10, 3, mutableMapOf())

    /**
     * Couples the two ships the way a refueling ship does when it starts to refuel another ship.
     */
    private fun startRefueling() {
        refuelingShip.targetedShip = shipInNeed
        refuelingShip.refuelingShip = shipInNeed
        shipInNeed.refueledBy = refuelingShip
    }

    @Test
    fun testDecouplingFromTheRefueledShipReleasesBothShips() {
        startRefueling()

        shipInNeed.decoupleShips()

        assertNull(shipInNeed.refueledBy)
        assertNull(refuelingShip.refuelingShip)
        assertNull(refuelingShip.targetedShip, "The refueling ship still targets the ship it no longer refuels")
    }

    @Test
    fun testDecouplingFromTheRefuelingShipReleasesBothShips() {
        startRefueling()

        refuelingShip.decoupleShips()

        assertNull(shipInNeed.refueledBy)
        assertNull(refuelingShip.refuelingShip)
        assertNull(refuelingShip.targetedShip)
    }
}
