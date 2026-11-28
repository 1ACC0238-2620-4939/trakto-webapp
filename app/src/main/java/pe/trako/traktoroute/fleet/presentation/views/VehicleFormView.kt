package pe.trako.traktoroute.fleet.presentation.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.text.OutlinedTextFieldComponent
import pe.trako.traktoroute.fleet.presentation.state.VehicleFormUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.VehicleFormViewModel

@Composable
fun VehicleFormView(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: VehicleFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cuando se guarda, regresamos a la lista
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    VehicleFormContent(
        state = state,
        onPlateChange = viewModel::onPlateChange,
        onCapacityChange = viewModel::onCapacityChange,
        onSave = viewModel::save,
        onBack = onBack
    )
}

@Composable
private fun VehicleFormContent(
    state: VehicleFormUiState,
    onPlateChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Nuevo vehículo", onNavigationClick = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextFieldComponent(
                value = state.plateNumber,
                onValueChange = onPlateChange,
                label = "Placa",
                supportingText = "Formato: ABC-123",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            VerticalSpaceComponent()

            OutlinedTextFieldComponent(
                value = state.capacity,
                onValueChange = onCapacityChange,
                label = "Capacidad",
                supportingText = "Mayor que 0, ej: 1500.00",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let { message ->
                VerticalSpaceComponent()
                Text(text = message, color = MaterialTheme.colorScheme.error)
            }

            VerticalSpaceComponent(height = 24.dp)

            ButtonPrimaryComponent(
                text = if (state.isSaving) "Guardando..." else "Crear vehículo",
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}