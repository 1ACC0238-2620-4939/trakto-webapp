package pe.trako.traktoroute.core.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent

@Composable
fun HomeView(
    onDriversClick: () -> Unit,
    onVehiclesClick: () -> Unit,
    onTripsClick: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "TraktoRoute") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ButtonPrimaryComponent(
                text = "Conductores",
                onClick = onDriversClick,
                modifier = Modifier.fillMaxWidth()
            )
            ButtonPrimaryComponent(
                text = "Vehículos",
                onClick = onVehiclesClick,
                modifier = Modifier.fillMaxWidth()
            )
            ButtonPrimaryComponent(
                text = "Viajes",
                onClick = onTripsClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}