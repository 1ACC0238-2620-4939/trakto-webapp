package pe.trako.traktoroute.profiles.data.remote

import pe.trako.traktoroute.profiles.data.remote.dto.response.ProfileResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ProfileApi {

    @GET("api/v1/profiles")
    suspend fun getAll(): List<ProfileResponseDto>

    @GET("api/v1/profiles/{profileId}")
    suspend fun getById(@Path("profileId") profileId: String): ProfileResponseDto
}