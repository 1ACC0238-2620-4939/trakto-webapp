package pe.trako.traktoroute.tracking.domain.model

import java.time.Instant

data class TrackingStop(
    val stopId: String,
    val location: GeoLocation,
    val startedAt: Instant,
    val endedAt: Instant?,
    val reason: StopReason
) {
    // Parada en curso: el vehículo sigue detenido
    val isOpen: Boolean
        get() = endedAt == null
}