package pe.trako.traktoroute.trip.presentation.state

import pe.trako.traktoroute.trip.domain.model.Trip

data class TripDetailUiState(
    val isLoading: Boolean = false,
    val trip: Trip? = null,
    val driverName: String? = null,    // se cargan aparte; pueden quedar null
    val vehiclePlate: String? = null,
    val isUpdating: Boolean = false,
    val error: String? = null,         // error al cargar
    val actionError: String? = null,   // error al iniciar, completar o cancelar
)