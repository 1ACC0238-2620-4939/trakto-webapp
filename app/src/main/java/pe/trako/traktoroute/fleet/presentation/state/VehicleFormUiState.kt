package pe.trako.traktoroute.fleet.presentation.state

data class VehicleFormUiState(
    val plateNumber: String = "",
    val capacity: String = "",      // texto del campo; se convierte a Double al guardar
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
) {
    // Acepta "1500.50" y "1500,50"
    val capacityValue: Double?
        get() = capacity.replace(',', '.').toDoubleOrNull()

    val canSave: Boolean
        get() = plateNumber.isNotBlank() && capacityValue != null && !isSaving
}