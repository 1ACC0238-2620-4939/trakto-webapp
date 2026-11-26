package pe.trako.traktoroute.profiles.data.repositories

import pe.trako.traktoroute.profiles.data.mapper.toDomain
import pe.trako.traktoroute.profiles.data.remote.ProfileApi
import pe.trako.traktoroute.profiles.domain.model.Profile
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi
) : ProfileRepository {

    override suspend fun getAll(): List<Profile> =
        profileApi.getAll().map { it.toDomain() }

    override suspend fun getById(profileId: String): Profile =
        profileApi.getById(profileId).toDomain()
}