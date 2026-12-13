package saardives.task

import saardives.data.OceanMap
import saardives.data.Ship
import saardives.data.TaskData
import saardives.enums.Behaviour
import saardives.enums.TaskType

/**
 * class for find task
 */
class FindTask(taskData: TaskData) : Task(taskData) {

    override fun update(ship: Ship, oceanMap: OceanMap, movementPhase: Boolean) {
        if (checkLocation(ship, oceanMap)) {
            val shipTile = oceanMap.getShipTile(ship)
            finished = oceanMap.getGarbageOnTile(shipTile).isNotEmpty()
            toBeRemoved = true
            ship.task = null
            ship.behaviour = Behaviour.DEFAULT
        }
    }

    /**
     * returns the type of the task
     */
    override fun getType(): TaskType {
        return TaskType.FIND
    }
}
