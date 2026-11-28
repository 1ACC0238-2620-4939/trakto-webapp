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
import pe.trako.traktoroute.fleet.presentation.state.DriverListUiState
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class DriverListViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val profileRepository: ProfileRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(DriverListUiState())
    val state: StateFlow<DriverListUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            // Pedimos drivers y perfiles en paralelo: el driver solo trae profileId
            safeCall {
                coroutineScope {
                    val drivers = async { driverRepository.getAll() }
                    val profiles = async { profileRepository.getAll() }
                    drivers.await() to profiles.await()
                }
            }
                .onSuccess { (drivers, profiles) ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            drivers = drivers,
                            profileNames = profiles.associate { p -> p.profileId to p.fullName }
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }
}