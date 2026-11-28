package pe.trako.traktoroute.fleet.presentation.viewmodels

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
import pe.trako.traktoroute.fleet.presentation.state.DriverFormUiState
import pe.trako.traktoroute.profiles.domain.model.Profile
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class DriverFormViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val profileRepository: ProfileRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(DriverFormUiState())
    val state: StateFlow<DriverFormUiState> = _state.asStateFlow()

    init {
        loadProfiles()
    }

    fun loadProfiles() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingProfiles = true, loadError = null) }

            safeCall {
                coroutineScope {
                    val profiles = async { profileRepository.getAll() }
                    val drivers = async { driverRepository.getAll() }
                    // Solo mostramos perfiles que todavía no tienen conductor
                    val usedProfileIds = drivers.await().map { it.profileId }.toSet()
                    profiles.await().filter { it.profileId !in usedProfileIds }
                }
            }
                .onSuccess { available ->
                    _state.update { it.copy(isLoadingProfiles = false, availableProfiles = available) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoadingProfiles = false, loadError = e.toUserMessage(json)) }
                }
        }
    }

    fun onProfileSelected(profile: Profile) {
        _state.update { it.copy(selectedProfile = profile, error = null) }
    }

    fun onLicenseChange(value: String) {
        _state.update { it.copy(licenseNumber = value.uppercase(), error = null) }
    }

    fun save() {
        val current = _state.value
        val profile = current.selectedProfile
        if (!current.canSave || profile == null) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            // El formato de la licencia lo valida el backend
            safeCall { driverRepository.create(profile.profileId, current.licenseNumber.trim()) }
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, error = e.toUserMessage(json)) }
                }
        }
    }
}