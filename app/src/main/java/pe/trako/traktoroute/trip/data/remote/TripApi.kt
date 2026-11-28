package pe.trako.traktoroute.trip.data.remote

import pe.trako.traktoroute.trip.data.remote.dto.CancelTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.CompleteTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.CreateTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.CreateTripResponseDto
import pe.trako.traktoroute.trip.data.remote.dto.StartTripRequestDto
import pe.trako.traktoroute.trip.data.remote.dto.TripResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface TripApi {

    @GET("api/v1/trips")
    suspend fun getAll(): List<TripResponseDto>

    @GET("api/v1/trips/{tripId}")
    suspend fun getById(@Path("tripId") tripId: String): TripResponseDto

    @GET("api/v1/trips/status/{status}")
    suspend fun getByStatus(@Path("status") status: String): List<TripResponseDto>

    @POST("api/v1/trips")
    suspend fun create(@Body body: CreateTripRequestDto): CreateTripResponseDto

    // Estos tres responden 204 sin body: usamos Response<Unit> para no depender del body
    @PATCH("api/v1/trips/{tripId}/start")
    suspend fun start(@Path("tripId") tripId: String,
                      @Body body: StartTripRequestDto): Response<Unit>

    @PATCH("api/v1/trips/{tripId}/complete")
    suspend fun complete(@Path("tripId") tripId: String,
                         @Body body: CompleteTripRequestDto): Response<Unit>

    @PATCH("api/v1/trips/{tripId}/cancel")
    suspend fun cancel(@Path("tripId") tripId: String,
                       @Body body: CancelTripRequestDto): Response<Unit>
}