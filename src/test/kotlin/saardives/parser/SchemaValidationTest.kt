package saardives.parser

import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SchemaValidationTest {
    private fun read(path: String) = File("src/test/resources/$path").readText()

    @Test
    fun testValidFileMatchesItsSchema() {
        assertTrue(validateAgainstSchema("map.schema", read("mapFiles/smallMap.json")).isSuccess)
    }

    @Test
    fun testFailureSaysWhereTheFileBreaksTheSchema() {
        val failure = validateAgainstSchema("map.schema", read("mapFiles/invalidMaps/missingCategory.json"))
        assertEquals(
            "does not match the schema at #/tiles/2 (line 21, character 5): required properties are missing: category",
            failure.exceptionOrNull()?.message
        )
    }
}
