package pe.trako.traktoroute.features.operations.presentation

import org.junit.Assert.*
import org.junit.Test

class RouteGeometryTest {
    private val encoded = "_p~iF~ps|U_ulLnnqC_mqNvxq`@"
    private val expected = listOf(MapLatLng(38.5,-120.2), MapLatLng(40.7,-120.95), MapLatLng(43.252,-126.453))
    @Test fun knownVectorAndMalformedInput() {
        assertEquals(expected, PolylineDecoder.decode(encoded))
        assertTrue(PolylineDecoder.decode(encoded.dropLast(1)).isEmpty())
        assertTrue(PolylineDecoder.decode(encoded + "!").isEmpty())
        assertTrue(PolylineDecoder.decode("~~~~~~~?").isEmpty())
    }
    @Test fun missingOrDegenerateRouteNeverCreatesLine() {
        assertTrue(RouteGeometry.route(null).isEmpty())
        assertTrue(RouteGeometry.route("????").isEmpty())
        assertFalse(RouteGeometry.geoJson(expected.first(), expected.last(), emptyList(), null).contains("LineString"))
    }
    @Test fun geoJsonAndBoundsUseValidCoordinates() {
        assertTrue(RouteGeometry.geoJson(expected.first(), expected.last(), expected, expected[1]).contains("[-120.2,38.5]"))
        assertFalse(RouteGeometry.geoJson(MapLatLng(Double.NaN,2.0), expected.last(), emptyList(), null).contains("NaN"))
        assertEquals(3, RouteGeometry.bounds(expected.first(), expected.last(), expected, expected[1]).size)
    }
}
