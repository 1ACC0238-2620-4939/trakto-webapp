package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.profiles.domain.model.Profile

data class DriverFormUiState(
    val isLoadingProfiles: Boolean = false,
    val availableProfiles: List<Profile> = emptyList(), // perfiles que aún no son conductores
    val selectedProfile: Profile? = null,
    val licenseNumber: String = "",
    val isSaving: Boolean = false,
    val loadError: String? = null,   // error al cargar los perfiles
    val error: String? = null,       // error al crear el conductor
    val saved: Boolean = false,
) {
    val canSave: Boolean
        get() = selectedProfile != null && licenseNumber.isNotBlank() && !isSaving
}