package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class VehicleResponseDto(
    val vehicleId: String,
    val plateNumber: String,
    val capacity: Double,
    val status: String
)