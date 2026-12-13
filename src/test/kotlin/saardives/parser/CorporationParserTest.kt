package saardives.parser

import org.json.JSONArray
import org.json.JSONObject
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals

class CorporationParserTest {
    private fun read(path: String) = File("src/test/resources/$path").readText()

    private fun parse(map: String, corporations: String): Result<Unit> {
        val simulationData = SimulationData()
        MapParser(simulationData).parse(read(map)).getOrThrow()
        return CorporationParser(corporations, simulationData).parse()
    }

    @Test
    fun testClaimOnAnotherCorporationsHarborIsNamed() {
        // worldMap2 gives harbor 0 to corporation 0 only, and corporation 1 claims it too.
        assertEquals(
            "Corporation 1 claims harbor 0, but the harbor does not list it.",
            parse("mapFiles/worldMap2.json", read("corporationFiles/corporations.json")).exceptionOrNull()?.message
        )
    }

    @Test
    fun testHarborOfAMissingCorporationIsNamed() {
        // smallMap gives harbor 0 to corporations 0 and 1. Leave out corporation 1 and its ships.
        val json = JSONObject(read("corporationFiles/corporations.json"))
        json.getJSONArray("corporations").remove(1)
        val shipsOfCorporation0 = json.getJSONArray("ships").filter { (it as JSONObject).getInt("corporation") == 0 }
        json.put("ships", JSONArray(shipsOfCorporation0))
        assertEquals(
            "Harbor 0 lists corporation 1, which does not exist.",
            parse("mapFiles/smallMap.json", json.toString()).exceptionOrNull()?.message
        )
    }
}
