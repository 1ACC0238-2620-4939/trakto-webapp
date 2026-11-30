package pe.trako.traktoroute.features.trips.presentation.view

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.CancellationException
import pe.trako.traktoroute.features.operations.data.IncidentDto
import pe.trako.traktoroute.features.operations.data.OperationsApi
import pe.trako.traktoroute.features.trips.data.remote.TripApi
import pe.trako.traktoroute.features.trips.domain.HistoryResource
import pe.trako.traktoroute.features.trips.domain.Trip
import pe.trako.traktoroute.features.trips.domain.tripsForResource
import pe.trako.traktoroute.shared.data.remote.backendCall
import pe.trako.traktoroute.shared.presentation.view.components.*
import java.time.Instant

@Composable
internal fun ResourceHistoryScreen(
    resource: HistoryResource, resourceId: String, resourceLabel: String, tripApi: TripApi,
    operationsApi: OperationsApi, backendAllowed: Boolean, openTrip: (String) -> Unit
) {
    var completedOnly by rememberSaveable(resource, resourceId) { mutableStateOf(true) }
    var revision by remember { mutableIntStateOf(0) }
    var trips by remember { mutableStateOf<List<Trip>>(emptyList()) }
    var incidents by remember { mutableStateOf<List<IncidentDto>>(emptyList()) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var incidentError by remember { mutableStateOf(false) }
    LaunchedEffect(resource, resourceId, backendAllowed, revision) {
        trips = emptyList(); incidents = emptyList(); error = null; incidentError = false
        busy = true
        try {
            if (!backendAllowed) { error = "Conéctate para consultar el historial autorizado."; return@LaunchedEffect }
            val loaded = backendCall { tripApi.list() }.map { it.toEntity().toDomain() }
            trips = tripsForResource(loaded, resource, resourceId, false)
            if (trips.isNotEmpty()) {
                try {
                    val ids = trips.map { it.id }.toSet()
                    incidents = backendCall { operationsApi.listIncidents() }.filter { it.tripId in ids }
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { incidentError = true }
            }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "No se pudo consultar el historial. Intenta nuevamente." }
        finally { busy = false }
    }
    val visible = tripsForResource(trips, resource, resourceId, completedOnly)
    val title = if (resource == HistoryResource.DRIVER) "Historial del conductor" else "Historial del vehículo"
    ListPage(title, "Viajes e incidencias asociados al recurso seleccionado.") {
        if (resourceLabel.isNotBlank()) item { SectionTitle(resourceLabel) }
        item {
            OutlinedButton(onClick = { completedOnly = !completedOnly }) {
                Text(if (completedOnly) "Mostrar todos los viajes asociados" else "Mostrar solo viajes finalizados")
            }
        }
        item { OutlinedButton(onClick = { revision++ }, enabled = backendAllowed && !busy) { Text("Actualizar historial") } }
        if (busy) item { SecondaryText("Consultando historial…") }
        else if (error != null) item { EmptyState("Historial no disponible", error.orEmpty()) }
        else if (visible.isEmpty()) item { EmptyState("Sin registros", "No existen viajes asociados que cumplan el criterio seleccionado.") }
        else {
            if (incidentError) item { SecondaryText("No se pudieron consultar las incidencias. Actualiza para reintentar.") }
            items(visible, key = { it.id }) { trip ->
                Panel {
                    TripBadge(trip.status)
                    SectionTitle(trip.origin.address)
                    Text("→ ${trip.destination.address}")
                    SecondaryText("Programado: ${displayTime(trip.scheduledAt)}")
                    trip.completedAt?.let { SecondaryText("Finalizado: ${displayTime(it)}") }
                    if (!incidentError) {
                        val related = incidents.filter { it.tripId == trip.id }
                        SectionTitle("Incidencias (${related.size})")
                        if (related.isEmpty()) SecondaryText("Sin incidencias registradas.")
                        related.forEach { incident ->
                            Text(incident.title)
                            SecondaryText(incident.description)
                            incident.reportedAt?.let { raw ->
                                runCatching { Instant.parse(raw) }.getOrNull()?.let { SecondaryText(displayTime(it)) }
                            }
                        }
                    }
                    OutlinedButton(onClick = { openTrip(trip.id) }) { Text("Ver detalle del viaje") }
                }
            }
        }
    }
}
