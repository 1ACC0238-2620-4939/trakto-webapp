package pe.trako.traktoroute.tracking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChangeStopReasonRequestDto(
    val reason: String      // nombre del enum: "REST", "TRAFFIC", ...
)