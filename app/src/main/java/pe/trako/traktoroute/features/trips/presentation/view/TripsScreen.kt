package pe.trako.traktoroute.features.trips.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.trako.traktoroute.features.operations.data.OperationsApi
import pe.trako.traktoroute.features.operations.data.TripMetricsDto
import pe.trako.traktoroute.features.trips.domain.TripStatus
import pe.trako.traktoroute.features.trips.presentation.viewmodels.TripsViewModel
import pe.trako.traktoroute.shared.presentation.view.components.BadgeTone
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.EmptyState
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.ListPage
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.Picker
import pe.trako.traktoroute.shared.presentation.view.components.RequestFeedback
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import pe.trako.traktoroute.shared.presentation.view.components.StatusBadge
import pe.trako.traktoroute.shared.presentation.view.components.displayTime

private data class TripFilter(val status: TripStatus?, val label: String)

private val filters = listOf(TripFilter(null, "Todos los estados")) +
    TripStatus.entries.filterNot { it == TripStatus.UNKNOWN }.map { TripFilter(it, it.label()) }

@Composable
internal fun TripsScreen(
    model: TripsViewModel,
    operationsApi: OperationsApi,
    backendAllowed: Boolean,
    newTrip: () -> Unit,
    openTrip: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val trips by model.trips.collectAsStateWithLifecycle(initialValue = emptyList())
    val state by model.requestState.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf<TripStatus?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var metrics by remember { mutableStateOf<TripMetricsDto?>(null) }

    val visibleTrips = trips.filter { trip ->
        val matchesStatus = filter == null || trip.status == filter
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            trip.origin.address.lowercase().contains(q) ||
            trip.destination.address.lowercase().contains(q)
        matchesStatus && matchesQuery
    }

    fun reloadAll() {
        model.refresh()
        scope.launch {
            runCatching { operationsApi.getMetrics() }.onSuccess { metrics = it }
        }
    }

    LaunchedEffect(backendAllowed) {
        if (backendAllowed) reloadAll()
    }

    ListPage("Viajes", "Panel operativo del transportista: métricas, filtros y seguimiento en tiempo real.") {
        metrics?.let { m ->
            item {
                Panel {
                    SectionTitle("Resumen operativo")
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Total: ${m.totalTrips}")
                        Text("En curso: ${m.inProgress}")
                        Text("Completados: ${m.completed}")
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        SecondaryText("Programados: ${m.scheduled}")
                        SecondaryText("Cumplimiento: ${m.completionRatePercent.toInt()}%")
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        SecondaryText("Incidencias abiertas: ${m.openIncidents}")
                        m.totalDistanceKm?.let { km ->
                            SecondaryText("Distancia: ${km.toPlainString()} km")
                        }
                    }
                }
            }
        }
        item { ButtonPrimaryComponent("Nuevo viaje", backendAllowed, onClick = newTrip) }
        item {
            OutlinedButton(onClick = ::reloadAll, enabled = backendAllowed && !state.busy) {
                Text("Actualizar viajes y métricas")
            }
        }
        item {
            Field("Buscar por origen o destino", searchQuery, enabled = true) { searchQuery = it }
        }
        item {
            Picker("Estado del viaje", filters, filters.find { it.status == filter }, TripFilter::label) {
                filter = it.status
            }
        }
        if (state.busy || state.error != null) item { RequestFeedback(state) }
        if (visibleTrips.isEmpty() && !state.busy) {
            item {
                if (filter == null && searchQuery.isBlank()) EmptyState("Sin viajes", "Asigna un conductor y un camión activos para programar un viaje.")
                else EmptyState("Sin coincidencias", "Cambia el filtro o la búsqueda para ver otros viajes.")
            }
        }
        items(visibleTrips, key = { it.id }) { trip ->
            Panel {
                TripBadge(trip.status)
                SectionTitle(trip.origin.address)
                SectionTitle("→ ${trip.destination.address}")
                SecondaryText("Programado para ${displayTime(trip.scheduledAt)}")
                trip.distanceKm?.let { km ->
                    SecondaryText("${km.toPlainString()} km · ${trip.durationMinutes ?: 0} min estimados")
                }
                OutlinedButton(onClick = { openTrip(trip.id) }) { Text("Ver viaje y mapa") }
            }
        }
    }
}

@Composable
internal fun TripBadge(status: TripStatus) {
    val tone = when (status) {
        TripStatus.SCHEDULED -> BadgeTone.INFO
        TripStatus.IN_PROGRESS -> BadgeTone.POSITIVE
        TripStatus.COMPLETED -> BadgeTone.NEUTRAL
        TripStatus.CANCELLED -> BadgeTone.ERROR
        TripStatus.UNKNOWN -> BadgeTone.WARNING
    }
    StatusBadge(status.label(), tone)
}

private fun TripStatus.label(): String = when (this) {
    TripStatus.SCHEDULED -> "Programado"
    TripStatus.IN_PROGRESS -> "En curso · Activo"
    TripStatus.COMPLETED -> "Completado"
    TripStatus.CANCELLED -> "Cancelado"
    TripStatus.UNKNOWN -> "Estado desconocido"
}
