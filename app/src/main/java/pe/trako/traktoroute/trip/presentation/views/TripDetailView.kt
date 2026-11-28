package pe.trako.traktoroute.trip.presentation.views


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.model.TripLocation
import pe.trako.traktoroute.trip.presentation.labels.color
import pe.trako.traktoroute.trip.presentation.labels.formatCoordinates
import pe.trako.traktoroute.trip.presentation.labels.formatDistance
import pe.trako.traktoroute.trip.presentation.labels.formatDuration
import pe.trako.traktoroute.trip.presentation.labels.label
import pe.trako.traktoroute.trip.presentation.labels.toDisplayDateTime
import pe.trako.traktoroute.trip.presentation.state.TripDetailUiState
import pe.trako.traktoroute.trip.presentation.viewmodels.TripDetailViewModel

@Composable
fun TripDetailView(
    tripId: String,
    onBack: () -> Unit,
    onTrackingClick: ((String) -> Unit)? = null,   // null hasta que exista tracking
    viewModel: TripDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(tripId) { viewModel.load(tripId) }

    TripDetailContent(
        state = state,
        onRetry = { viewModel.load(tripId) },
        onStart = viewModel::start,
        onComplete = viewModel::complete,
        onCancel = viewModel::cancel,
        onTrackingClick = onTrackingClick,
        onBack = onBack
    )
}

@Composable
private fun TripDetailContent(
    state: TripDetailUiState,
    onRetry: () -> Unit,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
    onTrackingClick: ((String) -> Unit)?,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Viaje", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val trip = state.trip
            when {
                state.isLoading && trip == null -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                trip != null -> TripDetailBody(
                    trip = trip,
                    state = state,
                    onStart = onStart,
                    onComplete = onComplete,
                    onCancel = onCancel,
                    onTrackingClick = onTrackingClick
                )
            }
        }
    }
}

@Composable
private fun TripDetailBody(
    trip: Trip,
    state: TripDetailUiState,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
    onTrackingClick: ((String) -> Unit)?,
) {
    var showCancelDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // ---- Encabezado ----
        CardComponent(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${formatDistance(trip.routePlan.distanceKm)} · " +
                            formatDuration(trip.routePlan.durationMinutes),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = trip.status.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = trip.status.color
                )
            }
            VerticalSpaceComponent(height = 4.dp)
            Text(
                text = "Programado: ${trip.schedule.scheduledAt.toDisplayDateTime()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---- Ruta ----
        VerticalSpaceComponent(height = 16.dp)
        CardComponent(modifier = Modifier.fillMaxWidth()) {
            LocationBlock(title = "Origen", location = trip.origin)
            VerticalSpaceComponent(height = 12.dp)
            LocationBlock(title = "Destino", location = trip.destination)
        }

        // ---- Asignación ----
        VerticalSpaceComponent(height = 16.dp)
        CardComponent(modifier = Modifier.fillMaxWidth()) {
            InfoRow(label = "Conductor", value = state.driverName ?: "—")
            VerticalSpaceComponent(height = 8.dp)
            InfoRow(label = "Vehículo", value = state.vehiclePlate ?: "—")
        }

        // ---- Horarios (solo los que existen) ----
        VerticalSpaceComponent(height = 16.dp)
        CardComponent(modifier = Modifier.fillMaxWidth()) {
            InfoRow(label = "Programado", value = trip.schedule.scheduledAt.toDisplayDateTime())
            trip.schedule.startedAt?.let {
                VerticalSpaceComponent(height = 8.dp)
                InfoRow(label = "Iniciado", value = it.toDisplayDateTime())
            }
            trip.schedule.completedAt?.let {
                VerticalSpaceComponent(height = 8.dp)
                InfoRow(label = "Completado", value = it.toDisplayDateTime())
            }
            trip.schedule.cancelledAt?.let {
                VerticalSpaceComponent(height = 8.dp)
                InfoRow(label = "Cancelado", value = it.toDisplayDateTime())
            }
        }

        // ---- Acciones según el estado ----
        VerticalSpaceComponent(height = 24.dp)

        if (trip.canStart) {
            ButtonPrimaryComponent(
                text = "Iniciar viaje",
                onClick = onStart,
                enabled = !state.isUpdating,
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpaceComponent()
        }

        if (trip.canComplete) {
            ButtonPrimaryComponent(
                text = "Completar viaje",
                onClick = onComplete,
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.extendedColors.success,
                contentColor = MaterialTheme.extendedColors.onSuccess,
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpaceComponent()
        }

        // Solo si ya arrancó alguna vez (el tracking nace al iniciar el viaje)
        if (onTrackingClick != null && trip.schedule.startedAt != null) {
            ButtonPrimaryComponent(
                text = "Ver seguimiento",
                onClick = { onTrackingClick(trip.tripId) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpaceComponent()
        }

        if (trip.canCancel) {
            ButtonPrimaryComponent(
                text = "Cancelar viaje",
                onClick = { showCancelDialog = true },
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.fillMaxWidth()
            )
        }

        state.actionError?.let { message ->
            VerticalSpaceComponent()
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancelar viaje") },
            text = { Text("¿Seguro que quieres cancelar este viaje? No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    showCancelDialog = false
                    onCancel()
                }) {
                    Text("Sí, cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("No") }
            }
        )
    }
}

@Composable
private fun LocationBlock(title: String, location: TripLocation) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(text = location.address, style = MaterialTheme.typography.bodyLarge)
    Text(
        text = formatCoordinates(location.latitude, location.longitude),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}