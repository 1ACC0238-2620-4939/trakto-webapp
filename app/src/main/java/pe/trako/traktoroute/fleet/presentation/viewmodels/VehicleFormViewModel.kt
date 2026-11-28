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
import pe.trako.traktoroute.fleet.presentation.state.VehicleFormUiState
import javax.inject.Inject

@HiltViewModel
class VehicleFormViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleFormUiState())
    val state: StateFlow<VehicleFormUiState> = _state.asStateFlow()

    fun onPlateChange(value: String) {
        _state.update { it.copy(plateNumber = value.uppercase(), error = null) }
    }

    fun onCapacityChange(value: String) {
        _state.update { it.copy(capacity = value, error = null) }
    }

    fun save() {
        val current = _state.value
        val capacity = current.capacityValue
        if (!current.canSave || capacity == null) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            // El formato de la placa (ABC-123) y la capacidad > 0 las valida el backend
            safeCall { vehicleRepository.create(current.plateNumber.trim(), capacity) }
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, error = e.toUserMessage(json)) }
                }
        }
    }
}