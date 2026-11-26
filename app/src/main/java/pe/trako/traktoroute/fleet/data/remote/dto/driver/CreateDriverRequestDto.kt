package pe.trako.traktoroute.fleet.data.remote.dto.driver

import kotlinx.serialization.Serializable

@Serializable
data class CreateDriverRequestDto(
    val profileId: String,
    val licenseNumber: String
)