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
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.fleet.presentation.state.VehicleDetailUiState
import javax.inject.Inject

@HiltViewModel
class VehicleDetailViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleDetailUiState())
    val state: StateFlow<VehicleDetailUiState> = _state.asStateFlow()

    fun load(vehicleId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { vehicleRepository.getById(vehicleId) }
                .onSuccess { vehicle -> showVehicle(vehicle) }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }

    fun onPlateChange(value: String) {
        _state.update { it.copy(plateInput = value.uppercase(), actionError = null) }
    }

    fun onCapacityChange(value: String) {
        _state.update { it.copy(capacityInput = value, actionError = null) }
    }

    fun savePlate() {
        val vehicle = _state.value.vehicle ?: return
        val plate = _state.value.plateInput.trim()
        runAction { vehicleRepository.changePlateNumber(vehicle.vehicleId, plate) }
    }

    fun saveCapacity() {
        val vehicle = _state.value.vehicle ?: return
        val capacity = _state.value.capacityValue ?: return
        runAction { vehicleRepository.changeCapacity(vehicle.vehicleId, capacity) }
    }

    fun toggleStatus() {
        val vehicle = _state.value.vehicle ?: return
        runAction {
            if (vehicle.isActive) vehicleRepository.deactivate(vehicle.vehicleId)
            else vehicleRepository.activate(vehicle.vehicleId)
        }
    }

    // El backend devuelve el vehicle actualizado en cada acción: lo usamos directo
    private fun runAction(action: suspend () -> Vehicle) {
        viewModelScope.launch {
            _state.update { it.copy(isUpdating = true, actionError = null) }

            safeCall { action() }
                .onSuccess { vehicle -> showVehicle(vehicle) }
                .onFailure { e ->
                    _state.update { it.copy(isUpdating = false, actionError = e.toUserMessage(json)) }
                }
        }
    }

    // Pone el vehicle en pantalla y rellena los campos con sus valores actuales
    private fun showVehicle(vehicle: Vehicle) {
        _state.update {
            it.copy(
                isLoading = false,
                isUpdating = false,
                vehicle = vehicle,
                plateInput = vehicle.plateNumber,
                capacityInput = vehicle.capacity.toString()
            )
        }
    }
}