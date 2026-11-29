package pe.trako.traktoroute.features.operations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.trako.traktoroute.features.operations.presentation.PolylineDecoder

class PolylineDecoderTest {

    @Test
    fun decodesValidGoogleEncodedPolyline() {
        val points = PolylineDecoder.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@")
        assertEquals(3, points.size)
        assertEquals(38.5, points[0].lat, 0.01)
        assertEquals(-120.2, points[0].lon, 0.01)
        assertEquals(43.252, points[2].lat, 0.01)
        assertEquals(-126.453, points[2].lon, 0.01)
    }

    @Test
    fun returnsEmptyForBlankOrNullPolyline() {
        assertTrue(PolylineDecoder.decode(null).isEmpty())
        assertTrue(PolylineDecoder.decode("   ").isEmpty())
    }
}
