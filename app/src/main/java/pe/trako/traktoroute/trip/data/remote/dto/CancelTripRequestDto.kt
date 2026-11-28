package pe.trako.traktoroute.trip.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CancelTripRequestDto(
    val cancelledAt: String
)