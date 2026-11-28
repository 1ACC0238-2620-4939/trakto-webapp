package pe.trako.traktoroute.fleet.presentation.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.core.presentation.components.text.OutlinedTextFieldComponent
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.presentation.labels.label
import pe.trako.traktoroute.fleet.presentation.state.VehicleDetailUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.VehicleDetailViewModel

@Composable
fun VehicleDetailView(
    vehicleId: String,
    onBack: () -> Unit,
    viewModel: VehicleDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(vehicleId) { viewModel.load(vehicleId) }

    VehicleDetailContent(
        state = state,
        onRetry = { viewModel.load(vehicleId) },
        onPlateChange = viewModel::onPlateChange,
        onSavePlate = viewModel::savePlate,
        onCapacityChange = viewModel::onCapacityChange,
        onSaveCapacity = viewModel::saveCapacity,
        onToggleStatus = viewModel::toggleStatus,
        onBack = onBack
    )
}

@Composable
private fun VehicleDetailContent(
    state: VehicleDetailUiState,
    onRetry: () -> Unit,
    onPlateChange: (String) -> Unit,
    onSavePlate: () -> Unit,
    onCapacityChange: (String) -> Unit,
    onSaveCapacity: () -> Unit,
    onToggleStatus: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Vehículo", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val vehicle = state.vehicle
            when {
                state.isLoading && vehicle == null -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                vehicle != null -> VehicleDetailBody(
                    vehicle = vehicle,
                    state = state,
                    onPlateChange = onPlateChange,
                    onSavePlate = onSavePlate,
                    onCapacityChange = onCapacityChange,
                    onSaveCapacity = onSaveCapacity,
                    onToggleStatus = onToggleStatus
                )
            }
        }
    }
}

@Composable
private fun VehicleDetailBody(
    vehicle: Vehicle,
    state: VehicleDetailUiState,
    onPlateChange: (String) -> Unit,
    onSavePlate: () -> Unit,
    onCapacityChange: (String) -> Unit,
    onSaveCapacity: () -> Unit,
    onToggleStatus: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        CardComponent(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = vehicle.plateNumber,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = vehicle.status.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (vehicle.isActive) MaterialTheme.extendedColors.success
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VerticalSpaceComponent(height = 4.dp)
            Text(
                text = "Capacidad: ${vehicle.capacity}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---- Cambiar placa ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Cambiar placa", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.plateInput,
            onValueChange = onPlateChange,
            label = "Placa",
            supportingText = "Formato: ABC-123",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        ButtonPrimaryComponent(
            text = "Guardar placa",
            onClick = onSavePlate,
            // El backend guarda la placa sin guion (ABC123), así que comparamos igual
            enabled = !state.isUpdating &&
                    state.plateInput.trim().replace("-", "") != vehicle.plateNumber,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Cambiar capacidad ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Cambiar capacidad", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.capacityInput,
            onValueChange = onCapacityChange,
            label = "Capacidad",
            supportingText = "Mayor que 0",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        ButtonPrimaryComponent(
            text = "Guardar capacidad",
            onClick = onSaveCapacity,
            enabled = !state.isUpdating &&
                    state.capacityValue != null &&
                    state.capacityValue != vehicle.capacity,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Activar / desactivar ----
        VerticalSpaceComponent(height = 24.dp)
        if (vehicle.isActive) {
            ButtonPrimaryComponent(
                text = "Desactivar vehículo",
                onClick = onToggleStatus,
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ButtonPrimaryComponent(
                text = "Activar vehículo",
                onClick = onToggleStatus,
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.extendedColors.success,
                contentColor = MaterialTheme.extendedColors.onSuccess,
                modifier = Modifier.fillMaxWidth()
            )
        }

        state.actionError?.let { message ->
            VerticalSpaceComponent()
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
    }
}