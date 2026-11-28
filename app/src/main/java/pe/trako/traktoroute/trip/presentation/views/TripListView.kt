package pe.trako.traktoroute.trip.presentation.views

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.FloatingActionButtonComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.chips.FilterChipsRowComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.trip.domain.model.Trip
import pe.trako.traktoroute.trip.domain.model.TripStatus
import pe.trako.traktoroute.trip.presentation.labels.color
import pe.trako.traktoroute.trip.presentation.labels.formatDistance
import pe.trako.traktoroute.trip.presentation.labels.formatDuration
import pe.trako.traktoroute.trip.presentation.labels.label
import pe.trako.traktoroute.trip.presentation.labels.toDisplayDateTime
import pe.trako.traktoroute.trip.presentation.state.TripListUiState
import pe.trako.traktoroute.trip.presentation.viewmodels.TripListViewModel

@Composable
fun TripListView(
    onTripClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: TripListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Se ejecuta cada vez que la pantalla vuelve a mostrarse (por ejemplo, al regresar del formulario)
    LaunchedEffect(Unit) { viewModel.load() }

    TripListContent(
        state = state,
        onRetry = viewModel::load,
        onStatusSelected = viewModel::onStatusSelected,
        onTripClick = onTripClick,
        onAddClick = onAddClick,
        onBack = onBack
    )
}

@Composable
private fun TripListContent(
    state: TripListUiState,
    onRetry: () -> Unit,
    onStatusSelected: (TripStatus?) -> Unit,
    onTripClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Viajes", onNavigationClick = onBack) },
        floatingActionButton = {
            FloatingActionButtonComponent(
                onClick = onAddClick,
                contentDescription = "Nuevo viaje"
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            FilterChipsRowComponent(
                options = TripStatus.entries,
                selected = state.selectedStatus,
                label = { it.label },
                onSelected = onStatusSelected,
                modifier = Modifier.fillMaxWidth()
            )

            VerticalSpaceComponent(height = 8.dp)

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingComponent()
                    state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                    state.trips.isEmpty() -> Text(
                        text = if (state.selectedStatus == null) "No hay viajes registrados"
                        else "No hay viajes ${state.selectedStatus.label.lowercase()}s",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 88.dp) // espacio para el FAB
                    ) {
                        items(state.trips, key = { it.tripId }) { trip ->
                            TripItem(
                                trip = trip,
                                onClick = { onTripClick(trip.tripId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripItem(
    trip: Trip,
    onClick: () -> Unit,
) {
    CardComponent(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trip.origin.address,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "→ ${trip.destination.address}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                VerticalSpaceComponent(height = 4.dp)
                Text(
                    text = "${trip.schedule.scheduledAt.toDisplayDateTime()} · " +
                            "${formatDistance(trip.routePlan.distanceKm)} · " +
                            formatDuration(trip.routePlan.durationMinutes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = trip.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = trip.status.color,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}