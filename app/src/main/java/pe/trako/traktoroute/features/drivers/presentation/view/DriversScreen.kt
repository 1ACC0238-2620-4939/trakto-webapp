package pe.trako.traktoroute.features.drivers.presentation.view

import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.trako.traktoroute.features.auth.data.IamApi
import pe.trako.traktoroute.features.auth.data.RegisterDriverAtomicRequest
import pe.trako.traktoroute.features.drivers.domain.Driver
import pe.trako.traktoroute.features.drivers.domain.DriverStatus
import pe.trako.traktoroute.features.drivers.presentation.viewmodels.DriversViewModel
import pe.trako.traktoroute.features.profiles.domain.Profile
import pe.trako.traktoroute.shared.data.remote.backendCall
import pe.trako.traktoroute.shared.presentation.view.components.BadgeTone
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.EditorDialog
import pe.trako.traktoroute.shared.presentation.view.components.EmptyState
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.ListPage
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.Picker
import pe.trako.traktoroute.shared.presentation.view.components.RequestFeedback
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import pe.trako.traktoroute.shared.presentation.view.components.StatusBadge

private const val NEW_DRIVER_ATOMIC = "new-driver-atomic"
private const val NEW_DRIVER_PROFILE = "new-driver"

@Composable
internal fun DriversScreen(
    model: DriversViewModel,
    iamApi: IamApi,
    backendAllowed: Boolean,
    openHistory: (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val directory by model.directory.collectAsStateWithLifecycle()
    val state by model.requestState.collectAsStateWithLifecycle()
    var editor by rememberSaveable { mutableStateOf<String?>(null) }
    var atomicBusy by rememberSaveable { mutableStateOf(false) }
    var atomicError by rememberSaveable { mutableStateOf<String?>(null) }
    val editable = backendAllowed && !state.busy && !atomicBusy

    LaunchedEffect(backendAllowed) { if (backendAllowed) model.refresh() }
    LaunchedEffect(state.saved) {
        if (state.saved) {
            editor = null
            model.clearFeedback()
        }
    }

    ListPage("Conductores", "Registra conductores completos desde la aplicación y administra su disponibilidad.") {
        item {
            ButtonPrimaryComponent("Registrar conductor completo", editable) {
                model.clearFeedback()
                atomicError = null
                editor = NEW_DRIVER_ATOMIC
            }
        }
        item {
            OutlinedButton(onClick = model::refresh, enabled = editable) { Text("Actualizar conductores") }
        }
        if (directory.availableProfiles.isNotEmpty()) {
            item {
                TextButton(onClick = { model.clearFeedback(); editor = NEW_DRIVER_PROFILE }, enabled = editable) {
                    Text("Asociar perfil ya existente")
                }
            }
        }
        if (editor == null) item { RequestFeedback(state) }
        if (directory.drivers.isEmpty() && !state.busy) {
            item { EmptyState("Sin conductores", "Registra un conductor directamente con sus datos y licencia.") }
        }
        items(directory.drivers, key = { it.id }) { driver ->
            DriverCard(
                driver = driver,
                name = directory.profiles[driver.profileId]?.fullName,
                editable = editable,
                editLicense = {
                    model.clearFeedback()
                    editor = driver.id
                },
                toggle = { model.toggleActive(driver) },
                openHistory = { openHistory(driver.id, directory.profiles[driver.profileId]?.fullName ?: driver.licenseNumber) }
            )
        }
    }

    if (editor == NEW_DRIVER_ATOMIC) {
        var givenNames by rememberSaveable { mutableStateOf("") }
        var paternalSurname by rememberSaveable { mutableStateOf("") }
        var maternalSurname by rememberSaveable { mutableStateOf("") }
        var license by rememberSaveable { mutableStateOf("") }
        EditorDialog(
            title = "Nuevo conductor",
            state = state.copy(busy = atomicBusy, error = atomicError),
            canSave = backendAllowed && !atomicBusy && givenNames.isNotBlank() && paternalSurname.isNotBlank() &&
                maternalSurname.isNotBlank() && license.isNotBlank(),
            onSave = {
                scope.launch {
                    atomicBusy = true
                    atomicError = null
                    try {
                        backendCall {
                            iamApi.registerDriverAtomic(
                                RegisterDriverAtomicRequest(
                                    givenNames = givenNames.trim(),
                                    paternalSurname = paternalSurname.trim(),
                                    maternalSurname = maternalSurname.trim(),
                                    licenseNumber = license.trim().uppercase()
                                )
                            )
                        }
                        editor = null
                        model.refresh()
                    } catch (e: Exception) {
                        atomicError = e.message ?: "No se pudo registrar el conductor."
                    } finally {
                        atomicBusy = false
                    }
                }
            },
            onClose = { editor = null; atomicError = null }
        ) {
            SecondaryText("Crea el perfil y la ficha de conductor en un solo paso.")
            Field("Nombres", givenNames, enabled = !atomicBusy) { givenNames = it }
            Field("Apellido paterno", paternalSurname, enabled = !atomicBusy) { paternalSurname = it }
            Field("Apellido materno", maternalSurname, enabled = !atomicBusy) { maternalSurname = it }
            Field(
                "Licencia (ej. A44556677)",
                license,
                enabled = !atomicBusy,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Ascii
                )
            ) { license = it }
        }
    }

    editor?.let { target ->
        if (target == NEW_DRIVER_ATOMIC) return@let
        val driver = directory.drivers.find { it.id == target }
        if (target == NEW_DRIVER_PROFILE || driver != null) key(target) {
            var license by rememberSaveable { mutableStateOf(driver?.licenseNumber.orEmpty()) }
            var profileId by rememberSaveable { mutableStateOf<String?>(null) }
            val profile = directory.availableProfiles.find { it.id == profileId }
            EditorDialog(
                title = if (driver == null) "Asociar perfil a conductor" else "Editar licencia",
                state = state,
                canSave = backendAllowed && license.isNotBlank() && (driver != null || profile != null),
                onSave = {
                    if (driver != null) model.updateLicense(driver.id, license)
                    else if (profile != null) model.create(profile.id, license)
                },
                onClose = {
                    editor = null
                    model.clearFeedback()
                }
            ) {
                if (driver == null) {
                    Picker("Selecciona un perfil existente", directory.availableProfiles, profile, Profile::fullName, !state.busy) {
                        profileId = it.id
                    }
                }
                Field(
                    "Licencia (A12345678)",
                    license,
                    enabled = !state.busy,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii
                    )
                ) { license = it }
            }
        }
    }
}

@Composable
private fun DriverCard(
    driver: Driver,
    name: String?,
    editable: Boolean,
    editLicense: () -> Unit,
    toggle: () -> Unit,
    openHistory: () -> Unit
) {
    Panel {
        SectionTitle(name ?: driver.licenseNumber)
        if (name != null) SecondaryText("Licencia ${driver.licenseNumber}")
        when (driver.status) {
            DriverStatus.ACTIVE -> StatusBadge("Activo", BadgeTone.POSITIVE)
            DriverStatus.INACTIVE -> StatusBadge("Inactivo")
            DriverStatus.UNKNOWN -> StatusBadge("Estado desconocido", BadgeTone.WARNING)
        }
        TextButton(onClick = editLicense, enabled = editable) { Text("Editar licencia") }
        OutlinedButton(onClick = openHistory, enabled = editable) { Text("Historial y viajes") }
        if (driver.status != DriverStatus.UNKNOWN) {
            OutlinedButton(onClick = toggle, enabled = editable) {
                Text(if (driver.status == DriverStatus.ACTIVE) "Desactivar" else "Activar")
            }
        }
    }
}
