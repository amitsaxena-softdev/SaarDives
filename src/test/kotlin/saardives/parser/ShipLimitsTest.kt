package saardives.parser

import org.json.JSONObject
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The ranges that the corporations file allows for the properties of each ship type. */
class ShipLimitsTest {
    private val map = File("src/test/resources/mapFiles/smallMap.json").readText()
    private val corporations = File("src/test/resources/corporationFiles/corporations.json").readText()

    /**
     * Parses the example corporations after setting [key] of the ship at [index] to [value].
     * Ship 0 is a scouting ship, ship 1 a coordinating ship and ship 2 collects oil.
     */
    private fun parseWithShip(index: Int, key: String, value: Int): Result<Unit> {
        val simulationData = SimulationData()
        MapParser(simulationData).parse(map).getOrThrow()
        val json = JSONObject(corporations)
        json.getJSONArray("ships").getJSONObject(index).put(key, value)
        return CorporationParser(json.toString(), simulationData).parse()
    }

    private fun assertRejected(message: String, result: Result<Unit>) =
        assertEquals(message, result.exceptionOrNull()?.message)

    @Test
    fun testLimitsIncludeTheirBounds() {
        assertTrue(parseWithShip(0, "maxVelocity", 100).isSuccess)
        assertTrue(parseWithShip(0, "maxVelocity", 10).isSuccess)
        assertTrue(parseWithShip(1, "fuelCapacity", 5000).isSuccess)
        assertTrue(parseWithShip(2, "capacity", 100_000).isSuccess)
    }

    @Test
    fun testValuesOutsideTheLimitsAreRejected() {
        assertRejected("Velocity 101 invalid for type SCOUTING.", parseWithShip(0, "maxVelocity", 101))
        assertRejected("Acceleration 4 invalid for type SCOUTING.", parseWithShip(0, "acceleration", 4))
        assertRejected("Fuel Capacity 5001 invalid for type COORDINATING.", parseWithShip(1, "fuelCapacity", 5001))
        assertRejected("Fuel Consumption 4 invalid for type COORDINATING.", parseWithShip(1, "fuelConsumption", 4))
        assertRejected("Visibility Range 2 invalid for type COORDINATING.", parseWithShip(1, "visibilityRange", 2))
        assertRejected("Garbage capacity 49999 invalid for type OIL.", parseWithShip(2, "capacity", 49_999))
    }
}
