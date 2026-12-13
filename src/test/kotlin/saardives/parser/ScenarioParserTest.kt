package saardives.parser

import org.json.JSONObject
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals

class ScenarioParserTest {
    private fun read(path: String) = File("src/test/resources/$path").readText()

    /**
     * Parses a scenario with one task, after setting [key] of that task to [value]. The task is for ship 0,
     * which also gets reward 1.
     */
    private fun parseWithTask(key: String, value: Int): Result<Unit> {
        val simulationData = SimulationData()
        MapParser(simulationData).parse(read("mapFiles/smallMap.json")).getOrThrow()
        CorporationParser(read("corporationFiles/corporations.json"), simulationData).parse().getOrThrow()
        val scenario = JSONObject(read("scenarioFiles/taskForSunkShip.json"))
        scenario.getJSONArray("tasks").getJSONObject(0).put(key, value)
        return ScenarioParser(simulationData).parse(scenario.toString())
    }

    @Test
    fun testUnknownRewardIsNamed() {
        assertEquals(
            "Task ID 1 specified reward ID 7, which does not exist",
            parseWithTask("rewardID", 7).exceptionOrNull()?.message
        )
    }

    @Test
    fun testUnknownRewardShipIsNamed() {
        assertEquals(
            "Task ID 1 specified reward ship ID 9, which does not exist",
            parseWithTask("rewardShipID", 9).exceptionOrNull()?.message
        )
    }
}
