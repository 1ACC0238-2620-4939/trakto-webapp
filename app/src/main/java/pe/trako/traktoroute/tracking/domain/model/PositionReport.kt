package pe.trako.traktoroute.tracking.domain.model

import java.time.Instant

data class PositionReport(
    val location: GeoLocation,
    val recordedAt: Instant
)