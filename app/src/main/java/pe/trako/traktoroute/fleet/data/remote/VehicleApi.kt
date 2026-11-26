package pe.trako.traktoroute.fleet.data.remote

import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehicleCapacityRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehiclePlateNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.CreateVehicleRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.VehicleResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface VehicleApi {

    @GET("api/v1/vehicles")
    suspend fun getAll(): List<VehicleResponseDto>

    @GET("api/v1/vehicles/{vehicleId}")
    suspend fun getById(@Path("vehicleId") vehicleId: String): VehicleResponseDto

    @GET("api/v1/vehicles/status/{status}")
    suspend fun getByStatus(@Path("status") status: String): List<VehicleResponseDto>

    @POST("api/v1/vehicles")
    suspend fun create(@Body body: CreateVehicleRequestDto): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/plate-number")
    suspend fun changePlateNumber(@Path("vehicleId") vehicleId: String,
                                  @Body body: ChangeVehiclePlateNumberRequestDto): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/capacity")
    suspend fun changeCapacity(@Path("vehicleId") vehicleId: String,
                               @Body body: ChangeVehicleCapacityRequestDto): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/activate")
    suspend fun activate(@Path("vehicleId") vehicleId: String): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/deactivate")
    suspend fun deactivate(@Path("vehicleId") vehicleId: String): VehicleResponseDto
}