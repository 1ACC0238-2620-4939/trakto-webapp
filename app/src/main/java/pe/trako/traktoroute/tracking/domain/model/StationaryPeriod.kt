package pe.trako.traktoroute.tracking.domain.model

import java.time.Instant

// Desde cuándo y dónde el vehículo está quieto (aún no es parada confirmada)
data class StationaryPeriod(
    val location: GeoLocation,
    val since: Instant
)