package saardives.systemtest.regression

import saardives.systemtest.SystemTest

/**
 * Pirates sink the reward ship of ship 0's task before ship 0 finishes it. Nobody gets the reward and the
 * simulation goes on.
 */
class RewardForSunkShip : SystemTest() {
    override val name = "Reward for a sunk ship"
    override val description = "A finished task whose reward ship pirates sank gives no reward"
    override val map = "mapFiles/smallMap.json"
    override val corporations = "corporationFiles/corporations.json"
    override val scenario = "scenarioFiles/rewardForSunkShip.json"
    override val maxTicks = 2

    override fun run() {
        listOf(
            "Initialization Info: smallMap.json successfully parsed and validated.",
            "Initialization Info: corporations.json successfully parsed and validated.",
            "Initialization Info: rewardForSunkShip.json successfully parsed and validated.",
            "Simulation Info: Simulation started.",
            "Simulation Info: Tick 0 started.",
            "Corporation Action: Corporation 0 is starting to move its ships.",
            "Ship Movement: Ship 0 moved with speed 25 to tile 4.",
            "Corporation Action: Corporation 0 is starting to collect garbage.",
            "Corporation Action: Corporation 0 is starting to cooperate with other corporations.",
            "Corporation Action: Corporation 0 is starting to refuel.",
            "Corporation Action: Corporation 0 finished its actions.",
            "Corporation Action: Corporation 1 is starting to move its ships.",
            "Ship Movement: Ship 4 moved with speed 15 to tile 5.",
            "Corporation Action: Corporation 1 is starting to collect garbage.",
            "Corporation Action: Corporation 1 is starting to cooperate with other corporations.",
            "Corporation Action: Corporation 1 is starting to refuel.",
            "Corporation Action: Corporation 1 finished its actions.",
            "Event: Event 1 of type PIRATE_ATTACK happened.",
            "Task: Task 1 of type EXPLORE with ship 0 is added with destination 12.",
            "Simulation Info: Tick 1 started.",
            "Corporation Action: Corporation 0 is starting to move its ships.",
            "Ship Movement: Ship 0 moved with speed 25 to tile 12.",
            "Ship Movement: Ship 2 moved with speed 10 to tile 4.",
            "Corporation Action: Corporation 0 is starting to collect garbage.",
            "Garbage Collection: Ship 2 collected 200 of garbage OIL with 1.",
            "Corporation Action: Corporation 0 is starting to cooperate with other corporations.",
            "Corporation Action: Corporation 0 is starting to refuel.",
            "Corporation Action: Corporation 0 finished its actions.",
            "Corporation Action: Corporation 1 is starting to move its ships.",
            "Ship Movement: Ship 4 moved with speed 30 to tile 4.",
            "Corporation Action: Corporation 1 is starting to collect garbage.",
            "Corporation Action: Corporation 1 is starting to cooperate with other corporations.",
            "Corporation Action: Corporation 1 is starting to refuel.",
            "Corporation Action: Corporation 1 finished its actions.",
            "Simulation Info: Simulation ended.",
            "Simulation Info: Simulation statistics are calculated.",
            "Simulation Statistics: Corporation 0 collected 200 of garbage.",
            "Simulation Statistics: Corporation 1 collected 0 of garbage.",
            "Simulation Statistics: Total amount of plastic collected: 0.",
            "Simulation Statistics: Total amount of oil collected: 200.",
            "Simulation Statistics: Total amount of chemicals collected: 0.",
            "Simulation Statistics: Total amount of garbage still in the ocean: 0."
        ).forEach { assertNextLine(it) }
        assertEnd()
    }
}
