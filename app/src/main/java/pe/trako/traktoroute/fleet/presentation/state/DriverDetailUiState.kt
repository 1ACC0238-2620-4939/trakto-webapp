package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.profiles.domain.model.Profile

data class DriverDetailUiState(
    val isLoading: Boolean = false,
    val driver: Driver? = null,
    val profile: Profile? = null,     // puede ser null si falla la carga del perfil
    val licenseInput: String = "",
    val isUpdating: Boolean = false,
    val error: String? = null,        // error al cargar
    val actionError: String? = null,  // error al cambiar licencia o estado
)