package pe.trako.traktoroute.trip.presentation.labels

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.trip.domain.model.TripStatus
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val TripStatus.label: String
    get() = when (this) {
        TripStatus.SCHEDULED -> "Programado"
        TripStatus.IN_PROGRESS -> "En curso"
        TripStatus.COMPLETED -> "Completado"
        TripStatus.CANCELLED -> "Cancelado"
    }

val TripStatus.color: Color
    @Composable get() = when (this) {
        TripStatus.SCHEDULED -> MaterialTheme.colorScheme.primary
        TripStatus.IN_PROGRESS -> MaterialTheme.extendedColors.warning
        TripStatus.COMPLETED -> MaterialTheme.extendedColors.success
        TripStatus.CANCELLED -> MaterialTheme.colorScheme.error
    }

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

// El backend manda UTC; aquí lo mostramos en la hora del celular
fun Instant.toDisplayDateTime(): String =
    dateTimeFormatter.format(atZone(ZoneId.systemDefault()))

fun LocalDate.toDisplayDate(): String = format(dateFormatter)

fun LocalTime.toDisplayTime(): String = format(timeFormatter)

fun formatDistance(km: Double): String = String.format(Locale.US, "%.1f km", km)

fun formatDuration(minutes: Int): String =
    if (minutes >= 60) "${minutes / 60} h ${minutes % 60} min" else "$minutes min"

fun formatCoordinates(latitude: Double, longitude: Double): String =
    String.format(Locale.US, "%.5f, %.5f", latitude, longitude)