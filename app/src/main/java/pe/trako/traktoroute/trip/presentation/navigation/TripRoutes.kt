package pe.trako.traktoroute.trip.presentation.navigation
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

@Serializable
data object TripList : NavKey

@Serializable
data object TripForm : NavKey

@Serializable
data class TripDetail(val tripId: String) : NavKey