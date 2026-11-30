package pe.trako.traktoroute.features.trips.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.trako.traktoroute.features.operations.data.CreateIncidentRequest
import pe.trako.traktoroute.features.operations.data.IncidentDto
import pe.trako.traktoroute.features.operations.data.OperationsApi
import pe.trako.traktoroute.features.operations.data.TripEventDto
import pe.trako.traktoroute.features.operations.data.TripProgressDto
import pe.trako.traktoroute.features.operations.data.UpdateIncidentStatusRequest
import pe.trako.traktoroute.features.operations.presentation.MapLatLng
import pe.trako.traktoroute.features.operations.presentation.RouteMapCanvas
import pe.trako.traktoroute.features.tracking.presentation.view.TrackingPanel
import pe.trako.traktoroute.features.tracking.presentation.viewmodels.TrackingViewModel
import pe.trako.traktoroute.features.trips.domain.Trip
import pe.trako.traktoroute.features.trips.domain.TripAction
import pe.trako.traktoroute.features.trips.domain.TripStatus
import pe.trako.traktoroute.features.trips.domain.actualTripMinutes
import pe.trako.traktoroute.features.trips.presentation.viewmodels.TripDetailViewModel
import pe.trako.traktoroute.shared.data.remote.backendCall
import pe.trako.traktoroute.shared.presentation.view.components.BadgeTone
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.EmptyState
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.Page
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.Picker
import pe.trako.traktoroute.shared.presentation.view.components.RequestFeedback
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import pe.trako.traktoroute.shared.presentation.view.components.StatusBadge
import pe.trako.traktoroute.shared.presentation.view.components.displayTime

private val INCIDENT_TYPES = listOf("DELAY" to "Retraso", "PROBLEM" to "Problema operativo", "ACCIDENT" to "Accidente")

@Composable
internal fun TripDetailScreen(
    model: TripDetailViewModel,
    trackingModel: TrackingViewModel,
    operationsApi: OperationsApi,
    backendAllowed: Boolean
) {
    val scope = rememberCoroutineScope()
    val detail by model.detail.collectAsStateWithLifecycle()
    val state by model.requestState.collectAsStateWithLifecycle()
    val verified by model.verified.collectAsStateWithLifecycle()
    var confirmation by rememberSaveable { mutableStateOf<TripAction?>(null) }

    var progress by remember { mutableStateOf<TripProgressDto?>(null) }
    var events by remember { mutableStateOf<List<TripEventDto>>(emptyList()) }
    var incidents by remember { mutableStateOf<List<IncidentDto>>(emptyList()) }
    var showIncidentDialog by rememberSaveable { mutableStateOf(false) }
    var incidentBusy by rememberSaveable { mutableStateOf(false) }
    var incidentError by rememberSaveable { mutableStateOf<String?>(null) }

    val trip = detail.trip
    val canChange = backendAllowed && verified && !state.busy

    fun refreshExtras(tripId: String) {
        scope.launch {
            runCatching { operationsApi.getTripProgress(tripId) }.onSuccess { progress = it }
            runCatching { operationsApi.getTripEvents(tripId) }.onSuccess { events = it }
            runCatching { operationsApi.listIncidents(tripId) }.onSuccess { incidents = it }
        }
    }

    LaunchedEffect(backendAllowed, trip?.id) {
        if (backendAllowed) {
            model.refresh()
            trip?.id?.let { refreshExtras(it) }
        }
    }

    Page("Detalle del viaje", "Ubicación, seguimiento GPS, incidencias y cronología del viaje.") {
        OutlinedButton(onClick = {
            model.refresh()
            trip?.id?.let { refreshExtras(it) }
        }, enabled = backendAllowed && !state.busy) {
            Text("Actualizar detalle")
        }
        RequestFeedback(state)
        if (trip == null) {
            if (!state.busy) EmptyState("Viaje no disponible", "Actualiza el detalle para consultar el servidor.")
        } else {
            TripSummary(trip, progress?.clientOrganizationName)
            Panel {
                SectionTitle("Desempeño de la operación")
                if (!verified) SecondaryText("Actualiza el detalle para verificar el estado de la operación.")
                else if (trip.status != TripStatus.COMPLETED) SecondaryText("La operación todavía no puede evaluarse como finalizada.")
                else {
                    trip.startedAt?.let { SecondaryText("Inicio: ${displayTime(it)}") }
                    trip.completedAt?.let { SecondaryText("Fin: ${displayTime(it)}") }
                    SecondaryText(actualTripMinutes(trip)?.let { "Duración real transcurrida: $it min" } ?: "Duración real no disponible.")
                    trip.durationMinutes?.let { SecondaryText("Duración planificada: $it min") }
                    trip.distanceKm?.let { SecondaryText("Distancia planificada: ${it.toPlainString()} km") }
                    progress?.let { SecondaryText("Paradas: ${it.stopsCount} · Incidencias: ${it.incidentsCount}") }
                }
            }

            Panel {
                val orig = MapLatLng(trip.origin.coordinates.latitude, trip.origin.coordinates.longitude)
                val dest = MapLatLng(trip.destination.coordinates.latitude, trip.destination.coordinates.longitude)
                val lastGps = if (progress?.lastLatitude != null && progress?.lastLongitude != null) {
                    MapLatLng(progress!!.lastLatitude!!, progress!!.lastLongitude!!)
                } else null
                RouteMapCanvas(
                    origin = orig,
                    destination = dest,
                    encodedPolyline = progress?.routeReference,
                    lastGps = lastGps,
                    progressPercent = progress?.progressPercentage ?: when (trip.status) {
                        TripStatus.COMPLETED -> 100
                        TripStatus.IN_PROGRESS -> null
                        else -> 0
                    }
                )
            }

            Panel {
                SectionTitle("Asignación")
                Text("Conductor · ${detail.driverLabel}")
                Text("Camión · ${detail.vehicleLabel}")
                progress?.clientOrganizationName?.let { SecondaryText("Cliente autorizado · $it") }
            }

            if (trip.status.actions.isNotEmpty()) {
                if (!verified && !state.busy) SecondaryText("Actualiza el detalle para habilitar las acciones del viaje.")
                trip.status.actions.forEach { action ->
                    if (action == TripAction.CANCEL) {
                        OutlinedButton(onClick = { confirmation = action }, enabled = canChange) {
                            Text(action.label())
                        }
                    } else {
                        ButtonPrimaryComponent(action.label(), canChange) { confirmation = action }
                    }
                }
            }

            if (trip.status != TripStatus.SCHEDULED && trip.status != TripStatus.UNKNOWN) {
                TrackingPanel(
                    model = trackingModel,
                    tripActive = trip.status == TripStatus.IN_PROGRESS,
                    backendAllowed = backendAllowed,
                    canShare = canChange
                )
            }

            // Incidents Management Panel (US29, US30, US31)
            Panel {
                SectionTitle("Incidencias del viaje (${incidents.size})")
                incidentError?.let { StatusBadge(it, BadgeTone.ERROR) }
                ButtonPrimaryComponent("Reportar incidencia", backendAllowed && !incidentBusy) {
                    incidentError = null
                    showIncidentDialog = true
                }
                if (incidents.isEmpty()) {
                    SecondaryText("No hay incidencias registradas para este viaje.")
                } else {
                    incidents.forEach { inc ->
                        val tone = when (inc.status) {
                            "RESOLVED" -> BadgeTone.POSITIVE
                            "IN_REVIEW" -> BadgeTone.WARNING
                            else -> BadgeTone.ERROR
                        }
                        StatusBadge("${inc.type} · ${inc.status}", tone)
                        Text(inc.title)
                        SecondaryText(inc.description)
                        if (inc.status != "RESOLVED") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (inc.status == "OPEN") {
                                    TextButton(enabled = !incidentBusy, onClick = {
                                        scope.launch {
                                            incidentBusy = true
                                            runCatching {
                                                operationsApi.updateIncidentStatus(inc.incidentId, UpdateIncidentStatusRequest("IN_REVIEW"))
                                            }.onFailure { incidentError = it.message }
                                            refreshExtras(trip.id)
                                            incidentBusy = false
                                        }
                                    }) { Text("En revisión") }
                                }
                                OutlinedButton(enabled = !incidentBusy, onClick = {
                                    scope.launch {
                                        incidentBusy = true
                                        runCatching {
                                            operationsApi.updateIncidentStatus(inc.incidentId, UpdateIncidentStatusRequest("RESOLVED"))
                                        }.onFailure { incidentError = it.message }
                                        refreshExtras(trip.id)
                                        incidentBusy = false
                                    }
                                }) { Text("Resolver") }
                            }
                        }
                    }
                }
            }

            // Chronological Events Timeline
            Panel {
                SectionTitle("Cronología de eventos (${events.size})")
                if (events.isEmpty()) {
                    SecondaryText("Aún no se registran eventos adicionales.")
                } else {
                    events.forEach { evt ->
                        Text("• ${evt.title.orEmpty()} (${evt.category.orEmpty()})")
                        evt.detail?.let { SecondaryText(it) }
                    }
                }
            }
        }
    }

    if (showIncidentDialog && trip != null) {
        var selectedType by rememberSaveable { mutableStateOf("DELAY") }
        var title by rememberSaveable { mutableStateOf("") }
        var description by rememberSaveable { mutableStateOf("") }
        val currentTypePair = INCIDENT_TYPES.find { it.first == selectedType } ?: INCIDENT_TYPES.first()

        AlertDialog(
            onDismissRequest = { showIncidentDialog = false },
            title = { Text("Reportar incidencia") },
            text = {
                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Picker("Tipo de incidencia", INCIDENT_TYPES, currentTypePair, { it.second }, !incidentBusy) {
                        selectedType = it.first
                    }
                    Field("Título", title, enabled = !incidentBusy) { title = it }
                    Field("Descripción", description, enabled = !incidentBusy) { description = it }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !incidentBusy && title.isNotBlank() && description.isNotBlank(),
                    onClick = {
                        scope.launch {
                            incidentBusy = true
                            incidentError = null
                            try {
                                backendCall {
                                    operationsApi.createIncident(
                                        CreateIncidentRequest(
                                            tripId = trip.id,
                                            type = selectedType,
                                            title = title.trim(),
                                            description = description.trim(),
                                            latitude = progress?.lastLatitude ?: trip.origin.coordinates.latitude,
                                            longitude = progress?.lastLongitude ?: trip.origin.coordinates.longitude
                                        )
                                    )
                                }
                                showIncidentDialog = false
                                refreshExtras(trip.id)
                            } catch (e: Exception) {
                                incidentError = e.message ?: "Error al registrar la incidencia."
                            } finally {
                                incidentBusy = false
                            }
                        }
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showIncidentDialog = false }) { Text("Cancelar") } }
        )
    }

    confirmation?.let { action ->
        AlertDialog(
            onDismissRequest = { confirmation = null },
            title = { Text(action.label()) },
            text = { Text(action.confirmationMessage()) },
            confirmButton = {
                TextButton(enabled = canChange, onClick = {
                    confirmation = null
                    model.changeStatus(action) { trip?.id?.let { refreshExtras(it) } }
                }) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Volver") } }
        )
    }
}

@Composable
private fun TripSummary(trip: Trip, clientOrgName: String?) {
    Panel {
        TripBadge(trip.status)
        clientOrgName?.let { StatusBadge("Cliente: $it", BadgeTone.INFO) }
        SectionTitle(trip.origin.address)
        SecondaryText("${trip.origin.coordinates.latitude}, ${trip.origin.coordinates.longitude}")
        SectionTitle("→ ${trip.destination.address}")
        SecondaryText("${trip.destination.coordinates.latitude}, ${trip.destination.coordinates.longitude}")
        Text("Programado · ${displayTime(trip.scheduledAt)}")
        trip.startedAt?.let { SecondaryText("Inicio · ${displayTime(it)}") }
        trip.completedAt?.let { SecondaryText("Fin · ${displayTime(it)}") }
        trip.cancelledAt?.let { SecondaryText("Cancelación · ${displayTime(it)}") }
        trip.distanceKm?.let { SecondaryText("Distancia · ${it.toPlainString()} km") }
        trip.durationMinutes?.let { SecondaryText("Duración estimada · $it min") }
    }
}

private fun TripAction.label(): String = when (this) {
    TripAction.START -> "Iniciar viaje"
    TripAction.COMPLETE -> "Completar viaje"
    TripAction.CANCEL -> "Cancelar viaje"
}

private fun TripAction.confirmationMessage(): String = when (this) {
    TripAction.START -> "El viaje quedará en curso y el backend abrirá su seguimiento."
    TripAction.COMPLETE -> "El viaje quedará completado y se cerrará su seguimiento."
    TripAction.CANCEL -> "El viaje quedará cancelado. Si está en curso, también se cerrará su seguimiento."
}
