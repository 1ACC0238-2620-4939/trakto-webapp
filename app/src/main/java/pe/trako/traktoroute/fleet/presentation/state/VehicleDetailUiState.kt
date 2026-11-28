package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.fleet.domain.model.Vehicle

data class VehicleDetailUiState(
    val isLoading: Boolean = false,
    val vehicle: Vehicle? = null,
    val plateInput: String = "",
    val capacityInput: String = "",
    val isUpdating: Boolean = false,
    val error: String? = null,        // error al cargar
    val actionError: String? = null,  // error al cambiar placa, capacidad o estado
) {
    val capacityValue: Double?
        get() = capacityInput.replace(',', '.').toDoubleOrNull()
}