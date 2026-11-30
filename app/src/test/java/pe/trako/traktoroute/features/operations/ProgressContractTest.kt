package pe.trako.traktoroute.features.operations.data

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressContractTest {
    @Test fun acceptsCurrentPolylineAndLegacyAlias() {
        assertEquals("abc", Gson().fromJson("{\"encodedPolyline\":\"abc\"}", TripProgressDto::class.java).routeReference)
        assertEquals("old", Gson().fromJson("{\"routeReference\":\"old\"}", TripProgressDto::class.java).routeReference)
    }
}
