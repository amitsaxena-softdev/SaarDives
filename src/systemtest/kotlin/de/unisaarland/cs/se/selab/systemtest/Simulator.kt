package de.unisaarland.cs.se.selab.systemtest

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
 * `simulator.mainClass`.
 */
object Simulator {
    private const val TIMEOUT_SECONDS = 60L

    private val javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java").toString()
    private val classpath = requiredProperty("simulator.classpath")
    private val mainClass = requiredProperty("simulator.mainClass")

    /** Runs the simulator on the given input files, relative to the system-test resources, for [maxTicks]. */
    fun run(map: String, corporations: String, scenario: String, maxTicks: Int): SimulationResult {
        val output = Files.createTempFile("simulation-", ".log")
        val errors = Files.createTempFile("simulation-", ".err")
        try {
            val process = ProcessBuilder(
                javaExecutable, "-cp", classpath, mainClass,
                "--map", resource(map),
                "--corporations", resource(corporations),
                "--scenario", resource(scenario),
                "--max_ticks", maxTicks.toString()
            ).redirectOutput(output.toFile()).redirectError(errors.toFile()).start()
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

    private fun resource(name: String): String {
        val url = requireNotNull(Simulator::class.java.getResource("/$name")) { "Missing test input: $name" }
        return Path.of(url.toURI()).toString()
    }

    private fun requiredProperty(key: String): String =
        requireNotNull(System.getProperty(key)) { "System property $key is not set; run the tests with Gradle" }
}
