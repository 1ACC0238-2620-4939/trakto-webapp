package pe.trako.traktoroute.fleet.presentation.viewmodels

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
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.fleet.presentation.state.VehicleListUiState
import javax.inject.Inject

@HiltViewModel
class VehicleListViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleListUiState())
    val state: StateFlow<VehicleListUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { vehicleRepository.getAll() }
                .onSuccess { vehicles ->
                    _state.update { it.copy(isLoading = false, vehicles = vehicles) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }
}