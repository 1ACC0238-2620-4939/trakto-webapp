package pe.trako.traktoroute.tracking.domain.repositories

import pe.trako.traktoroute.tracking.domain.model.GeoLocation
import pe.trako.traktoroute.tracking.domain.model.StopReason
import pe.trako.traktoroute.tracking.domain.model.Tracking
import java.time.Instant

interface TrackingRepository {

    // Queries
    suspend fun getByTripId(tripId: String): Tracking     // ya trae última posición y paradas

    // Commands
    suspend fun registerPosition(trackingId: String, location: GeoLocation, recordedAt: Instant)
    suspend fun changeStopReason(trackingId: String, stopId: String, reason: StopReason)
}