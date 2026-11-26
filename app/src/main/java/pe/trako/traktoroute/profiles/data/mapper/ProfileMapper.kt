package pe.trako.traktoroute.profiles.data.mapper

import pe.trako.traktoroute.profiles.data.remote.dto.response.ProfileResponseDto
import pe.trako.traktoroute.profiles.domain.model.Profile

fun ProfileResponseDto.toDomain(): Profile = Profile(
    profileId = profileId,
    givenNames = givenNames,
    paternalSurname = paternalSurname,
    maternalSurname = maternalSurname
)