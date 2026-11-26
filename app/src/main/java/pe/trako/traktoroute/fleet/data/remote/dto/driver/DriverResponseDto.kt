package pe.trako.traktoroute.fleet.data.remote.dto.driver

import kotlinx.serialization.Serializable

@Serializable
data class DriverResponseDto(
    val driverId: String,
    val profileId: String,
    val licenseNumber: String,
    val status: String
)