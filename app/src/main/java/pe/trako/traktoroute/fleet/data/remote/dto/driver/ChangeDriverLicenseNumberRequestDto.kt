package pe.trako.traktoroute.fleet.data.remote.dto.driver

import kotlinx.serialization.Serializable

@Serializable
data class ChangeDriverLicenseNumberRequestDto(
    val licenseNumber: String
)