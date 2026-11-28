package pe.trako.traktoroute.trip.domain.model

import java.time.Instant


data class TripSchedule(
    val scheduledAt: Instant,
    val startedAt: Instant?,
    val completedAt: Instant?,
    val cancelledAt: Instant?
)