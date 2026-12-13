package saardives

import java.io.PrintWriter
import java.io.StringWriter

/** Runs [action] with the log written to a string instead of standard output and returns that log. */
fun captureLog(action: () -> Unit): String {
    val log = StringWriter()
    val standardOutput = Logger.printer
    Logger.printer = PrintWriter(log)
    try {
        action()
    } finally {
        Logger.printer = standardOutput
    }
    return log.toString()
}
