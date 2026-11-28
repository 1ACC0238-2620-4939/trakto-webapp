package pe.trako.traktoroute.tracking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TrackingResponseDto(
    val trackingId: String,
    val tripReferenceId: String,
    val status: String,

    // Última posición: los tres vienen null si aún no hay reportes GPS
    val lastLatitude: Double? = null,
    val lastLongitude: Double? = null,
    val lastPositionRecordedAt: String? = null,

    // Período detenido: los tres vienen null si el vehículo se mueve
    val stationaryLatitude: Double? = null,
    val stationaryLongitude: Double? = null,
    val stationarySince: String? = null,

    val stops: List<TrackingStopResponseDto> = emptyList()
)