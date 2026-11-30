package pe.trako.traktoroute.features.trips.domain

import java.time.Duration

internal enum class HistoryResource { DRIVER, VEHICLE }

/** Filter only the trips returned by the authenticated server. */
internal fun tripsForResource(
    trips: List<Trip>, resource: HistoryResource, id: String, completedOnly: Boolean
): List<Trip> = trips.filter {
    id.isNotBlank() && (if (resource == HistoryResource.DRIVER) it.driverId else it.vehicleId) == id &&
        (!completedOnly || it.status == TripStatus.COMPLETED)
}.sortedByDescending { it.completedAt ?: it.scheduledAt }

/** Actual elapsed duration, not the routing provider estimate. */
internal fun actualTripMinutes(trip: Trip): Long? {
    if (trip.status != TripStatus.COMPLETED) return null
    val start = trip.startedAt ?: return null
    val end = trip.completedAt ?: return null
    if (end.isBefore(start)) return null
    return Duration.between(start, end).toMinutes()
}
