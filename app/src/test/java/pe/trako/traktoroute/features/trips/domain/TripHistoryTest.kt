package pe.trako.traktoroute.features.trips.domain

import org.junit.Assert.*
import org.junit.Test
import pe.trako.traktoroute.shared.domain.Coordinates
import java.time.Instant

class TripHistoryTest {
    private val start = Instant.parse("2026-11-30T10:00:00Z")
    private val trip = Trip("a", "d1", "v1", Waypoint("A", Coordinates(-12.0, -77.0)),
        Waypoint("B", Coordinates(-12.1, -77.1)), TripStatus.COMPLETED, start, start, start.plusSeconds(1800))
    private val other = trip.copy(id = "b", driverId = "d2", vehicleId = "v2")
    private val active = trip.copy(id = "c", status = TripStatus.IN_PROGRESS, completedAt = null)
    private val data = listOf(other, trip, active)

    @Test fun driverHistoryFiltersByExactIdAndCompletion() {
        assertEquals(listOf("a"), tripsForResource(data, HistoryResource.DRIVER, "d1", true).map { it.id })
        assertEquals(setOf("a", "c"), tripsForResource(data, HistoryResource.DRIVER, "d1", false).map { it.id }.toSet())
    }
    @Test fun vehicleHistoryAndEmptyCases() {
        assertEquals(listOf("b"), tripsForResource(data, HistoryResource.VEHICLE, "v2", false).map { it.id })
        assertTrue(tripsForResource(data, HistoryResource.VEHICLE, "missing", false).isEmpty())
        assertTrue(tripsForResource(data, HistoryResource.DRIVER, "", false).isEmpty())
    }
    @Test fun elapsedTimeRequiresCompletedTripAndValidTimestamps() {
        assertEquals(30L, actualTripMinutes(trip))
        assertNull(actualTripMinutes(active))
        assertNull(actualTripMinutes(trip.copy(completedAt = null)))
        assertNull(actualTripMinutes(trip.copy(startedAt = null)))
        assertNull(actualTripMinutes(trip.copy(completedAt = start.minusSeconds(1))))
    }
}
