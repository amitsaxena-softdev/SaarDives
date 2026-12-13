package saardives.systemtest.regression

import saardives.systemtest.SystemTest

/**
 * A storm hits a tile with two garbage piles in tick 0 and blows both one tile east, where the ships then head.
 * Before the fix the second pile crashed the simulation.
 */
class StormWithTwoPiles : SystemTest() {
    override val name = "Storm with two piles"
    override val description = "A storm moves every garbage pile on a tile"
    override val map = "mapFiles/smallMap.json"
    override val corporations = "corporationFiles/corporations.json"
    override val scenario = "scenarioFiles/stormWithTwoPiles.json"
    override val maxTicks = 2

    override fun run() {
        listOf(
            "Initialization Info: smallMap.json successfully parsed and validated.",
            "Initialization Info: corporations.json successfully parsed and validated.",
            "Initialization Info: stormWithTwoPiles.json successfully parsed and validated.",
            "Simulation Info: Simulation started.",
            "Simulation Info: Tick 0 started.",
            "Corporation Action: Corporation 0 is starting to move its ships.",
            "Ship Movement: Ship 0 moved with speed 25 to tile 32.",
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
            "Event: Event 1 of type STORM happened.",
            "Simulation Info: Tick 1 started.",
            "Corporation Action: Corporation 0 is starting to move its ships.",
            "Ship Movement: Ship 0 moved with speed 25 to tile 33.",
            "Ship Movement: Ship 1 moved with speed 10 to tile 7.",
            "Corporation Action: Corporation 0 is starting to collect garbage.",
            "Corporation Action: Corporation 0 is starting to cooperate with other corporations.",
            "Corporation Action: Corporation 0 is starting to refuel.",
            "Corporation Action: Corporation 0 finished its actions.",
            "Corporation Action: Corporation 1 is starting to move its ships.",
            "Ship Movement: Ship 3 moved with speed 12 to tile 5.",
            "Ship Movement: Ship 4 moved with speed 30 to tile 33.",
            "Corporation Action: Corporation 1 is starting to collect garbage.",
            "Corporation Action: Corporation 1 is starting to cooperate with other corporations.",
            "Corporation Action: Corporation 1 is starting to refuel.",
            "Corporation Action: Corporation 1 finished its actions.",
            "Simulation Info: Simulation ended.",
            "Simulation Info: Simulation statistics are calculated.",
            "Simulation Statistics: Corporation 0 collected 0 of garbage.",
            "Simulation Statistics: Corporation 1 collected 0 of garbage.",
            "Simulation Statistics: Total amount of plastic collected: 0.",
            "Simulation Statistics: Total amount of oil collected: 0.",
            "Simulation Statistics: Total amount of chemicals collected: 0.",
            "Simulation Statistics: Total amount of garbage still in the ocean: 300."
        ).forEach { assertNextLine(it) }
        assertEnd()
    }
}
