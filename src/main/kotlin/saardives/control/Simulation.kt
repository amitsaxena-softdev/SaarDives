package saardives.control

import saardives.Logger
import saardives.data.Statistics
import saardives.enums.TileType
import saardives.parser.SimulationData

/**
 * The Simulation class
 */
class Simulation(
    val simulationData: SimulationData,
    private val maxTicks: Int
) {
    private val oceanMap =
        simulationData.oceanMap ?: throw IllegalArgumentException("Map wasn't present after parsing.")

    private val corporations = simulationData.corporations.values.sortedBy { it.id }
    private val statistics = Statistics(simulationData.corporations.keys)

    private val visibilityHandler = VisibilityHandler(oceanMap, corporations)
    private val pathFinder = PathFinder(oceanMap)
    private val eventHandler = EventHandler(simulationData, oceanMap, visibilityHandler)
    private val taskHandler = TaskHandler(simulationData, oceanMap, pathFinder)
    private val driftHandler = DriftHandler(oceanMap)
    private val movementHandler = MovementHandler(pathFinder, oceanMap, visibilityHandler)
    private val shipHandler = ShipHandler(oceanMap, visibilityHandler, corporations, statistics)

    init {

        oceanMap.tiles.values.removeIf { it.type == TileType.LAND }
        Logger.logSimStart()
        run()
    }

    /**
     * run the simulation
     */
    private fun run() {
        for (currentTick in 0 until maxTicks) {
            Logger.logTickStart(currentTick)

            for (corporation in corporations) {
                corporation.ships.removeIf { !oceanMap.getShipExists(it) }
                visibilityHandler.updateCorpInformation(corporation)
                corporation.assignedShipsPerTile.clear()
            }

            for (corporation in corporations) {
                movementHandler.movementPhase(corporation, simulationData.harbors)
                shipHandler.attachTracker(corporation)
                shipHandler.collectionPhase(corporation)
                shipHandler.cooperationPhase(corporation)
                shipHandler.refuelingPhase(corporation)
                shipHandler.unloadingPhase(corporation)
                shipHandler.repairingPhase(corporation)
                shipHandler.purchasingPhase(corporation)
                Logger.logFinishAction(corporation.id)
            }

            driftHandler.driftGarbage()
            driftHandler.driftShips()
            eventHandler.updateEvents(currentTick)
            taskHandler.updateTasks(currentTick)
        }
        Logger.logSimEnd()
        Logger.logStatistics(statistics, oceanMap.garbageToTile.keys.sumOf { it.amount })
    }
}
