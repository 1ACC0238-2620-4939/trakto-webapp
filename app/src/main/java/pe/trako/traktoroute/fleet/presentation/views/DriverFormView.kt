package pe.trako.traktoroute.fleet.presentation.views

import androidx.compose.foundation.layout.Box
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
import pe.trako.traktoroute.fleet.presentation.state.DriverFormUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.DriverFormViewModel
import pe.trako.traktoroute.profiles.domain.model.Profile

@Composable
fun DriverFormView(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: DriverFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cuando se guarda, regresamos a la lista
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    DriverFormContent(
        state = state,
        onRetryProfiles = viewModel::loadProfiles,
        onProfileSelected = viewModel::onProfileSelected,
        onLicenseChange = viewModel::onLicenseChange,
        onSave = viewModel::save,
        onBack = onBack
    )
}

@Composable
private fun DriverFormContent(
    state: DriverFormUiState,
    onRetryProfiles: () -> Unit,
    onProfileSelected: (Profile) -> Unit,
    onLicenseChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Nuevo conductor", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                state.isLoadingProfiles -> LoadingComponent()
                state.loadError != null -> ErrorComponent(
                    message = state.loadError,
                    onRetry = onRetryProfiles
                )
                else -> DriverFormBody(
                    state = state,
                    onProfileSelected = onProfileSelected,
                    onLicenseChange = onLicenseChange,
                    onSave = onSave
                )
            }
        }
    }
}

@Composable
private fun DriverFormBody(
    state: DriverFormUiState,
    onProfileSelected: (Profile) -> Unit,
    onLicenseChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val noProfiles = state.availableProfiles.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        DropdownFieldComponent(
            label = "Perfil",
            options = state.availableProfiles,
            selected = state.selectedProfile,
            optionLabel = { it.fullName },
            onSelected = onProfileSelected,
            enabled = !noProfiles,
            supportingText = if (noProfiles) "No hay perfiles disponibles"
            else "Selecciona la persona que será conductor",
            modifier = Modifier.fillMaxWidth()
        )

        VerticalSpaceComponent()

        OutlinedTextFieldComponent(
            value = state.licenseNumber,
            onValueChange = onLicenseChange,
            label = "Número de licencia",
            supportingText = "Ej: Q12345678",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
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
            text = if (state.isSaving) "Guardando..." else "Crear conductor",
            onClick = onSave,
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth()
        )
    }
}