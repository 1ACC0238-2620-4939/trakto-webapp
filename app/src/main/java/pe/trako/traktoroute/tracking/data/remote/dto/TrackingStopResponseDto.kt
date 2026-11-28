package pe.trako.traktoroute.tracking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class TrackingStopResponseDto(
    val stopId: String,
    val latitude: Double,
    val longitude: Double,
    val startedAt: String,             // ISO: "2026-10-03T13:50:00Z"
    val endedAt: String? = null,       // null = parada en curso
    val reason: String
)