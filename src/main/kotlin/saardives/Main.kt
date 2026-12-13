package saardives

import saardives.control.Simulation
import saardives.parser.Parser
import java.io.FileNotFoundException
import kotlin.system.exitProcess

private const val EXIT_FILE_PROBLEM = 1
private const val EXIT_USAGE = 2

/**
 * Runs the simulator from the command line; `--help` describes the options.
 * Exits with 0 after a simulation, 1 if an input file is invalid or the log file cannot be written,
 * and 2 if the command line is wrong.
 */
fun main(args: Array<String>) {
    val options = try {
        CommandLine.parse(args.toList())
    } catch (e: UsageException) {
        fail(EXIT_USAGE, "${e.message}\nRun with --help to see the options.")
    }
    if (options == null) {
        println(CommandLine.usage)
        return
    }

    options.out?.let { path ->
        try {
            Logger.setFilePath(path)
        } catch (e: FileNotFoundException) {
            // The message is the path followed by the reason, such as "(No such file or directory)".
            fail(EXIT_FILE_PROBLEM, "cannot write the log to ${e.message}")
        }
    }
    val simulationData = Parser().parse(listOf(options.map, options.corporations, options.scenario))
        .getOrElse { fail(EXIT_FILE_PROBLEM, it.message.orEmpty()) }
    Simulation(simulationData, options.maxTicks).run()
}

/**
 * Prints [message] to standard error and exits with [exitCode].
 */
private fun fail(exitCode: Int, message: String): Nothing {
    System.err.println("saardives: $message")
    exitProcess(exitCode)
}
