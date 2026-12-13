package saardives.event

import saardives.Logger
import saardives.control.DriftingUtil
import saardives.data.Garbage
import saardives.data.OceanMap
import saardives.data.Tile
import saardives.enums.Direction
import saardives.parser.JsonKeys

/**
 * StormEvent will drift all garbage, which lies on the tile(location) within the radius,
 * to the direction and distance. It'll not drift any ships.
 */
class StormEvent(
    private val radius: Int,
    val speed: Int,
    val direction: Int,
    private val location: Tile,
    id: Int,
    tick: Int
) : Event(id, tick) {
    private val moveDirection = Direction.createDirection(direction)
    val affectedGarbage = mutableListOf<Garbage>()

    override fun execute(oceanMap: OceanMap) {
        val affectedTiles = oceanMap.getTilesInRadius(location, radius)
        Logger.logEvent(id, JsonKeys.STORM)
        for (tile in affectedTiles) {
            moveGarbage(oceanMap, tile)
        }
    }

    /**
     * If there is garbage on the tile,
     * move it according to the storm direction and speed.
     */
    private fun moveGarbage(oceanMap: OceanMap, tile: Tile) {
        // Drifting takes the garbage off this tile, so go through a copy of the tile's garbage.
        for (garbage in oceanMap.getGarbageOnTile(tile).toList()) {
            if (garbage !in affectedGarbage) {
                DriftingUtil.driftGarbage(oceanMap, garbage, tile, moveDirection, speed)
                affectedGarbage.add(garbage)
            }
        }
    }
}
