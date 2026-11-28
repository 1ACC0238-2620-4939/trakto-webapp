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
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import pe.trako.traktoroute.fleet.presentation.state.DriverDetailUiState
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class DriverDetailViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val profileRepository: ProfileRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(DriverDetailUiState())
    val state: StateFlow<DriverDetailUiState> = _state.asStateFlow()

    fun load(driverId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { driverRepository.getById(driverId) }
                .onSuccess { driver ->
                    // Si falla el perfil, igual mostramos el conductor (sin nombre)
                    val profile = safeCall { profileRepository.getById(driver.profileId) }.getOrNull()
                    _state.update { it.copy(profile = profile) }
                    showDriver(driver)
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }

    fun onLicenseChange(value: String) {
        _state.update { it.copy(licenseInput = value.uppercase(), actionError = null) }
    }

    fun saveLicense() {
        val driver = _state.value.driver ?: return
        val license = _state.value.licenseInput.trim()
        runAction { driverRepository.changeLicenseNumber(driver.driverId, license) }
    }

    fun toggleStatus() {
        val driver = _state.value.driver ?: return
        runAction {
            if (driver.isActive) driverRepository.deactivate(driver.driverId)
            else driverRepository.activate(driver.driverId)
        }
    }

    // El backend devuelve el driver actualizado en cada acción: lo usamos directo
    private fun runAction(action: suspend () -> Driver) {
        viewModelScope.launch {
            _state.update { it.copy(isUpdating = true, actionError = null) }

            safeCall { action() }
                .onSuccess { driver -> showDriver(driver) }
                .onFailure { e ->
                    _state.update { it.copy(isUpdating = false, actionError = e.toUserMessage(json)) }
                }
        }
    }

    // Pone el driver en pantalla y rellena el campo con su licencia actual
    private fun showDriver(driver: Driver) {
        _state.update {
            it.copy(
                isLoading = false,
                isUpdating = false,
                driver = driver,
                licenseInput = driver.licenseNumber
            )
        }
    }
}