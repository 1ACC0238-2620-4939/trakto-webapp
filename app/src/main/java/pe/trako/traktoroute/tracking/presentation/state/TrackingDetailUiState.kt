package pe.trako.traktoroute.tracking.presentation.state

import pe.trako.traktoroute.tracking.domain.model.Tracking

data class TrackingDetailUiState(
    val isLoading: Boolean = false,
    val tracking: Tracking? = null,
    val isSendingPosition: Boolean = false,
    val isUpdatingStop: Boolean = false,
    val error: String? = null,         // error al cargar
    val actionError: String? = null,   // error al registrar posición o cambiar motivo
    val message: String? = null,       // confirmación, ej. "Posición registrada"
)