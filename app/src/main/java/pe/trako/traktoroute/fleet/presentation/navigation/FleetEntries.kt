package pe.trako.traktoroute.fleet.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import pe.trako.traktoroute.fleet.presentation.views.DriverDetailView
import pe.trako.traktoroute.fleet.presentation.views.DriverFormView
import pe.trako.traktoroute.fleet.presentation.views.DriverListView
import pe.trako.traktoroute.fleet.presentation.views.VehicleDetailView
import pe.trako.traktoroute.fleet.presentation.views.VehicleFormView
import pe.trako.traktoroute.fleet.presentation.views.VehicleListView

// Si tu Navigation 3 es una versión alpha, cambia EntryProviderScope por EntryProviderBuilder.
fun EntryProviderScope<NavKey>.fleetEntries(
    onNavigate: (NavKey) -> Unit,
    onBack: () -> Unit,
) {

    // ---- Drivers ----
    entry<DriverList> {
        DriverListView(
            onDriverClick = { driverId -> onNavigate(DriverDetail(driverId)) },
            onAddClick = { onNavigate(DriverForm) },
            onBack = onBack
        )
    }
    entry<DriverForm> {
        DriverFormView(onSaved = onBack, onBack = onBack)
    }
    entry<DriverDetail> { key ->
        DriverDetailView(driverId = key.driverId, onBack = onBack)
    }

    // ---- Vehicles ----
    entry<VehicleList> {
        VehicleListView(
            onVehicleClick = { vehicleId -> onNavigate(VehicleDetail(vehicleId)) },
            onAddClick = { onNavigate(VehicleForm) },
            onBack = onBack
        )
    }
    entry<VehicleForm> {
        VehicleFormView(onSaved = onBack, onBack = onBack)
    }
    entry<VehicleDetail> { key ->
        VehicleDetailView(vehicleId = key.vehicleId, onBack = onBack)
    }
}