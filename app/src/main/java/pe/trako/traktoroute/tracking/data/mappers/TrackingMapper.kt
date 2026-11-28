package pe.trako.traktoroute.tracking.data.mappers

import pe.trako.traktoroute.tracking.data.remote.dto.TrackingResponseDto
import pe.trako.traktoroute.tracking.data.remote.dto.TrackingStopResponseDto
import pe.trako.traktoroute.tracking.domain.model.GeoLocation
import pe.trako.traktoroute.tracking.domain.model.PositionReport
import pe.trako.traktoroute.tracking.domain.model.StationaryPeriod
import pe.trako.traktoroute.tracking.domain.model.StopReason
import pe.trako.traktoroute.tracking.domain.model.Tracking
import pe.trako.traktoroute.tracking.domain.model.TrackingStatus
import pe.trako.traktoroute.tracking.domain.model.TrackingStop
import java.time.Instant

fun TrackingResponseDto.toDomain(): Tracking = Tracking(
    trackingId = trackingId,
    tripId = tripReferenceId,
    status = TrackingStatus.valueOf(status),
    lastPosition = toLastPosition(),
    stationaryPeriod = toStationaryPeriod(),
    stops = stops.map { it.toDomain() }
)

fun TrackingStopResponseDto.toDomain(): TrackingStop = TrackingStop(
    stopId = stopId,
    location = GeoLocation(latitude, longitude),
    startedAt = Instant.parse(startedAt),
    endedAt = endedAt?.let(Instant::parse),
    reason = reason.toStopReason()
)

// Solo hay posición si vienen los tres campos
private fun TrackingResponseDto.toLastPosition(): PositionReport? {
    val lat = lastLatitude ?: return null
    val lng = lastLongitude ?: return null
    val at = lastPositionRecordedAt ?: return null
    return PositionReport(GeoLocation(lat, lng), Instant.parse(at))
}

private fun TrackingResponseDto.toStationaryPeriod(): StationaryPeriod? {
    val lat = stationaryLatitude ?: return null
    val lng = stationaryLongitude ?: return null
    val since = stationarySince ?: return null
    return StationaryPeriod(GeoLocation(lat, lng), Instant.parse(since))
}

// Si el backend agrega un motivo nuevo, no crashea: cae en UNKNOWN
private fun String.toStopReason(): StopReason =
    StopReason.entries.firstOrNull { it.name == this } ?: StopReason.UNKNOWN