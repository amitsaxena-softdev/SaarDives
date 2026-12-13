package saardives

/**
 * The options of one simulation run, as given on the command line.
 */
data class Options(
    val map: String,
    val corporations: String,
    val scenario: String,
    val maxTicks: Int,
    val out: String? = null,
)

/**
 * A command line that the simulator cannot run, with a message that says why.
 */
class UsageException(message: String) : Exception(message)

/**
 * Reads the simulator's command line.
 */
object CommandLine {
    private const val MAP = "--map"
    private const val CORPORATIONS = "--corporations"
    private const val SCENARIO = "--scenario"
    private const val MAX_TICKS = "--max_ticks"
    private const val OUT = "--out"
    private const val HELP = "--help"
    private val requiredOptions = listOf(MAP, CORPORATIONS, SCENARIO, MAX_TICKS)

    /**
     * The text that `--help` prints.
     */
    val usage = """
        |Usage: saardives --map <file> --corporations <file> --scenario <file> --max_ticks <n> [--out <file>]
        |
        |Simulates the ocean cleanup described by three JSON files and prints the simulation log.
        |
        |Options:
        |  --map <file>           the ocean map: tiles, currents and harbors
        |  --corporations <file>  the corporations and their ships
        |  --scenario <file>      the garbage, events, tasks and rewards
        |  --max_ticks <n>        how many ticks to simulate, 0 or more
        |  --out <file>           write the log to this file instead of standard output
        |  --help                 print this help and exit
        |
        |Exit status: 0 after a simulation, 1 if a file cannot be used, 2 if the command line is wrong.
    """.trimMargin()

    /**
     * Returns the options in [args], or null if [args] ask for help.
     * @throws UsageException if [args] are not a valid command line.
     */
    fun parse(args: List<String>): Options? {
        if (HELP in args) return null

        val values = mutableMapOf<String, String>()
        for (index in args.indices step 2) {
            val name = args[index]
            if (name !in requiredOptions && name != OUT) throw UsageException("unknown option '$name'")
            val value = args.getOrNull(index + 1)?.takeUnless { it.startsWith("--") }
                ?: throw UsageException("option $name needs a value")
            if (values.put(name, value) != null) throw UsageException("option $name is given twice")
        }

        val missing = requiredOptions.filterNot { it in values }
        if (missing.isNotEmpty()) throw UsageException("missing ${missing.joinToString(", ")}")
        val maxTicks = values.getValue(MAX_TICKS).toIntOrNull()?.takeIf { it >= 0 }
            ?: throw UsageException("$MAX_TICKS must be a whole number of 0 or more, not '${values[MAX_TICKS]}'")

        return Options(
            map = values.getValue(MAP),
            corporations = values.getValue(CORPORATIONS),
            scenario = values.getValue(SCENARIO),
            maxTicks = maxTicks,
            out = values[OUT],
        )
    }
}
