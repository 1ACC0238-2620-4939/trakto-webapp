package pe.trako.traktoroute.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider

import androidx.navigation3.ui.NavDisplay
import pe.trako.traktoroute.fleet.presentation.navigation.DriverList
import pe.trako.traktoroute.fleet.presentation.navigation.VehicleList
import pe.trako.traktoroute.fleet.presentation.navigation.fleetEntries
import pe.trako.traktoroute.tracking.presentation.navigation.trackingEntries
import pe.trako.traktoroute.trip.presentation.navigation.TripList
import pe.trako.traktoroute.trip.presentation.navigation.tripEntries

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Home)

    val onNavigate: (NavKey) -> Unit = { backStack.add(it) }
    val onBack: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Home> {
                HomeView(
                    onDriversClick = { onNavigate(DriverList) },
                    onVehiclesClick = { onNavigate(VehicleList) },
                    onTripsClick = { onNavigate(TripList) },
                )
            }
            fleetEntries(onNavigate = onNavigate, onBack = onBack)
            tripEntries(onNavigate = onNavigate, onBack = onBack)
            trackingEntries(onBack = onBack)
        }
    )
}