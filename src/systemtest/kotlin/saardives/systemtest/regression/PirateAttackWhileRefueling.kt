package saardives.systemtest.regression

import saardives.systemtest.SystemTest

/**
 * Pirates sink ship 0 in tick 6, after it started to refuel at harbor 0. Before the fix the refueling still tried
 * to finish in tick 7 and crashed the simulation.
 */
class PirateAttackWhileRefueling : SystemTest() {
    override val name = "Pirate attack while refueling"
    override val description = "A ship sunk while it refuels at a station leaves the queue"
    override val map = "mapFiles/worldMap2.json"
    override val corporations = "corporationFiles/smallCorp4.json"
    override val scenario = "scenarioFiles/pirateAttackWhileRefueling.json"
    override val maxTicks = 8

    override fun run() {
        expectedLog.forEach { assertNextLine(it) }
        assertEnd()
    }

    private val expectedLog = listOf(
        "Initialization Info: worldMap2.json successfully parsed and validated.",
        "Initialization Info: smallCorp4.json successfully parsed and validated.",
        "Initialization Info: pirateAttackWhileRefueling.json successfully parsed and validated.",
        "Simulation Info: Simulation started.",
        "Simulation Info: Tick 0 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 25 to tile 12.",
        "Ship Movement: Ship 1 moved with speed 10 to tile 42.",
        "Ship Movement: Ship 4 moved with speed 15 to tile 59.",
        COLLECT,
        COOPERATE,
        REFUEL,
        FINISHED,
        "Simulation Info: Tick 1 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 50 to tile 17.",
        "Ship Movement: Ship 1 moved with speed 20 to tile 22.",
        "Ship Movement: Ship 2 moved with speed 10 to tile 26.",
        "Ship Movement: Ship 4 moved with speed 30 to tile 28.",
        COLLECT,
        COOPERATE,
        REFUEL,
        FINISHED,
        "Simulation Info: Tick 2 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 75 to tile 28.",
        "Ship Movement: Ship 1 moved with speed 30 to tile 15.",
        "Ship Movement: Ship 2 moved with speed 20 to tile 28.",
        COLLECT,
        "Garbage Collection: Ship 2 collected 1000 of garbage PLASTIC with 1.",
        COOPERATE,
        REFUEL,
        FINISHED,
        "Simulation Info: Tick 3 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 25 to tile 17.",
        "Ship Movement: Ship 1 moved with speed 30 to tile 12.",
        "Ship Movement: Ship 2 moved with speed 10 to tile 38.",
        "Ship Movement: Ship 4 moved with speed 15 to tile 18.",
        COLLECT,
        COOPERATE,
        REFUEL,
        FINISHED,
        "Simulation Info: Tick 4 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 50 to tile 12.",
        "Ship Movement: Ship 1 moved with speed 30 to tile 15.",
        "Ship Movement: Ship 2 moved with speed 20 to tile 59.",
        "Ship Movement: Ship 4 moved with speed 30 to tile 15.",
        COLLECT,
        COOPERATE,
        REFUEL,
        FINISHED,
        "Simulation Info: Tick 5 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 75 to tile 19.",
        "Ship Movement: Ship 1 moved with speed 30 to tile 12.",
        "Ship Movement: Ship 4 moved with speed 45 to tile 19.",
        COLLECT,
        COOPERATE,
        REFUEL,
        "Unload: Ship 2 unloaded 1000 of garbage PLASTIC at harbor 2 and received 4000 credits.",
        FINISHED,
        "Simulation Info: Tick 6 started.",
        MOVE,
        "Ship Movement: Ship 0 moved with speed 100 to tile 14.",
        "Ship Movement: Ship 1 moved with speed 30 to tile 42.",
        "Ship Movement: Ship 4 moved with speed 60 to tile 13.",
        COLLECT,
        COOPERATE,
        REFUEL,
        "Refueling: Ship 0 starts to refuel at harbor 0 and paid 450 credits.",
        FINISHED,
        "Event: Event 1 of type PIRATE_ATTACK happened.",
        "Simulation Info: Tick 7 started.",
        MOVE,
        "Ship Movement: Ship 1 moved with speed 30 to tile 52.",
        "Ship Movement: Ship 4 moved with speed 75 to tile 14.",
        COLLECT,
        COOPERATE,
        REFUEL,
        "Refueling: Ship 4 starts to refuel at harbor 0 and paid 450 credits.",
        "Purchase: Ship 1 ordered a refueling ship with id 5 at harbor 1 for 1234 credits.",
        FINISHED,
        "Simulation Info: Simulation ended.",
        "Simulation Info: Simulation statistics are calculated.",
        "Simulation Statistics: Corporation 0 collected 1000 of garbage.",
        "Simulation Statistics: Total amount of plastic collected: 1000.",
        "Simulation Statistics: Total amount of oil collected: 0.",
        "Simulation Statistics: Total amount of chemicals collected: 0.",
        "Simulation Statistics: Total amount of garbage still in the ocean: 300."
    )

    private companion object {
        const val MOVE = "Corporation Action: Corporation 0 is starting to move its ships."
        const val COLLECT = "Corporation Action: Corporation 0 is starting to collect garbage."
        const val COOPERATE = "Corporation Action: Corporation 0 is starting to cooperate with other corporations."
        const val REFUEL = "Corporation Action: Corporation 0 is starting to refuel."
        const val FINISHED = "Corporation Action: Corporation 0 finished its actions."
    }
}
