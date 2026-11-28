package pe.trako.traktoroute.trip.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import pe.trako.traktoroute.core.network.safeCall
import pe.trako.traktoroute.core.network.toUserMessage
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.repositories.TripRepository
import pe.trako.traktoroute.trip.presentation.state.TripDetailUiState
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class TripDetailViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val driverRepository: DriverRepository,
    private val vehicleRepository: VehicleRepository,
    private val profileRepository: ProfileRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(TripDetailUiState())
    val state: StateFlow<TripDetailUiState> = _state.asStateFlow()

    fun load(tripId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { tripRepository.getById(tripId) }
                .onSuccess { trip ->
                    _state.update { it.copy(isLoading = false, trip = trip) }
                    loadAssignment(trip)
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }

    fun start() = runAction { trip -> tripRepository.start(trip.tripId, Instant.now()) }

    fun complete() = runAction { trip -> tripRepository.complete(trip.tripId, Instant.now()) }

    fun cancel() = runAction { trip -> tripRepository.cancel(trip.tripId, Instant.now()) }

    // Estas acciones responden 204 sin body: después de cada una recargamos el trip
    private fun runAction(action: suspend (Trip) -> Unit) {
        val trip = _state.value.trip ?: return

        viewModelScope.launch {
            _state.update { it.copy(isUpdating = true, actionError = null) }

            safeCall {
                action(trip)
                tripRepository.getById(trip.tripId)
            }
                .onSuccess { updated ->
                    _state.update { it.copy(isUpdating = false, trip = updated) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isUpdating = false, actionError = e.toUserMessage(json)) }
                }
        }
    }

    // Nombre del conductor y placa: si fallan, la pantalla igual muestra el trip
    private suspend fun loadAssignment(trip: Trip) = coroutineScope {
        val driverName = async {
            safeCall {
                val driver = driverRepository.getById(trip.driverId)
                profileRepository.getById(driver.profileId).fullName
            }.getOrNull()
        }
        val plate = async {
            safeCall { vehicleRepository.getById(trip.vehicleId).plateNumber }.getOrNull()
        }
        _state.update { it.copy(driverName = driverName.await(), vehiclePlate = plate.await()) }
    }
}