package saardives.systemtest

import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import kotlin.io.path.readLines
import kotlin.io.path.readText
import kotlin.test.fail

/** The outcome of one simulator run: the log it printed, its error output and its exit code. */
data class SimulationResult(val output: List<String>, val errors: String, val exitCode: Int)

/**
 * Runs the simulator's command line in a separate JVM, so every test starts from a fresh process.
 *
 * The build passes the simulator's classpath and main class as the system properties `simulator.classpath` and
 * `simulator.mainClass`, and may pass one extra JVM option, such as a coverage agent, as `simulator.jvmArg`.
 */
object Simulator {
    private const val TIMEOUT_SECONDS = 60L

    private val javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java").toString()
    private val classpath = requiredProperty("simulator.classpath")
    private val mainClass = requiredProperty("simulator.mainClass")
    private val jvmOptions = listOfNotNull(System.getProperty("simulator.jvmArg")?.takeIf { it.isNotBlank() })

    /** Runs the simulator on the given input files, relative to `src/test/resources`, for [maxTicks] ticks. */
    fun run(map: String, corporations: String, scenario: String, maxTicks: Int): SimulationResult =
        runCommand(
            listOf(
                "--map" to resource(map),
                "--corporations" to resource(corporations),
                "--scenario" to resource(scenario),
                "--max_ticks" to maxTicks.toString(),
            ).flatMap { it.toList() }
        )

    /** Runs the simulator's command line with exactly these [arguments]. */
    fun runCommand(arguments: List<String>): SimulationResult {
        val output = Files.createTempFile("simulation-", ".log")
        val errors = Files.createTempFile("simulation-", ".err")
        try {
            val command = listOf(javaExecutable) + jvmOptions + listOf("-cp", classpath, mainClass) + arguments
            val process = ProcessBuilder(command)
                .redirectOutput(output.toFile()).redirectError(errors.toFile()).start()
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                fail("The simulator did not finish within $TIMEOUT_SECONDS seconds")
            }
            return SimulationResult(output.readLines(), errors.readText(), process.exitValue())
        } finally {
            Files.deleteIfExists(output)
            Files.deleteIfExists(errors)
        }
    }

    /**
     * Returns the absolute path of a test input file, given relative to `src/test/resources`. The files of the
     * `examples` folder are under `examples/`.
     */
    fun resource(name: String): String {
        val url = requireNotNull(Simulator::class.java.getResource("/$name")) { "Missing test input: $name" }
        return Path.of(url.toURI()).toString()
    }

    private fun requiredProperty(key: String): String =
        requireNotNull(System.getProperty(key)) { "System property $key is not set; run the tests with Gradle" }
}
