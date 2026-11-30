package pe.trako.traktoroute.features.trips.presentation.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.trako.traktoroute.features.auth.data.ClientOrganizationDto
import pe.trako.traktoroute.features.auth.data.IamApi
import pe.trako.traktoroute.features.operations.data.GeocodePlaceDto
import pe.trako.traktoroute.features.operations.data.OperationsApi
import pe.trako.traktoroute.features.trips.presentation.viewmodels.DriverOption
import pe.trako.traktoroute.features.trips.presentation.viewmodels.NewTripViewModel
import pe.trako.traktoroute.features.trips.presentation.viewmodels.TripForm
import pe.trako.traktoroute.features.trips.presentation.viewmodels.WaypointInput
import pe.trako.traktoroute.features.trips.presentation.viewmodels.defaultSchedule
import pe.trako.traktoroute.features.vehicles.domain.Vehicle
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.Page
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.Picker
import pe.trako.traktoroute.shared.presentation.view.components.RequestFeedback
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle

private data class QuickHub(val label: String, val address: String, val lat: String, val lon: String)

private val PERU_HUBS = listOf(
    QuickHub("Callao", "Puerto del Callao, Lima", "-12.0566", "-77.1181"),
    QuickHub("Santa Anita", "Mercado Mayorista Santa Anita, Lima", "-12.0432", "-76.9711"),
    QuickHub("Ica", "Terminal Terrestre, Ica", "-14.0678", "-75.7286"),
    QuickHub("Chincha", "Zona Logística Chincha", "-13.4098", "-76.1323"),
    QuickHub("Trujillo", "Parque Industrial, Trujillo", "-8.1116", "-79.0288"),
    QuickHub("Arequipa", "Parque Industrial, Arequipa", "-16.4090", "-71.5375")
)

@Composable
internal fun NewTripScreen(
    model: NewTripViewModel,
    iamApi: IamApi,
    operationsApi: OperationsApi,
    backendAllowed: Boolean,
    manageDrivers: () -> Unit,
    manageVehicles: () -> Unit,
    openTrip: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val options by model.options.collectAsStateWithLifecycle()
    val state by model.requestState.collectAsStateWithLifecycle()
    val createdId by model.createdTrip.collectAsStateWithLifecycle()

    var clients by remember { mutableStateOf<List<ClientOrganizationDto>>(emptyList()) }
    var selectedClientId by rememberSaveable { mutableStateOf<String?>(null) }

    var driverId by rememberSaveable { mutableStateOf<String?>(null) }
    var vehicleId by rememberSaveable { mutableStateOf<String?>(null) }
    var originAddress by rememberSaveable { mutableStateOf("Puerto del Callao, Lima") }
    var originLatitude by rememberSaveable { mutableStateOf("-12.0566") }
    var originLongitude by rememberSaveable { mutableStateOf("-77.1181") }
    var destinationAddress by rememberSaveable { mutableStateOf("Terminal Terrestre, Ica") }
    var destinationLatitude by rememberSaveable { mutableStateOf("-14.0678") }
    var destinationLongitude by rememberSaveable { mutableStateOf("-75.7286") }
    var schedule by rememberSaveable { mutableStateOf(defaultSchedule()) }

    val selectedClient = clients.find { it.organizationId == selectedClientId } ?: clients.firstOrNull()
    val driver = options.drivers.find { it.driver.id == driverId }
    val vehicle = options.vehicles.find { it.id == vehicleId }
    val editable = backendAllowed && !state.busy

    LaunchedEffect(backendAllowed) {
        if (backendAllowed) {
            model.refresh()
            runCatching { iamApi.listClientOrganizations() }.onSuccess { list ->
                clients = list
                if (selectedClientId == null && list.isNotEmpty()) {
                    selectedClientId = list.first().organizationId
                }
            }
        }
    }
    LaunchedEffect(createdId) {
        createdId?.let { id ->
            model.consumeCreatedTrip()
            openTrip(id)
        }
    }

    Page("Nuevo viaje", "Asigna cliente, flota y busca origen/destino sin digitar coordenadas manualmente.") {
        Panel {
            SectionTitle("Asignación y cliente autorizado")
            if (clients.isNotEmpty()) {
                Picker("Cliente autorizado", clients, selectedClient, ClientOrganizationDto::organizationName, editable) {
                    selectedClientId = it.organizationId
                }
            } else {
                SecondaryText("Cargando clientes corporativos autorizados...")
            }
            Picker("Conductor activo", options.drivers, driver, DriverOption::label, editable) {
                driverId = it.driver.id
            }
            if (options.drivers.isEmpty() && !state.busy) {
                SecondaryText("Necesitas al menos un conductor activo.")
                OutlinedButton(onClick = manageDrivers) { Text("Ir a conductores") }
            }
            Picker("Camión activo", options.vehicles, vehicle, Vehicle::displayPlate, editable) {
                vehicleId = it.id
            }
            if (options.vehicles.isEmpty() && !state.busy) {
                SecondaryText("Necesitas al menos un camión activo.")
                OutlinedButton(onClick = manageVehicles) { Text("Ir a camiones") }
            }
            OutlinedButton(onClick = model::refresh, enabled = editable) {
                Text("Actualizar disponibilidad")
            }
        }

        WaypointSearchPanel(
            title = "Origen",
            address = originAddress,
            latitude = originLatitude,
            longitude = originLongitude,
            editable = editable,
            onSearch = { q -> runCatching { operationsApi.geocode(q) }.getOrDefault(emptyList()) },
            onSelect = { addr, lat, lon ->
                originAddress = addr
                originLatitude = lat
                originLongitude = lon
            }
        )

        WaypointSearchPanel(
            title = "Destino",
            address = destinationAddress,
            latitude = destinationLatitude,
            longitude = destinationLongitude,
            editable = editable,
            onSearch = { q -> runCatching { operationsApi.geocode(q) }.getOrDefault(emptyList()) },
            onSelect = { addr, lat, lon ->
                destinationAddress = addr
                destinationLatitude = lat
                destinationLongitude = lon
            }
        )

        Panel {
            SectionTitle("Programación")
            Field("Fecha local (AAAA-MM-DD HH:mm)", schedule, enabled = editable) { schedule = it }
            SecondaryText("Al confirmar, el backend calcula automáticamente la ruta vial (OpenStreetMap OSRM/ORS).")
        }
        RequestFeedback(state)
        ButtonPrimaryComponent("Programar viaje", editable && driver != null && vehicle != null) {
            if (driver != null && vehicle != null) {
                model.create(
                    TripForm(
                        driverId = driver.driver.id,
                        vehicleId = vehicle.id,
                        origin = WaypointInput(originAddress, originLatitude, originLongitude),
                        destination = WaypointInput(destinationAddress, destinationLatitude, destinationLongitude),
                        scheduledAt = schedule,
                        clientOrganizationId = selectedClient?.organizationId,
                        clientOrganizationName = selectedClient?.organizationName
                    )
                )
            }
        }
    }
}

@Composable
private fun WaypointSearchPanel(
    title: String,
    address: String,
    latitude: String,
    longitude: String,
    editable: Boolean,
    onSearch: suspend (String) -> List<GeocodePlaceDto>,
    onSelect: (String, String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchQuery by rememberSaveable(title) { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GeocodePlaceDto>>(emptyList()) }
    var searching by rememberSaveable(title) { mutableStateOf(false) }
    var showRawCoords by rememberSaveable(title) { mutableStateOf(false) }
    val coordinatesKeyboard = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii)

    Panel {
        SectionTitle(title)
        SecondaryText("Puntos frecuentes en Perú:")
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            PERU_HUBS.forEach { hub ->
                AssistChip(
                    onClick = { onSelect(hub.address, hub.lat, hub.lon) },
                    label = { Text(hub.label) },
                    enabled = editable
                )
            }
        }
        Field("Buscar dirección en OpenStreetMap", searchQuery, enabled = editable && !searching) {
            searchQuery = it
        }
        OutlinedButton(
            onClick = {
                scope.launch {
                    searching = true
                    results = onSearch(searchQuery.trim())
                    searching = false
                }
            },
            enabled = editable && !searching && searchQuery.trim().length >= 3
        ) {
            Text(if (searching) "Buscando..." else "Buscar lugar (OSM)")
        }
        results.forEach { place ->
            TextButton(onClick = {
                onSelect(place.displayName.take(120), place.latitude.toString(), place.longitude.toString())
                results = emptyList()
            }) {
                Text("📍 ${place.displayName.take(80)}")
            }
        }
        Field("Dirección seleccionada", address, enabled = editable) { onSelect(it, latitude, longitude) }
        SecondaryText("Coordenadas: $latitude, $longitude")
        TextButton(onClick = { showRawCoords = !showRawCoords }) {
            Text(if (showRawCoords) "Ocultar coordenadas manuales" else "Ajustar coordenadas manualmente")
        }
        if (showRawCoords) {
            Field("Latitud", latitude, editable, coordinatesKeyboard) { onSelect(address, it, longitude) }
            Field("Longitud", longitude, editable, coordinatesKeyboard) { onSelect(address, latitude, it) }
        }
    }
}
