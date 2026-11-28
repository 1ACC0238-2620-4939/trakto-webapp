package pe.trako.traktoroute.trip.domain.model

import java.time.Instant


data class TripRoutePlan(
    val distanceKm: Double,
    val durationMinutes: Int,
    val encodedPolyline: String,   // en el backend se llama routeReference
    val calculatedAt: Instant
)