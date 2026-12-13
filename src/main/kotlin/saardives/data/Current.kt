package saardives.data

import saardives.enums.Direction

/**
 * This class represent the currents
 */
class Current(direction: Int, val speed: Int, val intensity: Int) {
    val direction = Direction.createDirection(direction)
}
