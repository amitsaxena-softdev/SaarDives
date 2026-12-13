package saardives.parser

import com.github.erosb.jsonsKema.FormatValidationPolicy
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig

/**
 * Checks [json] against the JSON Schema [schemaFile] in `src/main/resources/schema`. A failure says where in the
 * JSON the first problem is, as a JSON pointer and a line, and what it is.
 */
internal fun validateAgainstSchema(schemaFile: String, json: String): Result<Unit> {
    val schema = SchemaLoader.forURL("classpath://schema/$schemaFile").load()
    val validator = Validator.create(schema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
    val failure = validator.validate(JsonParser(json).parse()) ?: return Result.success(Unit)

    // A failure is a tree of the schema's alternatives; its first leaf points at the place to look at.
    val problem = failure.flatten().firstOrNull() ?: failure
    val location = problem.instance.location
    return Result.failure(
        ParserException(
            "does not match the schema at ${location.pointer} " +
                "(line ${location.lineNumber}, character ${location.position}): ${problem.message}"
        )
    )
}
