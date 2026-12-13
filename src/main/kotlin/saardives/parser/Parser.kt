package saardives.parser

import com.github.erosb.jsonsKema.JsonParseException
import org.json.JSONException
import saardives.Logger
import java.io.File
import java.io.IOException

/**
 * The Parser class collects all the parsing logic
 * calls the parsers and creates data objects
 */
class Parser {

    private val simulationData = SimulationData()

    /**
     * Parses the map, corporations and scenario files in this order and logs the result for each file.
     * Stops at the first file that cannot be read or is invalid; the failure says which file and why.
     */
    fun parse(filenames: List<String>): Result<SimulationData> {
        require(filenames.size == 3) { "There should be 3 filenames" }

        val parsers = listOf(::parseMap, ::parseCorporation, ::parseScenario)
        for ((filename, parseFile) in filenames.zip(parsers)) {
            val file = File(filename)
            val result = readAndParse(file, parseFile)
            Logger.logParsingResult(result.isSuccess, file.name)
            result.onFailure { return Result.failure(it) }
        }
        return Result.success(simulationData)
    }

    /**
     * Reads the file and parses its content, turning unreadable files and malformed JSON into failures.
     */
    private fun readAndParse(file: File, parseFile: (String) -> Result<Unit>): Result<Unit> {
        val content = try {
            file.readText()
        } catch (e: IOException) {
            // The message is the path followed by the reason, such as "(No such file or directory)".
            return Result.failure(ParserException("cannot read ${e.message}", e))
        }
        val failure = try {
            parseFile(content).exceptionOrNull() ?: return Result.success(Unit)
        } catch (e: JsonParseException) {
            val location = "line ${e.location.lineNumber}, character ${e.location.position}"
            ParserException("not valid JSON (${e.message} at $location)", e)
        } catch (e: JSONException) {
            ParserException("unexpected content (${e.message})", e)
        }
        return Result.failure(ParserException("${file.name}: ${failure.message}", failure))
    }

    /**
     * Parses the Map from the JSON file
     */
    private fun parseMap(jsonString: String): Result<Unit> {
        val parser = MapParser(simulationData)
        return parser.parse(jsonString)
    }

    /**
     * Parses the Corporation from the JSON file
     */
    private fun parseCorporation(jsonString: String): Result<Unit> {
        val parser = CorporationParser(jsonString, simulationData)
        return parser.parse()
    }

    /**
     * Parses the events and tasks from the JSON file
     */
    private fun parseScenario(jsonString: String): Result<Unit> {
        val parser = ScenarioParser(simulationData)
        return parser.parse(jsonString)
    }
}
