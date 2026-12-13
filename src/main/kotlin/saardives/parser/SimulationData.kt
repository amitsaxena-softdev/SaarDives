package saardives.parser

import saardives.data.Corporation
import saardives.data.Garbage
import saardives.data.Harbor
import saardives.data.OceanMap
import saardives.data.Reward
import saardives.data.Ship
import saardives.data.Tile
import saardives.event.Event
import saardives.task.Task

/**
 * The SimulationData class collects all the data objects
 * created by the parser
 */
data class SimulationData(
    var oceanMap: OceanMap? = null,
) {
    val tiles: MutableMap<Int, Tile> = mutableMapOf()
    val rewards: MutableMap<Int, Reward> = mutableMapOf()
    val ships: MutableMap<Int, Ship> = mutableMapOf()
    val tasks: MutableMap<Int, Task> = mutableMapOf()
    val events: MutableMap<Int, Event> = mutableMapOf()
    val garbage: MutableMap<Int, Garbage> = mutableMapOf()
    val corporations: MutableMap<Int, Corporation> = mutableMapOf()
    val harborTiles: MutableSet<Tile> = mutableSetOf()

    // Some additional fields created by me
    val harbors: MutableMap<Int, Harbor> = mutableMapOf() // From HarborParser
    val tileToHarborMap: MutableMap<Int, Harbor> = mutableMapOf() // From MapParser
    val corpHarbors: MutableMap<Int, MutableList<Harbor>> = mutableMapOf() // From CorpParser

    // Max IDs of the objects
    // var maxShipID: Int = 0 now moved to Constants
}
