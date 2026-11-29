package pe.trako.traktoroute.tracking.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import pe.trako.traktoroute.tracking.presentation.views.TrackingDetailView

fun EntryProviderScope<NavKey>.trackingEntries(
    onBack: () -> Unit,
) {
    entry<TrackingDetail> { key ->
        TrackingDetailView(tripId = key.tripId, onBack = onBack)
    }
}