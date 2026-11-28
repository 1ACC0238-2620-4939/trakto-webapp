package pe.trako.traktoroute.trip.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateTripRequestDto(
    val driverId: String,
    val vehicleId: String,
    val originAddress: String,
    val originLatitude: Double,
    val originLongitude: Double,
    val destinationAddress: String,
    val destinationLatitude: Double,
    val destinationLongitude: Double,
    val scheduledAt: String
    // calculatedAt no se manda: el backend no lo usa, lo calcula routes
)