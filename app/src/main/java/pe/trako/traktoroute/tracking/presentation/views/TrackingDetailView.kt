package pe.trako.traktoroute.tracking.presentation.views

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.tracking.domain.model.StationaryPeriod
import pe.trako.traktoroute.tracking.domain.model.StopReason
import pe.trako.traktoroute.tracking.domain.model.Tracking
import pe.trako.traktoroute.tracking.domain.model.TrackingStop
import pe.trako.traktoroute.tracking.presentation.labels.color
import pe.trako.traktoroute.tracking.presentation.labels.durationLabel
import pe.trako.traktoroute.tracking.presentation.labels.elapsedLabel
import pe.trako.traktoroute.tracking.presentation.labels.label
import pe.trako.traktoroute.tracking.presentation.labels.timeRangeLabel
import pe.trako.traktoroute.tracking.presentation.state.TrackingDetailUiState
import pe.trako.traktoroute.tracking.presentation.viewmodels.TrackingDetailViewModel
import pe.trako.traktoroute.trip.presentation.labels.formatCoordinates
import pe.trako.traktoroute.trip.presentation.labels.toDisplayDateTime

private const val AUTO_REFRESH_MS = 15_000L

@Composable
fun TrackingDetailView(
    tripId: String,
    onBack: () -> Unit,
    viewModel: TrackingDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(tripId) { viewModel.load(tripId) }

    // Auto-refresco cada 15 s, solo mientras la pantalla está visible
    LaunchedEffect(tripId, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(AUTO_REFRESH_MS)
                viewModel.autoRefresh()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) viewModel.registerCurrentPosition()
        else viewModel.onLocationPermissionDenied()
    }

    TrackingDetailContent(
        state = state,
        onRetry = { viewModel.load(tripId) },
        onRefresh = viewModel::refresh,
        onRegisterPosition = {
            if (context.hasLocationPermission()) {
                viewModel.registerCurrentPosition()
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        onChangeStopReason = viewModel::changeStopReason,
        onBack = onBack
    )
}

private fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

@Composable
private fun TrackingDetailContent(
    state: TrackingDetailUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onRegisterPosition: () -> Unit,
    onChangeStopReason: (String, StopReason) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Seguimiento", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val tracking = state.tracking
            when {
                state.isLoading && tracking == null -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                tracking != null -> TrackingDetailBody(
                    tracking = tracking,
                    state = state,
                    onRefresh = onRefresh,
                    onRegisterPosition = onRegisterPosition,
                    onChangeStopReason = onChangeStopReason
                )
            }
        }
    }
}

@Composable
private fun TrackingDetailBody(
    tracking: Tracking,
    state: TrackingDetailUiState,
    onRefresh: () -> Unit,
    onRegisterPosition: () -> Unit,
    onChangeStopReason: (String, StopReason) -> Unit,
) {
    var selectedStop by remember { mutableStateOf<TrackingStop?>(null) }
    val stops = remember(tracking.stops) { tracking.stops.sortedByDescending { it.startedAt } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { StatusCard(tracking = tracking) }

        tracking.stationaryPeriod?.let { period ->
            item { StationaryCard(period = period) }
        }

        // ---- Acciones ----
        item {
            Column {
                if (tracking.isActive) {
                    ButtonPrimaryComponent(
                        text = if (state.isSendingPosition) "Enviando..." else "Registrar mi posición",
                        onClick = onRegisterPosition,
                        enabled = !state.isSendingPosition,
                        modifier = Modifier.fillMaxWidth()
                    )
                    VerticalSpaceComponent()
                }
                ButtonPrimaryComponent(
                    text = "Actualizar",
                    onClick = onRefresh,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.fillMaxWidth()
                )
                state.message?.let {
                    VerticalSpaceComponent()
                    Text(text = it, color = MaterialTheme.extendedColors.success)
                }
                state.actionError?.let {
                    VerticalSpaceComponent()
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // ---- Paradas ----
        item {
            Column {
                Text(text = "Paradas (${stops.size})", style = MaterialTheme.typography.titleMedium)
                if (stops.isNotEmpty()) {
                    Text(
                        text = "Toca una parada para cambiar su motivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (stops.isEmpty()) {
            item {
                Text(
                    text = "Aún no se detectaron paradas",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(stops, key = { it.stopId }) { stop ->
                StopItem(stop = stop, onClick = { selectedStop = stop })
            }
        }
    }

    selectedStop?.let { stop ->
        StopReasonDialog(
            current = stop.reason,
            onSelect = { reason ->
                selectedStop = null
                if (reason != stop.reason) onChangeStopReason(stop.stopId, reason)
            },
            onDismiss = { selectedStop = null }
        )
    }
}

@Composable
private fun StatusCard(tracking: Tracking) {
    CardComponent(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Estado",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = tracking.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = tracking.status.color
            )
        }

        VerticalSpaceComponent(height = 8.dp)

        val last = tracking.lastPosition
        if (last == null) {
            Text(
                text = "Sin posiciones registradas",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "Última posición",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatCoordinates(last.location.latitude, last.location.longitude),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${last.recordedAt.toDisplayDateTime()} · ${last.recordedAt.elapsedLabel()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StationaryCard(period: StationaryPeriod) {
    CardComponent(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.extendedColors.warning.copy(alpha = 0.12f)
    ) {
        Text(
            text = "Vehículo detenido",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.extendedColors.warning
        )
        Text(
            text = "Desde ${period.since.toDisplayDateTime()} (${period.since.elapsedLabel()})",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = formatCoordinates(period.location.latitude, period.location.longitude),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StopItem(stop: TrackingStop, onClick: () -> Unit) {
    CardComponent(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stop.reason.label, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${stop.timeRangeLabel()} · ${stop.durationLabel()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatCoordinates(stop.location.latitude, stop.location.longitude),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (stop.isOpen) {
                Text(
                    text = "En curso",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.extendedColors.warning,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun StopReasonDialog(
    current: StopReason,
    onSelect: (StopReason) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Motivo de la parada") },
        text = {
            Column {
                StopReason.entries.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(reason) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = reason == current, onClick = { onSelect(reason) })
                        Text(text = reason.label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}