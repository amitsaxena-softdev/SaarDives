package saardives.event

import saardives.Logger
import saardives.data.OceanMap
import saardives.parser.JsonKeys

/**
 * This event deletes the specified ship from the simulation if the start tick is reached.
 */
class PirateEvent(
    private val shipId: Int,
    id: Int,
    tick: Int
) : Event(id, tick) {

    override fun execute(oceanMap: OceanMap) {
        val ship = oceanMap.shipToTile.keys.first { it.id == shipId }
        ship.task?.toBeRemoved = true
        ship.decoupleShips() // In case if the ship was refueling some ship
        oceanMap.removeShip(ship)
        Logger.logEvent(id, JsonKeys.PIRATE_ATTACK)
    }
}
