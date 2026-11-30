package pe.trako.traktoroute.features.vehicles.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.features.vehicles.domain.Vehicle
import pe.trako.traktoroute.features.vehicles.domain.VehicleStatus
import pe.trako.traktoroute.features.vehicles.presentation.viewmodels.VehiclesViewModel
import pe.trako.traktoroute.shared.presentation.view.components.BadgeTone
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.EditorDialog
import pe.trako.traktoroute.shared.presentation.view.components.EmptyState
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.ListPage
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.RequestFeedback
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import pe.trako.traktoroute.shared.presentation.view.components.StatusBadge

private enum class VehicleEditor { CREATE, PLATE, CAPACITY }

@Composable
internal fun VehiclesScreen(model: VehiclesViewModel, backendAllowed: Boolean, openHistory: (String, String) -> Unit) {
    val vehicles by model.vehicles.collectAsStateWithLifecycle(initialValue = emptyList())
    val state by model.requestState.collectAsStateWithLifecycle()
    var editor by rememberSaveable { mutableStateOf<VehicleEditor?>(null) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val editable = backendAllowed && !state.busy

    LaunchedEffect(backendAllowed) { if (backendAllowed) model.refresh() }
    LaunchedEffect(state.saved) {
        if (state.saved) {
            editor = null
            model.clearFeedback()
        }
    }

    fun openEditor(mode: VehicleEditor, vehicle: Vehicle? = null) {
        model.clearFeedback()
        selectedId = vehicle?.id
        editor = mode
    }

    ListPage("Camiones", "Administra placas, capacidades y disponibilidad de la flota.") {
        item { ButtonPrimaryComponent("Nuevo camión", editable) { openEditor(VehicleEditor.CREATE) } }
        item {
            OutlinedButton(onClick = model::refresh, enabled = editable) { Text("Actualizar camiones") }
        }
        if (editor == null) item { RequestFeedback(state) }
        if (vehicles.isEmpty() && !state.busy) {
            item { EmptyState("Sin camiones", "Registra un camión para poder asignarlo a un viaje.") }
        }
        items(vehicles, key = { it.id }) { vehicle ->
            VehicleCard(
                vehicle = vehicle,
                editable = editable,
                editPlate = { openEditor(VehicleEditor.PLATE, vehicle) },
                editCapacity = { openEditor(VehicleEditor.CAPACITY, vehicle) },
                toggle = { model.toggleActive(vehicle) },
                delete = { pendingDeleteId = vehicle.id },
                openHistory = { openHistory(vehicle.id, vehicle.displayPlate) }
            )
        }
    }

    pendingDeleteId?.let { idToDelete ->
        val vehicleToDelete = vehicles.find { it.id == idToDelete }
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Eliminar camión") },
            text = { Text("Se eliminará ${vehicleToDelete?.displayPlate ?: "este camión"} si no tiene viajes asociados.") },
            confirmButton = {
                TextButton(enabled = editable, onClick = {
                    pendingDeleteId = null
                    model.delete(idToDelete)
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteId = null }) { Text("Cancelar") } }
        )
    }

    editor?.let { mode ->
        val vehicle = vehicles.find { it.id == selectedId }
        if (mode == VehicleEditor.CREATE || vehicle != null) key(mode, selectedId) {
            var plate by rememberSaveable { mutableStateOf(vehicle?.displayPlate.orEmpty()) }
            var capacity by rememberSaveable { mutableStateOf(vehicle?.capacity?.toPlainString().orEmpty()) }
            val canSave = when (mode) {
                VehicleEditor.CREATE -> plate.isNotBlank() && capacity.isNotBlank()
                VehicleEditor.PLATE -> plate.isNotBlank()
                VehicleEditor.CAPACITY -> capacity.isNotBlank()
            }
            EditorDialog(
                title = when (mode) {
                    VehicleEditor.CREATE -> "Nuevo camión"
                    VehicleEditor.PLATE -> "Editar placa"
                    VehicleEditor.CAPACITY -> "Editar capacidad"
                },
                state = state,
                canSave = backendAllowed && canSave,
                onSave = {
                    when (mode) {
                        VehicleEditor.CREATE -> model.create(plate, capacity)
                        VehicleEditor.PLATE -> if (vehicle != null) model.updatePlate(vehicle.id, plate)
                        VehicleEditor.CAPACITY -> if (vehicle != null) model.updateCapacity(vehicle.id, capacity)
                    }
                },
                onClose = {
                    editor = null
                    model.clearFeedback()
                }
            ) {
                if (mode != VehicleEditor.CAPACITY) {
                    Field(
                        "Placa (ABC-123)",
                        plate,
                        enabled = !state.busy,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Ascii
                        )
                    ) { plate = it }
                }
                if (mode != VehicleEditor.PLATE) {
                    Field(
                        "Capacidad",
                        capacity,
                        enabled = !state.busy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    ) { capacity = it }
                }
            }
        }
    }
}

@Composable
private fun VehicleCard(
    vehicle: Vehicle,
    editable: Boolean,
    editPlate: () -> Unit,
    editCapacity: () -> Unit,
    toggle: () -> Unit,
    delete: () -> Unit,
    openHistory: () -> Unit
) {
    Panel {
        SectionTitle(vehicle.displayPlate)
        SecondaryText("Capacidad ${vehicle.capacity.toPlainString()} kg")
        when (vehicle.status) {
            VehicleStatus.ACTIVE -> StatusBadge("Activo", BadgeTone.POSITIVE)
            VehicleStatus.INACTIVE -> StatusBadge("Inactivo")
            VehicleStatus.MAINTENANCE -> StatusBadge("Mantenimiento", BadgeTone.WARNING)
            VehicleStatus.UNKNOWN -> StatusBadge("Estado desconocido", BadgeTone.WARNING)
        }
        OutlinedButton(onClick = openHistory, enabled = editable) { Text("Historial y viajes") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = editPlate, enabled = editable) { Text("Editar placa") }
            TextButton(onClick = editCapacity, enabled = editable) { Text("Editar capacidad") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (vehicle.status != VehicleStatus.UNKNOWN) {
                OutlinedButton(onClick = toggle, enabled = editable) {
                    Text(if (vehicle.status == VehicleStatus.ACTIVE) "Desactivar" else "Activar")
                }
            }
            TextButton(onClick = delete, enabled = editable) { Text("Eliminar") }
        }
    }
}
