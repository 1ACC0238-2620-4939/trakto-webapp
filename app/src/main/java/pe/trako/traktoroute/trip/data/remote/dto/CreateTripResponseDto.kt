package pe.trako.traktoroute.trip.data.remote.dto

import kotlinx.serialization.Serializable

// El POST devuelve 201 con { "tripId": "..." }
@Serializable
data class CreateTripResponseDto(
    val tripId: String
)