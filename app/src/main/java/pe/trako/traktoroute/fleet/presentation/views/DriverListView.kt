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
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.presentation.labels.label
import pe.trako.traktoroute.fleet.presentation.state.DriverListUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.DriverListViewModel

@Composable
fun DriverListView(
    onDriverClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: DriverListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Se ejecuta cada vez que la pantalla vuelve a mostrarse (por ejemplo, al regresar del formulario)
    LaunchedEffect(Unit) { viewModel.load() }

    DriverListContent(
        state = state,
        onRetry = viewModel::load,
        onDriverClick = onDriverClick,
        onAddClick = onAddClick,
        onBack = onBack
    )
}

@Composable
private fun DriverListContent(
    state: DriverListUiState,
    onRetry: () -> Unit,
    onDriverClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Conductores", onNavigationClick = onBack) },
        floatingActionButton = {
            FloatingActionButtonComponent(
                onClick = onAddClick,
                contentDescription = "Nuevo conductor"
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
                state.drivers.isEmpty() -> Text(
                    text = "No hay conductores registrados",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp) // espacio para el FAB
                ) {
                    items(state.drivers, key = { it.driverId }) { driver ->
                        DriverItem(
                            driver = driver,
                            fullName = state.profileNames[driver.profileId],
                            onClick = { onDriverClick(driver.driverId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverItem(
    driver: Driver,
    fullName: String?,
    onClick: () -> Unit,
) {
    CardComponent(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fullName ?: "Perfil no encontrado",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Licencia: ${driver.licenseNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = driver.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (driver.isActive) MaterialTheme.extendedColors.success
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}