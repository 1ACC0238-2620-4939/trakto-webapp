package pe.trako.traktoroute.tracking.data.repositories

import pe.trako.traktoroute.core.network.orThrow
import pe.trako.traktoroute.tracking.data.mappers.toDomain
import pe.trako.traktoroute.tracking.data.remote.TrackingApi
import pe.trako.traktoroute.tracking.data.remote.dto.ChangeStopReasonRequestDto
import pe.trako.traktoroute.tracking.data.remote.dto.RegisterPositionRequestDto
import pe.trako.traktoroute.tracking.domain.model.GeoLocation
import pe.trako.traktoroute.tracking.domain.model.StopReason
import pe.trako.traktoroute.tracking.domain.model.Tracking
import pe.trako.traktoroute.tracking.domain.repositories.TrackingRepository
import java.time.Instant
import javax.inject.Inject

class TrackingRepositoryImpl
@Inject constructor(private val trackingApi: TrackingApi) : TrackingRepository {

    override suspend fun getByTripId(tripId: String): Tracking =
        trackingApi.getByTripId(tripId).toDomain()

    override suspend fun registerPosition(
        trackingId: String,
        location: GeoLocation,
        recordedAt: Instant
    ) = trackingApi.registerPosition(
        trackingId,
        RegisterPositionRequestDto(
            latitude = location.latitude,
            longitude = location.longitude,
            recordedAt = recordedAt.toString()
        )
    ).orThrow()

    override suspend fun changeStopReason(
        trackingId: String,
        stopId: String,
        reason: StopReason
    ) = trackingApi.changeStopReason(
        trackingId,
        stopId,
        ChangeStopReasonRequestDto(reason.name)
    ).orThrow()
}