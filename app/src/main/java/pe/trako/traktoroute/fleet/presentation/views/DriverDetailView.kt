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
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.presentation.labels.label
import pe.trako.traktoroute.fleet.presentation.state.DriverDetailUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.DriverDetailViewModel

@Composable
fun DriverDetailView(
    driverId: String,
    onBack: () -> Unit,
    viewModel: DriverDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(driverId) { viewModel.load(driverId) }

    DriverDetailContent(
        state = state,
        onRetry = { viewModel.load(driverId) },
        onLicenseChange = viewModel::onLicenseChange,
        onSaveLicense = viewModel::saveLicense,
        onToggleStatus = viewModel::toggleStatus,
        onBack = onBack
    )
}

@Composable
private fun DriverDetailContent(
    state: DriverDetailUiState,
    onRetry: () -> Unit,
    onLicenseChange: (String) -> Unit,
    onSaveLicense: () -> Unit,
    onToggleStatus: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Conductor", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val driver = state.driver
            when {
                state.isLoading && driver == null -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                driver != null -> DriverDetailBody(
                    driver = driver,
                    state = state,
                    onLicenseChange = onLicenseChange,
                    onSaveLicense = onSaveLicense,
                    onToggleStatus = onToggleStatus
                )
            }
        }
    }
}

@Composable
private fun DriverDetailBody(
    driver: Driver,
    state: DriverDetailUiState,
    onLicenseChange: (String) -> Unit,
    onSaveLicense: () -> Unit,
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
                    text = state.profile?.fullName ?: "Perfil no encontrado",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = driver.status.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (driver.isActive) MaterialTheme.extendedColors.success
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VerticalSpaceComponent(height = 4.dp)
            Text(
                text = "Licencia: ${driver.licenseNumber}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---- Cambiar licencia ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Cambiar licencia", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.licenseInput,
            onValueChange = onLicenseChange,
            label = "Número de licencia",
            supportingText = "Ej: Q12345678",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        ButtonPrimaryComponent(
            text = "Guardar licencia",
            onClick = onSaveLicense,
            enabled = !state.isUpdating &&
                    state.licenseInput.isNotBlank() &&
                    state.licenseInput.trim() != driver.licenseNumber,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Activar / desactivar ----
        VerticalSpaceComponent(height = 24.dp)
        if (driver.isActive) {
            ButtonPrimaryComponent(
                text = "Desactivar conductor",
                onClick = onToggleStatus,
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ButtonPrimaryComponent(
                text = "Activar conductor",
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