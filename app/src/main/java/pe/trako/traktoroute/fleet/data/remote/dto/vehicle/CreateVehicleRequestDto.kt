package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class CreateVehicleRequestDto(
    val plateNumber: String,
    val capacity: Double
)