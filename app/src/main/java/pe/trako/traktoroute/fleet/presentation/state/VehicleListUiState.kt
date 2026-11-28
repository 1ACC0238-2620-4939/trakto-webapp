package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.fleet.domain.model.Vehicle

data class VehicleListUiState(
    val isLoading: Boolean = false,
    val vehicles: List<Vehicle> = emptyList(),
    val error: String? = null,
)