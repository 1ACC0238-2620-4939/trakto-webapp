package pe.trako.traktoroute.profiles.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponseDto(
    val profileId: String,
    val userReferenceId: String,
    val givenNames: String,
    val paternalSurname: String,
    val maternalSurname: String
)