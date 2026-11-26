package pe.trako.traktoroute.profiles.domain.repositories

import pe.trako.traktoroute.profiles.domain.model.Profile

interface ProfileRepository {
    suspend fun getAll(): List<Profile>
    suspend fun getById(profileId: String): Profile
}