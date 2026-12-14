package com.moura.wifigps.util.geo

sealed class CoordinateParseResult {
    data class Success(val value: Double) : CoordinateParseResult()

    data class Error(val reason: CoordinateParseError) : CoordinateParseResult()
}

enum class CoordinateParseError {
    EMPTY,
    INVALID,
    OUT_OF_RANGE
}

object CoordinateParser {
    fun parseLatitude(text: String): CoordinateParseResult =
        parse(text, minimum = -90.0, maximum = 90.0)

    fun parseLongitude(text: String): CoordinateParseResult =
        parse(text, minimum = -180.0, maximum = 180.0)

    private fun parse(
        text: String,
        minimum: Double,
        maximum: Double
    ): CoordinateParseResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return CoordinateParseResult.Error(CoordinateParseError.EMPTY)
        }

        val value = trimmed.replace(',', '.').toDoubleOrNull()
            ?: return CoordinateParseResult.Error(CoordinateParseError.INVALID)

        if (!value.isFinite()) {
            return CoordinateParseResult.Error(CoordinateParseError.INVALID)
        }
        if (value !in minimum..maximum) {
            return CoordinateParseResult.Error(CoordinateParseError.OUT_OF_RANGE)
        }

        return CoordinateParseResult.Success(value)
    }
}
