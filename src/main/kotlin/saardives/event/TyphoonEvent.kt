package saardives.event

import saardives.Logger
import saardives.data.Garbage
import saardives.data.OceanMap
import saardives.data.Ship
import saardives.data.Tile
import saardives.enums.Behaviour
import saardives.enums.GarbageType
import saardives.enums.RewardType
import saardives.enums.TileType
import saardives.parser.JsonKeys
import kotlin.math.max
import kotlin.math.min

/**
 * This class represents the Typhoon Event
 * */
class TyphoonEvent(
    id: Int,
    tick: Int,
    val location: Tile,
    val radius: Int,
    val strength: Int
) : Event(id, tick) {
    val createdGarbage = mutableListOf<Garbage>()
    var maxGarbageID = 0

    override fun execute(oceanMap: OceanMap) {
        // Logging the event
        Logger.logEvent(id, JsonKeys.TYPHOON)
        val affectedTiles = oceanMap.getTilesInRadius(location, radius)
        createdGarbage.clear()
        maxGarbageID = oceanMap.getMaxGarbageId()

        val affectedShips = affectedTiles.flatMap { oceanMap.getShipsOnTile(it) }

        // A typhoon does everything that a weaker one does, and more.
        for (ship in affectedShips) {
            incFuelConsumed(ship)
            if (strength >= DESTROYS_REWARDS) destroyRewards(ship)
            if (strength >= DISPOSES_GARBAGE) dispose(ship, oceanMap)
            if (strength >= DAMAGES_SHIPS) damage(ship)
        }
        val shipIDs = affectedShips.map { it.id }.sorted()
        Logger.logTyphoonDamage(id, location.id, radius, shipIDs)
    }

    /**
     * Increases the fuel consumption by 100%
     * Also stores the original fuel Consumption for repairing
     * @param ship which got affected
     * @return Unit
     * */
    private fun incFuelConsumed(ship: Ship) {
        ship.fuelConsumption *= 2
    }

    /**
     * Destroys all telescopes and radios permanently
     * @param ship which got affected
     * @return Unit
     * */
    private fun destroyRewards(ship: Ship) {
        ship.reward.removeAll(listOf(RewardType.TELESCOPE, RewardType.RADIO))
        ship.usedVisibilityRange = ship.visibilityRange
    }

    /**
     * Disposes the garbage, by creating 3 piles per ship, assigning them the maxGarbageID every time and
     * adding them to the createdGarbage.
     * @param ship which got affected
     * @return Unit
     * */
    private fun dispose(ship: Ship, oceanMap: OceanMap) {
        // Now starting to dispose
        for (garbageType in GarbageType.entries) {
            if (!ship.maxGarbageCapacity.keys.contains(garbageType)) continue
            val collectedAmt = ship.maxGarbageCapacity.getValue(garbageType) -
                ship.garbageCapacity.getValue(garbageType)
            if (collectedAmt > 0) {
                val newGarbage = Garbage(
                    ++maxGarbageID,
                    garbageType,
                    collectedAmt
                )
                createdGarbage.add(newGarbage)
                oceanMap.addGarbage(newGarbage, oceanMap.getShipTile(ship))

                // Removing the garbage again, if the garbage type is chemical on deep ocean tile
                if (garbageType == GarbageType.CHEMICALS &&
                    oceanMap.getShipTile(ship).type == TileType.DEEP_OCEAN
                ) {
                    oceanMap.removeGarbage(newGarbage)
                }
            }
            ship.garbageCapacity[garbageType] = ship.maxGarbageCapacity.getValue(garbageType)
        }
    }

    /**
     * Damages the ship: it gets slower and drops its task until it is repaired.
     */
    private fun damage(ship: Ship) {
        reduceAccelAndMaxVel(ship)
        ship.behaviour = Behaviour.DAMAGED
        ship.isDamaged = true
        ship.task = null
    }

    /**
     * Reduces the acceleration and maxVelocity
     * Also stores the original accel and the maxVel
     * @param ship which gets affected by the event
     * @return Unit
     * */
    private fun reduceAccelAndMaxVel(ship: Ship) {
        if (ship.originalAcceleration == null) {
            ship.originalAcceleration = ship.acceleration
        }
        if (ship.originalMaxVel == null) {
            ship.originalMaxVel = ship.maxVelocity
        }
        ship.acceleration = max(1, ship.acceleration - DAMAGED_ACCELERATION_LOSS)
        ship.maxVelocity = min(DAMAGED_MAX_VELOCITY, ship.maxVelocity)
        ship.velocity = min(ship.velocity, ship.maxVelocity)
    }

    private companion object {
        // The weakest typhoon strength that destroys rewards, that makes ships dump their garbage
        // and that damages ships
        const val DESTROYS_REWARDS = 2
        const val DISPOSES_GARBAGE = 3
        const val DAMAGES_SHIPS = 4

        // A damaged ship's acceleration drops by this much, but not below 1, and its maximum velocity to at most this
        const val DAMAGED_ACCELERATION_LOSS = 4
        const val DAMAGED_MAX_VELOCITY = 40
    }
}
