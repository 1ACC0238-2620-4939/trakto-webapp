package pe.trako.traktoroute.tracking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterPositionRequestDto(
    val latitude: Double,
    val longitude: Double,
    val recordedAt: String
)