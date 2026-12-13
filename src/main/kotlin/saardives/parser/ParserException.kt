package saardives.parser

/**
 * This is a custom exception used in the parser to encapsulate
 * error messages in the result type.
 */
class ParserException(message: String, cause: Throwable? = null) : Exception(message, cause)
