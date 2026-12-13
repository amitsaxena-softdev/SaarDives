package saardives

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class CommandLineTest {
    private val allOptions = listOf(
        "--map" to "map.json",
        "--corporations" to "corporations.json",
        "--scenario" to "scenario.json",
        "--max_ticks" to "5",
    ).flatMap { it.toList() }

    private fun usageError(args: List<String>): String? =
        assertFailsWith<UsageException> { CommandLine.parse(args) }.message

    @Test
    fun testParsesAllOptions() {
        assertEquals(
            Options("map.json", "corporations.json", "scenario.json", 5, "log.txt"),
            CommandLine.parse(allOptions + listOf("--out", "log.txt"))
        )
    }

    @Test
    fun testOptionsMayComeInAnyOrder() {
        val reversed = allOptions.chunked(2).reversed().flatten()
        assertEquals(Options("map.json", "corporations.json", "scenario.json", 5), CommandLine.parse(reversed))
    }

    @Test
    fun testHelpWinsOverEverythingElse() {
        assertNull(CommandLine.parse(listOf("--help")))
        assertNull(CommandLine.parse(allOptions + "--help"))
        assertNull(CommandLine.parse(listOf("--unknown", "--help")))
    }

    @Test
    fun testMissingOptionsAreNamed() {
        assertEquals("missing --corporations, --scenario, --max_ticks", usageError(listOf("--map", "map.json")))
        assertEquals("missing --map, --corporations, --scenario, --max_ticks", usageError(emptyList()))
    }

    @Test
    fun testUnknownOption() {
        assertEquals("unknown option '--verbose'", usageError(allOptions + listOf("--verbose", "yes")))
        assertEquals("unknown option 'map.json'", usageError(listOf("map.json")))
    }

    @Test
    fun testOptionWithoutValue() {
        assertEquals("option --out needs a value", usageError(allOptions + "--out"))
        assertEquals("option --map needs a value", usageError(listOf("--map", "--scenario", "scenario.json")))
    }

    @Test
    fun testRepeatedOption() {
        assertEquals("option --map is given twice", usageError(allOptions + listOf("--map", "other.json")))
    }

    @Test
    fun testMaxTicksMustBeANumberOfZeroOrMore() {
        val withTicks = { ticks: String -> allOptions.dropLast(1) + ticks }
        assertEquals(0, CommandLine.parse(withTicks("0"))?.maxTicks)
        assertEquals("--max_ticks must be a whole number of 0 or more, not 'many'", usageError(withTicks("many")))
        assertEquals("--max_ticks must be a whole number of 0 or more, not '-1'", usageError(withTicks("-1")))
    }
}
