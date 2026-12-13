package saardives.task

import saardives.data.OceanMap
import saardives.data.Ship
import saardives.data.TaskData
import saardives.enums.Behaviour
import saardives.enums.TaskType

/**
 * class for explore task
 */
class ExploreTask(taskData: TaskData) : Task(taskData) {

    override fun update(ship: Ship, oceanMap: OceanMap, movementPhase: Boolean) {
        finished = checkLocation(ship, oceanMap)
        if (finished) {
            ship.task = null
            ship.behaviour = Behaviour.DEFAULT
        }
    }

    /**
     * returns the type of the task
     */
    override fun getType(): TaskType {
        return TaskType.EXPLORE
    }
}
