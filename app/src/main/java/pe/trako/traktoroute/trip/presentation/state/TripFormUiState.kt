package pe.trako.traktoroute.trip.presentation.state


import pe.trako.traktoroute.trip.domain.model.TripLocation
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

// Opciones de los desplegables (ya con el texto listo para mostrar)
data class DriverOption(val driverId: String, val label: String)
data class VehicleOption(val vehicleId: String, val label: String)

data class TripFormUiState(
    val isLoadingOptions: Boolean = false,
    val drivers: List<DriverOption> = emptyList(),
    val vehicles: List<VehicleOption> = emptyList(),
    val selectedDriver: DriverOption? = null,
    val selectedVehicle: VehicleOption? = null,

    val originAddress: String = "",
    val originCoordinates: String = "",        // "-12.043, -76.971"
    val destinationAddress: String = "",
    val destinationCoordinates: String = "",

    val scheduledDate: LocalDate? = null,
    val scheduledTime: LocalTime? = null,

    val isSaving: Boolean = false,
    val loadError: String? = null,   // error al cargar conductores/vehículos
    val error: String? = null,       // error al crear el viaje
    val saved: Boolean = false,
) {
    val origin: TripLocation?
        get() = toLocation(originAddress, originCoordinates)

    val destination: TripLocation?
        get() = toLocation(destinationAddress, destinationCoordinates)

    val originCoordinatesError: Boolean
        get() = originCoordinates.isNotBlank() && parseCoordinates(originCoordinates) == null

    val destinationCoordinatesError: Boolean
        get() = destinationCoordinates.isNotBlank() && parseCoordinates(destinationCoordinates) == null

    // Fecha + hora elegidas en la zona del celular -> Instant (UTC) para el backend
    val scheduledAt: Instant?
        get() {
            val date = scheduledDate ?: return null
            val time = scheduledTime ?: return null
            return ZonedDateTime.of(date, time, ZoneId.systemDefault()).toInstant()
        }

    val canSave: Boolean
        get() = selectedDriver != null &&
                selectedVehicle != null &&
                origin != null &&
                destination != null &&
                scheduledAt != null &&
                !isSaving
}

// Acepta el formato que copia Google Maps: "-12.0432, -76.9713"
private fun parseCoordinates(text: String): Pair<Double, Double>? {
    val parts = text.split(",").map { it.trim() }
    if (parts.size != 2) return null
    val lat = parts[0].toDoubleOrNull() ?: return null
    val lng = parts[1].toDoubleOrNull() ?: return null
    if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
    return lat to lng
}

private fun toLocation(address: String, coordinates: String): TripLocation? {
    if (address.isBlank()) return null
    val (lat, lng) = parseCoordinates(coordinates) ?: return null
    return TripLocation(address = address.trim(), latitude = lat, longitude = lng)
}