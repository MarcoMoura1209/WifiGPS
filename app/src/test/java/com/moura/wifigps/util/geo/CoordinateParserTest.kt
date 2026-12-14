package com.moura.wifigps.util.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinateParserTest {
    @Test
    fun parseLatitude_acceptsCommaAndPointDecimals() {
        assertEquals(
            CoordinateParseResult.Success(-19.9167),
            CoordinateParser.parseLatitude("-19,9167")
        )
        assertEquals(
            CoordinateParseResult.Success(-19.9167),
            CoordinateParser.parseLatitude("-19.9167")
        )
    }

    @Test
    fun parseCoordinates_acceptsNegativeAndExactLimits() {
        assertEquals(
            CoordinateParseResult.Success(-90.0),
            CoordinateParser.parseLatitude("-90")
        )
        assertEquals(
            CoordinateParseResult.Success(90.0),
            CoordinateParser.parseLatitude("90")
        )
        assertEquals(
            CoordinateParseResult.Success(-180.0),
            CoordinateParser.parseLongitude("-180")
        )
        assertEquals(
            CoordinateParseResult.Success(180.0),
            CoordinateParser.parseLongitude("180")
        )
        assertEquals(
            CoordinateParseResult.Success(-45.5),
            CoordinateParser.parseLongitude("  -45,5  ")
        )
    }

    @Test
    fun parseCoordinates_rejectsValuesOutsideValidRanges() {
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.OUT_OF_RANGE),
            CoordinateParser.parseLatitude("90.0001")
        )
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.OUT_OF_RANGE),
            CoordinateParser.parseLatitude("-90.1")
        )
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.OUT_OF_RANGE),
            CoordinateParser.parseLongitude("180.1")
        )
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.OUT_OF_RANGE),
            CoordinateParser.parseLongitude("-180.1")
        )
    }

    @Test
    fun parseCoordinates_rejectsEmptyInvalidAndNonFiniteText() {
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.EMPTY),
            CoordinateParser.parseLatitude("")
        )
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.EMPTY),
            CoordinateParser.parseLongitude("   ")
        )
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.INVALID),
            CoordinateParser.parseLatitude("latitude")
        )
        assertEquals(
            CoordinateParseResult.Error(CoordinateParseError.INVALID),
            CoordinateParser.parseLongitude("NaN")
        )
    }
}
