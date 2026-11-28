package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.fleet.domain.model.Driver

data class DriverListUiState(
    val isLoading: Boolean = false,
    val drivers: List<Driver> = emptyList(),
    val profileNames: Map<String, String> = emptyMap(), // profileId -> nombre completo
    val error: String? = null,
)