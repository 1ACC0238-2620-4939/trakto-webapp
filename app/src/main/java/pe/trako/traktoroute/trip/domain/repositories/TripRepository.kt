package pe.trako.traktoroute.trip.domain.repositories

import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.model.TripLocation
import pe.trako.traktoroute.trip.domain.model.TripStatus
import java.time.Instant

interface TripRepository {

    // Queries
    suspend fun getAll(): List<Trip>
    suspend fun getById(tripId: String): Trip
    suspend fun getByStatus(status: TripStatus): List<Trip>

    // Commands
    suspend fun create(
        driverId: String,
        vehicleId: String,
        origin: TripLocation,
        destination: TripLocation,
        scheduledAt: Instant
    ): String                                             // devuelve el tripId

    suspend fun start(tripId: String, startedAt: Instant)
    suspend fun complete(tripId: String, completedAt: Instant)
    suspend fun cancel(tripId: String, cancelledAt: Instant)
}