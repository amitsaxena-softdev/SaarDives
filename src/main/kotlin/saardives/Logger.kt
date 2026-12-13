package saardives

import saardives.data.Statistics
import saardives.enums.GarbageType
import saardives.enums.RewardType
import saardives.enums.TaskType
import java.io.PrintWriter

/**
 * The Logger object
 */
object Logger {
    var printer = PrintWriter(System.out, true)

    /**
     * Set path to output file, if specified. This will change output mode to "FILE".
     */

    fun setFilePath(filePathStr: String) {
        printer = PrintWriter(filePathStr)
    }

    /** Writes one line of the log and flushes it, so that the log is complete whenever the run stops. */
    private fun log(line: String) {
        printer.println(line)
        printer.flush()
    }

    /**
     * Log singular parsing result.
     */
    fun logParsingResult(success: Boolean, filename: String) {
        var outputLine = "Initialization Info:"
        outputLine += if (success) {
            " $filename successfully parsed and validated."
        } else {
            " $filename is invalid."
        }
        log(outputLine)
    }

    /**
     * Log start of simulation.
     */
    fun logSimStart() {
        log("Simulation Info: Simulation started.")
    }

    /**
     * Log start of a tick.
     */
    fun logTickStart(tick: Int) {
        val outputLine = "Simulation Info: Tick $tick started."
        log(outputLine)
    }

    /**
     * Log start of a move for corporation.
     */
    fun logStartMove(corporationId: Int) {
        log("Corporation Action: Corporation $corporationId is starting to move its ships.")
    }

    /**
     * Log ship movement to certain tile.
     */
    fun logShipMove(shipId: Int, speed: Int, tileId: Int) {
        if (speed >= Constants.TILE_DISTANCE) {
            log("Ship Movement: Ship $shipId moved with speed $speed to tile $tileId.")
        }
    }

    /**
     * Log start of garbage collection for a corporation
     */
    fun logCorpCollectGarbage(corporationId: Int) {
        log("Corporation Action: Corporation $corporationId is starting to collect garbage.")
    }

    /**
     * Log use of tracker from a ship.
     */
    fun logAttachTracker(corporationId: Int, garbageId: Int, shipId: Int) {
        log(
            "Corporation Action: Corporation $corporationId attached tracker to garbage $garbageId " +
                "with ship $shipId."
        )
    }

    /**
     * Log how much garbage collected by a ship.
     */
    fun logCollectGarbage(shipId: Int, amount: Int, garbageId: Int, garbageType: GarbageType) {
        log(
            "Garbage Collection: Ship $shipId collected $amount of garbage $garbageType " +
                "with $garbageId."
        )
    }

    /**
     * Log start of cooperation of a corporation
     */
    fun logCoopStart(corporationId: Int) {
        log(
            "Corporation Action: Corporation $corporationId " +
                "is starting to cooperate with other corporations."
        )
    }

    /**
     * Log cooperation between two corporation according to their respective ship.
     */
    fun logCoopWith(corporationA: Int, corporationB: Int, shipA: Int, shipB: Int) {
        log(
            "Cooperation: Corporation $corporationA cooperated with corporation $corporationB with ship $shipA " +
                "to ship $shipB."
        )
    }

    /**
     * Log start of refueling of a ship.
     */
    fun logRefuelStart(corporationId: Int) {
        log("Corporation Action: Corporation $corporationId is starting to refuel.")
    }

    /**
     * Log start of refueling of a ship from the station.
     * @param shipId ShipID of ship to be refueled
     * @param harborId HarborID of the station
     * @param success whether the refueling was successful
     * @param cost the cost of refueling
     * @param refuelingShip if the ship wants to refuel its own refueling capacity, doesn't matter in case of failure
     * @return Unit
     */
    fun logRefuelingFromStationStarted(
        shipId: Int,
        harborId: Int,
        success: Boolean,
        cost: Int?,
        refuelingShip: Boolean
    ) {
        if (success && refuelingShip) {
            log(
                "Refueling: Ship $shipId starts to fill " +
                    "its refuel capacity at harbor $harborId and paid ${cost ?: ""} credits."
            )
        } else if (success) {
            log(
                "Refueling: Ship $shipId starts to refuel at harbor $harborId and paid ${cost ?: ""} credits."
            )
        } else {
            log("Refueling: Ship $shipId cannot refuel at harbor $harborId.")
        }
    }

    /**
     * Logs when the refueling has been done
     * @param shipID Ship ID of the ship
     * @param harborID Harbor ID from where the ship is being refueled
     * @return Unit
     * */
    fun logRefuelingDone(shipID: Int, harborID: Int) {
        log("Refueling: Ship $shipID refueled at harbor $harborID.")
    }

    /**
     * Logs the refueling of ship from other ship
     * @param shipID Refueling Ship ID
     * @param otherShipID Ship ID of the ship to be refueled
     * @param started true if the refueling started, false for completion
     * */
    fun logRefuelFromShip(shipID: Int, otherShipID: Int, started: Boolean) {
        if (started) {
            log("Refueling: Ship $shipID started to refuel ship $otherShipID.")
        } else {
            log("Refueling: Ship $shipID finished refueling ship $otherShipID.")
        }
    }

    /**
     * Log unloading of garbage from a ship.
     */
    fun logUnload(shipId: Int, amount: Int, garbageType: GarbageType, harborId: Int, returnAmount: Int) {
        log(
            "Unload: Ship $shipId unloaded $amount of garbage " +
                "$garbageType at harbor $harborId and received $returnAmount credits."
        )
    }

    /**
     * Log the repairing of ship.
     * @param shipID Ship ID of the ship
     * @param harborID Harbor ID of the Shipyard Station
     * @param amount Repairing Cost
     * @param started true if started, false otherwise
     * @return Unit
     * */
    fun logRepair(shipID: Int, harborID: Int?, amount: Int?, started: Boolean) {
        if (started) {
            log(
                "Repair: Ship $shipID is being repaired at harbor ${harborID ?: ""} for ${amount ?: ""} credits."
            )
        } else {
            log("Repair: Ship $shipID is repaired.")
        }
    }

    /**
     * Logs the purchase of the refueling ship
     * @param shipID ShipID that places the order
     * @param refuelShipID ShipID of the new ordered ship
     * @param harborID HarborID of the station
     * @param amount Cost of the ship
     * @param corpID CorporationID of the corporation that ordered the ship
     * @param tileID TileID where the ship will be spawned
     * @param started True if purchased, false if delivered
     * @return Unit
     * */
    fun logShipPurchase(
        shipID: Int,
        refuelShipID: Int,
        harborID: Int,
        amount: Int,
        corpID: Int,
        tileID: Int,
        started: Boolean,
    ) {
        if (started) {
            log(
                "Purchase: Ship $shipID ordered a " +
                    "refueling ship with id $refuelShipID at harbor $harborID for $amount credits."
            )
        } else {
            log("Purchase: Ship $refuelShipID delivered to corporation $corpID at $tileID.")
        }
    }

    /**
     * Log end of corporation action for that tick.
     */
    fun logFinishAction(corporationId: Int) {
        log("Corporation Action: Corporation $corporationId finished its actions.")
    }

    /**
     * Log garbage drifting from currents.
     */
    fun logGarbageDrift(
        garbageType: GarbageType,
        garbageId: Int,
        amount: Int,
        startTileId: Int,
        endTileId: Int
    ) {
        log(
            "Current Drift: $garbageType $garbageId with amount $amount drifted from tile " +
                "$startTileId to tile $endTileId."
        )
    }

    /**
     * Log ship drifting from currents.
     */
    fun logShipDrift(shipId: Int, startTileId: Int, endTileId: Int) {
        log("Current Drift: Ship $shipId drifted from tile $startTileId to tile $endTileId.")
    }

    /**
     * Log event trigger.
     */
    fun logEvent(eventId: Int, eventType: String) {
        log("Event: Event $eventId of type $eventType happened.")
    }

    /**
     * Log task assignment.
     */
    fun logTask(taskId: Int, taskType: TaskType, shipId: Int, destinationId: Int) {
        log(
            "Task: Task $taskId of type $taskType with ship $shipId is added with destination " +
                "$destinationId."
        )
    }

    /**
     * Log reward distribution.
     */
    fun logReward(taskId: Int, shipId: Int, reward: RewardType) {
        log("Reward: Task $taskId: Ship $shipId received reward of type $reward.")
    }

    /**
     * Log end of simulation.
     */
    fun logSimEnd() {
        log("Simulation Info: Simulation ended.")
    }

    /**
     * Log statistics.
     */
    fun logStatistics(statistics: Statistics, leftoverGarbage: Int) {
        log("Simulation Info: Simulation statistics are calculated.")
        for ((corporationId, collected) in statistics.corporations) {
            log("Simulation Statistics: Corporation $corporationId collected $collected of garbage.")
        }
        val plastic = statistics.collected(GarbageType.PLASTIC)
        val oil = statistics.collected(GarbageType.OIL)
        val chemicals = statistics.collected(GarbageType.CHEMICALS)
        log("Simulation Statistics: Total amount of plastic collected: $plastic.")
        log("Simulation Statistics: Total amount of oil collected: $oil.")
        log("Simulation Statistics: Total amount of chemicals collected: $chemicals.")
        log("Simulation Statistics: Total amount of garbage still in the ocean: $leftoverGarbage.")
    }

    /**
     * Logs the damage by Typhoon
     * */
    fun logTyphoonDamage(eventID: Int, tileID: Int, radius: Int, shipIDs: List<Int>) {
        val shipIdsString = shipIDs.joinToString(", ")
        log("Event: Typhoon $eventID at tile $tileID with radius $radius affected ships: $shipIdsString.")
    }
}
