package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class ChangeVehiclePlateNumberRequestDto(
    val plateNumber: String
)