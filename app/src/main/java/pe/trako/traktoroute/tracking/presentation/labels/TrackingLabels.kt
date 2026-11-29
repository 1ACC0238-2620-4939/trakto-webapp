package pe.trako.traktoroute.tracking.presentation.labels

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.tracking.domain.model.StopReason
import pe.trako.traktoroute.tracking.domain.model.TrackingStatus
import pe.trako.traktoroute.tracking.domain.model.TrackingStop
import pe.trako.traktoroute.trip.presentation.labels.formatDuration
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

val TrackingStatus.label: String
    get() = when (this) {
        TrackingStatus.ACTIVE -> "Activo"
        TrackingStatus.FINISHED -> "Finalizado"
    }

val TrackingStatus.color: Color
    @Composable get() = when (this) {
        TrackingStatus.ACTIVE -> MaterialTheme.extendedColors.success
        TrackingStatus.FINISHED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

val StopReason.label: String
    get() = when (this) {
        StopReason.TRAFFIC -> "Tráfico"
        StopReason.REST -> "Descanso"
        StopReason.LOADING -> "Carga"
        StopReason.UNLOADING -> "Descarga"
        StopReason.BREAKDOWN -> "Avería"
        StopReason.UNKNOWN -> "Sin especificar"
    }

private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun Instant.toHourMinute(): String =
    hourFormatter.format(atZone(ZoneId.systemDefault()))

// "14:05 – 14:20" o "Desde las 14:05" si sigue en curso
fun TrackingStop.timeRangeLabel(): String =
    endedAt?.let { "${startedAt.toHourMinute()} – ${it.toHourMinute()}" }
        ?: "Desde las ${startedAt.toHourMinute()}"

fun TrackingStop.durationLabel(): String {
    val minutes = Duration.between(startedAt, endedAt ?: Instant.now()).toMinutes()
    return formatDuration(minutes.toInt().coerceAtLeast(0))
}

// "hace 3 min", "hace 2 h"...
fun Instant.elapsedLabel(): String {
    val minutes = Duration.between(this, Instant.now()).toMinutes()
    return when {
        minutes < 1 -> "hace un momento"
        minutes < 60 -> "hace $minutes min"
        minutes < 1440 -> "hace ${minutes / 60} h"
        else -> "hace ${minutes / 1440} d"
    }
}