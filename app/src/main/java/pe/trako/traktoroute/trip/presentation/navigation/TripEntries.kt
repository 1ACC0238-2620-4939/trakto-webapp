package pe.trako.traktoroute.trip.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import pe.trako.traktoroute.tracking.presentation.navigation.TrackingDetail
import pe.trako.traktoroute.trip.presentation.views.TripDetailView
import pe.trako.traktoroute.trip.presentation.views.TripFormView
import pe.trako.traktoroute.trip.presentation.views.TripListView

fun EntryProviderScope<NavKey>.tripEntries(
    onNavigate: (NavKey) -> Unit,
    onBack: () -> Unit,
) {
    entry<TripList> {
        TripListView(
            onTripClick = { tripId -> onNavigate(TripDetail(tripId)) },
            onAddClick = { onNavigate(TripForm) },
            onBack = onBack
        )
    }
    entry<TripForm> {
        TripFormView(onSaved = onBack, onBack = onBack)
    }
    entry<TripDetail> { key ->
        TripDetailView(
            tripId = key.tripId,
            onBack = onBack,
            // Cuando exista la entry de tracking:
            // onTrackingClick = { tripId -> onNavigate(TrackingDetail(tripId)) }
            onTrackingClick = { tripId -> onNavigate(TrackingDetail(tripId)) }
        )
    }
}