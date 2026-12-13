package saardives.data

import saardives.enums.GarbageType
import java.util.SortedSet

/**
 * Corporation class.
 */
data class Corporation(
    val id: Int,
    val harbors: Set<Tile>,
    val garbageTypes: List<GarbageType>,
    var credits: Int
) {
    val ships = mutableListOf<Ship>()
    val assignedShipsPerTile = mutableMapOf<Tile, MutableList<Ship>>()
    val trackedGarbage = mutableSetOf<Garbage>()
    val information = mutableMapOf<Tile, SortedSet<Garbage>>()
    var lastCooperated: Corporation? = null

    // Ship purchase, refueling and repair state
    var decidedToPurchase = false
    var ordered = false
    var newShipID = 0
    var shipDeliveryTime = 0
    var shipProp: ShipProp? = null
    var buyingLocation = 0
    var buyingShip: Ship? = null
    val shipsRefuelStationStarted: MutableList<Ship> = mutableListOf()
    val shipsRefuelStationEnded: MutableList<Ship> = mutableListOf()
    val shipStartedRepairing: MutableList<Ship> = emptyList<Ship>().toMutableList()
    val shipsDoneRepairing: MutableList<Ship> = emptyList<Ship>().toMutableList()

    /**
     * Forgets a ship that has left the simulation, so that no phase serves it in a later tick. Refueling and repair
     * at a station take two ticks, so their queues can still hold a ship that pirates sank in between.
     */
    fun removeShip(ship: Ship) {
        ships.remove(ship)
        shipsRefuelStationStarted.remove(ship)
        shipsRefuelStationEnded.remove(ship)
        shipStartedRepairing.remove(ship)
        shipsDoneRepairing.remove(ship)
    }
}
