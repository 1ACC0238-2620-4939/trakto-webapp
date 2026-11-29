package pe.trako.traktoroute.tracking.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import pe.trako.traktoroute.core.network.safeCall
import pe.trako.traktoroute.core.network.toUserMessage
import pe.trako.traktoroute.tracking.domain.model.StopReason
import pe.trako.traktoroute.tracking.domain.repositories.TrackingRepository
import pe.trako.traktoroute.tracking.domain.services.LocationProvider
import pe.trako.traktoroute.tracking.presentation.state.TrackingDetailUiState
import retrofit2.HttpException
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class TrackingDetailViewModel @Inject constructor(
    private val trackingRepository: TrackingRepository,
    private val locationProvider: LocationProvider,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(TrackingDetailUiState())
    val state: StateFlow<TrackingDetailUiState> = _state.asStateFlow()

    private var tripId: String? = null

    fun load(tripId: String) {
        this.tripId = tripId
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { trackingRepository.getByTripId(tripId) }
                .onSuccess { tracking ->
                    _state.update { it.copy(isLoading = false, tracking = tracking) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toTrackingMessage()) }
                }
        }
    }

    // Recarga silenciosa (botón Actualizar): sin spinner y sin borrar lo que se ve
    fun refresh() {
        val id = tripId ?: return
        val current = _state.value
        if (current.isLoading || current.tracking == null) return

        viewModelScope.launch {
            safeCall { trackingRepository.getByTripId(id) }
                .onSuccess { tracking -> _state.update { it.copy(tracking = tracking) } }
            // Si falla, nos quedamos con los datos que ya había
        }
    }

    // Auto-refresco: solo tiene sentido mientras el tracking sigue activo
    fun autoRefresh() {
        if (_state.value.tracking?.isActive == true) refresh()
    }

    fun registerCurrentPosition() {
        val tracking = _state.value.tracking ?: return

        viewModelScope.launch {
            _state.update { it.copy(isSendingPosition = true, actionError = null, message = null) }

            val location = safeCall { locationProvider.getCurrentLocation() }.getOrNull()
            if (location == null) {
                _state.update {
                    it.copy(
                        isSendingPosition = false,
                        actionError = "No se pudo obtener la ubicación. Revisa que esté activada " +
                                "(en el emulador: Extended Controls → Location → Set location)."
                    )
                }
                return@launch
            }

            // Responde 204: registramos y recargamos para ver paradas nuevas
            safeCall {
                trackingRepository.registerPosition(tracking.trackingId, location, Instant.now())
                trackingRepository.getByTripId(tracking.tripId)
            }
                .onSuccess { updated ->
                    _state.update {
                        it.copy(isSendingPosition = false, tracking = updated, message = "Posición registrada")
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isSendingPosition = false, actionError = e.toUserMessage(json)) }
                }
        }
    }

    fun onLocationPermissionDenied() {
        _state.update {
            it.copy(actionError = "Se necesita el permiso de ubicación para registrar la posición.", message = null)
        }
    }

    fun changeStopReason(stopId: String, reason: StopReason) {
        val tracking = _state.value.tracking ?: return

        viewModelScope.launch {
            _state.update { it.copy(isUpdatingStop = true, actionError = null, message = null) }

            safeCall {
                trackingRepository.changeStopReason(tracking.trackingId, stopId, reason)
                trackingRepository.getByTripId(tracking.tripId)
            }
                .onSuccess { updated ->
                    _state.update {
                        it.copy(isUpdatingStop = false, tracking = updated, message = "Motivo actualizado")
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isUpdatingStop = false, actionError = e.toUserMessage(json)) }
                }
        }
    }

    // 404 = el trip nunca se inició, así que no tiene tracking
    private fun Throwable.toTrackingMessage(): String =
        if (this is HttpException && code() == 404)
            "Este viaje aún no tiene seguimiento. Se crea al iniciar el viaje."
        else toUserMessage(json)
}