package pe.trako.traktoroute.features.auth.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

internal interface IamApi {
    @POST("api/v1/iam/sign-in")
    suspend fun signIn(@Body body: SignInRequest): AuthTokenResponse

    @POST("api/v1/iam/sign-up")
    suspend fun signUp(@Body body: SignUpRequest): AuthTokenResponse

    @GET("api/v1/iam/terms/current?language=es_419")
    suspend fun currentTerms(): TermsDto

    @GET("api/v1/iam/terms/accepted")
    suspend fun acceptedTerms(): retrofit2.Response<AcceptedTermsDto>

    @POST("api/v1/iam/demo-pin")
    suspend fun demoPin(@Body body: DemoPinRequest): AuthTokenResponse

    @GET("api/v1/iam/organizations/clients")
    suspend fun listClientOrganizations(): List<ClientOrganizationDto>

    @POST("api/v1/iam/register-driver")
    suspend fun registerDriverAtomic(@Body body: RegisterDriverAtomicRequest): RegisteredDriverAtomicResponse

    @GET("api/v1/profiles/me")
    suspend fun getMyProfile(): MyProfileDto

    @PATCH("api/v1/profiles/me")
    suspend fun updateMyProfile(@Body body: UpdateMyProfileRequest): MyProfileDto
}

internal data class SignInRequest(val email: String, val password: String)

internal data class SignUpRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val role: String = "OPERATOR",
    val organizationName: String? = null,
    val acceptTerms: Boolean = false,
    val termsVersion: String? = null,
    val termsLanguage: String? = null
)

internal data class TermsDto(val version: String, val language: String, val text: String)
internal data class AcceptedTermsDto(val version: String, val language: String, val text: String, val acceptedAt: String)

internal data class DemoPinRequest(val pin: String)

internal data class AuthTokenResponse(
    val userId: String?,
    val email: String?,
    val fullName: String?,
    val role: String?,
    val organizationId: String?,
    val organizationName: String?,
    val token: String?
)

internal data class ClientOrganizationDto(
    val organizationId: String,
    val organizationName: String,
    val contactName: String?,
    val contactEmail: String?
)

internal data class RegisterDriverAtomicRequest(
    val givenNames: String,
    val paternalSurname: String,
    val maternalSurname: String,
    val licenseNumber: String
)

internal data class RegisteredDriverAtomicResponse(
    val driverId: String?,
    val profileId: String?,
    val fullName: String?,
    val licenseNumber: String?,
    val status: String?
)

internal data class MyProfileDto(
    val profileId: String?,
    val givenNames: String?,
    val paternalSurname: String?,
    val maternalSurname: String?
)

internal data class UpdateMyProfileRequest(
    val givenNames: String,
    val paternalSurname: String,
    val maternalSurname: String
)
