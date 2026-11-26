package pe.trako.traktoroute.fleet.data.remote

import pe.trako.traktoroute.fleet.data.remote.dto.driver.ChangeDriverLicenseNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.driver.CreateDriverRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.driver.DriverResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface DriverApi {

    @GET("api/v1/drivers")
    suspend fun getAll(): List<DriverResponseDto>

    @GET("api/v1/drivers/{driverId}")
    suspend fun getById(@Path("driverId") driverId: String): DriverResponseDto

    @GET("api/v1/drivers/profile/{profileId}")
    suspend fun getByProfileId(@Path("profileId") profileId: String): DriverResponseDto

    @GET("api/v1/drivers/status/{status}")
    suspend fun getByStatus(@Path("status") status: String): List<DriverResponseDto>

    @POST("api/v1/drivers")
    suspend fun create(@Body body: CreateDriverRequestDto): DriverResponseDto

    @PATCH("api/v1/drivers/{driverId}/license-number")
    suspend fun changeLicenseNumber(@Path("driverId") driverId: String,
                                    @Body body: ChangeDriverLicenseNumberRequestDto): DriverResponseDto

    @PATCH("api/v1/drivers/{driverId}/activate")
    suspend fun activate(@Path("driverId") driverId: String): DriverResponseDto

    @PATCH("api/v1/drivers/{driverId}/deactivate")
    suspend fun deactivate(@Path("driverId") driverId: String): DriverResponseDto
}