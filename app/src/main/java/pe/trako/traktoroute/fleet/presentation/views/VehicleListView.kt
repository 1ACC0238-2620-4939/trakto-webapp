package pe.trako.traktoroute.fleet.presentation.views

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.FloatingActionButtonComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.presentation.labels.label
import pe.trako.traktoroute.fleet.presentation.state.VehicleListUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.VehicleListViewModel

@Composable
fun VehicleListView(
    onVehicleClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: VehicleListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Se ejecuta cada vez que la pantalla vuelve a mostrarse (por ejemplo, al regresar del formulario)
    LaunchedEffect(Unit) { viewModel.load() }

    VehicleListContent(
        state = state,
        onRetry = viewModel::load,
        onVehicleClick = onVehicleClick,
        onAddClick = onAddClick,
        onBack = onBack
    )
}

@Composable
private fun VehicleListContent(
    state: VehicleListUiState,
    onRetry: () -> Unit,
    onVehicleClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Vehículos", onNavigationClick = onBack) },
        floatingActionButton = {
            FloatingActionButtonComponent(
                onClick = onAddClick,
                contentDescription = "Nuevo vehículo"
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            when {
                state.isLoading -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                state.vehicles.isEmpty() -> Text(
                    text = "No hay vehículos registrados",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp) // espacio para el FAB
                ) {
                    items(state.vehicles, key = { it.vehicleId }) { vehicle ->
                        VehicleItem(
                            vehicle = vehicle,
                            onClick = { onVehicleClick(vehicle.vehicleId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleItem(
    vehicle: Vehicle,
    onClick: () -> Unit,
) {
    CardComponent(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vehicle.plateNumber, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Capacidad: ${vehicle.capacity}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = vehicle.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (vehicle.isActive) MaterialTheme.colorScheme.onPrimary // sucess
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}