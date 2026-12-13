package saardives.control

import saardives.Logger
import saardives.data.Statistics
import saardives.enums.TileType
import saardives.parser.SimulationData

/**
 * One simulation of the parsed input for [maxTicks] ticks. Create it, then call [run] once.
 */
class Simulation(
    private val simulationData: SimulationData,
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
    private var hasRun = false

    /**
     * Simulates every tick and logs each action, then the statistics.
     */
    fun run() {
        check(!hasRun) { "A simulation can only run once." }
        hasRun = true

        oceanMap.tiles.values.removeIf { it.type == TileType.LAND }
        Logger.logSimStart()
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
