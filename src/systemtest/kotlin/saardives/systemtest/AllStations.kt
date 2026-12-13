package saardives.systemtest

/**
 * Tests the simulation with harbor having all 3 stations
 * */
class AllStations : SystemTest() {
    override val description = "All Stations at harbor"

    override val name = "Validation Harbor"

    override val map = "mapFiles/invalidMaps/allStations.json"
    override val corporations = "corporationFiles/smallCorp2.json"
    override val scenario = "scenarioFiles/simpleScenario.json"

    override val maxTicks = 5

    override val expectedExitCode = 1

    override fun run() {
        assertNextLine("Initialization Info: allStations.json is invalid.")
        assertEnd()
    }
}
