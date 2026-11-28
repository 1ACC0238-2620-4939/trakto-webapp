package pe.trako.traktoroute.trip.presentation.state

import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.model.TripStatus

data class TripListUiState(
    val isLoading: Boolean = false,
    val trips: List<Trip> = emptyList(),
    val selectedStatus: TripStatus? = null,   // null = "Todos"
    val error: String? = null,
)