package pe.trako.traktoroute.trip.presentation.viewmodels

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
import pe.trako.traktoroute.trip.domain.model.TripStatus
import pe.trako.traktoroute.trip.domain.repositories.TripRepository
import pe.trako.traktoroute.trip.presentation.state.TripListUiState
import javax.inject.Inject

@HiltViewModel
class TripListViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(TripListUiState())
    val state: StateFlow<TripListUiState> = _state.asStateFlow()

    // Recarga respetando el filtro actual
    fun load() = fetch(_state.value.selectedStatus)

    fun onStatusSelected(status: TripStatus?) {
        _state.update { it.copy(selectedStatus = status) }
        fetch(status)
    }

    private fun fetch(status: TripStatus?) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall {
                val trips = if (status == null) tripRepository.getAll()
                else tripRepository.getByStatus(status)
                trips.sortedByDescending { it.schedule.scheduledAt } // más recientes primero
            }
                .onSuccess { trips ->
                    _state.update { it.copy(isLoading = false, trips = trips) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }
}