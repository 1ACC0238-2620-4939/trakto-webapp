package pe.trako.traktoroute.features.operations.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.math.BigDecimal

internal interface OperationsApi {
    @GET("api/v1/trips/metrics")
    suspend fun getMetrics(): TripMetricsDto

    @GET("api/v1/trips/{tripId}/progress")
    suspend fun getTripProgress(@Path("tripId") tripId: String): TripProgressDto

    @GET("api/v1/trips/{tripId}/events")
    suspend fun getTripEvents(@Path("tripId") tripId: String): List<TripEventDto>

    @GET("api/v1/incidents")
    suspend fun listIncidents(@Query("tripId") tripId: String? = null): List<IncidentDto>

    @POST("api/v1/incidents")
    suspend fun createIncident(@Body body: CreateIncidentRequest): IncidentDto

    @PATCH("api/v1/incidents/{incidentId}/status")
    suspend fun updateIncidentStatus(
        @Path("incidentId") incidentId: String,
        @Body body: UpdateIncidentStatusRequest
    ): IncidentDto

    @GET("api/v1/routes/geocode")
    suspend fun geocode(@Query("query") query: String): List<GeocodePlaceDto>
}

internal data class TripMetricsDto(
    val totalTrips: Long,
    val scheduled: Long,
    val inProgress: Long,
    val completed: Long,
    val cancelled: Long,
    val totalDistanceKm: BigDecimal?,
    val completionRatePercent: Double,
    val openIncidents: Long
)

internal data class TripProgressDto(
    val tripId: String?,
    val trackingId: String?,
    val status: String?,
    val progressPercentage: Int,
    val clientOrganizationName: String?,
    val originAddress: String?,
    val originLatitude: Double?,
    val originLongitude: Double?,
    val destinationAddress: String?,
    val destinationLatitude: Double?,
    val destinationLongitude: Double?,
    val distanceKm: BigDecimal?,
    val durationMinutes: Int?,
    @com.google.gson.annotations.SerializedName(value = "encodedPolyline", alternate = ["routeReference"])
    val routeReference: String?,
    val lastLatitude: Double?,
    val lastLongitude: Double?,
    val lastReportedAt: String?,
    val stopsCount: Int,
    val incidentsCount: Int
)

internal data class TripEventDto(
    val category: String?,
    val code: String?,
    val title: String?,
    val detail: String?,
    val occurredAt: String?
)

internal data class IncidentDto(
    val incidentId: String,
    val tripId: String,
    val type: String,
    val status: String,
    val title: String,
    val description: String,
    val latitude: Double?,
    val longitude: Double?,
    val reportedAt: String?,
    val resolvedAt: String?
)

internal data class CreateIncidentRequest(
    val tripId: String,
    val type: String,
    val title: String,
    val description: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)

internal data class UpdateIncidentStatusRequest(val status: String)

internal data class GeocodePlaceDto(
    val displayName: String,
    val latitude: Double,
    val longitude: Double
)
