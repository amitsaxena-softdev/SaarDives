package saardives.event

import org.junit.jupiter.api.Test
import saardives.parser.Parser
import kotlin.test.assertEquals

class StormEventTest {
    @Test
    fun testStormMovesEveryPileOnATile() {
        val simulationData = Parser().parse(
            listOf(
                "src/test/resources/mapFiles/smallMap.json",
                "src/test/resources/corporationFiles/corporations.json",
                "src/test/resources/scenarioFiles/stormWithTwoPiles.json"
            )
        ).getOrThrow()
        val oceanMap = checkNotNull(simulationData.oceanMap)
        val stormTile = oceanMap.getTileByID(32).getOrThrow()
        val eastTile = oceanMap.getTileByID(33).getOrThrow()

        // The storm blows east at speed 10, one tile, over garbage 1 and 2 on tile 32.
        simulationData.events.values.single().execute(oceanMap)

        assertEquals(emptyList(), oceanMap.getGarbageOnTile(stormTile).map { it.id })
        assertEquals(listOf(1, 2), oceanMap.getGarbageOnTile(eastTile).map { it.id })
    }
}
