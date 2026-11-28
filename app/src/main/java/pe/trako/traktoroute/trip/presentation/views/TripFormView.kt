package pe.trako.traktoroute.trip.presentation.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.dropdown.DropdownFieldComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.core.presentation.components.text.OutlinedTextFieldComponent
import pe.trako.traktoroute.trip.presentation.labels.toDisplayDate
import pe.trako.traktoroute.trip.presentation.labels.toDisplayTime
import pe.trako.traktoroute.trip.presentation.state.TripFormUiState
import pe.trako.traktoroute.trip.presentation.viewmodels.TripFormViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
fun TripFormView(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: TripFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cuando se guarda, regresamos a la lista
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    Scaffold(
        topBar = { TopBarComponent(title = "Nuevo viaje", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoadingOptions -> LoadingComponent()
                state.loadError != null -> ErrorComponent(
                    message = state.loadError!!,
                    onRetry = viewModel::loadOptions
                )
                else -> TripFormBody(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun TripFormBody(
    state: TripFormUiState,
    viewModel: TripFormViewModel,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // ---- Asignación ----
        Text(text = "Asignación", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        DropdownFieldComponent(
            label = "Conductor",
            options = state.drivers,
            selected = state.selectedDriver,
            optionLabel = { it.label },
            onSelected = viewModel::onDriverSelected,
            enabled = state.drivers.isNotEmpty(),
            supportingText = if (state.drivers.isEmpty()) "No hay conductores activos" else null,
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        DropdownFieldComponent(
            label = "Vehículo",
            options = state.vehicles,
            selected = state.selectedVehicle,
            optionLabel = { it.label },
            onSelected = viewModel::onVehicleSelected,
            enabled = state.vehicles.isNotEmpty(),
            supportingText = if (state.vehicles.isEmpty()) "No hay vehículos activos" else null,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Origen ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Origen", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.originAddress,
            onValueChange = viewModel::onOriginAddressChange,
            label = "Dirección de origen",
            supportingText = "Ej: Santa Anita, Lima",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.originCoordinates,
            onValueChange = viewModel::onOriginCoordinatesChange,
            label = "Coordenadas de origen",
            isError = state.originCoordinatesError,
            supportingText = if (state.originCoordinatesError) "Formato: latitud, longitud"
            else "Cópialas de Google Maps. Ej: -12.043, -76.971",
            // Text y no Decimal: muchos teclados numéricos no tienen el signo "-"
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Destino ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Destino", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.destinationAddress,
            onValueChange = viewModel::onDestinationAddressChange,
            label = "Dirección de destino",
            supportingText = "Ej: Miraflores, Lima",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.destinationCoordinates,
            onValueChange = viewModel::onDestinationCoordinatesChange,
            label = "Coordenadas de destino",
            isError = state.destinationCoordinatesError,
            supportingText = if (state.destinationCoordinatesError) "Formato: latitud, longitud"
            else "Ej: -12.121, -77.029",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Programación ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Programación", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ClickableFieldComponent(
                value = state.scheduledDate?.toDisplayDate() ?: "",
                label = "Fecha",
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f)
            )
            ClickableFieldComponent(
                value = state.scheduledTime?.toDisplayTime() ?: "",
                label = "Hora",
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(1f)
            )
        }

        state.error?.let { message ->
            VerticalSpaceComponent()
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }

        VerticalSpaceComponent(height = 24.dp)

        ButtonPrimaryComponent(
            text = if (state.isSaving) "Calculando ruta..." else "Crear viaje",
            onClick = viewModel::save,
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showDatePicker) {
        TripDatePickerDialog(
            initial = state.scheduledDate,
            onConfirm = { date ->
                viewModel.onDateSelected(date)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker) {
        TripTimePickerDialog(
            initial = state.scheduledTime,
            onConfirm = { time ->
                viewModel.onTimeSelected(time)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

// Campo de solo lectura que abre un diálogo al tocarlo (mismo truco que DropdownFieldComponent)
@Composable
private fun ClickableFieldComponent(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        OutlinedTextFieldComponent(
            value = value,
            onValueChange = {},
            label = label,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClick = onClick)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TripDatePickerDialog(
    initial: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // El DatePicker trabaja en milisegundos UTC a medianoche
    val state = rememberDatePickerState(
        initialSelectedDateMillis = (initial ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { millis ->
                    onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                }
            }) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TripTimePickerDialog(
    initial: LocalTime?,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val start = initial ?: LocalTime.now()
    val state = rememberTimePickerState(
        initialHour = start.hour,
        initialMinute = start.minute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        text = { TimePicker(state = state) }
    )
}