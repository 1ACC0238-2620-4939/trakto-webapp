package pe.trako.traktoroute.trip.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TripResponseDto(
    val tripId: String,
    val driverId: String,
    val vehicleId: String,

    val originAddress: String,
    val originLatitude: Double,
    val originLongitude: Double,

    val destinationAddress: String,
    val destinationLatitude: Double,
    val destinationLongitude: Double,

    val status: String,

    // Instant llega como texto ISO: "2026-09-24T18:00:00Z"
    val scheduledAt: String,
    val startedAt: String? = null,
    val completedAt: String? = null,
    val cancelledAt: String? = null,

    val distanceKm: Double,
    val durationMinutes: Int,
    val routeReference: String,
    val calculatedAt: String
)