package pe.trako.traktoroute.tracking.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TrackingDetail(val tripId: String) : NavKey