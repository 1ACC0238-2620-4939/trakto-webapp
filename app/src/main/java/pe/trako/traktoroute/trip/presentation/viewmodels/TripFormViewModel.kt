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
import pe.trako.traktoroute.fleet.domain.model.DriverStatus
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import pe.trako.traktoroute.trip.domain.repositories.TripRepository
import pe.trako.traktoroute.trip.presentation.state.DriverOption
import pe.trako.traktoroute.trip.presentation.state.TripFormUiState
import pe.trako.traktoroute.trip.presentation.state.VehicleOption
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class TripFormViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val driverRepository: DriverRepository,
    private val vehicleRepository: VehicleRepository,
    private val profileRepository: ProfileRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(TripFormUiState())
    val state: StateFlow<TripFormUiState> = _state.asStateFlow()

    init {
        loadOptions()
    }

    // Solo conductores y vehículos ACTIVOS: el backend rechaza los inactivos
    fun loadOptions() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingOptions = true, loadError = null) }

            safeCall {
                coroutineScope {
                    val drivers = async { driverRepository.getByStatus(DriverStatus.ACTIVE) }
                    val vehicles = async { vehicleRepository.getByStatus(VehicleStatus.ACTIVE) }
                    val profiles = async { profileRepository.getAll() }

                    val names = profiles.await().associate { it.profileId to it.fullName }

                    val driverOptions = drivers.await().map { d ->
                        val name = names[d.profileId]
                        DriverOption(
                            driverId = d.driverId,
                            label = if (name != null) "$name · ${d.licenseNumber}" else d.licenseNumber
                        )
                    }
                    val vehicleOptions = vehicles.await().map { v ->
                        VehicleOption(
                            vehicleId = v.vehicleId,
                            label = "${v.plateNumber} · Capacidad ${v.capacity}"
                        )
                    }
                    driverOptions to vehicleOptions
                }
            }
                .onSuccess { (drivers, vehicles) ->
                    _state.update {
                        it.copy(isLoadingOptions = false, drivers = drivers, vehicles = vehicles)
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoadingOptions = false, loadError = e.toUserMessage(json)) }
                }
        }
    }

    fun onDriverSelected(option: DriverOption) =
        _state.update { it.copy(selectedDriver = option, error = null) }

    fun onVehicleSelected(option: VehicleOption) =
        _state.update { it.copy(selectedVehicle = option, error = null) }

    fun onOriginAddressChange(value: String) =
        _state.update { it.copy(originAddress = value, error = null) }

    fun onOriginCoordinatesChange(value: String) =
        _state.update { it.copy(originCoordinates = value, error = null) }

    fun onDestinationAddressChange(value: String) =
        _state.update { it.copy(destinationAddress = value, error = null) }

    fun onDestinationCoordinatesChange(value: String) =
        _state.update { it.copy(destinationCoordinates = value, error = null) }

    fun onDateSelected(date: LocalDate) =
        _state.update { it.copy(scheduledDate = date, error = null) }

    fun onTimeSelected(time: LocalTime) =
        _state.update { it.copy(scheduledTime = time, error = null) }

    fun save() {
        val current = _state.value
        val driver = current.selectedDriver
        val vehicle = current.selectedVehicle
        val origin = current.origin
        val destination = current.destination
        val scheduledAt = current.scheduledAt
        if (!current.canSave || driver == null || vehicle == null ||
            origin == null || destination == null || scheduledAt == null) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            // El backend calcula la ruta con Google: si falla routes, llega el error aquí
            safeCall {
                tripRepository.create(
                    driverId = driver.driverId,
                    vehicleId = vehicle.vehicleId,
                    origin = origin,
                    destination = destination,
                    scheduledAt = scheduledAt
                )
            }
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, error = e.toUserMessage(json)) }
                }
        }
    }
}