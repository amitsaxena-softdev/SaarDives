package de.unisaarland.cs.se.selab.systemtest

/**
 * Runs one tick on the small example input and checks every line of the log.
 */
class SimpleTest : SystemTest() {
    override val description = "Simple Test for parsing"

    override val name = "Simple Test"

    override val map = "mapFiles/smallMap.json"
    override val corporations = "corporationFiles/corporations.json"
    override val scenario = "scenarioFiles/scenario.json"

    override val maxTicks = 1

    override fun run() {
        val filenames = listOf(map, corporations, scenario)

        filenames.forEach {
            assertNextLine(
                "Initialization Info: " +
                    "${it.split("/").last()} successfully parsed and validated."
            )
        }

        assertNextLine("Simulation Info: Simulation started.")
        assertNextLine("Simulation Info: Tick 0 started.")
        manageCorpActions(0)
        manageCorpActions(1)

        assertNextLine("Simulation Info: Simulation ended.")
        assertNextLine("Simulation Info: Simulation statistics are calculated.")
        assertNextLine("Simulation Statistics: Corporation 0 collected 0 of garbage.")
        assertNextLine("Simulation Statistics: Corporation 1 collected 0 of garbage.")
        assertNextLine("Simulation Statistics: Total amount of plastic collected: 0.")
        assertNextLine("Simulation Statistics: Total amount of oil collected: 0.")
        assertNextLine("Simulation Statistics: Total amount of chemicals collected: 0.")
        assertNextLine("Simulation Statistics: Total amount of garbage still in the ocean: 200.")

        assertEnd()
    }

    private fun manageCorpActions(id: Int) {
        assertNextLine("Corporation Action: Corporation $id is starting to move its ships.")
        if (id == 0) {
            assertNextLine("Ship Movement: Ship 0 moved with speed 25 to tile 4.")
        } else {
            assertNextLine("Ship Movement: Ship 4 moved with speed 15 to tile 5.")
        }
        assertNextLine("Corporation Action: Corporation $id is starting to collect garbage.")
        assertNextLine("Corporation Action: Corporation $id is starting to cooperate with other corporations.")
        assertNextLine("Corporation Action: Corporation $id is starting to refuel.")
        assertNextLine("Corporation Action: Corporation $id finished its actions.")
    }
}
