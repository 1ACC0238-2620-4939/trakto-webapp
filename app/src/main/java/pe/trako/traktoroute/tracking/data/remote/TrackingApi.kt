package pe.trako.traktoroute.tracking.data.remote

import pe.trako.traktoroute.tracking.data.remote.dto.ChangeStopReasonRequestDto
import pe.trako.traktoroute.tracking.data.remote.dto.RegisterPositionRequestDto
import pe.trako.traktoroute.tracking.data.remote.dto.TrackingResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface TrackingApi {

    // 404 con { "message": ... } si el trip aún no se inició
    @GET("api/v1/trackings/trips/{tripId}")
    suspend fun getByTripId(@Path("tripId") tripId: String): TrackingResponseDto

    // Los dos responden 204 sin body
    @POST("api/v1/trackings/{trackingId}/positions")
    suspend fun registerPosition(@Path("trackingId") trackingId: String,
                                 @Body body: RegisterPositionRequestDto): Response<Unit>

    @PATCH("api/v1/trackings/{trackingId}/stops/{stopId}/reason")
    suspend fun changeStopReason(@Path("trackingId") trackingId: String,
                                 @Path("stopId") stopId: String,
                                 @Body body: ChangeStopReasonRequestDto): Response<Unit>
}