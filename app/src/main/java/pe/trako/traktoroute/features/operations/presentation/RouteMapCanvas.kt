package pe.trako.traktoroute.features.operations.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import kotlin.math.max

internal data class MapLatLng(val lat: Double, val lon: Double)

internal object PolylineDecoder {
    fun decode(encoded: String?): List<MapLatLng> {
        if (encoded.isNullOrBlank()) return emptyList()
        val points = mutableListOf<MapLatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0
        try {
            while (index < len) {
                var b: Int
                var shift = 0
                var result = 0
                do {
                    if (index >= len) return points
                    b = encoded[index++].code - 63
                    result = result or ((b and 0x1f) shl shift)
                    shift += 5
                } while (b >= 0x20)
                val dlat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
                lat += dlat

                shift = 0
                result = 0
                do {
                    if (index >= len) return points
                    b = encoded[index++].code - 63
                    result = result or ((b and 0x1f) shl shift)
                    shift += 5
                } while (b >= 0x20)
                val dlng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
                lng += dlng

                val latDeg = lat / 1e5
                val lonDeg = lng / 1e5
                if (latDeg in -90.0..90.0 && lonDeg in -180.0..180.0) {
                    points.add(MapLatLng(latDeg, lonDeg))
                }
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return points
    }
}

@Composable
internal fun RouteMapCanvas(
    origin: MapLatLng,
    destination: MapLatLng,
    encodedPolyline: String?,
    lastGps: MapLatLng?,
    progressPercent: Int
) {
    val routePoints = remember(encodedPolyline, origin, destination) {
        val decoded = PolylineDecoder.decode(encodedPolyline)
        if (decoded.size >= 2) decoded else emptyList()
    }

    val allPoints = remember(routePoints, origin, destination, lastGps) {
        buildList {
            addAll(routePoints)
            add(origin)
            add(destination)
            if (lastGps != null) add(lastGps)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Esquema de ubicación · Avance $progressPercent%")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFFEDF3F8), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFFBBD0E3), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(176.dp)) {
                val minLat = allPoints.minOf { it.lat }
                val maxLat = allPoints.maxOf { it.lat }
                val minLon = allPoints.minOf { it.lon }
                val maxLon = allPoints.maxOf { it.lon }
                val latSpan = max(0.01, maxLat - minLat)
                val lonSpan = max(0.01, maxLon - minLon)
                val pad = 18f
                val w = size.width - pad * 2
                val h = size.height - pad * 2

                // Subtle geographic grid
                for (i in 1..3) {
                    val y = size.height * i / 4f
                    drawLine(Color(0xFFD5E2EE), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    val x = size.width * i / 4f
                    drawLine(Color(0xFFD5E2EE), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                }

                fun toOffset(p: MapLatLng): Offset {
                    val nx = ((p.lon - minLon) / lonSpan).toFloat()
                    val ny = 1f - ((p.lat - minLat) / latSpan).toFloat()
                    return Offset(pad + nx * w, pad + ny * h)
                }

                val path = Path()
                routePoints.forEachIndexed { idx, pt ->
                    val off = toOffset(pt)
                    if (idx == 0) path.moveTo(off.x, off.y) else path.lineTo(off.x, off.y)
                }
                drawPath(
                    path = path,
                    color = Color(0xFF0A4D8C),
                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Origin pin (emerald)
                val origOff = toOffset(origin)
                drawCircle(Color(0xFF15803D), radius = 11f, center = origOff)
                drawCircle(Color.White, radius = 4f, center = origOff)

                // Destination pin (crimson)
                val destOff = toOffset(destination)
                drawCircle(Color(0xFFB91C1C), radius = 11f, center = destOff)
                drawCircle(Color.White, radius = 4f, center = destOff)

                // Real last GPS pin (amber/orange pulse)
                lastGps?.let { gps ->
                    val gpsOff = toOffset(gps)
                    drawCircle(Color(0x44F59E0B), radius = 20f, center = gpsOff)
                    drawCircle(Color(0xFFD97706), radius = 10f, center = gpsOff)
                    drawCircle(Color.White, radius = 4f, center = gpsOff)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("● Origen", color = Color(0xFF15803D), style = MaterialTheme.typography.labelSmall)
            Text("● Destino", color = Color(0xFFB91C1C), style = MaterialTheme.typography.labelSmall)
            if (lastGps != null) {
                Text("● Último GPS", color = Color(0xFFD97706), style = MaterialTheme.typography.labelSmall)
            }
        }
        SecondaryText(if (routePoints.isEmpty()) "Ruta vial no disponible. Se muestran las ubicaciones sin cartografía." else "Esquema de la ruta recibida · ${routePoints.size} puntos. Sin cartografía de fondo.")
    }
}
